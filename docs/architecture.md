# Pump Fiction — Backend Architecture (Spring Boot Microservices)

Version: v0.2  
Date: 2025-10-30  
Author: MacroHard Team

---

## 1) Overview

This document describes the Spring Boot microservice architecture for the Pump Fiction prototype. It lists all services, their APIs, and Kafka messaging details. Payments are intentionally excluded in this prototype.

Core services:
- auth-service — authentication, token issuance
- user-service — user profile and goals
- workout-service — workout logging and summaries
- nutrition-service — food search and nutrition logs
- chatbot-service — AI guidance and chat sessions with LLM
- trainer-service — trainer discovery, availability, and user-trainer messaging
- booking-service — booking requests and confirmations between users and trainers
- marketplace-service — product catalog browsing and search

Optional (future): API gateway/edge, notification-service, analytics-service, search-service, and schema registry.

---

## 2) Tech Stack

### 2.1 Backend Stack

| Category | Technology | Version | Purpose |
|----------|-----------|---------|---------|
| **Language** | Java | 21 (LTS) | Primary backend language |
| **Framework** | Spring Boot | 3.2.x | Microservices framework |
| **Security** | Spring Security | 6.2.x | Authentication & authorization |
| **Data Access** | Spring Data JPA | 3.2.x | ORM and repository pattern |
| **Database** | PostgreSQL | 15.x | Relational database (via Supabase) |
| **Messaging** | Apache Kafka | 3.6.x | Event streaming |
| **Build Tool** | Maven | 3.9.x | Dependency management |
| **API Docs** | SpringDoc OpenAPI | 2.3.x | API documentation (Swagger UI) |

### 2.2 External Services

| Service | Purpose | API/SDK |
|---------|---------|---------|
| **Supabase** | PostgreSQL hosting, auth support | PostgreSQL JDBC driver |
| **OpenAI** | LLM for chatbot (GPT-4o-mini) | OpenAI Java SDK or REST API |
| **Open Food Facts** | Food database for nutrition search | REST API (public) |
| **Render/Railway** | Backend service hosting | Container deployment |

### 2.3 Development Tools

| Tool | Purpose |
|------|---------|
| **Docker** | Local Kafka and service containerization |
| **Postman/Swagger** | API testing |
| **JUnit 5** | Unit testing framework |
| **Mockito** | Mocking framework for tests |

---

## 3) API Catalogue by Service

Conventions:
- All endpoints are prefixed by the service context path, e.g. `auth-service` exposes `/auth/*`. In deployment, an API gateway may rewrite paths or aggregate under a unified domain.
- All responses are JSON. Auth uses JWT Bearer tokens.
- Pagination via `page`, `size`; filtering via query params.

### 3.1 auth-service (base: `/auth`)
- POST `/register` — Create account. Body: `{ email, password, name }`. 201 Created.
- POST `/login` — Exchange credentials for JWT. Body: `{ email, password }`. 200 OK `{ accessToken, refreshToken }`.
- POST `/token/refresh` — Refresh access token. Body: `{ refreshToken }`. 200 OK.
- GET `/me` — Get current user profile (via JWT). 200 OK.
- POST `/logout` — Invalidate refresh token (best-effort). 204 No Content.

Roles & issuance
- GET `/roles` — Return roles for current principal derived from JWT. 200 OK `{ roles:["USER","TRAINER"] }`.
- Supported roles: `ADMIN`, `TRAINER`, `USER`.
- Default registration assigns `USER`. `TRAINER` requires verification/upgrade by an administrator. `ADMIN` is seeded out-of-band.
- JWT contains roles claim (e.g., `roles` or `authorities`) used by downstream services via Spring Security Resource Server.

### 3.2 user-service (base: `/users`)
- GET `/{userId}` — Get user profile. 200 OK.
- PATCH `/{userId}` — Update profile fields (name, gender, age, weight, height). 200 OK.
- GET `/{userId}/goals` — Get user goals (weight, nutrition). 200 OK.
- PUT `/{userId}/goals` — Upsert user goals. 200 OK.

### 3.3 workout-service (base: `/workouts`)
- POST `/` — Create workout log. Body: `{ date, exercise, sets, reps, weight }`. 201 Created.
- GET `/` — List workouts (filter `from`, `to`, `exercise`). 200 OK (paginated).
- GET `/{id}` — Get workout by id. 200 OK.
- PATCH `/{id}` — Update workout. 200 OK.
- DELETE `/{id}` — Delete workout. 204 No Content.
- GET `/summary/weekly` — Weekly volume summary. 200 OK.

