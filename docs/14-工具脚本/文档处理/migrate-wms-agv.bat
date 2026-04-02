@echo off
chcp 65001 >nul
echo ========================================
echo WMS AGV 服务迁移工具 - Phase 7
echo ========================================
echo.

set SOURCE_BASE=D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\agv
set TARGET_BASE=D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-agv\src\main\java\com\base\boot\basecloud\wms\agv

echo [Step 1/3] 复制 AGV 相关 Java 文件...
echo.

REM 创建目录结构
mkdir "%TARGET_BASE%\entity" 2>nul
mkdir "%TARGET_BASE%\mapper" 2>nul
mkdir "%TARGET_BASE%\service" 2>nul
mkdir "%TARGET_BASE%\service\impl" 2>nul
mkdir "%TARGET_BASE%\controller" 2>nul
mkdir "%TARGET_BASE%\vo" 2>nul

echo   正在复制 Entity 文件...
xcopy /E /I /Y "%SOURCE_BASE%\entity\*" "%TARGET_BASE%\entity\" >nul
if %errorlevel% == 0 (echo   ✓ Entity 文件已复制) else (echo   ✗ Entity 文件复制失败)

echo   正在复制 Mapper 文件...
xcopy /E /I /Y "%SOURCE_BASE%\mapper\*" "%TARGET_BASE%\mapper\" >nul
if %errorlevel% == 0 (echo   ✓ Mapper 文件已复制) else (echo   ✗ Mapper 文件复制失败)

echo   正在复制 Service 文件...
xcopy /E /I /Y "%SOURCE_BASE%\service\*" "%TARGET_BASE%\service\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\service\impl\*Impl.java" "%TARGET_BASE%\service\impl\" >nul
if %errorlevel% == 0 (echo   ✓ Service 文件已复制) else (echo   ✗ Service 文件复制失败)

echo   正在复制 Controller 文件...
xcopy /E /I /Y "%SOURCE_BASE%\controller\*" "%TARGET_BASE%\controller\" >nul
if %errorlevel% == 0 (echo   ✓ Controller 文件已复制) else (echo   ✗ Controller 文件复制失败)

echo   正在复制 VO 文件...
xcopy /E /I /Y "%SOURCE_BASE%\vo\*" "%TARGET_BASE%\vo\" >nul
if %errorlevel% == 0 (echo   ✓ VO 文件已复制) else (echo   ✗ VO 文件复制失败)

echo.
echo ========================================
echo ✅ 文件复制完成！
echo ========================================
echo.
echo 📝 下一步操作:
echo.
echo   1. 在 IDEA 中打开 base-cloud-module 项目
echo.
echo   2. 按 Ctrl+Shift+R 进行全局替换
echo      查找：com.base.modules.wms.agv
echo      替换为：com.base.boot.basecloud.wms.agv
echo      范围：base-cloud-wms-agv/src/main/java
echo.
echo   3. 添加依赖到 pom.xml:
echo      - base-cloud-wms-basic
echo      - base-cloud-wms-inventory
echo      - netty-all (TCP 通信)
echo      - mqtt (消息队列)
echo      - websocket (实时推送)
echo.
echo   4. 编译验证
echo      mvn clean package -pl base-cloud-wms-agv -am -DskipTests
echo.
echo ========================================
pause
