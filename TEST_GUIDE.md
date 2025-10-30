# Testing Guide - Pump Fiction Microservices

## Complete End-to-End Testing Workflow

### Prerequisites Checklist
- [ ] Java 21 installed (`java -version`)
- [ ] Kafka broker running on `localhost:9092`
- [ ] All three services built successfully
- [ ] Three terminal windows ready

---

## Phase 1: Build All Services

Run these commands in the project root:

```bash
# Build auth-service
cd auth-service
.\mvnw.cmd clean package -DskipTests
cd ..

# Build user-service
cd user-service
.\mvnw.cmd clean package -DskipTests
cd ..

# Build kafka-test
cd kafka-test
.\mvnw.cmd clean package -DskipTests
cd ..
```

**Expected:** All builds should succeed with `BUILD SUCCESS`

---

## Phase 2: Start Services

### Terminal 1 - Start kafka-test (Port 8083)
```bash
cd kafka-test
.\mvnw.cmd spring-boot:run
```

**Wait for:** `Started KafkaTestApplication in X seconds`

### Terminal 2 - Start auth-service (Port 8081)
```bash
cd auth-service
.\mvnw.cmd spring-boot:run
```

**Wait for:** `Started AuthServiceApplication in X seconds`

### Terminal 3 - Start user-service (Port 8082)
```bash
cd user-service
.\mvnw.cmd spring-boot:run
```

**Wait for:**
- `Started UserServiceApplication in X seconds`
- `Successfully joined group user-service-group` (Kafka consumer connected)

---

## Phase 3: Verify Services are Running

Open a **new terminal** for testing commands.

### Test 1: Health Checks

```powershell
# Test auth-service
Invoke-RestMethod -Uri "http://localhost:8081/auth/health" -Method Get

# Test user-service
Invoke-RestMethod -Uri "http://localhost:8082/users/health" -Method Get

# Test kafka-test
Invoke-RestMethod -Uri "http://localhost:8083/kafka/health" -Method Get
```

**Expected Output:** Each should return `status: "UP"` with service name.

---

## Phase 4: Test Kafka Functionality

### Step 1: Send a Test Message to Kafka

```powershell
Invoke-RestMethod -Uri "http://localhost:8083/kafka/send?topic=test-topic&message=Hello+Kafka" -Method Post
```

**Expected Response:**
```json
{
  "id": "some-uuid",
  "content": "Hello Kafka",
  "timestamp": "2025-10-30T..."
}
```

**Check kafka-test terminal logs for:**
```
✅ [KAFKA-TEST] Sent message to topic 'test-topic': Hello Kafka
📩 [KAFKA-TEST] Received message: Hello Kafka
```

### Step 2: Verify Message Was Received

```powershell
Invoke-RestMethod -Uri "http://localhost:8083/kafka/messages" -Method Get
```

**Expected:** Array with the message you just sent.

### Step 3: Send Multiple Messages

```powershell
Invoke-RestMethod -Uri "http://localhost:8083/kafka/send?topic=test-topic&message=Message+1" -Method Post
Invoke-RestMethod -Uri "http://localhost:8083/kafka/send?topic=test-topic&message=Message+2" -Method Post
Invoke-RestMethod -Uri "http://localhost:8083/kafka/send?topic=test-topic&message=Message+3" -Method Post

# Check all messages
Invoke-RestMethod -Uri "http://localhost:8083/kafka/messages" -Method Get
```

**Expected:** Should see all 4 messages (Hello Kafka + 3 new ones).

---

## Phase 5: Test User Registration & Kafka Event Flow

### Step 1: Register a New User

```powershell
$registerBody = @{
    email = "john.doe@example.com"
    password = "SecurePass123"
    name = "John Doe"
} | ConvertTo-Json

$registerResponse = Invoke-RestMethod -Uri "http://localhost:8081/auth/register" `
    -Method Post `
    -ContentType "application/json" `
    -Body $registerBody

