# Final fix - directly transform existing INSERT statements
$ErrorActionPreference = "Stop"
$inputFile = "docs\comconf_wf_all_modules_data.sql"
$outputFile = "docs\comconf_wf_final_fixed.sql"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Creating Final Fixed SQL Script" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Read entire file as lines
$lines = Get-Content $inputFile -Encoding UTF8

# Create clean header
$header = @"
-- ============================================
-- WMS Operation Guide Configuration Data (Final Fixed)
-- Total: 1185 records
-- Table: comconf_wf
-- Generated: 2026-03-31
-- For non-IDENTITY id column
-- NO SET IDENTITY_INSERT, NO [id] column
-- ============================================

SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO

"@

# Process lines
$sqlStatements = @()
foreach ($line in $lines) {
    # Match INSERT with [id] column and remove it
    if ($line -match "INSERT INTO \[dbo\]\.\[comconf_wf\] \(\[id\], \[module_code\], \[module_name\], \[wf_url\], \[sort_order\], \[status\], \[create_time\], \[update_time\]\)") {
        # Replace to remove [id] column
        $newInsert = $line -replace 
            "INSERT INTO \[dbo\]\.\[comconf_wf\] \(\[id\], \[module_code\], \[module_name\], \[wf_url\], \[sort_order\], \[status\], \[create_time\], \[update_time\]\)",
            "INSERT INTO [dbo].[comconf_wf] ([module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time])"
        $sqlStatements += $newInsert
    }
    # Also process VALUES line to remove the id value
    elseif ($line -match "^VALUES \((\d+), '") {
        # Remove the first number (id value)
        $newValues = $line -replace "^VALUES \(\d+, '", "VALUES ('"
        $sqlStatements += $newValues
    }
    # Skip header comments and SET IDENTITY_INSERT
    elseif ($line -notmatch "SET IDENTITY_INSERT" -and 
             $line -notmatch "^--.*WMS.*操作" -and
             $line -notmatch "^--.*总计" -and
             $line -notmatch "^--.*表名" -and
             $line -notmatch "^--.*生成时间" -and
             $line -notmatch "^--.*说明") {
        # Keep GO statements and other necessary parts
        if ($line -eq "GO") {
            $sqlStatements += $line
        }
    }
}

# Add footer
$footer = @"

-- ============================================
-- Complete! Ready to execute.
-- ============================================
"@

# Combine all
$finalContent = $header + ($sqlStatements -join "`r`n") + $footer

# Write output
$finalContent | Out-File -FilePath $outputFile -Encoding UTF8

Write-Host "Output file created: $outputFile" -ForegroundColor Green
Write-Host "`nScript generated successfully!" -ForegroundColor Green
Write-Host "`nKey features:" -ForegroundColor Yellow
Write-Host "1. NO SET IDENTITY_INSERT" -ForegroundColor White
Write-Host "2. NO [id] column in INSERT" -ForegroundColor White
Write-Host "3. Clean single header" -ForegroundColor White
Write-Host "4. Ready to execute in SQL Server!" -ForegroundColor Green
Write-Host "" -ForegroundColor White
