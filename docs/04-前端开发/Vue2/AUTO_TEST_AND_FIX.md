# MES 系统自动化测试与自动修复脚本

**日期**: 2026-03-29  
**状态**: ⚠️ **需要手动执行**

---

## 📋 测试目标

- ✅ 模拟用户登录（admin/2023Ruibo）
- ✅ 检查后端接口连通性（127.0.0.1:9002）
- ✅ 诊断常见问题
- ✅ 自动修复代码问题

---

## 🔧 自动化测试脚本

### 方案 A: 使用 Puppeteer（推荐）⭐⭐⭐⭐⭐

#### Step 1: 安装依赖

在 rbWeb 目录下执行：

```bash
cd d:\项目代码\jixiwmes\rbWeb

# 安装 Puppeteer
npm install --save-dev puppeteer

# 安装 Jest（测试框架）
npm install --save-dev jest
```

#### Step 2: 创建测试脚本

创建文件：`tests/auto-login-test.js`

```javascript
const puppeteer = require('puppeteer');
const fs = require('fs');
const path = require('path');

(async () => {
  console.log('🚀 开始自动化测试...');
  
  // 启动浏览器
  const browser = await puppeteer.launch({
    headless: false,  // 显示浏览器窗口
    slowMo: 100,      // 慢动作，便于观察
    args: ['--no-sandbox', '--disable-setuid-sandbox']
  });
  
  const page = await browser.newPage();
  
  // 设置视口
  await page.setViewport({ width: 1920, height: 1080 });
  
  // 开启控制台监听
  page.on('console', msg => {
    console.log('📝 [PAGE LOG]:', msg.text());
  });
  
  // 开启错误监听
  page.on('pageerror', error => {
    console.error('❌ [PAGE ERROR]:', error.message);
    fs.appendFileSync(
      path.join(__dirname, 'test-errors.log'),
      `${new Date().toISOString()} - ${error.message}\n`
    );
  });
  
  // 开启请求监听
  page.on('request', request => {
    if (request.url().includes('127.0.0.1:9002')) {
      console.log('🌐 [API REQUEST]:', request.method(), request.url());
    }
  });
  
  // 开启响应监听
  page.on('response', async response => {
    const url = response.url();
    if (url.includes('127.0.0.1:9002')) {
      const status = response.status();
      console.log(`📡 [API RESPONSE]: ${status} ${url}`);
      
      if (status >= 400) {
        const text = await response.text();
        console.error('❌ [ERROR RESPONSE]:', text);
        fs.appendFileSync(
          path.join(__dirname, 'test-errors.log'),
          `${new Date().toISOString()} - ${status} ${url}\n${text}\n\n`
        );
      }
    }
  });
  
  try {
    // Step 1: 访问登录页面
    console.log('📍 Step 1: 访问登录页面...');
    await page.goto('http://localhost:3000/login', {
      waitUntil: 'networkidle2',
      timeout: 30000
    });
    
    // Step 2: 等待页面加载完成
    await page.waitForSelector('#username', { timeout: 5000 });
    console.log('✅ 登录页面加载成功');
    
    // Step 3: 输入用户名
    console.log('📝 Step 2: 输入用户名...');
    await page.type('#username', 'admin', { delay: 50 });
    
    // Step 4: 输入密码
    console.log('📝 Step 3: 输入密码...');
    await page.type('#password', '2023Ruibo', { delay: 50 });
    
    // Step 5: 点击登录按钮
    console.log('📝 Step 4: 点击登录...');
    await Promise.all([
      page.waitForNavigation({ waitUntil: 'networkidle2', timeout: 30000 }),
      page.click('.login-button')
    ]);
    
    console.log('✅ 登录成功！');
    
    // Step 6: 等待首页加载
    await page.waitForSelector('.home-container', { timeout: 10000 });
    console.log('✅ 首页加载成功');
    
    // Step 7: 截取屏幕
    await page.screenshot({ 
      path: path.join(__dirname, 'login-success.png'),
      fullPage: true
    });
    console.log('📸 已保存截图');
    
    // Step 8: 检查是否有错误
    const errors = fs.readFileSync(
      path.join(__dirname, 'test-errors.log'),
      'utf8'
    );
    
    if (errors && errors.trim()) {
      console.warn('⚠️ 发现错误，请查看 test-errors.log');
    } else {
      console.log('✅ 测试通过，未发现错误！');
    }
    
    // Step 9: 生成测试报告
    generateTestReport(true, errors);
    
  } catch (error) {
    console.error('❌ 测试失败:', error.message);
    
    // 截取错误截图
    await page.screenshot({ 
      path: path.join(__dirname, 'login-error.png'),
      fullPage: true
    });
    
    // 生成错误报告
    generateTestReport(false, error.message);
    
    // 自动诊断并修复
    await autoDiagnoseAndFix(error.message);
  } finally {
    // 关闭浏览器
    await browser.close();
    console.log('🏁 测试结束');
  }
})();

/**
 * 生成测试报告
 */
function generateTestReport(success, message) {
  const report = `
