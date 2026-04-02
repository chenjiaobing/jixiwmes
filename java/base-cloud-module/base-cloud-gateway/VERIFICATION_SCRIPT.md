# Gateway 网关配置验证脚本

**版本**: v1.0  
**执行时间**: 2026-04-01

---

## 🔍 配置文件验证

### 1. 检查 application.yml 配置

打开文件：`base-cloud-gateway/src/main/resources/application.yml`

#### 必查项 ✅

```yaml
# 1. 确认禁用了 Bootstrap
spring:
  cloud:
    bootstrap:
      enabled: false  # ✅ 必须有此项

# 2. 确认 Nacos 配置
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848
        namespace: public
      config:
        server-addr: 127.0.0.1:8848
        namespace: public
        file-extension: yaml
        enabled: true
        shared-configs: null      # ✅ 必须为 null
        extension-configs: null   # ✅ 必须为 null

# 3. 确认 Gateway 路由配置
    gateway:
      routes:
        - id: base-system
          uri: lb://base-system
          predicates:
            - Path=/sys/**,/eoa/**,/v1/**,/joa/**,/online/**,/bigscreen/**,/jmreport/**,/desform/**,/act/**,/plug-in/**,/generic/**
        - id: base-system-websocket
          uri: lb:ws://base-system
          predicates:
            - Path=/websocket/**,/eoaSocket/**,/newsWebsocket/**

# 4. 确认路由数据类型
base:
  route:
    config:
      data-type: yml  # ✅ 默认应该是 yml
```

---

## 🧪 启动验证

### Step 1: 启动 Gateway

```bash
# 方式一：IDEA 中运行
BaseGatewayApplication.java -> Run

# 方式二：Maven 命令
cd java/base-cloud-module/base-cloud-gateway
mvn spring-boot:run
```

### Step 2: 观察启动日志

#### ✅ 正确的日志

```log
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::               (v2.x.x)

INFO  - Starting BaseGatewayApplication...
INFO  - The following profiles are active: dev
INFO  - Initialized gateway routes from YAML configuration
INFO  - RouteDefinition{id=base-system, uri=lb://base-system, ...}
INFO  - RouteDefinition{id=base-system-websocket, ...}
INFO  - Started BaseGatewayApplication in X.XXX seconds
```

**关键检查点**:
- ✅ `Initialized gateway routes from YAML configuration` - 从 YAML 加载路由
- ✅ 打印出路由定义信息
- ✅ 没有加载 System 模块配置的日志
- ✅ 启动时间在 10 秒以内

#### ❌ 错误的日志

```log
ERROR - Connection refused to Nacos server
WARN  - Failed to load configuration from System module
ERROR - Cannot find start-start-dev.yaml
```

**如果出现以上错误**:
- 说明配置未正确隔离
- 检查 `bootstrap.enabled: false` 是否设置
- 检查 `shared-configs` 和 `extension-configs` 是否为 null

---

## 🌐 功能验证

### Test 1: 访问 System 模块接口

```bash
# 请求
curl http://localhost:9999/sys/user/list

# 期望响应
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "result": [...]
}
```

**如果返回数据** ✅ - 路由配置正确  
**如果返回 404** ❌ - 检查路由 predicates 配置  
**如果返回 503** ❌ - System 服务未启动或未注册到 Nacos

---

### Test 2: 访问 WebSocket 接口

```bash
# WebSocket 连接测试
wss://localhost:9999/websocket/connect
```

**如果能建立连接** ✅ - WebSocket 路由正常  
**如果连接失败** ❌ - 检查 websocket 路由配置

---

### Test 3: 测试不存在的接口

```bash
# 请求
curl http://localhost:9999/non/exist/api

# 期望响应
HTTP 404 Not Found
```

**如果返回 404** ✅ - 熔断机制正常  
**如果返回其他状态码** ⚠️ - 检查熔断配置

---

## 🔄 切换到 Nacos 模式验证

### Step 1: 修改配置

编辑 `application.yml`:

