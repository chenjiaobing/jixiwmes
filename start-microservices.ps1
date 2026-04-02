# 微服务启动脚本
# 启动顺序: Nacos -> Gateway -> base-cloud-system-start

param(
    [switch]$SkipNacos,
    [switch]$SkipGateway,
    [switch]$SkipSystem
)

$PROJECT_ROOT = "d:\项目代码\jixiwmes"
$NACOS_HOME = "D:\nacos"
$NACOS_PORT = 8848

function Write-Header {
    param($Title)
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "   $Title" -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
}

function Test-Service {
    param($Port, $Name)
    $connection = Get-NetTCPConnection -LocalPort $Port -ErrorAction SilentlyContinue
    if ($connection) {
        return $true
    }
    return $false
}

function Wait-ForService {
    param($Port, $Name, $Url, $Timeout = 60)
    Write-Host "等待 $Name 启动 (端口 $Port)..." -ForegroundColor Cyan
    $startTime = Get-Date
    $retryCount = 0
    
    while ($retryCount -lt $Timeout) {
        if (Test-Service -Port $Port -Name $Name) {
            try {
                $response = Invoke-WebRequest -Uri $Url -TimeoutSec 5 -ErrorAction Stop
                if ($response.StatusCode -eq 200) {
                    Write-Host "✅ $Name 启动成功！" -ForegroundColor Green
                    return $true
                }
            } catch {
                # 继续等待
            }
        }
        
        $retryCount++
        Write-Host "  等待中... $retryCount/${Timeout}s" -ForegroundColor Gray
        Start-Sleep -Seconds 1
    }
    
    Write-Host "❌ $Name 启动超时" -ForegroundColor Red
    return $false
}

# ==================== 步骤 1: 启动 Nacos ====================
if (-not $SkipNacos) {
    Write-Header -Title "步骤 1: 启动 Nacos 服务注册中心"
    
    # 检查 Nacos 是否已在运行
    if (Test-Service -Port $NACOS_PORT -Name "Nacos") {
        Write-Host "✅ Nacos 已经在运行 (端口 $NACOS_PORT)" -ForegroundColor Green
    } else {
        # 检查 Nacos 是否已安装
        if (-not (Test-Path $NACOS_HOME)) {
            Write-Host "❌ Nacos 未安装，请先安装 Nacos" -ForegroundColor Red
            Write-Host "   下载地址: https://github.com/alibaba/nacos/releases" -ForegroundColor Yellow
            Write-Host "   建议版本: nacos-server-2.2.3" -ForegroundColor Yellow
            Write-Host "   解压到: D:\nacos" -ForegroundColor Yellow
            exit 1
        }
        
        # 启动 Nacos
        Write-Host "正在启动 Nacos..." -ForegroundColor Cyan
        Set-Location "$NACOS_HOME\bin"
        
        if (-not (Test-Path "startup.cmd")) {
            Write-Host "❌ 未找到 startup.cmd 文件" -ForegroundColor Red
            exit 1
        }
        
        # 使用 standalone 模式启动
        Start-Process -FilePath "cmd.exe" -ArgumentList "/c", "startup.cmd", "-m", "standalone" -WindowStyle Normal
        
        # 等待 Nacos 启动
        $nacosStarted = Wait-ForService -Port $NACOS_PORT -Name "Nacos" -Url "http://localhost:$NACOS_PORT/nacos" -Timeout 60
        
        if (-not $nacosStarted) {
            Write-Host "❌ Nacos 启动失败，请检查日志" -ForegroundColor Red
            exit 1
        }
        
        Write-Host "   访问地址: http://localhost:$NACOS_PORT/nacos" -ForegroundColor White
        Write-Host "   默认账号: nacos" -ForegroundColor White
        Write-Host "   默认密码: nacos" -ForegroundColor White
    }
} else {
    Write-Host "跳过 Nacos 启动" -ForegroundColor Yellow
}

