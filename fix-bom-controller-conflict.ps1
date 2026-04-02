# 修复 BaseBomController Bean 名称冲突
# 使用方法：.\fix-bom-controller-conflict.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   修复 BaseBomController Bean 冲突" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$projectRoot = "d:\项目代码\jixiwmes\java\base-boot-module-system"
$mesControllerPath = "$projectRoot\src\main\java\com\base\modules\mes\controller\BaseBomController.java"
$wmsControllerPath = "$projectRoot\src\main\java\com\base\modules\wms\base\controller\BaseBomController.java"

Write-Host "[Step 1] 检查 MES Controller..." -ForegroundColor Yellow
if (Test-Path $mesControllerPath) {
    Write-Host "✅ 找到 MES BaseBomController" -ForegroundColor Green
    
    # 读取文件内容
    $content = Get-Content $mesControllerPath -Raw
    
    # 检查是否已经有自定义 Bean 名称
    if ($content -match '@RestController\("mesBaseBomController"\)') {
        Write-Host "⚠️  MES Controller 已经修复过" -ForegroundColor Yellow
    } else {
        # 替换 @RestController 为 @RestController("mesBaseBomController")
        $newContent = $content -replace '@RestController\s*\(', '@RestController("mesBaseBomController")('
        
        # 保存修改后的文件
        Set-Content $mesControllerPath $newContent -Encoding UTF8
        Write-Host "✅ 已修改 MES BaseBomController" -ForegroundColor Green
        Write-Host "   Bean 名称：mesBaseBomController" -ForegroundColor Gray
    }
} else {
    Write-Host "❌ 未找到 MES BaseBomController" -ForegroundColor Red
}
Write-Host ""

Write-Host "[Step 2] 检查 WMS Controller..." -ForegroundColor Yellow
if (Test-Path $wmsControllerPath) {
    Write-Host "✅ 找到 WMS BaseBomController" -ForegroundColor Green
    
    # 读取文件内容
    $content = Get-Content $wmsControllerPath -Raw
    
    # 检查是否已经有自定义 Bean 名称
    if ($content -match '@RestController\("wmsBaseBomController"\)') {
        Write-Host "⚠️  WMS Controller 已经修复过" -ForegroundColor Yellow
    } else {
        # 替换 @RestController 为 @RestController("wmsBaseBomController")
        $newContent = $content -replace '@RestController\s*\(', '@RestController("wmsBaseBomController")('
        
        # 保存修改后的文件
        Set-Content $wmsControllerPath $newContent -Encoding UTF8
        Write-Host "✅ 已修改 WMS BaseBomController" -ForegroundColor Green
        Write-Host "   Bean 名称：wmsBaseBomController" -ForegroundColor Gray
    }
} else {
    Write-Host "❌ 未找到 WMS BaseBomController" -ForegroundColor Red
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   修复完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步操作:" -ForegroundColor Yellow
Write-Host "  1. 重新构建项目：mvn clean package -DskipTests" -ForegroundColor White
Write-Host "  2. 重新启动服务：java -jar target\base-cloud-system-start-2.4.6.jar" -ForegroundColor White
Write-Host ""
