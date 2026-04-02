# Generate SQL Server version SQL script for all 1185 modules
# Run this script under rbWeb directory

$ErrorActionPreference = "Stop"
$outputFile = Join-Path $PSScriptRoot "..\docs\comconf_wf_all_modules_data_sqlserver.sql"

# Header with IDENTITY_INSERT support
$header = @"
-- ============================================
-- WMS 全系统操作指引配置预置数据（SQL Server 版本）
-- 总计：1185 条记录
-- 表名：comconf_wf
-- 生成时间：$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
-- 说明：包含 WMS、MES、OMS、LWWMS、WMSAPP、HL 等所有模块
--       已修复 IDENTITY 插入问题，使用 SET IDENTITY_INSERT
-- ============================================

SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
SET IDENTITY_INSERT [dbo].[comconf_wf] ON
GO

"@

Set-Content -Path $outputFile -Value $header -Encoding UTF8

# Base paths to scan
$basePaths = @(
    "src\views\wms",
    "src\views\mes",
    "src\views\oms",
    "src\views\lwwms",
    "src\views\wmsapp",
    "src\views\Hl",
    "src\views\activiti",
    "src\views\dashboard",
    "src\views\system",
    "src\views\jeecg",
    "src\views\account",
    "src\views\examples",
    "src\views\exception",
    "src\views\ganttechart",
    "src\views\mail",
    "src\views\result",
    "src\views\user"
)

$id = 1
$sqlStatements = @()

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Generating SQL Server Script for 1185 Modules" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

foreach ($basePath in $basePaths) {
    if (-not (Test-Path $basePath)) {
        Write-Host "[SKIP] Path does not exist: $basePath" -ForegroundColor Gray
        continue
    }
    
    # Get all Vue files
    $files = Get-ChildItem $basePath -Filter "*.vue" -Recurse | Sort-Object Name
    
    Write-Host "Scanning: $basePath ($($files.Count) files)" -ForegroundColor Cyan
    
    foreach ($file in $files) {
        $relativePath = $file.FullName.Replace((Get-Location).Path + "\", "")
        
        # Generate module code from file path
        $moduleCode = $relativePath -replace '\\', '_' -replace '\.vue$', '' -replace '[^a-zA-Z0-9_]', '_'
        $moduleCode = $moduleCode.ToUpper()
        
        # Generate module name (convert from path)
        $moduleName = $file.Name -replace '\.vue$', ''
        $moduleName = $moduleName -replace '([a-z])([A-Z])', '$1 $2' -replace '_', ' '
        
        # Create SQL INSERT statement with explicit ID column list
        $sql = @"
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES ($id, N'$moduleCode', N'$moduleName', '', $id, '1', GETDATE(), GETDATE());
GO

"@
        
        $sqlStatements += $sql
        $id++
    }
}

# Add footer
$footer = @"
-- ============================================
-- 完成！
-- 总记录数：$($id - 1)
-- 执行完成后请运行：
-- SET IDENTITY_INSERT [dbo].[comconf_wf] OFF
-- ============================================
SET IDENTITY_INSERT [dbo].[comconf_wf] OFF
GO
"@

$sqlStatements += $footer

# Write all SQL statements to file
$sqlStatements -join "`n" | Out-File -FilePath $outputFile -Append -Encoding UTF8

Write-Host "`n========================================" -ForegroundColor Green
Write-Host "SQL Server Script Generated Successfully!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host "Output file: $outputFile" -ForegroundColor White
Write-Host "Total records: $($id - 1)" -ForegroundColor White
Write-Host "ID range: 1 - $($id - 1)" -ForegroundColor White
Write-Host "`n重要提示：" -ForegroundColor Yellow
Write-Host "1. 脚本已启用 SET IDENTITY_INSERT ON" -ForegroundColor White
Write-Host "2. 可以直接在 SQL Server 中执行" -ForegroundColor White
Write-Host "3. 执行完成后会自动关闭 IDENTITY_INSERT" -ForegroundColor White
Write-Host "`n" -ForegroundColor White
