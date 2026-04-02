# MES 系统启动问题修复总结

**诊断时间**: 2026-03-29  
**状态**: ⚠️ **后端服务未运行**

---

## 🔍 诊断结果

执行 PowerShell 脚本 `diagnose.ps1` 检测发现：

```
[ERROR] Cannot connect to backend (127.0.0.1:9002)
```

**根本原因**: 后端服务 `BaseSystemCloudApplication` 未启动或未完全就绪

---

## ✅ 解决步骤

### Step 1: 启动后端服务（必须）⭐⭐⭐

#### 在 IDEA 中操作：

1. **找到启动类**:
   ```
   java\base-boot-module-system\src\main\java\com\base\BaseSystemCloudApplication.java
   ```

2. **右键 → Run 'BaseSystemCloudApplication'**

3. **等待完全启动**（关键！）:
   - 观察控制台日志
   - **必须等待至少 65 秒**
   - 直到看到以下日志：
   
   ```log
   ✅ Started BaseSystemCloudApplication in X.XXX seconds
   ✅ Tomcat started on port(s): 9002 (http)
   ⏰ (等待约 65 秒后)
   ✅ === PDA 加载任务已调度，将在 65 秒后执行 ===
   ✅ === PDA 任务配置加载成功！===
   ```

4. **验证启动成功**:
   - 访问 Swagger UI: `http://localhost:9002/doc.html`
   - 用户名：`base`
   - 密码：`base1314`
   - 如果能打开，说明后端已正常启动

---

### Step 2: 检查环境配置（已完成）✅

配置文件 `.env.development` 已确认正确：

```bash
NODE_ENV=development
VUE_APP_API_BASE_URL=http://127.0.0.1:9002  ← 正确
```

---

### Step 3: 启动前端服务

在 rbWeb 目录下执行：

```bash
cd d:\项目代码\jixiwmes\rbWeb

# 清理缓存（可选，如果遇到问题建议执行）
npm run clean

# 启动前端服务
npm run serve
```

**预期输出**:
```log
✅ Compiled successfully!
```

---

### Step 4: 登录测试

1. **打开浏览器访问**:
   ```
   http://localhost:3000/login?redirect=%2F
   ```

2. **输入登录信息**:
   - 用户名：`admin`
   - 密码：`2023Ruibo`

3. **点击登录**

4. **按 F12 打开开发者工具**，查看 Console：

**不应该出现**:
```
❌ Access to XMLHttpRequest blocked by CORS policy
❌ Network Error
❌ ERR_FAILED
```

**可能出现（正常）**:
```
ℹ️ API request successful
ℹ️ Data loaded successfully
```

---

## 📊 端口对照表

| 服务 | 端口 | 说明 | 状态 |
|------|------|------|------|
| **base-system** | 9002 | 主服务（MES+WMS） | ⚠️ 需启动 |
| **Gateway** | 9001 | 网关服务（可选） | ❌ 未使用 |
| **Nacos** | 8848 | 配置中心 | ⚠️ 需启动 |
| **Redis** | 6379 | 缓存 | ⚠️ 需启动 |
| **RabbitMQ** | 5672 | 消息队列 | ⚠️ 需启动 |
| **SQL Server** | 1433 | 数据库 | ⚠️ 需启动 |
| **前端** | 3000 | Vue 应用 | ⚠️ 需启动 |

---

## ⚠️ 常见问题及解决方案

### 问题 1: 后端启动失败

**症状**: IDEA 中启动报错

**解决方案**:
1. 检查端口 9002 是否被占用
   ```bash
   netstat -ano | findstr :9002
   ```
2. 检查数据库连接是否正常
3. 检查 Redis、RabbitMQ 是否启动

---

### 问题 2: 等待时间不够

**症状**: 前端报网络错误

**原因**: 后端还未完全启动（PDA 加载需要 65 秒）

**解决方案**:
- **必须等待 65 秒**，看到日志：
  ```log
  === PDA 任务配置加载成功！===
  ```

---

### 问题 3: CORS 跨域错误

**症状**:
```
Access-Control-Allow-Origin header contains multiple values
```