### 3.4 nutrition-service (base: `/nutrition`)
- GET `/foods/search` — Search foods: `q` query param. 200 OK list.
- POST `/logs` — Add nutrition log. Body: `{ foodId, quantity, date }`. 201 Created.
- GET `/logs` — List nutrition logs (filter by `date`, `from`, `to`). 200 OK.
- DELETE `/logs/{id}` — Remove nutrition log. 204 No Content.
- GET `/summary/daily` — Get daily nutrition summary (total calories, macros). Query: `date`. 200 OK.

**Note:** Goals (weight and nutrition targets) are managed via user-service `/users/{userId}/goals` endpoints, not nutrition-service.

### 3.5 chatbot-service (base: `/chatbot`)
- POST `/sessions` — Start chatbot session. Body: `{ context? }`. 201 Created `{ sessionId }`.
- POST `/sessions/{sessionId}/messages` — Send user message. Body: `{ role:"user", content }`. 200 OK `{ answer }`.
- GET `/sessions/{sessionId}` — Retrieve session transcript (paginated). 200 OK.

### 3.6 trainer-service (base: `/trainers`)
- GET `/` — Browse trainers; filters: `specialization`, `ratingMin`, `q`. 200 OK (paginated).
- GET `/{trainerId}` — Trainer profile. 200 OK.
- GET `/{trainerId}/availability` — Availability slots with range `from`, `to`. 200 OK.
- GET `/{trainerId}/messages` — List user↔trainer messages for the authenticated user. 200 OK (paginated).
- POST `/{trainerId}/messages` — Send message to trainer. Body: `{ content }`. 201 Created.
 - PUT `/{trainerId}/availability` — Update availability slots (TRAINER-only for own `trainerId`). Body: `{ slots:[{ start, end }...] }`. 200 OK.
 - PATCH `/{trainerId}` — Update own trainer profile (TRAINER-only). 200 OK.

### 3.7 booking-service (base: `/bookings`)
- POST `/` — Create booking request. Body: `{ trainerId, startTime, endTime, notes? }`. 201 Created `{ bookingId, status:"REQUESTED" }`.
- GET `/{bookingId}` — Get booking details. 200 OK.
- PATCH `/{bookingId}` — Update booking status. Body: `{ action:"CONFIRM"|"CANCEL" }`. 200 OK. Rules: only the assigned TRAINER may `CONFIRM`; `CANCEL` allowed by USER (owner) or TRAINER.
- GET `/` — List bookings by filter: `userId`, `trainerId`, `status`, `from`, `to`. 200 OK (paginated).

### 3.8 marketplace-service (base: `/marketplace`)
- GET `/products` — List products; filters: `q`, `category`, `sort`. 200 OK (paginated).
- GET `/products/{productId}` — Product details. 200 OK.
- GET `/categories` — List categories. 200 OK.
 - POST `/products` — Create product (ADMIN-only). 201 Created.
 - PATCH `/products/{productId}` — Update product (ADMIN-only). 200 OK.
 - DELETE `/products/{productId}` — Delete product (ADMIN-only). 204 No Content.

---

## 3.9 Standard Error Response Format

All services return errors in a consistent JSON format to facilitate client-side error handling.

**Error Response Structure:**
```json
{
  "timestamp": "2025-10-30T14:23:45.123Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for object='workoutRequest'",
  "path": "/workouts",
  "errors": [
    {
      "field": "sets",
      "rejectedValue": -1,
      "message": "must be greater than 0"
    },
    {
      "field": "date",
      "rejectedValue": null,
      "message": "must not be null"
    }
  ]
}
```

**HTTP Status Codes:**

| Code | Usage |
|------|-------|
| **200 OK** | Successful GET, PATCH requests |
| **201 Created** | Successful POST creating new resource |
| **204 No Content** | Successful DELETE or operation with no response body |
| **400 Bad Request** | Validation errors, malformed requests |
| **401 Unauthorized** | Missing or invalid JWT token |
| **403 Forbidden** | Valid token but insufficient permissions (RBAC) |
| **404 Not Found** | Resource doesn't exist |
| **409 Conflict** | Duplicate resource (e.g., email already exists) |
| **422 Unprocessable Entity** | Business logic validation failure |
| **429 Too Many Requests** | Rate limit exceeded (future) |
| **500 Internal Server Error** | Unexpected server errors |
| **503 Service Unavailable** | Downstream service unavailable |

