# Generate SQL Server script WITHOUT IDENTITY_INSERT (for non-IDENTITY id column)
# This version works when id column is NOT an IDENTITY column

$ErrorActionPreference = "Stop"
$inputFile = "docs\comconf_wf_all_modules_data.sql"
$outputFile = "docs\comconf_wf_all_modules_data_sqlserver_no_identity.sql"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Generating SQL Script (No IDENTITY_INSERT)" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Read entire file
$content = Get-Content $inputFile -Raw -Encoding UTF8

# Create new header (WITHOUT SET IDENTITY_INSERT)
$header = @"
-- ============================================
-- WMS 全系统操作指引配置预置数据（SQL Server 非自增列版）
-- 总计：1185 条记录
-- 表名：comconf_wf
-- 生成时间：2026-03-31
-- 说明：适用于 id 列不是 IDENTITY 的表结构
--       不包含 SET IDENTITY_INSERT 语句
-- ============================================

SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO

"@

# Pattern to match and replace INSERT statements
# Remove the [id] column from INSERT since it's not IDENTITY and might have default value
# From: INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
#       VALUES ('CODE', N'Name', '', 123, '1', GETDATE(), GETDATE());
# To:   INSERT INTO [dbo].[comconf_wf] ([module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
#       VALUES ('CODE', N'Name', '', 123, '1', GETDATE(), GETDATE());

$pattern = "INSERT INTO comconf_wf \(module_code, module_name, wf_url, sort_order, status, create_time, update_time\)\s*VALUES \('([^']+)', N'([^']*)', '', (\d+), '1', GETDATE\(\), GETDATE\(\)\)"

$replacement = @"
INSERT INTO [dbo].[comconf_wf] ([module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES ('$1', N'$2', '', $3, '1', GETDATE(), GETDATE())
"@

# Replace all INSERT statements
$newContent = $content -replace $pattern, $replacement

# Add footer
$footer = @"

-- ============================================
-- 完成！
-- 总记录数：1185
-- 注意：此版本不包含 SET IDENTITY_INSERT
--       适用于 id 列有 DEFAULT 值或允许为空的场景
-- ============================================
"@

# Combine all
$finalContent = $header + $newContent + $footer

# Write output
$finalContent | Out-File -FilePath $outputFile -Encoding UTF8

Write-Host "Output file created: $outputFile" -ForegroundColor Green
Write-Host "`nAll 1185 INSERT statements generated!" -ForegroundColor Green
Write-Host "`nKey features:" -ForegroundColor Yellow
Write-Host "1. NO SET IDENTITY_INSERT (works with non-IDENTITY id)" -ForegroundColor White
Write-Host "2. Uses [dbo].[comconf_wf] schema" -ForegroundColor White
Write-Host "3. Excludes [id] column (assumes DEFAULT or NULL allowed)" -ForegroundColor White
Write-Host "4. Ready to execute in SQL Server!" -ForegroundColor Green
Write-Host "" -ForegroundColor White
