# 📤 Phase 3 出库服务迁移实施指南

## 🎯 迁移目标

将 `base-boot-module-system` 中的 WMS 出库业务代码迁移到 `base-cloud-wms-outbound` 微服务模块。

---

## 📊 迁移范围分析

### 出库服务核心文件

#### Entity 实体类（预计约 20-30 个）

**出库相关**:
- `BusiOm.java` - 出库单主表
- `BusiOmItem.java` - 出库单明细
- `BusiStockOm.java` - 出库库存
- `BusiSaleH.java` - 销售订单
- `BusiSaleItem.java` - 销售订单明细
- `BusiFahuoConfirm.java` - 发货确认
- 其他出库相关实体

**基础数据** (需要从 base-cloud-wms-basic 引用):
- `BaseGoods.java` - 物料信息
- `BaseCustomer.java` - 客户信息
- `BaseBin.java` - 仓位
- `BaseWarehouse.java` - 仓库

#### Mapper 接口（预计约 20-30 个）
- `BusiOmMapper.java`
- `BusiStockOmMapper.java`
- `BusiSaleHMapper.java`
- 其他出库相关 Mapper

#### Service 接口和实现（预计约 40-60 个）
- `IBusiOmService.java` / `BusiOmServiceImpl.java`
- `IBusiStockOmService.java` / `BusiStockOmServiceImpl.java`
- 其他出库相关 Service

#### Controller（预计约 15-25 个）
- `BusiOmController.java` - 出库单管理
- `BusiSaleHController.java` - 销售订单管理
- `BusiFahuoConfirmController.java` - 发货确认
- 其他出库相关 Controller

#### VO 对象（预计约 10-20 个）
- `BusiOmPage.java` - 出库单分页视图
- `BusiSaleHPage.java` - 销售订单分页视图
- 其他出库相关 VO

---

## 🚀 迁移步骤

### Step 1: 复制源代码文件

**方法一：使用批处理脚本（推荐）**

双击运行：
```
D:\项目代码\jixiwmes\java\migrate-wms-outbound.bat
```

**方法二：手动复制**

```bash
# 源目录
D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\busi

# 目标目录
D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-outbound\src\main\java\com\base\boot\basecloud\wms\outbound
```

**复制以下文件夹**:
- `entity/` → 出库相关实体类
- `mapper/` → 出库相关 Mapper
- `service/` → 出库相关 Service
- `controller/` → 出库相关 Controller
- `vo/` → 出库相关 VO

**注意**: 只复制出库相关的文件，入库、库存等其他业务的文件不要复制。

---

### Step 2: 包路径替换

**在 IDEA 中执行**:

1. **打开项目**: `base-cloud-module`

2. **按 Ctrl+Shift+R** 打开全局替换

3. **第一次替换**（Java 文件）:
   ```
   查找 (Regex): com\.base\.modules\.wms\.busi
   替换为：com.base.boot.basecloud.wms.outbound
   范围：base-cloud-wms-outbound/src/main/java
   点击：Replace All
   ```

4. **第二次替换**（特定导入）:
   ```
   查找 (Regex): import com\.base\.modules\.wms\.busi
   替换为：import com.base.boot.basecloud.wms.outbound
   范围：base-cloud-wms-outbound/src/main/java
   点击：Replace All
   ```

5. **验证替换结果**:
   - 打开 `BusiOm.java` 检查 package 是否正确
   - 应该是：`package com.base.boot.basecloud.wms.outbound.entity;`

---

### Step 3: 依赖调整

**修改 pom.xml**

在 `base-cloud-wms-outbound/pom.xml` 中添加对 `base-cloud-wms-basic` 的依赖：

```xml
<!-- Base Cloud WMS Basic -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-basic</artifactId>
    <version>2.4.6</version>
</dependency>
```

**原因**: 出库服务需要引用基础数据服务的实体类（如 BaseGoods, BaseCustomer 等）。

---

### Step 4: Mapper XML 处理

**复制 XML 文件**:

```bash
# 如果源目录存在
xcopy /E /I /Y D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\resources\mapper\wms\busi\* \
      D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-outbound\src\main\resources\mapper
```

**修改 namespace**:

