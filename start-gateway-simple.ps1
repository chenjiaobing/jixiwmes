# 启动 Gateway 网关
Write-Host "启动 Gateway 网关..."

# 设置项目根目录
$PROJECT_ROOT = "d:\项目代码\jixiwmes"

# 构建并启动 Gateway
$gatewayPath = "$PROJECT_ROOT\java\base-cloud-module\base-cloud-gateway"

# 进入Gateway目录
Set-Location $gatewayPath

# 构建项目
Write-Host "正在构建 Gateway..."
mvn clean package -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "Gateway 构建成功！"
    
    # 启动 Gateway
    Write-Host "正在启动 Gateway..."
    java -jar target\base-cloud-gateway-2.4.6.jar --spring.profiles.active=dev --spring.application.name=base-gateway
} else {
    Write-Host "Gateway 构建失败！"
}

Set-Location $PROJECT_ROOT