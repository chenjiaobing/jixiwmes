# base-cloud-module微服务模块结构说明

## 一、模块组织方式

### 1.1 目录结构

```
base-cloud-module/
├── pom.xml (父 POM)
├── base-cloud-gateway/          # 统一网关服务
├── base-cloud-nacos/            # Nacos 配置中心
├── base-cloud-system-start/     # 系统启动服务
├── base-cloud-lw/               # LW 业务模块
├── base-cloud-cus/              # 客户管理模块
├── base-cloud-supplier/         # 供应商管理模块
├── base-cloud-wms-basic/        # WMS 基础数据服务 [新增]
├── base-cloud-wms-inbound/      # WMS 入库服务 [待开发]
├── base-cloud-wms-outbound/     # WMS 出库服务 [待开发]
└── ...                          # 其他业务模块
```

### 1.2 命名规范

**格式**: `base-cloud-{业务域}-{子业务}`

示例:
- `base-cloud-wms-basic` - WMS 基础数据服务
- `base-cloud-wms-inbound` - WMS 入库服务
- `base-cloud-mes-workorder` - MES 工单服务（未来）

## 二、技术架构

### 2.1 统一技术栈

所有微服务模块统一使用以下技术：

| 技术领域 | 技术选型 | 版本 |
|---------|---------|------|
| 服务注册 | Nacos Discovery | 1.4.x |
| 配置中心 | Nacos Config | 1.4.x |
| 流量治理 | Sentinel | 1.8.x |
| 服务调用 | OpenFeign | - |
| 网关 | Spring Cloud Gateway | - |
| 数据库 | MySQL | 8.0.x |
| ORM | MyBatis Plus | 3.4.3.1 |
| 连接池 | Druid | 1.1.22 |
| 缓存 | Redis | 6.x |

### 2.2 依赖管理

**父 POM (base-boot-parent)**:
```xml
<dependencyManagement>
    <dependencies>
        <!-- Spring Cloud -->
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-dependencies</artifactId>
            <version>${spring-cloud.version}</version>
        </dependency>
        
        <!-- Spring Cloud Alibaba -->
        <dependency>
            <groupId>com.alibaba.cloud</groupId>
            <artifactId>spring-cloud-alibaba-dependencies</artifactId>
            <version>${spring-cloud-alibaba.version}</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```

**子模块 POM 示例**:
```xml
<parent>
    <artifactId>base-cloud-module</artifactId>
    <groupId>com.base.boot</groupId>
    <version>2.4.6</version>
</parent>

<dependencies>
    <!-- Nacos 注册中心 -->
    <dependency>
        <groupId>com.alibaba.cloud</groupId>
        <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
    </dependency>
    
    <!-- Nacos 配置中心 -->
    <dependency>
        <groupId>com.alibaba.cloud</groupId>
        <artifactId>spring-cloud-starter-alibaba-nacos-config</artifactId>
    </dependency>
    
    <!-- Sentinel 流量治理 -->
    <dependency>
        <groupId>com.alibaba.cloud</groupId>
        <artifactId>spring-cloud-starter-alibaba-sentinel</artifactId>
    </dependency>
</dependencies>
```

## 三、服务注册与发现

### 3.1 Nacos 配置

所有微服务统一注册到 Nacos：

**application.yml**:
```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: ${NACOS_SERVER_ADDR:127.0.0.1:8848}
        namespace: ${NACOS_NAMESPACE:dev}
        group: DEFAULT_GROUP
        enabled: true
```

### 3.2 服务列表

在 Nacos 控制台可以看到以下服务：

| 服务名 | 端口 | 说明 |
|-------|------|------|
| base-cloud-gateway | 8080 | 统一网关 |
| base-cloud-wms-basic | 8081 | WMS 基础数据 |
| base-cloud-lw | 8090 | LW 业务 |
| base-cloud-cus | 8091 | 客户管理 |
| base-cloud-supplier | 8092 | 供应商管理 |

## 四、Gateway 统一网关

### 4.1 路由配置

所有微服务接口通过 Gateway 统一转发：

