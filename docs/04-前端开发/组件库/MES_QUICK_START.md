# MES 模块集成 - 快速实施指南

**状态**: ✅ 配置已完成，可直接使用  
**更新时间**: 2026-03-29  

---

## 📋 集成概述

本文档提供 MES 模块集成到 `base-cloud-system-start` 微服务的完整步骤。

### ✅ 已完成的配置

1. **Maven 依赖** - 已在 `pom.xml` 中添加 MES 模块依赖
2. **包扫描配置** - 已在启动类添加 `@MapperScan` 扫描 MES 的 mapper
3. **Nacos 配置示例** - 已创建完整的配置文件模板

---

## 🚀 快速实施步骤（5 分钟完成）

### Step 1: 登录 Nacos 控制台

```
地址：http://localhost:8848/nacos
账号：nacos
密码：nacos
```

### Step 2: 创建配置文件

1. 进入 **配置管理 -> 配置列表**
2. 点击 **+** 号创建新配置
3. 填写配置信息：

```yaml
Data ID: base-dev-mssql.yaml
Group: DEFAULT_GROUP
配置格式: YAML
```

### Step 3: 复制配置内容

打开文件：`base-cloud-system-start/src/main/resources/nacos-config-example.yaml`

**复制全部内容**，粘贴到 Nacos 配置编辑器中。

> ⚠️ **重要提示**：配置文件已经包含了您提供的数据库连接信息：
> - URL: `jdbc:sqlserver://127.0.0.1:1433;SelectMethod=cursor;DatabaseName=rbwms`
> - 用户名：`sa`
> - 密码：`Cjb@860920`

### Step 4: 发布配置

点击右下角 **"发布"** 按钮保存配置。

---

## 🔧 验证集成（可选但推荐）

### 方式一：使用验证脚本

```bash
cd D:\项目代码\jixiwmes\java
python verify_mes_simple.py
```

**预期输出**：
```
✓ 启动类配置文件存在
✓ Mapper 扫描注解
✓ MES Mapper 路径
✓ POM 文件存在
✓ MES 模块依赖
✓ Nacos 配置示例文件存在
✓ 集成指南文档存在
✓ MES 模块目录存在
  ✓ controller/
  ✓ service/
  ✓ mapper/
  ✓ domain/
✓ MES_INTEGRATION_GUIDE.md 文件存在

通过的步骤：6/6
完成率：100.0%

🎉 所有验证步骤通过！MES 模块已成功集成！
```

### 方式二：手动编译验证

```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-system-start
mvn clean compile
```

**预期结果**：
```
[INFO] BUILD SUCCESS
[INFO] Total time:  X.XXX s
```

---

## ▶️ 启动并测试

### Step 1: 启动服务

```bash
# 方式一：直接运行 JAR
java -jar target/base-cloud-system-start-2.4.6.jar

# 方式二：Maven 运行
mvn spring-boot:run
```

### Step 2: 观察启动日志

**关键日志检查点**：

✅ **Spring Boot 启动成功**
```
Application Base-Boot is running! Access URLs:
Local:      http://localhost:9001/doc.html
External:   http://x.x.x.x:9001/doc.html
```

✅ **数据库连接成功**
```
HikariPool-1 - Start completed.
Initializing MyBatis SqlSessionFactory...
```

✅ **MES 模块加载成功**
```
Mapped "{[/mes/api/pro/workorder/**]}" onto ...
Mapped "{[/mes/api/pro/process/**]}" onto ...
Loading MES module controllers...
```

✅ **Activiti 工作流初始化**
```
Checking database schema for Activiti...
Activiti engine initialized successfully.
```

### Step 3: 访问 Swagger UI

浏览器打开：`http://localhost:9001/doc.html`

**检查是否有以下 MES 接口**：

- `/mes/api/pro/workorder/**` - 工单管理
- `/mes/api/pro/process/**` - 工序管理  
- `/mes/api/pro/route/**` - 工艺路线
- `/mes/api/qm/inspection/**` - 质量检验
- `/mes/api/eam/maintenance/**` - 设备维护
- `/mes/api/md/bom/**` - BOM 管理

---

## 🛠️ 故障排查

### 问题 1: 找不到 MES 的 Mapper

**错误**：`Invalid bound statement (not found)`

**解决**：
```bash
# 1. 检查 Nacos 配置中的 mapper-locations
mybatis-plus:
  mapper-locations: |
    classpath*:org/jeecg/modules/**/xml/*Mapper.xml
    classpath*:com/base/modules/**/xml/*Mapper.xml
    classpath*:com/base/modules/mes/mapper/**/*.xml

# 2. 清理重新编译
mvn clean compile
```

### 问题 2: 数据库连接失败

**错误**：`Cannot create PoolableConnectionFactory`

**解决**：
1. 确认 SQL Server 服务已启动
2. 验证数据库存在：
```sql
SELECT name FROM sys.databases WHERE name = 'rbwms';
```
3. 检查 Nacos 配置中的数据库连接信息

### 问题 3: Activiti 表不存在

**错误**：`Table 'ACT_RE_PROCDEF' doesn't exist`

**解决**：
确保 Nacos 配置中包含：
```yaml
spring:
  activiti:
    enabled: true
    database-schema-update: true
```

首次启动会自动创建 Activiti 表。

### 问题 4: Redis 连接失败

**错误**：`Cannot get Jedis connection`

**解决**：
```bash
# 检查 Redis 服务
redis-cli ping
# 应返回：PONG
```

---

## 📊 集成成果

### ✅ 已集成的 MES 功能模块

| 模块 | 包路径 | 功能说明 |
|------|--------|----------|
| **生产管理** | `com.base.modules.mes.pro` | 工单、工序、工艺路线、报工 |
| **质量管理** | `com.base.modules.mes.qm` | 质量检验 |
| **设备管理** | `com.base.modules.mes.eam` | 设备维护 |
| **基础数据** | `com.base.modules.mes.md` | BOM 管理 |
| **生产追溯** | `com.base.modules.mes.pro.traceability` | 产品追溯 |
| **智能排程** | `com.base.modules.mes.algorithm` | APS 排程算法 |
| **工作流** | `com.base.modules.mes.workflow` | Activiti 工作流 |

### 📦 包含的资源

- **12 个 Controller** - REST API 接口
- **10 个 Mapper** - 数据访问层
- **13 个 Service** - 业务逻辑层
- **19 个 Domain** - 实体类
- **多个工具类和算法模块**

---

## 📝 下一步建议

### 立即执行

1. ✅ **在 Nacos 中创建配置文件** (base-dev-mssql.yaml)
2. ✅ **发布配置**
3. ✅ **编译验证** (`mvn clean compile`)
4. ✅ **启动服务** (`java -jar target/*.jar`)
5. ✅ **访问 Swagger UI** (http://localhost:9001/doc.html)

### 后续优化

1. **数据库优化** - 根据实际使用情况调整连接池大小
2. **缓存策略** - 配置 Redis 缓存热点数据
3. **日志级别** - 生产环境调整为 INFO 或 WARN
4. **监控告警** - 集成 Prometheus + Grafana

---

## 📚 相关文档

- **完整集成指南**: `MES_INTEGRATION_GUIDE.md`
- **配置示例**: `nacos-config-example.yaml`
- **验证脚本**: `verify_mes_simple.py`

---

*文档版本：v2.0*  
*创建日期：2026-03-29*  
*最后更新：2026-03-29 16:30*  
*状态：立即可用*