```yaml
base:
  route:
    config:
      data-type: nacos  # 改为 nacos
```

### Step 2: 配置 Nacos

1. 访问 http://localhost:8848/nacos
2. 登录：nacos/nacos
3. 配置管理 → 新建配置
   - **Data ID**: `base-gateway-router.json`
   - **Group**: `DEFAULT_GROUP`
   - **配置格式**: JSON
4. 粘贴配置模板内容
5. 点击 **发布**

### Step 3: 重启 Gateway

```bash
# 停止 Gateway
Ctrl+C

# 重新启动
mvn spring-boot:run
```

### Step 4: 观察日志

#### ✅ 正确的日志

```log
INFO  - 初始化路由，dataType：nacos
INFO  - Creating ConfigService for Nacos
INFO  - 获取网关当前配置:
[{"id":"base-system","uri":"lb://base-system",...}]
INFO  - update route : RouteDefinition{id=base-system, ...}
INFO  - update route : RouteDefinition{id=base-system-websocket, ...}
INFO  - Dynamic route listener started
```

**关键检查点**:
- ✅ `dataType：nacos` - 确认使用 Nacos 模式
- ✅ `Creating ConfigService for Nacos` - 创建 Nacos 连接
- ✅ `获取网关当前配置:` - 成功获取 Nacos 配置
- ✅ 打印路由更新信息

#### ❌ 错误的日志

```log
ERROR - initConfigService fail
WARN  - Failed to get configuration from Nacos
ERROR - NacosException: Connection refused
```

**如果出现以上错误**:
- 检查 Nacos 是否正常运行
- 确认 Data ID 和 Group 是否正确
- 检查网络连通性

---

## 📝 Nacos 热更新验证

### Step 1: 修改 Nacos 配置

在 Nacos 控制台修改 `base-gateway-router.json`:

添加一个新路由:

```json
[
  {
    "id": "base-system",
    ...
  },
  {
    "id": "test-route",
    "routerId": "test-route",
    "name": "test-route",
    "uri": "lb://base-system",
    "predicates": "[{\"name\":\"Path\",\"args\":[\"/test/**\"]}]",
    "filters": "[]",
    "status": 1
  }
]
```

### Step 2: 发布配置

点击 **发布** 按钮

### Step 3: 观察 Gateway 日志 (应在 1-3 秒内)

```log
INFO  - 进行网关更新:
[...包含新路由...]
INFO  - update route : RouteDefinition{id=test-route, ...}
INFO  - Refresh routes event published
```

### Step 4: 验证新路由

```bash
# 访问新路由
curl http://localhost:9999/test/api

# 应该能访问到
```

**如果日志显示更新且路由生效** ✅ - Nacos 热更新成功  
**如果无反应** ❌ - 检查 Nacos 监听器是否正常

---

## 🔒 配置隔离验证

### Test 1: 独立启动 Gateway

```bash
# 确保 System 模块未启动
# 只启动 Gateway

# 观察日志
INFO  - Started BaseGatewayApplication in X.XXX seconds
```

**如果 Gateway 能正常启动** ✅ - 不依赖 System 模块  
**如果启动失败** ❌ - 配置未完全隔离

---

### Test 2: 检查配置加载

查看启动日志，搜索:

```log
# 不应该出现以下日志
❌ Loading start-start-dev.yaml
❌ System module configuration loaded
❌ Shared configuration from base-system
```

**如果没有出现以上日志** ✅ - 配置隔离成功  
**如果出现** ❌ - 需要检查隔离配置

---

### Test 3: 端口检查

```bash
# Windows PowerShell
netstat -ano | findstr :9999

# Linux/Mac
lsof -i :9999
```

**如果只有 Gateway 监听 9999 端口** ✅ - 端口独立  
**如果有其他服务也在使用** ⚠️ - 可能有冲突

---

## 📊 验证结果记录表