**base-cloud-gateway/application.yml**:
```yaml
spring:
  cloud:
    gateway:
      routes:
        # WMS 基础数据服务
        - id: base-cloud-wms-basic
          uri: lb://base-cloud-wms-basic
          predicates:
            - Path=/wms/basic/**
          filters:
            - StripPrefix=2
            - name: SentinelGatewayFilter
        
        # LW 业务服务
        - id: base-cloud-lw
          uri: lb://base-cloud-lw
          predicates:
            - Path=/lw/**
          filters:
            - StripPrefix=1
```

### 4.2 访问路径

**外部访问统一通过 Gateway**:

```
客户端请求 → Gateway (8080) → 微服务

示例:
http://localhost:8080/wms/basic/api/base/bin/BIN001
         ↓
Gateway 路由到 → http://localhost:8081/api/base/bin/BIN001
```

## 五、服务间调用

### 5.1 Feign Client 定义

**包路径**: `com.base.boot.feign.client`

**示例代码**:
```java
@FeignClient(
    name = "base-cloud-wms-basic", 
    fallbackFactory = BasicServiceFallbackFactory.class
)
public interface BasicServiceClient {
    @GetMapping("/api/base/bin/{binNo}")
    Result<BaseBin> getBinByNo(@PathVariable String binNo);
}
```

### 5.2 降级工厂

**包路径**: `com.base.boot.feign.client.fallback`

```java
@Slf4j
@Component
public class BasicServiceFallbackFactory implements FallbackFactory<BasicServiceClient> {
    @Override
    public BasicServiceClient create(Throwable cause) {
        return new BasicServiceClient() {
            @Override
            public Result<BaseBin> getBinByNo(String binNo) {
                log.error("调用异常", cause);
                return Result.error("服务调用失败");
            }
        };
    }
}
```

## 六、配置文件说明

### 6.1 环境隔离

通过 profiles 实现多环境配置：

```yaml
spring:
  profiles:
    active: dev  # 可选：dev, test, prod
```

### 6.2 配置中心

从 Nacos 配置中心读取共享配置：

```yaml
spring:
  cloud:
    nacos:
      config:
        server-addr: ${NACOS_SERVER_ADDR:127.0.0.1:8848}
        file-extension: yaml
        shared-configs:
          - data-id: common-config.yaml
            refresh: true
```

### 6.3 环境变量

支持通过环境变量覆盖配置：

```bash
# 启动时指定
java -jar base-cloud-wms-basic.jar \
  --NACOS_SERVER_ADDR=192.168.1.100:8848 \
  --MYSQL_HOST=192.168.1.101 \
  --REDIS_HOST=192.168.1.102
```

## 七、数据库设计

### 7.1 数据库拆分原则

每个微服务独立数据库：

| 服务 | 数据库名 | 说明 |
|------|---------|------|
| base-cloud-wms-basic | wms_basic | 基础数据 |
| base-cloud-wms-inbound | wms_inbound | 入库业务 |
| base-cloud-wms-outbound | wms_outbound | 出库业务 |
| base-cloud-lw | lw_business | LW 业务 |
| base-cloud-cus | cus_customer | 客户管理 |

### 7.2 数据库初始化

执行 SQL 脚本创建数据库和表：

```bash
# WMS 基础数据服务
mysql -uroot -p < sql/init-wms-basic.sql
```

## 八、部署方式

### 8.1 Docker Compose 部署

**docker-compose.yml**:
```yaml
version: '3.8'

services:
  nacos:
    image: nacos/nacos-server:1.4.1
    container_name: nacos
    environment:
      - MODE=standalone
  
  base-cloud-wms-basic:
    build: ./base-cloud-wms-basic
    container_name: wms-basic
    environment:
      - NACOS_SERVER_ADDR=nacos:8848
      - MYSQL_HOST=mysql
      - REDIS_HOST=redis
    depends_on:
      - nacos
      - mysql
      - redis
```

### 8.2 启动命令

```bash
# 一键启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f base-cloud-wms-basic
```

