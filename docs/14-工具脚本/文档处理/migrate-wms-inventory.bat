@echo off
chcp 65001 >nul
echo ========================================
echo WMS 库存服务迁移工具 - Phase 4
echo ========================================
echo.

set SOURCE_BASE=D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\busi
set TARGET_BASE=D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-inventory\src\main\java\com\base\boot\basecloud\wms\inventory

echo [Step 1/3] 复制库存相关 Java 文件...
echo.

REM 创建目录结构
mkdir "%TARGET_BASE%\entity" 2>nul
mkdir "%TARGET_BASE%\mapper" 2>nul
mkdir "%TARGET_BASE%\service" 2>nul
mkdir "%TARGET_BASE%\service\impl" 2>nul
mkdir "%TARGET_BASE%\controller" 2>nul
mkdir "%TARGET_BASE%\vo" 2>nul

echo   正在复制 Entity 文件...
xcopy /E /I /Y "%SOURCE_BASE%\entity\BusiStock*" "%TARGET_BASE%\entity\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\entity\BusiPandian*" "%TARGET_BASE%\entity\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\entity\BusiDiaobo*" "%TARGET_BASE%\entity\" >nul
if %errorlevel% == 0 (echo   ✓ Entity 文件已复制) else (echo   ✗ Entity 文件复制失败)

echo   正在复制 Mapper 文件...
xcopy /E /I /Y "%SOURCE_BASE%\mapper\BusiStock*" "%TARGET_BASE%\mapper\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\mapper\BusiPandian*" "%TARGET_BASE%\mapper\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\mapper\BusiDiaobo*" "%TARGET_BASE%\mapper\" >nul
if %errorlevel% == 0 (echo   ✓ Mapper 文件已复制) else (echo   ✗ Mapper 文件复制失败)

echo   正在复制 Service 文件...
xcopy /E /I /Y "%SOURCE_BASE%\service\BusiStock*" "%TARGET_BASE%\service\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\service\impl\BusiStock*Impl.java" "%TARGET_BASE%\service\impl\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\service\BusiPandian*" "%TARGET_BASE%\service\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\service\impl\BusiPandian*Impl.java" "%TARGET_BASE%\service\impl\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\service\BusiDiaobo*" "%TARGET_BASE%\service\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\service\impl\BusiDiaobo*Impl.java" "%TARGET_BASE%\service\impl\" >nul
if %errorlevel% == 0 (echo   ✓ Service 文件已复制) else (echo   ✗ Service 文件复制失败)

echo   正在复制 Controller 文件...
xcopy /E /I /Y "%SOURCE_BASE%\controller\BusiStock*" "%TARGET_BASE%\controller\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\controller\BusiPandian*" "%TARGET_BASE%\controller\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\controller\BusiDiaobo*" "%TARGET_BASE%\controller\" >nul
if %errorlevel% == 0 (echo   ✓ Controller 文件已复制) else (echo   ✗ Controller 文件复制失败)

echo   正在复制 VO 文件...
xcopy /E /I /Y "%SOURCE_BASE%\vo\BusiStock*" "%TARGET_BASE%\vo\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\vo\BusiPandian*" "%TARGET_BASE%\vo\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\vo\BusiDiaobo*" "%TARGET_BASE%\vo\" >nul
if %errorlevel% == 0 (echo   ✓ VO 文件已复制) else (echo   ✗ VO 文件复制失败)

echo.
echo [Step 2/3] 复制 Mapper XML 文件...
echo.

mkdir "%TARGET_BASE%\..\..\..\resources\mapper" 2>nul
xcopy /E /I /Y "%SOURCE_BASE%\..\..\..\resources\mapper\wms\busi\BusiStock*" "%TARGET_BASE%\..\..\..\resources\mapper\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\..\..\..\resources\mapper\wms\busi\BusiPandian*" "%TARGET_BASE%\..\..\..\resources\mapper\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\..\..\..\resources\mapper\wms\busi\BusiDiaobo*" "%TARGET_BASE%\..\..\..\resources\mapper\" >nul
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
echo      查找：com.base.modules.wms.busi
echo      替换为：com.base.boot.basecloud.wms.inventory
echo      范围：base-cloud-wms-inventory/src/main/java
echo.
echo   3. 添加依赖到 pom.xml:
echo      ^<dependency^>
echo          ^<groupId^>com.base.boot^</groupId^>
echo          ^<artifactId^>base-cloud-wms-basic^</artifactId^>
echo          ^<version^>2.4.6^</version^>
echo      ^</dependency^>
echo.
echo   4. 编译验证
echo      mvn clean package -pl base-cloud-wms-inventory -am -DskipTests
echo.
echo ========================================
pause
