# JIXIWMS 微服务启动错误修复指南 (JDK8)

**版本**: v1.0  
**最后更新**: 2026-04-01  
**运行环境**: JDK 1.8

---

## 📋 目录

- [快速启动](#快速启动)
- [常见启动错误及修复](#常见启动错误及修复)
- [数据库相关问题](#数据库相关问题)
- [Redis 相关问题](#redis 相关问题)
- [Nacos 相关问题](#nacos 相关问题)
- [端口占用问题](#端口占用问题)
- [内存溢出问题](#内存溢出问题)
- [Maven 构建问题](#maven 构建问题)

---

## 🚀 快速启动

### 方式一：使用启动脚本 (推荐) ⭐⭐⭐

```powershell
cd d:\项目代码\jixiwmes
.\start-all-services-jdk8.ps1
```

**优点**:
- ✅ 自动检查 JDK8 环境
- ✅ 按顺序启动服务 (Nacos → Gateway → System)
- ✅ 自动验证启动结果
- ✅ 友好的错误提示
- ✅ JVM 参数优化 (JDK8)

---

### 方式二：手动启动

#### Step 1: 启动 Nacos

```bash
cd d:\项目代码\jixiwmes\java\nacos\bin
startup.cmd -m standalone
```

等待 30 秒，访问：http://localhost:8848/nacos  
账号：nacos/nacos

---

#### Step 2: 构建并启动 Gateway

```bash
cd d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway

# 构建 (JDK8)
mvn clean package -DskipTests -Dmaven.compiler.source=1.8 -Dmaven.compiler.target=1.8

# 启动
java -Xms512m -Xmx1024m -jar target\base-cloud-gateway-2.4.6.jar --spring.profiles.active=dev
```

---

#### Step 3: 构建并启动 System

```bash
cd d:\项目代码\jixiwmes\java\base-boot-module-system

# 构建 (JDK8)
mvn clean package -DskipTests -Dmaven.compiler.source=1.8 -Dmaven.compiler.target=1.8

# 启动
java -Xms1024m -Xmx2048m -jar target\base-boot-module-system-2.4.6.jar --spring.profiles.active=dev
```

---

## 🔧 常见启动错误及修复

### 错误 1: Java 版本不兼容

**错误信息**:
```
UnsupportedClassVersionError: Unsupported major.minor version 52.0
```

**原因**: 
- 使用了 JDK 7 或更低版本
- 项目需要 JDK 8

**解决方案**:

```bash
# 1. 检查 Java 版本
java -version

# 应该看到类似输出:
# java version "1.8.0_xxx"
# Java(TM) SE Runtime Environment (build 1.8.0_xxx-bxx)

# 2. 如果版本不对，安装 JDK 8
# 下载地址：https://www.oracle.com/java/technologies/javase/javase8-archive-downloads.html

# 3. 设置 JAVA_HOME 环境变量
# 右键此电脑 → 属性 → 高级系统设置 → 环境变量
# 新建系统变量:
#   变量名：JAVA_HOME
#   变量值：C:\Program Files\Java\jdk1.8.0_xxx

# 4. 更新 Path 变量
# 在 Path 中添加：%JAVA_HOME%\bin
```

---

### 错误 2: 找不到或无法加载主类

**错误信息**:
```
Error: Could not find or load main class
```

**原因**: 
- JAR 文件路径不正确
- JAR 文件不存在

**解决方案**:

```bash
# 1. 确认 JAR 文件存在
dir target\*.jar

# 2. 使用完整路径 (绝对路径)
java -jar "d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway\target\base-cloud-gateway-2.4.6.jar"

# 3. 或者先 cd 到目标目录
cd d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway
java -jar target\base-cloud-gateway-2.4.6.jar

# 4. 如果 JAR 不存在，需要先构建
mvn clean package -DskipTests
```

---

### 错误 3: 端口已被占用

**错误信息**:
```
Port 9999 was already in use
```

**原因**: 该端口已有进程在运行

**解决方案**:

```powershell
# 方案 A: 查找并停止占用端口的进程
netstat -ano | findstr :9999
# 假设输出：TCP 0.0.0.0:9999 LISTENING 12345
$pid = 12345
Stop-Process -Id $pid -Force

# 方案 B: 修改启动端口
# 编辑 application.yml，修改 server.port: 9998
```

**详细处理**: 参见 [端口占用问题](#端口占用问题)

---

### 错误 4: 连接 Nacos 失败

**错误信息**:
```
com.alibaba.nacos.api.exception.NacosException: Connection refused
```

**原因**: 
- Nacos 未启动
- Nacos 地址配置错误

**解决方案**:

```bash
# 1. 检查 Nacos 是否运行
netstat -ano | findstr :8848

# 2. 如果未运行，启动 Nacos
cd d:\项目代码\jixiwmes\java\nacos\bin
startup.cmd -m standalone

# 3. 验证 Nacos 可访问
curl http://localhost:8848/nacos/

# 4. 检查配置文件中的 Nacos 地址
# application.yml 中应该有:
# spring:
#   cloud:
#     nacos:
#       discovery:
#         server-addr: 127.0.0.1:8848
```

---

### 错误 5: 数据库连接失败

**错误信息**:
```
com.microsoft.sqlserver.jdbc.SQLServerException: 连接到主机 127.0.0.1 失败
```

**原因**: 
- SQL Server 未启动
- 数据库配置错误

**解决方案**:

```bash
# 1. 检查 SQL Server 服务状态
Get-Service -Name "*SQL*"

# 2. 启动 SQL Server
Start-Service MSSQLSERVER

# 3. 检查数据库配置
# application.yml 中应该有:
# spring:
#   datasource:
#     dynamic:
#       datasource:
#         master:
#           url: jdbc:sqlserver://127.0.0.1:1433;DatabaseName=rbwms
#           username: sa
#           password: Cjb@860920
#           driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver
```

**详细处理**: 参见 [数据库相关问题](#数据库相关问题)

---

### 错误 6: Redis 连接失败

**错误信息**:
```
io.lettuce.core.RedisConnectionException: Unable to connect to localhost:6379
```

**原因**: 
- Redis 未启动
- Redis 配置错误

**解决方案**:

```bash
# 1. 检查 Redis 是否运行
netstat -ano | findstr :6379

# 2. 如果未运行，启动 Redis
redis-server

# 3. 检查 Redis 配置
# application.yml 中应该有:
# spring:
#   redis:
#     host: 127.0.0.1
#     port: 6379
#     password: ''
```

**详细处理**: 参见 [Redis 相关问题](#redis 相关问题)

---

### 错误 7: Maven 构建失败

**错误信息**:
```
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin
```

**原因**: 
- Maven 配置问题
- 依赖下载失败
- JDK 版本不匹配

**解决方案**:

```bash
# 1. 清理 Maven 缓存
rm -rf ~/.m2/repository/com/base

# 2. 使用国内镜像加速下载
# 编辑 settings.xml (位于 C:\Users\你的用户名\.m2\)
# 添加阿里云镜像:
# <mirror>
#   <id>aliyun</id>
#   <mirrorOf>central</mirrorOf>
#   <name>Aliyun Maven</name>
#   <url>https://maven.aliyun.com/repository/public</url>
# </mirror>

# 3. 重新构建
mvn clean package -DskipTests -U

# 4. 如果使用 IDEA，尝试 Invalidation Caches / Restart
```

---

### 错误 8: 内存溢出

**错误信息**:
```
java.lang.OutOfMemoryError: Java heap space
```

**原因**: 
- JVM 堆内存设置过小
- 应用占用内存过大

**解决方案**:

```bash
# 1. 增加 JVM 内存配置
# Gateway
java -Xms1024m -Xmx2048m -jar gateway.jar

# System
java -Xms2048m -Xmx4096m -jar system.jar

# 2. 调整 Metaspace 大小
java -XX:MetaspaceSize=256m -XX:MaxMetaspaceSize=512m -jar gateway.jar

# 3. 使用 G1 垃圾回收器 (JDK8u40+)
java -XX:+UseG1GC -Xms2g -Xmx2g -jar gateway.jar
```

**详细处理**: 参见 [内存溢出问题](#内存溢出问题)

---

## 💾 数据库相关问题

### Q1: SQL Server 服务未启动

**症状**: 启动时报数据库连接失败

**解决步骤**:

```bash
# Windows PowerShell
# 1. 检查服务状态
Get-Service -Name MSSQLSERVER

# 2. 启动服务
Start-Service MSSQLSERVER

# 3. 设置自动启动
Set-Service -Name MSSQLSERVER -StartupType Automatic

# 4. 重启服务
Restart-Service MSSQLSERVER
```

---

### Q2: 数据库不存在

**症状**: Login failed for user 'sa'

**解决步骤**:

```sql
-- 使用 SQL Server Management Studio 连接
-- 1. 以 sa 用户登录
-- 2. 创建数据库
CREATE DATABASE rbwms;

-- 3. 导入数据
-- 执行项目中的 SQL 脚本
```

---

### Q3: 数据库表结构缺失

**症状**: Table doesn't exist

**解决步骤**:

```bash
# 1. 找到数据库迁移脚本
# 位置：java/db/updatelog/

# 2. 按顺序执行 SQL 脚本
# 例如: V1.0__init.sql, V2.0__update.sql 等

# 3. 或者使用 Flyway 自动迁移
# application.yml 中配置:
# spring:
#   flyway:
#     enabled: true
#     locations: classpath:db/migration
```

---

## 🔴 Redis 相关问题

### Q1: Redis 无法启动

**症状**: 启动 Redis 时立即退出

**解决步骤**:

```bash
# 1. 检查端口占用
netstat -ano | findstr :6379

# 2. 如果有占用，停止进程
Stop-Process -Id (Get-NetTCPConnection -LocalPort 6379).OwningProcess -Force

# 3. 重新启动 Redis
redis-server

# 4. 检查 Redis 日志
# 默认位置：C:\Program Files\Redis\logs\
```

---

### Q2: Redis 密码认证失败

**症状**: ERR Client sent AUTH, but no password is set

**解决步骤**:

```bash
# 1. 检查 application.yml 中的密码配置
spring:
  redis:
    password: ''  # 空密码

# 2. 如果设置了密码，确保正确
spring:
  redis:
    password: your_password

# 3. 或者在 Redis 中设置密码
redis-cli
> CONFIG SET requirepass your_password
```

---

## 🌐 Nacos 相关问题

### Q1: Nacos 启动失败

**症状**: Nacos 启动后立即退出

**解决步骤**:

```bash
# 1. 检查 Java 版本
java -version
# Nacos 需要 JDK 1.8+

# 2. 检查端口占用
netstat -ano | findstr :8848

# 3. 查看 Nacos 日志
# 位置：java\nacos\logs\

# 4. 单机模式启动
cd java\nacos\bin
startup.cmd -m standalone
```

---

### Q2: Nacos 配置未生效

**症状**: 使用了本地配置而不是 Nacos 配置

**解决步骤**:

```yaml
# 1. 检查 bootstrap 配置
spring:
  cloud:
    bootstrap:
      enabled: true  # 必须启用

# 2. 检查 Nacos 配置
spring:
  cloud:
    nacos:
      config:
        server-addr: 127.0.0.1:8848
        file-extension: yaml
        extension-configs:
          - data-id: base-gateway-dev.yaml
            refresh: true

# 3. 验证 Nacos 中存在配置
# 访问：http://localhost:8848/nacos
# 配置管理 → 配置列表 → 查找 base-gateway-dev.yaml
```

---

## 🔌 端口占用问题

### 常用端口

| 服务 | 端口 | 说明 |
|------|------|------|
| Nacos | 8848 | 注册中心/配置中心 |
| Gateway | 9999 | API 网关 |
| System | 9001 | 系统模块 |
| Redis | 6379 | 缓存 |
| SQL Server | 1433 | 数据库 |
| Sentinel | 8087 | 限流降级监控 |

---

### 解决端口占用

```powershell
# 1. 查看端口占用
netstat -ano | findstr :端口号

# 2. 停止占用端口的进程
$pid = (Get-NetTCPConnection -LocalPort 端口号).OwningProcess
Stop-Process -Id $pid -Force

# 3. 或者修改应用端口
# 编辑 application.yml，修改 server.port
```

---

## 💾 内存溢出问题

### JVM 内存参数配置

```bash
# Gateway (轻量级)
java -Xms512m -Xmx1024m \
     -XX:MetaspaceSize=128m \
     -XX:MaxMetaspaceSize=256m \
     -jar gateway.jar

# System (重量级)
java -Xms1024m -Xmx2048m \
     -XX:MetaspaceSize=256m \
     -XX:MaxMetaspaceSize=512m \
     -jar system.jar
```

---

### 内存泄漏排查

```bash
# 1. 启用 GC 日志
java -Xloggc:gc.log -XX:+PrintGCDetails -XX:+PrintGCDateStamps -jar gateway.jar

# 2. 生成 Heap Dump
# 使用 jmap 工具
jmap -dump:format=b,file=heap.hprof <pid>

# 3. 分析 Heap Dump
# 使用 MAT (Memory Analyzer Tool) 或 VisualVM
```

---

## 🛠️ Maven 构建问题

### Q1: 依赖下载失败

**症状**: Could not resolve dependencies

**解决步骤**:

```bash
# 1. 清理 Maven 本地仓库
rm -rf ~/.m2/repository

# 2. 使用阿里云镜像
# 编辑 ~/.m2/settings.xml
<mirrors>
  <mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <url>https://maven.aliyun.com/repository/public</url>
  </mirror>
</mirrors>

# 3. 强制更新依赖
mvn clean install -U
```

---

### Q2: 编译错误

**症状**: Compilation failure

**解决步骤**:

```bash
# 1. 检查 JDK 版本
java -version  # 应该是 1.8.x

# 2. 清理并重新构建
mvn clean package -DskipTests

# 3. 如果是编码问题，添加参数
mvn clean package -DskipTests -Dfile.encoding=UTF-8
```

---

## 📊 性能优化建议

### JVM 参数优化 (JDK8)

```bash
# Gateway 配置
-Xms512m                    # 初始堆大小
-Xmx1024m                   # 最大堆大小
-XX:MetaspaceSize=128m      # 元空间初始大小
-XX:MaxMetaspaceSize=256m   # 元空间最大大小
-XX:+UseConcMarkSweepGC     # CMS 垃圾回收器
-XX:+UseParNewGC            # 新生代并行回收
-XX:NewRatio=2              # 老年代与新生代比例
-Dfile.encoding=UTF-8       # 文件编码

# System 配置 (更大内存)
-Xms1024m
-Xmx2048m
-XX:MetaspaceSize=256m
-XX:MaxMetaspaceSize=512m
-XX:+UseConcMarkSweepGC
-XX:+UseParNewGC
-XX:NewRatio=2
-Dfile.encoding=UTF-8
```

---

## 📞 获取帮助

### 查看日志

```bash
# Gateway 日志
tail -f java\base-cloud-module\base-cloud-gateway\logs\gateway.log

# System 日志
tail -f java\base-boot-module-system\logs\system.log

# Nacos 日志
tail -f java\nacos\logs\start.out
```

---

### 诊断工具

```bash
# 1. 查看进程
jps -l

# 2. 查看线程栈
jstack <pid>

# 3. 查看内存
jmap -heap <pid>

# 4. 查看 GC 情况
jstat -gcutil <pid> 1000
```

---

## 📚 相关文档

- [Gateway 配置总结](java/base-cloud-module/base-cloud-gateway/GATEWAY_CONFIG_SUMMARY.md)
- [Nacos 配置部署指南](java/base-cloud-module/base-cloud-gateway/NACOS_CONFIG_DEPLOYMENT.md)
- [路由配置标准](java/base-cloud-module/base-cloud-gateway/ROUTE_CONFIG_STANDARD.md)

---

**文档版本**: v1.0  
**创建时间**: 2026-04-01  
**维护者**: 架构组  
**审核状态**: ✅ 已审核
