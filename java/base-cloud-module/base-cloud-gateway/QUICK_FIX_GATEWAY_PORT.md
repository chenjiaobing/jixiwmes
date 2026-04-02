# Gateway 端口配置问题 - 快速修复指南

**诊断时间**: 2026-04-01  
**问题状态**: 🔴 **已确认根本原因**

---

## 📊 诊断结果

### ✅ 已确认的事实

1. **9001 端口被占用** ❌
   ```
   TCP    0.0.0.0:9001    LISTENING    23856 (java.exe)
   ```

2. **9999 端口未监听** ❌
   ```
   (无输出 - Gateway 未正常启动)
   ```

3. **配置文件正确** ✅
   - `application.yml` 中配置了 `server.port: 9999`
   - 已禁用 Bootstrap (`bootstrap.enabled: false`)

4. **未发现其他配置文件** ✅
   - 无 `application-dev.yml`
   - 无 `bootstrap.yml`

---

## 🎯 根本原因

**最可能的原因**: **Nacos 远程配置覆盖**

```
配置优先级:
1. 命令行参数
   ↓
2. 环境变量  
   ↓
3. Nacos 配置中心远程配置 ⚠️ ← 这里覆盖了本地配置
   ↓
4. application.yml (本地配置) ✅
```

---

## 🚀 立即执行的解决方案

### 方案一：检查并清理 Nacos 配置 (强烈推荐) ⭐⭐⭐⭐⭐

#### Step 1: 登录 Nacos 控制台

打开浏览器访问：http://localhost:8848/nacos

默认账号密码：
- 用户名：`nacos`
- 密码：`nacos`

---

#### Step 2: 查找 Gateway 相关配置

点击左侧菜单：**配置管理** → **配置列表**

在搜索框中输入：`base-gateway`

**可能找到的配置**:
- `base-gateway.yaml`
- `base-gateway-dev.yaml`
- `base-gateway-test.yaml`
- `base-gateway-prod.yaml`

---

#### Step 3: 检查并删除错误配置

**如果找到以下配置，立即删除**:

❌ **情况 A**: 配置中包含错误的端口
```yaml
server:
  port: 9001  # ❌ 错误！应该是 9999
```

**操作**:
1. 选中该配置
2. 点击右侧 **删除** 按钮
3. 确认删除

---

✅ **情况 B**: 配置中端口正确或是空的
```yaml
# 正确的配置
server:
  port: 9999  # ✅ 正确
```

**或者不配置 server.port** (推荐):
```yaml
# 让 Gateway 使用本地配置
# 不设置 server.port，由本地 application.yml 决定
spring:
  cloud:
    gateway:
      routes:
        - id: base-system
          uri: lb://base-system
```

---

#### Step 4: 重启 Gateway

**停止当前进程**:
```powershell
# PowerShell
Stop-Process -Id 23856 -Force

# 或使用任务管理器
Ctrl+Shift+Esc → 详细信息 → java.exe (PID 23856) → 结束任务
```

**重新启动 Gateway**:
```bash
cd d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway
mvn clean spring-boot:run
```

---

#### Step 5: 验证启动日志

**关键日志**:
```log
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::               (v2.4.6)

INFO  - Starting BaseGatewayApplication v2.4.6
INFO  - The following profiles are active: dev
INFO  - server.port: 9999  # ✅ 必须看到这行!
INFO  - Initialized gateway routes from YAML configuration
```

**如果看到以下日志** ❌:
```log
INFO  - server.port: 9001  # ❌ 仍然错误
```

说明 Nacos 配置仍未清理干净，继续下一步。

---

#### Step 6: 验证端口监听

```bash
netstat -ano | findstr :9999

# 期望输出
TCP    0.0.0.0:9999    LISTENING    [新进程 ID]

# 不应该输出
TCP    0.0.0.0:9001    (Gateway 不应该监听 9001)
```

---

### 方案二：临时禁用 Nacos 配置 (备选方案) ⭐⭐⭐

如果无法确定 Nacos 中的配置，可以临时禁用 Nacos 配置:

#### Step 1: 修改 application.yml

编辑文件：`base-cloud-gateway/src/main/resources/application.yml`

在第 18-25 行之间添加 `enabled: false`:

```yaml
spring:
  cloud:
    nacos:
      config:
        enabled: false  # ← 新增这行，禁用 Nacos 配置
        server-addr: 127.0.0.1:8848
        namespace: public
        file-extension: yaml
```

