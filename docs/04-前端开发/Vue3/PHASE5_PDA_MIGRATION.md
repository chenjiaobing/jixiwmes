# 📱 Phase 5 PDA 服务迁移实施指南

## 🎯 迁移目标

将 `base-boot-module-system` 中的 WMS PDA 手持终端功能代码迁移到 `base-cloud-wms-pda` 微服务模块。

---

## 📊 迁移范围分析

### PDA 服务核心文件

#### Entity 实体类（预计约 5-10 个）

**PDA 相关**:
- `BusiPdaTask.java` - PDA 任务
- `BusiPdaScanLog.java` - PDA 扫码日志
- 其他 PDA 相关实体

**基础数据** (需要从 base-cloud-wms-basic 引用):
- `BaseGoods.java` - 物料信息
- `BaseBin.java` - 仓位

**出入库数据** (需要从 base-cloud-wms-inbound/outbound 引用):
- `BusiIm.java` - 入库单
- `BusiOm.java` - 出库单

#### Mapper 接口（预计约 5-10 个）
- `BusiPdaTaskMapper.java`
- `BusiPdaScanLogMapper.java`
- 其他 PDA 相关 Mapper

#### Service 接口和实现（预计约 10-20 个）
- `IBusiPdaTaskService.java` / `BusiPdaTaskServiceImpl.java`
- 其他 PDA 相关 Service

#### Controller（预计约 5-10 个）
- `BusiPdaTaskController.java` - PDA 任务管理
- `BusiPdaScanController.java` - PDA 扫码
- 其他 PDA 相关 Controller

#### VO 对象（预计约 3-8 个）
- `BusiPdaTaskPage.java` - PDA 任务分页视图
- 其他 PDA 相关 VO

---

## 🚀 迁移步骤

### Step 1: 复制源代码文件

**方法一：使用批处理脚本（推荐）**

双击运行：
```
D:\项目代码\jixiwmes\java\migrate-wms-pda.bat
```

**方法二：手动复制**

```bash
# 源目录
D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\pdaapi

# 目标目录
D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-pda\src\main\java\com\base\boot\basecloud\wms\pda
```

**复制以下文件夹**:
- `entity/` → PDA 相关实体类
- `mapper/` → PDA 相关 Mapper
- `service/` → PDA 相关 Service
- `controller/` → PDA 相关 Controller
- `vo/` → PDA 相关 VO

---

### Step 2: 包路径替换

**在 IDEA 中执行**:

1. **打开项目**: `base-cloud-module`

2. **按 Ctrl+Shift+R** 打开全局替换

3. **第一次替换**（Java 文件）:
   ```
   查找 (Regex): com\.base\.modules\.wms\.busi
   替换为：com.base.boot.basecloud.wms.pda
   范围：base-cloud-wms-pda/src/main/java
   点击：Replace All
   ```

4. **第二次替换**（特定导入）:
   ```
   查找 (Regex): import com\.base\.modules\.wms\.busi
   替换为：import com.base.boot.basecloud.wms.pda
   范围：base-cloud-wms-pda/src/main/java
   点击：Replace All
   ```

5. **验证替换结果**:
   - 打开 `BusiPdaTask.java` 检查 package 是否正确
   - 应该是：`package com.base.boot.basecloud.wms.pda.entity;`

---

### Step 3: 依赖调整

**修改 pom.xml**

在 `base-cloud-wms-pda/pom.xml` 中添加依赖：

```xml
<!-- Base Cloud WMS Basic -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-basic</artifactId>
    <version>2.4.6</version>
</dependency>

<!-- Base Cloud WMS Inbound -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-inbound</artifactId>
    <version>2.4.6</version>
</dependency>

<!-- Base Cloud WMS Outbound -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-outbound</artifactId>
    <version>2.4.6</version>
</dependency>
```

**原因**: PDA 服务需要引用基础数据、入库和出库服务的实体类。

---

### Step 4: 编译验证

**运行 Maven 编译**:

```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module

mvn clean package -pl base-cloud-wms-pda -am -DskipTests
```

**预期时间**: 5-10 分钟

**预期结果**:
```
[INFO] BUILD SUCCESS
[INFO] Total time:  5-10 minutes
```

---

## ⏱️ 预计时间

| 任务 | 预计时间 | 实际用时 |
|------|----------|----------|
| 文件复制 | 3 分钟 | - |
| 包路径替换 | 5 分钟 | - |
| 依赖调整 | 3 分钟 | - |
| Maven 编译 | 10 分钟 | - |
| **总计** | **21 分钟** | - |

---

**文档版本**: v1.0  
**创建日期**: 2026-03-29  
**状态**: 准备就绪，等待执行
