@echo off
chcp 65001 >nul
echo ========================================
echo 检查包路径替换是否完成
echo ========================================
echo.

cd /d D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java

echo [检查] 查找未替换的包路径...
echo.

findstr /s /m /i "com.base.modules.wms.base" *.java > check_result.txt 2>nul

if %errorlevel% == 0 (
    echo ⚠️  发现未替换的包路径！
    echo.
    echo 以下文件仍包含旧的包路径:
    type check_result.txt
    echo.
    echo 📝 建议:
    echo   1. 在 IDEA 中重新执行全局替换
    echo   2. 确保替换范围正确
    echo   3. 使用正则表达式模式
    echo.
    del check_result.txt >nul 2>&1
    pause
    exit /b 1
) else (
    echo ✅ 太好了！所有文件的包路径都已正确替换！
    echo.
    echo 下一步：Maven 编译验证
    echo.
    echo 请运行编译脚本:
    echo   cd D:\项目代码\jixiwmes\java
    echo   .\compile-wms-basic.bat
    echo.
    del check_result.txt >nul 2>&1
)

echo ========================================
pause
