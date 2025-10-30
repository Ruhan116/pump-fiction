# User Service - Implementation Guide

**Service:** user-service
**Base Path:** `/users`
**Port:** 8082
**Database Schema:** `users` (read-only), `goals` (owned)

---

## Overview

The user-service manages user profiles and fitness goals. It reads from the `users` table (owned by auth-service) and owns the `goals` table. It consumes user registration events from Kafka to initialize profiles.

---

## Database Connection

**Supabase PostgreSQL Connection:**
- Same database as auth-service
- Configure connection pooling
- Use environment variables for credentials

**Tables Used:**
- `users` - READ ONLY (owned by auth-service)
- `goals` - FULL ACCESS (owned by this service)

**Important:** This service should NOT modify the `users` table except for profile fields (name, gender, age, weight, height). Never modify email, password_hash, or role.

---

## API Endpoints Implementation

### GET `/users/{userId}` - Get User Profile

**Purpose:** Retrieve a user's profile information.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `userId` - UUID of the user

**Implementation Strategy:**

1. **Authorization Check:**
   - Extract authenticated user ID from JWT
   - Check if authenticated user matches requested userId
   - OR check if authenticated user has ADMIN role
   - If neither, return 403 Forbidden

2. **Fetch User Data:**
   - Query `users` table:
     ```sql
     SELECT id, email, name, gender, age, weight, height, created_at, updated_at
     FROM users
     WHERE id = ?
     ```
   - Don't select password_hash or role (security)

3. **Fetch Goals (Optional):**
   - Join with `goals` table or make separate query
   - Query:
     ```sql
     SELECT target_weight, target_calories, target_protein, target_carbs, target_fat
     FROM goals
     WHERE user_id = ?
     ```
   - Goals may not exist for new users (return null/empty)

4. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "userId": "uuid",
       "email": "user@example.com",
       "name": "John Doe",
       "gender": "male",
       "age": 30,
       "weight": 75.5,
       "height": 175.0,
       "createdAt": "2025-10-30T10:00:00Z",
       "updatedAt": "2025-10-30T10:00:00Z"
     }
     ```

**Error Handling:**
- 401: Invalid or missing JWT
- 403: User trying to access another user's profile
- 404: User not found

---

### PATCH `/users/{userId}` - Update User Profile

**Purpose:** Update user profile fields (name, gender, age, weight, height).

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `userId` - UUID of the user

**Request Body (partial update):**
```json
{
  "name": "Jane Doe",
  "gender": "female",
  "age": 28,
  "weight": 65.0,
  "height": 168.0
}
```

**Implementation Strategy:**

1. **Authorization Check:**
   - Authenticated user must match userId (users can only update their own profile)
   - Return 403 if mismatch

2. **Input Validation:**
   - Age: 13-120 range
   - Weight: positive decimal (0.01-999.99)
   - Height: positive decimal (0.01-999.99)
   - Gender: optional, validate against enum or allow free text
   - Name: not blank if provided

3. **Partial Update Logic:**
   - Only update fields that are present in request body
   - Use Spring Data JPA's @DynamicUpdate or build dynamic UPDATE query
   - Don't overwrite fields that weren't provided
   - Update `updated_at` timestamp

4. **Database Update:**
   - Query:
     ```sql
     UPDATE users
     SET name = COALESCE(?, name),
         gender = COALESCE(?, gender),
         age = COALESCE(?, age),
         weight = COALESCE(?, weight),
         height = COALESCE(?, height),
         updated_at = CURRENT_TIMESTAMP
     WHERE id = ?
     ```

5. **Kafka Event:**
   - Publish `user.profile.updated` event
   - Topic: `user.profile.updated`
   - Payload:
     ```json
     {
       "userId": "uuid",
       "fields": {
         "weight": 65.0
       },
       "occurredAt": "ISO-8601"
     }
     ```
   - Only include changed fields in payload

6. **Response:**
   - Return 200 OK
   - Body: Updated user profile (full profile object)

**Error Handling:**
- 400: Invalid input (age out of range, negative weight)
- 403: Not authorized to update this profile
- 404: User not found

---

### GET `/users/{userId}/goals` - Get User Goals

**Purpose:** Retrieve user's fitness and nutrition goals.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `userId` - UUID of the user

**Implementation Strategy:**

1. **Authorization Check:**
   - User can only access their own goals
   - Return 403 if mismatch

2. **Fetch Goals:**
   - Query `goals` table:
     ```sql
     SELECT target_weight, target_calories, target_protein, target_carbs, target_fat,
            created_at, updated_at
     FROM goals
     WHERE user_id = ?
     ```

3. **Handle Not Found:**
   - If goals don't exist, return 200 with empty/default values
   - OR return 404 if you want to distinguish between "no goals set" and "user not found"

4. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "userId": "uuid",
       "targetWeight": 70.0,
       "targetCalories": 2000,
       "targetProtein": 150,
       "targetCarbs": 200,
       "targetFat": 60,
       "createdAt": "2025-10-30T10:00:00Z",
       "updatedAt": "2025-10-30T10:00:00Z"
     }
     ```

**Error Handling:**
- 401: Invalid JWT
- 403: Not authorized
- 404: Goals not set (or user not found)

---

### PUT `/users/{userId}/goals` - Upsert User Goals

**Purpose:** Create or update user's fitness goals.

