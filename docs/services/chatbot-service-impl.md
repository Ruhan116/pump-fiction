# Chatbot Service - Implementation Guide

**Service:** chatbot-service
**Base Path:** `/chatbot`
**Port:** 8085
**Database Schema:** `chatbot_sessions`, `chatbot_messages` (owned)

---

## Overview

The chatbot-service provides AI-powered fitness and nutrition guidance using OpenAI's GPT-4o-mini. It manages chat sessions, message history, and integrates with OpenAI API.

---

## Database Connection

**Supabase PostgreSQL Connection:**
- Standard configuration

**Tables Used:**
- `chatbot_sessions` - FULL ACCESS (owned)
- `chatbot_messages` - FULL ACCESS (owned)

---

## API Endpoints Implementation

### POST `/chatbot/sessions` - Start Chat Session

**Purpose:** Create a new chat session for the user.

**Authentication:** Requires valid JWT.

**Request Body (optional context):**
```json
{
  "context": {
    "weight": 75.5,
    "goals": "lose weight"
  }
}
```

**Implementation Strategy:**

1. **Extract User ID:**
   - Get from JWT

2. **Create Session:**
   - Generate UUID for session ID
   - Insert into `chatbot_sessions`:
     ```sql
     INSERT INTO chatbot_sessions (id, user_id, context, created_at, last_active)
     VALUES (gen_random_uuid(), ?, ?::jsonb, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
     ```
   - Context is optional JSONB field for storing user-specific data

3. **Optional: Fetch User Context:**
   - Query user-service for user profile and goals
   - Store relevant context in session for personalized responses
   - For prototype, can be skipped (use context from request body only)

4. **Response:**
   - Return 201 Created
   - Body:
     ```json
     {
       "sessionId": "uuid",
       "userId": "uuid",
       "createdAt": "ISO-8601"
     }
     ```

**Error Handling:**
- 401: Invalid JWT
- 500: Database error

---

### POST `/chatbot/sessions/{sessionId}/messages` - Send Message

**Purpose:** Send a user message to the chatbot and get AI response.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `sessionId` - UUID of the chat session

**Request Body:**
```json
{
  "role": "user",
  "content": "What are some good exercises for building chest muscles?"
}
```

**Implementation Strategy:**

1. **Authorization:**
   - Verify session belongs to authenticated user:
     ```sql
     SELECT user_id FROM chatbot_sessions WHERE id = ?
     ```
   - If not owner, return 404

2. **Input Validation:**
   - `role`: Must be "user" (system and assistant roles added by service)
   - `content`: Not blank, max 2000 characters
   - Return 400 if validation fails

3. **Save User Message:**
   - Insert into `chatbot_messages`:
     ```sql
     INSERT INTO chatbot_messages (id, session_id, role, content, created_at)
     VALUES (gen_random_uuid(), ?, 'user', ?, CURRENT_TIMESTAMP)
     ```

4. **Fetch Conversation History:**
   - Query recent messages for context:
     ```sql
     SELECT role, content
     FROM chatbot_messages
     WHERE session_id = ?
     ORDER BY created_at ASC
     LIMIT 10
     ```
   - Use last 10 messages for context window
   - More messages = more tokens = higher cost

5. **Build OpenAI Request:**
   - System message (always first):
     ```
     "You are a fitness and nutrition assistant for the Pump Fiction app.
     Provide helpful guidance on workouts, nutrition, and fitness goals.
     Always disclaim medical advice and recommend consulting healthcare
     professionals for medical concerns."
     ```
   - Add conversation history messages
   - Add current user message
   - Total messages = [system] + [history] + [current]

6. **Call OpenAI API:**
   - Endpoint: `https://api.openai.com/v1/chat/completions`
   - Headers:
     - `Authorization: Bearer {OPENAI_API_KEY}`
     - `Content-Type: application/json`
   - Body:
     ```json
     {
       "model": "gpt-4o-mini",
       "messages": [
         {"role": "system", "content": "..."},
         {"role": "user", "content": "..."},
         {"role": "assistant", "content": "..."},
         {"role": "user", "content": "..."}
       ],
       "max_tokens": 500,
       "temperature": 0.7
     }
     ```
   - Timeout: 30 seconds