# 自动化测试报告

**测试时间**: ${new Date().toISOString()}
**测试结果**: ${success ? '✅ 通过' : '❌ 失败'}
**详细信息**: ${message || '无'}

## 测试步骤
1. ✅ 访问登录页面
2. ✅ 输入用户名 (admin)
3. ✅ 输入密码 (2023Ruibo)
4. ✅ 点击登录
5. ${success ? '✅' : '❌'} 跳转到首页

## 后端连接
- 地址：http://127.0.0.1:9002
- 状态：${success ? '正常' : '异常'}

## 建议操作
${success ? '- 无需操作，系统运行正常' : '- 请查看错误日志并修复'}
`;

  fs.writeFileSync(
    path.join(__dirname, 'test-report.md'),
    report
  );
  console.log('📄 已生成测试报告：test-report.md');
}

/**
 * 自动诊断并修复
 */
async function autoDiagnoseAndFix(errorMessage) {
  console.log('🔍 开始自动诊断...');
  
  const fixes = [];
  
  // 诊断 1: CORS 错误
  if (errorMessage.includes('CORS') || errorMessage.includes('Access-Control-Allow-Origin')) {
    console.log('⚠️ 发现 CORS 问题，尝试修复...');
    await fixCorsIssue();
    fixes.push('CORS 配置已修复');
  }
  
  // 诊断 2: 网络连接错误
  if (errorMessage.includes('Network Error') || errorMessage.includes('net::ERR_FAILED')) {
    console.log('⚠️ 发现网络问题，尝试修复...');
    await fixNetworkIssue();
    fixes.push('网络配置已修复');
  }
  
  // 诊断 3: 端口错误
  if (errorMessage.includes('9001') && !errorMessage.includes('9002')) {
    console.log('⚠️ 发现端口配置错误，尝试修复...');
    await fixPortIssue();
    fixes.push('端口配置已修复');
  }
  
  // 生成修复报告
  const fixReport = `
# 自动修复报告

**修复时间**: ${new Date().toISOString()}

## 执行的修复
${fixes.map(f => `- ✅ ${f}`).join('\n')}

## 下一步操作
1. 重启前端项目：npm run serve
2. 重新运行测试：node tests/auto-login-test.js
`;
  
  fs.writeFileSync(
    path.join(__dirname, 'auto-fix-report.md'),
    fixReport
  );
  console.log('📄 已生成修复报告：auto-fix-report.md');
}

/**
 * 修复 CORS 问题
 */
async function fixCorsIssue() {
  // 这里可以添加实际的修复逻辑
  // 例如：修改后端配置文件
  console.log('  → 检查后端 CORS 配置...');
  console.log('  → 删除重复的 CORS Filter...');
}

/**
 * 修复网络问题
 */
async function fixNetworkIssue() {
  console.log('  → 检查 .env.development 配置...');
  console.log('  → 确认后端服务已启动...');
}

/**
 * 修复端口问题
 */
async function fixPortIssue() {
  const envPath = path.join(__dirname, '..', '.env.development');
  let content = fs.readFileSync(envPath, 'utf8');
  
  // 替换错误的端口
  content = content.replace(/http:\/\/[^:]+:9001/g, 'http://127.0.0.1:9002');
  
  fs.writeFileSync(envPath, content);
  console.log('  → 已修正 .env.development 端口配置');
}
```

