# MES 模块集成到 System 微服务 - 完整指南

**日期**: 2026-03-29  
**状态**: ✅ 已完成配置  

---

## 📋 目录

1. [集成概述](#集成概述)
2. [已完成的工作](#已完成的工作)
3. [配置步骤](#配置步骤)
4. [启动验证](#启动验证)
5. [故障排查](#故障排查)

---

## 集成概述

本指南详细说明如何将 `base-boot-module-mes` 模块集成到 `base-cloud-system-start` 微服务启动模块中。

### 模块结构

```
base-boot-module-mes/
├── src/main/java/com/base/modules/mes/
│   ├── controller/      # MES 控制器层（12 个 Controller）
│   ├── domain/          # MES 实体类（19 个 Entity）
│   ├── mapper/          # MES 数据访问层（10 个 Mapper）
│   ├── service/         # MES 业务逻辑层（13 个 Service）
│   ├── algorithm/       # 排程算法模块
│   ├── cal/             # 日历管理模块
│   ├── eam/             # 设备管理模块
│   ├── md/              # 基础数据模块
│   ├── pm/              # 工艺管理模块
│   ├── pro/             # 生产管理模块
│   ├── qm/              # 质量管理模块
│   ├── rpt/             # 报表模块
│   ├── sys/             # 系统模块
│   ├── util/            # 工具类
│   ├── utils/           # 工具类
│   ├── wms/             # WMS 集成
│   └── workflow/        # 工作流模块
```

### 集成功能

✅ **生产管理**
- 工单管理 (ProWorkorder)
- 工序管理 (ProProcess)
- 工艺路线 (ProRoute)
- 生产报工 (ProFeedback)
- 生产追溯 (ProductionTraceability)

✅ **质量管理**
- 质量检验 (QualityInspection)

✅ **设备管理**
- 设备维护 (EquipmentMaintenance)

✅ **基础数据**
- BOM 管理 (BaseBom)

✅ **高级功能**
- 混合智能排程算法
- Activiti 工作流引擎
- Quartz 定时任务
- Redis 缓存支持

---

## 已完成的工作

### ✅ 1. Maven 依赖配置

**文件**: `base-cloud-system-start/pom.xml`

已添加 MES 模块依赖（第 32-36 行）：

```xml
<!-- 引入 base-boot-module-mes 依赖 -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-boot-module-mes</artifactId>
</dependency>
```

### ✅ 2. 启动类包扫描配置

**文件**: `BaseSystemCloudApplication.java`

已修改启动类，添加 Mapper 扫描：

```java
@SpringBootApplication(exclude = MongoAutoConfiguration.class)
@ComponentScan({"org.jeecg", "com.base"})
@EnableFeignClients(basePackages = {"org.jeecg", "com.base"})
@MapperScan({
    "org.jeecg.**.mapper", 
    "com.base.**.mapper", 
    "com.base.modules.mes.mapper"
})
@EnableScheduling
@EnableAsync
public class BaseSystemCloudApplication extends SpringBootServletInitializer {
    // ...
}
```

**关键改动**:
- ✅ 导入 `org.mybatis.spring.annotation.MapperScan`
- ✅ 添加 `@MapperScan` 注解，包含 MES 模块的 mapper 路径

---

## 配置步骤

### Step 1: Nacos 配置中心设置

#### 1.1 登录 Nacos 控制台

访问：http://localhost:8848/nacos  
默认账号：nacos / nacos

#### 1.2 创建或编辑配置文件

**配置文件 ID**: `base-dev-mssql.yaml`  
**分组**: DEFAULT_GROUP  
**描述**: MES 模块集成配置

#### 1.3 复制配置内容

打开文件：`base-cloud-system-start/src/main/resources/nacos-config-example.yaml`

复制全部内容，粘贴到 Nacos 配置编辑器中。

#### 1.4 修改数据库连接

找到以下配置项并修改：

```yaml
spring:
  datasource:
    druid:
      url: jdbc:sqlserver://localhost:1433;DatabaseName=YOUR_DATABASE_NAME
      username: sa
      password: YOUR_PASSWORD
```

**修改为实际值**:
- `YOUR_DATABASE_NAME`: 你的 MES 数据库名称
- `YOUR_PASSWORD`: 数据库密码

#### 1.5 发布配置

点击 Nacos 控制台右上角的 **"发布"** 按钮保存配置。

---

### Step 2: 数据库准备

#### 2.1 创建数据库

```sql
CREATE DATABASE MES_DB;
GO
```

#### 2.2 执行建表脚本

如果有 MES 模块的 SQL 脚本，在数据库中执行：

```bash
# 示例（如果有的话）
sqlcmd -S localhost -U sa -P YOUR_PASSWORD -d MES_DB -i mes_schema.sql
```

#### 2.3 Activiti 自动建表

首次启动时，Activiti 会自动创建以下表：
- ACT_RE_* : 资源库表（流程定义和部署）
- ACT_RU_* : 运行时表（正在执行的流程）
- ACT_HI_* : 历史表（已结束的流程）
- ACT_GE_* : 通用表

---

### Step 3: 编译项目

```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-system-start
mvn clean compile
```

**预期结果**: 
```
[INFO] BUILD SUCCESS
[INFO] Total time:  10.567 s
```

---

### Step 4: 打包项目

```bash
mvn clean package -DskipTests
```

**预期结果**: 
```
[INFO] Building jar: D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-system-start\target\base-cloud-system-start-2.4.6.jar
[INFO] BUILD SUCCESS
```

---

## 启动验证

### Step 1: 启动服务

```bash
java -jar target/base-cloud-system-start-2.4.6.jar
```

或者使用 Maven：

```bash
mvn spring-boot:run
```

### Step 2: 观察启动日志

#### ✅ 关键日志检查点

**1. Spring Boot 启动**
```
  ____                                   _         __  __             _
 | __ )  ___   __ _ _ __ ___   ___    __| | ___   |  \/  | __ _ _ __ (_)_ __   ___ _ __
 |  _ \ / _ \ / _` | '_ ` _ \ / _ \  / _` |/ _ \  | |\/| |/ _` | '_ \| | '_ \ / _ \ '__|
 | |_) | (_) | (_| | | | | | |  __/ | (_| |  __/  | |  | | (_| | |_) | | |_) |  __/ |
 |____/ \___/ \__,_|_| |_| |_|\___|  \__,_|\___|  |_|  |_|\__,_| .__/|_| .__/ \___|_|
                                                               |_|     |_|

Starting BaseSystemCloudApplication on ...
```

**2. 数据库连接成功**
```
HikariPool-1 - Start completed.
Initializing MyBatis SqlSessionFactory...
MyBatis SqlSessionFactory initialized successfully.
```

**3. MES 模块组件加载**
```
Mapped "{[/mes/api/pro/workorder/**]}" onto ...
Mapped "{[/mes/api/pro/process/**]}" onto ...
Mapped "{[/mes/api/pro/route/**]}" onto ...
Mapped "{[/mes/api/qm/inspection/**]}" onto ...
Mapped "{[/mes/api/eam/maintenance/**]}" onto ...
Loading MES module controllers...
```

**4. Activiti 工作流初始化**
```
Checking database schema for Activiti...
Creating default schema if necessary...
Deploying process definitions...
Activiti engine initialized successfully.
```

**5. Quartz 定时任务启动**
```
Scheduler MESScheduler_$_NON_CLUSTERED started.
Quartz scheduler initialized successfully.
```

**6. 启动完成**
```
----------------------------------------------------------
	Application Base-Boot is running! Access URLs:	
	Local: 		http://localhost:9001/doc.html
	External: 	http://192.168.x.x:9001/doc.html
	Swagger 文档：http://192.168.x.x:9001/doc.html
----------------------------------------------------------
```

### Step 3: API 接口验证

#### 3.1 访问 Swagger UI

浏览器打开：http://localhost:9001/doc.html

#### 3.2 检查 MES 模块接口

在 Swagger UI 中查找以下接口组：

**✅ 生产管理接口**
- `/mes/api/pro/workorder/**` - 工单管理
- `/mes/api/pro/process/**` - 工序管理
- `/mes/api/pro/route/**` - 工艺路线
- `/mes/api/pro/feedback/**` - 生产报工
- `/mes/api/pro/traceability/**` - 生产追溯

**✅ 质量管理接口**
- `/mes/api/qm/inspection/**` - 质量检验

**✅ 设备管理接口**
- `/mes/api/eam/maintenance/**` - 设备维护

**✅ 基础数据接口**
- `/mes/api/md/bom/**` - BOM 管理

#### 3.3 测试接口

选择一个简单的接口进行测试，例如：

```http
GET /mes/api/pro/workorder/list
Authorization: Bearer YOUR_TOKEN
```

**预期响应**:
```json
{
  "success": true,
  "code": 200,
  "message": "操作成功",
  "data": []
}
```

---

## 故障排查

### 问题 1: 找不到 Mapper 接口

**错误信息**:
```
org.apache.ibatis.binding.BindingException: Invalid bound statement (not found)
```

**解决方案**:

1. 检查 Nacos 配置中的 `mybatis-plus.mapper-locations`:
```yaml
mybatis-plus:
  mapper-locations: classpath*:/com/base/modules/mes/mapper/**/*.xml
```

2. 确认 Mapper XML 文件存在:
```bash
find . -name "*Mapper.xml" | grep mes
```

3. 清理并重新编译:
```bash
mvn clean compile
```

---

### 问题 2: 数据库连接失败

**错误信息**:
```
com.microsoft.sqlserver.jdbc.SQLServerException: Cannot create PoolableConnectionFactory
```

**解决方案**:

1. 检查 SQL Server 服务是否启动:
```bash
# Windows
services.msc
# 找到 SQL Server (MSSQLSERVER) 服务，确保状态为"正在运行"
```

2. 验证数据库连接:
```bash
sqlcmd -S localhost -U sa -P YOUR_PASSWORD
```

3. 检查 Nacos 配置:
```yaml
spring:
  datasource:
    druid:
      url: jdbc:sqlserver://localhost:1433;DatabaseName=YOUR_DB
      username: sa
      password: YOUR_PASSWORD
      driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver
```

---

### 问题 3: Activiti 表不存在

**错误信息**:
```
org.activiti.engine.ActivitiException: Table 'ACT_RE_PROCDEF' doesn't exist
```

**解决方案**:

1. 检查 Nacos 配置:
```yaml
spring:
  activiti:
    database-schema-update: true
    enabled: true
```

2. 手动执行建表脚本（可选）:
下载 Activiti 建表脚本并执行：
https://github.com/Activiti/Activiti/blob/develop/activiti-engine/src/main/resources/db/create/activiti.mssql.create.engine.sql

---

### 问题 4: 包扫描不到 MES 组件

**错误信息**:
```
org.springframework.beans.factory.NoSuchBeanDefinitionException: No qualifying bean of type 'com.base.modules.mes.service.ProWorkorderService' available
```

**解决方案**:

1. 检查启动类的 `@ComponentScan`:
```java
@ComponentScan({"org.jeecg", "com.base"})
```
确保包含 `com.base`，这会自动扫描 `com.base.modules.mes`

2. 检查 Service 类是否有 `@Service` 注解:
```java
@Service
public class ProWorkorderServiceImpl implements IProWorkorderService {
    // ...
}
```

---

### 问题 5: Redis 连接失败

**错误信息**:
```
org.springframework.data.redis.RedisConnectionFailureException: Cannot get Jedis connection
```

**解决方案**:

1. 检查 Redis 服务是否启动:
```bash
# Windows
redis-server --service-start

# Linux
sudo systemctl start redis
```

2. 验证 Redis 连接:
```bash
redis-cli ping
# 应返回：PONG
```

3. 检查 Nacos 配置:
```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password: 
```

---

### 问题 6: Lombok 未生效

**错误信息**:
```
error: cannot find symbol
  symbol:   method getXxx()
  location: class com.base.modules.mes.domain.Xxx
```

**解决方案**:

1. 在 IntelliJ IDEA 中启用注解处理器:
```
File -> Settings -> Build, Execution, Deployment -> Compiler -> Annotation Processors
☑ Enable annotation processing
Apply -> OK
```

2. 清理缓存并重启:
```
File -> Invalidate Caches / Restart -> Invalidate and Restart
```

3. 重新编译:
```bash
mvn clean compile
```

---

## 性能优化建议

### 1. 数据库连接池优化

```yaml
spring:
  datasource:
    druid:
      initial-size: 10        # 初始连接数
      min-idle: 10            # 最小空闲连接
      max-active: 100         # 最大活跃连接
      max-wait: 30000         # 获取连接最大等待时间 (ms)
```

### 2. MyBatis 缓存配置

```yaml
mybatis-plus:
  configuration:
    cache-enabled: true       # 开启二级缓存
    local-cache-scope: SESSION
```

### 3. Redis 连接池优化

```yaml
spring:
  redis:
    lettuce:
      pool:
        max-active: 20        # 最大连接数
        max-idle: 10          # 最大空闲连接
        min-idle: 5           # 最小空闲连接
```

---

## 总结

### ✅ 已完成

- [x] Maven 依赖配置
- [x] 启动类包扫描配置
- [x] Mapper 扫描配置
- [x] Nacos 配置示例文件
- [x] 集成指南文档

### ⏳ 待完成

- [ ] 在 Nacos 中创建配置文件
- [ ] 修改数据库连接信息
- [ ] 编译并打包项目
- [ ] 启动服务验证
- [ ] API 接口测试

### 📋 下一步操作

1. **立即执行**: 登录 Nacos 创建 `base-dev-mssql.yaml` 配置文件
2. **修改配置**: 更新数据库连接信息
3. **编译验证**: `mvn clean compile`
4. **启动测试**: `java -jar target/base-cloud-system-start-2.4.6.jar`
5. **API 验证**: 访问 http://localhost:9001/doc.html

---

*文档版本：v1.0*  
*创建日期：2026-03-29*  
*最后更新：2026-03-29 16:00*  
*状态：配置完成，待 Nacos 设置后验证*
