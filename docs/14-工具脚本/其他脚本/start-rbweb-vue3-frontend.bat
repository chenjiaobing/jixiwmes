@echo off
chcp 65001 >nul
echo ========================================
echo   MES 系统前端服务快速启动脚本 (Vue3)
echo   Phase 9 - 路由配置与启动测试
echo ========================================
echo.

:: 检查 Node.js 是否安装
where node >nul 2>nul
if %errorlevel% neq 0 (
    echo [错误] 未检测到 Node.js，请先安装 Node.js
    pause
    exit /b 1
)

echo [信息] Node.js 版本:
node --version
echo.

:: 启动 rbWeb-vue3 (Vue3)
echo ========================================
echo   启动 rbWeb-vue3 (Vue3) 前端服务
echo ========================================
echo.

cd /d "%~dp0..\rbWeb-vue3"

if not exist "node_modules" (
    echo [信息] 首次运行，正在安装依赖...
    call npm install --registry=https://registry.npmmirror.com
) else (
    echo [信息] 依赖已存在，跳过安装
)

echo.
echo [信息] 启动 rbWeb-vue3 开发服务器...
echo [提示] 访问地址：http://localhost:5173
echo [提示] MES 模块路由:
echo   - 生产工单：http://localhost:5173/wms/mes/productionOrder
echo   - 工序计划：http://localhost:5173/wms/mes/operationPlan
echo   - 工艺路线：http://localhost:5173/wms/mes/processRoute
echo   - 工作中心：http://localhost:5173/wms/mes/workCenter
echo   - 检验项目：http://localhost:5173/wms/mes/inspectionItem
echo.

start http://localhost:5173

call npm run dev

pause
