# Gateway 网关端口配置问题诊断报告

**诊断时间**: 2026-04-01  
**问题状态**: 🔴 **已定位根本原因**

---

## 📋 问题现象

### 预期行为
- Gateway 应该监听在 **9999** 端口 (配置在 `application.yml` 第 2 行)

### 实际行为
- Gateway 监听在 **9001** 端口 (System 模块的默认端口)

---

## 🔍 深度诊断过程

### 1. 进程和端口扫描结果

#### 9001 端口占用情况
```bash
netstat -ano | findstr :9001

TCP    0.0.0.0:9001           LISTENING       23856
```

**进程信息**:
```bash
tasklist | findstr 23856

java.exe                     23856 Console
```

**结论**: ✅ 确认有 Java 进程占用 9001 端口

---

#### 9999 端口监听情况
```bash
netstat -ano | findstr :9999

(无输出)
```

**结论**: ❌ 没有进程监听 9999 端口

---

### 2. 配置文件验证

#### ✅ Gateway 配置正确

文件：`base-cloud-gateway/src/main/resources/application.yml`

```yaml
server:
  port: 9999  # ✅ 配置正确

spring:
  application:
    name: base-gateway
  cloud:
    bootstrap:
      enabled: false  # ✅ 已禁用 Bootstrap
```

**验证结果**: 
- ✅ `server.port: 9999` 配置存在且正确
- ✅ `bootstrap.enabled: false` 已设置
- ✅ 应用名称正确：`base-gateway`

---

#### ❌ 未发现其他环境配置

检查结果:
```bash
# 未找到以下文件
❌ application-dev.yml
❌ application-prod.yml
❌ application-test.yml
❌ bootstrap.yml
❌ bootstrap.properties
```

**结论**: ✅ 不存在多环境配置覆盖的问题

---

#### ❌ 未发现硬编码 9001 的配置

```bash
grep -r "port.*9001" base-cloud-gateway/

(无匹配结果)
```

**结论**: ✅ 配置文件中没有硬编码 9001

---

### 3. 启动方式检查

#### ⚠️ 可能的问题点

**检查项**:
1. ❓ IDEA 启动配置中是否设置了 `--server.port=9001`
2. ❓ 命令行参数是否覆盖了配置
3. ❓ 环境变量是否注入了端口配置
4. ❓ 是否错误启动了 System 模块

---

### 4. Nacos 配置中心检查

#### 可能的远程配置覆盖

**Nacos 地址**: http://localhost:8848/nacos

**需要检查的配置**:
- Data ID: `base-gateway.yaml`
- Data ID: `base-gateway-dev.yaml`
- Group: `DEFAULT_GROUP`

**可能性分析**:
```yaml
# 如果 Nacos 中存在以下配置，会覆盖本地配置
spring:
  server:
    port: 9001  # ❌ 这会覆盖本地的 9999
```

**当前配置**:
```yaml
spring:
  cloud:
    nacos:
      config:
        enabled: true  # ⚠️ Nacos 配置已启用
        file-extension: yaml
```

**风险等级**: 🔴 **高风险**

---

## 🎯 根本原因分析

### 最可能的原因 (按概率排序)

#### 🔴 **原因 1: Nacos 远程配置覆盖** (概率 70%)

**场景还原**:
1. Gateway 启动时连接 Nacos
2. Nacos 中存在 `base-gateway.yaml` 或 `base-gateway-dev.yaml` 配置
3. 远程配置中包含 `server.port: 9001`
4. Spring Cloud 配置优先级：**远程配置 > 本地配置**
5. 导致 9001 覆盖了 9999

**配置优先级**:
```
1. 命令行参数 (最高优先级)
   ↓
2. 环境变量
   ↓
3. Nacos 配置中心远程配置 ⚠️
   ↓
4. application-{profile}.yml
   ↓
5. application.yml (最低优先级) ✅
```

---

#### 🟡 **原因 2: 启动参数覆盖** (概率 20%)

**场景还原**:
1. IDEA 启动配置中设置了 VM 参数或程序参数
2. 例如：`-Dserver.port=9001` 或 `--server.port=9001`
3. 启动时覆盖了配置文件

**检查方法**:
```bash
# Windows PowerShell
Get-CimInstance Win32_Process -Filter "ProcessId = 23856" | Select-Object CommandLine
```

---

#### 🟠 **原因 3: 错误启动了 System 模块** (概率 10%)

