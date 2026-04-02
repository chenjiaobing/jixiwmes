# 微服务模块启动顺序与验证指南

**日期**: 2026-03-29  
**状态**: ⚠️ **Nacos 未启动，无法继续**  

---

## 📋 正确的启动顺序

### 必须按以下顺序启动：

```
1. Nacos (服务注册与配置中心)
   ↓
2. Gateway (网关服务)
   ↓
3. base-cloud-system-start (System 微服务，包含 MES 模块)
```

---

## Step 1: 启动 Nacos ⚠️ **必须先启动这个！**

### 方式一：使用 startup.cmd（推荐）

```bash
# 打开 PowerShell 或 CMD
cd D:\nacos\bin
startup.cmd -m standalone
```

**说明**: `-m standalone` 表示单机模式，适合开发环境

### 方式二：如果已安装为 Windows 服务

```bash
# 检查 Nacos 服务状态
sc query nacos

# 如果服务未启动
net start nacos

# 如果服务不存在，需要先安装（以管理员身份运行）
nacos-service.bat install
```

### 验证 Nacos 启动成功

1. **访问 Nacos 控制台**:
   ```
   http://localhost:8848/nacos
   ```
   
2. **登录**:
   - 账号：`nacos`
   - 密码：`nacos`

3. **预期结果**:
   - ✅ 能看到 Nacos 控制台界面
   - ✅ 左侧有菜单：服务管理、配置管理等
   - ✅ 服务管理中能看到服务列表（初始为空）

### Nacos 启动日志示例

```
         ,--.
       ,--.'|
   ,--,:  : |                                           Nacos Server
,`--.'`|  ' :                       ,---.               Running in stand mode
|   :  :  | |                      '   ,'\   .--.--.    Port: 8848
:   |   \ | :  ,--.--.     ,---.  /   /   | /  /    '   Pid: 12345
|   : '  '; | /       \   /     \.   ; ,. :|  :  /`./   Console: http://localhost:8848/nacos
'   ' ;.    ;.--.  .-. | /    / ''   | |: :|  :  ;_
|   | | \   | \__\/: . ..    ' / '   | .; : \  \    `.
'   : |  ; ." ," .--.; |'   ; :__|   :    |  `----.   \
|   | '`--'  "  /  / | :'   | '.'|\   \  /  /  /`--'  /
'   : |      ";  /  / | |   :    : `----'  '--'.     /
;   |.'      |  :  /  |  \   \  /            `--..../
'---'        `--'_.'    `----'

2026-03-29 17:10:00,000 INFO Tomcat started on port(s): 8848 (http)
2026-03-29 17:10:00,001 INFO Nacos Server started successfully
```

---

## Step 2: 启动 Gateway 网关

**前提条件**: Nacos 已成功启动并运行

### 启动命令

```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway
$env:JAVA_OPTS="-Dfile.encoding=UTF-8"
mvn spring-boot:run
```

### 预期启动日志

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::        (v2.3.5.RELEASE)

2026-03-29 17:15:00,000 INFO  c.a.n.client.config.impl.LocalConfigInfoProcessor:212 - LOCAL_SNAPSHOT_PATH:C:\Users\LENOVO\nacos\config
2026-03-29 17:15:01,000 INFO  com.alibaba.nacos.client.naming:30 - initializer namespace from System Property:null
2026-03-29 17:15:02,000 INFO  com.alibaba.nacos.client.naming:30 - Current destory 0 over-costed time 0 ms
2026-03-29 17:15:03,000 INFO  c.a.cloud.nacos.registry.NacosServiceRegistry:70 - nacos registry, DEFAULT_GROUP base-gateway registration finished
2026-03-29 17:15:05,000 INFO  o.s.b.web.embed.netty.NettyWebServer:61 - Netty started on port(s): 9999
2026-03-29 17:15:05,001 INFO  com.base.BaseGatewayApplication:61 - Started BaseGatewayApplication in X.XXX seconds
```

### 验证 Gateway 启动成功

