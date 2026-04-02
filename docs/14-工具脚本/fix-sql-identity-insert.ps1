# Fix SQL Server IDENTITY INSERT issue in comconf_wf_all_modules_data.sql
# Run this script under rbWeb directory

$ErrorActionPreference = "Stop"
$inputFile = Join-Path $PSScriptRoot "..\docs\comconf_wf_all_modules_data.sql"
$outputFile = Join-Path $PSScriptRoot "..\docs\comconf_wf_all_modules_data_sqlserver_fixed.sql"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Fixing SQL Server IDENTITY INSERT Issue" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Read the entire file
Write-Host "Reading input file: $inputFile" -ForegroundColor Yellow
$content = Get-Content $inputFile -Raw -Encoding UTF8

# Add SET IDENTITY_INSERT ON at the beginning (after the header comments)
$header = @"
-- ============================================
-- WMS 全系统操作指引配置预置数据（完整版 - SQL Server 修复版）
-- 总计：1185 条记录
-- 表名：comconf_wf
-- 生成时间：2026-03-31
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

# Replace all INSERT statements to include [id] column and table schema
# Pattern 1: Replace INSERT INTO comconf_wf with INSERT INTO [dbo].[comconf_wf] ([id], ...)
$content = $content -replace 'INSERT INTO comconf_wf \(module_code, module_name, wf_url, sort_order, status, create_time, update_time\)', 
    'INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time])'

# Pattern 2: Replace VALUES with explicit ID
# We need to extract the ID from sort_order value and add it as first parameter
$id = 1
$content = $content -replace "VALUES \('([^']+)', N'([^']*)', '', (\d+), '1', GETDATE\(\), GETDATE\(\)\)", 
    { param($match) 
      $idParam = $id
      $id++
      return "VALUES ($idParam, '$($match.Groups[1].Value)', N'$($match.Groups[2].Value)', '', $($match.Groups[3].Value), '1', GETDATE(), GETDATE())"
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

# Combine all parts
$finalContent = $header + $content + $footer

# Write output file
Write-Host "Writing output file: $outputFile" -ForegroundColor Yellow
$finalContent | Out-File -FilePath $outputFile -Encoding UTF8

Write-Host "`n========================================" -ForegroundColor Green
Write-Host "SQL File Fixed Successfully!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host "Input file: $inputFile" -ForegroundColor White
Write-Host "Output file: $outputFile" -ForegroundColor White
Write-Host "Total records processed: $($id - 1)" -ForegroundColor White
Write-Host "`n关键修改：" -ForegroundColor Yellow
Write-Host "1. 添加了 SET IDENTITY_INSERT [dbo].[comconf_wf] ON" -ForegroundColor White
Write-Host "2. 所有 INSERT 语句现在包含 [id] 列" -ForegroundColor White
Write-Host "3. 为每条记录分配了唯一的自增 ID" -ForegroundColor White
Write-Host "4. 在文件末尾添加了 SET IDENTITY_INSERT OFF" -ForegroundColor White
Write-Host "`n现在可以在 SQL Server 中执行此脚本！" -ForegroundColor Green
Write-Host "" -ForegroundColor White
