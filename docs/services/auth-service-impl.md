# Auth Service - Implementation Guide

**Service:** auth-service
**Base Path:** `/auth`
**Port:** 8081
**Database Schema:** `users` table

---

## Overview

The auth-service is responsible for user registration, authentication, JWT token issuance, and role management. It owns the `users` table and is the single source of truth for authentication.

---

## Database Connection

**Supabase PostgreSQL Connection:**
- Use JDBC URL: `jdbc:postgresql://db.xxxx.supabase.co:5432/postgres`
- Connection pooling via HikariCP (default in Spring Boot)
- Configure in `application.properties`:
  - `spring.datasource.url`
  - `spring.datasource.username=postgres`
  - `spring.datasource.password` (from environment variable)
  - `spring.jpa.hibernate.ddl-auto=validate` (don't auto-create tables)

**Tables Used:**
- `users` (owned by this service)

---

## API Endpoints Implementation

### POST `/auth/register` - User Registration

**Purpose:** Create a new user account with email/password.

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePass123",
  "name": "John Doe"
}
```

**Implementation Strategy:**

1. **Input Validation:**
   - Email format validation (use Bean Validation `@Email`)
   - Password minimum length 8 characters
   - Name must not be blank
   - Return 400 Bad Request if validation fails

2. **Email Uniqueness Check:**
   - Query `users` table: `SELECT COUNT(*) FROM users WHERE email = ?`
   - If email exists, return 409 Conflict with error message

3. **Password Hashing:**
   - Use BCrypt with strength 12
   - Use Spring Security's `BCryptPasswordEncoder`
   - Never store plain text passwords
   - Hash before inserting into database

4. **User Creation:**
   - Generate UUID for user ID
   - Insert into `users` table:
     - `id`: UUID (generated)
     - `email`: from request
     - `password_hash`: BCrypt hash of password
     - `name`: from request
     - `role`: 'USER' (default)
     - `created_at`, `updated_at`: current timestamp

5. **Kafka Event:**
   - After successful insert, publish `user.registered` event
   - Topic: `user.registered`
   - Key: user UUID
   - Payload: `{ userId, email, name, occurredAt }`
   - Don't include password or hash

6. **Response:**
   - Return 201 Created
   - Body: `{ userId, email, name, role, createdAt }`

**Error Handling:**
- 400: Invalid input (email format, password too short)
- 409: Email already exists
- 500: Database connection failure

---

### POST `/auth/login` - User Login

**Purpose:** Authenticate user and issue JWT tokens.

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePass123"
}
```

**Implementation Strategy:**