**Spring Boot Exception Handler Example:**
```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidationException(MethodArgumentNotValidException ex) {
        var errors = ex.getBindingResult().getFieldErrors().stream()
            .map(err -> new FieldError(err.getField(), err.getRejectedValue(), err.getDefaultMessage()))
            .collect(Collectors.toList());

        return ErrorResponse.builder()
            .timestamp(Instant.now())
            .status(400)
            .error("Bad Request")
            .message("Validation failed")
            .path(getCurrentRequestPath())
            .errors(errors)
            .build();
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse handleAccessDenied(AccessDeniedException ex) {
        return ErrorResponse.builder()
            .timestamp(Instant.now())
            .status(403)
            .error("Forbidden")
            .message("Insufficient permissions for this operation")
            .path(getCurrentRequestPath())
            .build();
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleGenericException(Exception ex) {
        log.error("Unexpected error", ex);
        return ErrorResponse.builder()
            .timestamp(Instant.now())
            .status(500)
            .error("Internal Server Error")
            .message("An unexpected error occurred")
            .path(getCurrentRequestPath())
            .build();
    }
}
```

**Validation Example:**
```java
@PostMapping
public ResponseEntity<WorkoutResponse> createWorkout(@Valid @RequestBody WorkoutRequest request) {
    // Spring automatically validates and throws MethodArgumentNotValidException
    var workout = workoutService.create(request);
    return ResponseEntity.status(201).body(workout);
}

// DTO with validation annotations
public record WorkoutRequest(
    @NotNull LocalDate date,
    @NotBlank String exercise,
    @Min(1) Integer sets,
    @Min(1) Integer reps,
    @Min(0) Double weight
) {}
```

---

## 4) Data Ownership (Prototype)

Each service owns its schema in PostgreSQL. For the prototype, a shared DB instance (Supabase) with per-service schemas is acceptable.
- user-service: `users`
- workout-service: `workouts`
- nutrition-service: `foods`, `nutrition_logs`
- trainer-service: `trainers`
- marketplace-service: `products`
- booking-service: `bookings` (new; see below)

Suggested additional tables for new capabilities:
- booking-service: `bookings(id, user_id, trainer_id, start_time, end_time, status, notes, created_at)`
- trainer-service: `messages(id, user_id, trainer_id, content, created_at)`

---

## 4.1) Complete Database Schema (DDL)

This section provides the complete table definitions for the prototype. For production, consider using schema versioning tools like Flyway or Liquibase.

### users (user-service schema)
```sql
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    gender VARCHAR(20),
    age INTEGER CHECK (age >= 13 AND age <= 120),
    weight DECIMAL(5,2) CHECK (weight > 0),
    height DECIMAL(5,2) CHECK (height > 0),
    role VARCHAR(20) NOT NULL DEFAULT 'USER' CHECK (role IN ('USER', 'TRAINER', 'ADMIN')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
```

### goals (user-service schema)
```sql
CREATE TABLE goals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    target_weight DECIMAL(5,2),
    target_calories INTEGER,
    target_protein INTEGER,
    target_carbs INTEGER,
    target_fat INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id)
);
```

### workouts (workout-service schema)
```sql
CREATE TABLE workouts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    date DATE NOT NULL,
    exercise VARCHAR(255) NOT NULL,
    sets INTEGER NOT NULL CHECK (sets > 0),
    reps INTEGER NOT NULL CHECK (reps > 0),
    weight DECIMAL(6,2) CHECK (weight >= 0),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_workouts_user_date ON workouts(user_id, date DESC);
CREATE INDEX idx_workouts_exercise ON workouts(exercise);
```

### foods (nutrition-service schema)
```sql
CREATE TABLE foods (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    calories INTEGER NOT NULL CHECK (calories >= 0),
    protein DECIMAL(5,2) NOT NULL CHECK (protein >= 0),
    carbs DECIMAL(5,2) NOT NULL CHECK (carbs >= 0),
    fat DECIMAL(5,2) NOT NULL CHECK (fat >= 0),
    source VARCHAR(50) DEFAULT 'INTERNAL',
    external_id VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_foods_name ON foods(name);
CREATE INDEX idx_foods_external_id ON foods(external_id) WHERE external_id IS NOT NULL;
```

### nutrition_logs (nutrition-service schema)
```sql
CREATE TABLE nutrition_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    food_id UUID NOT NULL REFERENCES foods(id) ON DELETE RESTRICT,
    quantity DECIMAL(6,2) NOT NULL CHECK (quantity > 0),
    date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_nutrition_logs_user_date ON nutrition_logs(user_id, date DESC);
CREATE INDEX idx_nutrition_logs_food ON nutrition_logs(food_id);
```