1. **查看端口**:
   ```bash
   netstat -ano | findstr :9999
   ```
   应该能看到 9999 端口被占用

2. **访问 Swagger UI**（通过 Gateway）:
   ```
   http://localhost:9999/doc.html
   ```

3. **检查 Nacos 控制台**:
   - 访问：http://localhost:8848/nacos
   - 进入 **服务管理 -> 服务列表**
   - 应该能看到 `base-gateway` 服务

---

## Step 3: 启动 base-cloud-system-start

**前提条件**: Nacos 和 Gateway 都已成功启动

### 启动命令

```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-system-start
$env:JAVA_OPTS="-Dfile.encoding=UTF-8"
mvn spring-boot:run
```

### 预期启动日志

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::        (v2.3.5.RELEASE)

2026-03-29 17:20:00,000 INFO  c.a.n.client.config.impl.LocalConfigInfoProcessor:212 - LOCAL_SNAPSHOT_PATH:C:\Users\LENOVO\nacos\config
2026-03-29 17:20:01,000 INFO  c.a.cloud.nacos.registry.NacosServiceRegistry:70 - nacos registry, DEFAULT_GROUP base-system registration finished
2026-03-29 17:20:03,000 INFO  HikariPool-1 - Start completed.
2026-03-29 17:20:04,000 INFO  Initializing MyBatis SqlSessionFactory...
2026-03-29 17:20:05,000 INFO  Mapped "{[/mes/api/pro/workorder/**]}" onto ...
2026-03-29 17:20:05,001 INFO  Mapped "{[/mes/api/pro/process/**]}" onto ...
2026-03-29 17:20:05,002 INFO  Mapped "{[/mes/api/qm/inspection/**]}" onto ...
2026-03-29 17:20:06,000 INFO  Checking database schema for Activiti...
2026-03-29 17:20:07,000 INFO  Activiti engine initialized successfully.
2026-03-29 17:20:08,000 INFO  o.s.b.web.embed.tomcat.TomcatWebServer:208 - Tomcat started on port(s): 9001 (http)
2026-03-29 17:20:08,001 INFO  com.base.BaseSystemCloudApplication:61 - Started BaseSystemCloudApplication in X.XXX seconds
```

### 验证 System 微服务启动成功

1. **查看端口**:
   ```bash
   netstat -ano | findstr :9001
   ```

2. **访问 Swagger UI**:
   - 直接访问：`http://localhost:9001/doc.html`
   - 通过 Gateway：`http://localhost:9999/base-system/doc.html`

3. **检查 MES 模块接口**:
   在 Swagger UI 中查找以下接口组：
   - `/mes/api/pro/workorder/**` - 工单管理
   - `/mes/api/pro/process/**` - 工序管理
   - `/mes/api/qm/inspection/**` - 质量检验
   - `/mes/api/eam/maintenance/**` - 设备维护

4. **检查 Nacos 控制台**:
   - 访问：http://localhost:8848/nacos
   - 进入 **服务管理 -> 服务列表**
   - 应该能看到 `base-system` 服务

---

## 🔍 常见问题与解决方案

### 问题 1: Nacos 启动失败

**错误**: `startup.cmd` 无法执行

**解决方案**:
```bash
# 确保 JAVA_HOME 已设置
echo $env:JAVA_HOME

# 如果没有设置
$env:JAVA_HOME="C:\Program Files\Java\jdk-17"

# 或者修改 startup.cmd，在第一行添加
@set JAVA_HOME=C:\Program Files\Java\jdk-17
```

### 问题 2: Gateway 连接 Nacos 失败

**错误**: `Connection refused: getsockopt`

**原因**: Nacos 未启动或端口不对

**解决方案**:
1. 确认 Nacos 已启动
2. 访问 http://localhost:8848/nacos 验证
3. 检查防火墙是否阻止 8848 端口

### 问题 3: System 微服务找不到配置

**错误**: `Could not find configuration with dataId: base-dev-mssql.yaml`

**原因**: Nacos 中没有创建配置文件