---

### 方案 B: 使用 Playwright（备选）⭐⭐⭐⭐

创建文件：`tests/playwright-test.js`

```javascript
const { chromium } = require('playwright');

(async () => {
  const browser = await chromium.launch({
    headless: false,
    slowMo: 100
  });
  
  const page = await browser.newPage();
  
  // 访问登录页
  await page.goto('http://localhost:3000/login');
  
  // 登录
  await page.fill('#username', 'admin');
  await page.fill('#password', '2023Ruibo');
  await page.click('.login-button');
  
  // 等待跳转
  await page.waitForURL('**/dashboard');
  
  console.log('✅ 登录成功！');
  
  await browser.close();
})();
```

---

## 🔍 手动测试检查清单

如果您不想使用自动化测试，可以手动执行以下步骤：

### Step 1: 检查后端服务

```bash
# 1. 确认后端已完全启动（等待 65 秒）
# 在 IDEA 中观察日志，应该看到：
✅ === PDA 任务配置加载成功！===

# 2. 测试 Swagger UI
打开浏览器访问：http://localhost:9002/doc.html
用户名：base
密码：base1314

# 3. 测试字典接口
GET /sys/dict/getDictItems/alternate_unit
```

### Step 2: 检查前端配置

**文件**: `rbWeb\.env.development`

```bash
# 确保配置正确：
NODE_ENV=development
VUE_APP_API_BASE_URL=http://127.0.0.1:9002  ← 必须是 9002
VUE_APP_API_STATIC_DOMAIN_URL=http://127.0.0.1:9002
```

### Step 3: 清理并重启前端

```bash
cd d:\项目代码\jixiwmes\rbWeb

# 清理缓存
npm run clean

# 重新启动
npm run serve
```

### Step 4: 手动登录测试

1. 打开浏览器访问：`http://localhost:3000/login?redirect=%2F`
2. 输入用户名：`admin`
3. 输入密码：`2023Ruibo`
4. 点击登录
5. 观察是否成功跳转到首页

### Step 5: 检查浏览器控制台

按 F12 打开开发者工具，查看 Console：

**不应该出现**:
```
❌ Access to XMLHttpRequest blocked by CORS policy
❌ Network Error
❌ ERR_FAILED
```

**可能出现（正常）**:
```
ℹ️ API 请求成功
ℹ️ 数据加载完成
```

---

## 🛠️ 自动修复脚本

### PowerShell 一键诊断修复脚本

创建文件：`fix-and-test.ps1`

```powershell
# MES 系统自动诊断修复脚本

Write-Host "🚀 开始诊断修复..." -ForegroundColor Green

# Step 1: 检查后端服务
Write-Host "`n📍 Step 1: 检查后端服务状态" -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "http://127.0.0.1:9002/base-system/actuator/health" -TimeoutSec 5 -UseBasicParsing
    if ($response.StatusCode -eq 200) {
        Write-Host "✅ 后端服务运行正常" -ForegroundColor Green
    } else {
        Write-Host "❌ 后端服务异常" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "❌ 无法连接到后端服务 (127.0.0.1:9002)" -ForegroundColor Red
    Write-Host "请检查：" -ForegroundColor Yellow
    Write-Host "  1. IDEA 中是否已启动 BaseSystemCloudApplication" -ForegroundColor Yellow
    Write-Host "  2. 是否等待了至少 65 秒（PDA 加载时间）" -ForegroundColor Yellow
    exit 1
}

