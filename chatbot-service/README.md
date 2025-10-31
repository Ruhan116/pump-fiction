# Chatbot Service

AI-powered fitness and nutrition chatbot using Google Gemini API.

## Features

- Real-time chat with AI assistant
- Conversation history tracking
- Markdown-formatted responses
- Context-aware responses based on chat history
- SQLite database for persistence

## Setup

### Prerequisites

- Java 17+
- Maven 3.6+
- Gemini API Key (get from [Google AI Studio](https://aistudio.google.com/app/apikey))

### Environment Configuration

1. Copy `.env.example` to `.env` (or set environment variable):
   ```bash
   cp .env.example .env
   ```

2. Edit `.env` and add your Gemini API key:
   ```
   GEMINI_API_KEY=your_actual_api_key_here
   ```

3. **For Windows (PowerShell)**:
   ```powershell
   $env:GEMINI_API_KEY="your_actual_api_key_here"
   ```

4. **For Linux/Mac**:
   ```bash
   export GEMINI_API_KEY="your_actual_api_key_here"
   ```

### Running the Service

```bash
# Using Maven wrapper (recommended)
./mvnw spring-boot:run

# Or on Windows
.\mvnw.cmd spring-boot:run
```

The service will start on port **8085**.

## API Endpoints

### Create Chat Session
```
POST /chatbot/sessions
Headers: X-User-Id: {userId}
Body: { "context": {} }
```

### Send Message
```
POST /chatbot/sessions/{sessionId}/messages
Headers: X-User-Id: {userId}
Body: { "role": "user", "content": "your message" }
```

### Get Conversation History
```
GET /chatbot/sessions/{sessionId}?page=0&size=50
Headers: X-User-Id: {userId}
```

### List User Sessions
```
GET /chatbot/sessions
Headers: X-User-Id: {userId}
```

## Database

SQLite database is automatically created at `./data/chatbot.db` on first run.

## Security Note

⚠️ **DO NOT COMMIT YOUR API KEY TO GIT**

The `.gitignore` file is configured to exclude:
- `.env` files
- `data/` directory (database files)

Always use environment variables for sensitive data like API keys.

## Development

### Project Structure
```
src/main/java/com/pumpfiction/chatbot/
├── entity/          # Database entities (ChatSession, ChatMessage)
├── repository/      # JPA repositories
├── service/         # Business logic (ChatbotService, OpenAIService)
├── controller/      # REST API controllers
└── dto/            # Data transfer objects
```

### Technologies Used
- Spring Boot 3.5.7
- Spring Data JPA
- SQLite with Hibernate
- Google Gemini API
- OkHttp for HTTP requests
- Gson for JSON processing

## Troubleshooting

### API Key Error
If you see "Gemini API error" in logs:
1. Verify your API key is correct
2. Check that environment variable is set
3. Ensure you have API quota available

### Database Issues
Delete `./data/chatbot.db` and restart to recreate the database.

### Port Already in Use
Change the port in `application.properties`:
```properties
server.port=8085
```
