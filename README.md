# Pump Fiction - Microservices Architecture

A fitness tracking application built with Spring Boot microservices, Kafka event streaming, and JWT authentication.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    Kafka Broker (localhost:9092)            │
│                         Topics:                              │
│                    - user.registered                         │
│                    - test-topic                              │
└──────────────┬─────────────────┬──────────────┬─────────────┘
               │                 │              │
               │                 │              │
   ┌───────────▼──────┐  ┌──────▼─────┐  ┌────▼──────────┐
   │  auth-service    │  │ user-service│  │  kafka-test   │
   │  Port: 8081      │  │ Port: 8082  │  │  Port: 8083   │
   │                  │  │             │  │               │
   │ - Registration   │  │ - Profiles  │  │ - Test Kafka  │
   │ - Login/JWT      │  │ - Goals     │  │ - Producer    │
   │ - Kafka Producer │  │ - Consumer  │  │ - Consumer    │
   └──────────────────┘  └─────────────┘  └───────────────┘
```

## Services

### 1. auth-service (Port 8081)
Authentication and user management service.

**Endpoints:**
- `POST /auth/register` - Register new user
- `POST /auth/login` - Login and get JWT tokens
- `POST /auth/token/refresh` - Refresh access token
- `GET /auth/health` - Health check

**Kafka Events Published:**
- `user.registered` - Published after successful user registration

### 2. user-service (Port 8082)
User profile and fitness goals management.

**Endpoints:**
- `GET /users/{userId}` - Get user profile
- `GET /users/{userId}/goals` - Get user fitness goals
- `PUT /users/{userId}/goals` - Create/update fitness goals
- `GET /users/health` - Health check

**Kafka Events Consumed:**
- `user.registered` - Creates user profile when new user registers

### 3. kafka-test (Port 8083)
Kafka functionality testing service with REST APIs.

**Endpoints:**
- `POST /kafka/send?topic=test-topic&message=Hello` - Send message to Kafka
- `GET /kafka/messages` - Get all received messages
- `DELETE /kafka/messages` - Clear received messages
- `GET /kafka/health` - Health check with message count

## Prerequisites

1. **Java 21 (LTS)**
   - Download: https://adoptium.net/
   - Verify: `java -version`

2. **Apache Kafka**
   - Running on `localhost:9092`
   - Topics will be auto-created

3. **Maven** (included via wrapper)
   - Uses `mvnw` / `mvnw.cmd`

## Quick Start

### Step 1: Start Kafka Broker

Make sure your Kafka broker is running on `localhost:9092`.

**Windows:**
```powershell
cd C:\kafka
.\bin\windows\kafka-server-start.bat .\config\kraft\server.properties
```

**Linux/Mac:**
```bash
cd /path/to/kafka
./bin/kafka-server-start.sh ./config/kraft/server.properties
```

### Step 2: Start All Services

Open **three separate terminals** and run:

**Terminal 1 - auth-service:**
```bash
cd auth-service
.\mvnw.cmd spring-boot:run
```

**Terminal 2 - user-service:**
```bash
cd user-service
.\mvnw.cmd spring-boot:run
```

**Terminal 3 - kafka-test:**
```bash
cd kafka-test
.\mvnw.cmd spring-boot:run
```

Wait for all services to start (look for "Started *Application in X seconds").

### Step 3: Verify Services are Running

Check health endpoints:
```bash
# auth-service
curl http://localhost:8081/auth/health

# user-service
curl http://localhost:8082/users/health

# kafka-test
curl http://localhost:8083/kafka/health
```

## Testing the System

### Test 1: Kafka Functionality (kafka-test)

**1. Send a test message:**
```bash
curl -X POST "http://localhost:8083/kafka/send?topic=test-topic&message=Hello+Kafka"
```

**2. Check received messages:**
```bash
curl http://localhost:8083/kafka/messages
```

**Expected:** You should see the message you just sent.

### Test 2: User Registration & Kafka Event Flow

**1. Register a new user (auth-service):**
```bash
curl -X POST http://localhost:8081/auth/register \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"test@example.com\",\"password\":\"password123\",\"name\":\"Test User\"}"
```

**Expected Response:**
```json
{
  "userId": "some-uuid",
  "email": "test@example.com",
  "name": "Test User",
  "role": "USER",
  "createdAt": "2025-10-30T..."
}
```

**2. Check auth-service logs:**
Look for:
```
✅ [AUTH-SERVICE] Published user.registered event for userId: ...
```

**3. Check user-service logs:**
Look for:
```
📩 [USER-SERVICE] Received user.registered event for userId: ...
✅ [USER-SERVICE] Created user profile for userId: ...
```

**4. Verify user profile was created:**
```bash
curl http://localhost:8082/users/{userId}
```
Replace `{userId}` with the UUID from step 1.

### Test 3: Login & JWT Tokens

**1. Login with the registered user:**
```bash
curl -X POST http://localhost:8081/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"test@example.com\",\"password\":\"password123\"}"
```

**Expected Response:**
```json
{
  "accessToken": "eyJhbGciOiJI...",
  "refreshToken": "eyJhbGciOiJI...",
  "expiresIn": 900,
  "tokenType": "Bearer"
}
```

### Test 4: User Goals Management

**1. Create fitness goals:**
```bash
curl -X PUT http://localhost:8082/users/{userId}/goals \
  -H "Content-Type: application/json" \
  -d "{\"targetWeight\":70.0,\"targetCalories\":2000,\"targetProtein\":150,\"targetCarbs\":200,\"targetFat\":60}"
