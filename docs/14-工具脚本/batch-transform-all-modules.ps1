# WMS all modules batch transformation script
# Run this script under rbWeb directory

$ErrorActionPreference = "Stop"
$basePaths = @(
    "src\views\wms",
    "src\views\mes",
    "src\views\oms",
    "src\views\lwwms",
    "src\views\wmsapp",
    "src\views\Hl"
)

# Already completed busi files (skip these)
$completedBusiFiles = @(
    # Phase 1-4 completed files
    "BusiTaskImHisList.vue",
    "BusiTaskImList1.vue",
    "BusiAllTaskImList.vue",
    "BusiAllTaskImHisList.vue",
    "BusiTaskyikuList.vue",
    "BusiTaskyikuHisList.vue",
    "BusiTaskFaliaoList.vue",
    "BusiTaskFaliaoHisList.vue",
    "BusiTaskJiheList.vue",
    "BusiTaskJiheHisList.vue",
    "BusiTaskJipeiList.vue",
    "BusiTaskJipeiHisList.vue",
    "BusiTaskShangjiaList.vue",
    "BusiTaskShangjiaHisList.vue",
    "BusiTaskShangxianList.vue",
    "BusiTaskFanbaoList.vue",
    "BusiTaskFanbaoHisList.vue",
    "BusiTaskGuiweiList.vue",
    "BusiTaskGuiweiHisList.vue",
    "BusiStockList.vue",
    "BusiStockList1.vue",
    "BusiStockList2.vue",
    "BusiStockHisList.vue",
    "BusiStockFreezeList.vue",
    "BusiStockTrimLogList.vue",
    "BusiStockListScope.vue",
    "BusiStockListHLKQ.vue",
    "BusiStockListHLKW.vue",
    "BusiResourcePlanList.vue",
    "BusiResourseUseList.vue",
    "BusiPandianCmpreList.vue",
    "BusiTaskPandianList.vue",
    "BusiTaskPandianHisList.vue",
    "BusiImList.vue",
    "BusiQualityTest.vue",
    "BusiGoodsAudit.vue",
    "BusiTally.vue",
    "BusiTallying.vue",
    "BusiWeigh.vue",
    "BusiPack.vue",
    "BusiBagging.vue",
    "BusiPutaway.vue",
    "BusiOuting.vue",
    "BusiRising.vue",
    "BusiSell.vue",
    "BusiSortOut.vue",
    "BusiSoldOut.vue",
    "BusiImGysList.vue",
    "BusiImList2.vue",
    "BusiImListdsf.vue",
    "BusiImListzjc.vue",
    "BusiOmList.vue",
    "BusiOmList1.vue",
    "BusiTotalOmNBList.vue",
    "BusiLadingOrderList.vue",
    "BusiPoHList.vue",
    "BusiDeliveryReceipt.vue",
    "BusiScanGoodsList.vue",
    "BusiScanLogList.vue",
    "BusiGdScanLogList.vue",
    "BusiXxScanLogList.vue",
    "BusiCheckLogList.vue",
    "BusiImOmLogList.vue",
    "BusiTaskLogList.vue",
    "BusiTaskLogList2.vue",
    "BusiMesJoinEpcList.vue",
    "BusiMesJoinEpcList1.vue",
    "BusiBinBindList.vue",
    "BusiChangeExpress.vue",
    "BusiUnnormalList.vue",
    "BusiAttchList.vue",
    "BusiRfidIniList.vue",
    "BusiShouhuoConfirmList.vue",
    "BusiPlanList1.vue",
    "BusiDayPlanList2.vue",
    "BusiDayPlanList3.vue",
    "BusiCarSeqList.vue",
    "BusiCarSeqTab.vue",
    "BusiTaskJiagongList.vue",
    "BusiTaskJiagongHisList.vue",
    "BusiTaskJianyanList.vue",
    "BusiTaskJianyanHisList.vue",
    "BusiTaskShengjuList.vue",
    "BusiTaskShengjuHisList.vue",
    "BusiTaskYuekuHisList.vue",
    "BusiTaskFanbaoList1.vue",
    "BusiTaskImList.vue",
    "BusiPlanList.vue",
    "BusiWorkList.vue",
    "BusiDayPlanList.vue"
)

