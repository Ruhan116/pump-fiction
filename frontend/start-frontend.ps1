# Start PumpFiction Frontend
# This script disables Turbopack and uses stable webpack

$env:TURBOPACK="false"
$env:NODE_ENV="development"

Write-Host "Starting PumpFiction Frontend..." -ForegroundColor Green
Write-Host "Disabling Turbopack (using webpack)..." -ForegroundColor Yellow

npm run dev
