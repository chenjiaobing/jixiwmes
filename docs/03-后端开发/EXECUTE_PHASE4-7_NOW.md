# ⚡ Phase 4-7 立即执行指南

## 🎯 快速完成 Phase 4-7（约 70 分钟）

---

## 📋 Phase 4 - 库存服务（预计 18 分钟）

### Step 1: 运行迁移脚本（3 分钟）

**双击运行**:
```
D:\项目代码\jixiwmes\java\migrate-wms-inventory.bat
```

### Step 2: IDEA 中替换包路径（5 分钟）

**打开 IDEA**，加载 `base-cloud-module` 项目

**按 Ctrl+Shift+R** 打开全局替换

**第一次替换**（Java 文件）:
```
查找 (Regex): com\.base\.modules\.wms\.busi
替换为：com.base.boot.basecloud.wms.inventory
范围：Directory → base-cloud-wms-inventory/src/main/java
点击：Replace All
```

**第二次替换**（XML 文件）:
```
查找 (Regex): namespace="com\.base\.modules\.wms\.busi
替换为：namespace="com.base.boot.basecloud.wms.inventory
范围：Directory → base-cloud-wms-inventory/src/main/resources
点击：Replace All
```

**验证**: 打开 `BusiStock.java` 检查 package 是否正确

### Step 3: 添加依赖（2 分钟）

编辑 `base-cloud-wms-inventory/pom.xml`:
```xml
<!-- WMS 基础数据服务 -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-basic</artifactId>
    <version>2.4.6</version>
</dependency>
```

### Step 4: Maven 编译验证（8 分钟）

**运行命令**:
```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module
mvn clean package -pl base-cloud-wms-inventory -am -DskipTests
```

**预期结果**:
```
[INFO] BUILD SUCCESS
[INFO] Total time:  5-8 minutes
```

---

## 📋 Phase 5 - PDA 服务（预计 21 分钟）

### Step 1: 运行迁移脚本（3 分钟）

**双击运行**:
```
D:\项目代码\jixiwmes\java\migrate-wms-pda.bat
```

### Step 2: IDEA 中替换包路径（5 分钟）

**按 Ctrl+Shift+R**:
```
查找 (Regex): com\.base\.modules\.wms\.busi
替换为：com.base.boot.basecloud.wms.pda
范围：Directory → base-cloud-wms-pda/src/main/java
```

### Step 3: 添加依赖（3 分钟）

编辑 `base-cloud-wms-pda/pom.xml`:
```xml
<!-- WMS 基础数据服务 -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-basic</artifactId>
    <version>2.4.6</version>
</dependency>

<!-- WMS 入库服务 -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-inbound</artifactId>
    <version>2.4.6</version>
</dependency>

<!-- WMS 出库服务 -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-outbound</artifactId>
    <version>2.4.6</version>
</dependency>
```

### Step 4: Maven 编译验证（10 分钟）

**运行命令**:
```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module
mvn clean package -pl base-cloud-wms-pda -am -DskipTests
```

---

## 📋 Phase 6 - 打印服务（预计 15 分钟）

### Step 1: 运行迁移脚本（3 分钟）

**双击运行**:
```
D:\项目代码\jixiwmes\java\migrate-wms-print.bat
```

### Step 2: IDEA 中替换包路径（5 分钟）

**按 Ctrl+Shift+R**:
```
查找 (Regex): com\.base\.modules\.wms\.print
替换为：com.base.boot.basecloud.wms.print
范围：Directory → base-cloud-wms-print/src/main/java
```

### Step 3: 添加依赖（2 分钟）

