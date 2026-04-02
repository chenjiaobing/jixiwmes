@echo off
chcp 65001 >nul
echo ========================================
echo WMS 基础数据服务迁移工具
echo ========================================
echo.

set SOURCE_BASE=D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\base
set TARGET_BASE=D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic

echo [Step 1/3] 复制 Java 源代码文件...
echo.

xcopy /E /I /Y "%SOURCE_BASE%\entity" "%TARGET_BASE%\entity" >nul
if %errorlevel% == 0 (echo   ✓ Entity 文件已复制) else (echo   ✗ Entity 文件复制失败)

xcopy /E /I /Y "%SOURCE_BASE%\mapper" "%TARGET_BASE%\mapper" >nul
if %errorlevel% == 0 (echo   ✓ Mapper 文件已复制) else (echo   ✗ Mapper 文件复制失败)

xcopy /E /I /Y "%SOURCE_BASE%\service" "%TARGET_BASE%\service" >nul
if %errorlevel% == 0 (echo   ✓ Service 文件已复制) else (echo   ✗ Service 文件复制失败)

xcopy /E /I /Y "%SOURCE_BASE%\controller" "%TARGET_BASE%\controller" >nul
if %errorlevel% == 0 (echo   ✓ Controller 文件已复制) else (echo   ✗ Controller 文件复制失败)

xcopy /E /I /Y "%SOURCE_BASE%\vo" "%TARGET_BASE%\vo" >nul
if %errorlevel% == 0 (echo   ✓ VO 文件已复制) else (echo   ✗ VO 文件复制失败)

echo.
echo [Step 2/3] 复制 Mapper XML 文件...
echo.

mkdir "%TARGET_BASE%\..\..\..\resources\mapper" 2>nul
xcopy /E /I /Y "%SOURCE_BASE%\..\..\..\resources\mapper\wms\base" "%TARGET_BASE%\..\..\..\resources\mapper" >nul
if %errorlevel% == 0 (echo   ✓ Mapper XML 文件已复制) else (echo   ⚠ Mapper XML 文件未找到或复制失败)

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
echo      查找：com.base.modules.wms.base
echo      替换为：com.base.boot.basecloud.wms.basic
echo      范围：base-cloud-wms-basic/src/main/java
echo.
echo   3. 再次按 Ctrl+Shift+R 替换 Mapper XML
echo      查找：namespace="com.base.modules.wms.base
echo      替换为：namespace="com.base.boot.basecloud.wms.basic
echo      范围：base-cloud-wms-basic/src/main/resources
echo.
echo   4. 编译验证
echo      mvn clean package -pl base-cloud-wms-basic -am -DskipTests
echo.
echo ========================================
pause
