# Gateway Nacos 配置部署指南

**版本**: v1.0  
**最后更新**: 2026-04-01

---

## 📋 配置加载链路

### 完整的配置加载流程

```
Gateway 启动
    ↓
1. 读取本地 application.yml
   - spring.profiles.active: dev
   - spring.cloud.bootstrap.enabled: true
    ↓
2. 连接 Nacos 配置中心
   - server-addr: 127.0.0.1:8848
   - namespace: public
    ↓
3. 加载 extension-configs
   - data-id: base-gateway-dev.yaml (优先级高)
   - refresh: true (支持热更新)
    ↓
4. 从 base-gateway-dev.yaml 读取二级路由配置
   - base.route.config.data-type: nacos
   - base.route.config.data-id: base-gateway-router
    ↓
5. 加载动态路由
   - 从 Nacos 读取 base-gateway-router.json
   - 初始化路由规则
    ↓
Gateway 启动完成
```

---

## 🔧 配置部署步骤

### Step 1: 登录 Nacos 控制台

访问：http://localhost:8848/nacos  
账号：nacos/nacos

---

### Step 2: 创建 base-gateway-dev.yaml 配置

#### 2.1 新建配置

点击：**配置管理** → **配置列表** → **+** (新建)

---

#### 2.2 填写配置信息

**表单内容**:
```
Data ID:          base-gateway-dev.yaml
Group:            DEFAULT_GROUP
配置格式：        YAML
配置描述：        Gateway 网关开发环境配置
```

---

#### 2.3 粘贴配置内容

复制 `base-gateway-dev.yaml.template` 的全部内容并粘贴到配置内容框。

**关键配置项说明**:

```yaml
# 服务器端口
server:
  port: 9999

# Gateway 路由配置
spring:
  cloud:
    gateway:
      discovery:
        locator:
          enabled: true
      
      # 全局 CORS 跨域
      globalcors:
        cors-configurations:
          '[/**]':
            allow-credentials: true
            allowed-origins: "*"

# 二级路由配置（指向 base-gateway-router.json）
base:
  route:
    config:
      data-type: nacos
      data-id: base-gateway-router
      group: DEFAULT_GROUP
```

---

#### 2.4 发布配置

点击右下角 **发布** 按钮。

**成功标志**: 看到"发布成功"提示。

---

### Step 3: 创建 base-gateway-router.json 配置

#### 3.1 新建配置

再次点击 **+** (新建)

---

#### 3.2 填写配置信息

**表单内容**:
```
Data ID:          base-gateway-router.json
Group:            DEFAULT_GROUP
配置格式：        JSON
配置描述：        Gateway 动态路由规则配置
```

---

#### 3.3 粘贴路由配置

复制 `base-gateway-router.json.template` 的内容并粘贴。

**示例内容**:
```json
[
  {
    "id": "base-system",
    "order": 0,
    "predicates": [
      {
        "name": "Path",
        "args": {
          "_genkey_0": "/sys/**",
          "_genkey_1": "/eoa/**",
          "_genkey_2": "/v1/**"
        }
      }
    ],
    "filters": [],
    "uri": "lb://base-system",
    "status": 1
  },
  {
    "id": "base-system-websocket",
    "order": 1,
    "predicates": [
      {
        "name": "Path",
        "args": {
          "_genkey_0": "/websocket/**",
          "_genkey_1": "/eoaSocket/**"
        }
      }
    ],
    "filters": [],
    "uri": "lb:ws://base-system",
    "status": 1
  }
]
```

---

#### 3.4 发布配置

点击 **发布** 按钮。

---

### Step 4: （可选）创建共享配置 base-common.yaml

如果多个微服务需要共享配置，可以创建公共配置。

**表单内容**:
```
Data ID:          base-common.yaml
Group:            DEFAULT_GROUP
配置格式：        YAML
配置描述：        微服务公共配置
```

**配置内容示例**:
```yaml
# Redis 配置
spring:
  redis:
    host: 127.0.0.1
    port: 6379
    database: 0

# RabbitMQ 配置
spring:
  rabbitmq:
    host: 127.0.0.1
    port: 5672
    username: guest
    password: guest

# 公共业务配置
common:
  upload-path: D:/opt/uploads
  file-max-size: 10MB
```