在 IDEA 中全局替换：
```
查找：namespace="com.base.modules.wms.busi
替换为：namespace="com.base.boot.basecloud.wms.outbound
范围：base-cloud-wms-outbound/src/main/resources
```

---

### Step 5: 编译验证

**运行 Maven 编译**:

```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module

# 清理并编译
mvn clean package -pl base-cloud-wms-outbound -am -DskipTests

# 或分步执行
mvn clean
mvn install -DskipTests
mvn compile -pl base-cloud-wms-outbound -am -DskipTests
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
Error creating bean with name 'busiOmService'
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
SELECT TOP 10 * FROM busi_om
ISNULL(column, 0)
GETDATE()
```

**解决方案**:

修改为 MySQL 语法：
```sql
-- MySQL
SELECT * FROM busi_om LIMIT 10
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

1. **从 util 目录复制常用工具类**到 `base-cloud-wms-outbound`:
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

**出库业务核心**:
- `BusiOm*` - 出库单相关
- `BusiStockOm*` - 出库库存相关
- `BusiSaleH*` - 销售订单相关
- `BusiFahuo*` - 发货确认相关

**辅助类**:
- 出库相关的 VO、DTO
- 出库相关的枚举类
- 出库相关的常量类

---

### ❌ 不应该复制的文件

**其他业务**:
- `BusiIm*` - 入库业务
- `BusiStockIm*` - 入库库存
- `BusiPandian*` - 盘点业务
- `BusiTask*` - 任务管理（属于公共服务）

**通用组件** (应单独提取):
- `async/` - 异步处理（建议放入公共模块）
- `reportapi/` - 报表 API（建议放入报表服务）
- `webapi/` - Web API（部分可能属于 PDA 服务）

---

## 📊 迁移质量检查清单

### 代码完整性

- [ ] Entity 文件已复制出库相关所有类
- [ ] Mapper 文件已复制出库相关所有接口
- [ ] Service 文件已复制出库相关所有接口和实现
- [ ] Controller 文件已复制出库相关所有类
- [ ] VO 文件已复制出库相关所有视图对象

### 包路径正确性

- [ ] 所有 Java 文件的 package 已更新为 `com.base.boot.basecloud.wms.outbound.*`
- [ ] 所有 import 语句已更新
- [ ] Mapper XML 的 namespace 已更新

### 依赖配置

- [ ] pom.xml 包含 `base-cloud-wms-basic` 依赖
- [ ] 数据库连接配置正确（wms_outbound）
- [ ] application.yml 端口配置为 8083

### 编译验证

- [ ] Maven 编译成功
- [ ] 没有编译错误
- [ ] 单元测试通过（如有）

---

## 🎯 快速开始脚本

### migrate-wms-outbound.bat

```batch
@echo off
chcp 65001 >nul
echo ========================================
echo WMS 出库服务迁移工具 - Phase 3
echo ========================================
echo.

set SOURCE_BASE=D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\busi
set TARGET_BASE=D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-outbound\src\main\java\com\base\boot\basecloud\wms\outbound

echo [Step 1/3] 复制出库相关 Java 文件...
echo.

REM 创建目录结构
mkdir "%TARGET_BASE%\entity" 2>nul
mkdir "%TARGET_BASE%\mapper" 2>nul
mkdir "%TARGET_BASE%\service" 2>nul
mkdir "%TARGET_BASE%\service\impl" 2>nul
mkdir "%TARGET_BASE%\controller" 2>nul
mkdir "%TARGET_BASE%\vo" 2>nul

echo   正在复制 Entity 文件...
xcopy /E /I /Y "%SOURCE_BASE%\entity\BusiOm*" "%TARGET_BASE%\entity\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\entity\BusiStockOm*" "%TARGET_BASE%\entity\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\entity\BusiSale*" "%TARGET_BASE%\entity\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\entity\BusiFahuo*" "%TARGET_BASE%\entity\" >nul
if %errorlevel% == 0 (echo   ✓ Entity 文件已复制) else (echo   ✗ Entity 文件复制失败)

