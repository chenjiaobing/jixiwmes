# Gateway Port Diagnosis Script
Write-Host "=== Gateway Port Diagnosis ===" -ForegroundColor Cyan

# Check port 9001
Write-Host "`n[1] Checking port 9001..." -ForegroundColor Yellow
$port9001 = netstat -ano | findstr ":9001"
if ($port9001) {
    Write-Host "Port 9001 is in use:" -ForegroundColor Red
    $port9001
} else {
    Write-Host "Port 9001 is free" -ForegroundColor Green
}

# Check port 9999
Write-Host "`n[2] Checking port 9999..." -ForegroundColor Yellow
$port9999 = netstat -ano | findstr ":9999"
if ($port9999) {
    Write-Host "Port 9999 is listening:" -ForegroundColor Green
    $port9999
} else {
    Write-Host "Port 9999 is NOT listening" -ForegroundColor Red
}

# Check config file
Write-Host "`n[3] Checking application.yml..." -ForegroundColor Yellow
$configFile = "d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway\src\main\resources\application.yml"
if (Test-Path $configFile) {
    $content = Get-Content $configFile -Raw
    if ($content -match 'server:\s*port:\s*(\d+)') {
        $port = $matches[1]
        Write-Host "Found server.port: $port" -ForegroundColor Cyan
        if ($port -eq "9999") {
            Write-Host "Configuration is CORRECT" -ForegroundColor Green
        } elseif ($port -eq "9001") {
            Write-Host "Configuration is WRONG!" -ForegroundColor Red
        }
    }
}

Write-Host "`n[4] Nacos Check..." -ForegroundColor Yellow
Write-Host "Please check Nacos console: http://localhost:8848/nacos" -ForegroundColor Cyan
Write-Host "Look for: base-gateway.yaml or base-gateway-dev.yaml" -ForegroundColor White
Write-Host "Check if server.port is set to 9001 (should be 9999)" -ForegroundColor White

Write-Host "`n=== Diagnosis Complete ===" -ForegroundColor Green
