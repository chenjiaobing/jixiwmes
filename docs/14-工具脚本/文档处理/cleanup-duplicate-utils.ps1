# 删除 com.base.common.util.* 下的重复工具类
# 保留 com.base.common.util 根目录下的版本，删除子目录下的重复版本

$basePath = "d:\项目代码\jixiwmes\java\base-boot-base\base-boot-base-core\src\main\java"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "清理 com.base.common.util 重复类" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 需要删除的文件列表 (保留根目录版本，删除 utils/* 下的版本)
$filesToDelete = @(
    # util 根目录有，删除 utils 下的
    "$basePath\com\base\common\util\utils\DateUtils.java",
    "$basePath\com\base\common\util\utils\StringUtils.java",
    
    # BarcodeUtil
    "$basePath\com\base\common\util\utils\barcode\BarcodeUtil.java",
    
    # FileUtils
    "$basePath\com\base\common\util\utils\file\FileUtils.java",
    "$basePath\com\base\common\util\utils\file\MinioUtil.java",
    
    # HttpUtils  
    "$basePath\com\base\common\util\utils\http\HttpUtils.java",
    
    # IPUtils (注意大小写)
    "$basePath\com\base\common\util\utils\ip\IpUtils.java",
    
    # BeanUtils
    "$basePath\com\base\common\util\utils\bean\BeanUtils.java",
    
    # QueryRuleEnum
    "$basePath\com\base\common\util\superSearch\QueryRuleEnum.java",
    
    # MinioConfig (保留 config 目录的版本)
    "$basePath\com\base\config\oss\MinioConfig.java",
    
    # BaseController (保留 controller 目录的版本)
    "$basePath\com\base\common\system\base\controller\BaseController.java",
    
    # BaseEntity (保留 domain 目录的版本)
    "$basePath\com\base\common\system\base\entity\BaseEntity.java"
)

$deletedCount = 0

foreach ($file in $filesToDelete) {
    if (Test-Path $file) {
        $fileName = Split-Path $file -Leaf
        Write-Host "删除：$fileName" -ForegroundColor Yellow
        Remove-Item $file -Force
        $deletedCount++
    } else {
        Write-Host "不存在：$file" -ForegroundColor Gray
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "清理完成! 共删除 $deletedCount 个文件" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "保留的文件:" -ForegroundColor Cyan
Write-Host "  - com.base.common.util.DateUtils" -ForegroundColor White
Write-Host "  - com.base.common.util.StringUtils" -ForegroundColor White
Write-Host "  - com.base.common.util.BarcodeUtil" -ForegroundColor White
Write-Host "  - com.base.common.util.FileUtils" -ForegroundColor White
Write-Host "  - com.base.common.util.MinioUtil" -ForegroundColor White
Write-Host "  - com.base.common.util.HttpUtils" -ForegroundColor White
Write-Host "  - com.base.common.util.IPUtils" -ForegroundColor White
Write-Host "  - com.base.common.util.BeanUtils" -ForegroundColor White
Write-Host "  - com.base.common.util.QueryRuleEnum" -ForegroundColor White
Write-Host "  - com.base.common.config.MinioConfig" -ForegroundColor White
Write-Host "  - com.base.common.core.controller.BaseController" -ForegroundColor White
Write-Host "  - com.base.common.core.domain.BaseEntity" -ForegroundColor White
Write-Host ""
