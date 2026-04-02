# 前端启动错误修复指南

**日期**: 2026-03-29  
**状态**: ⚠️ **需要处理**

---

## 🔍 问题分析

### 错误 1: CORS 跨域重复头
```
Access to XMLHttpRequest at 'http://127.0.0.1:9001/sys/dict/getDictItems/alternate_unit' 
from origin 'http://localhost:3000' has been blocked by CORS policy: 
The 'Access-Control-Allow-Origin' header contains multiple values 
'http://localhost:3000, http://localhost:3000, http://localhost:3000', 
but only one is allowed.
```

**原因**: 后端配置了多个 CORS 过滤器，导致响应头重复

### 错误 2: 后端接口失败
```
GET http://127.0.0.1:9001/sys/dict/getDictItems/Copyright net::ERR_FAILED 200 (OK)
```

**原因**: 
- 后端服务端口是 `9001`，但应该是 `9002`（base-system）
- 或者后端还未完全启动

### 错误 3: QR 码组件空值错误
```
TypeError: Cannot read properties of null (reading 'length')
at new t (vue-qr.js:1:2343)
```

**原因**: `vue-qr` 组件的 `text` 属性传入了 `null`

---

## ✅ 解决方案

### 方案 A：检查后端服务状态（优先）⭐⭐⭐

#### Step 1: 确认后端服务端口

查看 `.env.development` 或配置文件：

**文件路径**: `rbWeb\.env.development`

应该包含：
```bash
# 后端接口地址
VUE_APP_API_BASE_URL=http://localhost:9002/base-system
```

**注意**: 应该是 `9002`（base-system 端口），不是 `9001`

#### Step 2: 确认后端已完全启动

在 IDEA 中观察后端日志，应该看到：

```log
✅ Started BaseSystemCloudApplication in X.XXX seconds
✅ Tomcat started on port(s): 9002 (http)
⏰ (等待 65 秒后)
✅ === PDA 加载任务已调度，将在 65 秒后执行 ===
✅ === PDA 任务配置加载成功！===
```

**必须等待 PDA 加载完成后**才能访问前端！

---

### 方案 B：修复 CORS 重复头问题 ⭐⭐⭐

#### 方法 1: 检查后端 CORS 配置

找到后端的 CORS 配置类，确保只有一个地方配置：

**可能的配置位置**:
```java
// 方式 1: WebMvcConfigurer 配置
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
            .allowedOrigins("http://localhost:3000")
            .allowCredentials(true)
            .allowedMethods("GET", "POST", "PUT", "DELETE");
    }
}

// 方式 2: Filter 配置（可能与方式 1 冲突）
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorsFilter implements Filter {
    // 如果上面已经配置，这里应该删除或禁用
}
```

**解决方案**: 只保留一种配置方式（推荐方式 1）

#### 方法 2: 修改 Nacos 配置

在 Nacos 配置中心找到 `base-dev.yaml`，添加或修改：

```yaml
# CORS 配置（只保留一处）
jeecg:
  cors:
    enabled: true
    allowed-origins: http://localhost:3000
    allowed-methods: GET,POST,PUT,DELETE,OPTIONS
    allowed-headers: '*'
    allow-credentials: true
    max-age: 3600
```

---

### 方案 C：修复 QR 码组件空值错误 ⭐⭐

#### 找到 Login.vue 文件

**文件路径**: `rbWeb\src\views\user\Login.vue`

#### 修改 QR 码组件

找到使用 `vue-qr` 的地方，修改为：

```vue
<template>
  <div class="login-qrcode">
    <vue-qr 
      v-if="qrcodeText"  <!-- 添加条件判断 -->
      :text="qrcodeText" 
      :size="200"
    />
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
    loadQrcode() {
      // 模拟数据
      setTimeout(() => {
        this.qrcodeText = 'http://example.com/login'
      }, 1000)
    }
  }
}
</script>
```

**关键**: 添加 `v-if="qrcodeText"` 条件渲染，避免传入 null

---

### 方案 D：前端代理配置（推荐用于开发）⭐⭐⭐⭐

#### 修改 vue.config.js

**文件路径**: `rbWeb\vue.config.js`

添加或修改代理配置：

```javascript
module.exports = {
  devServer: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:9002',  // ← 改为正确的端口 9002
        changeOrigin: true,
        ws: true,
        pathRewrite: {
          '^/api': ''
        }
      }
    }
  }
}
```

#### 修改 API 请求地址

**文件路径**: `rbWeb\src\utils\request.js`

