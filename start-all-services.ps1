# JIXIWMS 微服务启动脚本
# 使用方法：.\start-all-services.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   JIXIWMS 微服务启动脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 设置项目根目录
$PROJECT_ROOT = "d:\项目代码\jixiwmes"
$JAVA_BIN = "java"

# 检查 Java 是否安装
Write-Host "[Step 0] 检查 Java 环境..." -ForegroundColor Yellow
try {
    $javaVersion = & $JAVA_BIN -version 2>&1
    Write-Host "✅ Java 已安装：$javaVersion" -ForegroundColor Green
} catch {
    Write-Host "❌ Java 未安装或未配置环境变量" -ForegroundColor Red
    exit 1
}
Write-Host ""

# ========================================
# 1. 启动 Nacos
# ========================================
Write-Host "[Step 1] 启动 Nacos 注册中心..." -ForegroundColor Yellow

$nacosPath = "$PROJECT_ROOT\java\nacos\bin"
if (Test-Path $nacosPath) {
    Write-Host "Nacos 路径：$nacosPath" -ForegroundColor Cyan
    
    # 检查 Nacos 是否已经运行
    $nacosRunning = Get-Process | Where-Object { $_.CommandLine -like "*nacos*" }
    if ($nacosRunning) {
        Write-Host "⚠️  Nacos 已经在运行" -ForegroundColor Yellow
    } else {
        Write-Host "正在启动 Nacos..." -ForegroundColor Cyan
        
        # 启动 Nacos (Windows 单机模式)
        Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$nacosPath'; .\startup.cmd -m standalone"
        
        Write-Host "⏳ 等待 Nacos 启动完成 (约 30 秒)..." -ForegroundColor Cyan
        Start-Sleep -Seconds 30
        
        # 验证 Nacos 是否启动成功
        try {
            $response = Invoke-WebRequest -Uri "http://localhost:8848/nacos/" -TimeoutSec 5
            if ($response.StatusCode -eq 200) {
                Write-Host "✅ Nacos 启动成功！访问地址：http://localhost:8848/nacos" -ForegroundColor Green
                Write-Host "   默认账号：nacos/nacos" -ForegroundColor Gray
            }
        } catch {
            Write-Host "⚠️  Nacos 可能还在启动中，请稍后手动验证：http://localhost:8848/nacos" -ForegroundColor Yellow
        }
    }
} else {
    Write-Host "❌ Nacos 路径不存在：$nacosPath" -ForegroundColor Red
    Write-Host "   请确认 Nacos 安装路径" -ForegroundColor Gray
}
Write-Host ""

# ========================================
# 2. 构建并启动 Gateway
# ========================================
Write-Host "[Step 2] 构建并启动 Gateway 网关..." -ForegroundColor Yellow

$gatewayPath = "$PROJECT_ROOT\java\base-cloud-module\base-cloud-gateway"
$gatewayJar = "$gatewayPath\target\base-cloud-gateway-2.4.6.jar"

# 检查是否需要构建
if (-not (Test-Path $gatewayJar)) {
    Write-Host "Gateway JAR 不存在，正在构建..." -ForegroundColor Cyan
    Set-Location $gatewayPath
    mvn clean package -DskipTests
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ Gateway 构建失败" -ForegroundColor Red
        exit 1
    }
    Write-Host "✅ Gateway 构建完成" -ForegroundColor Green
} else {
    Write-Host "✅ Gateway JAR 已存在" -ForegroundColor Green
}

