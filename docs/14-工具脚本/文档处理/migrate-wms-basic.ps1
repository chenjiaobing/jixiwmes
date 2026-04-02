# WMS 基础数据服务迁移脚本
# 作者：jixiwmes
# 日期：2026-03-29

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "WMS 基础数据服务迁移开始" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 定义路径
$sourceBase = "D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\base"
$targetBase = "D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic"
$mapperSource = "D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\resources\mapper\wms\base"
$mapperTarget = "D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\resources\mapper"

Write-Host "源目录：$sourceBase" -ForegroundColor Yellow
Write-Host "目标目录：$targetBase" -ForegroundColor Yellow
Write-Host ""

# Step 1: 创建目录结构
Write-Host "[Step 1] 创建目录结构..." -ForegroundColor Green
$directories = @("entity", "mapper", "service\impl", "controller", "vo")
foreach ($dir in $directories) {
    $fullPath = Join-Path $targetBase $dir
    if (!(Test-Path $fullPath)) {
        New-Item -ItemType Directory -Force -Path $fullPath | Out-Null
        Write-Host "  ✓ 创建目录：$dir" -ForegroundColor Gray
    }
}

# 创建 mapper 资源目录
if (!(Test-Path $mapperTarget)) {
    New-Item -ItemType Directory -Force -Path $mapperTarget | Out-Null
    Write-Host "  ✓ 创建 Mapper 资源目录" -ForegroundColor Gray
}
Write-Host ""

# Step 2: 复制文件
Write-Host "[Step 2] 复制文件..." -ForegroundColor Green

# 复制 Entity
if (Test-Path $sourceBase\entity) {
    Copy-Item -Path "$sourceBase\entity\*" -Destination "$targetBase\entity\" -Recurse -Force
    $count = (Get-ChildItem -Path "$targetBase\entity" -Filter *.java).Count
    Write-Host "  ✓ Entity 文件已复制：$count 个" -ForegroundColor Green
}

# 复制 Mapper
if (Test-Path $sourceBase\mapper) {
    Copy-Item -Path "$sourceBase\mapper\*" -Destination "$targetBase\mapper\" -Recurse -Force
    $count = (Get-ChildItem -Path "$targetBase\mapper" -Filter *.java).Count
    Write-Host "  ✓ Mapper 文件已复制：$count 个" -ForegroundColor Green
}

# 复制 Service
if (Test-Path $sourceBase\service) {
    Copy-Item -Path "$sourceBase\service\*" -Destination "$targetBase\service\" -Recurse -Force
    $interfaceCount = (Get-ChildItem -Path "$targetBase\service" -Filter *.java -Exclude *Impl*).Count
    $implCount = (Get-ChildItem -Path "$targetBase\service\impl" -Filter *Impl.java).Count
    Write-Host "  ✓ Service 文件已复制：接口$interfaceCount 个，实现$implCount 个" -ForegroundColor Green
}

# 复制 Controller
if (Test-Path $sourceBase\controller) {
    Copy-Item -Path "$sourceBase\controller\*" -Destination "$targetBase\controller\" -Recurse -Force
    $count = (Get-ChildItem -Path "$targetBase\controller" -Filter *.java).Count
    Write-Host "  ✓ Controller 文件已复制：$count 个" -ForegroundColor Green
}

# 复制 VO
if (Test-Path $sourceBase\vo) {
    Copy-Item -Path "$sourceBase\vo\*" -Destination "$targetBase\vo\" -Recurse -Force
    $count = (Get-ChildItem -Path "$targetBase\vo" -Filter *.java).Count
    Write-Host "  ✓ VO 文件已复制：$count 个" -ForegroundColor Green
}

# 复制 Mapper XML
if (Test-Path $mapperSource) {
    Copy-Item -Path "$mapperSource\*" -Destination "$mapperTarget\" -Recurse -Force
    $count = (Get-ChildItem -Path "$mapperTarget" -Filter *.xml).Count
    Write-Host "  ✓ Mapper XML 文件已复制：$count 个" -ForegroundColor Green
}

Write-Host ""

# Step 3: 批量替换包路径
Write-Host "[Step 3] 批量修改包路径..." -ForegroundColor Green

$oldPackage = "com.base.modules.wms.base"
$newPackage = "com.base.boot.basecloud.wms.basic"

$files = Get-ChildItem -Path $targetBase -Filter *.java -Recurse
$totalFiles = $files.Count
$processedFiles = 0

