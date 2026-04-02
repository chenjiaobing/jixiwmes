# 修复 UTF-8 BOM 编码问题
# 功能：批量移除 Java 文件中的 BOM 标记（\ufeff）

$ErrorActionPreference = "Stop"
$targetBase = "D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\system\mes"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "修复 UTF-8 BOM 编码问题" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[Step 1] 扫描包含 BOM 的文件..." -ForegroundColor Yellow

$javaFiles = Get-ChildItem -Path $targetBase -Filter "*.java" -Recurse
$bomFiles = @()
$fixedCount = 0

foreach ($file in $javaFiles) {
    try {
        # 读取文件的原始字节
        $bytes = [System.IO.File]::ReadAllBytes($file.FullName)
        
        # 检查是否包含 UTF-8 BOM (EF BB BF)
        if ($bytes.Length -ge 3 -and 
            $bytes[0] -eq 0xEF -and 
            $bytes[1] -eq 0xBB -and 
            $bytes[2] -eq 0xBF) {
            
            $bomFiles += $file
            Write-Host "  发现 BOM: $($file.Name)" -ForegroundColor Red
            
            # 移除 BOM 并重新保存
            $content = Get-Content $file.FullName -Raw -Encoding UTF8
            $noBomContent = $content -replace '^\ufeff', ''
            
            # 使用 UTF-8 无 BOM 编码保存
            [System.IO.File]::WriteAllText(
                $file.FullName, 
                $noBomContent, 
                (New-Object System.Text.UTF8Encoding $false)
            )
            
            $fixedCount++
            Write-Host "    ✓ 已修复" -ForegroundColor Green
        }
    }
    catch {
        Write-Host "  处理失败 $($file.Name): $($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "修复完成！" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "统计信息:" -ForegroundColor Yellow
Write-Host "  扫描文件总数：$($javaFiles.Count)" -ForegroundColor White
Write-Host "  发现 BOM 文件：$($bomFiles.Count)" -ForegroundColor White
Write-Host "  成功修复：$fixedCount" -ForegroundColor White
Write-Host ""

if ($fixedCount -gt 0) {
    Write-Host "✓ 所有包含 BOM 的文件已修复完成！" -ForegroundColor Green
    Write-Host ""
    Write-Host "下一步操作：" -ForegroundColor Yellow
    Write-Host "1. 重新编译项目验证错误是否解决" -ForegroundColor White
    Write-Host "2. 如果还有错误，检查其他目录的 Java 文件" -ForegroundColor White
} else {
    Write-Host "✓ 未发现包含 BOM 的文件" -ForegroundColor Green
}

Write-Host ""
