# WMS Phase 1 - 自动包路径替换脚本
# 用于批量替换 base-cloud-wms-basic 模块的包路径

$targetBase = "D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java"
$resourcesBase = "D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\resources"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "WMS Phase 1 - 自动包路径替换" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: 替换 Java 文件中的包路径
Write-Host "[Step 1/3] 替换 Java 文件包路径..." -ForegroundColor Green

$oldPackage = "com.base.modules.wms.base"
$newPackage = "com.base.boot.basecloud.wms.basic"

$files = Get-ChildItem -Path $targetBase -Filter *.java -Recurse
$totalFiles = $files.Count
$modifiedFiles = 0
$processedFiles = 0

Write-Host "  找到 Java 文件：$totalFiles 个" -ForegroundColor White
Write-Host ""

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
            
            if ($modifiedFiles % 50 -eq 0) {
                Write-Host "  处理中... $modifiedFiles / $totalFiles" -ForegroundColor Gray
            }
        }
    }
    catch {
        Write-Host "  ✗ 处理失败：$($file.Name)" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "  ✓ Java 文件包路径修改完成！" -ForegroundColor Green
Write-Host "    总文件数：$totalFiles" -ForegroundColor White
Write-Host "    已修改：$modifiedFiles" -ForegroundColor Green
Write-Host ""

# Step 2: 替换 Mapper XML 文件中的 namespace
Write-Host "[Step 2/3] 替换 Mapper XML namespace..." -ForegroundColor Green

if (Test-Path "$resourcesBase\mapper") {
    $xmlFiles = Get-ChildItem -Path "$resourcesBase\mapper" -Filter *.xml -Recurse
    
    if ($xmlFiles.Count -gt 0) {
        Write-Host "  找到 XML 文件：$($xmlFiles.Count) 个" -ForegroundColor White
        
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
        Write-Host "  ℹ️  未找到 Mapper XML 文件" -ForegroundColor Yellow
    }
} else {
    Write-Host "  ℹ️  Mapper XML 目录不存在，跳过" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "🎉 包路径替换完成！" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "下一步操作:" -ForegroundColor Yellow
Write-Host ""
Write-Host "  运行 Maven 编译验证:" -ForegroundColor White
Write-Host "  cd D:\项目代码\jixiwmes\java\base-cloud-module" -ForegroundColor Cyan
Write-Host "  mvn clean package -pl base-cloud-wms-basic -am -DskipTests" -ForegroundColor Cyan
Write-Host ""
