@echo off
REM Start All PumpFiction Services
REM This script starts all microservices in separate terminal windows

echo ===============================================
echo  Starting PumpFiction Services
echo ===============================================
echo.

REM Check if GEMINI_API_KEY is set
if not defined GEMINI_API_KEY (
    echo [WARNING] GEMINI_API_KEY not set!
    echo Setting default API key for this session...
    set GEMINI_API_KEY=AIzaSyDZoMMiExE7xbpvtCqQtmJGnzPfiI6z2JM
)

echo Starting services...
echo.

REM Start Auth Service (Port 8081)
echo [1/6] Starting Auth Service on port 8081...
start "Auth Service (8081)" cmd /c "cd auth-service && mvnw.cmd spring-boot:run"
timeout /t 3 /nobreak >nul

REM Start User Service (Port 8082)
echo [2/6] Starting User Service on port 8082...
start "User Service (8082)" cmd /c "cd user-service && mvnw.cmd spring-boot:run"
timeout /t 3 /nobreak >nul

REM Start Workout Service (Port 8083)
echo [3/6] Starting Workout Service on port 8083...
start "Workout Service (8083)" cmd /c "cd workout-service && mvnw.cmd spring-boot:run"
timeout /t 3 /nobreak >nul

REM Start Marketplace Service (Port 8084)
echo [4/6] Starting Marketplace Service on port 8084...
start "Marketplace Service (8084)" cmd /c "cd marketplace-service && mvnw.cmd spring-boot:run"
timeout /t 3 /nobreak >nul

REM Start Chatbot Service (Port 8085)
echo [5/6] Starting Chatbot Service on port 8085...
start "Chatbot Service (8085)" cmd /c "cd chatbot-service && set GEMINI_API_KEY=%GEMINI_API_KEY% && mvnw.cmd spring-boot:run"
timeout /t 3 /nobreak >nul

REM Start Frontend (Port 3000)
echo [6/6] Starting Frontend on port 3000...
start "Frontend (3000)" cmd /c "cd frontend && npm run dev"

echo.
echo ===============================================
echo  All services are starting!
echo ===============================================
echo.
echo Services will be available at:
echo   - Auth Service:        http://localhost:8081
echo   - User Service:        http://localhost:8082
echo   - Workout Service:     http://localhost:8083
echo   - Marketplace Service: http://localhost:8084
echo   - Chatbot Service:     http://localhost:8085
echo   - Frontend:            http://localhost:3000
echo.
echo Wait 30-60 seconds for all services to fully start.
echo.
echo Press any key to exit this window...
pause >nul
