# MES Controller Result 泛型修复脚本
# 自动修复所有 MES Controller 中的 Result 返回类型问题

$ErrorActionPreference = "Stop"
$basePath = "d:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\mes\controller"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "MES Controller Result 泛型修复工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 需要修复的文件列表
$files = @(
    "MesInspectionItemController.java",
    "MesProductionOrderController.java", 
    "MesOperationPlanController.java",
    "MesProcessRouteController.java"
)

$totalFixes = 0

foreach ($file in $files) {
    $filePath = Join-Path $basePath $file
    if (Test-Path $filePath) {
        Write-Host "`n[处理] $file" -ForegroundColor Yellow
        
        $content = Get-Content $filePath -Raw -Encoding UTF8
        $originalContent = $content
        
        # 规则 1: 替换 Result.ok("xxx") 为 Result.<String>ok("xxx")
        $content = $content -replace 'return Result\.ok\("([^"]+)"\);', 'return Result.<String>ok("$1");'
        
        # 规则 2: 替换 Result.ok(boolean 变量) 为 Result.<Boolean>ok(变量)
        $content = $content -replace 'return Result\.ok\((true|false)\);', 'return Result.<Boolean>ok($1);'
        
        if ($content -ne $originalContent) {
            # 写回文件
            Set-Content -Path $filePath -Value $content -Encoding UTF8 -NoNewline
            $fixCount = ([regex]::Matches($content, 'Result\.<[^>]+>ok')).Count - 
                       ([regex]::Matches($originalContent, 'Result\.<[^>]+>ok')).Count
            Write-Host "  修复 $fixCount 处 Result.ok() 调用" -ForegroundColor Green
            $totalFixes += $fixCount
        } else {
            Write-Host "  无需修复" -ForegroundColor Gray
        }
    } else {
        Write-Host "  文件不存在：$filePath" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "修复完成!" -ForegroundColor Green
Write-Host "共修复：$totalFixes 处" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "请执行以下命令验证编译:" -ForegroundColor Yellow
Write-Host "  cd d:\项目代码\jixiwmes\java" -ForegroundColor White
Write-Host "  mvn clean compile -pl base-boot-module-system -am -DskipTests" -ForegroundColor White
Write-Host ""
