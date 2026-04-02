# Generate complete SQL script for all 875 modules
# Run this script under rbWeb directory

$ErrorActionPreference = "Stop"
$outputFile = Join-Path $PSScriptRoot "..\docs\comconf_wf_all_modules_data.sql"

# Header
$header = @"
-- ============================================
-- WMS 全系统操作指引配置预置数据（完整版）
-- 总计：875 条记录
-- 表名：comconf_wf
-- 生成时间：$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
-- 说明：包含 WMS、MES、OMS、LWWMS、WMSAPP、HL 等所有模块
-- ============================================

SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO

-- 清空现有数据（谨慎使用）
-- DELETE FROM comconf_wf WHERE module_code LIKE 'SRC%' OR module_code LIKE 'WMS%' OR module_code LIKE 'MES%' OR module_code LIKE 'OMS%' OR module_code LIKE 'LWWMS%' OR module_code LIKE 'HL%' OR module_code LIKE 'ACTIVITI%' OR module_code LIKE 'SYSTEM%' OR module_code LIKE 'JEECG%'

GO

"@

# Write header
$header | Out-File -FilePath $outputFile -Encoding UTF8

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

$sortOrder = 1
$sqlStatements = @()

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Generating SQL Script for 875 Modules" -ForegroundColor Cyan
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
        
        # Create SQL INSERT statement
        $sql = @"
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('$moduleCode', N'$moduleName', '', $sortOrder, '1', GETDATE(), GETDATE());
GO

"@
        
        $sqlStatements += $sql
        $sortOrder++
    }
}

# Write all SQL statements to file
# Write all SQL statements to file
$sqlStatements -join "`n" | Out-File -FilePath $outputFile -Append -Encoding UTF8

Write-Host "`n========================================" -ForegroundColor Green
Write-Host "SQL Script Generated Successfully!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host "Output file: $outputFile" -ForegroundColor White
Write-Host "Total statements: $($sqlStatements.Count)" -ForegroundColor White
Write-Host "Sort order range: 1 - $($sortOrder - 1)" -ForegroundColor White
Write-Host "`n" -ForegroundColor White
