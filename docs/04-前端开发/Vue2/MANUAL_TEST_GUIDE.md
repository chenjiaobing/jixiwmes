# MES 系统手动测试与诊断指南

**日期**: 2026-03-29  
**状态**: ⚠️ **Node.js v14 兼容性限制**  
**后端地址**: http://127.0.0.1:9002  
**测试账号**: admin / 2023Ruibo

---

## ⚠️ 重要说明

由于项目使用 **Node.js v14.21.3**，而最新版的 Puppeteer 需要 Node.js v18+，因此自动化测试脚本无法直接运行。

**解决方案**:
1. ✅ **手动测试**（立即可用）- 下方详细步骤
2. ⏳ **升级 Node.js**（推荐）- 升级到 v18+
3. ⏳ **使用旧版 Puppeteer** - 安装 puppeteer@5.x

---

## 📋 方案 A: 立即执行手动测试

### Step 1: 确认后端服务状态

#### 方法 1: 访问 Swagger UI

打开浏览器访问：
```
http://localhost:9002/base-system/doc.html
```

**登录信息**:
- 用户名：`base`
- 密码：`base1314`

**预期结果**:
- ✅ 能正常打开页面 → 后端已启动
- ❌ 无法访问 → 后端未启动或有问题

#### 方法 2: 查看 IDEA 日志

在 IDEA 控制台查找：
```log
✅ Started BaseSystemCloudApplication in X.XXX seconds
✅ Tomcat started on port(s): 9002 (http)
⏰ (等待约 65 秒后)
✅ === PDA 任务配置加载成功！===
```

**关键**: 必须看到 `PDA 任务配置加载成功` 才表示完全启动！

---

### Step 2: 启动前端项目

在 rbWeb 目录下执行：

```bash
cd d:\项目代码\jixiwmes\rbWeb

# 清理缓存（可选）
npm run clean

# 启动开发服务器
npm run serve
```

**预期输出**:
```log
✅ Compiled successfully!
```

如果编译失败，参考 [FRONTEND_STARTUP_ERROR_FIX.md](./FRONTEND_STARTUP_ERROR_FIX.md)

---

### Step 3: 手动登录测试

#### 3.1 访问登录页面

打开浏览器访问：
```
http://localhost:3000/login?redirect=%2F
```

**检查页面**:
- ✅ 页面正常显示
- ✅ 有用户名输入框
- ✅ 有密码输入框
- ✅ 有登录按钮

#### 3.2 打开开发者工具

按 **F12** 打开 Chrome DevTools

**切换到 Console 标签**，准备查看错误信息

#### 3.3 输入登录信息

- 用户名：`admin`
- 密码：`2023Ruibo`

#### 3.4 点击登录按钮

观察以下内容：

**Network 标签**（切换到 Network 选项卡）:
- 应该看到发往后端 `http://127.0.0.1:9002` 的请求
- 检查请求状态码（应该是 200）

**Console 标签**:
- 不应该出现红色错误
- 如果出现 CORS 错误，参考下方修复方案

#### 3.5 验证登录结果

**成功标志**:
- ✅ 页面跳转到首页或 dashboard
- ✅ 右上角显示用户信息
- ✅ Console 无错误

**失败标志**:
- ❌ 仍停留在登录页
- ❌ 显示错误提示
- ❌ Console 有红色错误

---

### Step 4: 记录和诊断问题

#### 常见问题 1: CORS 跨域错误

**症状**:
```
Access to XMLHttpRequest blocked by CORS policy
Access-Control-Allow-Origin header contains multiple values
```

**原因**: 后端配置了多个 CORS 过滤器

**临时解决**: 
1. 清除浏览器缓存（Ctrl+Shift+Delete）
2. 重启浏览器

**永久修复**: 
1. 找到后端项目中的 `CorsConfig.java` 或 `CorsFilter.java`
2. 只保留一处 CORS 配置
3. 重启后端

