# SQL Server 字段标准化验证脚本使用指南

**生成日期**: 2026-03-31  
**配套脚本**: V20260331__fix_field_naming_full.sql  
**状态**: ✅ **已生成完成**

---

## 📋 脚本说明

### 文件清单

1. **V20260331__verify_field_naming_complete.sql** - 完整验证脚本 (新建)
   - 功能：全面检查数据库中的旧字段名
   - 输出：详细的统计报告和修复建议
   - 用途：在程序运行前执行，提前发现问题

2. **V20260331__fix_field_naming_full.sql** - 主修复脚本
   - 功能：批量重命名不规范的字段
   - 包含：事务处理、错误回滚、索引检查
   - 用途：在测试/生产环境执行修复

---

## 🎯 使用场景

### 场景 1: 程序启动前验证 ⭐⭐⭐⭐⭐

**目的**: 提前发现数据库字段与代码不一致的问题

**步骤**:
```sql
-- 1. 连接到数据库
USE [YourDatabaseName];
GO

-- 2. 执行验证脚本
-- 打开 V20260331__verify_field_naming_complete.sql
-- 执行 (F5)

-- 3. 查看输出结果
-- 如果发现旧字段名 → 需要执行修复脚本
-- 如果未发现旧字段名 → 可以直接启动程序
```

---

### 场景 2: 修复后验证 ⭐⭐⭐⭐

**目的**: 确认修复脚本执行成功

**步骤**:
```sql
-- 1. 先执行修复脚本
-- 打开 V20260331__fix_field_naming_full.sql
-- 执行 (F5)

-- 2. 再执行验证脚本
-- 打开 V20260331__verify_field_naming_complete.sql
-- 执行 (F5)

-- 3. 检查结果
-- 应显示"✅ 通过：未发现旧字段名"
```

---

### 场景 3: 定期检查 ⭐⭐⭐

**目的**: 确保数据库字段命名持续符合规范

**频率**: 每月/每季度执行一次

**步骤**:
```sql
-- 直接执行验证脚本
-- 打开 V20260331__verify_field_naming_complete.sql
-- 执行 (F5)
```

---

## 📊 输出内容详解

### 第 1 部分：统计概览

**输出示例**:
```
【旧字段名统计】
old_field_name | occurrence_count
---------------|-----------------
goodsNo        | 15
suplyCode      | 8
werks          | 4

【新字段名统计】
new_field_name | occurrence_count
---------------|-----------------
material_code  | 15
supplier_code  | 8
factory        | 4
```

**解读**:
- 如果旧字段有计数 → 需要修复
- 如果新字段有计数 → 已经修复
- 理想状态：旧字段为 0，新字段有值

---

### 第 2-5 部分：详细检查

**输出示例**:
```
【检查 suplyCode - 应改为 supplier_code】
table_name    | column_name | data_type | fix_script
--------------|-------------|-----------|------------------------------------
busi_im_box   | suplyCode   | nvarchar  | EXEC sp_rename 'busi_im_box.suplyCode', 'supplier_code', 'COLUMN'
busi_work     | suplyCode   | nvarchar  | EXEC sp_rename 'busi_work.suplyCode', 'supplier_code', 'COLUMN'
```

**用途**:
- 精确定位问题字段的位置
- 提供一键修复脚本
- 可直接复制执行

---

### 第 6 部分：按表分组统计

**输出示例**:
```
table_name       | old_field_count | old_field_names
-----------------|-----------------|------------------------
busi_im_box      | 5               | suplyCode, goodsNo, werks
busi_stock_wv    | 4               | suplyCode, goodsNo
```

**用途**:
- 快速识别哪些表问题最多
- 优先修复核心业务表
- 评估修复工作量

---

### 第 7 部分：字段映射关系检查

**输出示例**:
```
field_category | old_name | new_name      | old_exists | new_exists
---------------|----------|---------------|------------|------------
供应商编码     | suplyCode| supplier_code | 8          | 8
物料编码       | goodsNo  | material_code | 15         | 15
工厂           | werks    | factory       | 4          | 4
```

