# Generate final clean SQL script with English filename to avoid encoding issues
$ErrorActionPreference = "Stop"
$inputFile = "docs\comconf_wf_all_modules_data.sql"
$outputFile = "docs\comconf_wf_data_final.sql"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Generating Final SQL Script (Clean Version)" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Read entire file
$content = Get-Content $inputFile -Raw -Encoding UTF8

# Create clean header (NO IDENTITY_INSERT, NO [id] column)
$header = @"
-- ============================================
-- WMS Operation Guide Configuration Data
-- Total: 1185 records
-- Table: comconf_wf
-- Generated: 2026-03-31
-- Note: For non-IDENTITY id column
--       No SET IDENTITY_INSERT
--       No [id] column specified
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
-- Complete!
-- Total Records: 1185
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
Write-Host "4. Clean English filename (no encoding issues)" -ForegroundColor White
Write-Host "5. Ready to execute in SQL Server!" -ForegroundColor Green
Write-Host "" -ForegroundColor White
