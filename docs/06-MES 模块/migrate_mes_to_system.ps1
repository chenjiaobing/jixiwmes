# MES 模块代码迁移自动化脚本
# 功能：批量修改包路径、统一 Bean 命名、处理依赖

$ErrorActionPreference = "Stop"
$sourceBase = "D:\项目代码\jixiwmes\java\base-boot-module-mes\src\main\java\com\base\modules\mes"
$targetBase = "D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\system\mes"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "MES 模块代码迁移自动化脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: 批量修改 Java 文件中的包路径
Write-Host "[Step 1] 批量修改包路径引用..." -ForegroundColor Yellow

$javaFiles = Get-ChildItem -Path $targetBase -Filter "*.java" -Recurse
$processedCount = 0

foreach ($file in $javaFiles) {
    $content = Get-Content $file.FullName -Raw -Encoding UTF8
    
    # 修改 package 声明
    $content = $content -replace 'package com\.base\.modules\.mes\.', 'package com.base.modules.system.mes.'
    
    # 修改 import 语句（针对 MES 模块内部的引用）
    $content = $content -replace 'import com\.base\.modules\.mes\.', 'import com.base.modules.system.mes.'
    
    # 保存修改后的内容
    Set-Content -Path $file.FullName -Value $content -Encoding UTF8 -NoNewline
    $processedCount++
    
    if ($processedCount % 10 -eq 0) {
        Write-Host "  已处理 $processedCount 个文件..." -ForegroundColor Gray
    }
}

Write-Host "✓ 包路径修改完成！共处理 $processedCount 个文件" -ForegroundColor Green
Write-Host ""

# Step 2: 为所有 Controller 添加显式 Bean 名称
Write-Host "[Step 2] 统一 Controller Bean 命名规范..." -ForegroundColor Yellow

$controllerDir = Join-Path $targetBase "controller"
$controllerFiles = Get-ChildItem -Path $controllerDir -Filter "*Controller.java"

foreach ($file in $controllerFiles) {
    $content = Get-Content $file.FullName -Raw -Encoding UTF8
    $className = [System.IO.Path]::GetFileNameWithoutExtension($file.Name)
    
    # 检查是否已经有 Bean 名称
    if ($content -match '@RestController\s*\(\s*["'']') {
        Write-Host "  跳过 (已有 Bean 名称): $($file.Name)" -ForegroundColor Gray
        continue
    }
    
    # 生成 Bean 名称（添加 mes 前缀）
    $beanName = "mes$className"
    if ($className -eq "BaseBomController") {
        $beanName = "mesBaseBomController"  # 特殊处理已知的冲突
    }
    
    # 替换 @RestController 注解
    $content = $content -replace '@RestController\s*$', "@RestController(`"$beanName`")"
    
    # 保存修改后的内容
    Set-Content -Path $file.FullName -Value $content -Encoding UTF8 -NoNewline
    Write-Host "  ✓ 处理：$className -> $beanName" -ForegroundColor Gray
}

Write-Host "✓ Controller Bean 命名统一完成！" -ForegroundColor Green
Write-Host ""

# Step 3: 创建 MyBatis XML 目录
Write-Host "[Step 3] 创建 MyBatis XML 文件目录..." -ForegroundColor Yellow

$xmlSourceDir = "D:\项目代码\jixiwmes\java\base-boot-module-mes\src\main\resources\mapper"
$xmlTargetDir = "D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\resources\mapper\mes"

if (Test-Path $xmlSourceDir) {
    if (-not (Test-Path $xmlTargetDir)) {
        New-Item -ItemType Directory -Path $xmlTargetDir -Force | Out-Null
    }
    
    Copy-Item "$xmlSourceDir\*.xml" -Destination $xmlTargetDir -Force
    Write-Host "✓ MyBatis XML 文件迁移完成！" -ForegroundColor Green
} else {
    Write-Host "⚠ 未找到源 XML 目录，跳过此步骤" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "迁移完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步操作：" -ForegroundColor Yellow
Write-Host "1. 检查并编译 base-boot-module-system 模块" -ForegroundColor White
Write-Host "2. 如有编译错误，手动修复导入语句和依赖问题" -ForegroundColor White
Write-Host "3. 启动应用验证所有功能正常" -ForegroundColor White
Write-Host ""