7. **Parse Response:**
   - Extract assistant's reply:
     - `choices[0].message.content`
     - `usage.total_tokens` (for cost tracking)

8. **Save Assistant Response:**
   - Insert into `chatbot_messages`:
     ```sql
     INSERT INTO chatbot_messages (id, session_id, role, content, tokens_used, created_at)
     VALUES (gen_random_uuid(), ?, 'assistant', ?, ?, CURRENT_TIMESTAMP)
     ```

9. **Update Session:**
   - Update `last_active` timestamp:
     ```sql
     UPDATE chatbot_sessions
     SET last_active = CURRENT_TIMESTAMP
     WHERE id = ?
     ```

10. **Kafka Event (Optional):**
    - Publish `chatbot.asked` and `chatbot.answered` events for analytics
    - Don't include full message content (privacy)

11. **Response:**
    - Return 200 OK
    - Body:
      ```json
      {
        "messageId": "uuid",
        "role": "assistant",
        "content": "Great question! For chest development, I recommend...",
        "tokensUsed": 245,
        "createdAt": "ISO-8601"
      }
      ```

**Error Handling:**
- 400: Invalid input (blank message, too long)
- 401: Invalid JWT
- 404: Session not found or not owned by user
- 429: OpenAI rate limit hit (retry after delay)
- 500: OpenAI API error
- 503: OpenAI API unavailable

**Fallback Response:**
- If OpenAI API fails, return generic response:
  - "I'm having trouble connecting right now. Please try again in a moment."
- Log error for monitoring
- Don't expose API errors to user

---

### GET `/chatbot/sessions/{sessionId}` - Get Session Transcript

**Purpose:** Retrieve full conversation history for a session.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `sessionId` - UUID of the chat session

**Query Parameters:**
- `page` (optional): Page number - default: 0
- `size` (optional): Page size - default: 50, max: 100

**Implementation Strategy:**

1. **Authorization:**
   - Verify session belongs to user:
     ```sql
     SELECT user_id FROM chatbot_sessions WHERE id = ?
     ```

2. **Fetch Messages:**
   - Query:
     ```sql
     SELECT id, role, content, tokens_used, created_at
     FROM chatbot_messages
     WHERE session_id = ?
     ORDER BY created_at ASC
     LIMIT ? OFFSET ?
     ```
   - Pagination applied

3. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "sessionId": "uuid",
       "messages": [
         {
           "messageId": "uuid",
           "role": "user",
           "content": "What are good chest exercises?",
           "tokensUsed": null,
           "createdAt": "ISO-8601"
         },
         {
           "messageId": "uuid",
           "role": "assistant",
           "content": "Great question! ...",
           "tokensUsed": 245,
           "createdAt": "ISO-8601"
         }
       ],
       "totalMessages": 12,
       "currentPage": 0,
       "pageSize": 50
     }
     ```

**Error Handling:**
- 401: Invalid JWT
- 404: Session not found or not owned by user

---

## OpenAI API Integration

### Configuration

**Maven Dependency:**
```xml
<dependency>
    <groupId>com.theokanning.openai-gpt3-java</groupId>
    <artifactId>service</artifactId>
    <version>0.18.2</version>
