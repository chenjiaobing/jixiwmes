@echo off
chcp 65001 >nul
echo ========================================
echo WMS 基础数据服务 - Maven 编译验证
echo ========================================
echo.

cd /d D:\项目代码\jixiwmes\java\base-cloud-module

echo [准备] 检查 Maven 环境...
echo.

mvn --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ✗ Maven 未找到，请确保已安装并配置 MAVEN_HOME
    pause
    exit /b 1
)

echo ✓ Maven 环境正常
echo.

echo [Step 1/3] 清理旧的编译结果...
echo.
call mvn clean -pl base-cloud-wms-basic -am -DskipTests >nul
if %errorlevel% == 0 (
    echo   ✓ 清理完成
) else (
    echo   ⚠ 清理可能失败，继续执行
)
echo.

echo [Step 2/3] 编译基础数据服务...
echo.
echo   这可能需要 3-8 分钟，请耐心等待...
echo.

call mvn compile -pl base-cloud-wms-basic -am -DskipTests
set COMPILE_RESULT=%errorlevel%

echo.
echo [Step 3/3] 编译结果检查...
echo.

if %COMPILE_RESULT% == 0 (
    echo ========================================
    echo ✅ 编译成功！
    echo ========================================
    echo.
    echo 📊 编译统计:
    dir /s /b base-cloud-wms-basic\target\classes\com\base\boot\basecloud\wms\basic\*.class | find /c "class" > temp.txt
    set /p CLASS_COUNT=<temp.txt
    del temp.txt
    echo   编译生成的 class 文件：%CLASS_COUNT% 个
    echo.
    echo 🎉 Phase 1 迁移完成！
    echo.
    echo 下一步操作:
    echo.
    echo   1. 启动服务测试
    echo      在 IDEA 中运行 WmsBasicServiceApplication
    echo.
    echo   2. 访问 Swagger UI
    echo      http://localhost:8081/doc.html
    echo.
    echo   3. 测试 API 接口
    echo      测试基础的增删改查功能
    echo.
    echo   4. 继续其他 Phase 的迁移
    echo      参考 MIGRATION_GUIDE.md 文档
    echo.
) else (
    echo ========================================
    echo ✗ 编译失败！
    echo ========================================
    echo.
    echo 🔧 常见错误及解决方案:
    echo.
    echo   错误 1: 找不到符号/包不存在
    echo   解决：检查是否有遗漏的 import 替换
    echo         在 IDEA 中使用 Ctrl+Shift+F 全局搜索
    echo         "com.base.modules.wms.base"
    echo.
    echo   错误 2: 循环依赖
    echo   解决：检查 Service 之间的依赖关系
    echo         可能需要重构代码结构
    echo.
    echo   错误 3: 方法签名不一致
    echo   解决：对照原始代码修复方法签名
    echo.
    echo   错误 4: 缺少依赖
    echo   解决：检查 pom.xml 是否包含所有必要依赖
    echo         - base-boot-base-core
    echo         - base-system-local-api
    echo         - mybatis-plus-boot-starter
    echo         - druid-spring-boot-starter
    echo.
    echo 💡 建议:
    echo   1. 查看完整的编译错误日志（向上滚动）
    echo   2. 根据错误提示逐个修复
    echo   3. 如果问题较多，可以回滚重新执行迁移
    echo.
    echo   需要帮助？查看文档:
    echo   - MIGRATION_GUIDE.md
    echo   - MIGRATION_REPORT.md
    echo.
)

echo ========================================
pause
