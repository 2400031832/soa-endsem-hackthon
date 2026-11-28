# ==========================================================
# start-all.ps1 - Start all SOA microservices in order
# ==========================================================

$base = "c:\Users\charan nadipudi\OneDrive\Documents\SOA_PROJECT\SOA_PROJECT\digital-asset-marketplace"
$mvn = "C:\Users\charan nadipudi\.gemini\antigravity\scratch\tools\apache-maven-3.9.9\bin\mvn.cmd"
if (-not (Test-Path $mvn)) {
    $mvn = "mvn"
}

Write-Host "1. Starting Eureka Server (8761)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$base\eureka-server'; Write-Host '--- Eureka Server (8761) ---' -ForegroundColor Yellow; & '$mvn' spring-boot:run"
Start-Sleep -Seconds 12

Write-Host "2. Starting Auth Service (8001)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$base\auth-service'; Write-Host '--- Auth Service (8001) ---' -ForegroundColor Yellow; & '$mvn' spring-boot:run"
Start-Sleep -Seconds 10

Write-Host "3. Starting Product Service (8002)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$base\ProductService\ProductService'; Write-Host '--- Product Service (8002) ---' -ForegroundColor Yellow; & '$mvn' spring-boot:run"
Start-Sleep -Seconds 10

Write-Host "4. Starting Order Service (8003)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$base\OrderService\OrderService'; Write-Host '--- Order Service (8003) ---' -ForegroundColor Yellow; & '$mvn' spring-boot:run"
Start-Sleep -Seconds 10

Write-Host "5. Starting API Gateway (8000)..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$base\api-gateway'; Write-Host '--- API Gateway (8000) ---' -ForegroundColor Yellow; & '$mvn' spring-boot:run"

Write-Host "`nAll 5 services launched! Check Eureka dashboard at http://localhost:8761" -ForegroundColor Green
