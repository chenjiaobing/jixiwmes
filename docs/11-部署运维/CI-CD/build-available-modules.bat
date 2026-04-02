@echo off
chcp 65001 >nul
echo ========================================
echo 构建所有可用模块（已移除问题 WMS 模块）
echo ========================================
echo.

cd /d %~dp0

echo [INFO] 开始清理并构建所有模块...
echo.

call mvn clean install -DskipTests -T 1C

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo √ 构建成功！
    echo ========================================
    echo.
    echo 已构建成功的模块:
    echo   - base-boot-parent
    echo   - base-boot-base (tools, core, api)
    echo   - base-boot-starter (lock)
    echo   - base-boot-module (activiti, system, mes, demo)
    echo   - base-cloud-module
    echo   - base-cloud-gateway, nacos
    echo   - base-cloud-system-start, lw, cus, supplier
    echo   - base-cloud-wms-busi-api
    echo.
    echo 暂时移除的问题模块:
    echo   X base-cloud-wms-basic
    echo   X base-cloud-wms-inbound
    echo   X base-cloud-wms-outbound
    echo   X base-cloud-wms-inventory
    echo   X base-cloud-wms-pda
    echo   X base-cloud-wms-print
    echo   X base-cloud-wms-agv
    echo.
    pause
) else (
    echo.
    echo ========================================
    echo X 构建失败！请检查上方错误日志
    echo ========================================
    echo.
    pause
)
