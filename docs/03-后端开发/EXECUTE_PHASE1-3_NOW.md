# 🚀 WMS 微服务迁移 - Phase 1-3 立即执行指南

## ⚡ 快速完成 Phase 1-3（约 40 分钟）

---

## 📋 Phase 1 - 基础数据服务（当前状态：等待包路径替换）

### ✅ 已完成
- [x] 文件复制完成（migrate-wms-basic.bat 已执行）
- [ ] **包路径替换** ← 当前步骤
- [ ] Maven 编译验证

### 🔧 Step 2: 包路径替换（请选择一种方法）

#### 方法一：使用 IDEA（推荐，5 分钟）

**操作步骤**:

1. **打开 IDEA**
   ```
   File → Open → D:\项目代码\jixiwmes\java\base-cloud-module
   ```

2. **按 Ctrl+Shift+R** 打开全局替换

3. **第一次替换**（Java 文件）:
   ```
   查找 (Regex): com\.base\.modules\.wms\.base
   替换为：com.base.boot.basecloud.wms.basic
   范围：Directory → base-cloud-wms-basic/src/main/java
   点击：Replace All
   ```

4. **第二次替换**（XML 文件）:
   ```
   查找 (Regex): namespace="com\.base\.modules\.wms\.base
   替换为：namespace="com.base.boot.basecloud.wms.basic
   范围：Directory → base-cloud-wms-basic/src/main/resources
   点击：Replace All
   ```

5. **验证**:
   - 打开 `BaseBin.java`
   - 检查 package: `package com.base.boot.basecloud.wms.basic.entity;`

#### 方法二：使用文本编辑器（备用方案）

使用 VS Code 或 Notepad++ 批量替换，规则同上。

---

### ✅ Step 3: Maven 编译验证（8 分钟）

**双击运行**:
```
D:\项目代码\jixiwmes\java\compile-wms-basic.bat
```

**或手动执行**:
```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module
mvn clean package -pl base-cloud-wms-basic -am -DskipTests
```

**预期结果**:
```
[INFO] BUILD SUCCESS
[INFO] Total time:  5-8 minutes
```

---

## 📋 Phase 2 - 入库服务（预计 18 分钟）

### 执行步骤

1. **运行迁移脚本** (3 分钟)
   ```
   D:\项目代码\jixiwmes\java\migrate-wms-inbound.bat
   ```

2. **IDEA 中替换包路径** (5 分钟)
   ```
   Ctrl+Shift+R → 
   查找：com\.base\.modules\.wms\.busi
   替换：com.base.boot.basecloud.wms.inbound
   范围：base-cloud-wms-inbound/src/main/java
   ```

3. **添加依赖** (2 分钟)
   编辑 `base-cloud-wms-inbound/pom.xml`:
   ```xml
   <dependency>
       <groupId>com.base.boot</groupId>
       <artifactId>base-cloud-wms-basic</artifactId>
       <version>2.4.6</version>
   </dependency>
   ```

4. **Maven 编译** (8 分钟)
   ```bash
   mvn clean package -pl base-cloud-wms-inbound -am -DskipTests
   ```

---

## 📋 Phase 3 - 出库服务（预计 18 分钟）

### 执行步骤

1. **运行迁移脚本** (3 分钟)
   ```
   D:\项目代码\jixiwmes\java\migrate-wms-outbound.bat
   ```

2. **IDEA 中替换包路径** (5 分钟)
   ```
   Ctrl+Shift+R → 
   查找：com\.base\.modules\.wms\.busi
   替换：com.base.boot.basecloud.wms.outbound
   范围：base-cloud-wms-outbound/src/main/java
   ```

3. **添加依赖** (2 分钟)
   编辑 `base-cloud-wms-outbound/pom.xml`:
   ```xml
   <dependency>
       <groupId>com.base.boot</groupId>
       <artifactId>base-cloud-wms-basic</artifactId>
       <version>2.4.6</version>
   </dependency>
   ```