### trainers (trainer-service schema)
```sql
CREATE TABLE trainers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    bio TEXT,
    specialization VARCHAR(255),
    rating DECIMAL(3,2) DEFAULT 0.0 CHECK (rating >= 0 AND rating <= 5),
    rating_count INTEGER DEFAULT 0 CHECK (rating_count >= 0),
    verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_trainers_specialization ON trainers(specialization);
CREATE INDEX idx_trainers_rating ON trainers(rating DESC);
CREATE INDEX idx_trainers_verified ON trainers(verified) WHERE verified = TRUE;
```

### trainer_availability (trainer-service schema)
```sql
CREATE TABLE trainer_availability (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    trainer_id UUID NOT NULL REFERENCES trainers(id) ON DELETE CASCADE,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    is_booked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (end_time > start_time)
);

CREATE INDEX idx_availability_trainer_time ON trainer_availability(trainer_id, start_time);
```

### messages (trainer-service schema)
```sql
CREATE TABLE messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    trainer_id UUID NOT NULL REFERENCES trainers(id) ON DELETE CASCADE,
    sender_type VARCHAR(20) NOT NULL CHECK (sender_type IN ('USER', 'TRAINER')),
    content TEXT NOT NULL,
    read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_messages_user_trainer ON messages(user_id, trainer_id, created_at DESC);
CREATE INDEX idx_messages_trainer ON messages(trainer_id, created_at DESC);
CREATE INDEX idx_messages_unread ON messages(trainer_id, read) WHERE read = FALSE;
```

### bookings (booking-service schema)
```sql
CREATE TABLE bookings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    trainer_id UUID NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'REQUESTED' CHECK (status IN ('REQUESTED', 'CONFIRMED', 'CANCELLED', 'COMPLETED')),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (end_time > start_time)
);

CREATE INDEX idx_bookings_user ON bookings(user_id, created_at DESC);
CREATE INDEX idx_bookings_trainer ON bookings(trainer_id, start_time);
CREATE INDEX idx_bookings_status ON bookings(status, start_time);
```

### products (marketplace-service schema)
```sql
CREATE TABLE products (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    image_url VARCHAR(500),
    available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_name ON products(name);
CREATE INDEX idx_products_available ON products(available) WHERE available = TRUE;
```

### chatbot_sessions (chatbot-service schema)
```sql
CREATE TABLE chatbot_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    context JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_active TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_sessions_user ON chatbot_sessions(user_id, created_at DESC);
```

### chatbot_messages (chatbot-service schema)
```sql
CREATE TABLE chatbot_messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id UUID NOT NULL REFERENCES chatbot_sessions(id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL CHECK (role IN ('user', 'assistant', 'system')),
    content TEXT NOT NULL,
    tokens_used INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_messages_session ON chatbot_messages(session_id, created_at);
```

---

## 5) Kafka Messaging Design

Kafka is used for loose coupling, background processing, notifications, and analytics. All services use JSON serialization.

### 5.1 Common Kafka Setup (applies to all services)

