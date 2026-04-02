# Gateway 端口配置诊断脚本
# 使用方法：.\diagnose-gateway-port.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Gateway 网关端口配置诊断工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 检查 9001 端口
Write-Host "[1/6] 检查 9001 端口占用情况..." -ForegroundColor Yellow
$port9001 = netstat -ano | findstr ":9001"
if ($port9001) {
    Write-Host "❌ 发现 9001 端口被占用:" -ForegroundColor Red
    $port9001 | ForEach-Object { Write-Host "  $_" -ForegroundColor Gray }
    
    # 提取进程 ID
    $pid = ($port9001 -split '\s+')[-1]
    if ($pid -match '^\d+$') {
        Write-Host "  进程 ID: $pid" -ForegroundColor Yellow
        
        try {
            $process = Get-Process -Id $pid -ErrorAction SilentlyContinue
            if ($process) {
                Write-Host "  进程名称：$($process.ProcessName)" -ForegroundColor Yellow
                Write-Host "  进程路径：$($process.Path)" -ForegroundColor Yellow
                
                # 获取启动参数
                $wmi = Get-WmiObject Win32_Process -Filter "ProcessId = $pid"
                if ($wmi) {
                    Write-Host "  启动命令：$($wmi.CommandLine)" -ForegroundColor Cyan
                }
            }
        } catch {
            Write-Host "  无法获取进程详细信息" -ForegroundColor Gray
        }
    }
} else {
    Write-Host "✅ 9001 端口未被占用" -ForegroundColor Green
}
Write-Host ""

# 2. 检查 9999 端口
Write-Host "[2/6] 检查 9999 端口监听情况..." -ForegroundColor Yellow
$port9999 = netstat -ano | findstr ":9999"
if ($port9999) {
    Write-Host "✅ 9999 端口正常监听" -ForegroundColor Green
    $port9999 | ForEach-Object { Write-Host "  $_" -ForegroundColor Gray }
} else {
    Write-Host "❌ 9999 端口未被监听" -ForegroundColor Red
    Write-Host "  → Gateway 可能未启动或配置错误" -ForegroundColor Gray
}
Write-Host ""

# 3. 检查 Gateway 配置文件
Write-Host "[3/6] 检查 Gateway 配置文件..." -ForegroundColor Yellow
$configFile = "d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway\src\main\resources\application.yml"
if (Test-Path $configFile) {
    $content = Get-Content $configFile -Raw
    
    # 检查 server.port
    if ($content -match 'server:\s*port:\s*(\d+)') {
        $port = $matches[1]
        if ($port -eq "9999") {
            Write-Host "✅ 配置文件正确 (server.port: $port)" -ForegroundColor Green
        } elseif ($port -eq "9001") {
            Write-Host "❌ 配置文件错误！(server.port: $port)" -ForegroundColor Red
            Write-Host "  → 应该为 9999" -ForegroundColor Gray
        } else {
            Write-Host "⚠️  配置了其他端口 (server.port: $port)" -ForegroundColor Yellow
        }
    } else {
        Write-Host "⚠️  未找到 server.port 配置" -ForegroundColor Yellow
    }
    
    # 检查 bootstrap.enabled
    if ($content -match 'bootstrap:\s*enabled:\s*(true|false)') {
        $bootstrapEnabled = $matches[1]
        if ($bootstrapEnabled -eq "false") {
            Write-Host "✅ Bootstrap 已禁用 (bootstrap.enabled: false)" -ForegroundColor Green
        } else {
            Write-Host "⚠️  Bootstrap 未禁用 (bootstrap.enabled: true)" -ForegroundColor Yellow
            Write-Host "  → 可能导致加载 System 模块配置" -ForegroundColor Gray
        }
    } else {
        Write-Host "⚠️  未找到 bootstrap.enabled 配置" -ForegroundColor Yellow
    }
    
    # 检查应用名称
    if ($content -match 'spring:\s*application:\s*name:\s*(\S+)') {
        $appName = $matches[1]
        if ($appName -eq "base-gateway") {
            Write-Host "✅ 应用名称正确 (spring.application.name: $appName)" -ForegroundColor Green
        } else {
            Write-Host "❌ 应用名称错误！(spring.application.name: $appName)" -ForegroundColor Red
            Write-Host "  → 应该是 base-gateway" -ForegroundColor Gray
        }
    } else {
        Write-Host "❌ 未找到 spring.application.name 配置" -ForegroundColor Red
    }
} else {
    Write-Host "❌ 配置文件不存在：$configFile" -ForegroundColor Red
}
Write-Host ""

# 4. 检查是否存在多环境配置
Write-Host "[4/6] 检查多环境配置文件..." -ForegroundColor Yellow
$envFiles = @(
    "d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway\src\main\resources\application-dev.yml",
    "d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway\src\main\resources\application-prod.yml",
    "d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway\src\main\resources\application-test.yml",
    "d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway\src\main\resources\bootstrap.yml",
    "d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway\src\main\resources\bootstrap.properties"
)

