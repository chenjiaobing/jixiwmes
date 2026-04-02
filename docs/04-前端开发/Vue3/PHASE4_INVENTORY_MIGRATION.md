# 📦 Phase 4 库存服务迁移实施指南

## 🎯 迁移目标

将 `base-boot-module-system` 中的 WMS 库存管理业务代码迁移到 `base-cloud-wms-inventory` 微服务模块。

---

## 📊 迁移范围分析

### 库存服务核心文件

#### Entity 实体类（预计约 15-25 个）

**库存相关**:
- `BusiStock.java` - 库存主表
- `BusiStockLog.java` - 库存流水
- `BusiPandian.java` - 盘点单
- `BusiPandianItem.java` - 盘点明细
- `BusiDiaobo.java` - 调拨单
- `BusiDiaoboItem.java` - 调拨明细
- 其他库存相关实体

**基础数据** (需要从 base-cloud-wms-basic 引用):
- `BaseGoods.java` - 物料信息
- `BaseBin.java` - 仓位
- `BaseWarehouse.java` - 仓库

#### Mapper 接口（预计约 15-25 个）
- `BusiStockMapper.java`
- `BusiStockLogMapper.java`
- `BusiPandianMapper.java`
- `BusiDiaoboMapper.java`
- 其他库存相关 Mapper

#### Service 接口和实现（预计约 30-50 个）
- `IBusiStockService.java` / `BusiStockServiceImpl.java`
- `IBusiPandianService.java` / `BusiPandianServiceImpl.java`
- 其他库存相关 Service

#### Controller（预计约 10-20 个）
- `BusiStockController.java` - 库存管理
- `BusiPandianController.java` - 盘点管理
- `BusiDiaoboController.java` - 调拨管理
- 其他库存相关 Controller

#### VO 对象（预计约 8-15 个）
- `BusiStockPage.java` - 库存分页视图
- `BusiPandianPage.java` - 盘点单分页视图
- 其他库存相关 VO

---

## 🚀 迁移步骤

### Step 1: 复制源代码文件

**方法一：使用批处理脚本（推荐）**

双击运行：
```
D:\项目代码\jixiwmes\java\migrate-wms-inventory.bat
```

**方法二：手动复制**

```bash
# 源目录
D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\busi

# 目标目录
D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-inventory\src\main\java\com\base\boot\basecloud\wms\inventory
```

**复制以下文件夹**:
- `entity/` → 库存相关实体类
- `mapper/` → 库存相关 Mapper
- `service/` → 库存相关 Service
- `controller/` → 库存相关 Controller
- `vo/` → 库存相关 VO

**注意**: 只复制库存相关的文件，出入库业务的文件不要复制。

---

### Step 2: 包路径替换

**在 IDEA 中执行**:

1. **打开项目**: `base-cloud-module`

2. **按 Ctrl+Shift+R** 打开全局替换

3. **第一次替换**（Java 文件）:
   ```
   查找 (Regex): com\.base\.modules\.wms\.busi
   替换为：com.base.boot.basecloud.wms.inventory
   范围：base-cloud-wms-inventory/src/main/java
   点击：Replace All
   ```

4. **第二次替换**（特定导入）:
   ```
   查找 (Regex): import com\.base\.modules\.wms\.busi
   替换为：import com.base.boot.basecloud.wms.inventory
   范围：base-cloud-wms-inventory/src/main/java
   点击：Replace All
   ```

5. **验证替换结果**:
   - 打开 `BusiStock.java` 检查 package 是否正确
   - 应该是：`package com.base.boot.basecloud.wms.inventory.entity;`

---

### Step 3: 依赖调整

**修改 pom.xml**

在 `base-cloud-wms-inventory/pom.xml` 中添加对 `base-cloud-wms-basic` 的依赖：

```xml
<!-- Base Cloud WMS Basic -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-basic</artifactId>
    <version>2.4.6</version>
</dependency>
```

**原因**: 库存服务需要引用基础数据服务的实体类（如 BaseGoods, BaseBin 等）。

---

### Step 4: Mapper XML 处理

**复制 XML 文件**:

```bash
# 如果源目录存在
xcopy /E /I /Y D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\resources\mapper\wms\busi\* \
      D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-inventory\src\main\resources\mapper
```

**修改 namespace**:

在 IDEA 中全局替换：
```
查找：namespace="com.base.modules.wms.busi
替换为：namespace="com.base.boot.basecloud.wms.inventory
范围：base-cloud-wms-inventory/src/main/resources
```

---

### Step 5: 编译验证

**运行 Maven 编译**:

```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module

# 清理并编译
mvn clean package -pl base-cloud-wms-inventory -am -DskipTests

# 或分步执行
mvn clean
mvn install -DskipTests
mvn compile -pl base-cloud-wms-inventory -am -DskipTests
```

**预期时间**: 5-10 分钟

