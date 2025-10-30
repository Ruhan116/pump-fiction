# Debug build script for workout-service
Write-Host "======================================" -ForegroundColor Cyan
Write-Host "  Debugging Workout Service Build" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Cleaning previous build..." -ForegroundColor Yellow
.\mvnw.cmd clean

Write-Host ""
Write-Host "Compiling with full error details..." -ForegroundColor Yellow
.\mvnw.cmd compile -e

Write-Host ""
Write-Host "If compilation succeeded, starting service..." -ForegroundColor Yellow
.\mvnw.cmd spring-boot:run