**解读**:
- `old_exists = 0` 且 `new_exists > 0` → ✅ 完美
- `old_exists > 0` 且 `new_exists = 0` → ⚠️ 待修复
- `old_exists > 0` 且 `new_exists > 0` → ⚠️ 冲突风险

---

### 第 8 部分：兼容性警告

**输出示例**:
```
table_name    | old_field_names        | new_field_names       | warning
--------------|------------------------|----------------------|-------------------------
busi_im_box   | suplyCode, goodsNo     | supplier_code, ...   | ⚠️ 警告：该表同时存在新旧字段
```

**风险**:
- 数据不一致：新旧字段可能存储不同数据
- 程序错误：可能读取错误的字段
- 维护困难：不清楚应该使用哪个字段

**解决方案**:
1. 立即执行修复脚本
2. 迁移旧字段数据到新字段
3. 删除或重命名旧字段

---

### 第 9 部分：验证总结

**输出示例 1** (发现问题):
```
⚠️ 警告：发现 27 个旧字段名!
建议：执行 V20260331__fix_field_naming_full.sql 进行修复
⚠️ 警告：发现 3 个表同时存在新旧字段!
建议：检查这些表的数据一致性，避免重复字段导致的问题
```

**输出示例 2** (完全通过):
```
✅ 通过：未发现旧字段名，数据库字段已完全标准化!
```

---

## 🔧 完整执行流程

### 标准流程 (推荐)

```
Step 1: 备份数据库
  ↓
Step 2: 执行验证脚本
  ↓
Step 3: 分析验证结果
  ↓
Step 4: 如有问题，执行修复脚本
  ↓
Step 5: 再次执行验证脚本
  ↓
Step 6: 验证通过，启动程序测试
```

---

### 快速流程 (仅验证)

```bash
# 1. 打开 SSMS (SQL Server Management Studio)

# 2. 连接到数据库服务器

# 3. 选择目标数据库
USE [YourDatabaseName];
GO

# 4. 打开验证脚本文件
# V20260331__verify_field_naming_complete.sql

# 5. 执行 (F5)

# 6. 查看"消息"选项卡的输出

# 7. 根据结果决定下一步行动
```

---

## ⚠️ 常见问题

### Q1: 如何解读"同时存在新旧字段"?

**A**: 这表示某个表中既有旧字段名 (如 suplyCode),又有新字段名 (如 supplier_code)

**风险**: 
- 程序可能读取错误的字段
- 数据可能不一致

**解决方案**:
```sql
-- 1. 检查这两个字段的数据
SELECT suplyCode, supplier_code 
FROM busi_im_box 
WHERE suplyCode != supplier_code;

-- 2. 如果数据相同，删除旧字段
ALTER TABLE busi_im_box DROP COLUMN suplyCode;

-- 3. 如果数据不同，需要数据迁移
UPDATE busi_im_box 
SET supplier_code = suplyCode 
WHERE supplier_code IS NULL;

ALTER TABLE busi_im_box DROP COLUMN suplyCode;
```

---

### Q2: 验证脚本执行很慢怎么办？

**A**: 第一次执行可能需要扫描所有系统表，属于正常现象

**优化方法**:
```sql
-- 添加 WITH (NOLOCK) 提示，减少锁等待
SELECT t.name, c.name
FROM sys.columns c WITH (NOLOCK)
INNER JOIN sys.tables t WITH (NOLOCK) ON c.object_id = t.object_id
WHERE c.name IN ('suplyCode', 'suplyName');
```

---

### Q3: 修复脚本执行失败怎么办？

**A**: 可能的原因和解决方案:

1. **权限不足**
   ```sql
   -- 需要使用 db_owner 或 dbo 架构权限
   -- 联系 DBA 授权
   ```

