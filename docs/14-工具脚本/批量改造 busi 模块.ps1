# WMS busi 模块批量改造脚本
# 使用说明：在 rbWeb 目录下运行此脚本

$ErrorActionPreference = "Stop"
$basePath = "d:\项目代码\jixiwmes\rbWeb\src\views\wms\busi"

# 已完成的文件列表（跳过）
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
    "BusiTaskImList1.vue"
)

# 模块编码映射表
$moduleMapping = @{
    # Phase 1.1: 入库相关任务
    "BusiAllTaskImList.vue" = "WMS_ALL_TASK_IM"
    "BusiAllTaskImHisList.vue" = "WMS_ALL_TASK_IM_HIS"
    
    # Phase 1.2: 出库相关任务  
    "BusiTaskyikuList.vue" = "WMS_TASK_YIKU"
    "BusiTaskyikuHisList.vue" = "WMS_TASK_YIKU_HIS"
    "BusiTaskFaliaoList.vue" = "WMS_TASK_FALIAO"
    "BusiTaskFaliaoHisList.vue" = "WMS_TASK_FALIAO_HIS"
    
    # Phase 1.3: 集配相关任务
    "BusiTaskJiheList.vue" = "WMS_TASK_JIHE"
    "BusiTaskJiheHisList.vue" = "WMS_TASK_JIHE_HIS"
    "BusiTaskJipeiList.vue" = "WMS_TASK_JIPEI"
    "BusiTaskJipeiHisList.vue" = "WMS_TASK_JIPEI_HIS"
    
    # Phase 1.4: 上下架相关任务
    "BusiTaskShangjiaList.vue" = "WMS_TASK_SHANGJIA"
    "BusiTaskShangjiaHisList.vue" = "WMS_TASK_SHANGJIA_HIS"
    "BusiTaskShangxianList.vue" = "WMS_TASK_SHANGXIAN"
    
    # Phase 1.5: 翻包/归位任务
    "BusiTaskFanbaoList.vue" = "WMS_TASK_FANBAO"
    "BusiTaskFanbaoHisList.vue" = "WMS_TASK_FANBAO_HIS"
    "BusiTaskGuiweiList.vue" = "WMS_TASK_GUIWEI"
    "BusiTaskGuiweiHisList.vue" = "WMS_TASK_GUIWEI_HIS"
}

# 统计信息
$totalCount = 0
$successCount = 0
$skipCount = 0
$errorCount = 0

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "WMS busi 模块批量改造脚本" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

# 获取所有待处理的文件
$files = Get-ChildItem $basePath -Filter "Busi*.vue" | 
         Where-Object { $_.Name -notin $completedFiles -and $_.Name -in $moduleMapping.Keys } |
         Sort-Object Name

Write-Host "找到 $($files.Count) 个待处理文件`n" -ForegroundColor Yellow

foreach ($file in $files) {
    $totalCount++
    $fileName = $file.Name
    $moduleCode = $moduleMapping[$fileName]
    $filePath = $file.FullName
    
    Write-Host "[$totalCount/$($files.Count)] 正在处理：$fileName" -ForegroundColor Cyan
    Write-Host "           模块编码：$moduleCode" -ForegroundColor Gray
    
    try {
        # 读取文件内容
        $content = Get-Content $filePath -Raw -Encoding UTF8
        
        # 检查是否已包含 OperateGuidance
        if ($content -match "import.*OperateGuidance") {
            Write-Host "           ⚠️  已改造，跳过" -ForegroundColor Yellow
            $skipCount++
            continue
        }
        
        # 1. 添加导入语句
        $importPattern = "(import\s+.*\s+from\s+['\"]@/api/manage['\"])"
        $importReplacement = @"
$1
import OperateGuidance from '@/components/OperateGuidance'
import { loadGuidanceConfig } from '@/config/operateGuidance'
"@
        $content = $content -replace $importPattern, $importReplacement
        
        # 2. 注册组件
        $componentPattern = "(components:\s*\{[^}]*)(\})"
        $componentReplacement = @'
$1
    OperateGuidance,
  $2
'@
        $content = $content -replace $componentPattern, $componentReplacement
        
        # 3. 添加数据字段
        $dataPattern = "(data\s*\(\)\s*\{[^}]*return\s*\{)"
        $dataReplacement = @'
$1
      // 操作指引配置（初始为空，从后端加载）
      guidanceConfig: {},
      imgUrl: '',
'@
        $content = $content -replace $dataPattern, $dataReplacement
        
        # 4. 添加 mounted 钩子
        $mountedPattern = "(\s*\},\s*(created|methods):\s*\{)"
        $mountedReplacement = @"
  },
  async mounted() {
    // 动态加载操作指引配置
    this.guidanceConfig = await loadGuidanceConfig('$moduleCode')
    
    // 保留原有的图片加载逻辑
    getOperateList('wms/busi/$fileName'.replace('.vue', '')).then((res) => {
      this.imgUrl = res
    })
  },
  `$2: {
"@
        $content = $content -replace $mountedPattern, $mountedReplacement
        
        # 5. 添加模板中的 OperateGuidance 组件
        $templatePattern = "(<!-- table 区域-begin -->)"
        $templateReplacement = @"

    <!-- 操作指引 -->
    <OperateGuidance :wfUrl="imgUrl"></OperateGuidance>

$1
"@
        $content = $content -replace $templatePattern, $templateReplacement
        
        # 保存文件
        [System.IO.File]::WriteAllText($filePath, $content, [System.Text.UTF8Encoding]::new($false))
        
        Write-Host "           ✅ 改造完成" -ForegroundColor Green
        $successCount++
        
    } catch {
        Write-Host "           ❌ 改造失败：$_" -ForegroundColor Red
        $errorCount++
    }
}

# 输出统计信息
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "改造成果统计" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "总文件数：$totalCount" -ForegroundColor White
Write-Host "成功：$successCount" -ForegroundColor Green
Write-Host "跳过：$skipCount" -ForegroundColor Yellow
Write-Host "失败：$errorCount" -ForegroundColor Red
Write-Host "========================================`n" -ForegroundColor Cyan

if ($errorCount -eq 0) {
    Write-Host "🎉 批量改造成功完成！" -ForegroundColor Green
} else {
    Write-Host "⚠️  有 $errorCount 个文件改造失败，请手动处理" -ForegroundColor Yellow
}
