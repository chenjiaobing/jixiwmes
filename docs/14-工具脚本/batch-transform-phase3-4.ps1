# WMS busi module Phase 3 & 4 batch transformation script
# Run this script under rbWeb directory

$ErrorActionPreference = "Stop"
$basePath = "src\views\wms\busi"

# Completed files from Phase 1 & 2 (skip these)
$completedFiles = @(
    # Phase 1 - Task Management (19 files)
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
    
    # Phase 2 - Stock and Plan (15 files)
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
    
    # Already completed plans
    "BusiPlanList.vue",
    "BusiWorkList.vue",
    "BusiDayPlanList.vue"
)

# Phase 3: Special Business Scenarios module code mapping
$phase3Mapping = @{
    # Quality Management
    "BusiQualityTest.vue" = "WMS_QUALITY_TEST"
    "BusiGoodsAudit.vue" = "WMS_GOODS_AUDIT"
    
    # Logistics
    "BusiTally.vue" = "WMS_TALLY"
    "BusiTallying.vue" = "WMS_TALLYING"
    "BusiWeigh.vue" = "WMS_WEIGH"
    "BusiPack.vue" = "WMS_PACK"
    "BusiBagging.vue" = "WMS_BAGGING"
    "BusiPutaway.vue" = "WMS_PUTAWAY"
    "BusiOuting.vue" = "WMS_OUTING"
    "BusiRising.vue" = "WMS_RISING"
    "BusiSell.vue" = "WMS_SELL"
    "BusiSortOut.vue" = "WMS_SORT_OUT"
    "BusiSoldOut.vue" = "WMS_SOLD_OUT"
    
    # In/Out Management
    "BusiImGysList.vue" = "WMS_IM_GYS"
    "BusiImList2.vue" = "WMS_IM_LIST_2"
    "BusiImListdsf.vue" = "WMS_IM_LIST_DSF"
    "BusiImListzjc.vue" = "WMS_IM_LIST_ZJC"
    "BusiOmList.vue" = "WMS_OM_LIST"
    "BusiOmList1.vue" = "WMS_OM_LIST_1"
    "BusiTotalOmNBList.vue" = "WMS_TOTAL_OM_NB"
    
    # Order Management
    "BusiLadingOrderList.vue" = "WMS_LADING_ORDER"
    "BusiPoHList.vue" = "WMS_PO_H"
    "BusiDeliveryReceipt.vue" = "WMS_DELIVERY_RECEIPT"
    
    # Scan & Log
    "BusiScanGoodsList.vue" = "WMS_SCAN_GOODS"
    "BusiScanLogList.vue" = "WMS_SCAN_LOG"
    "BusiGdScanLogList.vue" = "WMS_GD_SCAN_LOG"
    "BusiXxScanLogList.vue" = "WMS_XX_SCAN_LOG"
    "BusiCheckLogList.vue" = "WMS_CHECK_LOG"
    "BusiImOmLogList.vue" = "WMS_IM_OM_LOG"
    "BusiTaskLogList.vue" = "WMS_TASK_LOG"
    "BusiTaskLogList2.vue" = "WMS_TASK_LOG_2"
    
    # MES Integration
    "BusiMesJoinEpcList.vue" = "WMS_MES_JOIN_EPC"
    "BusiMesJoinEpcList1.vue" = "WMS_MES_JOIN_EPC_1"
    
    # Others
    "BusiBinBindList.vue" = "WMS_BIN_BIND"
    "BusiChangeExpress.vue" = "WMS_CHANGE_EXPRESS"
    "BusiUnnormalList.vue" = "WMS_UNNORMAL"
    "BusiAttchList.vue" = "WMS_ATTCH"
    "BusiRfidIniList.vue" = "WMS_RFID_INI"
    "BusiShouhuoConfirmList.vue" = "WMS_SHOUHUO_CONFIRM"
}

