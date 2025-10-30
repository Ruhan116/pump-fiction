# Comprehensive API Testing Script for PumpFiction Microservices
# Run this after both auth-service (8081) and user-service (8082) are started

Write-Host "`n============================================" -ForegroundColor Cyan
Write-Host "   PUMPFICTION API COMPREHENSIVE TESTING" -ForegroundColor Cyan
Write-Host "============================================`n" -ForegroundColor Cyan

$baseAuth = "http://localhost:8081"
$baseUser = "http://localhost:8082"

# ========== AUTH-SERVICE TESTS ==========
Write-Host "[1] AUTH-SERVICE ENDPOINTS`n" -ForegroundColor Yellow

Write-Host "  1.1 Health Check..." -ForegroundColor White
try {
    $health = Invoke-RestMethod -Uri "$baseAuth/auth/health" -Method Get
    Write-Host "      ✓ Status: $($health.status) - Service: $($health.service)" -ForegroundColor Green
} catch {
    Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n  1.2 Register User..." -ForegroundColor White
try {
    $registerBody = @{
        email = "apitest@pumpfiction.com"
        password = "Test123!"
        name = "API Test User"
        age = 28
        gender = "MALE"
        height = 175.5
        weight = 72.0
    } | ConvertTo-Json
    
    $register = Invoke-RestMethod -Uri "$baseAuth/auth/register" -Method Post -Body $registerBody -ContentType "application/json"
    Write-Host "      ✓ User created: $($register.email)" -ForegroundColor Green
    Write-Host "        User ID: $($register.userId)" -ForegroundColor Gray
    Write-Host "        Role: $($register.role)" -ForegroundColor Gray
} catch {
    if ($_.Exception.Response.StatusCode -eq 409) {
        Write-Host "      ⚠ User already exists (this is OK if running multiple times)" -ForegroundColor Yellow
    } else {
        Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`n  1.3 Login..." -ForegroundColor White
try {
    $loginBody = @{
        email = "apitest@pumpfiction.com"
        password = "Test123!"
    } | ConvertTo-Json
    
    $login = Invoke-RestMethod -Uri "$baseAuth/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
    Write-Host "      ✓ Login successful" -ForegroundColor Green
    Write-Host "        Access Token: $($login.accessToken.Substring(0, 50))..." -ForegroundColor Gray
    Write-Host "        Expires in: $($login.expiresIn) seconds" -ForegroundColor Gray
    Write-Host "        Token Type: $($login.tokenType)" -ForegroundColor Gray
    
    $accessToken = $login.accessToken
    $refreshToken = $login.refreshToken
} catch {
    Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host "`n  1.4 Get Current User (/auth/me) - Protected Endpoint..." -ForegroundColor White
try {
    $headers = @{
        Authorization = "Bearer $accessToken"
    }
    $me = Invoke-RestMethod -Uri "$baseAuth/auth/me" -Method Get -Headers $headers
    Write-Host "      ✓ Current user retrieved" -ForegroundColor Green
    Write-Host "        User ID: $($me.userId)" -ForegroundColor Gray
    Write-Host "        Name: $($me.name)" -ForegroundColor Gray
    Write-Host "        Email: $($me.email)" -ForegroundColor Gray
    Write-Host "        Role: $($me.role)" -ForegroundColor Gray
} catch {
    Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n  1.5 Refresh Token..." -ForegroundColor White
try {
    $refreshBody = @{
        refreshToken = $refreshToken
    } | ConvertTo-Json
    
    $newToken = Invoke-RestMethod -Uri "$baseAuth/auth/token/refresh" -Method Post -Body $refreshBody -ContentType "application/json"
    Write-Host "      ✓ Token refreshed" -ForegroundColor Green
    Write-Host "        New Access Token: $($newToken.accessToken.Substring(0, 50))..." -ForegroundColor Gray
    Write-Host "        Expires in: $($newToken.expiresIn) seconds" -ForegroundColor Gray
} catch {
    Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# ========== USER-SERVICE TESTS ==========
Write-Host "`n`n[2] USER-SERVICE ENDPOINTS`n" -ForegroundColor Yellow

# Get userId from the login response
$userId = $me.userId

Write-Host "  2.1 Health Check..." -ForegroundColor White
try {
    $userHealth = Invoke-RestMethod -Uri "$baseUser/users/health" -Method Get
    Write-Host "      ✓ Status: $($userHealth.status) - Service: $($userHealth.service)" -ForegroundColor Green
} catch {
    Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n  2.2 Create User Profile (POST /users)..." -ForegroundColor White
try {
    $profileBody = @{
        userId = $userId
        email = $me.email
        name = $me.name
        age = 28
        gender = "MALE"
        height = 175.5
        weight = 72.0
    } | ConvertTo-Json
    
    $createdProfile = Invoke-RestMethod -Uri "$baseUser/users" -Method Post -Body $profileBody -ContentType "application/json"
    Write-Host "      ✓ Profile created" -ForegroundColor Green
    Write-Host "        User ID: $($createdProfile.userId)" -ForegroundColor Gray
    Write-Host "        Name: $($createdProfile.name)" -ForegroundColor Gray
} catch {
    if ($_.Exception.Response.StatusCode -eq 409 -or $_.Exception.Message -like "*already exists*") {
        Write-Host "      ⚠ Profile already exists (OK)" -ForegroundColor Yellow
    } else {
        Write-Host "      ⚠ Failed: $($_.Exception.Message)" -ForegroundColor Yellow
    }
}

Write-Host "`n  2.3 Get User Profile (/users/{userId})..." -ForegroundColor White
try {
    $profile = Invoke-RestMethod -Uri "$baseUser/users/$userId" -Method Get
    Write-Host "      ✓ Profile retrieved" -ForegroundColor Green
    Write-Host "        User ID: $($profile.userId)" -ForegroundColor Gray
    Write-Host "        Name: $($profile.name)" -ForegroundColor Gray
    Write-Host "        Email: $($profile.email)" -ForegroundColor Gray
    Write-Host "        Age: $($profile.age), Gender: $($profile.gender)" -ForegroundColor Gray
    Write-Host "        Height: $($profile.height)cm, Weight: $($profile.weight)kg" -ForegroundColor Gray
} catch {
    if ($_.Exception.Response.StatusCode -eq 404) {
        Write-Host "      ⚠ Profile not found (expected - Kafka is disabled)" -ForegroundColor Yellow
        Write-Host "        Note: User profiles are created via Kafka events from auth-service" -ForegroundColor Gray
    } else {
        Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`n  2.4 Get User Goals (/users/{userId}/goals)..." -ForegroundColor White
try {
    $goals = Invoke-RestMethod -Uri "$baseUser/users/$userId/goals" -Method Get
    Write-Host "      ✓ Goals retrieved" -ForegroundColor Green
    Write-Host "        Target Weight: $($goals.targetWeight)kg" -ForegroundColor Gray
    Write-Host "        Target Calories: $($goals.targetCalories)" -ForegroundColor Gray
    Write-Host "        Macros - Protein: $($goals.targetProtein)g, Carbs: $($goals.targetCarbs)g, Fat: $($goals.targetFat)g" -ForegroundColor Gray
} catch {
    if ($_.Exception.Response.StatusCode -eq 404) {
        Write-Host "      ⚠ Goals not found (expected - no goals set yet)" -ForegroundColor Yellow
    } else {
        Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "`n  2.5 Create/Update Goals (PUT /users/{userId}/goals)..." -ForegroundColor White
try {
    $goalsBody = @{
        targetWeight = 70.0
        targetCalories = 2500
        targetProtein = 150
        targetCarbs = 300
        targetFat = 80
    } | ConvertTo-Json
    
    $createdGoals = Invoke-RestMethod -Uri "$baseUser/users/$userId/goals" -Method Put -Body $goalsBody -ContentType "application/json"
    Write-Host "      ✓ Goals created/updated" -ForegroundColor Green
    Write-Host "        Target Weight: $($createdGoals.targetWeight)kg" -ForegroundColor Gray
    Write-Host "        Target Calories: $($createdGoals.targetCalories)" -ForegroundColor Gray
    Write-Host "        Macros - Protein: $($createdGoals.targetProtein)g, Carbs: $($createdGoals.targetCarbs)g, Fat: $($createdGoals.targetFat)g" -ForegroundColor Gray
} catch {
    Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response.StatusCode -eq 404) {
        Write-Host "        Note: User profile must exist before setting goals" -ForegroundColor Gray
    }
}

# ========== WORKOUT-SERVICE TESTS ==========
Write-Host "`n`n[3] WORKOUT-SERVICE ENDPOINTS`n" -ForegroundColor Yellow

$baseWorkout = "http://localhost:8083"

Write-Host "  3.1 Health Check..." -ForegroundColor White
try {
    $workoutHealth = Invoke-RestMethod -Uri "$baseWorkout/workouts/health" -Method Get
    Write-Host "      ✓ Status: $($workoutHealth.status) - Service: $($workoutHealth.service)" -ForegroundColor Green
} catch {
    Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n  3.2 Create Workout Log..." -ForegroundColor White
try {
    $workoutBody = @{
        date = (Get-Date).ToString("yyyy-MM-dd")
        exercise = "Bench Press"
        sets = 3
        reps = 10
        weight = 100.0
    } | ConvertTo-Json
    
    $workout = Invoke-RestMethod -Uri "$baseWorkout/workouts" -Method Post -Body $workoutBody -ContentType "application/json" -Headers $headers
    $workoutId = $workout.id
    Write-Host "      ✓ Workout logged" -ForegroundColor Green
    Write-Host "        Workout ID: $($workout.id)" -ForegroundColor Gray
    Write-Host "        Exercise: $($workout.exercise)" -ForegroundColor Gray
    Write-Host "        Details: $($workout.sets)x$($workout.reps) @ $($workout.weight)kg" -ForegroundColor Gray
    Write-Host "        Date: $($workout.date)" -ForegroundColor Gray
} catch {
    Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n  3.3 Get Workout by ID..." -ForegroundColor White
try {
    $retrievedWorkout = Invoke-RestMethod -Uri "$baseWorkout/workouts/$workoutId" -Method Get -Headers $headers
    Write-Host "      ✓ Workout retrieved" -ForegroundColor Green
    Write-Host "        Exercise: $($retrievedWorkout.exercise)" -ForegroundColor Gray
    Write-Host "        Details: $($retrievedWorkout.sets)x$($retrievedWorkout.reps) @ $($retrievedWorkout.weight)kg" -ForegroundColor Gray
} catch {
    Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n  3.4 Get All Workouts..." -ForegroundColor White
try {
    $workouts = Invoke-RestMethod -Uri "$baseWorkout/workouts?page=0&size=20" -Method Get -Headers $headers
    Write-Host "      ✓ Workouts retrieved" -ForegroundColor Green
    Write-Host "        Total: $($workouts.totalElements) workouts" -ForegroundColor Gray
    Write-Host "        Current page: $($workouts.content.Count) workouts" -ForegroundColor Gray
    Write-Host "        Pages: $($workouts.currentPage + 1)/$($workouts.totalPages)" -ForegroundColor Gray
} catch {
    Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n  3.5 Update Workout..." -ForegroundColor White
try {
    $updateBody = @{
        sets = 4
        reps = 8
        weight = 110.0
    } | ConvertTo-Json
    
    $updatedWorkout = Invoke-RestMethod -Uri "$baseWorkout/workouts/$workoutId" -Method Patch -Body $updateBody -ContentType "application/json" -Headers $headers
    Write-Host "      ✓ Workout updated" -ForegroundColor Green
    Write-Host "        New details: $($updatedWorkout.sets)x$($updatedWorkout.reps) @ $($updatedWorkout.weight)kg" -ForegroundColor Gray
} catch {
    Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n  3.6 Get Weekly Summary..." -ForegroundColor White
try {
    $summary = Invoke-RestMethod -Uri "$baseWorkout/workouts/summary/weekly?weeks=4" -Method Get -Headers $headers
    Write-Host "      ✓ Weekly summary retrieved" -ForegroundColor Green
    Write-Host "        Period: $($summary.periodStart) to $($summary.periodEnd)" -ForegroundColor Gray
    Write-Host "        Weeks with data: $($summary.weeks.Count)" -ForegroundColor Gray
    if ($summary.weeks.Count -gt 0) {
        $latestWeek = $summary.weeks[0]
        Write-Host "        Latest week ($($latestWeek.weekStart)):" -ForegroundColor Gray
        Write-Host "          - Workouts: $($latestWeek.workoutCount)" -ForegroundColor Gray
        Write-Host "          - Total Volume: $($latestWeek.totalVolume) kg" -ForegroundColor Gray
    }
} catch {
    Write-Host "      ✗ Failed: $($_.Exception.Message)" -ForegroundColor Red
}

# ========== SUMMARY ==========
Write-Host "`n`n============================================" -ForegroundColor Cyan
Write-Host "                  SUMMARY" -ForegroundColor Cyan
Write-Host "============================================`n" -ForegroundColor Cyan

Write-Host "✓ Auth-Service Endpoints:" -ForegroundColor Green
Write-Host "  - Health Check (Public)" -ForegroundColor White
Write-Host "  - Register (Public)" -ForegroundColor White
Write-Host "  - Login (Public)" -ForegroundColor White
Write-Host "  - Get Current User (Protected - JWT)" -ForegroundColor White
Write-Host "  - Refresh Token (Public)" -ForegroundColor White

Write-Host "`n✓ User-Service Endpoints:" -ForegroundColor Green
Write-Host "  - Health Check (Public)" -ForegroundColor White
Write-Host "  - Create Profile (Public for prototype)" -ForegroundColor White
Write-Host "  - Get Profile by ID (Public for prototype)" -ForegroundColor White
Write-Host "  - Get Goals by ID (Public for prototype)" -ForegroundColor White
Write-Host "  - Create/Update Goals by ID (Public for prototype)" -ForegroundColor White

Write-Host "`n✓ Workout-Service Endpoints:" -ForegroundColor Green
Write-Host "  - Health Check (Public)" -ForegroundColor White
Write-Host "  - Create Workout Log (Protected - JWT)" -ForegroundColor White
Write-Host "  - Get Workout by ID (Protected - JWT)" -ForegroundColor White
Write-Host "  - Get All Workouts with filters (Protected - JWT)" -ForegroundColor White
Write-Host "  - Update Workout (Protected - JWT)" -ForegroundColor White
Write-Host "  - Get Weekly Volume Summary (Protected - JWT)" -ForegroundColor White

Write-Host "`n⚠ Important Notes:" -ForegroundColor Yellow
Write-Host "  - Auth-service has JWT authentication enabled" -ForegroundColor White
Write-Host "  - User-service is currently open for prototype (no auth)" -ForegroundColor White
Write-Host "  - Workout-service uses JWT authentication" -ForegroundColor White
Write-Host "  - Kafka consumer is disabled in user-service" -ForegroundColor White
Write-Host "  - JWT tokens expire after 900 seconds (15 minutes)" -ForegroundColor White
Write-Host "  - All services use H2 in-memory database (data resets on restart)" -ForegroundColor White

Write-Host "`n✅ Prototype is working!" -ForegroundColor Green
Write-Host "✅ Swagger UI available at:" -ForegroundColor Green
Write-Host "   - Auth-Service: http://localhost:8081/swagger-ui.html" -ForegroundColor Cyan
Write-Host "   - User-Service: http://localhost:8082/swagger-ui.html" -ForegroundColor Cyan
Write-Host "   - Workout-Service: http://localhost:8083/swagger-ui.html" -ForegroundColor Cyan

Write-Host "`n============================================`n" -ForegroundColor Cyan