**Authentication:** Requires valid JWT.

**Path Parameter:**
- `userId` - UUID of the user

**Request Body:**
```json
{
  "targetWeight": 70.0,
  "targetCalories": 2000,
  "targetProtein": 150,
  "targetCarbs": 200,
  "targetFat": 60
}
```

**Implementation Strategy:**

1. **Authorization Check:**
   - User can only set their own goals
   - Return 403 if mismatch

2. **Input Validation:**
   - All values optional but if provided must be positive
   - Calories: 0-10000 range
   - Macros (protein, carbs, fat): 0-1000 range
   - Target weight: 0-500 range

3. **Upsert Logic:**
   - Check if goals already exist for user:
     ```sql
     SELECT id FROM goals WHERE user_id = ?
     ```
   - If exists: UPDATE
   - If not exists: INSERT

4. **Database Operation:**
   - INSERT:
     ```sql
     INSERT INTO goals (id, user_id, target_weight, target_calories,
                        target_protein, target_carbs, target_fat,
                        created_at, updated_at)
     VALUES (gen_random_uuid(), ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
     ON CONFLICT (user_id) DO UPDATE SET ...
     ```
   - UPDATE:
     ```sql
     UPDATE goals
     SET target_weight = ?,
         target_calories = ?,
         target_protein = ?,
         target_carbs = ?,
         target_fat = ?,
         updated_at = CURRENT_TIMESTAMP
     WHERE user_id = ?
     ```

5. **Kafka Event:**
   - Publish `user.goals.updated` event
   - Topic: `user.goals.updated`
   - Payload: Full goals object with userId

6. **Response:**
   - Return 200 OK
   - Body: Created/updated goals object

**Error Handling:**
- 400: Invalid input (negative values, out of range)
- 403: Not authorized
- 404: User not found

---

## Kafka Consumer

### Topic: `user.registered`

**Purpose:** Initialize user profile when new user registers.

**Consumed From:** auth-service

**Event Payload:**
```json
{
  "userId": "uuid",
  "email": "string",
  "name": "string",
  "occurredAt": "ISO-8601"
}
```

**Implementation Strategy:**

1. **Listener Setup:**
   - Use `@KafkaListener` annotation
   - Group ID: `user-service`
   - Topic: `user.registered`
   - Auto-commit: false (manual commit after processing)

2. **Processing Logic:**
   - Extract userId from event
   - Optional: Create default goals for new user
   - Example default goals:
     ```sql
     INSERT INTO goals (id, user_id, target_weight, target_calories,
                        target_protein, target_carbs, target_fat)
     VALUES (gen_random_uuid(), ?, NULL, 2000, 100, 200, 50)
     ```
   - Or simply log the registration (don't create goals until user sets them)

3. **Error Handling:**
   - If processing fails, don't commit offset
   - Kafka will retry
   - After 3 retries, send to Dead Letter Topic (DLT)
   - Log errors for monitoring

4. **Idempotency:**
   - Check if goals already exist for userId before inserting
   - Use INSERT ... ON CONFLICT DO NOTHING
   - Handle duplicate events gracefully

---

## Kafka Events Published

### Topic: `user.profile.updated`

**Payload:**
```json
{
  "userId": "uuid",
  "fields": {
    "weight": 65.0,
    "age": 28
  },
  "occurredAt": "ISO-8601"
}
```

**Consumers:** analytics-service (future), notification-service (future)

### Topic: `user.goals.updated`

**Payload:**
```json
{
  "userId": "uuid",
  "targetWeight": 70.0,
  "targetCalories": 2000,
  "targetProtein": 150,
  "targetCarbs": 200,
  "targetFat": 60,
  "occurredAt": "ISO-8601"
}
```

**Consumers:** nutrition-service (for goal tracking), analytics-service (future)

---

## Security Configuration

**JWT Validation:**
- Configure Spring Security as OAuth2 Resource Server
- Validate JWT using public key from auth-service
- Extract user ID from `sub` claim
- Extract roles from `roles` claim

**Authorization Rules:**
- Users can only access/modify their own profile and goals
- ADMINs can access any user's profile (read-only)
- Use `@PreAuthorize("@userSecurity.isOwnerOrAdmin(#userId)")` custom expression

---

## Environment Variables

```
# Database
DATABASE_URL=jdbc:postgresql://db.xxxx.supabase.co:5432/postgres
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=<secret>

# JWT Validation
JWT_PUBLIC_KEY=<RSA public key PEM from auth-service>
JWT_ISSUER=pump-fiction-auth

# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# Application
SERVER_PORT=8082
SPRING_APPLICATION_NAME=user-service
```

---

## Testing Strategy

**Unit Tests:**
- Test profile update logic (partial updates)
- Test goal upsert logic (INSERT vs UPDATE)
- Test authorization checks
- Mock repository and Kafka

**Integration Tests:**
- Use Testcontainers for PostgreSQL
- Test full CRUD operations on profile
- Test goals upsert behavior
- Test Kafka consumer for user.registered event
- Verify events are published correctly

---

## Startup Checklist

1. Ensure `users` and `goals` tables exist in Supabase
2. Verify Kafka topic `user.registered` exists
3. Configure JWT public key for validation
4. Test database connection
5. Test Kafka consumer connection
6. Verify authorization logic with different user roles
7. Test profile update and goals CRUD with Postman