# Store the userId for later use
$userId = $registerResponse.userId
Write-Host "User ID: $userId"
```

**Expected Response:**
```json
{
  "userId": "a1b2c3d4-...",
  "email": "john.doe@example.com",
  "name": "John Doe",
  "role": "USER",
  "createdAt": "2025-10-30T..."
}
```

### Step 2: Verify Kafka Event Was Published

**Check auth-service terminal logs:**
```
Created new user with ID: a1b2c3d4-...
✅ [AUTH-SERVICE] Published user.registered event for userId: a1b2c3d4-...
```

### Step 3: Verify user-service Received the Event

**Check user-service terminal logs:**
```
📩 [USER-SERVICE] Received user.registered event for userId: a1b2c3d4-...
✅ [USER-SERVICE] Created user profile for userId: a1b2c3d4-...
```

### Step 4: Verify User Profile Was Created

```powershell
Invoke-RestMethod -Uri "http://localhost:8082/users/$userId" -Method Get
```

**Expected Response:**
```json
{
  "userId": "a1b2c3d4-...",
  "email": "john.doe@example.com",
  "name": "John Doe",
  "gender": null,
  "age": null,
  "weight": null,
  "height": null,
  "createdAt": "2025-10-30T...",
  "updatedAt": "2025-10-30T..."
}
```

✅ **SUCCESS:** The Kafka event flow worked! User registered in auth-service, event published to Kafka, user-service consumed the event and created the profile.

---

## Phase 6: Test Authentication & JWT Tokens

### Step 1: Login

```powershell
$loginBody = @{
    email = "john.doe@example.com"
    password = "SecurePass123"
} | ConvertTo-Json

$loginResponse = Invoke-RestMethod -Uri "http://localhost:8081/auth/login" `
    -Method Post `
    -ContentType "application/json" `
    -Body $loginBody

$accessToken = $loginResponse.accessToken
$refreshToken = $loginResponse.refreshToken

Write-Host "Access Token: $accessToken"
Write-Host "Refresh Token: $refreshToken"
```

**Expected Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 900,
  "tokenType": "Bearer"
}
```

### Step 2: Refresh Access Token

```powershell
$refreshBody = @{
    refreshToken = $refreshToken
} | ConvertTo-Json

$refreshResponse = Invoke-RestMethod -Uri "http://localhost:8081/auth/token/refresh" `
    -Method Post `
    -ContentType "application/json" `
    -Body $refreshBody

Write-Host "New Access Token: $($refreshResponse.accessToken)"
```

**Expected:** New access token returned.

---

## Phase 7: Test Goals Management

### Step 1: Create Fitness Goals

```powershell
$goalsBody = @{
    targetWeight = 75.0
    targetCalories = 2500
    targetProtein = 180
    targetCarbs = 250
    targetFat = 70
} | ConvertTo-Json

$goalsResponse = Invoke-RestMethod -Uri "http://localhost:8082/users/$userId/goals" `
    -Method Put `
    -ContentType "application/json" `
    -Body $goalsBody

Write-Host "Goals Created: $($goalsResponse | ConvertTo-Json)"
```

**Expected Response:**
```json
{
  "userId": "a1b2c3d4-...",
  "targetWeight": 75.0,
  "targetCalories": 2500,
  "targetProtein": 180,
  "targetCarbs": 250,
  "targetFat": 70
}
```

### Step 2: Retrieve Goals

```powershell
$retrievedGoals = Invoke-RestMethod -Uri "http://localhost:8082/users/$userId/goals" -Method Get
Write-Host "Retrieved Goals: $($retrievedGoals | ConvertTo-Json)"
```

**Expected:** Same goals you just created.

### Step 3: Update Goals

```powershell
$updatedGoalsBody = @{
    targetWeight = 70.0
    targetCalories = 2000
    targetProtein = 150
    targetCarbs = 200
    targetFat = 60
} | ConvertTo-Json

$updatedGoals = Invoke-RestMethod -Uri "http://localhost:8082/users/$userId/goals" `
    -Method Put `
    -ContentType "application/json" `
    -Body $updatedGoalsBody

Write-Host "Updated Goals: $($updatedGoals | ConvertTo-Json)"
```

**Expected:** Goals updated with new values.

---

## Phase 8: Test Error Handling

### Test 1: Register with Duplicate Email

