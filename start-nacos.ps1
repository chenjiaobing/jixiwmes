# 启动 Nacos 服务注册中心
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   启动 Nacos 服务注册中心" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$NACOS_HOME = "D:\nacos"
$NACOS_PORT = 8848

# 检查 Nacos 是否已安装
if (-not (Test-Path $NACOS_HOME)) {
    Write-Host "Nacos 未安装，请先下载并安装 Nacos" -ForegroundColor Red
    Write-Host "下载地址: https://github.com/alibaba/nacos/releases" -ForegroundColor Yellow
    Write-Host "建议下载版本: nacos-server-2.2.3" -ForegroundColor Yellow
    exit 1
}

# 检查 Nacos 是否已在运行
$nacosRunning = Get-NetTCPConnection -LocalPort $NACOS_PORT -ErrorAction SilentlyContinue
if ($nacosRunning) {
    Write-Host "✅ Nacos 已经在运行 (端口 $NACOS_PORT)" -ForegroundColor Green
    exit 0
}

# 启动 Nacos
Write-Host "正在启动 Nacos..." -ForegroundColor Cyan
Set-Location "$NACOS_HOME\bin"

# 使用 standalone 模式启动
Start-Process -FilePath "cmd.exe" -ArgumentList "/c", "startup.cmd", "-m", "standalone" -WindowStyle Normal

Write-Host "⏳ 等待 Nacos 启动完成 (约 30 秒)..." -ForegroundColor Cyan
Start-Sleep -Seconds 30

# 验证 Nacos 是否启动成功
try {
    $response = Invoke-WebRequest -Uri "http://localhost:$NACOS_PORT/nacos" -TimeoutSec 10
    if ($response.StatusCode -eq 200) {
        Write-Host "✅ Nacos 启动成功！" -ForegroundColor Green
        Write-Host "   访问地址: http://localhost:$NACOS_PORT/nacos" -ForegroundColor White
        Write-Host "   默认账号: nacos" -ForegroundColor White
        Write-Host "   默认密码: nacos" -ForegroundColor White
    }
} catch {
    Write-Host "⚠️  Nacos 可能还在启动中，请稍后手动验证" -ForegroundColor Yellow
    Write-Host "   访问地址: http://localhost:$NACOS_PORT/nacos" -ForegroundColor White
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