**解决方案**:
1. 检查后端 CORS 配置，只保留一处
2. 重启后端
3. 清理浏览器缓存

---

### 问题 4: QR 码组件错误

**症状**:
```
TypeError: Cannot read properties of null (reading 'length')
```

**解决方案**:
编辑 `src/views/user/Login.vue`，添加条件判断：

```vue
<vue-qr 
  v-if="qrcodeText"
  :text="qrcodeText" 
  :size="200"
/>
```

---

## 🚀 一键启动脚本（推荐）

创建 PowerShell 脚本：`start-all.ps1`

```powershell
Write-Host "Starting all services..." -ForegroundColor Green

# Step 1: Check if backend is running
Write-Host "`nChecking backend service..." -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "http://127.0.0.1:9002/base-system/actuator/health" -TimeoutSec 3 -UseBasicParsing -ErrorAction Stop
    Write-Host "[OK] Backend is already running" -ForegroundColor Green
} catch {
    Write-Host "[WARN] Backend not running, please start it in IDEA" -ForegroundColor Yellow
    Write-Host "Then wait for at least 65 seconds" -ForegroundColor Yellow
}

# Step 2: Start frontend
Write-Host "`nStarting frontend service..." -ForegroundColor Cyan
npm run serve

Write-Host "`n[SUCCESS] All services started!" -ForegroundColor Green
Write-Host "Visit: http://localhost:3000" -ForegroundColor Cyan
Write-Host "Login: admin / 2023Ruibo" -ForegroundColor Cyan
```

运行：
```bash
.\start-all.ps1
```

---

## 📝 完整启动流程

### 第一次启动（从零开始）

1. **启动基础设施**:
   - SQL Server
   - Redis
   - RabbitMQ
   - Nacos

2. **启动后端**:
   - 在 IDEA 中运行 `BaseSystemCloudApplication`
   - **等待 65 秒**，直到 PDA 加载完成

3. **验证后端**:
   - 访问 `http://localhost:9002/doc.html`
   - 确认能正常访问

4. **启动前端**:
   ```bash
   cd d:\项目代码\jixiwmes\rbWeb
   npm run serve
   ```

5. **登录测试**:
   - 访问 `http://localhost:3000`
   - 用户名：`admin`
   - 密码：`2023Ruibo`

---

### 日常启动（已经配置好）

1. **启动后端**（IDEA 中）
2. **等待 65 秒**
3. **启动前端**（命令行）
   ```bash
   npm run serve
   ```
4. **登录使用**

---

## 📋 检查清单

启动前请确认：

- [ ] SQL Server 已启动
- [ ] Redis 已启动
- [ ] RabbitMQ 已启动
- [ ] Nacos 已启动
- [ ] IDEA 中已启动 `BaseSystemCloudApplication`
- [ ] 等待了至少 65 秒
- [ ] 能访问 Swagger: `http://localhost:9002/doc.html`
- [ ] `.env.development` 配置正确
- [ ] 前端依赖已安装：`node_modules` 存在

---

## 💡 提示

### 加速启动的技巧

1. **禁用不需要的模块**（开发环境）:
   - 编辑 `application.yml`
   - 临时禁用 Quartz: `quartz.enabled: false`
   - 可以减少等待时间

2. **使用热重载**:
   - 前端修改后自动刷新
   - 后端使用 DevTools 实现热部署

3. **并行启动**:
   - 先启动后端
   - 等待期间准备前端环境
   - 后端完全启动后立即启动前端

---

## 📞 获取帮助

如果遇到问题：

1. **查看后端日志**（IDEA 控制台）
2. **查看前端日志**（浏览器 F12 → Console）
3. **查看诊断报告**:
   - `rbWeb\AUTO_TEST_AND_FIX.md` - 完整测试方案
   - `rbWeb\FRONTEND_STARTUP_ERROR_FIX.md` - 前端启动错误修复

---

*报告版本：v2.0-STARTUP-SUMMARY*  
*创建日期：2026-03-29*  
*状态：**需要先启动后端服务***

**⚠️ 请立即在 IDEA 中启动 BaseSystemCloudApplication，并等待 65 秒！**