```powershell
$duplicateBody = @{
    email = "john.doe@example.com"
    password = "AnotherPass123"
    name = "Jane Doe"
} | ConvertTo-Json

try {
    Invoke-RestMethod -Uri "http://localhost:8081/auth/register" `
        -Method Post `
        -ContentType "application/json" `
        -Body $duplicateBody
} catch {
    Write-Host "Expected error: $($_.Exception.Message)"
}
```

**Expected:** 400 Bad Request with error message "Email already exists"

### Test 2: Login with Wrong Password

```powershell
$wrongPasswordBody = @{
    email = "john.doe@example.com"
    password = "WrongPassword"
} | ConvertTo-Json

try {
    Invoke-RestMethod -Uri "http://localhost:8081/auth/login" `
        -Method Post `
        -ContentType "application/json" `
        -Body $wrongPasswordBody
} catch {
    Write-Host "Expected error: $($_.Exception.Message)"
}
```

**Expected:** 400 Bad Request with "Invalid credentials"

### Test 3: Get Non-Existent User Profile

```powershell
$fakeUserId = [guid]::NewGuid()
try {
    Invoke-RestMethod -Uri "http://localhost:8082/users/$fakeUserId" -Method Get
} catch {
    Write-Host "Expected error: $($_.Exception.Message)"
}
```

**Expected:** 400 Bad Request with "User profile not found"

---

## Phase 9: Database Inspection (Optional)

### View auth-service Database (Users Table)

1. Open browser: http://localhost:8081/h2-console
2. JDBC URL: `jdbc:h2:mem:authdb`
3. Username: `sa`
4. Password: (leave empty)
5. Connect
6. Run query: `SELECT * FROM users;`

**Expected:** See the registered user with hashed password.

### View user-service Database (Profiles & Goals)

1. Open browser: http://localhost:8082/h2-console
2. JDBC URL: `jdbc:h2:mem:userdb`
3. Username: `sa`
4. Password: (leave empty)
5. Connect
6. Run queries:
   - `SELECT * FROM user_profiles;`
   - `SELECT * FROM goals;`

**Expected:** See user profile and goals data.

---

## Phase 10: API Documentation (Swagger UI)

### Explore Interactive API Docs

Open these URLs in your browser:

- **auth-service:** http://localhost:8081/swagger-ui.html
- **user-service:** http://localhost:8082/swagger-ui.html
- **kafka-test:** http://localhost:8083/swagger-ui.html

**Try:** Use "Try it out" to test endpoints interactively.

---

## Complete Success Checklist

- [ ] All three services built successfully
- [ ] All three services started without errors
- [ ] Health endpoints respond correctly
- [ ] Kafka test message sent and received
- [ ] User registration successful
- [ ] `user.registered` event published by auth-service
- [ ] User profile created automatically by user-service
- [ ] Login returns JWT tokens
- [ ] Token refresh works
- [ ] Goals can be created and retrieved
- [ ] Goals can be updated
- [ ] Error handling works (duplicate email, wrong password)
- [ ] H2 console shows data correctly
- [ ] Swagger UI accessible for all services

---

## Troubleshooting

### Services Won't Start

**Issue:** Port already in use

**Fix:**
```powershell
# Check what's using the port
netstat -ano | findstr :8081
netstat -ano | findstr :8082
netstat -ano | findstr :8083

# Kill the process
taskkill /PID <process_id> /F
```

### Kafka Connection Failed

**Issue:** Cannot connect to Kafka broker

**Fix:**
1. Verify Kafka is running: `netstat -ano | findstr :9092`
2. Check Kafka logs for errors
3. Restart Kafka broker

### Kafka Consumer Not Receiving Messages

**Issue:** user-service doesn't receive `user.registered` event

**Fix:**
1. Check if topic exists:
   ```bash
   cd C:\kafka
   .\bin\windows\kafka-topics.bat --list --bootstrap-server localhost:9092
   ```
2. Check consumer group status:
   ```bash
   .\bin\windows\kafka-consumer-groups.bat --bootstrap-server localhost:9092 --describe --group user-service-group
   ```
3. Restart user-service

---

## Next Steps After Testing

1. ✅ All tests pass? Congratulations! The microservices architecture is working.
2. 📝 Review the code structure in each service
3. 🔧 Try modifying application.properties for PostgreSQL connection
4. 🚀 Add more microservices (workout-service, nutrition-service, etc.)
5. 🐳 Containerize with Docker
6. ☸️ Deploy to Kubernetes

---

**Testing Complete!** 🎉