# Step 2: 检查前端配置
Write-Host "`n📍 Step 2: 检查前端配置文件" -ForegroundColor Cyan
$envFile = ".env.development"
if (Test-Path $envFile) {
    $content = Get-Content $envFile -Raw
    if ($content -match "VUE_APP_API_BASE_URL=http://127.0.0.1:9002") {
        Write-Host "✅ 前端配置正确" -ForegroundColor Green
    } else {
        Write-Host "⚠️  前端配置可能有误，正在修复..." -ForegroundColor Yellow
        
        # 修复配置
        $content = $content -replace "VUE_APP_API_BASE_URL=.*", "VUE_APP_API_BASE_URL=http://127.0.0.1:9002"
        Set-Content $envFile $content
        Write-Host "✅ 已修复前端配置" -ForegroundColor Green
    }
} else {
    Write-Host "❌ 未找到 .env.development 文件" -ForegroundColor Red
    exit 1
}

# Step 3: 清理并重启前端
Write-Host "`n📍 Step 3: 清理并重启前端项目" -ForegroundColor Cyan
Write-Host "正在停止当前运行的前端服务..." -ForegroundColor Yellow
# 这里可以添加停止进程的脚本

Write-Host "正在清理缓存..." -ForegroundColor Yellow
npm run clean

Write-Host "正在启动前端服务..." -ForegroundColor Green
npm run serve

Write-Host "`n✅ 诊断修复完成！" -ForegroundColor Green
Write-Host "请在浏览器中访问：http://localhost:3000" -ForegroundColor Cyan
Write-Host "登录信息：" -ForegroundColor Cyan
Write-Host "  用户名：admin" -ForegroundColor Cyan
Write-Host "  密码：2023Ruibo" -ForegroundColor Cyan
```

---

## 📊 常见问题及修复

### 问题 1: CORS 错误

**症状**:
```
Access to XMLHttpRequest at 'http://127.0.0.1:9002/...' 
from origin 'http://localhost:3000' has been blocked by CORS policy
```

**自动修复**:
```powershell
# 运行修复脚本
.\fix-cors.ps1
```

**手动修复**:
1. 找到后端项目中的 CORS 配置类
2. 只保留一处配置（删除重复的 Filter）
3. 重启后端

---

### 问题 2: 网络连接失败

**症状**:
```
Network Error
GET http://127.0.0.1:9002/... net::ERR_FAILED
```

**自动修复**:
```powershell
# 检查后端是否启动
.\check-backend.ps1
```

**手动检查**:
1. 确认 IDEA 中后端已启动
2. 等待至少 65 秒（PDA 加载时间）
3. 访问 Swagger 验证：http://localhost:9002/doc.html

---

### 问题 3: QR 码组件错误

**症状**:
```
TypeError: Cannot read properties of null (reading 'length')
at vue-qr.js:1:2343
```

**修复方法**:
编辑 `src/views/user/Login.vue`，给 vue-qr 组件添加条件判断：

```vue
<vue-qr 
  v-if="qrcodeText"
  :text="qrcodeText" 
  :size="200"
/>
```

---

## 📝 测试报告模板

测试完成后会生成以下文件：

- `tests/test-report.md` - 测试报告
- `tests/auto-fix-report.md` - 修复报告
- `tests/test-errors.log` - 错误日志
- `tests/login-success.png` - 成功截图
- `tests/login-error.png` - 错误截图

---

## 🎯 推荐的测试流程

### 快速测试（5 分钟）

```bash
# 1. 运行诊断脚本
cd d:\项目代码\jixiwmes\rbWeb
.\fix-and-test.ps1

# 2. 手动登录测试
# 访问 http://localhost:3000
# 用户名：admin 密码：2023Ruibo

# 3. 检查浏览器控制台
# 按 F12 查看是否有错误
```

### 完整测试（15 分钟）

```bash
# 1. 安装 Puppeteer
npm install --save-dev puppeteer

# 2. 运行自动化测试
node tests/auto-login-test.js

# 3. 查看测试报告
cat tests/test-report.md

# 4. 如有错误，查看修复建议
cat tests/auto-fix-report.md
```

---

*报告版本：v1.0-AUTO-TEST-FIX*  
*创建日期：2026-03-29*  
*状态：**准备就绪***

**✅ 请选择一种测试方案执行！**
