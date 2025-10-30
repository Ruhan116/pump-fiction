# Quick Start Guide - Pump Fiction Microservices

## What's Been Built

Three Spring Boot microservices for fitness tracking:

1. **auth-service** (Port 8081) - User authentication & JWT tokens
2. **user-service** (Port 8082) - User profiles & fitness goals
3. **workout-service** (Port 8083) - Workout logging & tracking

## Architecture Highlights

- ✅ **Microservices:** 3 independent services with clear responsibilities
- ✅ **JWT Authentication:** Secure token-based auth (HS512)
- ✅ **Database per Service:** Each service has its own H2 database
- ✅ **RESTful APIs:** All services expose REST endpoints
- ✅ **API Documentation:** Swagger UI for all services
- ✅ **Health Checks:** Monitoring endpoints for each service

## 3-Minute Setup

### 1. Start Services (3 separate terminals)

**Terminal 1 - Auth Service:**
```powershell
cd d:\Personal_Projects\PumpFiction\PumpFiction\auth-service
.\mvnw.cmd spring-boot:run
```

**Terminal 2 - User Service:**
```powershell
cd d:\Personal_Projects\PumpFiction\PumpFiction\user-service
.\mvnw.cmd spring-boot:run
```

**Terminal 3 - Workout Service:**
```powershell
cd d:\Personal_Projects\PumpFiction\PumpFiction\workout-service
.\mvnw.cmd spring-boot:run
```

### 2. Run Automated Tests

```powershell
# Send message
Invoke-RestMethod -Uri "http://localhost:8083/kafka/send?message=Hello" -Method Post

# Verify received
Invoke-RestMethod -Uri "http://localhost:8083/kafka/messages" -Method Get
```

✅ **If you see the message, Kafka is working!**

### 4. Test User Registration Flow (1 minute)

```powershell
# Register user
$user = @{
    email = "test@example.com"
    password = "password123"
    name = "Test User"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8081/auth/register" `
    -Method Post `
    -ContentType "application/json" `
    -Body $user
```

✅ **Check logs:** You should see Kafka event flow between auth-service → user-service

## What Happens Behind the Scenes

```mermaid
sequenceDiagram
    Client->>auth-service: POST /auth/register
    auth-service->>Database: Save user
    auth-service->>Kafka: Publish user.registered
    Kafka->>user-service: Consume event
    user-service->>Database: Create profile
    auth-service->>Client: Return user details
```

## Key Endpoints

### auth-service (8081)
- `POST /auth/register` - Register new user
- `POST /auth/login` - Login (get JWT tokens)
- `POST /auth/token/refresh` - Refresh token
- `GET /auth/health` - Health check

### user-service (8082)
- `GET /users/{id}` - Get user profile
- `GET /users/{id}/goals` - Get fitness goals
- `PUT /users/{id}/goals` - Set/update goals
- `GET /users/health` - Health check

### kafka-test (8083)
- `POST /kafka/send?message=text` - Send test message
- `GET /kafka/messages` - View received messages
- `DELETE /kafka/messages` - Clear messages
- `GET /kafka/health` - Health check

## Swagger UI Access

- http://localhost:8081/swagger-ui.html (auth-service)
- http://localhost:8082/swagger-ui.html (user-service)
- http://localhost:8083/swagger-ui.html (kafka-test)

## H2 Database Console

**auth-service:**
- URL: http://localhost:8081/h2-console
- JDBC: `jdbc:h2:mem:authdb`
- User: `sa` | Password: (empty)

**user-service:**
- URL: http://localhost:8082/h2-console
- JDBC: `jdbc:h2:mem:userdb`
- User: `sa` | Password: (empty)

## Common Issues & Fixes

### Issue: "Port already in use"
```bash
# Find process
netstat -ano | findstr :8081

# Kill process
taskkill /PID <PID> /F
```

### Issue: "Cannot connect to Kafka"
```bash
# Verify Kafka is running
netstat -ano | findstr :9092

# If not running, start it
cd C:\kafka
.\bin\windows\kafka-server-start.bat .\config\kraft\server.properties
```

### Issue: "Build failed"
```bash
# Clean and rebuild
cd <service-dir>
.\mvnw.cmd clean install -DskipTests
```

## Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Language | Java | 21 |
| Framework | Spring Boot | 3.5.7 |
| Messaging | Apache Kafka | Client 3.x |
| Security | Spring Security + JWT | Latest |
| Database | H2 (dev) / PostgreSQL (prod) | Latest |
| API Docs | SpringDoc OpenAPI | 2.3.0 |
| Build Tool | Maven | 3.9.x |

## Project Structure

```
PumpFiction/
├── auth-service/          # Port 8081 - Authentication
│   ├── controller/        # REST endpoints
│   ├── service/           # Business logic
│   ├── repository/        # Data access
│   ├── security/          # JWT & security config
│   ├── kafka/             # Event producers
│   └── model/             # Entities & DTOs
│
├── user-service/          # Port 8082 - User profiles
│   ├── controller/        # REST endpoints
│   ├── service/           # Business logic
│   ├── repository/        # Data access
│   ├── kafka/             # Event consumers
│   └── model/             # Entities & DTOs
│
├── kafka-test/            # Port 8083 - Kafka testing
│   ├── controller/        # REST endpoints
│   ├── service/           # Producer/Consumer
│   └── model/             # Message DTOs
│
└── docs/                  # Architecture docs
```

## Next Steps

1. ✅ **Verify everything works** - Follow TEST_GUIDE.md
2. 📊 **Add more services** - workout, nutrition, chatbot, etc.
3. 🐘 **Switch to PostgreSQL** - Update application.properties
4. 🔐 **Add API Gateway** - Spring Cloud Gateway
5. 🐳 **Dockerize** - Create Dockerfiles
6. ☸️ **Deploy to K8s** - Kubernetes manifests

## Need Help?

- 📖 **Full Testing Guide:** [TEST_GUIDE.md](TEST_GUIDE.md)
- 📖 **Complete README:** [README.md](README.md)
- 📖 **Architecture Docs:** [docs/architecture.md](docs/architecture.md)
- 📖 **Kafka Implementation:** [docs/kafka_impl.md](docs/kafka_impl.md)

---

**You're ready to go!** 🚀 Start with Kafka test, then try user registration.