$foundEnvFiles = $false
foreach ($file in $envFiles) {
    if (Test-Path $file) {
        Write-Host "⚠️  发现环境配置文件:" -ForegroundColor Yellow
        Write-Host "  $file" -ForegroundColor Gray
        $foundEnvFiles = $true
        
        # 检查是否包含 port 配置
        $envContent = Get-Content $file -Raw
        if ($envContent -match 'server:\s*port:\s*(\d+)') {
            $envPort = $matches[1]
            Write-Host "  ⚠️  此文件配置了端口：$envPort" -ForegroundColor Red
        }
    }
}

if (-not $foundEnvFiles) {
    Write-Host "✅ 未发现多环境配置文件" -ForegroundColor Green
}
Write-Host ""

# 5. 搜索硬编码的端口配置
Write-Host "[5/6] 搜索项目中是否硬编码 9001 端口..." -ForegroundColor Yellow
$projectPath = "d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway"
try {
    $results = Select-String -Path "$projectPath\**\*.yml" -Pattern "port.*9001|9001.*port" -ErrorAction SilentlyContinue
    if ($results) {
        Write-Host "❌ 发现以下文件包含 9001 端口配置:" -ForegroundColor Red
        foreach ($result in $results) {
            Write-Host "  $($result.Path):$($result.LineNumber)" -ForegroundColor Gray
            Write-Host "    $($result.Line.Trim())" -ForegroundColor Gray
        }
    } else {
        Write-Host "✅ 未发现硬编码 9001 端口的配置" -ForegroundColor Green
    }
} catch {
    Write-Host "⚠️  搜索失败：$_" -ForegroundColor Yellow
}
Write-Host ""

# 6. Nacos 配置检查提示
Write-Host "[6/6] Nacos 配置中心检查..." -ForegroundColor Yellow
Write-Host "请手动访问 Nacos 控制台进行检查:" -ForegroundColor Cyan
Write-Host ""
Write-Host "  Nacos 地址：http://localhost:8848/nacos" -ForegroundColor White
Write-Host "  登录账号：nacos/nacos" -ForegroundColor White
Write-Host ""
Write-Host "需要检查的配置:" -ForegroundColor Yellow
Write-Host "  Data ID: base-gateway.yaml" -ForegroundColor White
Write-Host "  Data ID: base-gateway-dev.yaml" -ForegroundColor White
Write-Host "  Group: DEFAULT_GROUP" -ForegroundColor White
Write-Host ""
Write-Host "检查要点:" -ForegroundColor Yellow
Write-Host "  1. 确认这些配置是否存在" -ForegroundColor White
Write-Host "  2. 如果存在，检查是否包含 server.port 配置" -ForegroundColor White
Write-Host "  3. 如果 server.port 为 9001，需要删除或修改为 9999" -ForegroundColor White
Write-Host ""

# 总结
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   诊断完成" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 判断最可能的问题
$hasIssue = $false

if ($port9001 -and -not $port9999) {
    Write-Host "🔴 主要问题:" -ForegroundColor Red
    Write-Host "  Gateway 监听在 9001 端口而不是 9999 端口" -ForegroundColor White
    $hasIssue = $true
}

if ($port9001) {
    $pid = ($port9001 -split '\s+')[-1]
    if ($pid -match '^\d+$') {
        $process = Get-Process -Id $pid -ErrorAction SilentlyContinue
        if ($process -and $process.ProcessName -eq "java") {
            Write-Host "🔴 占用 9001 端口的是 Java 进程" -ForegroundColor Red
            Write-Host "  可能是 Gateway 或 System 模块" -ForegroundColor Gray
            $hasIssue = $true
        }
    }
}

if ($hasIssue) {
    Write-Host ""
    Write-Host "建议的解决步骤:" -ForegroundColor Green
    Write-Host "  1. 检查 Nacos 配置中心 (最可能的原因)" -ForegroundColor White
    Write-Host "     → 删除或修改 base-gateway*.yaml 中的错误端口配置" -ForegroundColor Gray
    Write-Host ""
    Write-Host "  2. 检查 IDEA 启动配置" -ForegroundColor White
    Write-Host "     → 确认没有设置 --server.port=9001 参数" -ForegroundColor Gray
    Write-Host ""
    Write-Host "  3. 临时禁用 Nacos 配置" -ForegroundColor White
    Write-Host "     → 在 application.yml 中设置 nacos.config.enabled: false" -ForegroundColor Gray
    Write-Host ""
    Write-Host "  4. Restart Gateway and check logs" -ForegroundColor White
    Write-Host "     → 确认 server.port 是否为 9999" -ForegroundColor Gray
    Write-Host ""
    
    Write-Host "详细诊断报告位置:" -ForegroundColor Cyan
    Write-Host "  d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway\GATEWAY_PORT_DIAGNOSIS.md" -ForegroundColor White
} else {
    Write-Host "✅ 未发现明显问题" -ForegroundColor Green
    Write-Host "Gateway 配置看起来正常" -ForegroundColor Gray
}

Write-Host ""
Write-Host "按任意键退出..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
