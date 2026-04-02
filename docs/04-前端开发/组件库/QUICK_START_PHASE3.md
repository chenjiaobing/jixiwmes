# 🚀 Phase 3 出库服务迁移 - 快速开始

## ⚡ 30 分钟完成迁移

### ✅ Step 1: 运行迁移脚本（3 分钟）

**双击运行**:
```
D:\项目代码\jixiwmes\java\migrate-wms-outbound.bat
```

**预期输出**:
```
========================================
WMS 出库服务迁移工具 - Phase 3
========================================

[Step 1/3] 复制出库相关 Java 文件...

  ✓ Entity 文件已复制
  ✓ Mapper 文件已复制
  ✓ Service 文件已复制
  ✓ Controller 文件已复制
  ✓ VO 文件已复制

[Step 2/3] 复制 Mapper XML 文件...

  ✓ Mapper XML 文件已复制

========================================
✅ 文件复制完成！
========================================
```

---

### ✅ Step 2: IDEA 中替换包路径（5 分钟）

**打开 IDEA**,加载 `base-cloud-module` 项目

#### 第一次全局替换

1. **按 Ctrl+Shift+R**

2. **配置参数**:
   ```
   查找 (Regex): com\.base\.modules\.wms\.busi
   替换为：com.base.boot.basecloud.wms.outbound
   范围：base-cloud-wms-outbound/src/main/java
   ```

3. **点击**: `Replace All`

#### 第二次全局替换（XML 文件）

1. **再次按 Ctrl+Shift+R**

2. **配置参数**:
   ```
   查找 (Regex): namespace="com\.base\.modules\.wms\.busi
   替换为：namespace="com.base.boot.basecloud.wms.outbound
   范围：base-cloud-wms-outbound/src/main/resources
   ```

3. **点击**: `Replace All`

#### 验证替换结果

打开任意一个文件，如 `BusiOm.java`:
```java
// ✅ 应该是这样
package com.base.boot.basecloud.wms.outbound.entity;

// ❌ 不应该这样
package com.base.modules.wms.busi.entity;
```

---

### ✅ Step 3: 添加依赖（2 分钟）

**编辑 pom.xml**:

在 `base-cloud-wms-outbound/pom.xml` 的 `<dependencies>` 中添加:

```xml
<!-- WMS 基础数据服务 -->
<dependency>
    <groupId>com.base.boot</groupId>
    <artifactId>base-cloud-wms-basic</artifactId>
    <version>2.4.6</version>
</dependency>
```

**保存文件**。

---

### ✅ Step 4: Maven 编译验证（10 分钟）

**运行编译命令**:

```bash
cd D:\项目代码\jixiwmes\java\base-cloud-module

mvn clean package -pl base-cloud-wms-outbound -am -DskipTests
```

**等待编译完成**（约 5-10 分钟）

**预期结果**:
```
[INFO] BUILD SUCCESS
[INFO] Total time:  5-10 minutes
```

---

## 📊 完整操作清单

请按顺序执行并勾选：

- [ ] **Step 1**: 运行 migrate-wms-outbound.bat
- [ ] **Step 2**: 在 IDEA 中替换包路径（Ctrl+Shift+R）
- [ ] **Step 3**: 添加 base-cloud-wms-basic 依赖到 pom.xml
- [ ] **Step 4**: 运行 Maven 编译
- [ ] **确认**: 看到 "BUILD SUCCESS"

**全部完成后**: Phase 3 迁移成功完成！🎉

---

## 🔧 常见问题

### 问题 1: 找不到 BaseGoods 等基础实体类

**解决方案**:
1. 确保 Phase 1 已完成
2. 检查 pom.xml 是否添加了 `base-cloud-wms-basic` 依赖
3. 重新执行 `mvn install` 安装 basic 模块

---

### 问题 2: 编译时提示循环依赖

**解决方案**:
1. 检查是否有 Service 之间的循环引用
2. 使用 `@Lazy` 注解延迟加载
3. 重构代码结构

---

### 问题 3: SQL Server 语法错误

**示例**:
```
error: GETDATE() cannot be resolved
```

**解决方案**:

修改为 MySQL 语法：
```java
// SQL Server
@Column(insertable = false, updatable = false)
private final Date createTime;  // DEFAULT GETDATE()

// MySQL
@Column(insertable = false, updatable = false)
private final Date createTime;  // DEFAULT NOW()
```

---

## 📝 详细文档参考

如需更详细的说明，请查看：

- **[PHASE3_OUTBOUND_MIGRATION.md](PHASE3_OUTBOUND_MIGRATION.md)** - 完整迁移指南（464 行）
- **[MIGRATION_GUIDE.md](MIGRATION_GUIDE.md)** - 总体迁移指南（535 行）
- **[QUICK_START_PHASE2.md](QUICK_START_PHASE2.md)** - Phase 2 快速开始（可参考）

---

## 💡 下一步

Phase 3 完成后，可以：

1. **启动服务测试**:
   ```
   在 IDEA 中运行 WmsOutboundServiceApplication
   访问：http://localhost:8083/doc.html
   ```

2. **继续其他 Phase**:
   - Phase 4: 库存服务迁移
   - Phase 5: PDA 服务迁移
   - Phase 6: 打印服务迁移

3. **生成总结报告**:
   我可以为您生成 Phase 3 迁移报告

---

## 🎯 成功标志

✅ 看到以下输出表示成功：

```
========================================
✅ 编译成功！
========================================
📊 编译统计:
  编译生成的 class 文件：XXX 个
  
🎉 Phase 3 迁移完成！
```

---

**准备好了吗？让我们开始吧！** 🚀

**第一步**: 双击运行 `migrate-wms-outbound.bat`  
**第二步**: Ctrl+Shift+R 替换包路径  
**第三步**: 添加依赖  
**第四步**: Maven 编译  

**加油！Phase 3 即将完成！** 💪

---

*文档版本：v1.0*  
*创建日期：2026-03-29*  
*最后更新：2026-03-29*
