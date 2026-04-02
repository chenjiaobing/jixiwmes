# MES System Auto Diagnosis Script
Write-Host "Starting MES System Diagnosis..." -ForegroundColor Green

# Step 1: Check Backend Service
Write-Host "`nStep 1: Checking backend service (127.0.0.1:9002)" -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "http://127.0.0.1:9002/base-system/actuator/health" -TimeoutSec 5 -UseBasicParsing -ErrorAction Stop
    if ($response.StatusCode -eq 200) {
        Write-Host "[OK] Backend service is running" -ForegroundColor Green
    } else {
        Write-Host "[ERROR] Backend service abnormal" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "[ERROR] Cannot connect to backend (127.0.0.1:9002)" -ForegroundColor Red
    Write-Host "Please check:" -ForegroundColor Yellow
    Write-Host "  1. BaseSystemCloudApplication started in IDEA" -ForegroundColor Yellow
    Write-Host "  2. Wait at least 65 seconds (PDA loading time)" -ForegroundColor Yellow
    Write-Host "  3. Port 9002 not occupied" -ForegroundColor Yellow
    exit 1
}

# Step 2: Check Frontend Config
Write-Host "`nStep 2: Checking frontend config file" -ForegroundColor Cyan
$envFile = ".env.development"
if (Test-Path $envFile) {
    $content = Get-Content $envFile -Raw
    if ($content -match "VUE_APP_API_BASE_URL=http://127.0.0.1:9002") {
        Write-Host "[OK] Frontend config is correct" -ForegroundColor Green
    } else {
        Write-Host "[WARN] Config may be incorrect, fixing..." -ForegroundColor Yellow
        $content = $content -replace "VUE_APP_API_BASE_URL=.*", "VUE_APP_API_BASE_URL=http://127.0.0.1:9002"
        Set-Content $envFile $content
        Write-Host "[OK] Config fixed" -ForegroundColor Green
    }
} else {
    Write-Host "[ERROR] .env.development not found" -ForegroundColor Red
    exit 1
}

Write-Host "`n[SUCCESS] Diagnosis completed!" -ForegroundColor Green
Write-Host "`nNext steps:" -ForegroundColor Cyan
Write-Host "  1. Run: npm run serve" -ForegroundColor Cyan
Write-Host "  2. Visit: http://localhost:3000" -ForegroundColor Cyan
Write-Host "  3. Login: admin / 2023Ruibo" -ForegroundColor Cyan
Write-Host "  4. Press F12 to check console errors" -ForegroundColor Cyan
