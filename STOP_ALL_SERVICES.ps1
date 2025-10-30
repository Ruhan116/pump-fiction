# Stop All PumpFiction Microservices
# This script stops all running services and cleans up background jobs

Write-Host "`n╔══════════════════════════════════════════════════════════════╗" -ForegroundColor Yellow
Write-Host "║        Stopping PumpFiction Microservices                  ║" -ForegroundColor Yellow
Write-Host "╚══════════════════════════════════════════════════════════════╝`n" -ForegroundColor Yellow

# Function to kill process on port
function Stop-PortProcess {
    param([int]$Port, [string]$ServiceName)
    
    Write-Host "Checking $ServiceName on port $Port..." -ForegroundColor Yellow
    $connections = netstat -ano | findstr ":$Port"
    
    if ($connections) {
        $connections | ForEach-Object {
            if ($_ -match '\s+(\d+)$') {
                $pid = $matches[1]
                Write-Host "  Stopping process $pid..." -ForegroundColor Cyan
                try {
                    taskkill /PID $pid /F 2>$null | Out-Null
                    Write-Host "  ✓ $ServiceName stopped" -ForegroundColor Green
                } catch {
                    Write-Host "  ✗ Failed to stop $ServiceName" -ForegroundColor Red
                }
            }
        }
    } else {
        Write-Host "  • $ServiceName not running" -ForegroundColor Gray
    }
}

# Stop services by port
Stop-PortProcess -Port 8081 -ServiceName "Auth-Service"
Stop-PortProcess -Port 8082 -ServiceName "User-Service"
Stop-PortProcess -Port 8083 -ServiceName "Workout-Service"

# Stop and remove background jobs
Write-Host "`nCleaning up background jobs..." -ForegroundColor Yellow
$jobs = Get-Job | Where-Object { $_.Name -in @("auth", "user", "workout") }

if ($jobs) {
    $jobs | ForEach-Object {
        Write-Host "  Stopping job: $($_.Name)" -ForegroundColor Cyan
        Stop-Job -Name $_.Name 2>$null
        Remove-Job -Name $_.Name 2>$null
    }
    Write-Host "  ✓ All jobs cleaned up" -ForegroundColor Green
} else {
    Write-Host "  • No background jobs found" -ForegroundColor Gray
}

# Verify ports are free
Write-Host "`nVerifying ports..." -ForegroundColor Yellow
$portsInUse = @()

if (netstat -ano | findstr ":8081") { $portsInUse += 8081 }
if (netstat -ano | findstr ":8082") { $portsInUse += 8082 }
if (netstat -ano | findstr ":8083") { $portsInUse += 8083 }

if ($portsInUse.Count -eq 0) {
    Write-Host "  ✓ All ports are free (8081, 8082, 8083)" -ForegroundColor Green
} else {
    Write-Host "  ⚠ Ports still in use: $($portsInUse -join ', ')" -ForegroundColor Yellow
    Write-Host "    Run this script again or manually kill processes" -ForegroundColor Gray
}

Write-Host "`n✅ All services stopped!`n" -ForegroundColor Green
Write-Host "To start services again:" -ForegroundColor Yellow
Write-Host "  .\START_ALL_SERVICES.ps1`n" -ForegroundColor White
