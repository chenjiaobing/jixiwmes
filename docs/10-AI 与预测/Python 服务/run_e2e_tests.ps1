# Phase 5 Task 1: 端到端集成测试 - 快速启动脚本
# 作者：AI Assistant
# 创建日期：2026-04-11

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "🧪 E2E 集成测试启动脚本" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

$testDir = "d:\项目代码\jixiwmes\python\ai_forecast"
$logFile = "$testDir\test_results_$(Get-Date -Format 'yyyyMMdd_HHmmss').log"

# 检查 Python 环境
Write-Host "1️⃣  检查 Python 环境..." -ForegroundColor Yellow
try {
    $pythonVersion = python --version 2>&1
    Write-Host "✓ Python 环境：$pythonVersion" -ForegroundColor Green
} catch {
    Write-Host "❌ Python 未安装或不在 PATH 中" -ForegroundColor Red
    exit 1
}

# 检查虚拟环境
Write-Host "`n2️⃣  检查虚拟环境..." -ForegroundColor Yellow
if (Test-Path "$testDir\venv\Scripts\Activate.ps1") {
    Write-Host "✓ 虚拟环境存在" -ForegroundColor Green
    
    # 激活虚拟环境
    Write-Host "`n3️⃣  激活虚拟环境..." -ForegroundColor Yellow
    & "$testDir\venv\Scripts\Activate.ps1"
    Write-Host "✓ 虚拟环境已激活" -ForegroundColor Green
} else {
    Write-Host "⚠️  虚拟环境不存在，创建中..." -ForegroundColor Yellow
    python -m venv "$testDir\venv"
    
    # 重新激活
    & "$testDir\venv\Scripts\Activate.ps1"
    
    # 安装依赖
    Write-Host "`n4️⃣  安装依赖..." -ForegroundColor Yellow
    pip install -r "$testDir\requirements.txt"
}

# 检查依赖
Write-Host "`n5️⃣  检查测试依赖..." -ForegroundColor Yellow
try {
    import requests
    import loguru
    Write-Host "✓ 测试依赖已安装" -ForegroundColor Green
} catch {
    Write-Host "⚠️  安装测试依赖..." -ForegroundColor Yellow
    pip install requests loguru
}

# 运行测试
Write-Host "`n6️⃣  开始执行端到端集成测试..." -ForegroundColor Cyan
Write-Host "日志文件：$logFile`n" -ForegroundColor Gray

Set-Location $testDir
python test_e2e_integration.py 2>&1 | Tee-Object -FilePath $logFile

# 检查结果
if ($LASTEXITCODE -eq 0) {
    Write-Host "`n========================================" -ForegroundColor Green
    Write-Host "✅ 测试全部通过！" -ForegroundColor Green
    Write-Host "========================================`n" -ForegroundColor Green
} else {
    Write-Host "`n========================================" -ForegroundColor Red
    Write-Host "❌ 部分测试失败，请查看日志" -ForegroundColor Red
    Write-Host "日志文件：$logFile" -ForegroundColor Yellow
    Write-Host "========================================`n" -ForegroundColor Red
}

Write-Host "测试完成时间：$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" -ForegroundColor Cyan
Write-Host ""
