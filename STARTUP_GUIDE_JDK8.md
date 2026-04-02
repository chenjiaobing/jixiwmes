# JIXIWMS 微服务启动指南 (JDK8)

**版本**: v1.0  
**最后更新**: 2026-04-01  
**运行环境**: JDK 1.8

---

## 📋 目录

- [快速开始](#快速开始)
- [启动方式对比](#启动方式对比)
- [详细启动步骤](#详细启动步骤)
- [常见问题排查](#常见问题排查)
- [性能优化配置](#性能优化配置)

---

## 🚀 快速开始

### 方式一：一键启动 (推荐) ⭐⭐⭐⭐⭐

**双击运行**:
```
d:\项目代码\jixiwmes\start-all.bat
```

**或者 PowerShell**:
```powershell
cd d:\项目代码\jixiwmes
.\start-all-services-jdk8.ps1
```

**优点**:
- ✅ 一键启动所有服务
- ✅ 自动检查环境
- ✅ 自动构建项目
- ✅ JVM 参数优化
- ✅ 友好的错误提示

---

## 📊 启动方式对比

| 方式 | 适用场景 | 难度 | 自动化程度 |
|------|----------|------|------------|
| **start-all.bat** | Windows 用户 | ⭐ | ⭐⭐⭐⭐⭐ |
| **start-all-services-jdk8.ps1** | Windows 高级用户 | ⭐⭐ | ⭐⭐⭐⭐⭐ |
| **手动启动** | Linux/Mac 或调试 | ⭐⭐⭐⭐ | ⭐⭐ |

---

## 📝 详细启动步骤

### 方式一：使用批处理脚本 (最简单)

#### Step 1: 双击运行脚本

```bash
d:\项目代码\jixiwmes\start-all.bat
```

#### Step 2: 等待启动完成

脚本会自动执行以下步骤:
1. ✅ 检查 Java 环境
2. ✅ 启动 Nacos (等待 30 秒)
3. ✅ 构建 Gateway (如果需要)
4. ✅ 启动 Gateway (等待 15 秒)
5. ✅ 构建 System (如果需要)
6. ✅ 启动 System (等待 20 秒)

#### Step 3: 验证服务

访问以下地址确认服务正常:
- **Nacos**: http://localhost:8848/nacos (账号：nacos/nacos)
- **Gateway**: http://localhost:9999/actuator/health
- **System**: http://localhost:9001/actuator/health

---

### 方式二：使用 PowerShell 脚本

#### Step 1: 打开 PowerShell

```powershell
cd d:\项目代码\jixiwmes
```

#### Step 2: 运行脚本

```powershell
.\start-all-services-jdk8.ps1
```

**注意**: 如果提示权限问题，需要以管理员身份运行

---

### 方式三：手动启动 (适合调试)

#### Step 1: 启动 Nacos

```bash
cd d:\项目代码\jixiwmes\java\nacos\bin
startup.cmd -m standalone
```

等待 30 秒，确保 Nacos 完全启动。

---

#### Step 2: 构建并启动 Gateway

```bash
# 构建
cd d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway
mvn clean package -DskipTests -Dmaven.compiler.source=1.8 -Dmaven.compiler.target=1.8

# 启动
java -Xms512m -Xmx1024m \
     -XX:MetaspaceSize=128m \
     -XX:MaxMetaspaceSize=256m \
     -jar target\base-cloud-gateway-2.4.6.jar \
     --spring.profiles.active=dev
```

---

#### Step 3: 构建并启动 System

```bash
# 构建
cd d:\项目代码\jixiwmes\java\base-boot-module-system
mvn clean package -DskipTests -Dmaven.compiler.source=1.8 -Dmaven.compiler.target=1.8

# 启动
java -Xms1024m -Xmx2048m \
     -XX:MetaspaceSize=256m \
     -XX:MaxMetaspaceSize=512m \
     -jar target\base-boot-module-system-2.4.6.jar \
     --spring.profiles.active=dev
```

---

## 🔧 常见问题排查

### 问题 1: Java 未安装

**错误提示**: `Java 未安装或未配置环境变量`

**解决方案**:
1. 下载并安装 JDK 8
2. 配置 JAVA_HOME 环境变量
3. 重启终端

---

### 问题 2: 端口被占用

**错误提示**: `Port 9999 was already in use`

**解决方案**:
```powershell
# 查找占用端口的进程
netstat -ano | findstr :9999

# 停止进程
Stop-Process -Id <PID> -Force
```

---

### 问题 3: Maven 构建失败

**错误提示**: `Failed to execute goal org.apache.maven.plugins`

**解决方案**:
```bash
# 清理本地仓库
rm -rf ~/.m2/repository

# 使用阿里云镜像
# 编辑 ~/.m2/settings.xml，添加阿里云镜像

# 重新构建
mvn clean package -DskipTests -U
```

---

### 问题 4: Nacos 连接失败

**错误提示**: `Connection refused to Nacos server`

**解决方案**:
1. 确认 Nacos 已启动
2. 检查 Nacos 地址配置
3. 查看 Nacos 日志

---

更多问题排查请查看：[STARTUP_TROUBLESHOOTING.md](STARTUP_TROUBLESHOOTING.md)

---

## ⚙️ 性能优化配置

### JVM 参数说明

```bash
# Gateway 配置 (轻量级)
-Xms512m                    # 初始堆大小
-Xmx1024m                   # 最大堆大小
-XX:MetaspaceSize=128m      # 元空间初始大小
-XX:MaxMetaspaceSize=256m   # 元空间最大大小
-XX:+UseConcMarkSweepGC     # CMS 垃圾回收器
-XX:+UseParNewGC            # 新生代并行回收

# System 配置 (重量级)
-Xms1024m
-Xmx2048m
-XX:MetaspaceSize=256m
-XX:MaxMetaspaceSize=512m
-XX:+UseConcMarkSweepGC
-XX:+UseParNewGC
```

---

### 修改 JVM 参数

如果使用脚本启动，可以修改脚本中的 JVM 参数:

**PowerShell 脚本** (`start-all-services-jdk8.ps1`):
```powershell
# Gateway JVM 参数
$jvmArgs = @(
    "-Xms512m",
    "-Xmx1024m",
    "-XX:MetaspaceSize=128m",
    "-XX:MaxMetaspaceSize=256m"
)

# System JVM 参数
$jvmArgs = @(
    "-Xms1024m",
    "-Xmx2048m",
    "-XX:MetaspaceSize=256m",
    "-XX:MaxMetaspaceSize=512m"
)
```

**批处理脚本** (`start-all.bat`):
```batch
:: Gateway
java -Xms512m -Xmx1024m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=256m -jar ...

:: System
java -Xms1024m -Xmx2048m -XX:MetaspaceSize=256m -XX:MaxMetaspaceSize=512m -jar ...
```

---

## 📁 相关文件清单

### 启动脚本

| 文件 | 说明 | 适用系统 |
|------|------|----------|
| `start-all.bat` | 一键启动批处理 | Windows |
| `start-all-services-jdk8.ps1` | PowerShell 启动脚本 | Windows |

### 文档

| 文件 | 说明 |
|------|------|
| `STARTUP_GUIDE_JDK8.md` | 本文档 |
| `STARTUP_TROUBLESHOOTING.md` | 启动错误修复指南 |
| `GATEWAY_CONFIG_SUMMARY.md` | Gateway 配置总结 |
| `NACOS_CONFIG_DEPLOYMENT.md` | Nacos 配置部署指南 |

---

## 🎯 最佳实践建议

### 1. 首次启动

建议使用 **批处理脚本** 或 **PowerShell 脚本**:
- ✅ 自动化程度高
- ✅ 减少人为错误
- ✅ 包含错误检查

---

### 2. 日常开发

可以使用 **IDEA 直接运行**:
- 在 IDEA 中配置 Run Configuration
- 设置主类和参数
- 方便调试

---

### 3. 生产环境

建议使用 **Docker 或 Kubernetes**:
- 容器化部署
- 便于管理
- 弹性伸缩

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

### 诊断命令

```bash
# 查看运行的 Java 进程
jps -l

# 查看端口占用
netstat -ano | findstr :端口号

# 查看进程信息
tasklist | findstr java
```

---

## 📚 相关文档

- [启动错误修复指南](STARTUP_TROUBLESHOOTING.md) - 详细的错误排查和修复方法
- [Gateway 配置总结](java/base-cloud-module/base-cloud-gateway/GATEWAY_CONFIG_SUMMARY.md) - Gateway 配置详解
- [Nacos 配置部署指南](java/base-cloud-module/base-cloud-gateway/NACOS_CONFIG_DEPLOYMENT.md) - Nacos 配置教程

---

**文档版本**: v1.0  
**创建时间**: 2026-04-01  
**维护者**: 架构组  
**审核状态**: ✅ 已审核
