# JIXIWMS 微服务启动脚本 (JDK8 版本)
# 使用方法：.\start-all-services-jdk8.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   JIXIWMS 微服务启动脚本 (JDK8)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 设置项目根目录
$PROJECT_ROOT = "d:\项目代码\jixiwmes"

# 设置 JDK8 路径
$JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot"
$JAVA_BIN = "$JAVA_HOME\bin\java.exe"

# 检查 Java 环境
Write-Host "[Step 0] 检查 Java 环境..." -ForegroundColor Yellow
try {
    if (Test-Path $JAVA_BIN) {
        $javaVersion = & $JAVA_BIN -version 2>&1
        if ($javaVersion -like "*1.8*" -or $javaVersion -like "*8*") {
            Write-Host "✅ JDK 8 已安装" -ForegroundColor Green
            Write-Host "   路径：$JAVA_HOME" -ForegroundColor Gray
            Write-Host "   $javaVersion" -ForegroundColor Gray
        } else {
            Write-Host "⚠️  检测到非 JDK8 版本，可能导致兼容性问题" -ForegroundColor Yellow
            Write-Host "   $javaVersion" -ForegroundColor Gray
        }
    } else {
        Write-Host "❌ JDK 8 路径不存在：$JAVA_HOME" -ForegroundColor Red
        Write-Host "   请确认 JDK 安装路径" -ForegroundColor Gray
        exit 1
    }
} catch {
    Write-Host "❌ Java 检查失败" -ForegroundColor Red
    Write-Host "   $($_.Exception.Message)" -ForegroundColor Gray
    exit 1
}
Write-Host ""

# ========================================
# 1. 启动 Nacos
# ========================================
Write-Host "[Step 1] 启动 Nacos 注册中心..." -ForegroundColor Yellow

$nacosPath = "$PROJECT_ROOT\java\nacos\bin"
if (Test-Path $nacosPath) {
    # 检查 Nacos 是否已经运行
    $nacosRunning = Get-Process | Where-Object { $_.CommandLine -like "*nacos*" }
    if ($nacosRunning) {
        Write-Host "⚠️  Nacos 已经在运行" -ForegroundColor Yellow
    } else {
        Write-Host "正在启动 Nacos (单机模式)..." -ForegroundColor Cyan
        
        # 启动 Nacos (Windows 单机模式)
        Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$nacosPath'; .\startup.cmd -m standalone"
        
        Write-Host "⏳ 等待 Nacos 启动完成 (约 30 秒)..." -ForegroundColor Cyan
        Start-Sleep -Seconds 30
        
        # 验证 Nacos 是否启动成功
        try {
            $response = Invoke-WebRequest -Uri "http://localhost:8848/nacos/" -TimeoutSec 5 -UseBasicParsing
            if ($response.StatusCode -eq 200) {
                Write-Host "✅ Nacos 启动成功！访问地址：http://localhost:8848/nacos" -ForegroundColor Green
                Write-Host "   默认账号：nacos/nacos" -ForegroundColor Gray
            }
        } catch {
            Write-Host "⚠️  Nacos 可能还在启动中，请稍后手动验证" -ForegroundColor Yellow
        }
    }
} else {
    Write-Host "❌ Nacos 路径不存在：$nacosPath" -ForegroundColor Red
    Write-Host "   请确认 Nacos 安装路径" -ForegroundColor Gray
    exit 1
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
    
    # 使用 Maven 构建 (JDK8)
    mvn clean package -DskipTests -Dmaven.compiler.source=1.8 -Dmaven.compiler.target=1.8
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ Gateway 构建失败" -ForegroundColor Red
        Write-Host "   请检查编译错误" -ForegroundColor Gray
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
    Write-Host "   如需重启，请先停止现有进程" -ForegroundColor Gray
} else {
    Write-Host "正在启动 Gateway..." -ForegroundColor Cyan
    
    # 设置 JVM 参数 (JDK8 优化)
    $jvmArgs = @(
        "-Xms512m",
        "-Xmx1024m",
        "-XX:MetaspaceSize=128m",
        "-XX:MaxMetaspaceSize=256m",
        "-XX:+UseConcMarkSweepGC",
        "-XX:+UseParNewGC",
        "-Dfile.encoding=UTF-8"
    )
    
    # 启动 Gateway
    Start-Process java -ArgumentList $jvmArgs + @("-jar", "`"$gatewayJar`"", "--spring.profiles.active=dev") -WindowStyle Normal
    
    Write-Host "⏳ 等待 Gateway 启动完成 (约 15 秒)..." -ForegroundColor Cyan
    Start-Sleep -Seconds 15
    
    # 验证 Gateway 是否启动成功
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:9999/actuator/health" -TimeoutSec 5 -UseBasicParsing
        if ($response.StatusCode -eq 200) {
            Write-Host "✅ Gateway 启动成功！访问地址：http://localhost:9999" -ForegroundColor Green
        }
    } catch {
        Write-Host "⚠️  Gateway 可能还在启动中，请稍后手动验证" -ForegroundColor Yellow
        Write-Host "   查看日志：$gatewayPath\logs\" -ForegroundColor Gray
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
    
    # 使用 Maven 构建 (JDK8)
    mvn clean package -DskipTests -Dmaven.compiler.source=1.8 -Dmaven.compiler.target=1.8
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "❌ System 构建失败" -ForegroundColor Red
        Write-Host "   请检查编译错误" -ForegroundColor Gray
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
    Write-Host "   如需重启，请先停止现有进程" -ForegroundColor Gray
} else {
    Write-Host "正在启动 System..." -ForegroundColor Cyan
    
    # 设置 JVM 参数 (JDK8 优化)
    $jvmArgs = @(
        "-Xms1024m",
        "-Xmx2048m",
        "-XX:MetaspaceSize=256m",
        "-XX:MaxMetaspaceSize=512m",
        "-XX:+UseConcMarkSweepGC",
        "-XX:+UseParNewGC",
        "-Dfile.encoding=UTF-8"
    )
    
    # 启动 System
    Start-Process java -ArgumentList $jvmArgs + @("-jar", "`"$systemJar`"", "--spring.profiles.active=dev") -WindowStyle Normal
    
    Write-Host "⏳ 等待 System 启动完成 (约 20 秒)..." -ForegroundColor Cyan
    Start-Sleep -Seconds 20
    
    # 验证 System 是否启动成功
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:9001/actuator/health" -TimeoutSec 5 -UseBasicParsing
        if ($response.StatusCode -eq 200) {
            Write-Host "✅ System 模块启动成功！访问地址：http://localhost:9001" -ForegroundColor Green
        }
    } catch {
        Write-Host "⚠️  System 可能还在启动中，请稍后手动验证" -ForegroundColor Yellow
        Write-Host "   查看日志：$systemPath\logs\" -ForegroundColor Gray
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
Write-Host "常见问题排查:" -ForegroundColor Yellow
Write-Host "  • 查看文档：$PROJECT_ROOT\STARTUP_TROUBLESHOOTING.md" -ForegroundColor Gray
Write-Host ""

Set-Location $PROJECT_ROOT
Write-Host "按任意键退出..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