| 验证项 | 预期结果 | 实际结果 | 状态 |
|--------|----------|----------|------|
| **YAML 配置加载** | 从 YAML 加载路由 |  | ⏳ |
| **Nacos 配置加载** | 从 Nacos 加载路由 |  | ⏳ |
| **System 接口访问** | 返回 200 OK |  | ⏳ |
| **WebSocket 连接** | 成功建立连接 |  | ⏳ |
| **Nacos 热更新** | 1-3 秒内生效 |  | ⏳ |
| **独立启动** | 无需 System 模块 |  | ⏳ |
| **配置隔离** | 不加载 System 配置 |  | ⏳ |
| **端口独立** | 仅 Gateway 使用 9999 |  | ⏳ |

---

## 🐛 常见问题及解决方案

### Q1: Gateway 启动失败

**现象**: 启动时报错"Connection refused"

**检查步骤**:
1. 确认 Nacos 是否运行：http://localhost:8848/nacos
2. 检查 `application.yml` 中的 Nacos 地址
3. 确认防火墙设置

**解决方案**:
```yaml
# 临时方案：先使用 YAML 模式
base:
  route:
    config:
      data-type: yml
```

---

### Q2: 路由配置不生效

**现象**: 访问接口返回 404

**检查步骤**:
1. 检查路由 predicates 配置
2. 确认 URI 格式正确
3. 查看 Gateway 日志是否有路由加载信息

**解决方案**:
```yaml
# 检查路由配置
spring:
  cloud:
    gateway:
      routes:
        - id: base-system
          uri: lb://base-system  # ✅ 正确的格式
          predicates:
            - Path=/sys/**      # ✅ 路径匹配
```

---

### Q3: Nacos 配置无法热更新

**现象**: 修改 Nacos 配置后 Gateway 无反应

**检查步骤**:
1. 查看 Gateway 日志是否有监听器启动信息
2. 确认 Nacos Data ID 和 Group 正确
3. 检查网络连接

**解决方案**:
```java
// 检查 DynamicRouteLoader 是否正常初始化
@PostConstruct
public void init() {
    String dataType = GatewayRoutersConfiguration.DATA_TYPE;
    log.info("初始化路由，dataType："+ dataType);
    if (RouterDataType.nacos.toString().endsWith(dataType)) {
        loadRoutesByNacos();  // 应该执行到这里
    }
}
```

---

### Q4: 配置隔离不彻底

**现象**: Gateway 日志中出现 System 模块配置信息

**检查步骤**:
1. 确认 `bootstrap.enabled: false`
2. 确认 `shared-configs: null`
3. 确认 `extension-configs: null`

**解决方案**:
```yaml
spring:
  cloud:
    bootstrap:
      enabled: false  # ✅ 必须设置
    nacos:
      config:
        shared-configs: null      # ✅ 必须为 null
        extension-configs: null   # ✅ 必须为 null
```

---

## ✅ 验证完成清单

### 基础验证 (必须全部通过)

- [ ] Gateway 能正常启动
- [ ] 启动日志正常，无 ERROR
- [ ] 能从 YAML 加载路由配置
- [ ] 能访问 System 模块接口
- [ ] 端口监听在 9999

### 进阶验证 (推荐使用)

- [ ] 能切换到 Nacos 模式
- [ ] Nacos 配置能正常加载
- [ ] Nacos 热更新能在 1-3 秒内生效
- [ ] Gateway 可独立于 System 模块启动
- [ ] 配置完全隔离，不加载 System 配置

### 性能验证 (可选)

- [ ] 启动时间在 10 秒以内
- [ ] 路由刷新无明显延迟
- [ ] 接口响应时间正常

---

## 📞 支持文档

- [Gateway 配置使用指南](NACOS_CONFIG_GUIDE.md) - 详细的配置教程
- [Gateway 配置改造总结](GATEWAY_CONFIG_SUMMARY.md) - 改造说明和对比
- [Spring Cloud Gateway 官方文档](https://spring.io/projects/spring-cloud-gateway)

---

**验证脚本版本**: v1.0  
**最后更新**: 2026-04-01  
**维护者**: 架构组