**解决方案**:
1. 登录 Nacos 控制台
2. 进入 **配置管理 -> 配置列表**
3. 点击 **+** 号创建配置
4. 填写：
   - Data ID: `base-dev-mssql.yaml`
   - Group: `DEFAULT_GROUP`
   - 格式：YAML
5. 复制 `nacos-config-example.yaml` 内容
6. 点击 **发布**

### 问题 4: 端口被占用

**错误**: `Port 9999 was already in use`

**解决方案**:
```bash
# 查找占用端口的进程
netstat -ano | findstr :9999

# 杀死进程（假设 PID 为 12345）
taskkill /F /PID 12345

# 或者修改配置文件中的端口号
```

---

## 📊 启动状态检查清单

### 启动前检查

- [ ] Java 环境已安装（JDK 11+）
- [ ] Maven 已安装
- [ ] Nacos 已下载并解压
- [ ] 数据库 SQL Server 已启动
- [ ] Redis 已启动（可选）

### Nacos 启动后检查

- [ ] 能访问 http://localhost:8848/nacos
- [ ] 能成功登录
- [ ] 8848 端口被占用（`netstat -ano | findstr :8848`）

### Gateway 启动后检查

- [ ] 日志显示 "Started BaseGatewayApplication"
- [ ] 9999 端口被占用
- [ ] Nacos 中能看到 `base-gateway` 服务
- [ ] 能访问 http://localhost:9999/doc.html

### System 微服务启动后检查

- [ ] 日志显示 "Started BaseSystemCloudApplication"
- [ ] 9001 端口被占用
- [ ] Nacos 中能看到 `base-system` 服务
- [ ] 能访问 http://localhost:9001/doc.html
- [ ] Swagger UI 中有 MES 模块接口
- [ ] 数据库连接成功
- [ ] Activiti 工作流初始化成功

---

## 🎯 完整的启动流程示例

### PowerShell 脚本（一键启动）

创建文件：`start-all-services.ps1`

```powershell
# 启动所有服务的脚本

Write-Host "=== Step 1: 启动 Nacos ===" -ForegroundColor Green
Start-Process cmd -ArgumentList "/c", "cd D:\nacos\bin && startup.cmd -m standalone"
Start-Sleep -Seconds 30  # 等待 Nacos 完全启动

Write-Host "=== Step 2: 启动 Gateway ===" -ForegroundColor Green
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd 'D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-gateway'; `$env:JAVA_OPTS=`"-Dfile.encoding=UTF-8`"; mvn spring-boot:run"
Start-Sleep -Seconds 15  # 等待 Gateway 编译

Write-Host "=== Step 3: 启动 System 微服务 ===" -ForegroundColor Green
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd 'D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-system-start'; `$env:JAVA_OPTS=`"-Dfile.encoding=UTF-8`"; mvn spring-boot:run"

Write-Host "=== 所有服务正在启动 ===" -ForegroundColor Yellow
Write-Host "Nacos: http://localhost:8848/nacos" -ForegroundColor Cyan
Write-Host "Gateway: http://localhost:9999" -ForegroundColor Cyan
Write-Host "System: http://localhost:9001" -ForegroundColor Cyan
```

使用方法:
```bash
# 在 PowerShell 中执行
.\start-all-services.ps1
```

---

## 📚 相关文档

| 文档 | 位置 | 用途 |
|------|------|------|
| **MES_FINAL_CONFIG.md** | `java/MES_FINAL_CONFIG.md` | Nacos 配置说明 |
| **MES_QUICK_START.md** | `java/MES_QUICK_START.md` | 快速开始指南 |
| **MES_FIX_AND_VERIFY.md** | `java/MES_FIX_AND_VERIFY.md` | 问题修复与验证 |

---

*文档版本：v1.0*  
*创建日期：2026-03-29*  
*最后更新：2026-03-29 17:10*  
*状态：待 Nacos 启动后继续*

**⚠️ 重要提示：请先启动 Nacos，然后再启动其他服务！**
