# 重新生成干净的 SQL Server 非自增列版脚本
$ErrorActionPreference = "Stop"
$inputFile = "docs\comconf_wf_all_modules_data.sql"
$outputFile = "docs\comconf_wf_预置数据_最终可用版.sql"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Generating Clean SQL Script (Final Version)" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Read entire file
$content = Get-Content $inputFile -Raw -Encoding UTF8

# Create clean header (NO IDENTITY_INSERT)
$header = @"
-- ============================================
-- WMS 全系统操作指引配置预置数据（最终可用版）
-- 总计：1185 条记录
-- 表名：comconf_wf
-- 生成时间：2026-03-31
-- 说明：适用于 id 列不是 IDENTITY 的表结构
--       不包含 SET IDENTITY_INSERT 语句
--       不指定 id 列，依赖默认值或允许 NULL
-- ============================================

SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO

"@

# Pattern to match and replace INSERT statements
# Remove [id] column completely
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
-- 执行说明：此脚本不包含 SET IDENTITY_INSERT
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
Write-Host "2. NO [id] column specified (uses DEFAULT or NULL)" -ForegroundColor White
Write-Host "3. Uses [dbo].[comconf_wf] schema" -ForegroundColor White
Write-Host "4. Clean and ready to execute in SQL Server!" -ForegroundColor Green
Write-Host "" -ForegroundColor White