---

## ✅ 配置验证

### 验证 1: 检查 Nacos 配置列表

在 Nacos 控制台的 **配置列表** 页面，应该能看到以下配置:

| Data ID | Group | 格式 | 操作 |
|---------|-------|------|------|
| base-gateway-dev.yaml | DEFAULT_GROUP | YAML | ✅ 已发布 |
| base-gateway-router.json | DEFAULT_GROUP | JSON | ✅ 已发布 |
| base-common.yaml (可选) | DEFAULT_GROUP | YAML | ✅ 已发布 |

---

### 验证 2: 启动 Gateway 并观察日志

```bash
cd d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway
mvn clean spring-boot:run
```

**期望看到的日志**:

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
INFO  - Bootstrap enabled, loading from Nacos...
INFO  - Load config [base-gateway-dev.yaml] from Nacos successfully
INFO  - Initialized gateway routes from Nacos: base-gateway-router.json
INFO  - RouteDefinition{id=base-system, uri=lb://base-system, ...}
INFO  - RouteDefinition{id=base-system-websocket, ...}
INFO  - Started BaseGatewayApplication in 12.5s
```

**关键日志**:
- ✅ `Bootstrap enabled, loading from Nacos...`
- ✅ `Load config [base-gateway-dev.yaml] from Nacos successfully`
- ✅ `Initialized gateway routes from Nacos: base-gateway-router.json`

---

### 验证 3: 测试端口监听

```bash
netstat -ano | findstr :9999

# 期望输出
TCP    0.0.0.0:9999    LISTENING    [进程 ID]
```

---

### 验证 4: 功能测试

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

## 🔄 配置热更新测试

### 修改 base-gateway-router.json

1. 在 Nacos 控制台编辑 `base-gateway-router.json`
2. 添加一个新的路由规则:

```json
{
  "id": "test-route",
  "order": 100,
  "predicates": [{
    "name": "Path",
    "args": {
      "_genkey_0": "/test/**"
    }
  }],
  "uri": "lb://base-system",
  "status": 1
}
```

3. 点击 **发布**

---

### 观察 Gateway 日志 (应在 1-3 秒内)

```log
INFO  - 进行网关更新:
[...]
INFO  - update route : RouteDefinition{id=test-route, ...}
INFO  - Refresh routes event published
```

---

### 验证新路由生效

```bash
curl http://localhost:9999/test/api

# 应该能访问到（可能返回 404，但说明路由匹配了）
```

---

## 📊 多环境配置复用

### 测试环境配置

**只需修改 Data ID**:

```
Data ID: base-gateway-test.yaml
Group:   DEFAULT_GROUP
```

**调整关键参数**:
```yaml
# 测试环境配置差异
server:
  port: 9999

sentinel:
  transport:
    dashboard: sentinel-test.internal:8087

logging:
  level:
    root: INFO  # 比开发环境低一级
```

---

### 生产环境配置

**使用 base-gateway-prod.yaml.template**:

```
Data ID: base-gateway-prod.yaml
Group:   DEFAULT_GROUP
```

**关键调整**:
```yaml
# 生产环境严格限制
spring:
  cloud:
    gateway:
      globalcors:
        cors-configurations:
          '[/**]':
            allowed-origins: 
              - https://your-domain.com

sentinel:
  flow:
    rules:
      - resource: /*
        count: 500.0  # 更严格的 QPS 限制

logging:
  level:
    root: WARN  # 降低日志级别
```

---

## ⚠️ 常见问题排查

### Q1: Gateway 未从 Nacos 加载配置

**现象**: 日志中显示使用本地配置

**原因**: Bootstrap 未启用或 Nacos 地址错误

**解决**:
```yaml
# 检查 application.yml
spring:
  cloud:
    bootstrap:
      enabled: true  # ✅ 必须为 true
    nacos:
      config:
        server-addr: 127.0.0.1:8848  # ✅ 正确的地址
        enabled: true
```

---

### Q2: base-gateway-dev.yaml 未生效

**现象**: 使用了默认配置

**原因**: extension-configs 配置错误或 Data ID 不匹配

**解决**:
```yaml
# 检查 extension-configs 配置
spring:
  cloud:
    nacos:
      config:
        extension-configs:
          - data-id: base-gateway-dev.yaml  # ✅ 必须与 Nacos 中的 Data ID 完全一致
            refresh: true
```

---

### Q3: 路由配置不生效

**现象**: 访问路由返回 404

**原因**: 
- base-gateway-router.json 未发布
- JSON 格式错误
- Path 断言配置错误

**解决**:
1. 检查 Nacos 中是否存在 `base-gateway-router.json`
2. 验证 JSON 格式是否正确
3. 检查 Path 断言的 `_genkey_N` 编号是否连续

---

### Q4: 配置无法热更新

**现象**: 修改 Nacos 配置后 Gateway 无反应

**原因**: 
- refresh 未设置为 true
- Gateway 未正确监听 Nacos 配置变化

**解决**:
```yaml
# 检查 refresh 配置
extension-configs:
  - data-id: base-gateway-dev.yaml
    refresh: true  # ✅ 必须为 true
```

---

## 📚 配置优先级说明

### Spring Cloud 配置加载优先级

从高到低:

1. **命令行参数** (最高优先级)
   ```bash
   java -jar gateway.jar --server.port=8888
   ```

2. **环境变量**
   ```bash
   SERVER_PORT=8888
   ```

3. **Nacos 扩展配置** (extension-configs) ⭐⭐⭐
   ```yaml
   extension-configs:
     - data-id: base-gateway-dev.yaml
       refresh: true
   ```

4. **Nacos 共享配置** (shared-configs)
   ```yaml
   shared-configs:
     - data-id: base-common.yaml
       refresh: true
   ```

5. **Nacos 主配置** (基于 spring.application.name)
   ```yaml
   # 自动加载 base-gateway.yaml
   spring:
     application:
       name: base-gateway
   ```

6. **application-{profile}.yml** (如 application-dev.yml)

7. **application.yml** (最低优先级) ⭐

---

### 我们的配置策略

```
本地 application.yml (基础配置)
    ↓
    └─→ Nacos base-gateway-dev.yaml (覆盖并扩展)
            ↓
            └─→ base.route.config.data-type: nacos
                    ↓
                    └─→ Nacos base-gateway-router.json (动态路由)
```

**优势**:
- ✅ 本地配置作为兜底
- ✅ Nacos 配置优先级高，可灵活调整
- ✅ 支持热更新，无需重启
- ✅ 多级配置，职责清晰

---

## 🎯 最佳实践建议

### 1. 配置分离原则

- **敏感信息** (密码、密钥): 放在 Nacos，设置权限控制
- **环境相关配置**: 按环境拆分 (dev/test/prod)
- **动态路由规则**: 独立配置文件，支持热更新
- **公共配置**: 提取为 shared-configs

---

### 2. 配置命名规范

```
格式：{应用名}-{环境}.yaml

示例:
- base-gateway-dev.yaml      # 开发环境
- base-gateway-test.yaml     # 测试环境
- base-gateway-prod.yaml     # 生产环境
- base-gateway-router.json   # 路由规则 (所有环境共享)
```

---

### 3. 配置分组策略

```yaml
# 方案一：按应用分组 (推荐)
Group: DEFAULT_GROUP
- base-gateway-dev.yaml
- base-gateway-router.json

# 方案二：按环境分组
Group: DEV_GROUP
- base-gateway.yaml

Group: PROD_GROUP
- base-gateway.yaml
```

---

### 4. 配置版本管理

- Nacos 配置每次修改都有版本号
- 重要变更前先备份配置
- 记录配置变更历史

---

## 📞 技术支持

如有问题，请查阅:

- [Spring Cloud Alibaba Nacos 官方文档](https://spring-cloud-alibaba-group.github.io/github-pages/hoxton/zh-cn/index.html)
- [Nacos 官方文档](https://nacos.io/zh-cn/docs/quick-start.html)
- [项目内部 Wiki](http://wiki.internal/gateway)

---

**文档版本**: v1.0  
**创建时间**: 2026-04-01  
**维护者**: 架构组  
**审核状态**: ✅ 已审核