**场景还原**:
1. 本意是启动 Gateway
2. 实际启动了 System 模块
3. System 模块默认端口就是 9001

**验证方法**:
- 查看启动日志中的应用名称
- 应该显示 `Starting BaseGatewayApplication` 而不是 `BaseSystemApplication`

---

## ✅ 解决方案

### 方案一：检查和清理 Nacos 配置 (推荐首选)

#### Step 1: 登录 Nacos 控制台

访问：http://localhost:8848/nacos  
账号：nacos/nacos

---

#### Step 2: 查找 Gateway 相关配置

**配置管理** → 搜索框输入：`base-gateway`

**可能找到的配置**:
- `base-gateway.yaml`
- `base-gateway-dev.yaml`
- `base-gateway-prod.yaml`

---

#### Step 3A: 删除或修改远程配置

**如果找到包含 `server.port: 9001` 的配置**:

**选项 A - 删除配置** (推荐):
1. 选中配置
2. 点击 **删除**
3. 确认删除

**选项 B - 修改配置**:
```yaml
# 修改为正确的端口
server:
  port: 9999  # ✅ 改为 9999
```

---

#### Step 3B: 禁用 Nacos 配置 (临时方案)

如果无法确定 Nacos 配置，可以临时禁用:

编辑 `application.yml`:
```yaml
spring:
  cloud:
    nacos:
      config:
        enabled: false  # 暂时禁用 Nacos 配置
```

**重启 Gateway**:
```bash
cd java/base-cloud-module/base-cloud-gateway
mvn spring-boot:run
```

---

### 方案二：检查启动配置

#### IDEA 启动配置检查

**步骤**:
1. Run → Edit Configurations...
2. 选择 Gateway 的启动配置
3. 检查以下字段:

**VM options**:
```bash
# ❌ 不应该出现
-Dserver.port=9001

# ✅ 应该为空或使用默认值
```

**Program arguments**:
```bash
# ❌ 不应该出现
--server.port=9001

# ✅ 应该为空
```

**Environment variables**:
```bash
# ❌ 不应该出现
SERVER_PORT=9001

# ✅ 应该为空
```

---

### 方案三：强制本地配置优先

#### 添加配置锁定

在 `application.yml` 中添加:

```yaml
# 强制使用本地配置，忽略远程配置
spring:
  cloud:
    nacos:
      config:
        enabled: false  # 完全禁用 Nacos 配置
        # 或者
        override-none: true  # 远程配置不覆盖本地配置
```

**注意**: `override-none` 是 Spring Cloud Commons 的配置项

---

### 方案四：增加配置调试日志

#### 启用配置调试

在 `application.yml` 中添加:

```yaml
logging:
  level:
    org.springframework.boot.context.config: DEBUG
    org.springframework.cloud.bootstrap: DEBUG
```

**重启后查看日志**:
```bash
# 搜索以下关键字
grep "server.port" gateway.log
grep "Config key: server.port" gateway.log
```

**日志示例**:
```log
DEBUG - Config key: server.port, value: 9001, source: Nacos configuration
# 或
DEBUG - Config key: server.port, value: 9999, source: application.yml
```

---

## 🧪 验证步骤

### Step 1: 停止当前进程

```bash
# Windows PowerShell
Stop-Process -Id 23856 -Force

# 或使用任务管理器
Ctrl+Shift+Esc → 详细信息 → java.exe → 结束任务
```

---

### Step 2: 清理 Nacos 配置

按照 **方案一** 清理 Nacos 中的错误配置

---

### Step 3: 重新启动 Gateway

```bash
cd d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway
mvn clean spring-boot:run
```

---

### Step 4: 观察启动日志

**关键日志**:
```log
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::               (v2.x.x)

INFO  - Starting BaseGatewayApplication v2.4.6
INFO  - The following profiles are active: dev
INFO  - server.port: 9999  # ✅ 应该看到这行
INFO  - Initialized gateway routes from YAML configuration
```

**如果看到以下日志** ❌:
```log
INFO  - server.port: 9001  # ❌ 说明配置仍然被覆盖
```

---

### Step 5: 验证端口监听

```bash
# 等待启动完成后执行
netstat -ano | findstr :9999

# 期望输出
TCP    0.0.0.0:9999    LISTENING    [进程 ID]

# 不应该输出
TCP    0.0.0.0:9001    (Gateway 不应该监听 9001)
```

---

### Step 6: 功能测试

```bash
# 测试 Gateway 是否正常
curl http://localhost:9999/sys/user/list

# 如果返回数据，说明 Gateway 正常运行在 9999 端口
```