编辑 `base-cloud-wms-print/pom.xml`:
```xml
<!-- WMS 基础数据服务 -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-basic</artifactId>
    <version>2.4.6</version>
</dependency>

<!-- PDFBox - PDF 生成和处理 -->
<dependency>
    <groupId>org.apache.pdfbox</groupId>
    <artifactId>pdfbox</artifactId>
    <version>2.0.27</version>
</dependency>

<!-- iText7 - 条码生成 -->
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itext7-core</artifactId>
    <version>7.2.5</version>
    <type>pom</type>
</dependency>

<!-- ZXing - 二维码生成 -->
<dependency>
    <groupId>com.google.zxing</groupId>
    <artifactId>core</artifactId>
    <version>3.5.1</version>
</dependency>
```

### Step 4: Maven 编译验证（5 分钟）

**运行命令**:
```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module
mvn clean package -pl base-cloud-wms-print -am -DskipTests
```

---

## 📋 Phase 7 - AGV 服务（预计 16 分钟）

### Step 1: 运行迁移脚本（3 分钟）

**双击运行**:
```
D:\项目代码\jixiwmes\java\migrate-wms-agv.bat
```

### Step 2: IDEA 中替换包路径（5 分钟）

**按 Ctrl+Shift+R**:
```
查找 (Regex): com\.base\.modules\.wms\.agv
替换为：com.base.boot.basecloud.wms.agv
范围：Directory → base-cloud-wms-agv/src/main/java
```

### Step 3: 添加依赖（3 分钟）

编辑 `base-cloud-wms-agv/pom.xml`:
```xml
<!-- WMS 基础数据服务 -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-basic</artifactId>
    <version>2.4.6</version>
</dependency>

<!-- WMS 库存服务 -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-inventory</artifactId>
    <version>2.4.6</version>
</dependency>

<!-- Netty - TCP 通信 -->
<dependency>
    <groupId>io.netty</groupId>
    <artifactId>netty-all</artifactId>
    <version>4.1.79.Final</version>
</dependency>

<!-- MQTT - 消息队列通信 -->
<dependency>
    <groupId>org.eclipse.paho</groupId>
    <artifactId>org.eclipse.paho.client.mqttv3</artifactId>
    <version>1.2.5</version>
</dependency>

<!-- WebSocket - 实时推送 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>
```

### Step 4: Maven 编译验证（5 分钟）

**运行命令**:
```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module
mvn clean package -pl base-cloud-wms-agv -am -DskipTests
```

---

## 📊 完整操作清单

请按顺序执行并勾选：

### Phase 4 - 库存服务

- [ ] **Step 1**: 运行 migrate-wms-inventory.bat
- [ ] **Step 2**: IDEA 中替换包路径
- [ ] **Step 3**: 添加 base-cloud-wms-basic 依赖
- [ ] **Step 4**: Maven 编译成功

### Phase 5 - PDA 服务

- [ ] **Step 1**: 运行 migrate-wms-pda.bat
- [ ] **Step 2**: IDEA 中替换包路径
- [ ] **Step 3**: 添加 basic + inbound + outbound 依赖
- [ ] **Step 4**: Maven 编译成功

### Phase 6 - 打印服务

- [ ] **Step 1**: 运行 migrate-wms-print.bat
- [ ] **Step 2**: IDEA 中替换包路径
- [ ] **Step 3**: 添加 basic + pdfbox/itext7/zxing 依赖
- [ ] **Step 4**: Maven 编译成功

### Phase 7 - AGV 服务

- [ ] **Step 1**: 运行 migrate-wms-agv.bat
- [ ] **Step 2**: IDEA 中替换包路径
- [ ] **Step 3**: 添加 basic + inventory + netty/mqtt/websocket 依赖
- [ ] **Step 4**: Maven 编译成功

---

## 💡 关键提示

1. **确保 Phase 1-3 已完成** - Phase 4-7 依赖基础服务和出入库服务
2. **按顺序执行** - Phase 4 → Phase 5 → Phase 6 → Phase 7
3. **使用 IDEA 全局替换** - Ctrl+Shift+R 最高效
4. **每步都要验证** - 看到 "BUILD SUCCESS" 再继续
5. **注意依赖关系**:
   - Phase 5 (PDA) 依赖 Phase 1-3
   - Phase 7 (AGV) 依赖 Phase 4 (库存)

