# MES 系统自动化测试使用指南

**版本**: v1.0  
**更新日期**: 2026-03-29  
**后端地址**: http://127.0.0.1:9002  
**测试账号**: admin / 2023Ruibo

---

## 📋 目录

1. [快速开始](#快速开始)
2. [安装依赖](#安装依赖)
3. [运行测试](#运行测试)
4. [查看报告](#查看报告)
5. [问题诊断](#问题诊断)
6. [常见错误修复](#常见错误修复)

---

## 🚀 快速开始

### 一键安装和测试

```bash
cd d:\项目代码\jixiwmes\rbWeb

# Step 1: 安装依赖
setup-tests.bat

# Step 2: 运行自动化测试
node tests/auto-login-test.js

# Step 3: 诊断问题
node tests/diagnose-and-fix.js
```

---

## 📦 安装依赖

### 方式 A: 使用批处理文件（推荐）

双击运行：
```
setup-tests.bat
```

### 方式 B: 手动安装

```bash
cd d:\项目代码\jixiwmes\rbWeb

# 安装 Puppeteer（用于浏览器自动化）
npm install --save-dev puppeteer

# 安装 Jest（用于测试框架）
npm install --save-dev jest
```

**注意**: 
- Puppeteer 会下载 Chromium（约 170MB），请耐心等待
- 如果下载失败，可以配置淘宝镜像：
  ```bash
  npm config set puppeteer_download_host=https://npm.taobao.org/mirrors
  ```

---

## 🧪 运行测试

### 完整测试流程

```bash
# 确保后端已启动（端口 9002）
# 等待至少 65 秒直到 PDA 加载完成

# 运行自动化登录测试
node tests/auto-login-test.js
```

### 测试覆盖场景

✅ **访问登录页面**
- URL: http://localhost:3000/login
- 检查页面是否正常加载

✅ **输入账号密码**
- 用户名：admin
- 密码：2023Ruibo
- 模拟人工输入延迟

✅ **提交登录表单**
- 点击登录按钮
- 监听网络请求
- 捕获所有 HTTP 请求和响应

✅ **验证登录结果**
- 检查是否跳转到首页
- 获取用户信息
- 截图保存

✅ **登录状态持久化**
- 刷新页面
- 验证是否保持登录状态

✅ **错误检测**
- CORS 跨域错误
- 网络连接错误
- JavaScript 运行时错误
- 组件渲染错误

---

## 📊 查看报告

测试完成后会在 `tests/` 目录生成以下文件：

### 1. test-report.md（Markdown 格式报告）

包含：
- 测试基本信息（时间、持续时间、结果）
- 详细的测试步骤
- 网络请求统计
- 错误信息列表
- 诊断与修复建议
- 截图文件路径

**查看方式**:
```bash
# Windows
start tests/test-report.md

# 或使用文本编辑器打开
notepad tests/test-report.md
```

### 2. test-report.json（JSON 格式报告）

包含完整的测试数据，可用于程序分析：

```json
{
  "startTime": "2026-03-29T...",
  "steps": [...],
  "errors": [...],
  "requests": [...],
  "success": true
}
```

### 3. 截图文件

- `01-login-page.png` - 登录页面截图
- `02-login-success.png` - 登录成功截图（或失败截图）

**查看方式**:
```bash
# Windows 照片查看器
start tests/02-login-success.png
```

---

## 🔍 问题诊断

### 运行诊断工具

```bash
node tests/diagnose-and-fix.js
```

诊断内容：

1. **检查测试报告**
   - 分析最近的测试结果
   - 识别错误类型
   - 提供针对性建议

2. **检查配置文件**
   - `.env.development` 后端地址配置
   - `vue.config.js` 代理配置
   - `request.js` API 请求配置

3. **扫描常见错误**
   - vue-qr 组件空值问题
   - CORS 配置冲突
   - 网络连通性问题

4. **生成修复建议**
   - 按严重程度分级（HIGH/MEDIUM/LOW）
   - 提供详细修复步骤
   - 包含示例代码

---

## 🛠️ 常见错误修复

### 错误 1: CORS 跨域问题

**症状**:
```
Access to XMLHttpRequest blocked by CORS policy
Access-Control-Allow-Origin header contains multiple values
```

**原因**: 后端配置了多个 CORS 过滤器

**修复方法**:

#### 方法 A: 手动修复（推荐）

1. 找到后端项目中的 CORS 配置类
2. 只保留一处配置（删除重复的 Filter）
3. 重启后端服务

**正确的配置示例**:
```java
// 推荐方式：WebMvcConfigurer
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
            .allowedOrigins("http://localhost:3000")
            .allowCredentials(true)
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
    }
}
```

**错误的配置**（重复）:
```java
// ❌ 不要同时使用这种方式
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorsFilter implements Filter {
    // ...
}
```

#### 方法 B: 自动修复（待实现）

```bash
# 未来版本将支持
node tests/auto-fix-cors.js
```

---

### 错误 2: 网络连接失败

**症状**:
```
Network Error
GET http://127.0.0.1:9002/... net::ERR_FAILED
```

**原因**: 后端服务未启动或未完全就绪

**修复方法**:

#### Step 1: 检查后端是否启动

在 IDEA 中观察日志，应该看到：
```log
✅ Started BaseSystemCloudApplication in X.XXX seconds
✅ Tomcat started on port(s): 9002 (http)
⏰ (等待 65 秒后)
✅ === PDA 任务配置加载成功！===
```

#### Step 2: 验证 Swagger UI

访问：`http://localhost:9002/doc.html`
- 用户名：base
- 密码：base1314

如果能正常访问，说明后端已启动。

#### Step 3: 检查端口占用

```bash
# Windows
netstat -ano | findstr :9002

# 如果被其他进程占用，需要停止该进程或修改配置
```

#### Step 4: 等待 PDA 加载完成

**重要**: 必须等待至少 65 秒，直到看到：
```
=== PDA 任务配置加载成功！===
```

---

### 错误 3: QR 码组件空值错误

**症状**:
```
TypeError: Cannot read properties of null (reading 'length')
at vue-qr.js:1:2343
```

**原因**: `vue-qr` 组件的 `text` 属性传入了 `null`

**修复方法**:

#### Step 1: 编辑 Login.vue

文件路径：`src/views/user/Login.vue`

#### Step 2: 修改 vue-qr 组件

**修改前**:
```vue
<template>
  <div class="login-qrcode">
    <vue-qr :text="qrcodeText" :size="200" />
  </div>
</template>

<script>
export default {
  data() {
    return {
      qrcodeText: null
    }
  }
}
</script>
```

**修改后**:
```vue
<template>
  <div class="login-qrcode">
    <!-- 添加条件判断 -->
    <vue-qr 
      v-if="qrcodeText"
      :text="qrcodeText" 
      :size="200"
    />
    <!-- 加载中提示 -->
    <div v-else class="qrcode-loading">
      加载中...
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      qrcodeText: null  // 初始值为 null
    }
  },
  mounted() {
    // 异步获取 QR 码文本
    this.loadQrcode()
  },
  methods: {
    async loadQrcode() {
      try {
        const response = await this.$axios.get('/sys/qrcode/generator')
        this.qrcodeText = response.data.result
      } catch (error) {
        console.error('获取 QR 码失败:', error)
      }
    }
  }
}
</script>

<style scoped>
.qrcode-loading {
  text-align: center;
  color: #999;
  padding: 20px;
}
</style>
```

#### Step 3: 重启前端

```bash
# 清理缓存
npm run clean

# 重新启动
npm run serve
```

---

## 📈 测试报告示例

### 成功的测试报告

```markdown
# MES 系统自动化登录测试报告

## 基本信息
- **测试时间**: 2026-03-29T12:00:00.000Z
- **结束时间**: 2026-03-29T12:01:30.000Z
- **持续时间**: 90.00 秒
- **测试结果**: ✅ 通过

## 测试步骤
1. [INFO] MES 系统自动化登录测试开始
2. [SUCCESS] 后端服务运行正常 ✓
3. [INFO] Step 1: 启动 Puppeteer 浏览器...
4. [SUCCESS] 登录页面加载成功 ✓
5. [SUCCESS] 用户名输入完成 ✓
6. [SUCCESS] 密码输入完成 ✓
7. [SUCCESS] 登录请求已提交 ✓
8. [SUCCESS] 登录成功！已跳转到首页 ✓
9. [SUCCESS] 已保存登录成功截图
10. [SUCCESS] 登录状态持久化正常 ✓

## 网络请求统计
- **总请求数**: 15
- **后端请求数**: 12

## 错误信息
无错误

## 诊断与建议
测试通过，无需修复。
```

### 失败的测试报告

```markdown
# MES 系统自动化登录测试报告

## 基本信息
- **测试时间**: 2026-03-29T12:00:00.000Z
- **结束时间**: 2026-03-29T12:00:30.000Z
- **持续时间**: 30.00 秒
- **测试结果**: ❌ 失败

## 测试步骤
1. [INFO] MES 系统自动化登录测试开始
2. [ERROR] 后端服务未运行！请确保 http://127.0.0.1:9002 可访问

## 错误信息
- **[HTTP_ERROR]** 后端服务检查失败：connect ECONNREFUSED 127.0.0.1:9002

## 诊断与建议
### 网络连接问题
- **问题**: 无法连接到后端服务
- **解决方案**:
  1. 确认后端服务已启动（端口 9002）
  2. 等待至少 65 秒（PDA 加载时间）
  3. 检查防火墙设置
```

---

## 🎯 最佳实践

### 1. 测试环境准备

**启动顺序**:
```
1. SQL Server
2. Redis
3. RabbitMQ
4. Nacos
5. BaseSystemCloudApplication (等待 65 秒)
6. 前端项目 (npm run serve)
```

### 2. 定期执行测试

建议每天首次启动时执行：
```bash
# 早晨第一次启动
node tests/auto-login-test.js

# 查看报告确认一切正常
start tests/test-report.md
```

### 3. 问题排查流程

```bash
# Step 1: 运行测试
node tests/auto-login-test.js

# Step 2: 查看报告
start tests/test-report.md

# Step 3: 运行诊断
node tests/diagnose-and-fix.js

# Step 4: 根据建议修复

# Step 5: 重新测试验证
node tests/auto-login-test.js
```

---

## 📞 技术支持

### 相关文档

- [AUTO_TEST_AND_FIX.md](./AUTO_TEST_AND_FIX.md) - 自动化测试完整方案
- [FRONTEND_STARTUP_ERROR_FIX.md](./FRONTEND_STARTUP_ERROR_FIX.md) - 前端启动错误修复
- [STARTUP_SUMMARY.md](./STARTUP_SUMMARY.md) - 启动问题总结

### 常见问题

**Q: Puppeteer 下载失败怎么办？**

A: 配置淘宝镜像：
```bash
npm config set puppeteer_download_host=https://npm.taobao.org/mirrors
```

**Q: 测试一直失败怎么办？**

A: 
1. 确认后端已完全启动（等待 65 秒）
2. 检查 `.env.development` 配置
3. 清理浏览器缓存
4. 重启前端项目

**Q: 如何自定义测试用例？**

A: 编辑 `tests/auto-login-test.js`，参考现有代码结构添加新的测试步骤。

---

*文档版本：v1.0*  
*最后更新：2026-03-29*  
*维护者：MES 开发团队*