# ==================== 步骤 2: 启动 Gateway ====================
if (-not $SkipGateway) {
    Write-Header -Title "步骤 2: 启动 Gateway 网关服务"
    
    $gatewayPort = 9999
    $gatewayPath = "$PROJECT_ROOT\java\base-cloud-module\base-cloud-gateway"
    $gatewayJar = "$gatewayPath\target\base-cloud-gateway-2.4.6.jar"
    
    # 检查 Gateway 是否已在运行
    if (Test-Service -Port $gatewayPort -Name "Gateway") {
        Write-Host "✅ Gateway 已经在运行 (端口 $gatewayPort)" -ForegroundColor Green
    } else {
        # 检查 JAR 文件是否存在
        if (-not (Test-Path $gatewayJar)) {
            Write-Host "Gateway JAR 不存在，正在构建..." -ForegroundColor Cyan
            Set-Location $gatewayPath
            mvn clean package -DskipTests
            
            if ($LASTEXITCODE -ne 0) {
                Write-Host "❌ Gateway 构建失败" -ForegroundColor Red
                exit 1
            }
        }
        
        # 启动 Gateway
        Write-Host "正在启动 Gateway..." -ForegroundColor Cyan
        Set-Location $gatewayPath
        Start-Process -FilePath "java" -ArgumentList "-jar", "target\base-cloud-gateway-2.4.6.jar", "--spring.profiles.active=dev" -WindowStyle Normal
        
        # 等待 Gateway 启动
        $gatewayStarted = Wait-ForService -Port $gatewayPort -Name "Gateway" -Url "http://localhost:$gatewayPort/actuator/health" -Timeout 45
        
        if (-not $gatewayStarted) {
            Write-Host "❌ Gateway 启动失败，请检查日志" -ForegroundColor Red
            exit 1
        }
        
        Write-Host "   访问地址: http://localhost:$gatewayPort" -ForegroundColor White
    }
} else {
    Write-Host "跳过 Gateway 启动" -ForegroundColor Yellow
}

# ==================== 步骤 3: 启动 base-cloud-system-start ====================
if (-not $SkipSystem) {
    Write-Header -Title "步骤 3: 启动 base-cloud-system-start 系统服务"
    
    $systemPort = 9002
    $systemPath = "$PROJECT_ROOT\java\base-cloud-module\base-cloud-system-start"
    $systemJar = "$systemPath\target\base-cloud-system-start-2.4.6.jar"
    
    # 检查系统服务是否已在运行
    if (Test-Service -Port $systemPort -Name "System") {
        Write-Host "✅ base-cloud-system-start 已经在运行 (端口 $systemPort)" -ForegroundColor Green
    } else {
        # 检查 JAR 文件是否存在
        if (-not (Test-Path $systemJar)) {
            Write-Host "System JAR 不存在，正在构建..." -ForegroundColor Cyan
            Set-Location $systemPath
            mvn clean package -DskipTests
            
            if ($LASTEXITCODE -ne 0) {
                Write-Host "❌ System 构建失败" -ForegroundColor Red
                exit 1
            }
        }
        
        # 启动系统服务
        Write-Host "正在启动 base-cloud-system-start..." -ForegroundColor Cyan
        Set-Location $systemPath
        Start-Process -FilePath "java" -ArgumentList "-jar", "target\base-cloud-system-start-2.4.6.jar", "--spring.profiles.active=dev" -WindowStyle Normal
        
        # 等待系统服务启动
        $systemStarted = Wait-ForService -Port $systemPort -Name "System" -Url "http://localhost:$systemPort/actuator/health" -Timeout 60
        
        if (-not $systemStarted) {
            Write-Host "❌ base-cloud-system-start 启动失败，请检查日志" -ForegroundColor Red
            exit 1
        }
        
        Write-Host "   访问地址: http://localhost:$systemPort" -ForegroundColor White
    }
} else {
    Write-Host "跳过 System 启动" -ForegroundColor Yellow
}

# ==================== 启动完成 ====================
Write-Header -Title "所有服务启动完成"

Write-Host "已启动的服务:" -ForegroundColor Green
if (Test-Service -Port $NACOS_PORT -Name "Nacos") {
    Write-Host "  ✅ Nacos:     http://localhost:$NACOS_PORT/nacos" -ForegroundColor White
}
if (Test-Service -Port 9999 -Name "Gateway") {
    Write-Host "  ✅ Gateway:   http://localhost:9999" -ForegroundColor White
}
if (Test-Service -Port 9002 -Name "System") {
    Write-Host "  ✅ System:    http://localhost:9002" -ForegroundColor White
}

Write-Host ""
Write-Host "服务注册状态检查:" -ForegroundColor Yellow
if (Test-Service -Port $NACOS_PORT -Name "Nacos") {
    try {
        $services = Invoke-WebRequest -Uri "http://localhost:$NACOS_PORT/nacos/v1/ns/service/list?pageNo=1&pageSize=10" -TimeoutSec 5
        Write-Host "  Nacos 服务列表: $services" -ForegroundColor Gray
    } catch {
        Write-Host "  请登录 Nacos 控制台查看服务注册状态" -ForegroundColor Gray
    }
}

Write-Host ""
Write-Host "停止服务命令:" -ForegroundColor Yellow
Write-Host "  停止所有: taskkill /F /IM java.exe" -ForegroundColor Gray
Write-Host ""

Set-Location $PROJECT_ROOT