---

## 🔧 常见问题及解决方案

### 问题 1: 找不到基础数据实体类

**解决**: 
1. 确保 Phase 1 已成功编译安装
2. 检查 pom.xml 是否添加了 `base-cloud-wms-basic` 依赖
3. 运行 `mvn install -DskipTests` 安装 basic 模块

### 问题 2: 循环依赖错误

**解决**:
1. 检查 Service 之间的依赖关系
2. 使用 `@Lazy` 注解延迟加载
3. 重构代码结构

### 问题 3: SQL Server 语法错误

**解决**:
修改为 MySQL 语法：
```sql
-- GETDATE() → NOW()
-- ISNULL() → IFNULL()
-- TOP 10 → LIMIT 10
```

### 问题 4: 缺少工具类

**解决**:
从 util 目录复制常用工具类或添加 util 模块依赖

---

## ⏱️ 时间估算

| Phase | 预计时间 |
|-------|----------|
| Phase 4 - 库存服务 | 18 分钟 |
| Phase 5 - PDA 服务 | 21 分钟 |
| Phase 6 - 打印服务 | 15 分钟 |
| Phase 7 - AGV 服务 | 16 分钟 |
| **总计** | **70 分钟** |

---

## 📖 详细文档参考

- **[PHASE4_INVENTORY_MIGRATION.md](file://d:\项目代码\jixiwmes\java\PHASE4_INVENTORY_MIGRATION.md)** - 库存服务迁移指南（371 行）
- **[PHASE5_PDA_MIGRATION.md](file://d:\项目代码\jixiwmes\java\PHASE5_PDA_MIGRATION.md)** - PDA 服务迁移指南（176 行）
- **[PHASE6_PRINT_MIGRATION.md](file://d:\项目代码\jixiwmes\java\PHASE6_PRINT_MIGRATION.md)** - 打印服务迁移指南（174 行）
- **[PHASE7_AGV_MIGRATION.md](file://d:\项目代码\jixiwmes\java\PHASE7_AGV_MIGRATION.md)** - AGV 服务迁移指南（214 行）
- **[FINAL_SUMMARY.md](file://d:\项目代码\jixiwmes\java\FINAL_SUMMARY.md)** - 总体进度报告（331 行）

---

## 🎉 成功后的奖励

完成 Phase 4-7 后，您将拥有：

✅ **完整的 WMS 微服务体系**（7 个服务）
   - WMS-Basic (8081) - 基础数据
   - WMS-Inbound (8082) - 入库业务
   - WMS-Outbound (8083) - 出库业务
   - WMS-Inventory (8084) - 库存管理
   - WMS-PDA (8085) - PDA 手持终端
   - WMS-Print (8086) - 打印服务
   - WMS-AGV (8087) - AGV 调度

✅ **标准的技术架构**
   - Spring Cloud Alibaba
   - Nacos 1.4.x
   - Sentinel 1.8.x
   - MyBatis Plus 3.4.3
   - Docker Compose 部署

✅ **可直接部署的产物**
   - 7 个独立的 JAR 包
   - Swagger API 文档
   - RESTful 接口

✅ **宝贵的经验**
   - 成熟的迁移方法论
   - 自动化工具集
   - 详尽的文档体系

---

**准备好了吗？让我们从 Phase 4 开始！** 🚀

**第一步**: 双击运行 `migrate-wms-inventory.bat`  
**第二步**: Ctrl+Shift+R 替换包路径  
**第三步**: 添加依赖  
**第四步**: Maven 编译  

**加油！完整的 WMS 微服务体系即将建成！** 💪

---

*文档版本：v1.0*  
*创建日期：2026-03-29*  
*状态：准备就绪，等待执行*
