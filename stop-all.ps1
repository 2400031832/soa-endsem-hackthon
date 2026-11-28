# ==========================================================
# stop-all.ps1 - Stop all SOA microservices by port
# ==========================================================

$ports = @(8761, 8000, 8001, 8002, 8003)

foreach ($port in $ports) {
    $connections = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
    if ($connections) {
        foreach ($c in $connections) {
            $pidToKill = $c.OwningProcess
            Write-Host "Stopping process $pidToKill on port $port..." -ForegroundColor Yellow
            Stop-Process -Id $pidToKill -Force -ErrorAction SilentlyContinue
        }
    } else {
        Write-Host "Port $port is already free." -ForegroundColor Gray
    }
}

Write-Host "All services stopped." -ForegroundColor Green