# Phase 4: Mini Pages module code mapping
$phase4Mapping = @{
    "BusiPlanList1.vue" = "WMS_PLAN_LIST_1"
    "BusiDayPlanList2.vue" = "WMS_DAY_PLAN_2"
    "BusiDayPlanList3.vue" = "WMS_DAY_PLAN_3"
    "BusiCarSeqList.vue" = "WMS_CAR_SEQ"
    "BusiCarSeqTab.vue" = "WMS_CAR_SEQ_TAB"
    "BusiTaskJiagongList.vue" = "WMS_TASK_JIAGONG"
    "BusiTaskJiagongHisList.vue" = "WMS_TASK_JIAGONG_HIS"
    "BusiTaskJianyanList.vue" = "WMS_TASK_JIANYAN"
    "BusiTaskJianyanHisList.vue" = "WMS_TASK_JIANYAN_HIS"
    "BusiTaskShengjuList.vue" = "WMS_TASK_SHENGJU"
    "BusiTaskShengjuHisList.vue" = "WMS_TASK_SHENGJU_HIS"
    "BusiTaskYuekuHisList.vue" = "WMS_TASK_YUEKU_HIS"
    "BusiTaskFanbaoList1.vue" = "WMS_TASK_FANBAO_1"
    "BusiStockList2.vue" = "WMS_STOCK_LIST_2_ALT"
    "BusiTaskImList.vue" = "WMS_TASK_IM"
}

# Combine Phase 3 and Phase 4 mappings
$moduleMapping = $phase3Mapping + $phase4Mapping

# Statistics
$totalCount = 0
$successCount = 0
$skipCount = 0
$errorCount = 0

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "WMS busi Module Phase 3 & 4 Transformation" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# Get all files to process
$files = Get-ChildItem $basePath -Filter "Busi*.vue" | 
         Where-Object { $_.Name -notin $completedFiles -and $_.Name -in $moduleMapping.Keys } |
         Sort-Object Name

Write-Host "Found $($files.Count) files to process`n" -ForegroundColor Yellow

foreach ($file in $files) {
    $totalCount++
    $fileName = $file.Name
    $moduleCode = $moduleMapping[$fileName]
    $filePath = $file.FullName
    
    Write-Host "[$totalCount/$($files.Count)] Processing: $fileName" -ForegroundColor Cyan
    Write-Host "              Module Code: $moduleCode" -ForegroundColor Gray
    
    try {
        # Read file content
        $content = Get-Content $filePath -Raw -Encoding UTF8
        
        # Check if already transformed
        if ($content -match "import OperateGuidance from '@/components/OperateGuidance'") {
            Write-Host "           [SKIP] Already transformed`n" -ForegroundColor Yellow
            $skipCount++
            continue
        }
        
        # Transform imports
        $content = $content -replace "(import.*from '@/api/manage')", "`$1`nimport OperateGuidance from '@/components/OperateGuidance'`nimport { loadGuidanceConfig } from '@/config/operateGuidance'"
        
        # Transform components registration
        $content = $content -replace "(components:\s*\{[^}]*)(Busi[A-Za-z0-9]+Modal,?)", "`$1`n      OperateGuidance,"
        
        # Transform data() return
        $content = $content -replace "(data\(\)\s*\{[\r\n]+\s*return\s*\{)", "`$1`n      // Operation guidance config (initially empty, loaded from backend)`n      guidanceConfig: {},`n      imgUrl: '',"
        
        # Transform mounted hook
        $mountedCode = @"
  },
  async mounted() {
    // Dynamically load operation guidance config
    this.guidanceConfig = await loadGuidanceConfig('$moduleCode')
    
    // Keep original image loading logic
    getOperateList('wms/busi/$fileName').then((res) => {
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
        
        Write-Host "           [SUCCESS] Transformed successfully`n" -ForegroundColor Green
        $successCount++
        
    } catch {
        Write-Host "           [ERROR] Failed: $_`n" -ForegroundColor Red
        $errorCount++
    }
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "Phase 3 & 4 Transformation Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Total files: $totalCount" -ForegroundColor White
Write-Host "Successful: $successCount" -ForegroundColor Green
Write-Host "Skipped: $skipCount" -ForegroundColor Yellow
Write-Host "Errors: $errorCount" -ForegroundColor Red
Write-Host "`n" -ForegroundColor White