Dependencies (Maven):
```xml
<dependency>
  <groupId>org.springframework.kafka</groupId>
  <artifactId>spring-kafka</artifactId>
</dependency>
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Application properties:
```properties
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer
spring.kafka.consumer.key-deserializer=org.apache.kafka.common.serialization.StringDeserializer
spring.kafka.consumer.value-deserializer=org.springframework.kafka.support.serializer.JsonDeserializer
spring.kafka.consumer.properties.spring.json.trusted.packages=*
# Reliability & performance (tune per service)
spring.kafka.producer.acks=all
spring.kafka.producer.enable-idempotence=true
spring.kafka.producer.compression-type=snappy
spring.kafka.listener.ack-mode=record
```

Error handling & DLT (shared bean example):
```java
@Configuration
public class KafkaConfig {
  @Bean
  public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
      ConsumerFactory<String, Object> cf, KafkaTemplate<String, Object> template) {
    var factory = new ConcurrentKafkaListenerContainerFactory<String, Object>();
    factory.setConsumerFactory(cf);
    factory.setCommonErrorHandler(new DefaultErrorHandler(
        new DeadLetterPublishingRecoverer(template, (rec, ex) -> new TopicPartition(rec.topic()+".DLT", rec.partition())),
        new FixedBackOff(1000L, 3)
    ));
    return factory;
  }
}
```

Topic naming conventions:
- `<domain>.<event>` for events (e.g., `user.registered`, `workout.logged`).
- `<domain>.commands` for command-like messages when needed.
- Use keys for partitioning by `userId` or `trainerId` to keep ordering within a user’s stream.

### 5.2 Service-specific Topics, Producers, Consumers

Below are the topics each service produces/consumes and representative event schemas.

#### auth-service
- Produces:
  - `user.registered` — after successful registration
    - Schema: `{ "userId": "uuid", "email": "string", "name": "string", "occurredAt": "ISO-8601" }`
- Consumes: none (prototype)

Producer example:
```java
@Service
public class AuthEvents {
  public AuthEvents(KafkaTemplate<String, Object> template) { this.template = template; }
  private final KafkaTemplate<String, Object> template;
  public void publishUserRegistered(User u) {
    var evt = Map.of("userId", u.id(), "email", u.email(), "name", u.name(), "occurredAt", Instant.now().toString());
    template.send("user.registered", u.id(), evt);
  }
}
```

#### user-service
- Consumes:
  - `user.registered` — initialize profile and defaults
- Produces:
  - `user.profile.updated` — on profile changes
    - `{ "userId": "uuid", "fields": {"weight": 82}, "occurredAt": "ISO-8601" }`

Listener example:
```java
@Service
public class UserRegisteredListener {
  @KafkaListener(topics = "user.registered", groupId = "user-service")
  public void onUserRegistered(Map<String, Object> payload) {
    // create profile, set defaults
  }
}
```

#### workout-service
- Produces:
  - `workout.logged` — on create
  - `workout.updated` — on update
  - `workout.deleted` — on delete
  - Schema (logged): `{ "workoutId": "uuid", "userId": "uuid", "date": "ISO", "exercise": "string", "sets": 3, "reps": 10, "weight": 50 }`
- Consumes: (optional future) `user.deleted`

#### nutrition-service
- Produces:
  - `nutrition.logged` — when a nutrition log is added
    - `{ "logId": "uuid", "userId": "uuid", "foodId": "id", "quantity": 100, "date": "ISO" }`
  - `nutrition.goals.updated`
- Consumes:
  - (optional) `foods.sync` — if syncing from external API into internal table

#### chatbot-service
- Produces:
  - `chatbot.asked` — user asked LLM
  - `chatbot.answered` — answer delivered (for analytics)
- Consumes: none (prototype uses direct OpenAI call)

#### trainer-service
- Produces:
  - `trainer.profile.viewed` — for analytics
  - `trainer.message.created` — when a user sends a message to a trainer
    - `{ "messageId":"uuid", "userId":"uuid", "trainerId":"uuid", "content":"...", "createdAt":"ISO" }`
- Consumes:
  - `booking.confirmed` — to update trainer calendars or trigger notifications

#### booking-service
- Produces:
  - `booking.requested` — on request creation
  - `booking.confirmed` — when trainer confirms
  - `booking.cancelled` — when cancelled
  - Example: `{ "bookingId":"uuid", "userId":"uuid", "trainerId":"uuid", "startTime":"ISO", "endTime":"ISO", "status":"CONFIRMED" }`
- Consumes:
  - (optional) `trainer.availability.updated`

#### marketplace-service
- Produces:
  - `product.viewed` — on product detail view (analytics)
  - `product.changed` — on admin create/update/delete
    - `{ "productId":"uuid", "operation":"CREATE|UPDATE|DELETE", "actorId":"uuid", "occurredAt":"ISO" }`
- Consumes: none (prototype)

---

## 6) Service Wiring and Security

### 6.1 Authentication Flow

**Registration & Login:**
1. User registers via auth-service POST `/auth/register`
2. Password hashed using BCrypt (strength 12) before storage
3. Login via POST `/auth/login` returns JWT access token + refresh token
4. Access token expires in 15 minutes, refresh token in 7 days
5. Token refresh via POST `/auth/token/refresh`

**JWT Structure:**
```json
{
  "sub": "user-uuid",
  "email": "user@example.com",
  "roles": ["USER"],
  "iat": 1234567890,
  "exp": 1234568790
}
```

**JWT Configuration:**
- Algorithm: RS256 (RSA with SHA-256)
- Issuer: `pump-fiction-auth`
- Private key for signing (auth-service only)
- Public key distributed for verification (all services)

### 6.2 Authorization (RBAC)

All services enforce role-based access control via Spring Security method annotations:

**Role Hierarchy:**
- `ADMIN` - Full system access, manage products, verify trainers
- `TRAINER` - Manage own profile/availability, respond to bookings/messages
- `USER` - Basic features (workouts, nutrition, bookings, marketplace browsing)

**Spring Security Configuration:**
```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
                jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/auth/register", "/auth/login").permitAll()
                .anyRequest().authenticated()
            );
        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        var converter = new JwtAuthenticationConverter();
        var grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthoritiesClaimName("roles");
        grantedAuthoritiesConverter.setAuthorityPrefix("ROLE_");
        converter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        return converter;
    }
}
```

**Method-Level Security Examples:**
```java
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> createProduct(...) { ... }