# Statistics
$totalCount = 0
$successCount = 0
$skipCount = 0
$errorCount = 0
$moduleStats = @{}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "WMS All Modules Batch Transformation" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

foreach ($basePath in $basePaths) {
    Write-Host "Scanning: $basePath" -ForegroundColor Yellow
    
    if (-not (Test-Path $basePath)) {
        Write-Host "  [SKIP] Path does not exist`n" -ForegroundColor Gray
        continue
    }
    
    # Get all Vue files in this path
    $files = Get-ChildItem $basePath -Filter "*.vue" -Recurse | 
             Where-Object { $_.Name -notin $completedBusiFiles } |
             Sort-Object Name
    
    Write-Host "  Found $($files.Count) files to process`n" -ForegroundColor Cyan
    
    foreach ($file in $files) {
        $totalCount++
        $fileName = $file.Name
        $filePath = $file.FullName
        $relativePath = $file.FullName.Replace((Get-Location).Path + "\", "")
        
        # Generate module code from file path
        $moduleCode = $relativePath -replace '\\', '_' -replace '\.vue$', '' -replace '[^a-zA-Z0-9_]', '_'
        $moduleCode = $moduleCode.ToUpper()
        
        Write-Host "[$totalCount] Processing: $fileName" -ForegroundColor Cyan
        Write-Host "          Path: $relativePath" -ForegroundColor Gray
        Write-Host "          Module Code: $moduleCode" -ForegroundColor Gray
        
        try {
            # Read file content
            $content = Get-Content $filePath -Raw -Encoding UTF8
            
            # Check if already transformed
            if ($content -match "import OperateGuidance from '@/components/OperateGuidance'") {
                Write-Host "          [SKIP] Already transformed`n" -ForegroundColor Yellow
                $skipCount++
                continue
            }
            
            # Transform imports
            $content = $content -replace "(import.*from '@/api/manage')", "`$1`nimport OperateGuidance from '@/components/OperateGuidance'`nimport { loadGuidanceConfig } from '@/config/operateGuidance'"
            
            # Transform components registration
            $content = $content -replace "(components:\s*\{[^}]*)([A-Z][A-Za-z0-9]+Modal,?)", "`$1`n      OperateGuidance,"
            
            # Transform data() return
            $content = $content -replace "(data\(\)\s*\{[\r\n]+\s*return\s*\{)", "`$1`n      // Operation guidance config (initially empty, loaded from backend)`n      guidanceConfig: {},`n      imgUrl: '',"
            
            # Transform mounted hook
            $mountedCode = @"
  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('$moduleCode')
    
    // Keep original image loading logic
    getOperateList('$relativePath').then((res) => {
      this.imgUrl = res
    })
  },
"@
            
            # Add mounted hook before created or methods
            if ($content -match ",\s*(created|methods)\s*\(") {
                $content = $content -replace ",\s*(created|methods)\s*\(", "$mountedCode`n  `$1("
            }
            
            # Transform template - add OperateGuidance component
            $content = $content -replace "(<!-- table 区域-begin -->)", "    <!-- 操作指引 -->`n    <OperateGuidance :wfUrl=`"imgUrl`"></OperateGuidance>`n`n    `$1"
            
            # Write back
            Set-Content -Path $filePath -Value $content -Encoding UTF8 -NoNewline
            
            Write-Host "          [SUCCESS] Transformed successfully`n" -ForegroundColor Green
            $successCount++
            
        } catch {
            Write-Host "          [ERROR] Failed: $_`n" -ForegroundColor Red
            $errorCount++
        }
    }
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "All Modules Transformation Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Total files: $totalCount" -ForegroundColor White
Write-Host "Successful: $successCount" -ForegroundColor Green
Write-Host "Skipped: $skipCount" -ForegroundColor Yellow
Write-Host "Errors: $errorCount" -ForegroundColor Red
Write-Host "`n" -ForegroundColor White
