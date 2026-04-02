@echo off
chcp 65001 >nul
echo ========================================
echo WMS 基础数据服务 - 包路径替换指南
echo ========================================
echo.

echo 📝 由于 PowerShell 编码限制，请手动执行包路径替换：
echo.
echo   方法一：使用 IDEA（推荐，最快 5 分钟）
echo   ========================================
echo.
echo   1. 打开 IDEA，加载 base-cloud-module 项目
echo.
echo   2. 按 Ctrl+Shift+R 打开全局替换
echo.
echo   3. 第一次替换 - Java 文件
echo      查找：com.base.modules.wms.base
echo      替换：com.base.boot.basecloud.wms.basic
echo      范围：base-cloud-wms-basic/src/main/java
echo      点击 "Replace All"
echo.
echo   4. 第二次替换 - XML 文件（如果有）
echo      查找：namespace="com.base.modules.wms.base
echo      替换：namespace="com.base.boot.basecloud.wms.basic
echo      范围：base-cloud-wms-basic/src/main/resources
echo      点击 "Replace All"
echo.
echo   5. 验证替换结果
echo      打开任意一个 Java 文件，检查包路径是否正确
echo.
echo ========================================
echo.
echo   方法二：使用文本编辑器批量替换
echo   ========================================
echo.
echo   1. 下载并安装 Notepad++ 或 VS Code
echo.
echo   2. 使用编辑器打开 base-cloud-wms-basic 目录
echo.
echo   3. 使用"在文件中查找替换"功能
echo.
echo   4. 替换规则同方法一
echo.
echo ========================================
echo.
echo ✅ 完成后继续下一步：Maven 编译验证
echo.
pause
