# Start All PumpFiction Microservices
# This script starts all three services as PowerShell background jobs

Write-Host "`n╔══════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║        Starting PumpFiction Microservices                  ║" -ForegroundColor Cyan
Write-Host "╚══════════════════════════════════════════════════════════════╝`n" -ForegroundColor Cyan

$projectRoot = "d:\Personal_Projects\PumpFiction\PumpFiction"

# Function to check if port is in use
function Test-Port {
    param([int]$Port)
    $result = netstat -ano | findstr ":$Port"
    return $result -ne $null
}

# Function to kill process on port
function Stop-PortProcess {
    param([int]$Port)
    $connections = netstat -ano | findstr ":$Port"
    if ($connections) {
        $connections | ForEach-Object {
            if ($_ -match '\s+(\d+)$') {
                $pid = $matches[1]
                Write-Host "  Stopping process $pid on port $Port..." -ForegroundColor Yellow
                taskkill /PID $pid /F 2>$null | Out-Null
            }
        }
    }
}

# Check and clear ports if needed
Write-Host "Checking ports..." -ForegroundColor Yellow
if (Test-Port 8081) {
    Write-Host "  Port 8081 is in use, stopping process..." -ForegroundColor Yellow
    Stop-PortProcess 8081
    Start-Sleep -Seconds 2
}
if (Test-Port 8082) {
    Write-Host "  Port 8082 is in use, stopping process..." -ForegroundColor Yellow
    Stop-PortProcess 8082
    Start-Sleep -Seconds 2
}
if (Test-Port 8083) {
    Write-Host "  Port 8083 is in use, stopping process..." -ForegroundColor Yellow
    Stop-PortProcess 8083
    Start-Sleep -Seconds 2
}

# Clean up existing jobs
Write-Host "`nCleaning up old jobs..." -ForegroundColor Yellow
Get-Job | Where-Object { $_.Name -in @("auth", "user", "workout") } | Stop-Job
Get-Job | Where-Object { $_.Name -in @("auth", "user", "workout") } | Remove-Job

# Start Auth Service
Write-Host "`n[1/3] Starting Auth-Service..." -ForegroundColor Cyan
Start-Job -Name "auth" -ScriptBlock {
    Set-Location "d:\Personal_Projects\PumpFiction\PumpFiction\auth-service"
    .\mvnw.cmd spring-boot:run
} | Out-Null

Start-Sleep -Seconds 5

# Start User Service
Write-Host "[2/3] Starting User-Service..." -ForegroundColor Cyan
Start-Job -Name "user" -ScriptBlock {
    Set-Location "d:\Personal_Projects\PumpFiction\PumpFiction\user-service"
    .\mvnw.cmd spring-boot:run
} | Out-Null

Start-Sleep -Seconds 5

# Start Workout Service
Write-Host "[3/3] Starting Workout-Service..." -ForegroundColor Cyan
Start-Job -Name "workout" -ScriptBlock {
    Set-Location "d:\Personal_Projects\PumpFiction\PumpFiction\workout-service"
    .\mvnw.cmd spring-boot:run
} | Out-Null

# Wait for services to start
Write-Host "`nWaiting for services to initialize (15 seconds)..." -ForegroundColor Yellow
Start-Sleep -Seconds 15

# Check service health
Write-Host "`n╔══════════════════════════════════════════════════════════════╗" -ForegroundColor Green
Write-Host "║              SERVICE HEALTH CHECK                          ║" -ForegroundColor Green
Write-Host "╚══════════════════════════════════════════════════════════════╝`n" -ForegroundColor Green

$allHealthy = $true

Write-Host "Checking Auth-Service (8081)..." -ForegroundColor Yellow
try {
    $auth = Invoke-RestMethod -Uri "http://localhost:8081/auth/health" -Method Get -TimeoutSec 5
    Write-Host "  ✓ Auth-Service: $($auth.status)" -ForegroundColor Green
} catch {
    Write-Host "  ✗ Auth-Service: NOT RESPONDING" -ForegroundColor Red
    $allHealthy = $false
}

Write-Host "`nChecking User-Service (8082)..." -ForegroundColor Yellow
try {
    $user = Invoke-RestMethod -Uri "http://localhost:8082/users/health" -Method Get -TimeoutSec 5
    Write-Host "  ✓ User-Service: $($user.status)" -ForegroundColor Green
} catch {
    Write-Host "  ✗ User-Service: NOT RESPONDING" -ForegroundColor Red
    $allHealthy = $false
}

Write-Host "`nChecking Workout-Service (8083)..." -ForegroundColor Yellow
try {
    $workout = Invoke-RestMethod -Uri "http://localhost:8083/workouts/health" -Method Get -TimeoutSec 5
    Write-Host "  ✓ Workout-Service: $($workout.status)" -ForegroundColor Green
} catch {
    Write-Host "  ✗ Workout-Service: NOT RESPONDING" -ForegroundColor Red
    $allHealthy = $false
}

# Show job status
Write-Host "`n╔══════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║              BACKGROUND JOBS STATUS                        ║" -ForegroundColor Cyan
Write-Host "╚══════════════════════════════════════════════════════════════╝`n" -ForegroundColor Cyan

Get-Job | Format-Table -AutoSize

# Final status
if ($allHealthy) {
    Write-Host "`n✅ ALL SERVICES ARE RUNNING!`n" -ForegroundColor Green
    Write-Host "Swagger UI:" -ForegroundColor Yellow
    Write-Host "  • Auth-Service:    http://localhost:8081/swagger-ui.html" -ForegroundColor Cyan
    Write-Host "  • User-Service:    http://localhost:8082/swagger-ui.html" -ForegroundColor Cyan
    Write-Host "  • Workout-Service: http://localhost:8083/swagger-ui.html" -ForegroundColor Cyan
    Write-Host "`nRun tests:" -ForegroundColor Yellow
    Write-Host "  .\TEST_ALL_APIS.ps1" -ForegroundColor White
    Write-Host "`nTo stop services:" -ForegroundColor Yellow
    Write-Host "  .\STOP_ALL_SERVICES.ps1" -ForegroundColor White
    Write-Host ""
} else {
    Write-Host "`n⚠ SOME SERVICES FAILED TO START" -ForegroundColor Yellow
    Write-Host "Check the job output with: Receive-Job -Name <service-name>" -ForegroundColor White
    Write-Host "Example: Receive-Job -Name auth`n" -ForegroundColor White
}