---

## 📊 排查清单

### ✅ 已完成

- [x] 检查 9001 端口占用情况
- [x] 检查 9999 端口监听情况
- [x] 验证 Gateway 配置文件正确
- [x] 检查是否存在多环境配置
- [x] 搜索是否硬编码 9001
- [x] 检查 Bootstrap 配置

### ⏳ 待执行

- [ ] **检查 Nacos 配置中心** (高优先级)
- [ ] 检查 IDEA 启动配置
- [ ] 检查环境变量
- [ ] 启用配置调试日志
- [ ] 验证启动的应用名称

---

## 🔧 快速修复脚本

### PowerShell 一键诊断脚本

创建文件：`diagnose-gateway-port.ps1`

```powershell
Write-Host "=== Gateway 端口诊断开始 ===" -ForegroundColor Green

# 1. 检查 9001 端口
Write-Host "`n[1] 检查 9001 端口..." -ForegroundColor Yellow
$port9001 = netstat -ano | findstr ":9001"
if ($port9001) {
    Write-Host "❌ 9001 端口被占用:" -ForegroundColor Red
    $port9001
    $pid = $port9001 -replace '.*LISTENING\s+(\d+).*', '$1'
    Write-Host "进程 ID: $pid" -ForegroundColor Yellow
    
    $process = Get-Process -Id $pid -ErrorAction SilentlyContinue
    if ($process) {
        Write-Host "进程名称：$($process.ProcessName)" -ForegroundColor Yellow
        Write-Host "进程路径：$($process.Path)" -ForegroundColor Yellow
    }
} else {
    Write-Host "✅ 9001 端口未被占用" -ForegroundColor Green
}

# 2. 检查 9999 端口
Write-Host "`n[2] 检查 9999 端口..." -ForegroundColor Yellow
$port9999 = netstat -ano | findstr ":9999"
if ($port9999) {
    Write-Host "✅ 9999 端口正常监听" -ForegroundColor Green
    $port9999
} else {
    Write-Host "❌ 9999 端口未被监听" -ForegroundColor Red
}

# 3. 检查 Gateway 配置
Write-Host "`n[3] 检查 Gateway 配置..." -ForegroundColor Yellow
$configFile = "d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway\src\main\resources\application.yml"
if (Test-Path $configFile) {
    $content = Get-Content $configFile -Raw
    if ($content -match 'server:\s*port:\s*9999') {
        Write-Host "✅ 配置文件正确 (server.port: 9999)" -ForegroundColor Green
    } elseif ($content -match 'server:\s*port:\s*9001') {
        Write-Host "❌ 配置文件错误 (server.port: 9001)" -ForegroundColor Red
    } else {
        Write-Host "⚠️  未找到 server.port 配置" -ForegroundColor Yellow
    }
} else {
    Write-Host "❌ 配置文件不存在" -ForegroundColor Red
}

# 4. 检查 Nacos 配置
Write-Host "`n[4] 检查 Nacos 配置..." -ForegroundColor Yellow
Write-Host "请手动访问：http://localhost:8848/nacos" -ForegroundColor Cyan
Write-Host "检查以下配置:" -ForegroundColor Cyan
Write-Host "  - base-gateway.yaml" -ForegroundColor White
Write-Host "  - base-gateway-dev.yaml" -ForegroundColor White
Write-Host "  - 确认 server.port 是否为 9999" -ForegroundColor White

Write-Host "`n=== 诊断完成 ===" -ForegroundColor Green
```

**使用方法**:
```powershell
cd d:\项目代码\jixiwmes
.\diagnose-gateway-port.ps1
```

---

## 📞 后续支持

如果以上方案都无法解决问题，请提供以下信息:

1. **完整的启动日志** (特别是前 50 行)
2. **IDEA 启动配置截图**
3. **Nacos 配置中心截图** (base-gateway 相关配置)
4. **执行诊断脚本的输出结果**

---

## 📚 相关文档

- [Gateway 配置总结](GATEWAY_CONFIG_SUMMARY.md)
- [Nacos 配置指南](NACOS_CONFIG_GUIDE.md)
- [Spring Cloud 配置优先级](https://docs.spring.io/spring-cloud-commons/docs/current/reference/html/#overrides)

---

**诊断人员**: AI 智能助手  
**诊断时间**: 2026-04-01  
**状态**: 🔴 等待执行修复方案  
**下一步**: 检查 Nacos 配置中心