@PreAuthorize("hasRole('TRAINER') and #trainerId == authentication.principal.claims['sub']")
public ResponseEntity<?> updateAvailability(UUID trainerId, ...) { ... }

@PreAuthorize("hasAnyRole('USER','TRAINER')")
public ResponseEntity<?> createBooking(...) { ... }
```

### 6.3 Security Best Practices

**Password Security:**
- BCrypt with strength 12 for all password hashing
- Minimum password length: 8 characters
- No password in logs or error messages

**API Security:**
- All endpoints use HTTPS in production (TLS 1.3)
- CORS configured per service (restrict origins in production)
- Rate limiting via Spring Cloud Gateway or nginx (prototype: not enforced)

**Data Protection:**
- No sensitive data (passwords, tokens) in Kafka messages
- PII (email, name) excluded from analytics events
- Database connections use SSL in production

**Input Validation:**
- All inputs validated using Bean Validation (JSR-380)
- SQL injection prevented via JPA parameterized queries
- XSS prevention via JSON serialization (no HTML rendering)

**Secrets Management:**
- Local dev: application-local.properties (not committed)
- Production: Environment variables or Render/Railway secret management
- Never hardcode API keys or database credentials

---

## 6.4) External Integrations

### OpenAI API (chatbot-service)

**Purpose:** Power the AI chatbot with GPT-4o-mini for fitness guidance and app navigation help.

**Setup:**
```properties
# application.properties
openai.api.key=${OPENAI_API_KEY}
openai.api.model=gpt-4o-mini
openai.api.base-url=https://api.openai.com/v1
openai.api.timeout=30000
openai.api.max-tokens=500
```

**Maven Dependency:**
```xml
<dependency>
    <groupId>com.theokanning.openai-gpt3-java</groupId>
    <artifactId>service</artifactId>
    <version>0.18.2</version>
</dependency>
```

**Usage Pattern:**
```java
@Service
public class ChatbotService {
    private final OpenAiService openAiService;

    public ChatbotService(@Value("${openai.api.key}") String apiKey) {
        this.openAiService = new OpenAiService(apiKey, Duration.ofSeconds(30));
    }

    public String chat(String sessionId, String userMessage) {
        var messages = List.of(
            new ChatMessage("system", "You are a fitness and nutrition assistant. Provide helpful guidance but always disclaim medical advice."),
            new ChatMessage("user", userMessage)
        );

        var request = ChatCompletionRequest.builder()
            .model("gpt-4o-mini")
            .messages(messages)
            .maxTokens(500)
            .temperature(0.7)
            .build();

        return openAiService.createChatCompletion(request)
            .getChoices().get(0).getMessage().getContent();
    }
}
```

**Cost Management:**
- GPT-4o-mini: ~$0.15 per 1M input tokens, ~$0.60 per 1M output tokens
- Set max tokens to 500 to control costs
- Track token usage in `chatbot_messages.tokens_used` column

**Error Handling:**
- Rate limit (429): Implement exponential backoff
- API errors (5xx): Return fallback message to user
- Network timeout: Set 30s timeout, log and notify user

**Medical Disclaimer:**
Always prepend system message: "Provide helpful fitness guidance but disclaim medical advice. Recommend consulting healthcare professionals for medical concerns."

---

### Open Food Facts API (nutrition-service)

**Purpose:** Search and import food nutrition data for user logging.

**API Details:**
- Base URL: `https://world.openfoodfacts.org/api/v2`
- Authentication: None (public API)
- Rate Limit: Respect User-Agent requirement, be polite

**Search Endpoint:**
```
GET https://world.openfoodfacts.org/cgi/search.pl?search_terms={query}&search_simple=1&action=process&json=1&page_size=20
```

**Response Structure:**
```json
{
  "products": [
    {
      "product_name": "Banana",
      "nutriments": {
        "energy-kcal_100g": 89,
        "proteins_100g": 1.1,
        "carbohydrates_100g": 22.8,
        "fat_100g": 0.3
      },
      "code": "0000000000000"
    }
  ]
}
```

**Integration Pattern:**
```java
@Service
public class FoodSearchService {
    private final RestTemplate restTemplate;
    private static final String API_BASE = "https://world.openfoodfacts.org/cgi/search.pl";

    public List<FoodDto> searchFoods(String query) {
        var url = UriComponentsBuilder.fromHttpUrl(API_BASE)
            .queryParam("search_terms", query)
            .queryParam("search_simple", 1)
            .queryParam("action", "process")
            .queryParam("json", 1)
            .queryParam("page_size", 20)
            .build().toUriString();

        var response = restTemplate.getForObject(url, OpenFoodFactsResponse.class);

        return response.getProducts().stream()
            .map(this::mapToFoodDto)
            .collect(Collectors.toList());
    }

    private FoodDto mapToFoodDto(ProductDto product) {
        return new FoodDto(
            product.getProductName(),
            (int) product.getNutriments().get("energy-kcal_100g"),
            product.getNutriments().get("proteins_100g"),
            product.getNutriments().get("carbohydrates_100g"),
            product.getNutriments().get("fat_100g"),
            product.getCode()
        );
    }
}
```

