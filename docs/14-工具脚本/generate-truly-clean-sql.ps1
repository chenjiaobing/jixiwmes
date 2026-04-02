# Generate truly clean SQL script - remove ALL duplicate headers
$ErrorActionPreference = "Stop"
$inputFile = "docs\comconf_wf_all_modules_data.sql"
$outputFile = "docs\comconf_wf_clean_no_identity.sql"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Generating Truly Clean SQL Script" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Read entire file as lines
$lines = Get-Content $inputFile -Encoding UTF8

# Find all INSERT lines and process them
$insertPattern = "INSERT INTO comconf_wf \(module_code, module_name, wf_url, sort_order, status, create_time, update_time\)\s*VALUES \('([^']+)', N'([^']*)', '', (\d+), '1', GETDATE\(\), GETDATE\(\)\)"

# Create new header
$header = @"
-- ============================================
-- WMS Operation Guide Configuration Data
-- Total: 1185 records
-- Table: comconf_wf
-- Generated: 2026-03-31
-- For non-IDENTITY id column (NO SET IDENTITY_INSERT)
-- ============================================

SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO

"@

# Process lines - only keep INSERT statements, skip all headers
$sqlStatements = @()
foreach ($line in $lines) {
    if ($line -match $insertPattern) {
        # Replace to remove [id] column
        $newInsert = $line -replace $insertPattern, 
            "INSERT INTO [dbo].[comconf_wf] ([module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) VALUES ('$1', N'$2', '', $3, '1', GETDATE(), GETDATE())"
        $sqlStatements += $newInsert
        $sqlStatements += "GO"
    }
}

# Add footer
$footer = @"

-- ============================================
-- Complete! Total: $($sqlStatements.Count / 2) records
-- ============================================
"@

# Combine all
$finalContent = $header + ($sqlStatements -join "`r`n") + $footer

# Write output
$finalContent | Out-File -FilePath $outputFile -Encoding UTF8

Write-Host "Output file created: $outputFile" -ForegroundColor Green
Write-Host "`nTotal INSERT statements: $($sqlStatements.Count / 2)" -ForegroundColor Green
Write-Host "`nKey features:" -ForegroundColor Yellow
Write-Host "1. NO SET IDENTITY_INSERT" -ForegroundColor White
Write-Host "2. NO [id] column" -ForegroundColor White
Write-Host "3. NO duplicate headers" -ForegroundColor White
Write-Host "4. Clean and minimal" -ForegroundColor White
Write-Host "5. Ready to execute!" -ForegroundColor Green
Write-Host "" -ForegroundColor White
