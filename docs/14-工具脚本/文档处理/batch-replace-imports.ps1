# 批量替换 org.jeecg 包路径为 com.base
# 使用简单字符串替换，避免正则表达式问题

$basePath = "d:\项目代码\jixiwmes\java\base-boot-base\base-boot-base-core\src\main\java"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "批量替换 org.jeecg 导入为 com.base" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 定义替换规则 (使用简单字符串)
$replacements = @{
    'org.jeecg.common.system.vo' = 'com.base.common.system.vo'
    'org.jeecg.common.util' = 'com.base.common.util'
    'org.jeecg.common.system.util' = 'com.base.common.system.util'
    'org.jeecg.modules.base.mapper' = 'com.base.common.system.base.mapper'
    'org.jeecg.modules.base.entity' = 'com.base.common.system.base.entity'
    'org.jeecg.modules.base.service' = 'com.base.common.system.base.service'
    'org.jeecg.modules.base.service.impl' = 'com.base.common.system.base.service.impl'
}

$totalFiles = 0
$modifiedFiles = 0

foreach ($replacement in $replacements.GetEnumerator()) {
    $oldPattern = $replacement.Key
    $newPattern = $replacement.Value
    
    Write-Host "`n处理：$oldPattern → $newPattern" -ForegroundColor Yellow
    
    # 获取所有 Java 文件
    $files = Get-ChildItem -Path $basePath -Recurse -Filter *.java
    $totalFiles += $files.Count
    
    foreach ($file in $files) {
        try {
            $content = Get-Content $file.FullName -Raw -Encoding UTF8
            
            if ($content -match [regex]::Escape($oldPattern)) {
                # 执行替换
                $newContent = $content.Replace($oldPattern, $newPattern)
                
                # 保存文件
                Set-Content -Path $file.FullName -Value $newContent -Encoding UTF8 -NoNewline
                
                $modifiedFiles++
                Write-Host "  ✓ $($file.Name)" -ForegroundColor Gray
            }
        } catch {
            Write-Host "  ✗ 错误：$($_.Exception.Message)" -ForegroundColor Red
        }
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "批量替换完成!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "统计:" -ForegroundColor Cyan
Write-Host "  扫描文件总数：$totalFiles" -ForegroundColor White
Write-Host "  修改文件数：$modifiedFiles" -ForegroundColor White
Write-Host ""
