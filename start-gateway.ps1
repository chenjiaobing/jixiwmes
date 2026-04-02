# 启动 Gateway 网关
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   启动 Gateway 网关" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 设置项目根目录
$PROJECT_ROOT = "d:\项目代码\jixiwmes"
$JAVA_BIN = "java"

# 构建并启动 Gateway
Write-Host "[Step 1] 构建并启动 Gateway 网关..." -ForegroundColor Yellow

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
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   启动完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "已启动的服务:" -ForegroundColor Green
Write-Host "  ✅ Gateway:    http://localhost:9999" -ForegroundColor White
Write-Host ""
Write-Host "访问测试:" -ForegroundColor Yellow
Write-Host "  • Gateway 接口：http://localhost:9999/sys/user/list" -ForegroundColor White
Write-Host ""
Write-Host "查看日志:" -ForegroundColor Yellow
Write-Host "  • Gateway 日志：$gatewayPath\logs\" -ForegroundColor Gray
Write-Host ""
Write-Host "停止服务:" -ForegroundColor Yellow
Write-Host "  • 停止 Gateway: Get-Process | Where-Object {$_.CommandLine -like '*gateway*'} | Stop-Process" -ForegroundColor Gray
Write-Host ""

Set-Location $PROJECT_ROOT
Write-Host "按任意键退出..." -ForegroundColor Gray
$Host.UI.RawUI.ReadKey('NoEcho,IncludeKeyDown') | Out-Null