1. **Find User:**
   - Query: `SELECT id, email, password_hash, role FROM users WHERE email = ?`
   - If user not found, return 401 Unauthorized (don't reveal if email exists)

2. **Verify Password:**
   - Use BCrypt to compare request password with stored hash
   - `BCryptPasswordEncoder.matches(rawPassword, encodedPassword)`
   - If mismatch, return 401 Unauthorized

3. **Generate JWT Access Token:**
   - Algorithm: RS256 (RSA with SHA-256)
   - Private key: Load from environment variable or keystore
   - Claims:
     - `sub`: user UUID
     - `email`: user email
     - `roles`: array (e.g., ["USER"])
     - `iat`: issued at timestamp
     - `exp`: expiry (15 minutes from now)
     - `iss`: "pump-fiction-auth"
   - Use library like `java-jwt` or Spring Security OAuth2

4. **Generate Refresh Token:**
   - Random secure token (UUID or random bytes)
   - Store in database or Redis with user ID mapping
   - Expiry: 7 days
   - Alternative: Use JWT refresh tokens (longer expiry)

5. **Response:**
   - Return 200 OK
   - Body:
     ```json
     {
       "accessToken": "eyJhbGc...",
       "refreshToken": "uuid-or-jwt",
       "expiresIn": 900,
       "tokenType": "Bearer"
     }
     ```

**Error Handling:**
- 400: Missing email or password
- 401: Invalid credentials (same message for email not found or wrong password)
- 500: Token generation failure

---

### POST `/auth/token/refresh` - Refresh Access Token

**Purpose:** Issue new access token using refresh token.

**Request Body:**
```json
{
  "refreshToken": "uuid-or-jwt"
}
```

**Implementation Strategy:**

1. **Validate Refresh Token:**
   - If using database: Query refresh token table for validity
   - If using JWT: Verify signature and expiry
   - Check if token has been revoked

2. **Retrieve User:**
   - Get user ID from refresh token
   - Query: `SELECT id, email, role FROM users WHERE id = ?`
   - If user not found or disabled, return 401

3. **Generate New Access Token:**
   - Same process as login
   - 15-minute expiry
   - Include current user role (may have changed)

4. **Optional: Rotate Refresh Token:**
   - For better security, issue new refresh token
   - Invalidate old refresh token
   - Return both new access and refresh tokens

5. **Response:**
   - Return 200 OK
   - Body: `{ accessToken, refreshToken (optional), expiresIn }`

**Error Handling:**
- 400: Missing refresh token
- 401: Invalid or expired refresh token
- 401: Token revoked or user not found

---

### GET `/auth/me` - Get Current User Profile

**Purpose:** Retrieve authenticated user's basic profile.

**Authentication:** Requires valid JWT in `Authorization: Bearer <token>` header.

**Implementation Strategy:**

1. **Extract User from JWT:**
   - Spring Security automatically validates JWT
   - Extract user ID from `sub` claim
   - Use `@AuthenticationPrincipal` or `SecurityContextHolder`

2. **Fetch User Data:**
   - Query: `SELECT id, email, name, role, created_at FROM users WHERE id = ?`
   - If not found, return 404 (shouldn't happen with valid token)

3. **Response:**
   - Return 200 OK
   - Body: `{ userId, email, name, role, createdAt }`
   - Don't return password hash

**Error Handling:**
- 401: Missing or invalid JWT
- 404: User not found (edge case)

---

### POST `/auth/logout` - Logout User

**Purpose:** Invalidate refresh token (best-effort for stateless JWT).

**Authentication:** Requires valid JWT.

**Request Body:**
```json
{
  "refreshToken": "uuid-or-jwt"
}
```

**Implementation Strategy:**

1. **Revoke Refresh Token:**
   - If using database: Delete or mark refresh token as revoked
   - If using JWT: Add to blacklist/revocation list (Redis recommended)
   - Access tokens can't be revoked (they expire naturally)

2. **Response:**
   - Return 204 No Content
   - Client should delete tokens from storage

**Note:** For prototype, this is optional. Access tokens expire in 15 minutes anyway.

**Error Handling:**
- 401: Invalid JWT
- 204: Success (even if token doesn't exist)

---

### GET `/auth/roles` - Get User Roles

**Purpose:** Return current user's roles from JWT.

**Authentication:** Requires valid JWT.

**Implementation Strategy:**

1. **Extract Roles from JWT:**
   - Roles are in the token claims
   - Parse `roles` or `authorities` claim
   - No database query needed

2. **Response:**
   - Return 200 OK
   - Body: `{ roles: ["USER"] }` or `{ roles: ["USER", "TRAINER"] }`

**Error Handling:**
- 401: Invalid JWT

---

## Security Configuration

**JWT Key Management:**

1. **Generate RSA Key Pair (one-time):**
   - Private key: For signing tokens (keep secret)
   - Public key: For verification (distribute to other services)
   - Store private key in environment variable or secure vault
   - Store as PEM or JKS keystore format

2. **JWT Validation:**
   - All other services will verify JWT signature using public key
   - They don't need to call auth-service for every request
   - Each service validates independently (Resource Server)

**Password Security:**
- Always use BCrypt with strength 10-12
- Never log passwords
- Don't return passwords in any response
- Use prepared statements to prevent SQL injection

**Rate Limiting (Future):**
- Implement rate limiting on login endpoint
- Prevent brute force attacks
- For prototype, not required

---

## Kafka Events

### Published Events

**Topic: `user.registered`**
- Published after successful registration
- Consumed by: user-service (to initialize profile)
- Payload schema:
  ```json
  {
    "userId": "uuid",
    "email": "string",
    "name": "string",
    "occurredAt": "ISO-8601 timestamp"
  }
  ```

**Kafka Configuration:**
- Bootstrap servers from environment variable
- JSON serialization for values
- Key: user UUID (for partitioning)
- Acks: all (ensure durability)
- Enable idempotence

---

## Environment Variables

```
# Database
DATABASE_URL=jdbc:postgresql://db.xxxx.supabase.co:5432/postgres
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=<secret>

# JWT
JWT_PRIVATE_KEY=<RSA private key PEM>
JWT_PUBLIC_KEY=<RSA public key PEM>
JWT_ISSUER=pump-fiction-auth
JWT_ACCESS_TOKEN_EXPIRY=900  # 15 minutes in seconds
JWT_REFRESH_TOKEN_EXPIRY=604800  # 7 days in seconds

# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# Application
SERVER_PORT=8081
SPRING_APPLICATION_NAME=auth-service
```

---

## Testing Strategy

**Unit Tests:**
- Test password hashing/verification
- Test JWT generation and parsing
- Mock repository and Kafka template

**Integration Tests:**
- Use Testcontainers for PostgreSQL
- Test full registration → login flow
- Verify JWT claims
- Test duplicate email rejection

**Test Coverage Focus:**
- Password security (BCrypt)
- JWT token generation and validation
- Email uniqueness constraint
- Error responses

---

## Startup Checklist

1. Ensure `users` table exists in Supabase (run DDL from architecture.md section 4.1)
2. Generate and store RSA key pair for JWT
3. Configure environment variables
4. Test database connection
5. Test Kafka connection
6. Verify `/actuator/health` endpoint
7. Test registration and login flow with Postman
