@echo off
REM Chatbot Service Startup Script
REM Sets environment variable and starts the service

echo Starting Chatbot Service...
echo.

REM Check if GEMINI_API_KEY is already set
if not defined GEMINI_API_KEY (
    echo WARNING: GEMINI_API_KEY environment variable is not set!
    echo.
    echo Please set it using one of these methods:
    echo   1. Create a .env file with GEMINI_API_KEY=your_key
    echo   2. Run: set GEMINI_API_KEY=your_key
    echo   3. Set it in Windows Environment Variables
    echo.
    echo Get your API key from: https://aistudio.google.com/app/apikey
    echo.
    pause
    exit /b 1
)

echo Using Gemini API Key: %GEMINI_API_KEY:~0,10%...
echo.

REM Start the service
call mvnw.cmd spring-boot:run

pause