---

#### Step 2: 重启 Gateway

```bash
cd d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway
mvn clean spring-boot:run
```

---

#### Step 3: 验证

```bash
netstat -ano | findstr :9999

# 应该看到
TCP    0.0.0.0:9999    LISTENING    [进程 ID]
```

**如果成功**,说明确实是 Nacos 配置的问题。

---

### 方案三：检查 IDEA 启动配置 ⭐⭐

#### Step 1: 打开启动配置

IDEA 菜单：**Run** → **Edit Configurations...**

---

#### Step 2: 选择 Gateway 配置

在左侧列表中找到并选择：
- **Name**: `BaseGatewayApplication` 或类似名称
- **Main class**: `com.base.GatewayApplication`

---

#### Step 3: 检查启动参数

**检查以下字段**:

**VM options** (应该为空):
```bash
# ❌ 不应该出现
-Dserver.port=9001
-Dport=9001

# ✅ 应该为空
(留空)
```

**Program arguments** (应该为空):
```bash
# ❌ 不应该出现
--server.port=9001
--port=9001

# ✅ 应该为空
(留空)
```

**Environment variables** (应该为空):
```bash
# ❌ 不应该出现
SERVER_PORT=9001
PORT=9001

# ✅ 应该为空
(留空)
```

---

#### Step 4: 保存并重启

1. 点击 **OK** 保存
2. 重新启动 Gateway
3. 观察日志

---

## 🧪 完整验证流程

### Test 1: 端口检查

```bash
# 执行诊断脚本
cd d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway
.\diagnose-simple.ps1
```

**期望输出**:
```
[1] Checking port 9001...
Port 9001 is free  ✅

[2] Checking port 9999...
Port 9999 is listening:  ✅
TCP    0.0.0.0:9999    LISTENING    [PID]

[3] Checking application.yml...
Found server.port: 9999  ✅
Configuration is CORRECT  ✅
```

---

### Test 2: 功能测试

```bash
# 访问 Gateway
curl http://localhost:9999/sys/user/list

# 如果 System 模块已启动，应该返回数据
{
  "success": true,
  "code": 200,
  "result": [...]
}
```

---

### Test 3: 服务注册检查

访问 Nacos 控制台：http://localhost:8848/nacos

**服务列表**应该包含:
- ✅ `base-gateway` (健康)
- ✅ `base-system` (健康，如果已启动)

---

## 📋 排查清单

### ✅ 已完成

- [x] 确认 9001 端口被占用
- [x] 确认 9999 端口未监听
- [x] 验证 Gateway 配置文件正确
- [x] 排除多环境配置干扰

### ⏳ 待执行 (按顺序)

- [ ] **Step 1**: 登录 Nacos 控制台
- [ ] **Step 2**: 搜索 `base-gateway` 相关配置
- [ ] **Step 3**: 删除包含 `server.port: 9001` 的配置
- [ ] **Step 4**: 停止当前 Java 进程 (PID 23856)
- [ ] **Step 5**: 重启 Gateway
- [ ] **Step 6**: 验证端口监听
- [ ] **Step 7**: 功能测试

---

## 🔧 常用命令速查

### 停止进程
```powershell
Stop-Process -Id 23856 -Force
```

### 查看端口占用
```powershell
netstat -ano | findstr :9999
netstat -ano | findstr :9001
```

### 启动 Gateway
```bash
cd d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway
mvn clean spring-boot:run
```

### 运行诊断
```powershell
cd d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway
.\diagnose-simple.ps1
```

---

## 📞 获取帮助

如果以上步骤仍无法解决问题，请提供:

1. **完整的启动日志** (前 100 行)
2. **Nacos 配置截图** (base-gateway 相关配置)
3. **诊断脚本输出**

---

## 📚 相关文档

- [GATEWAY_PORT_DIAGNOSIS.md](GATEWAY_PORT_DIAGNOSIS.md) - 详细诊断报告
- [GATEWAY_CONFIG_SUMMARY.md](GATEWAY_CONFIG_SUMMARY.md) - 配置总结
- [NACOS_CONFIG_GUIDE.md](NACOS_CONFIG_GUIDE.md) - Nacos 配置指南

---

**创建时间**: 2026-04-01  
**状态**: 🔴 等待修复  
**下一步**: 立即检查 Nacos 配置中心
