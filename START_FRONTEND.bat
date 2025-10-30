@echo off
echo ========================================
echo Starting PumpFiction Frontend
echo ========================================
cd frontend
if exist .next (
    echo Cleaning .next directory...
    rmdir /s /q .next
)
echo Starting Next.js server...
set NODE_OPTIONS=
npm run dev
pause
