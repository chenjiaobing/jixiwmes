@echo off
chcp 65001 >nul
cls
echo.
echo ========================================
echo   MES 系统全面功能测试 - 一键启动
echo   Phase 10 - 快速启动手册
echo ========================================
echo.
echo [信息] 正在检查环境...
echo.

:: 检查 Node.js
where node >nul 2>nul
if %errorlevel% neq 0 (
    echo [错误] 未检测到 Node.js，请先安装 Node.js
    pause
    exit /b 1
) else (
    for /f "tokens=*" %%i in ('node --version') do set NODE_VERSION=%%i
    echo [成功] Node.js 已安装：%NODE_VERSION%
)

:: 检查 Maven
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo [警告] 未检测到 Maven，请确保 Maven 已安装并配置到 PATH
    echo [提示] 后端服务可能需要手动启动
) else (
    for /f "tokens=*" %%i in ('mvn --version ^| findstr Apache') do set MVN_VERSION=%%i
    echo [成功] Maven 已安装：%MVN_VERSION%
)

echo.
echo ========================================
echo   请选择启动方式:
echo ========================================
echo.
echo   1. 仅启动后端服务
echo   2. 仅启动 rbWeb (Vue2) 前端
echo   3. 仅启动 rbWeb-vue3 (Vue3) 前端
echo   4. 同时启动后端 + rbWeb (Vue2)
echo   5. 同时启动后端 + rbWeb-vue3 (Vue3)
echo   6. 同时启动所有服务 (后端 + Vue2 + Vue3)
echo   7. 查看快速启动手册
echo.

set /p choice="请输入选项 (1-7): "

if "%choice%"=="1" goto START_BACKEND
if "%choice%"=="2" goto START_VUE2
if "%choice%"=="3" goto START_VUE3
if "%choice%"=="4" goto START_BACKEND_VUE2
if "%choice%"=="5" goto START_BACKEND_VUE3
if "%choice%"=="6" goto START_ALL
if "%choice%"=="7" goto SHOW_GUIDE

echo [错误] 无效的选项!
pause
exit /b 1

:START_BACKEND
echo.
echo ========================================
echo   启动后端服务...
echo ========================================
echo.
start "MES 后端服务" cmd /k "cd /d %~dp0java\base-boot-module-system && echo 正在启动后端服务... && mvn spring-boot:run"
echo [成功] 后端服务已在独立窗口启动
echo [提示] Swagger UI: http://localhost:8080/swagger-ui.html
goto WAIT_AND_OPEN_BROWSER

:START_VUE2
echo.
echo ========================================
echo   启动 rbWeb (Vue2) 前端...
echo ========================================
echo.
cd /d "%~dp0rbWeb"
if not exist "node_modules" (
    echo [信息] 首次运行，正在安装依赖...
    call npm install --registry=https://registry.npmmirror.com
)
start "rbWeb (Vue2)" cmd /k "cd /d %~dp0rbWeb && echo 正在启动 rbWeb (Vue2)... && npm run serve"
echo [成功] rbWeb (Vue2) 已在独立窗口启动
echo [提示] 访问地址：http://localhost:3000
timeout /t 5 >nul
start http://localhost:3000
goto END

:START_VUE3
echo.
echo ========================================
echo   启动 rbWeb-vue3 (Vue3) 前端...
echo ========================================
echo.
cd /d "%~dp0rbWeb-vue3"
if not exist "node_modules" (
    echo [信息] 首次运行，正在安装依赖...
    call npm install --registry=https://registry.npmmirror.com
)
start "rbWeb-vue3 (Vue3)" cmd /k "cd /d %~dp0rbWeb-vue3 && echo 正在启动 rbWeb-vue3 (Vue3)... && npm run dev"
echo [成功] rbWeb-vue3 (Vue3) 已在独立窗口启动
echo [提示] 访问地址：http://localhost:5173
timeout /t 5 >nul
start http://localhost:5173
goto END

:START_BACKEND_VUE2
call :START_BACKEND
timeout /t 10 >nul
call :START_VUE2
goto END

:START_BACKEND_VUE3
call :START_BACKEND
timeout /t 10 >nul
call :START_VUE3
goto END

:START_ALL
call :START_BACKEND
timeout /t 5 >nul
call :START_VUE2
timeout /t 5 >nul
call :START_VUE3
goto END

:SHOW_GUIDE
echo.
echo ========================================
echo   打开快速启动手册...
echo ========================================
echo.
start notepad.exe "%~dp0MES_QUICK_START_TEST.md"
echo [成功] 已打开快速启动手册
goto END

:WAIT_AND_OPEN_BROWSER
timeout /t 10 >nul
start http://localhost:8080/swagger-ui.html

:END
echo.
echo ========================================
echo   启动完成!
echo ========================================
echo.
echo [提示] 请在各个窗口查看服务状态
echo [提示] 按照快速启动手册进行测试
echo [文档] MES_QUICK_START_TEST.md
echo.
pause