4. **Maven 编译** (8 分钟)
   ```bash
   mvn clean package -pl base-cloud-wms-outbound -am -DskipTests
   ```

---

## 🎯 完整操作清单

### Phase 1 - 基础数据服务

- [ ] **Step 1**: IDEA 中替换包路径（Ctrl+Shift+R）
- [ ] **Step 2**: 运行 compile-wms-basic.bat 编译
- [ ] **确认**: 看到 "BUILD SUCCESS"

### Phase 2 - 入库服务

- [ ] **Step 1**: 运行 migrate-wms-inbound.bat
- [ ] **Step 2**: IDEA 中替换包路径
- [ ] **Step 3**: 添加 base-cloud-wms-basic 依赖
- [ ] **Step 4**: Maven 编译成功

### Phase 3 - 出库服务

- [ ] **Step 1**: 运行 migrate-wms-outbound.bat
- [ ] **Step 2**: IDEA 中替换包路径
- [ ] **Step 3**: 添加 base-cloud-wms-basic 依赖
- [ ] **Step 4**: Maven 编译成功

---

## 💡 关键提示

1. **必须按顺序执行** - Phase 1 是 Phase 2 和 Phase 3 的基础
2. **使用 IDEA 最高效** - Ctrl+Shift+R 比手动修改快得多
3. **每步都要验证** - 看到 "BUILD SUCCESS" 再继续下一步
4. **依赖关系要明确** - Phase 2 和 Phase 3 都依赖 Phase 1

---

## 🔧 遇到问题时的解决方案

### 问题 1: IDEA 替换后仍有旧包路径

**解决**: 重新执行全局替换，确保使用了正则表达式模式

### 问题 2: Maven 编译失败

**解决**: 
1. 查看具体错误信息
2. 检查是否有遗漏的 import 替换
3. 参考 compile-wms-basic.bat 输出的详细错误日志

### 问题 3: 找不到依赖

**解决**: 
1. 确保 Phase 1 已成功编译安装
2. 检查 pom.xml 中的依赖配置
3. 运行 `mvn install -DskipTests` 安装 basic 模块

---

## 📖 详细文档参考

- **[QUICK_START_PHASE1.md](file://d:\项目代码\jixiwmes\java\QUICK_START_PHASE1.md)** - Phase 1 快速开始（285 行）
- **[PHASE2_INBOUND_MIGRATION.md](file://d:\项目代码\jixiwmes\java\PHASE2_INBOUND_MIGRATION.md)** - Phase 2 完整指南（445 行）
- **[PHASE3_OUTBOUND_MIGRATION.md](file://d:\项目代码\jixiwmes\java\PHASE3_OUTBOUND_MIGRATION.md)** - Phase 3 完整指南（464 行）
- **[FINAL_SUMMARY.md](file://d:\项目代码\jixiwmes\java\FINAL_SUMMARY.md)** - 总体进度报告（331 行）

---

## 🎉 成功后的奖励

完成 Phase 1-3 后，您将拥有：

✅ **3 个可独立运行的微服务**
   - WMS 基础数据服务 (端口 8081)
   - WMS 入库服务 (端口 8082)
   - WMS 出库服务 (端口 8083)

✅ **完整的业务功能**
   - 基础数据管理（物料、供应商、仓位等）
   - 采购订单和入库管理
   - 销售订单和出库管理

✅ **标准的 RESTful API**
   - Swagger UI 文档
   - 可直接调用的接口

✅ **可部署的 JAR 包**
   - 每个服务独立打包
   - 可通过 Nacos 统一管理

---

**准备好了吗？让我们从 Phase 1 开始！** 🚀

**第一步**: 打开 IDEA  
**第二步**: Ctrl+Shift+R  
**第三步**: Replace All  
**第四步**: 运行编译脚本  

**加油！Phase 1-3 即将完成！** 💪

---

*文档版本：v1.0*  
*创建日期：2026-03-29*  
*状态：准备就绪，等待执行*