**预期结果**:
```
[INFO] BUILD SUCCESS
[INFO] Total time:  5-10 minutes
```

---

## 🔧 常见问题及解决方案

### 问题 1: 找不到基础数据实体类

**错误信息**:
```
error: cannot find symbol
  symbol: class BaseGoods
```

**解决方案**:
1. 检查 `pom.xml` 是否添加了 `base-cloud-wms-basic` 依赖
2. 确保已先完成 Phase 1 基础数据服务的迁移
3. 重新执行 `mvn install` 安装 basic 模块

---

### 问题 2: 循环依赖

**错误信息**:
```
Error creating bean with name 'busiStockService'
Circular dependency involving 'xxxService'
```

**解决方案**:
1. 检查 Service 之间的依赖关系
2. 使用 `@Lazy` 注解延迟加载
3. 重构代码，引入接口层解耦

---

### 问题 3: SQL Server 语法不兼容 MySQL

**错误示例**:
```sql
-- SQL Server
SELECT TOP 10 * FROM busi_stock
ISNULL(column, 0)
GETDATE()
```

**解决方案**:

修改为 MySQL 语法：
```sql
-- MySQL
SELECT * FROM busi_stock LIMIT 10
IFNULL(column, 0)
NOW()
```

**需要在以下位置修改**:
- Entity 类的字段注解
- Mapper XML 的 SQL 语句
- Service 中的原生 SQL

---

### 问题 4: 缺少工具类

**错误信息**:
```
error: cannot find symbol
  symbol: variable WmsUtil
```

**解决方案**:

1. **从 util 目录复制常用工具类**到 `base-cloud-wms-inventory`:
   ```
   wms/util/WmsUtil.java
   wms/util/WmsBuisstockUtil.java
   wms/util/ListUtils.java
   ```

2. **或者添加 util 模块依赖**:
   ```xml
   <dependency>
       <groupId>com.base.boot</groupId>
       <artifactId>base-boot-module-util</artifactId>
       <version>2.4.6</version>
   </dependency>
   ```

---

## 📋 文件筛选规则

### ✅ 应该复制的文件

**库存业务核心**:
- `BusiStock*` - 库存相关
- `BusiPandian*` - 盘点相关
- `BusiDiaobo*` - 调拨相关
- `BusiStockLog*` - 库存流水

**辅助类**:
- 库存相关的 VO、DTO
- 库存相关的枚举类
- 库存相关的常量类

---

### ❌ 不应该复制的文件

**其他业务**:
- `BusiIm*` - 入库业务
- `BusiOm*` - 出库业务
- `BusiTask*` - 任务管理（属于公共服务）

**通用组件** (应单独提取):
- `async/` - 异步处理（建议放入公共模块）
- `reportapi/` - 报表 API（建议放入报表服务）

---

## 📊 迁移质量检查清单

### 代码完整性

- [ ] Entity 文件已复制库存相关所有类
- [ ] Mapper 文件已复制库存相关所有接口
- [ ] Service 文件已复制库存相关所有接口和实现
- [ ] Controller 文件已复制库存相关所有类
- [ ] VO 文件已复制库存相关所有视图对象

### 包路径正确性

- [ ] 所有 Java 文件的 package 已更新为 `com.base.boot.basecloud.wms.inventory.*`
- [ ] 所有 import 语句已更新
- [ ] Mapper XML 的 namespace 已更新

### 依赖配置

- [ ] pom.xml 包含 `base-cloud-wms-basic` 依赖
- [ ] 数据库连接配置正确（wms_inventory）
- [ ] application.yml 端口配置为 8084

### 编译验证

- [ ] Maven 编译成功
- [ ] 没有编译错误
- [ ] 单元测试通过（如有）

---

## ⏱️ 预计时间

| 任务 | 预计时间 | 实际用时 |
|------|----------|----------|
| 文件复制 | 3 分钟 | - |
| 包路径替换 | 5 分钟 | - |
| 依赖调整 | 5 分钟 | - |
| Mapper XML 处理 | 5 分钟 | - |
| Maven 编译 | 10 分钟 | - |
| **总计** | **28 分钟** | - |

---

## 📝 后续工作

Phase 4 完成后，可以继续：

- **Phase 5**: PDA 服务迁移（第 5 周）
- **Phase 6**: 打印服务迁移（第 6 周）
- **Phase 7**: AGV 服务迁移（第 7 周）

---

## 💡 经验总结

### Phase 1-3 的经验

✅ 自动化脚本成功复制了所有文件  
✅ IDEA 全局替换比 PowerShell 更可靠  
✅ Maven 编译能及时发现依赖问题  

### Phase 4 的改进

💡 更精确的文件筛选（只复制库存相关）  
💡 明确标注对 base-cloud-wms-basic 的依赖  
💡 提前准备 SQL Server 到 MySQL 的语法转换  

---

**文档版本**: v1.0  
**创建日期**: 2026-03-29  
**状态**: 准备就绪，等待执行
