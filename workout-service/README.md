# Workout Service

Microservice for logging and tracking workout exercises.

## Features

- 🏋️ **Workout Logging**: Log exercises with sets, reps, and weight
- 📊 **Progress Tracking**: Weekly volume summaries for trend analysis
- 🔍 **Flexible Queries**: Filter workouts by date range and exercise name
- 📄 **Pagination**: Efficient data retrieval with page-based navigation
- ✏️ **Updates**: Modify workout details after logging
- 🔒 **JWT Security**: Protected endpoints requiring authentication
- 📚 **API Documentation**: Interactive Swagger UI

## Technology Stack

- **Framework**: Spring Boot 3.5.7
- **Language**: Java 17
- **Security**: Spring Security + JWT (JJWT 0.12.3)
- **Database**: H2 in-memory (development)
- **API Docs**: springdoc-openapi 2.7.0
- **Build Tool**: Maven

## Quick Start

### Start the Service

```powershell
cd workout-service
.\mvnw.cmd spring-boot:run
```

The service will start on **http://localhost:8083**

### API Documentation

Once running, access the Swagger UI:
- **Swagger UI**: http://localhost:8083/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8083/v3/api-docs

## API Endpoints

### Public Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/workouts/health` | Health check |

### Protected Endpoints (Require JWT Token)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/workouts` | Create a new workout log |
| GET | `/workouts` | Get all workouts (paginated, with filters) |
| GET | `/workouts/{id}` | Get workout by ID |
| PATCH | `/workouts/{id}` | Update workout details |
| DELETE | `/workouts/{id}` | Delete a workout |
| GET | `/workouts/summary/weekly` | Get weekly volume summary |

## Usage Examples

### 1. Get JWT Token from Auth Service

First, login to get a JWT token:

```powershell
$login = Invoke-RestMethod -Uri "http://localhost:8081/auth/login" -Method Post -Body (@{
    email = "user@example.com"
    password = "password123"
} | ConvertTo-Json) -ContentType "application/json"

$token = $login.accessToken
$headers = @{ Authorization = "Bearer $token" }
```

### 2. Log a Workout

```powershell
$workout = Invoke-RestMethod -Uri "http://localhost:8083/workouts" -Method Post -Body (@{
    date = "2025-10-30"
    exercise = "Bench Press"
    sets = 3
    reps = 10
    weight = 100.0
} | ConvertTo-Json) -ContentType "application/json" -Headers $headers
```

**Response:**
```json
{
  "id": "uuid",
  "date": "2025-10-30",
  "exercise": "Bench Press",
  "sets": 3,
  "reps": 10,
  "weight": 100.0,
  "createdAt": "2025-10-30T10:30:00",
  "updatedAt": "2025-10-30T10:30:00"
}
```

### 3. Get All Workouts (with filters)

```powershell
# Get workouts from last 7 days
$workouts = Invoke-RestMethod -Uri "http://localhost:8083/workouts?from=2025-10-23&to=2025-10-30&page=0&size=20" -Headers $headers

# Filter by exercise name
$benchPress = Invoke-RestMethod -Uri "http://localhost:8083/workouts?exercise=bench&page=0&size=20" -Headers $headers
```

**Response:**
```json
{
  "content": [
    {
      "id": "uuid",
      "date": "2025-10-30",
      "exercise": "Bench Press",
      "sets": 3,
      "reps": 10,
      "weight": 100.0,
      "createdAt": "2025-10-30T10:30:00",
      "updatedAt": "2025-10-30T10:30:00"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "currentPage": 0,
  "pageSize": 20
}
```

### 4. Update a Workout

```powershell
$updated = Invoke-RestMethod -Uri "http://localhost:8083/workouts/$workoutId" -Method Patch -Body (@{
    sets = 4
    reps = 8
    weight = 110.0
} | ConvertTo-Json) -ContentType "application/json" -Headers $headers
```

### 5. Get Weekly Volume Summary

```powershell
$summary = Invoke-RestMethod -Uri "http://localhost:8083/workouts/summary/weekly?weeks=4" -Headers $headers
```

**Response:**
```json
{
  "userId": "uuid",
  "periodStart": "2025-10-02",
  "periodEnd": "2025-10-30",
  "weeks": [
    {
      "weekStart": "2025-10-27",
      "workoutCount": 4,
      "totalVolume": 12000.0
    },
    {
      "weekStart": "2025-10-20",
      "workoutCount": 3,
      "totalVolume": 9500.0
    }
  ]
}
```

### 6. Delete a Workout

```powershell
Invoke-RestMethod -Uri "http://localhost:8083/workouts/$workoutId" -Method Delete -Headers $headers
```

## Configuration

### application.properties

```properties
# Server
server.port=8083

# Database (H2 in-memory)
spring.datasource.url=jdbc:h2:mem:workoutdb
spring.jpa.hibernate.ddl-auto=update

# JWT (must match auth-service)
jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

## Security

- **JWT Authentication**: All workout endpoints (except health check) require a valid JWT token
- **User Isolation**: Users can only access their own workouts
- **Token Validation**: Tokens are validated using the shared secret with auth-service
- **Session Management**: Stateless (no server-side sessions)

## Database Schema

### Workout Entity

```sql
CREATE TABLE workouts (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    date DATE NOT NULL,
    exercise VARCHAR(255) NOT NULL,
    sets INTEGER NOT NULL,
    reps INTEGER NOT NULL,
    weight DOUBLE NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
```

### Indexes (for performance)

```sql
CREATE INDEX idx_workouts_user_date ON workouts(user_id, date DESC);
CREATE INDEX idx_workouts_exercise ON workouts(exercise);
```

## Validation Rules

- **date**: Cannot be in the future
- **exercise**: Required, max 255 characters
- **sets**: Between 1 and 100
- **reps**: Between 1 and 1000
- **weight**: Between 0 (bodyweight exercises) and 9999 kg

## Testing

### Run All Tests

```powershell
cd d:\Personal_Projects\PumpFiction\PumpFiction
.\TEST_ALL_APIS.ps1
```

### Health Check Only

```powershell
Invoke-RestMethod -Uri "http://localhost:8083/workouts/health"
```

## Development Notes

- **In-Memory Database**: H2 database resets on service restart
- **Data Loss**: All workout data is lost when service stops
- **Production**: Replace H2 with PostgreSQL/MySQL for production
- **Kafka**: Future integration for workout event publishing

## Future Enhancements

- [ ] PostgreSQL database integration
- [ ] Kafka event publishing (workout.logged, workout.updated, workout.deleted)
- [ ] Exercise library with predefined exercises
- [ ] Personal records (PR) tracking
- [ ] Advanced analytics (muscle group breakdown, volume per exercise)
- [ ] Workout templates and routines
- [ ] Rest timer integration
- [ ] 1RM calculator

## Troubleshooting

### Service won't start on port 8083

```powershell
# Check if port is in use
netstat -ano | findstr :8083

# Stop the process if needed
taskkill /PID <process_id> /F
```

### JWT validation fails

Ensure the `jwt.secret` in `application.properties` matches the secret in auth-service.

### 403 Forbidden errors

Make sure you're sending a valid JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

## Support

For issues or questions, refer to:
- **API_STATUS.md**: Complete API documentation
- **TEST_ALL_APIS.ps1**: Comprehensive test examples
- **Swagger UI**: http://localhost:8083/swagger-ui.html
