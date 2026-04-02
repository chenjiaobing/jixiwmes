# 下载并安装 Nacos
$ErrorActionPreference = "Continue"

$NACOS_VERSION = "2.2.3"
$NACOS_HOME = "D:\nacos"
$DOWNLOAD_URL = "https://github.com/alibaba/nacos/releases/download/$NACOS_VERSION/nacos-server-$NACOS_VERSION.zip"
$ZIP_FILE = "D:\nacos-server-$NACOS_VERSION.zip"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   下载并安装 Nacos v$NACOS_VERSION" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Nacos 是否已在运行
$nacosRunning = Get-NetTCPConnection -LocalPort 8848 -ErrorAction SilentlyContinue
if ($nacosRunning) {
    Write-Host "✅ Nacos 已经在运行 (端口 8848)" -ForegroundColor Green
    exit 0
}

# 检查 Nacos 是否已安装
if (Test-Path $NACOS_HOME) {
    Write-Host "✅ Nacos 已安装在 $NACOS_HOME" -ForegroundColor Green
} else {
    Write-Host "正在下载 Nacos..." -ForegroundColor Yellow
    Write-Host "下载地址: $DOWNLOAD_URL" -ForegroundColor Gray
    
    try {
        # 下载 Nacos
        $webClient = New-Object System.Net.WebClient
        $webClient.DownloadFile($DOWNLOAD_URL, $ZIP_FILE)
        Write-Host "✅ 下载完成" -ForegroundColor Green
        
        # 解压
        Write-Host "正在解压..." -ForegroundColor Cyan
        Expand-Archive -Path $ZIP_FILE -DestinationPath "D:\" -Force
        
        # 重命名文件夹
        $extractedFolder = "D:\nacos-$NACOS_VERSION"
        if (Test-Path $extractedFolder) {
            if (Test-Path $NACOS_HOME) {
                Write-Host "备份现有 Nacos..." -ForegroundColor Gray
                Rename-Item -Path $NACOS_HOME -NewName "D:\nacos-backup-$(Get-Date -Format 'yyyyMMdd-HHmmss')" -Force
            }
            Move-Item -Path $extractedFolder -Destination $NACOS_HOME
            Write-Host "✅ 解压完成" -ForegroundColor Green
        }
        
        # 清理下载的 zip 文件
        Remove-Item $ZIP_FILE -Force -ErrorAction SilentlyContinue
        
    } catch {
        Write-Host "❌ 下载或解压失败: $_" -ForegroundColor Red
        Write-Host ""
        Write-Host "请手动下载 Nacos:" -ForegroundColor Yellow
        Write-Host "  1. 访问: https://github.com/alibaba/nacos/releases" -ForegroundColor White
        Write-Host "  2. 下载: nacos-server-$NACOS_VERSION.zip" -ForegroundColor White
        Write-Host "  3. 解压到: $NACOS_HOME" -ForegroundColor White
        exit 1
    }
}

# 验证安装
Write-Host "验证 Nacos 安装..." -ForegroundColor Cyan
if (-not (Test-Path "$NACOS_HOME\bin\startup.cmd")) {
    Write-Host "❌ 未找到 startup.cmd 文件" -ForegroundColor Red
    exit 1
}
Write-Host "✅ Nacos 安装验证成功" -ForegroundColor Green

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Nacos 安装完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "安装目录: $NACOS_HOME" -ForegroundColor White
Write-Host "启动命令: $NACOS_HOME\bin\startup.cmd -m standalone" -ForegroundColor White
Write-Host ""
