# WMS 基础数据服务 - 包路径替换脚本
# 作者：jixiwmes
# 日期：2026-03-29

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "WMS 基础数据服务 - 包路径替换" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$targetBase = "D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic"

Write-Host "目标目录：$targetBase" -ForegroundColor Yellow
Write-Host ""

# Step 1: 统计文件数量
Write-Host "[Step 1] 统计文件数量..." -ForegroundColor Green
$files = Get-ChildItem -Path $targetBase -Filter *.java -Recurse
$totalFiles = $files.Count
Write-Host "  找到 Java 文件：$totalFiles 个" -ForegroundColor White
Write-Host ""

# Step 2: 批量替换包路径
Write-Host "[Step 2] 批量修改包路径..." -ForegroundColor Green

$oldPackage = "com.base.modules.wms.base"
$newPackage = "com.base.boot.basecloud.wms.basic"

$processedFiles = 0
$modifiedFiles = 0
$errorFiles = @()

foreach ($file in $files) {
    $processedFiles++
    
    try {
        $content = Get-Content $file.FullName -Raw -Encoding UTF8
        
        # 检查是否需要替换
        if ($content -match 'com\.base\.modules\.wms\.base') {
            # 替换 package 声明
            $content = $content -replace 'package com\.base\.modules\.wms\.base', 'package com.base.boot.basecloud.wms.basic'
            
            # 替换 import 语句
            $content = $content -replace 'import com\.base\.modules\.wms\.base', 'import com.base.boot.basecloud.wms.basic'
            
            # 写回文件
            [System.IO.File]::WriteAllText($file.FullName, $content, [System.Text.Encoding]::UTF8)
            
            $modifiedFiles++
            
            if ($modifiedFiles % 20 -eq 0) {
                Write-Host "  处理中... $modifiedFiles / $totalFiles" -ForegroundColor Gray
            }
        }
    }
    catch {
        $errorFiles += $file.Name
        Write-Host "  ✗ 处理失败：$($file.Name)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "  ✓ 包路径修改完成！" -ForegroundColor Green
Write-Host "    总文件数：$totalFiles" -ForegroundColor White
Write-Host "    已处理：$processedFiles" -ForegroundColor White
Write-Host "    已修改：$modifiedFiles" -ForegroundColor Green
if ($errorFiles.Count -gt 0) {
    Write-Host "    失败：$($errorFiles.Count)" -ForegroundColor Red
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "包路径替换完成！" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Step 3: 处理 Mapper XML（如果存在）
Write-Host "[Step 3] 检查 Mapper XML 文件..." -ForegroundColor Green

$mapperTarget = "D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\resources\mapper"

if (Test-Path $mapperTarget) {
    $xmlFiles = Get-ChildItem -Path $mapperTarget -Filter *.xml -Recurse
    if ($xmlFiles.Count -gt 0) {
        Write-Host "  找到 XML 文件：$($xmlFiles.Count) 个" -ForegroundColor White
        Write-Host ""
        Write-Host "开始修改 Mapper XML namespace..." -ForegroundColor Green
        
        $modifiedXml = 0
        foreach ($xmlFile in $xmlFiles) {
            try {
                $content = Get-Content $xmlFile.FullName -Raw -Encoding UTF8
                
                if ($content -match 'namespace="com\.base\.modules\.wms\.base') {
                    $content = $content -replace 'namespace="com\.base\.modules\.wms\.base', 'namespace="com.base.boot.basecloud.wms.basic'
                    [System.IO.File]::WriteAllText($xmlFile.FullName, $content, [System.Text.Encoding]::UTF8)
                    $modifiedXml++
                }
            }
            catch {
                Write-Host "  ✗ 处理失败：$($xmlFile.Name)" -ForegroundColor Red
            }
        }
        
        Write-Host "  ✓ Mapper XML namespace 修改完成：$modifiedXml 个文件" -ForegroundColor Green
    } else {
        Write-Host "  ⚠ 未找到 Mapper XML 文件" -ForegroundColor Yellow
    }
} else {
    Write-Host "  ℹ️  Mapper XML 目录不存在，跳过" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "🎉 所有操作完成！" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "下一步操作:" -ForegroundColor Yellow
Write-Host ""
Write-Host "  1. 验证文件修改结果（可选）" -ForegroundColor White
Write-Host "     在 IDEA 中打开任意一个 Java 文件，检查包路径是否已更新" -ForegroundColor Gray
Write-Host ""
Write-Host "  2. Maven 编译验证" -ForegroundColor White
Write-Host "     打开命令行，执行以下命令：" -ForegroundColor Gray
Write-Host "     cd D:\项目代码\jixiwmes\java\base-cloud-module" -ForegroundColor Cyan
Write-Host "     mvn clean package -pl base-cloud-wms-basic -am -DskipTests" -ForegroundColor Cyan
Write-Host ""
Write-Host "  3. 如果编译报错，请根据错误信息修复：" -ForegroundColor White
Write-Host "     - 检查是否有遗漏的 import 替换" -ForegroundColor Gray
Write-Host "     - 检查是否有循环依赖" -ForegroundColor Gray
Write-Host "     - 检查实体类方法是否完整" -ForegroundColor Gray
Write-Host ""
Write-Host "  4. 启动服务测试" -ForegroundColor White
Write-Host "     运行 WmsBasicServiceApplication 启动类" -ForegroundColor Gray
Write-Host ""