**Caching Strategy:**
- Cache search results in Redis (prototype: optional)
- Import frequently used foods to local `foods` table
- Set `source='OPEN_FOOD_FACTS'` and store `external_id` (product code)

**User-Agent Requirement:**
```properties
spring.http.user-agent=PumpFiction/0.2 (contact@pumpfiction.app)
```

**Error Handling:**
- API unavailable: Fall back to local foods table only
- Malformed data: Skip products with missing nutriment data
- Empty results: Inform user, suggest manual entry

---

## 7) Observability & Ops

- Metrics: Micrometer + Prometheus; include Kafka metrics and HTTP latencies.
- Logging: JSON logs with request IDs; include Kafka record metadata on consumers.
- Tracing: OpenTelemetry for cross-service and Kafka spans where feasible.
- Health: Spring Boot Actuator `/actuator/health` per service.

---

## 7.1) Testing Strategy (Prototype)

**Coverage Goal:** Minimum 70% unit test coverage per PRD requirement.

### Testing Frameworks

**Maven Dependencies:**
```xml
<dependencies>
    <!-- JUnit 5 -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>

    <!-- Mockito (included in spring-boot-starter-test) -->

    <!-- AssertJ (included in spring-boot-starter-test) -->

    <!-- Testcontainers for integration tests -->
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>postgresql</artifactId>
        <version>1.19.3</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>kafka</artifactId>
        <version>1.19.3</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### Test Types

**1. Unit Tests**
- Location: `src/test/java` (same package as source)
- Naming: `*Test.java` (e.g., `WorkoutServiceTest.java`)
- Scope: Service layer, business logic, utilities
- Mock all dependencies (repositories, external APIs, Kafka)

```java
@ExtendWith(MockitoExtension.class)
class WorkoutServiceTest {
    @Mock private WorkoutRepository workoutRepository;
    @Mock private KafkaTemplate<String, Object> kafkaTemplate;
    @InjectMocks private WorkoutService workoutService;

    @Test
    void createWorkout_validInput_returnsWorkout() {
        var request = new WorkoutRequest(LocalDate.now(), "Squat", 3, 10, 100.0);
        var workout = new Workout(UUID.randomUUID(), request);

        when(workoutRepository.save(any())).thenReturn(workout);

        var result = workoutService.create(request);

        assertThat(result).isNotNull();
        verify(workoutRepository).save(any());
        verify(kafkaTemplate).send(eq("workout.logged"), any(), any());
    }
}
```

**2. Integration Tests**
- Location: `src/test/java` with `@SpringBootTest`
- Naming: `*IntegrationTest.java`
- Scope: Full service with real database (Testcontainers)
- Test REST endpoints, database interactions, Kafka producers/consumers

```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Testcontainers
class WorkoutControllerIntegrationTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
        .withDatabaseName("testdb");

    @Autowired private TestRestTemplate restTemplate;
    @Autowired private WorkoutRepository workoutRepository;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    void createWorkout_returnsCreated() {
        var request = new WorkoutRequest(LocalDate.now(), "Deadlift", 5, 5, 150.0);

        var response = restTemplate.postForEntity("/workouts", request, WorkoutResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(workoutRepository.findAll()).hasSize(1);
    }
}
```

**3. API Contract Tests (optional for prototype)**
- Use Spring REST Docs or Swagger validation
- Generate OpenAPI spec from tests

### Test Execution

**Run all tests:**
```bash
mvn test
```

**Run with coverage (JaCoCo):**
```bash
mvn clean test jacoco:report
```

**Coverage report location:**
```
target/site/jacoco/index.html
```

### Testing Best Practices (Prototype)

- **Unit tests:** Fast, isolated, no external dependencies
- **Integration tests:** Use Testcontainers for PostgreSQL and Kafka
- **Mock external APIs:** OpenAI and Open Food Facts should be mocked in tests
- **Test data:** Use factories or builders for test objects
- **Assertions:** Prefer AssertJ for readability
- **Coverage:** Focus on service layer and critical business logic
- **CI:** Tests run automatically on every commit (via Render/Railway CI)

---

## 8) Deployment & Infrastructure (Prototype)

### Hosting Services

**Backend Services:**
- **Platform:** Render or Railway (containerized deployment)
- **Instances:** One instance per service (8 services total)
- **Pricing:** Render free tier for prototypes, upgrade to paid for production

**Database:**
- **Provider:** Supabase (managed PostgreSQL 15)
- **Plan:** Free tier (500MB database, 2GB bandwidth)
- **Connection:** SSL required, connection pooling via PgBouncer

**Message Broker:**
- **Kafka:** Upstash Kafka (serverless) or self-hosted on Render
- **Alternative:** For prototype, consider using PostgreSQL-based queue (pg_notify) to simplify

**Frontend (Flutter):**
- Built APKs deployed via Google Play Console (Android)
- IPA deployed via TestFlight / App Store Connect (iOS)

### Deployment Process

**1. Docker Setup (per service):**
```dockerfile
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**2. Render Configuration (`render.yaml`):**
```yaml
services:
  - type: web
    name: auth-service
    env: docker
    dockerfilePath: ./auth-service/Dockerfile
    envVars:
      - key: DATABASE_URL
        fromDatabase:
          name: pumpfiction-db
          property: connectionString
      - key: JWT_PRIVATE_KEY
        sync: false
      - key: KAFKA_BOOTSTRAP_SERVERS
        value: kafka.upstash.io:9092

  - type: web
    name: user-service
    env: docker
    dockerfilePath: ./user-service/Dockerfile
    # ... similar config

databases:
  - name: pumpfiction-db
    databaseName: pumpfiction
    plan: free
```

