# WMS busi module batch transformation script
# Run this script under rbWeb directory

$ErrorActionPreference = "Stop"
$basePath = "src\views\wms\busi"

# Completed files (skip these)
$completedFiles = @(
    "BusiPlanList.vue",
    "BusiWorkList.vue", 
    "BusiDayPlanList.vue",
    "BusiTaskImList.vue",
    "BusiTaskPandianList.vue",
    "BusiImList.vue",
    "BusiOmList.vue",
    "BusiStockList.vue",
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
    "BusiTaskJipeiHisList.vue"
)

# Module code mapping
$moduleMapping = @{
    "BusiTaskShangjiaList.vue" = "WMS_TASK_SHANGJIA"
    "BusiTaskShangjiaHisList.vue" = "WMS_TASK_SHANGJIA_HIS"
    "BusiTaskShangxianList.vue" = "WMS_TASK_SHANGXIAN"
    "BusiTaskFanbaoList.vue" = "WMS_TASK_FANBAO"
    "BusiTaskFanbaoHisList.vue" = "WMS_TASK_FANBAO_HIS"
    "BusiTaskGuiweiList.vue" = "WMS_TASK_GUIWEI"
    "BusiTaskGuiweiHisList.vue" = "WMS_TASK_GUIWEI_HIS"
}

# Statistics
$totalCount = 0
$successCount = 0
$skipCount = 0
$errorCount = 0

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "WMS busi Module Batch Transformation" -ForegroundColor Cyan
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
        $content = $content -replace "(components:\s*\{[^}]*)(Busi[A-Za-z]+Modal,?)", "`$1`n      OperateGuidance,"
        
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
Write-Host "Transformation Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Total files: $totalCount" -ForegroundColor White
Write-Host "Successful: $successCount" -ForegroundColor Green
Write-Host "Skipped: $skipCount" -ForegroundColor Yellow
Write-Host "Errors: $errorCount" -ForegroundColor Red
Write-Host "`n" -ForegroundColor White