</dependency>
```

**Alternative:** Use Spring's RestTemplate for direct API calls.

### API Client Setup

**Bean Configuration:**
```java
@Configuration
public class OpenAIConfig {
    @Bean
    public OpenAiService openAiService(@Value("${openai.api.key}") String apiKey) {
        return new OpenAiService(apiKey, Duration.ofSeconds(30));
    }
}
```

**Using RestTemplate (alternative):**
```java
@Bean
public RestTemplate openAiRestTemplate() {
    var restTemplate = new RestTemplate();
    restTemplate.getInterceptors().add((request, body, execution) -> {
        request.getHeaders().setBearerAuth(openaiApiKey);
        return execution.execute(request, body);
    });
    return restTemplate;
}
```

### Cost Management

**Token Limits:**
- Max tokens per request: 500 (controls cost)
- Input tokens: Variable (depends on conversation history)
- Output tokens: Capped at 500

**Cost Tracking:**
- Store `tokens_used` in database
- GPT-4o-mini pricing: ~$0.15/1M input, ~$0.60/1M output tokens
- Track daily/monthly usage per user
- Set alerts for unusual usage

**Optimization:**
- Limit conversation history to last 10 messages
- Use shorter system prompts
- Set max_tokens to control response length

### Error Handling

**Rate Limits (HTTP 429):**
- Implement exponential backoff
- Retry after delay (header: `Retry-After`)
- Max 3 retries

**API Errors (HTTP 5xx):**
- Return fallback response to user
- Log error for investigation
- Don't retry on 5xx

**Timeout:**
- Set 30-second timeout
- If timeout, return generic response

**Invalid API Key:**
- Check on startup
- Fail fast if key is invalid

---

## System Prompts

**Base System Prompt:**
```
You are a fitness and nutrition assistant for the Pump Fiction app.

Your role is to:
- Provide helpful guidance on workouts, exercises, and training programs
- Answer nutrition and diet questions
- Help users understand their fitness goals
- Explain how to use the Pump Fiction app

Important guidelines:
- Always disclaim medical advice
- Recommend consulting healthcare professionals for medical concerns
- Be encouraging and supportive
- Keep responses concise (under 150 words when possible)
- Don't make up specific features that don't exist in the app

If asked about medical conditions, injuries, or medications, remind users
to consult with healthcare professionals.
```

**Personalized Context (Optional):**
- If user profile available, add context:
  ```
  User context:
  - Current weight: 75kg
  - Goal: Lose weight
  - Experience level: Beginner
  ```

---

## Kafka Events Published

### Topic: `chatbot.asked`
- Published when user sends message
- Payload: `{ userId, sessionId, messageLength, occurredAt }`
- Don't include actual content (privacy)

### Topic: `chatbot.answered`
- Published when assistant responds
- Payload: `{ userId, sessionId, tokensUsed, responseLength, occurredAt }`

---

## Environment Variables

```
# Database
DATABASE_URL=jdbc:postgresql://db.xxxx.supabase.co:5432/postgres
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=<secret>

# JWT Validation
JWT_PUBLIC_KEY=<RSA public key PEM>
JWT_ISSUER=pump-fiction-auth

# OpenAI
OPENAI_API_KEY=<secret>
OPENAI_API_MODEL=gpt-4o-mini
OPENAI_API_BASE_URL=https://api.openai.com/v1
OPENAI_API_TIMEOUT=30000
OPENAI_MAX_TOKENS=500
OPENAI_TEMPERATURE=0.7

# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# Application
SERVER_PORT=8085
SPRING_APPLICATION_NAME=chatbot-service
```

---

## Testing Strategy

**Unit Tests:**
- Test message saving
- Test conversation history retrieval
- Mock OpenAI API responses
- Test error handling and fallbacks

**Integration Tests:**
- Use Testcontainers for PostgreSQL
- Use WireMock for OpenAI API
- Test full chat flow
- Test token usage tracking
- Test session management

**Manual Testing:**
- Test with real OpenAI API (small scale)
- Verify medical disclaimer works
- Test various fitness/nutrition questions
- Verify response quality

---

## Startup Checklist

1. Ensure `chatbot_sessions` and `chatbot_messages` tables exist
2. Obtain OpenAI API key and verify it works
3. Test OpenAI API connectivity
4. Configure JWT public key
5. Test database connection
6. Test Kafka producer (optional)
7. Test session creation and messaging
8. Verify system prompt behavior
9. Check token usage tracking
10. Monitor costs during development