**3. Environment Variables (per service):**
```properties
# Database
DATABASE_URL=jdbc:postgresql://db.xxxx.supabase.co:5432/postgres
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=${SUPABASE_PASSWORD}

# Security
JWT_PRIVATE_KEY=${JWT_PRIVATE_KEY}
JWT_PUBLIC_KEY=${JWT_PUBLIC_KEY}

# Kafka
KAFKA_BOOTSTRAP_SERVERS=${KAFKA_SERVERS}

# External APIs
OPENAI_API_KEY=${OPENAI_KEY}
```

**4. Deployment Steps:**
1. Push code to GitHub
2. Render/Railway auto-deploys on commit (CI/CD)
3. Run database migrations (manual for prototype)
4. Verify health endpoints: `https://auth-service.onrender.com/actuator/health`

### Service URLs (Example)

```
https://pumpfiction-auth.onrender.com/auth/*
https://pumpfiction-user.onrender.com/users/*
https://pumpfiction-workout.onrender.com/workouts/*
https://pumpfiction-nutrition.onrender.com/nutrition/*
https://pumpfiction-chatbot.onrender.com/chatbot/*
https://pumpfiction-trainer.onrender.com/trainers/*
https://pumpfiction-booking.onrender.com/bookings/*
https://pumpfiction-marketplace.onrender.com/marketplace/*
```

### Database Setup (Supabase)

1. Create project on supabase.com
2. Copy connection string from Settings → Database
3. Run DDL scripts from section 4.1 via Supabase SQL Editor
4. Configure connection pooling (PgBouncer mode: Transaction)

### Kafka Setup Options

**Option 1: Upstash Kafka (Recommended for prototype)**
- Serverless Kafka, pay-as-you-go
- Free tier: 10K messages/day
- No infrastructure management

**Option 2: Self-hosted on Render**
- Use separate Render service for Kafka
- Requires persistent disk (paid plan)
- More complex but full control

**Option 3: Simplify with PostgreSQL Queue (prototype shortcut)**
- Use PostgreSQL LISTEN/NOTIFY for events
- Simpler for prototype, no Kafka needed
- Trade-off: Less scalable, acceptable for prototype

### CI/CD Pipeline

Render/Railway provides automatic deployments:
1. Commit to `main` branch
2. Platform builds Docker image
3. Runs health checks
4. Deploys if successful
5. Rollback on failure

For tests in CI:
```yaml
# GitHub Actions (optional)
name: CI
on: [push]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '21'
      - run: mvn clean test
```

---

## 9) Local Development Notes

- Start Kafka on `localhost:9092` (see `docs/kafka_impl.md` for Windows commands and details).
- Start consumer-like services first when testing events.
- Use Swagger UI per service (if `springdoc-openapi` is included) for quick manual tests.

---

## 10) Acceptance Notes (Prototype)

- Booking flow: REQUESTED → CONFIRMED or CANCELLED; events emitted at each transition.
- Trainer messaging: text-first in trainer-service; messages persisted and emitted to Kafka for analytics/notifications.
- No payment operations are present; any payment-related endpoints must return 501 Not Implemented in prototype.