2. **字段被引用**
   ```sql
   -- 检查是否有外键约束
   SELECT fk.name, t.name
   FROM sys.foreign_keys fk
   INNER JOIN sys.tables t ON fk.parent_object_id = t.object_id;
   
   -- 临时删除约束，修复后再重建
   ```

3. **字段用于索引**
   ```sql
   -- 检查索引
   SELECT i.name, t.name
   FROM sys.indexes i
   INNER JOIN sys.tables t ON i.object_id = t.object_id;
   
   -- 先删除索引，修复后再重建
   ```

---

### Q4: 如何在多个环境中执行？

**A**: 建议的执行顺序:

```
开发环境 (Dev)
  ↓ 验证通过
测试环境 (Test)
  ↓ 验证通过 + 功能测试通过
预发布环境 (Staging)
  ↓ 验证通过 + 性能测试通过
生产环境 (Prod) - 需要变更窗口
```

**每个环境的注意事项**:
- **Dev**: 随时执行，大胆尝试
- **Test**: 完整回归测试
- **Staging**: 性能验证
- **Prod**: 申请变更窗口，备份后执行

---

## 📈 验证报告模板

### 执行记录表

| 执行日期 | 环境 | 执行人 | 旧字段数 | 新字段数 | 结果 | 备注 |
|---------|------|--------|---------|---------|------|------|
| 2026-03-31 | Dev |张三 | 0 | 27 | ✅ 通过 | - |
| 2026-03-31 | Test |李四 | 0 | 27 | ✅ 通过 | - |
| 2026-04-01 | Prod |王五 | 0 | 27 | ✅ 通过 | 已上线 |

---

### 问题跟踪表

| 序号 | 表名 | 旧字段 | 新字段 | 状态 | 修复日期 | 备注 |
|------|------|--------|--------|------|---------|------|
| 1 | busi_im_box | suplyCode | supplier_code | ✅ 已修复 | 2026-03-31 | - |
| 2 | busi_work | werks | factory | ✅ 已修复 | 2026-03-31 | - |

---

## 🎯 最佳实践

### 1. 定期验证

**建议频率**:
- 开发环境：每周执行
- 测试环境：每次部署前
- 生产环境：每月执行

### 2. 自动化集成

**CI/CD 集成示例**:
```yaml
# Azure DevOps Pipeline 示例
steps:
- task: SqlAzureDacpacDeployment@1
  inputs:
    azureSubscription: 'MyServiceConnection'
    ServerName: '$(databaseServer)'
    DatabaseName: '$(databaseName)'
    SqlFile: '$(System.DefaultWorkingDirectory)/**/V20260331__verify_field_naming_complete.sql'
    
- script: |
    # 解析 SQL 输出，如果有旧字段则失败
    if grep -q "⚠️ 警告：发现" $(Pipeline.Workspace)/verification_output.txt; then
      echo "##vso[task.logissue type=error]发现旧字段名!"
      exit 1
    fi
  displayName: 'Check Field Naming Verification'
```

### 3. 文档化

**建议记录**:
- 每次执行的输出结果
- 发现的问题及修复过程
- 经验教训和改进建议

---

## 📞 技术支持

### 相关文档

1. [V20260331__fix_field_naming_full.sql](file://d:/项目代码/jixiwmes/java/db/updatelog/V20260331__fix_field_naming_full.sql) - 主修复脚本
2. [FIELD_STANDARDIZATION_ULTIMATE_REPORT.md](file://d:/项目代码/jixiwmes/java/FIELD_STANDARDIZATION_ULTIMATE_REPORT.md) - 完整报告
3. [SQL_SERVER_FIELD_STANDARDIZATION_GUIDE.md](file://d:/项目代码/jixiwmes/java/SQL_SERVER_FIELD_STANDARDIZATION_GUIDE.md) - 执行指南

### 联系方式

如有疑问，请参考上述文档或联系项目技术负责人。

---

**文档版本**: v1.0  
**编制日期**: 2026-03-31  
**状态**: ✅ **已生成完成，可以使用**
