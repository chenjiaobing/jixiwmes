@echo off
chcp 65001 >nul
title JIXIWMS 微服务一键启动 (JDK8)

echo ========================================
echo    JIXIWMS 微服务一键启动 (JDK8)
echo ========================================
echo.

:: 设置 JDK8 路径
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot
set PATH=%JAVA_HOME%\bin;%PATH%

:: 检查 Java 环境
echo [Step 0] 检查 Java 环境...
"%JAVA_HOME%\bin\java.exe" -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Java 未安装或未配置环境变量
    echo    请检查路径：%JAVA_HOME%
    pause
    exit /b 1
)
echo ✅ Java 已安装
"%JAVA_HOME%\bin\java.exe" -version
echo.

:: 设置项目根目录
set PROJECT_ROOT=d:\项目代码\jixiwmes

:: ========================================
:: 1. 启动 Nacos
:: ========================================
echo [Step 1] 启动 Nacos 注册中心...
cd /d "%PROJECT_ROOT%\java\nacos\bin"
if exist "startup.cmd" (
    echo 正在启动 Nacos (单机模式)...
    start "Nacos" cmd /k "cd /d "%PROJECT_ROOT%\java\nacos\bin" && startup.cmd -m standalone"
    echo ⏳ 等待 Nacos 启动完成 (约 30 秒)...
    timeout /t 30 /nobreak >nul
    echo ✅ Nacos 已启动，访问地址：http://localhost:8848/nacos
    echo    默认账号：nacos/nacos
) else (
    echo ❌ Nacos 启动脚本不存在
    pause
    exit /b 1
)
echo.

:: ========================================
:: 2. 构建并启动 Gateway
:: ========================================
echo [Step 2] 构建并启动 Gateway 网关...
cd /d "%PROJECT_ROOT%\java\base-cloud-module\base-cloud-gateway"

if not exist "target\base-cloud-gateway-2.4.6.jar" (
    echo Gateway JAR 不存在，正在构建...
    call mvn clean package -DskipTests -Dmaven.compiler.source=1.8 -Dmaven.compiler.target=1.8
    if %errorlevel% neq 0 (
        echo ❌ Gateway 构建失败
        pause
        exit /b 1
    )
    echo ✅ Gateway 构建完成
) else (
    echo ✅ Gateway JAR 已存在
)

echo 正在启动 Gateway...
start "Gateway" cmd /k "cd /d "%PROJECT_ROOT%\java\base-cloud-module\base-cloud-gateway" && java -Xms512m -Xmx1024m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=256m -jar target\base-cloud-gateway-2.4.6.jar --spring.profiles.active=dev"
echo ⏳ 等待 Gateway 启动完成 (约 15 秒)...
timeout /t 15 /nobreak >nul
echo ✅ Gateway 已启动，访问地址：http://localhost:9999
echo.

:: ========================================
:: 3. 构建并启动 System 模块
:: ========================================
echo [Step 3] 构建并启动 System 模块...
cd /d "%PROJECT_ROOT%\java\base-boot-module-system"

if not exist "target\base-boot-module-system-2.4.6.jar" (
    echo System JAR 不存在，正在构建...
    call mvn clean package -DskipTests -Dmaven.compiler.source=1.8 -Dmaven.compiler.target=1.8
    if %errorlevel% neq 0 (
        echo ❌ System 构建失败
        pause
        exit /b 1
    )
    echo ✅ System 构建完成
) else (
    echo ✅ System JAR 已存在
)

echo 正在启动 System...
start "System" cmd /k "cd /d "%PROJECT_ROOT%\java\base-boot-module-system" && java -Xms1024m -Xmx2048m -XX:MetaspaceSize=256m -XX:MaxMetaspaceSize=512m -jar target\base-boot-module-system-2.4.6.jar --spring.profiles.active=dev"
echo ⏳ 等待 System 启动完成 (约 20 秒)...
timeout /t 20 /nobreak >nul
echo ✅ System 模块已启动，访问地址：http://localhost:9001
echo.

:: ========================================
:: 总结
:: ========================================
echo ========================================
echo    启动完成
echo ========================================
echo.
echo 已启动的服务:
echo   ✅ Nacos:      http://localhost:8848/nacos
echo   ✅ Gateway:    http://localhost:9999
echo   ✅ System:     http://localhost:9001
echo.
echo 访问测试:
echo   • Gateway 接口：http://localhost:9999/sys/user/list
echo   • System 接口：http://localhost:9001/sys/user/list
echo.
echo 查看日志:
echo   • Gateway 日志：%PROJECT_ROOT%\java\base-cloud-module\base-cloud-gateway\logs\
echo   • System 日志：%PROJECT_ROOT%\java\base-boot-module-system\logs\
echo.
echo 停止服务:
echo   • 直接关闭对应的命令行窗口即可
echo.
echo 常见问题排查:
echo   • 查看文档：%PROJECT_ROOT%\STARTUP_TROUBLESHOOTING.md
echo.

pause