**详细代码**: 参考 [FRONTEND_STARTUP_ERROR_FIX.md](./FRONTEND_STARTUP_ERROR_FIX.md#方案 B)

---

#### 常见问题 2: 网络连接失败

**症状**:
```
Network Error
GET http://127.0.0.1:9002/... net::ERR_FAILED
```

**原因**: 后端未启动或未完全就绪

**解决**:
1. 确认 IDEA 中后端已启动
2. **等待至少 65 秒**（看到 PDA 加载成功日志）
3. 访问 Swagger 验证：`http://localhost:9002/doc.html`

---

#### 常见问题 3: QR 码组件错误

**症状**:
```
TypeError: Cannot read properties of null (reading 'length')
at vue-qr.js:1:2343
```

**原因**: vue-qr 组件接收到 null 值

**临时解决**: 忽略此错误（不影响登录功能）

**永久修复**: 修改 `src/views/user/Login.vue`，给 vue-qr 添加 `v-if` 条件

---

### Step 5: 填写测试记录

创建文件 `manual-test-record.md`:

```markdown
# 手动测试记录

**测试时间**: 2026-03-29 HH:MM
**测试人员**: [您的名字]
**后端地址**: http://127.0.0.1:9002
**测试账号**: admin / 2023Ruibo

## 测试结果

### 后端服务
- [ ] Swagger UI 可访问
- [ ] 端口 9002 正常
- [ ] PDA 加载完成（等待 65 秒）

### 前端启动
- [ ] 编译成功
- [ ] 无错误提示
- [ ] 访问 localhost:3000 正常

### 登录测试
- [ ] 登录页面正常
- [ ] 输入用户名成功
- [ ] 输入密码成功
- [ ] 点击登录按钮
- [ ] 页面跳转成功
- [ ] 登录到首页

### 浏览器控制台
- [ ] 无 CORS 错误
- [ ] 无 Network Error
- [ ] 无其他红色错误

### 发现的问题
[在此记录所有发现的错误和问题]

### 截图
[粘贴关键截图]
```

---

## 🔧 方案 B: 升级 Node.js（推荐）

### Step 1: 下载 Node.js v18+

访问官网：https://nodejs.org/

选择 **LTS 版本**（当前是 v18.x 或 v20.x）

### Step 2: 安装新版本

运行下载的安装程序，按提示安装

### Step 3: 验证版本

```bash
node --version
# 应该显示 v18.x.x 或更高
```

### Step 4: 重新安装依赖

```bash
cd d:\项目代码\jixiwmes\rbWeb

# 删除旧的 node_modules
rmdir /s /q node_modules

# 删除 package-lock.json
del package-lock.json

# 重新安装
npm install

# 安装 Puppeteer（现在可以正常使用最新版）
npm install --save-dev puppeteer
```

### Step 5: 运行自动化测试

```bash
node tests/simple-login-test.js
```

---

## 🔧 方案 C: 使用旧版 Puppeteer

如果不想升级 Node.js，可以使用兼容 v14 的旧版 Puppeteer：

```bash
cd d:\项目代码\jixiwmes\rbWeb

# 卸载当前版本
npm uninstall puppeteer

# 安装旧版（兼容 Node.js 14）
npm install --save-dev puppeteer@5.5.0
```

然后修改 `tests/simple-login-test.js` 中的 API 调用（旧版 API 略有不同）。

---

## 📊 快速检查清单

### 启动前检查

- [ ] SQL Server 已启动
- [ ] Redis 已启动
- [ ] RabbitMQ 已启动
- [ ] Nacos 已启动
- [ ] IDEA 中启动了 BaseSystemCloudApplication
- [ ] 等待了至少 65 秒

### 后端验证

- [ ] 访问 `http://localhost:9002/doc.html` 成功
- [ ] 用户名：base，密码：base1314 能登录
- [ ] 能看到所有微服务列表

### 前端验证

- [ ] 运行 `npm run serve` 成功
- [ ] 显示 "Compiled successfully"
- [ ] 访问 `http://localhost:3000` 正常

### 登录测试

- [ ] 输入 admin / 2023Ruibo
- [ ] 点击登录
- [ ] 页面跳转到首页
- [ ] F12 控制台无红色错误

---

## 📝 手动测试报告模板

```markdown
# MES 系统手动测试报告

**测试日期**: 2026-03-29
**测试类型**: 登录功能测试
**测试环境**: Windows + Chrome

## 测试步骤与结果

### 1. 后端服务检查
- 访问时间：http://localhost:9002/doc.html
- 结果：✅ 成功 / ❌ 失败
- 备注：_________________

### 2. 前端启动
- 启动命令：npm run serve
- 编译结果：✅ 成功 / ❌ 失败
- 错误信息：_________________

### 3. 登录页面访问
- 访问时间：http://localhost:3000/login
- 页面加载：✅ 正常 / ❌ 异常
- 表单元素：✅ 完整 / ❌ 缺失

### 4. 登录操作
- 用户名：admin ✅
- 密码：2023Ruibo ✅
- 提交登录：✅ 成功 / ❌ 失败
- 页面跳转：✅ 成功 / ❌ 失败

### 5. 控制台检查
- CORS 错误：✅ 无 / ❌ 有
- Network Error: ✅ 无 / ❌ 有
- 其他错误：✅ 无 / ❌ 有

## 问题汇总

1. [问题描述]
   - 严重程度：高/中/低
   - 解决方案：___________

2. [问题描述]
   - 严重程度：高/中/低
   - 解决方案：___________

## 结论

测试通过：✅ 是 / ❌ 否

下一步行动：
_________________________
```

---

## 💡 提示

### 提高测试效率的技巧

1. **使用浏览器无痕模式**
   - 避免缓存干扰
   - Ctrl+Shift+N 打开无痕窗口

2. **保存常用 URL 为书签**
   - Swagger: http://localhost:9002/doc.html
   - 登录页：http://localhost:3000/login

3. **使用 Console 过滤器**
   - 在 Console 中输入 "Errors only" 只看错误

4. **截图工具**
   - Windows: Win+Shift+S
   - Chrome: F12 → Ctrl+Shift+P → 输入 "screenshot"

---

## 📞 获取帮助

### 相关文档

- [FRONTEND_STARTUP_ERROR_FIX.md](./FRONTEND_STARTUP_ERROR_FIX.md) - 前端启动错误修复
- [AUTO_TEST_AND_FIX.md](./AUTO_TEST_AND_FIX.md) - 自动化测试方案
- [STARTUP_SUMMARY.md](./STARTUP_SUMMARY.md) - 启动问题总结

### 诊断工具

虽然 Puppeteer 无法运行，但可以运行诊断工具：

```bash
# 诊断配置文件
node tests/diagnose-and-fix.js
```

这个脚本会：
- 检查 `.env.development` 配置
- 扫描常见错误模式
- 提供修复建议

---

*文档版本：v1.0-MANUAL-TEST*  
*创建日期：2026-03-29*  
*适用环境：Node.js v14*

**✅ 请按照上述步骤执行手动测试并记录结果！**
