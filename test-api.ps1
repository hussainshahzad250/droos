# PowerShell Test Script for Multi-Tenant Microservice

Write-Host "Testing Multi-Tenant Microservice with Drools" -ForegroundColor Cyan
Write-Host "==============================================" -ForegroundColor Cyan
Write-Host ""

# Test 1: Health Check
Write-Host "1. Health Check:" -ForegroundColor Yellow
Invoke-RestMethod -Uri "http://localhost:8085/actuator/health" -Method Get | ConvertTo-Json
Write-Host ""

# Test 2: Process Order - High Value (should get 10% discount)
Write-Host "2. Process High Value Order (>$1000):" -ForegroundColor Yellow
$order1 = @{
    orderId = "ORD-001"
    amount = 1500.0
    customerType = "REGULAR"
} | ConvertTo-Json

$headers = @{
    "Content-Type" = "application/json"
    "X-Tenant-ID" = "client1"
}

Invoke-RestMethod -Uri "http://localhost:8085/api/orders/process" -Method Post -Body $order1 -Headers $headers | ConvertTo-Json
Write-Host ""

# Test 3: Process Order - Premium Customer (should get 15% discount)
Write-Host "3. Process Premium Customer Order:" -ForegroundColor Yellow
$order2 = @{
    orderId = "ORD-002"
    amount = 800.0
    customerType = "PREMIUM"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8085/api/orders/process" -Method Post -Body $order2 -Headers $headers | ConvertTo-Json
Write-Host ""

# Test 4: Get Tenant Config
Write-Host "4. Get Tenant Configuration:" -ForegroundColor Yellow
Invoke-RestMethod -Uri "http://localhost:8085/api/config/api.rate.limit" -Method Get -Headers @{"X-Tenant-ID" = "client1"}
Write-Host ""

# Test 5: Get All Configs for Tenant
Write-Host "5. Get All Configs for Client1:" -ForegroundColor Yellow
Invoke-RestMethod -Uri "http://localhost:8085/api/config" -Method Get -Headers @{"X-Tenant-ID" = "client1"} | ConvertTo-Json
Write-Host ""

Write-Host "==============================================" -ForegroundColor Cyan
Write-Host "Tests completed!" -ForegroundColor Green
