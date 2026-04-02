@echo off
chcp 65001 >nul
echo ========================================
echo WMS Phase 1 - 包路径自动替换工具
echo ========================================
echo.

echo 📝 由于 PowerShell 编码限制，推荐使用以下方法:
echo.
echo   方法一：使用 IDEA（最快，推荐）
echo   ========================================
echo.
echo   1. 打开 IDEA，加载 base-cloud-module 项目
echo.
echo   2. 按 Ctrl+Shift+R 打开全局替换
echo.
echo   3. 第一次替换 - Java 文件
echo      查找：com\.base\.modules\.wms\.base
echo      替换：com.base.boot.basecloud.wms.basic
echo      范围：base-cloud-wms-basic/src/main/java
echo      点击：Replace All
echo.
echo   4. 第二次替换 - XML 文件（如果有）
echo      查找：namespace="com\.base\.modules\.wms\.base
echo      替换：namespace="com.base.boot.basecloud.wms.basic
echo      范围：base-cloud-wms-basic/src/main/resources
echo      点击：Replace All
echo.
echo   完成时间：约 3-5 分钟
echo.
echo ========================================
echo.
echo   方法二：使用文本编辑器批量替换
echo   ========================================
echo.
echo   1. 使用 VS Code 或 Notepad++ 打开目录:
echo      D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic
echo.
echo   2. 使用"在文件中查找替换"功能
echo.
echo   3. 替换规则同方法一
echo.
echo ========================================
echo.
echo ✅ 完成后运行编译验证脚本:
echo    cd D:\项目代码\jixiwmes\java
echo    .\compile-wms-basic.bat
echo.
pause
