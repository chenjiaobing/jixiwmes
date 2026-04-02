# 全面扫描 Bean 名称冲突
# 使用方法：.\scan-all-bean-conflicts.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   全面扫描 Bean 名称冲突" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$projectRoot = "d:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java"
$outputFile = "d:\项目代码\jixiwmes\BEAN_CONFLICT_FULL_REPORT.md"

# 初始化报告
$report = @"
# Bean 名称冲突全面检查报告

**生成时间**: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")  
**扫描范围**: base-boot-module-system  
**状态**: ⚠️ 检查中...

---

## 📊 扫描统计

| 类别 | 数量 |
|------|------|
| 总扫描文件数 | 0 |
| 发现冲突数 | 0 |
| 已修复数 | 0 |
| 待处理数 | 0 |

---

## 🔍 冲突详情

"@

Write-Host "[Step 1] 扫描所有 Spring 组件注解..." -ForegroundColor Yellow

# 定义要扫描的注解
$annotations = @(
    "@Component",
    "@Service", 
    "@Repository",
    "@Controller",
    "@RestController",
    "@Configuration"
)

# 存储类名的字典
$classMap = @{}
$conflictCount = 0
$totalFiles = 0

# 扫描所有 Java 文件
Get-ChildItem -Recurse -Filter "*.java" -Path $projectRoot | ForEach-Object {
    $totalFiles++
    $file = $_.FullName
    $relativePath = $file.Replace($projectRoot, "").TrimStart("\")
    
    # 读取文件内容
    $content = Get-Content $file -Raw
    
    # 检查每个注解
    foreach ($annotation in $annotations) {
        if ($content -match "$annotation\s*\(\s*`"([^`"]+)`"\s*\)") {
            # 有自定义 Bean 名称，跳过
            continue
        }
        
        if ($content -match "$annotation\s*(?:\(|\s|$)") {
            # 找到注解，提取类名
            if ($content -match "class\s+(\w+)") {
                $className = $matches[1]
                $beanName = $className.Substring(0, 1).ToLower() + $className.Substring(1)
                
                # 添加到字典
                if (-not $classMap.ContainsKey($beanName)) {
                    $classMap[$beanName] = @()
                }
                
                $classMap[$beanName] += @{
                    ClassName = $className
                    BeanName = $beanName
                    FilePath = $relativePath
                    Annotation = $annotation
                }
            }
        }
    }
}

Write-Host "✅ 扫描完成，共检查 $totalFiles 个文件" -ForegroundColor Green
Write-Host ""

# 找出冲突
Write-Host "[Step 2] 分析 Bean 名称冲突..." -ForegroundColor Yellow

$conflicts = @()
foreach ($key in $classMap.Keys) {
    if ($classMap[$key].Count -gt 1) {
        $conflicts += @{
            BeanName = $key
            Classes = $classMap[$key]
        }
        $conflictCount++
    }
}

Write-Host "⚠️  发现 $conflictCount 个 Bean 名称冲突!" -ForegroundColor Red
Write-Host ""

# 生成详细报告
if ($conflicts.Count -gt 0) {
    Write-Host "[Step 3] 生成冲突报告..." -ForegroundColor Cyan
    
    $report += "### 发现的 Bean 冲突列表 (`$conflictCount 个)`n`n"
    $report += "| 序号 | Bean 名称 | 冲突类数量 | 位置 |`n"
    $report += "|------|----------|------------|------|`n"
    
    $index = 1
    foreach ($conflict in $conflicts) {
        $report += "| $index | ``$($conflict.BeanName)`` | $($conflict.Classes.Count) | 见下文详情 |`n"
        $index++
    }
    
    $report += "`n---`n`n"
    
    # 每个冲突的详情
    foreach ($conflict in $conflicts) {
        $report += "### Bean: ``$($conflict.BeanName)```n`n"
        $report += "**冲突类**: $($conflict.Classes.Count) 个`n`n"
        
        foreach ($cls in $conflict.Classes) {
            $report += "- **类名**: ``$($cls.ClassName)`` `n"
            $report += "  - 路径：``$($cls.FilePath)`` `n"
            $report += "  - 注解：``$($cls.Annotation)`` `n`n"
        }
        
        $report += "---`n`n"
    }
    
    # 保存报告
    $report | Out-File $outputFile -Encoding UTF8
    
    Write-Host "✅ 报告已保存到：$outputFile" -ForegroundColor Green
    Write-Host ""
    
    # 显示前 10 个冲突
    Write-Host "📋 前 10 个冲突详情:" -ForegroundColor Cyan
    for ($i = 0; $i -lt [Math]::Min(10, $conflicts.Count); $i++) {
        $conflict = $conflicts[$i]
        Write-Host "`n[$($i+1)] Bean 名称：$($conflict.BeanName)" -ForegroundColor Yellow
        foreach ($cls in $conflict.Classes) {
            Write-Host "  - $($cls.ClassName) ($($cls.Annotation))" -ForegroundColor Gray
            Write-Host "    路径：$($cls.FilePath)" -ForegroundColor Gray
        }
    }
} else {
    Write-Host "✅ 未发现 Bean 名称冲突!" -ForegroundColor Green
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   扫描完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步操作:" -ForegroundColor Yellow
Write-Host "  1. 查看详细报告：$outputFile" -ForegroundColor White
Write-Host "  2. 执行修复脚本：.\\fix-bean-conflicts.ps1 (待创建)" -ForegroundColor White
Write-Host "  3. 重新构建项目：mvn clean package -DskipTests" -ForegroundColor White
Write-Host ""
