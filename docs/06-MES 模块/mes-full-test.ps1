# MES 系统全面功能测试自动化脚本
# Phase 10 - 全面功能测试与优化
# 
# 使用方法: .\mes-full-test.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  MES 系统全面功能测试脚本" -ForegroundColor Cyan
Write-Host "  Phase 10 - 全面功能测试与优化" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Node.js
Write-Host "[检查] 验证 Node.js 安装..." -ForegroundColor Yellow
$nodeVersion = $null
try {
    $nodeVersion = node --version
    Write-Host "[信息] Node.js 版本：$nodeVersion" -ForegroundColor Green
} catch {
    Write-Host "[错误] 未检测到 Node.js，请先安装 Node.js" -ForegroundColor Red
    pause
    exit 1
}

Write-Host ""

# 选择要启动的服务
Write-Host "请选择要启动的服务:" -ForegroundColor Yellow
Write-Host "1. 仅启动后端服务" -ForegroundColor White
Write-Host "2. 启动 rbWeb (Vue2) 前端" -ForegroundColor White
Write-Host "3. 启动 rbWeb-vue3 (Vue3) 前端" -ForegroundColor White
Write-Host "4. 同时启动后端 + rbWeb (Vue2)" -ForegroundColor White
Write-Host "5. 同时启动后端 + rbWeb-vue3 (Vue3)" -ForegroundColor White
Write-Host "6. 同时启动所有服务 (后端 + Vue2 + Vue3)" -ForegroundColor White
Write-Host ""

$choice = Read-Host "请输入选项 (1-6)"

# 启动后端服务
if ($choice -eq "1" -or $choice -eq "4" -or $choice -eq "5" -or $choice -eq "6") {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "  启动后端服务..." -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
    
    Set-Location "$PSScriptRoot\java\base-boot-module-system"
    
    # 在新窗口启动后端
    Start-Process powershell -ArgumentList "-NoExit", "-Command", @"
        Set-Location '$PSScriptRoot\java\base-boot-module-system'
        Write-Host '正在启动后端服务...' -ForegroundColor Green
        mvn spring-boot:run
"@
    
    Write-Host "[信息] 后端服务已在独立窗口启动" -ForegroundColor Green
    Write-Host "[提示] Swagger UI: http://localhost:8080/swagger-ui.html" -ForegroundColor Cyan
    Write-Host ""
    
    # 等待后端启动
    Start-Sleep -Seconds 5
}

# 启动 rbWeb (Vue2)
if ($choice -eq "2" -or $choice -eq "4" -or $choice -eq "6") {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "  启动 rbWeb (Vue2) 前端..." -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
    
    Set-Location "$PSScriptRoot\rbWeb"
    
    # 检查依赖
    if (-not (Test-Path "node_modules")) {
        Write-Host "[信息] 首次运行，正在安装依赖..." -ForegroundColor Yellow
        npm install --registry=https://registry.npmmirror.com
    }
    
    # 在新窗口启动 rbWeb
    Start-Process powershell -ArgumentList "-NoExit", "-Command", @"
        Set-Location '$PSScriptRoot\rbWeb'
        Write-Host '正在启动 rbWeb (Vue2) 前端服务...' -ForegroundColor Green
        npm run serve
"@
    
    Write-Host "[信息] rbWeb (Vue2) 已在独立窗口启动" -ForegroundColor Green
    Write-Host "[提示] 访问地址：http://localhost:3000" -ForegroundColor Cyan
    Write-Host "[提示] MES 路由：" -ForegroundColor Cyan
    Write-Host "  - 生产工单：http://localhost:3000/wms/mes/productionOrder" -ForegroundColor Cyan
    Write-Host "  - 工序计划：http://localhost:3000/wms/mes/operationPlan" -ForegroundColor Cyan
    Write-Host "  - 工艺路线：http://localhost:3000/wms/mes/processRoute" -ForegroundColor Cyan
    Write-Host "  - 工作中心：http://localhost:3000/wms/mes/workCenter" -ForegroundColor Cyan
    Write-Host "  - 检验项目：http://localhost:3000/wms/mes/inspectionItem" -ForegroundColor Cyan
    Write-Host ""
    
    # 打开浏览器
    Start-Sleep -Seconds 3
    Start-Process "http://localhost:3000"
}

# 启动 rbWeb-vue3 (Vue3)
if ($choice -eq "3" -or $choice -eq "5" -or $choice -eq "6") {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "  启动 rbWeb-vue3 (Vue3) 前端..." -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
    
    Set-Location "$PSScriptRoot\rbWeb-vue3"
    
    # 检查依赖
    if (-not (Test-Path "node_modules")) {
        Write-Host "[信息] 首次运行，正在安装依赖..." -ForegroundColor Yellow
        npm install --registry=https://registry.npmmirror.com
    }
    
    # 在新窗口启动 rbWeb-vue3
    Start-Process powershell -ArgumentList "-NoExit", "-Command", @"
        Set-Location '$PSScriptRoot\rbWeb-vue3'
        Write-Host '正在启动 rbWeb-vue3 (Vue3) 前端服务...' -ForegroundColor Green
        npm run dev
"@
    
    Write-Host "[信息] rbWeb-vue3 (Vue3) 已在独立窗口启动" -ForegroundColor Green
    Write-Host "[提示] 访问地址：http://localhost:5173" -ForegroundColor Cyan
    Write-Host "[提示] MES 路由：" -ForegroundColor Cyan
    Write-Host "  - 生产工单：http://localhost:5173/wms/mes/productionOrder" -ForegroundColor Cyan
    Write-Host "  - 工序计划：http://localhost:5173/wms/mes/operationPlan" -ForegroundColor Cyan
    Write-Host "  - 工艺路线：http://localhost:5173/wms/mes/processRoute" -ForegroundColor Cyan
    Write-Host "  - 工作中心：http://localhost:5173/wms/mes/workCenter" -ForegroundColor Cyan
    Write-Host "  - 检验项目：http://localhost:5173/wms/mes/inspectionItem" -ForegroundColor Cyan
    Write-Host ""
    
    # 打开浏览器
    Start-Sleep -Seconds 3
    Start-Process "http://localhost:5173"
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  所有服务已启动!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "测试步骤:" -ForegroundColor Yellow
Write-Host "1. 访问对应的地址" -ForegroundColor White
Write-Host "2. 登录系统 (使用您的账号)" -ForegroundColor White
Write-Host "3. 进入 MES 生产管理模块" -ForegroundColor White
Write-Host "4. 按照测试用例进行测试" -ForegroundColor White
Write-Host "5. 记录测试结果和 Bug" -ForegroundColor White
Write-Host ""
Write-Host "详细测试指南请查看:" -ForegroundColor Yellow
Write-Host "  java\MES_PHASE10_FULL_TEST_PLAN.md" -ForegroundColor Cyan
Write-Host ""

pause
