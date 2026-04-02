# 下载并启动 Nacos 服务注册中心
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   下载并启动 Nacos 服务注册中心" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$NACOS_VERSION = "2.2.3"
$NACOS_HOME = "D:\nacos"
$NACOS_PORT = 8848
$DOWNLOAD_URL = "https://github.com/alibaba/nacos/releases/download/$NACOS_VERSION/nacos-server-$NACOS_VERSION.zip"
$ZIP_FILE = "D:\nacos-server-$NACOS_VERSION.zip"

# 检查 Nacos 是否已在运行
$nacosRunning = Get-NetTCPConnection -LocalPort $NACOS_PORT -ErrorAction SilentlyContinue
if ($nacosRunning) {
    Write-Host "✅ Nacos 已经在运行 (端口 $NACOS_PORT)" -ForegroundColor Green
    Write-Host "   访问地址: http://localhost:$NACOS_PORT/nacos" -ForegroundColor White
    exit 0
}

# 检查 Nacos 是否已安装
if (-not (Test-Path $NACOS_HOME)) {
    Write-Host "Nacos 未安装，开始下载..." -ForegroundColor Yellow
    Write-Host "下载地址: $DOWNLOAD_URL" -ForegroundColor Gray
    
    try {
        # 下载 Nacos
        Invoke-WebRequest -Uri $DOWNLOAD_URL -OutFile $ZIP_FILE -TimeoutSec 300
        Write-Host "✅ 下载完成" -ForegroundColor Green
        
        # 解压
        Write-Host "正在解压..." -ForegroundColor Cyan
        Expand-Archive -Path $ZIP_FILE -DestinationPath "D:\" -Force
        Rename-Item -Path "D:\nacos" -NewName "D:\nacos-backup" -ErrorAction SilentlyContinue
        Move-Item -Path "D:\nacos-$NACOS_VERSION" -Destination $NACOS_HOME
        Remove-Item $ZIP_FILE -Force
        Write-Host "✅ 解压完成" -ForegroundColor Green
    } catch {
        Write-Host "❌ 下载或解压失败: $_" -ForegroundColor Red
        Write-Host "请手动下载 Nacos:" -ForegroundColor Yellow
        Write-Host "  1. 访问: https://github.com/alibaba/nacos/releases" -ForegroundColor White
        Write-Host "  2. 下载: nacos-server-$NACOS_VERSION.zip" -ForegroundColor White
        Write-Host "  3. 解压到: D:\nacos" -ForegroundColor White
        exit 1
    }
}

# 启动 Nacos
Write-Host "正在启动 Nacos..." -ForegroundColor Cyan
Set-Location "$NACOS_HOME\bin"

# 检查 startup.cmd 是否存在
if (-not (Test-Path "startup.cmd")) {
    Write-Host "❌ 未找到 startup.cmd 文件" -ForegroundColor Red
    exit 1
}

# 使用 standalone 模式启动
Write-Host "执行: startup.cmd -m standalone" -ForegroundColor Gray
Start-Process -FilePath "cmd.exe" -ArgumentList "/c", "startup.cmd", "-m", "standalone" -WindowStyle Normal

Write-Host "⏳ 等待 Nacos 启动完成 (约 45 秒)..." -ForegroundColor Cyan
Start-Sleep -Seconds 45

# 验证 Nacos 是否启动成功
Write-Host "验证 Nacos 启动状态..." -ForegroundColor Cyan
$retryCount = 0
$maxRetries = 5
$started = $false

while ($retryCount -lt $maxRetries -and -not $started) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:$NACOS_PORT/nacos" -TimeoutSec 5 -ErrorAction Stop
        if ($response.StatusCode -eq 200) {
            $started = $true
            Write-Host "✅ Nacos 启动成功！" -ForegroundColor Green
            Write-Host "   访问地址: http://localhost:$NACOS_PORT/nacos" -ForegroundColor White
            Write-Host "   默认账号: nacos" -ForegroundColor White
            Write-Host "   默认密码: nacos" -ForegroundColor White
        }
    } catch {
        $retryCount++
        Write-Host "   尝试 $retryCount/$maxRetries..." -ForegroundColor Gray
        Start-Sleep -Seconds 5
    }
}

if (-not $started) {
    Write-Host "⚠️  Nacos 启动可能需要更长时间，请稍后手动验证" -ForegroundColor Yellow
    Write-Host "   访问地址: http://localhost:$NACOS_PORT/nacos" -ForegroundColor White
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Nacos 启动完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