```

**2. Retrieve goals:**
```bash
curl http://localhost:8082/users/{userId}/goals
```

## API Documentation (Swagger UI)

Each service has interactive API documentation:

- **auth-service:** http://localhost:8081/swagger-ui.html
- **user-service:** http://localhost:8082/swagger-ui.html
- **kafka-test:** http://localhost:8083/swagger-ui.html

## Database Access (H2 Console)

For local development, services use H2 in-memory databases.

**auth-service H2 Console:**
- URL: http://localhost:8081/h2-console
- JDBC URL: `jdbc:h2:mem:authdb`
- Username: `sa`
- Password: (leave empty)

**user-service H2 Console:**
- URL: http://localhost:8082/h2-console
- JDBC URL: `jdbc:h2:mem:userdb`
- Username: `sa`
- Password: (leave empty)

## Troubleshooting

### Kafka Connection Issues

**Problem:** Services can't connect to Kafka

**Solution:**
1. Verify Kafka is running: `netstat -an | findstr 9092`
2. Check Kafka logs for errors
3. Ensure `bootstrap-servers=localhost:9092` in application.properties

### Port Already in Use

**Problem:** `Port 8081/8082/8083 is already in use`

**Solution:**
1. Stop the service using the port
2. Or change the port in `application.properties`:
   ```properties
   server.port=8084
   ```

### Service Startup Failures

**Problem:** Service fails to start with dependency errors

**Solution:**
1. Clean and rebuild:
   ```bash
   .\mvnw.cmd clean install
   ```
2. Delete `.m2` repository cache if needed
3. Check Java version: `java -version` (should be 21)

## Technology Stack

- **Java:** 21 (LTS)
- **Spring Boot:** 3.5.7
- **Spring Kafka:** Integrated
- **Spring Security:** JWT authentication
- **Spring Data JPA:** Database access
- **H2 Database:** Local development
- **PostgreSQL:** Production (configured but not required for local testing)
- **Lombok:** Reduce boilerplate
- **SpringDoc OpenAPI:** API documentation
- **Maven:** Build tool

## Project Structure

```
PumpFiction/
├── auth-service/           # Authentication service
│   ├── src/main/java/
│   │   └── com/pump_fiction/auth_service/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── model/
│   │       ├── dto/
│   │       ├── security/
│   │       ├── kafka/
│   │       └── config/
│   └── src/main/resources/
│       └── application.properties
│
├── user-service/          # User profile & goals service
│   ├── src/main/java/
│   │   └── com/pump_fiction/user_service/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── model/
│   │       ├── dto/
│   │       └── kafka/
│   └── src/main/resources/
│       └── application.properties
│
├── kafka-test/            # Kafka testing service
│   ├── src/main/java/
│   │   └── com/pump_fiction/kafka_test/
│   │       ├── controller/
│   │       ├── service/
│   │       └── model/
│   └── src/main/resources/
│       └── application.properties
│
└── docs/                  # Documentation
    ├── prd.md
    ├── architecture.md
    ├── kafka_impl.md
    └── services/
```

## Future Microservices

Based on the architecture documentation, these services will be added:

- **workout-service** (Port 8084) - Workout logging and tracking
- **nutrition-service** (Port 8085) - Food search and nutrition logs
- **chatbot-service** (Port 8086) - AI fitness guidance
- **trainer-service** (Port 8087) - Trainer discovery and messaging
- **booking-service** (Port 8088) - Trainer booking management
- **marketplace-service** (Port 8089) - Product catalog

## Contributing

When adding new microservices:

1. Follow the existing project structure
2. Use port 808X (next available)
3. Configure Kafka topics in application.properties
4. Add Swagger documentation
5. Include health check endpoint
6. Update this README

## License

Proprietary - MacroHard Team
