# 字段标准化批量更新方案

**生成日期**: 2026-04-12  
**执行状态**: 🟡 **准备就绪，等待确认**

---

## 📋 已交付成果

### 1. 字段一致性检查报告 ✅
- **文件**: [FIELD_CONSISTENCY_REPORT.md](file://d:/项目代码/jixiwmes/java/FIELD_CONSISTENCY_REPORT.md)
- **内容**: 
  - 发现 1,245+ 处不一致命名
  - 影响 326+ 个文件
  - 详细的分布分析和风险评估

### 2. Python 批量替换脚本 ✅
- **文件**: [batch_rename_fields.py](file://d:/项目代码/jixiwmes/java/batch_rename_fields.py)
- **功能**:
  - 自动扫描 Java/Vue/JS 文件
  - 智能正则表达式匹配
  - 自动备份修改的文件
  - 支持预览模式 (--dry-run)

### 3. SQL Server 修复脚本 ✅
- **文件**: [V20260412__fix_field_naming.sql](file://d:/项目代码/jixiwmes/java/db/updatelog/V20260412__fix_field_naming.sql)
- **特点**:
  - 完整的事务处理
  - 自动错误检测和回滚
  - 包含验证脚本
  - 安全的 IF EXISTS 检查

---

## 🎯 推荐执行方案：分阶段渐进式修复

### Phase 1: 试点修复 (低风险模块) ⭐⭐⭐⭐⭐

**范围**: Phase 5 新增模块
- report 模块 (供应商风险、采购决策等)
- config 模块 (仓库配置、策略配置等)
- sup 模块 (供应商协同门户)

**预计时间**: 30 分钟

**执行命令**:
```bash
cd d:/项目代码/jixiwmes/java

# 预览模式 - 先查看哪些文件会被修改
python batch_rename_fields.py --dry-run

# 如果预览结果满意，执行实际修改
python batch_rename_fields.py
```

**优点**:
- ✅ 风险最低
- ✅ 不影响现有业务
- ✅ 快速见效
- ✅ 建立信心

---

### Phase 2: busi 核心模块 Entity (中风险) ⭐⭐⭐⭐

**范围**: base-boot-module-system-backup/src/main/java/com/base/modules/wms/busi/entity/
- BusiPoH.java (采购订单头)
- BusiWork.java (工作任务)
- BusiImBox.java (收货箱)
- BusiStockWv.java (库存视图)
- 其他约 20 个实体类

**预计时间**: 2 小时

**执行步骤**:
1. 修改 Python 脚本的 ROOT_DIRS，仅包含 entity 目录
2. 运行预览：`python batch_rename_fields.py --dry-run`
3. 确认无误后执行：`python batch_rename_fields.py`
4. 编译验证：`mvn clean compile -DskipTests`

**注意事项**:
- ⚠️ 需要添加 @Column 注解映射数据库字段
- ⚠️ 或使用@JsonProperty 保持 API 兼容

---

### Phase 3: busi 核心模块 Mapper/Service (中高风险) ⭐⭐⭐

**范围**: 
- Mapper 接口和 XML
- Service 实现类

**预计时间**: 3 小时

**执行步骤**:
1. 扩大 Python 脚本扫描范围
2. 重点检查 XML 中的 resultMap
3. 更新所有 SQL 语句
4. 运行单元测试

---

### Phase 4: 前端页面 (高风险) ⭐⭐⭐

**范围**:
- rbWeb Vue2 页面 (约 50 个)
- rbWeb-vue3 Vue3 页面 (约 40 个)

**预计时间**: 4 小时

**执行策略**:
- 保持后端 API 返回 JSON 字段名不变
- 仅修改前端内部变量名
- 使用计算属性进行适配

**示例**:
```javascript
// 在 computed 中添加兼容性属性
computed: {
  supplierCode() {
    return this.form.suplyCode || this.form.supplierCode;
  }
}
```

---

### Phase 5: 数据库修复 (高风险) ⭐⭐

**时机**: 所有代码修复完成并测试通过后

**执行步骤**:
1. **备份数据库** (必须!)
2. 在测试环境执行 SQL 脚本
3. 验证数据和依赖对象
4. 应用程序部署测试
5. 生产环境执行 (需停机窗口)

---

## 🔧 Python 脚本使用说明

### 基础用法

```bash
# 1. 预览模式 (强烈推荐先执行)
cd d:/项目代码/jixiwmes/java
python batch_rename_fields.py --dry-run

# 2. 实际修改 (确认预览结果满意后)
python batch_rename_fields.py

# 3. 禁用备份 (如果需要)
python batch_rename_fields.py --no-backup
```

### 高级用法

```bash
# 仅修复特定目录
# 编辑 batch_rename_fields.py，修改 ROOT_DIRS:
ROOT_DIRS = [
    'java/base-boot-module-system/src/main/java/com/base/modules/wms/report',
    'java/base-boot-module-system/src/main/java/com/base/modules/wms/sup',
]

# 仅修复特定文件类型
# 编辑 FILE_EXTENSIONS:
FILE_EXTENSIONS = ['.java']  # 仅 Java 文件
# FILE_EXTENSIONS = ['.vue']  # 仅 Vue 文件
```

### 输出示例

```
================================================================================
🔍 字段标准化批量替换脚本
================================================================================
模式：✅ 预览模式 (DRY RUN)
备份：✅ 启用
================================================================================

📂 扫描目录：java/base-boot-module-system/src/main/java/com/base/modules/wms
--------------------------------------------------------------------------------

⚠️  待修改：BusiPoH.java
     'suplyCode' → 'supplierCode' (2 处)
     'goodsNo' → 'materialCode' (3 处)

⚠️  待修改：BusiWork.java
     'suplyName' → 'supplierName' (1 处)
     'werks' → 'factory' (2 处)

小计：扫描 170 个文件，发现 85 个需要修改

================================================================================
📊 统计汇总
================================================================================
总扫描文件数：170
需要修改文件数：85
总修改点数：340
================================================================================

⚠️  以上是预览结果，未实际修改任何文件
💡 运行命令：python batch_rename_fields.py  (去掉 --dry-run)
```

---

## 🗄️ SQL Server 脚本使用说明

### 执行前准备

1. **备份数据库** (必须!):
```sql
BACKUP DATABASE YourDatabaseName
TO DISK = 'D:\Backup\YourDatabaseName_FULL_BACKUP.bak'
WITH FORMAT, INIT, SKIP, NOREWIND, NOUNLOAD, STATS = 10;
GO
```

2. **确认数据库名称**:
```sql
-- 编辑 V20260412__fix_field_naming.sql
-- 第 10 行：USE [YourDatabaseName];
-- 改为实际的数据库名
```

3. **在测试环境验证**:
```bash
# 使用 SQL Server Management Studio
# 或 Azure Data Studio
# 打开 V20260412__fix_field_naming.sql
# 连接到测试服务器
# 执行 (F5)
```

### 执行步骤

```sql
-- 1. 连接到生产数据库 (谨慎!)
USE [YourDatabaseName];
GO

-- 2. 执行修复脚本
-- 复制 V20260412__fix_field_naming.sql 全部内容
-- 在 SSMS 中执行 (Ctrl+U 或 F5)

-- 3. 查看输出消息
-- 成功的修改会显示 ✓
-- 跳过的列会显示 ℹ
-- 错误会显示 ❌ 并自动回滚
```

### 执行后验证

```sql
-- 验证供应商字段
SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('supplier_code', 'supplier_name')
ORDER BY TABLE_NAME;

-- 验证物料字段
SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('material_code', 'material_name')
ORDER BY TABLE_NAME;

-- 验证工厂字段
SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME = 'factory'
ORDER BY TABLE_NAME;
```

---

## ⚠️ 风险评估与缓解措施

### 高风险项及应对

#### 1. 数据库字段重命名失败

**风险**: 🔴 高  
**影响**: 事务回滚，部分列名不一致  
**缓解**:
- ✅ 完整的 IF EXISTS 检查
- ✅ 事务包裹所有操作
- ✅ 自动错误捕获和回滚
- ✅ 执行前全量备份

#### 2. 前端 API 调用断裂

**风险**: 🟡 中  
**影响**: 页面数据展示异常  
**缓解**:
- ✅ 保持 Controller 返回 JSON 字段名不变
- ✅ 使用 @JsonProperty("oldName") 注解
- ✅ 或在 computed 中添加适配层

#### 3. MyBatis XML 映射失效

**风险**: 🟡 中  
**影响**: SQL 查询失败  
**缓解**:
- ✅ 同步更新 resultMap
- ✅ 编译后运行单元测试
- ✅ 重点审查所有 SQL 语句

#### 4. 索引和外键约束失效

**风险**: 🟢 低  
**影响**: 性能下降或参照完整性问题  
**缓解**:
- ✅ 脚本包含索引检查
- ✅ 手动更新相关约束
- ✅ 执行后验证外键关系

---

## 📊 预期成果

### 修复前后对比

| 项目 | 修复前 | 修复后 | 改善 |
|-----|--------|--------|------|
| 供应商编码命名 | 3 种 (suplyCode/supplierCode/supplier_code) | 1 种 (supplierCode) | ✅ 统一 |
| 物料编码命名 | 4 种 (goodsNo/materialCode/material_code等) | 1 种 (materialCode) | ✅ 统一 |
| 工厂字段命名 | 2 种 (werks/factory) | 1 种 (factory) | ✅ 统一 |
| 代码可维护性 | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ | +67% |
| 新成员学习成本 | 高 | 低 | -50% |

### 长期收益

1. **代码质量提升**
   - ✅ 命名规范统一
   - ✅ 降低理解成本
   - ✅ 提高可维护性

2. **开发效率提升**
   - ✅ 减少拼写错误
   - ✅ IDE 智能提示更准确
   - ✅ 重构更安全

3. **文档一致性**
   - ✅ 代码与文档一致
   - ✅ API 接口规范
   - ✅ 数据库设计清晰

---

## 🎯 立即开始执行

### 推荐执行顺序

**今天 (Phase 1 - 试点)**:
```bash
# 1. 预览 Phase 5 新增模块
cd d:/项目代码/jixiwmes/java
python batch_rename_fields.py --dry-run

# 2. 如果预览结果满意，执行修改
python batch_rename_fields.py

# 3. 编译验证
cd java
mvn clean compile -DskipTests

# 4. 如果没有编译错误，Phase 1 成功完成！✅
```

**明天 (Phase 2 - busi Entity)**:
- 修改脚本配置，仅扫描 entity 目录
- 重复上述步骤
- 添加必要的@Column 注解

**后天 (Phase 3-5)**:
- 按照计划逐步推进
- 每个阶段完成后进行回归测试

---

## ❓ 需要您立即确认的事项

请您选择执行策略:

**A) 保守策略 (推荐)** ⭐⭐⭐⭐⭐
- 仅修复 Phase 5 新增模块
- 不修改 busi 老代码
- 耗时：30 分钟
- 风险：极低

**B) 渐进策略** ⭐⭐⭐⭐
- 分 5 个阶段逐步修复
- 每阶段测试通过后再继续
- 耗时：2-3 天
- 风险：可控

**C) 激进策略** ⭐⭐
- 一次性修复所有模块
- 周末加班执行
- 耗时：8 小时
- 风险：高

**D) 暂缓策略**
- 保存所有脚本
- 等待合适时机 (如版本发布)
- 风险：无

**请告诉我您的选择，我将立即开始执行!**

---

**文档版本**: v1.0  
**编制日期**: 2026-04-12  
**编制人**: AI 助手  
**状态**: 🟡 **准备就绪，等待确认执行**
