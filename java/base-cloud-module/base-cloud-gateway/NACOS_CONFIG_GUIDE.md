# Gateway 网关 Nacos 动态路由配置指南

**版本**: v1.0  
**最后更新**: 2026-04-01

---

## 📋 目录

- [概述](#概述)
- [配置说明](#配置说明)
- [使用步骤](#使用步骤)
- [示例配置](#示例配置)
- [常见问题](#常见问题)

---

## 概述

Gateway 网关支持三种路由配置方式:

1. **本地 YAML 配置** (默认推荐) - 从 `application.yml` 读取
2. **Nacos 配置中心** - 从 Nacos 读取 `base-gateway-router.json`
3. **数据库/Redis** - 从数据库或 Redis 读取

### 特性对比

| 特性 | 本地 YAML | Nacos 配置中心 | 数据库/Redis |
|------|----------|---------------|-------------|
| **配置位置** | application.yml | Nacos 配置中心 | 数据库表/Redis |
| **热更新** | ❌ 需重启 | ✅ 支持热更新 | ✅ 支持热更新 |
| **管理方式** | 文件修改 | Nacos 控制台 | 后台管理系统 |
| **适用场景** | 开发/测试 | 生产环境 | 需要动态管理 |

---

## 配置说明

### application.yml 配置项

```yaml
# Gateway 路由配置
base:
  route:
    config:
      # 路由数据来源：yml(本地), nacos(配置中心), database(数据库)
      data-type: yml
      # Nacos 配置 ID(当 data-type 为 nacos 时使用)
      data-id: base-gateway-router
      # Nacos 配置分组
      group: DEFAULT_GROUP
```

### Nacos 配置参数

| 参数 | 默认值 | 说明 |
|------|--------|------|
| **Data ID** | `base-gateway-router.json` | Nacos 配置 ID |
| **Group** | `DEFAULT_GROUP` | Nacos 配置分组 |
| **Namespace** | `public` | Nacos 命名空间 |
| **Server Addr** | `127.0.0.1:8848` | Nacos 服务器地址 |

---

## 使用步骤

### 方式一：本地 YAML 配置 (默认)

#### 1. 修改 application.yml

在 `base-cloud-gateway/src/main/resources/application.yml` 中配置:

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: base-system
          uri: lb://base-system
          predicates:
            - Path=/sys/**,/eoa/**,/v1/**
        - id: base-system-websocket
          uri: lb:ws://base-system
          predicates:
            - Path=/websocket/**,/eoaSocket/**
```

#### 2. 设置 data-type 为 yml

```yaml
base:
  route:
    config:
      data-type: yml  # 使用本地配置
```

#### 3. 重启 Gateway

修改后需要重启 Gateway 服务才能生效。

---

### 方式二:Nacos 配置中心 (推荐生产环境)

#### 1. 切换到 Nacos 模式

修改 `application.yml`:

```yaml
base:
  route:
    config:
      data-type: nacos  # 使用 Nacos 配置
      data-id: base-gateway-router
      group: DEFAULT_GROUP
```

#### 2. 登录 Nacos 控制台

访问：http://localhost:8848/nacos

默认账号：nacos/nacos

#### 3. 创建配置列表

- **配置管理** → **新建配置**
- **Data ID**: `base-gateway-router.json`
- **Group**: `DEFAULT_GROUP`
- **配置格式**: `JSON`
- **描述**: Gateway 动态路由配置

#### 4. 粘贴路由配置

复制以下内容到配置内容框:

```json
[
  {
    "id": "base-system",
    "routerId": "base-system",
    "name": "base-system",
    "uri": "lb://base-system",
    "predicates": "[{\"name\":\"Path\",\"args\":[\"/sys/**,/eoa/**,/v1/**,/joa/**,/online/**\"]}]",
    "filters": "[]",
    "status": 1,
    "stripPrefix": 0,
    "retryable": 0,
    "persist": 0
  },
  {
    "id": "base-system-websocket",
    "routerId": "base-system-websocket",
    "name": "base-system-websocket",
    "uri": "lb:ws://base-system",
    "predicates": "[{\"name\":\"Path\",\"args\":[\"/websocket/**,/eoaSocket/**,/newsWebsocket/**\"]}]",
    "filters": "[]",
    "status": 1,
    "stripPrefix": 0,
    "retryable": 0,
    "persist": 0
  }
]
```

#### 5. 发布配置

点击 **发布** 按钮，配置立即生效 (无需重启 Gateway)。

#### 6. 验证配置

查看 Gateway 日志，应该看到类似输出:

```
INFO  - 获取网关当前配置:
[...]
INFO  - update route : RouteDefinition{id=base-system, ...}
INFO  - update route : RouteDefinition{id=base-system-websocket, ...}
```

---

## 示例配置

### 完整的路由配置示例

```json
[
  {
    "id": "base-system",
    "routerId": "base-system",
    "name": "base-system",
    "uri": "lb://base-system",
    "predicates": "[{\"name\":\"Path\",\"args\":[\"/sys/**,/eoa/**,/v1/**,/joa/**,/online/**,/bigscreen/**,/jmreport/**,/desform/**,/act/**,/plug-in/**,/generic/**\"]}]",
    "filters": "[]",
    "status": 1,
    "stripPrefix": 0,
    "retryable": 0,
    "persist": 0
  },
  {
    "id": "base-system-websocket",
    "routerId": "base-system-websocket",
    "name": "base-system-websocket",
    "uri": "lb:ws://base-system",
    "predicates": "[{\"name\":\"Path\",\"args\":[\"/websocket/**,/eoaSocket/**,/newsWebsocket/**\"]}]",
    "filters": "[]",
    "status": 1,
    "stripPrefix": 0,
    "retryable": 0,
    "persist": 0
  },
  {
    "id": "wms-inbound",
    "routerId": "wms-inbound",
    "name": "wms-inbound",
    "uri": "lb://wms-inbound",
    "predicates": "[{\"name\":\"Path\",\"args\":[\"/inbound/**,/receiving/**\"]}]",
    "filters": "[]",
    "status": 1,
    "stripPrefix": 1,
    "retryable": 1,
    "persist": 0
  },
  {
    "id": "mes-production",
    "routerId": "mes-production",
    "name": "mes-production",
    "uri": "lb://mes-production",
    "predicates": "[{\"name\":\"Path\",\"args\":[\"/production/**,/schedule/**\"]}]",
    "filters": "[]",
    "status": 1,
    "stripPrefix": 1,
    "retryable": 0,
    "persist": 0
  }
]
```

---

## 配置字段说明

### 路由对象字段

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| **id** | String | ✅ | 路由唯一标识 |
| **routerId** | String | ✅ | 路由器 ID(同 id) |
| **name** | String | ✅ | 路由名称 |
| **uri** | String | ✅ | 目标服务地址 (lb://服务名) |
| **predicates** | String | ✅ | 断言配置 (JSON 字符串数组) |
| **filters** | String | ❌ | 过滤器配置 (JSON 字符串数组) |
| **status** | Integer | ✅ | 状态 (1=启用，0=禁用) |
| **stripPrefix** | Integer | ❌ | 路径截取层数 (默认 0) |
| **retryable** | Integer | ❌ | 是否可重试 (1=是，0=否) |
| **persist** | Integer | ❌ | 是否持久化 (1=是，0=否) |

### Predicates 断言配置

常用断言类型:

#### Path 断言
```json
[{"name":"Path","args":["/api/**,/user/**"]}]
```

#### Method 断言
```json
[{"name":"Method","args":["GET","POST"]}]
```

#### Host 断言
```json
[{"name":"Host","args":["**.somehost.org"]}]
```

### Filters 过滤器配置

常用过滤器:

#### StripPrefix 过滤器
```json
[{"name":"StripPrefix","args":[{"key":"parts","value":"1"}]}]
```

#### AddRequestHeader 过滤器
```json
[{"name":"AddRequestHeader","args":[{"key":"X-Request-Foo","value":"Bar"}]}]
```

---

## 常见问题

### Q1: Gateway 启动失败，报错"Connection refused"

**原因**: Nacos 服务器未启动或地址配置错误

**解决方案**:
1. 检查 Nacos 是否正常运行：http://localhost:8848/nacos
2. 确认 `application.yml` 中的 Nacos 地址正确
3. 检查防火墙设置

---

### Q2: 路由配置不生效

**原因**: 
- data-type 配置错误
- Nacos 配置格式不正确
- JSON 语法错误

**解决方案**:
1. 确认 `base.route.config.data-type` 设置为 `nacos`
2. 检查 Nacos 配置是否为有效的 JSON 格式
3. 查看 Gateway 日志是否有解析错误

---

### Q3: 如何切换回本地 YAML 配置？

**方案**:

1. 修改 `application.yml`:
```yaml
base:
  route:
    config:
      data-type: yml  # 改为 yml
```

2. 在 `gateway.routes` 下配置路由规则
3. 重启 Gateway

---

### Q4: Nacos 配置更新后多久生效？

**答案**: 立即生效 (通常 1-3 秒内)

Gateway 会监听 Nacos 配置变化，实时更新路由。

查看日志确认:
```
INFO  - 进行网关更新:
[...]
INFO  - update route : RouteDefinition{id=xxx, ...}
```

---

### Q5: 如何配置多个路由？

**方案**: 在 JSON 数组中添加多个路由对象即可

```json
[
  { "id": "route-1", ... },
  { "id": "route-2", ... },
  { "id": "route-3", ... }
]
```

---

## 配置隔离说明

### Gateway 与 System 模块解耦

#### 实现方式

1. **禁用 Bootstrap**
```yaml
spring:
  cloud:
    bootstrap:
      enabled: false  # 禁用 Spring Cloud Bootstrap
```

2. **不共享 System 配置**
```yaml
spring:
  cloud:
    nacos:
      config:
        shared-configs: null      # 不共享配置
        extension-configs: null   # 不扩展配置
```

3. **独立路由配置**
- Gateway 使用 `base-gateway-router.json`
- System 使用 `start-start-dev.yaml`
- 两者完全独立，互不影响

#### 优势

✅ Gateway 可独立启动，不依赖 System 模块  
✅ 避免端口冲突和循环依赖  
✅ 便于微服务拆分和独立部署  
✅ 提高系统稳定性和可维护性  

---

## 最佳实践

### 开发环境

- 使用 **本地 YAML 配置**
- 快速迭代，无需频繁操作 Nacos
- 配置简单，调试方便

### 测试环境

- 使用 **Nacos 配置中心**
- 模拟生产环境配置
- 支持热更新测试

### 生产环境

- 强制使用 **Nacos 配置中心**
- 统一管理，支持热更新
- 便于运维和监控

---

## 参考资料

- [Spring Cloud Gateway 官方文档](https://spring.io/projects/spring-cloud-gateway)
- [Nacos 官方文档](https://nacos.io/zh-cn/docs/quick-start.html)
- [项目 Wiki - Gateway 路由配置](http://wiki.internal/gateway)

---

**文档维护**: 架构组  
**最后更新**: 2026-04-01  
**联系方式**: architecture@company.com