确保使用相对路径：

```javascript
import axios from 'axios'

const service = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || '/api',  // ← 使用环境变量或相对路径
  timeout: 15000
})

export default service
```

**文件路径**: `rbWeb\.env.development`

```bash
# 开发环境配置
NODE_ENV=development

# 后端接口地址（使用代理时不需要完整 URL）
VUE_APP_API_BASE_URL=/api

# 或者直接指向后端
# VUE_APP_API_BASE_URL=http://localhost:9002/base-system
```

---

## 🚀 完整的启动流程

### Step 1: 启动后端服务

1. 在 IDEA 中运行 `BaseSystemCloudApplication`
2. **等待完全启动**（约 65 秒）
3. 观察日志确认启动成功：
   ```log
   ✅ Started BaseSystemCloudApplication in X.XXX seconds
   ✅ Tomcat started on port(s): 9002 (http)
   ✅ === PDA 任务配置加载成功！===
   ```

### Step 2: 验证后端接口

访问 Swagger UI：
```
http://localhost:9002/base-system/doc.html
```

测试字典接口：
```
GET /sys/dict/getDictItems/alternate_unit
```

应该返回正常数据。

### Step 3: 启动前端项目

在 rbWeb 目录下：

```bash
# 清理缓存
npm run clean

# 重新启动
npm run serve
```

### Step 4: 访问登录页面

打开浏览器：
```
http://localhost:3000/login?redirect=%2F
```

**不应该出现** CORS 错误。

---

## 📊 端口对照表

| 服务 | 端口 | 说明 |
|------|------|------|
| **base-system** | 9002 | 主服务（MES+WMS） |
| **Gateway** | 9001 | 网关服务（可选） |
| **Nacos** | 8848 | 配置中心 |
| **Redis** | 6379 | 缓存 |
| **RabbitMQ** | 5672 | 消息队列 |
| **SQL Server** | 1433 | 数据库 |
| **前端** | 3000 | Vue 应用 |

---

## ⚠️ 常见错误排查

### 错误 1: 访问 http://127.0.0.1:9001/... 失败

**原因**: 前端配置的后端地址是 9001，但实际服务在 9002

**解决**: 
1. 检查 `.env.development`
2. 修改为 `http://localhost:9002`
3. 重启前端项目

### 错误 2: CORS 重复头

**原因**: 多个 CORS 配置冲突

**解决**:
1. 搜索项目中的 CORS 配置
2. 只保留一处（推荐 WebMvcConfigurer）
3. 重启后端

### 错误 3: Network Error

**原因**: 后端未完全启动或接口不存在

**解决**:
1. 等待后端完全启动（65 秒）
2. 验证 Swagger 能否访问
3. 检查接口是否存在

---

## 💡 推荐的开发模式

### 使用 Gateway 网关（生产环境）

如果使用了 Gateway 网关（端口 9001），配置如下：

**Nacos 配置**:
```yaml
# Gateway 路由配置
spring:
  cloud:
    gateway:
      routes:
        - id: base-system
          uri: lb://base-system
          predicates:
            - Path=/base-system/**
          filters:
            - StripPrefix=1
```

**前端配置**:
```bash
# .env.development
VUE_APP_API_BASE_URL=http://localhost:9001/base-system
```

### 直连服务（开发环境推荐）

直接连接 base-system（端口 9002）：

**前端配置**:
```bash
# .env.development
VUE_APP_API_BASE_URL=http://localhost:9002
```

**vue.config.js**:
```javascript
devServer: {
  proxy: {
    '/api': {
      target: 'http://localhost:9002',
      changeOrigin: true
    }
  }
}
```

---

## 📝 快速检查清单

启动前检查：

- [ ] **后端服务**
  - [ ] SQL Server 已启动
  - [ ] Redis 已启动
  - [ ] RabbitMQ 已启动
  - [ ] Nacos 已启动
  - [ ] base-system 已完全启动（等待 65 秒）

- [ ] **前端配置**
  - [ ] `.env.development` 中的 API 地址正确（9002）
  - [ ] `vue.config.js` 代理配置正确
  - [ ] `request.js` baseURL 配置正确

- [ ] **网络验证**
  - [ ] 能访问 Swagger: http://localhost:9002/doc.html
  - [ ] 能访问字典接口
  - [ ] 前端能正常编译

---

*报告版本：v1.0-FRONTEND-STARTUP-FIX*  
*创建日期：2026-03-29*  
*状态：**需要按步骤排查***

**✅ 请按以下步骤检查和修复！**
