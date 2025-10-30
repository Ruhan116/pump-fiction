@echo off
echo Starting auth-service with detailed logging...
echo.
echo Output will be saved to startup-error.log
echo.
mvnw.cmd spring-boot:run > startup-error.log 2>&1
echo.
echo Application stopped. Check startup-error.log for errors.
echo.
echo Last 50 lines of log:
echo ========================================
tail -50 startup-error.log
