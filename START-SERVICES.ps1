# =====================================================
# START-SERVICES.ps1
# Starts all SOA microservices as INDEPENDENT processes
# They will keep running even if this window is closed
# Run this whenever you need to start the project
# =====================================================

$MVN = "C:\Users\charan nadipudi\.gemini\antigravity\scratch\tools\apache-maven-3.9.9\bin\mvn.cmd"
$BASE = "c:\Users\charan nadipudi\OneDrive\Documents\SOA_PROJECT\SOA_PROJECT\digital-asset-marketplace"
$LOGS = "$BASE\logs"

# Create logs folder
if (!(Test-Path $LOGS)) { New-Item -ItemType Directory -Path $LOGS | Out-Null }

function Is-PortInUse($port) {
    $result = netstat -ano | Select-String ":$port " | Select-String "LISTEN"
    return ($null -ne $result)
}

function Start-Service($name, $dir, $port) {
    if (Is-PortInUse $port) {
        Write-Host "[$name] Already running on port $port - skipping" -ForegroundColor Yellow
        return
    }
    Write-Host "[$name] Starting on port $port ..." -ForegroundColor Cyan
    $logFile = "$LOGS\$name.log"
    $args = "/c cd `"$dir`" && `"$MVN`" spring-boot:run > `"$logFile`" 2>&1"
    Start-Process "cmd.exe" -ArgumentList $args -WindowStyle Hidden
    Write-Host "[$name] Launched (log: logs\$name.log)" -ForegroundColor Green
}

Write-Host ""
Write-Host "=====================================" -ForegroundColor Magenta
Write-Host "  SOA Digital Asset Marketplace" -ForegroundColor Magenta
Write-Host "  Starting all services..." -ForegroundColor Magenta
Write-Host "=====================================" -ForegroundColor Magenta
Write-Host ""

# 1. PostgreSQL
if (Is-PortInUse 5432) {
    Write-Host "[PostgreSQL] Already running on port 5432 - skipping" -ForegroundColor Yellow
} else {
    Write-Host "[PostgreSQL] Starting..." -ForegroundColor Cyan
    $pgArgs = "/c `"C:\Program Files\PostgreSQL\17\bin\postgres.exe`" -D `"C:\Program Files\PostgreSQL\17\data`" > `"$LOGS\postgres.log`" 2>&1"
    Start-Process "cmd.exe" -ArgumentList $pgArgs -WindowStyle Hidden
    Write-Host "[PostgreSQL] Launched" -ForegroundColor Green
    Start-Sleep -Seconds 3
}

# 2. Eureka Server (start first, others depend on it)
Start-Service "eureka-server"  "$BASE\eureka-server"  8761
Start-Sleep -Seconds 8

# 3. Auth, Product, Order Services (parallel)
Start-Service "auth-service"    "$BASE\auth-service"                              8001
Start-Service "product-service" "$BASE\ProductService\ProductService"             8002
Start-Service "order-service"   "$BASE\OrderService\OrderService"                 8003

# 4. API Gateway
Start-Service "api-gateway"     "$BASE\api-gateway"                               8000

Write-Host ""
Write-Host "=====================================" -ForegroundColor Magenta
Write-Host "  All services launched!" -ForegroundColor Green
Write-Host "  Wait ~30 seconds for full startup" -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Magenta
Write-Host ""
Write-Host "Swagger URLs:" -ForegroundColor White
Write-Host "  Auth    -> http://localhost:8001/swagger-ui/index.html" -ForegroundColor Cyan
Write-Host "  Product -> http://localhost:8002/swagger-ui/index.html" -ForegroundColor Cyan
Write-Host "  Order   -> http://localhost:8003/swagger-ui/index.html" -ForegroundColor Cyan
Write-Host "  Eureka  -> http://localhost:8761" -ForegroundColor Cyan
Write-Host ""