foreach ($file in $files) {
    try {
        $content = Get-Content $file.FullName -Raw -Encoding UTF8
        
        # 替换 package 声明
        $content = $content -replace 'package com\.base\.modules\.wms\.base', 'package com.base.boot.basecloud.wms.basic'
        
        # 替换 import 语句
        $content = $content -replace 'import com\.base\.modules\.wms\.base', 'import com.base.boot.basecloud.wms.basic'
        
        # 写回文件
        [System.IO.File]::WriteAllText($file.FullName, $content, [System.Text.Encoding]::UTF8)
        
        $processedFiles++
        if ($processedFiles % 10 -eq 0) {
            Write-Host "  处理中... $processedFiles / $totalFiles" -ForegroundColor Gray
        }
    }
    catch {
        Write-Host "  ✗ 处理文件失败：$($file.Name)" -ForegroundColor Red
        Write-Host "    错误：$($_.Exception.Message)" -ForegroundColor Red
    }
}

Write-Host "  ✓ 包路径修改完成：处理 $processedFiles / $totalFiles 个文件" -ForegroundColor Green
Write-Host ""

# Step 4: 处理 Mapper XML 的 namespace
Write-Host "[Step 4] 修改 Mapper XML namespace..." -ForegroundColor Green

if (Test-Path $mapperTarget) {
    $xmlFiles = Get-ChildItem -Path $mapperTarget -Filter *.xml -Recurse
    foreach ($xmlFile in $xmlFiles) {
        try {
            $content = Get-Content $xmlFile.FullName -Raw -Encoding UTF8
            
            # 替换 namespace
            $content = $content -replace 'namespace="com\.base\.modules\.wms\.base', 'namespace="com.base.boot.basecloud.wms.basic'
            
            # 写回文件
            [System.IO.File]::WriteAllText($xmlFile.FullName, $content, [System.Text.Encoding]::UTF8)
        }
        catch {
            Write-Host "  ✗ 处理 XML 失败：$($xmlFile.Name)" -ForegroundColor Red
        }
    }
    Write-Host "  ✓ Mapper XML namespace 修改完成：$($xmlFiles.Count) 个文件" -ForegroundColor Green
} else {
    Write-Host "  ⚠ 未找到 Mapper XML 目录" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "WMS 基础数据服务迁移完成！" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 统计信息
Write-Host "📊 迁移统计:" -ForegroundColor Yellow
$entityCount = (Get-ChildItem -Path "$targetBase\entity" -Filter *.java -ErrorAction SilentlyContinue).Count
$mapperCount = (Get-ChildItem -Path "$targetBase\mapper" -Filter *.java -ErrorAction SilentlyContinue).Count
$serviceCount = (Get-ChildItem -Path "$targetBase\service" -Filter *.java -ErrorAction SilentlyContinue).Count
$controllerCount = (Get-ChildItem -Path "$targetBase\controller" -Filter *.java -ErrorAction SilentlyContinue).Count
$voCount = (Get-ChildItem -Path "$targetBase\vo" -Filter *.java -ErrorAction SilentlyContinue).Count
$xmlCount = (Get-ChildItem -Path "$mapperTarget" -Filter *.xml -ErrorAction SilentlyContinue).Count

Write-Host "  Entity:     $entityCount 个文件" -ForegroundColor White
Write-Host "  Mapper:     $mapperCount 个文件" -ForegroundColor White
Write-Host "  Service:    $serviceCount 个文件" -ForegroundColor White
Write-Host "  Controller: $controllerCount 个文件" -ForegroundColor White
Write-Host "  VO:         $voCount 个文件" -ForegroundColor White
Write-Host "  XML:        $xmlCount 个文件" -ForegroundColor White
Write-Host ""

$totalJava = $entityCount + $mapperCount + $serviceCount + $controllerCount + $voCount
Write-Host "  总计：      $($totalJava + $xmlCount) 个文件 (Java: $totalJava, XML: $xmlCount)" -ForegroundColor Green
Write-Host ""

Write-Host "下一步操作:" -ForegroundColor Yellow
Write-Host "  1. 检查迁移的文件是否完整" -ForegroundColor White
Write-Host "  2. 运行：mvn clean compile -pl base-cloud-wms-basic -am -DskipTests" -ForegroundColor White
Write-Host "  3. 修复编译错误" -ForegroundColor White
Write-Host ""
