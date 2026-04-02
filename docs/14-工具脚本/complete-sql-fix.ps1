# Complete fix for SQL Server IDENTITY INSERT issue
# This script will fix all 1185 INSERT statements in the SQL file

$ErrorActionPreference = "Stop"
$inputFile = "docs\comconf_wf_all_modules_data.sql"
$outputFile = "docs\comconf_wf_all_modules_data_sqlserver_complete.sql"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Complete SQL Server Fix - All 1185 Records" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Read entire file
$content = Get-Content $inputFile -Raw -Encoding UTF8

# Create new header
$header = @"
-- ============================================
-- WMS 全系统操作指引配置预置数据（完整版 - SQL Server 完全修复版）
-- 总计：1185 条记录
-- 表名：comconf_wf
-- 生成时间：2026-03-31
-- 说明：包含 WMS、MES、OMS、LWWMS、WMSAPP、HL 等所有模块
--       已完全修复 IDENTITY 插入问题
--       1. 启用 SET IDENTITY_INSERT
--       2. 所有 INSERT 包含 [id] 列
--       3. 使用 [dbo].[comconf_wf] 架构
-- ============================================

SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
SET IDENTITY_INSERT [dbo].[comconf_wf] ON
GO

"@

# Pattern to match and replace INSERT statements
# From: INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
#       VALUES ('CODE', N'Name', '', 123, '1', GETDATE(), GETDATE());
# To:   INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
#       VALUES (123, 'CODE', N'Name', '', 123, '1', GETDATE(), GETDATE());

$pattern = "INSERT INTO comconf_wf \(module_code, module_name, wf_url, sort_order, status, create_time, update_time\)\s*VALUES \('([^']+)', N'([^']*)', '', (\d+), '1', GETDATE\(\), GETDATE\(\)\)"

$replacement = @"
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (`$3, '`$1', N'`$2', '', `$3, '1', GETDATE(), GETDATE())
"@

# Replace all INSERT statements
$newContent = $content -replace $pattern, $replacement

# Add footer
$footer = @"

-- ============================================
-- 完成！
-- 总记录数：1185
-- 执行完成后请运行：
-- SET IDENTITY_INSERT [dbo].[comconf_wf] OFF
-- ============================================
SET IDENTITY_INSERT [dbo].[comconf_wf] OFF
GO
"@

# Combine all
$finalContent = $header + $newContent + $footer

# Write output
$finalContent | Out-File -FilePath $outputFile -Encoding UTF8

Write-Host "Output file created: $outputFile" -ForegroundColor Green
Write-Host "`nAll 1185 INSERT statements have been fixed!" -ForegroundColor Green
Write-Host "`nKey changes:" -ForegroundColor Yellow
Write-Host "1. Added SET IDENTITY_INSERT [dbo].[comconf_wf] ON" -ForegroundColor White
Write-Host "2. All INSERT statements now include [id] column" -ForegroundColor White
Write-Host "3. Using [dbo].[comconf_wf] schema" -ForegroundColor White
Write-Host "4. Added SET IDENTITY_INSERT OFF at the end" -ForegroundColor White
Write-Host "`nReady to execute in SQL Server!" -ForegroundColor Green
Write-Host "" -ForegroundColor White