## 九、监控运维

### 9.1 Spring Boot Admin

访问地址：http://localhost:8088

功能：
- 服务健康检查
- JVM 监控
- 日志级别调整
- 线程 Dump

### 9.2 Sentinel Dashboard

访问地址：http://localhost:8858

功能：
- 实时流量监控
- 限流降级规则
- 热点参数限流
- 系统自适应保护

### 9.3 SkyWalking APM

访问地址：http://localhost:8088

功能：
- 链路追踪
- 性能分析
- 依赖关系梳理
- 慢 SQL 诊断

## 十、开发指南

### 10.1 创建新微服务模块

**步骤**:

1. **创建目录结构**:
```bash
base-cloud-module/
└── base-cloud-xxx/
    ├── src/
    │   ├── main/
    │   │   ├── java/
    │   │   └── resources/
    │   └── test/
    └── pom.xml
```

2. **编写 pom.xml**:
```xml
<parent>
    <artifactId>base-cloud-module</artifactId>
    <groupId>com.base.boot</groupId>
    <version>2.4.6</version>
</parent>

<artifactId>base-cloud-xxx</artifactId>
```

3. **创建启动类**:
```java
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@ComponentScan(basePackages = {"com.base.boot.basecloud.xxx", "com.base.common"})
@MapperScan("com.base.boot.basecloud.xxx.mapper")
public class XxxServiceApplication {
    static void main(String[] args) {
        SpringApplication.run(XxxServiceApplication.class, args);
    }
}
```

4. **编写配置文件**:
```yaml
server:
  port: 80xx

spring:
  application:
    name: base-cloud-xxx
  cloud:
    nacos:
      discovery:
        server-addr: ${NACOS_SERVER_ADDR:127.0.0.1:8848}
```

5. **添加到父 POM**:
```xml
<modules>
    <module>base-cloud-xxx</module>
</modules>
```

### 10.2 最佳实践

1. **包命名规范**:
   - 基础包：`com.base.boot.basecloud.{模块名}`
   - 实体类：`com.base.boot.basecloud.{模块名}.entity`
   - Mapper: `com.base.boot.basecloud.{模块名}.mapper`
   - Service: `com.base.boot.basecloud.{模块名}.service`
   - Controller: `com.base.boot.basecloud.{模块名}.controller`

2. **统一响应格式**:
```java
@Data
public class Result<T> implements Serializable {
    private Integer code;
    private String message;
    private T result;
    private Long timestamp;
    
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setResult(data);
        result.setTimestamp(System.currentTimeMillis());
        return result;
    }
}
```

3. **统一异常处理**:
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error("系统繁忙，请稍后再试");
    }
}
```

## 十一、常见问题

### Q1: 服务注册不到 Nacos？

**检查项**:
1. Nacos 是否正常运行
2. 网络是否连通
3. namespace 配置是否正确
4. 服务名是否符合规范

### Q2: Gateway 无法路由？

**检查项**:
1. 服务是否在 Nacos 中注册
2. 路由配置是否正确
3. 谓词配置是否匹配
4. Filter 配置是否正确

### Q3: Feign 调用超时？

**解决方案**:
```yaml
feign:
  client:
    config:
      default:
        connectTimeout: 10000
        readTimeout: 30000
```

## 十二、总结

base-cloud-module 采用统一的微服务架构设计：

✅ **统一技术栈** - 所有模块使用相同的技术和版本  
✅ **统一注册中心** - 全部服务注册到 Nacos  
✅ **统一网关** - 所有接口通过 Gateway 转发  
✅ **统一配置** - 配置中心管理所有配置  
✅ **统一监控** - Sentinel + SkyWalking 监控体系  

这种设计带来了以下优势：

- **易于维护**: 统一的技术栈降低学习成本
- **易于扩展**: 标准化的模块结构便于快速开发新服务
- **易于运维**: 统一的监控和日志体系
- **高可用性**: 完善的熔断降级机制

---

*文档版本：v1.0*  
*创建日期：2026-03-29*  
*最后更新：2026-03-29*