echo   正在复制 Mapper 文件...
xcopy /E /I /Y "%SOURCE_BASE%\mapper\BusiOm*" "%TARGET_BASE%\mapper\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\mapper\BusiStockOm*" "%TARGET_BASE%\mapper\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\mapper\BusiSale*" "%TARGET_BASE%\mapper\" >nul
if %errorlevel% == 0 (echo   ✓ Mapper 文件已复制) else (echo   ✗ Mapper 文件复制失败)

echo   正在复制 Service 文件...
xcopy /E /I /Y "%SOURCE_BASE%\service\BusiOm*" "%TARGET_BASE%\service\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\service\impl\BusiOm*Impl.java" "%TARGET_BASE%\service\impl\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\service\BusiStockOm*" "%TARGET_BASE%\service\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\service\impl\BusiStockOm*Impl.java" "%TARGET_BASE%\service\impl\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\service\BusiSale*" "%TARGET_BASE%\service\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\service\impl\BusiSale*Impl.java" "%TARGET_BASE%\service\impl\" >nul
if %errorlevel% == 0 (echo   ✓ Service 文件已复制) else (echo   ✗ Service 文件复制失败)

echo   正在复制 Controller 文件...
xcopy /E /I /Y "%SOURCE_BASE%\controller\BusiOm*" "%TARGET_BASE%\controller\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\controller\BusiStockOm*" "%TARGET_BASE%\controller\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\controller\BusiSale*" "%TARGET_BASE%\controller\" >nul
if %errorlevel% == 0 (echo   ✓ Controller 文件已复制) else (echo   ✗ Controller 文件复制失败)

echo   正在复制 VO 文件...
xcopy /E /I /Y "%SOURCE_BASE%\vo\BusiOm*" "%TARGET_BASE%\vo\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\vo\BusiStockOm*" "%TARGET_BASE%\vo\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\vo\BusiSale*" "%TARGET_BASE%\vo\" >nul
if %errorlevel% == 0 (echo   ✓ VO 文件已复制) else (echo   ✗ VO 文件复制失败)

echo.
echo [Step 2/3] 复制 Mapper XML 文件...
echo.

mkdir "%TARGET_BASE%\..\..\..\resources\mapper" 2>nul
xcopy /E /I /Y "%SOURCE_BASE%\..\..\..\resources\mapper\wms\busi\BusiOm*" "%TARGET_BASE%\..\..\..\resources\mapper\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\..\..\..\resources\mapper\wms\busi\BusiStockOm*" "%TARGET_BASE%\..\..\..\resources\mapper\" >nul
xcopy /E /I /Y "%SOURCE_BASE%\..\..\..\resources\mapper\wms\busi\BusiSale*" "%TARGET_BASE%\..\..\..\resources\mapper\" >nul
if %errorlevel% == 0 (echo   ✓ Mapper XML 文件已复制) else (echo   ⚠ Mapper XML 文件未找到或复制失败)

echo.
echo ========================================
echo ✅ 文件复制完成！
echo ========================================
echo.
echo 📝 下一步操作:
echo.
echo   1. 在 IDEA 中按 Ctrl+Shift+R 进行全局替换
echo      查找：com.base.modules.wms.busi
echo      替换：com.base.boot.basecloud.wms.outbound
echo.
echo   2. 添加 base-cloud-wms-basic 依赖到 pom.xml
echo.
echo   3. 运行：mvn clean package -pl base-cloud-wms-outbound -am -DskipTests
echo.
pause
```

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

Phase 3 完成后，可以继续：

- **Phase 4**: 库存服务迁移（第 4 周）
- **Phase 5**: PDA 服务迁移（第 5 周）
- **Phase 6**: 打印服务迁移（第 6 周）
- **Phase 7**: AGV 服务迁移（第 7 周）

---

## 💡 经验总结

### Phase 1 & 2 的经验

✅ 自动化脚本成功复制了所有文件  
✅ IDEA 全局替换比 PowerShell 更可靠  
✅ Maven 编译能及时发现依赖问题  

### Phase 3 的改进

💡 更精确的文件筛选（只复制出库相关）  
💡 明确标注对 base-cloud-wms-basic 的依赖  
💡 提前准备 SQL Server 到 MySQL 的语法转换  

---

**文档版本**: v1.0  
**创建日期**: 2026-03-29  
**状态**: 准备就绪，等待执行