# 检查 Gateway 是否已经运行
$gatewayRunning = Get-NetTCPConnection -LocalPort 9999 -ErrorAction SilentlyContinue
if ($gatewayRunning) {
    Write-Host "⚠️  Gateway 已经在运行 (端口 9999)" -ForegroundColor Yellow
} else {
    Write-Host "正在启动 Gateway..." -ForegroundColor Cyan
    
    # 启动 Gateway
    Start-Process $JAVA_BIN -ArgumentList "-jar", "`"$gatewayJar`"", "--spring.profiles.active=dev", "--spring.application.name=base-gateway" -WindowStyle Normal
    
    Write-Host "⏳ 等待 Gateway 启动完成 (约 15 秒)..." -ForegroundColor Cyan
    Start-Sleep -Seconds 15
    
    # 验证 Gateway 是否启动成功
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:9999/actuator/health" -TimeoutSec 5
        if ($response.StatusCode -eq 200) {
            Write-Host "✅ Gateway 启动成功！访问地址：http://localhost:9999" -ForegroundColor Green
        }
    } catch {
        Write-Host "⚠️  Gateway 可能还在启动中，请稍后手动验证：http://localhost:9999" -ForegroundColor Yellow
    }
}
Write-Host ""

# ========================================
# 3. 构建并启动 System 模块
# ========================================
Write-Host "[Step 3] 构建并启动 System 模块..." -ForegroundColor Yellow

$systemPath = "$PROJECT_ROOT\java\base-boot-module-system"
$systemJar = "$systemPath\target\base-boot-module-system-2.4.6.jar"

# 检查是否需要构建
if (-not (Test-Path $systemJar)) {
    Write-Host "System JAR 不存在，正在构建..." -ForegroundColor Cyan
    Set-Location $systemPath
    mvn clean package -DskipTests
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ System 构建失败" -ForegroundColor Red
        exit 1
    }
    Write-Host "✅ System 构建完成" -ForegroundColor Green
} else {
    Write-Host "✅ System JAR 已存在" -ForegroundColor Green
}

# 检查 System 是否已经运行
$systemRunning = Get-NetTCPConnection -LocalPort 9001 -ErrorAction SilentlyContinue
if ($systemRunning) {
    Write-Host "⚠️  System 已经在运行 (端口 9001)" -ForegroundColor Yellow
} else {
    Write-Host "正在启动 System..." -ForegroundColor Cyan
    
    # 启动 System
    Start-Process $JAVA_BIN -ArgumentList "-jar", "`"$systemJar`"", "--spring.profiles.active=dev" -WindowStyle Normal
    
    Write-Host "⏳ 等待 System 启动完成 (约 20 秒)..." -ForegroundColor Cyan
    Start-Sleep -Seconds 20
    
    # 验证 System 是否启动成功
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:9001/actuator/health" -TimeoutSec 5
        if ($response.StatusCode -eq 200) {
            Write-Host "✅ System 模块启动成功！访问地址：http://localhost:9001" -ForegroundColor Green
        }
    } catch {
        Write-Host "⚠️  System 可能还在启动中，请稍后手动验证：http://localhost:9001" -ForegroundColor Yellow
    }
}
Write-Host ""

# ========================================
# 总结
# ========================================
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   启动完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "已启动的服务:" -ForegroundColor Green
Write-Host "  ✅ Nacos:      http://localhost:8848/nacos" -ForegroundColor White
Write-Host "  ✅ Gateway:    http://localhost:9999" -ForegroundColor White
Write-Host "  ✅ System:     http://localhost:9001" -ForegroundColor White
Write-Host ""
Write-Host "访问测试:" -ForegroundColor Yellow
Write-Host "  • Gateway 接口：http://localhost:9999/sys/user/list" -ForegroundColor White
Write-Host "  • System 接口：http://localhost:9001/sys/user/list" -ForegroundColor White
Write-Host ""
Write-Host "查看日志:" -ForegroundColor Yellow
Write-Host "  • Gateway 日志：$gatewayPath\logs\" -ForegroundColor Gray
Write-Host "  • System 日志：$systemPath\logs\" -ForegroundColor Gray
Write-Host ""
Write-Host "停止服务:" -ForegroundColor Yellow
Write-Host "  • 停止 Gateway: Get-Process | Where-Object {$_.CommandLine -like '*gateway*'} | Stop-Process" -ForegroundColor Gray
Write-Host "  • 停止 System:  Get-Process | Where-Object {$_.CommandLine -like '*system*'} | Stop-Process" -ForegroundColor Gray
Write-Host "  • 停止 Nacos:   在 Nacos 窗口中按 Ctrl+C" -ForegroundColor Gray
Write-Host ""

Set-Location $PROJECT_ROOT
Write-Host "按任意键退出..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
