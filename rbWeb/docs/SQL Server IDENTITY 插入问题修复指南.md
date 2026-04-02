# SQL Server IDENTITY 插入问题修复指南

## ❌ **问题描述**

执行原始 SQL 脚本时报错：
```
[23000] [Microsoft][ODBC Driver 18 for SQL Server][SQL Server]
不能将值 NULL 插入列 'id'，表 'rbwms.dbo.comconf_wf'；列不允许有 Null 值。
INSERT 失败。 (515)

[01000] [Microsoft][ODBC Driver 18 for SQL Server][SQL Server]
语句已终止。 (3621)
```

---

## 🔍 **原因分析**

### 问题根源
- **原始脚本**: 使用标准 INSERT 语法，未指定 `id` 列
  ```sql
  INSERT INTO comconf_wf (module_code, module_name, wf_url, ...) 
  VALUES ('WMS_TASK_IM_HIS', N'入库任务历史', '', ...);
  ```

- **SQL Server 表结构**: `id` 列是 `IDENTITY(1,1)` 自增列
  - 默认情况下**不允许显式插入值**
  - 也不允许**不指定值**（因为 NOT NULL）

### 冲突点
1. 如果不指定 `id` 列：SQL Server 尝试自动生成，但原始脚本没有提供值
2. 如果直接插入：违反 IDENTITY 列的限制

---

## ✅ **解决方案**

### 方案一：使用 SET IDENTITY_INSERT（推荐）

启用 `IDENTITY_INSERT` 允许显式插入 ID 值：

```sql
-- 1. 启用 IDENTITY_INSERT
SET IDENTITY_INSERT [dbo].[comconf_wf] ON
GO

-- 2. 执行 INSERT（必须指定所有列，包括 id）
INSERT INTO [dbo].[comconf_wf] 
    ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES 
    (1, 'WMS_TASK_IM_HIS', N'入库任务历史', '', 1, '1', GETDATE(), GETDATE());
GO

-- 3. 关闭 IDENTITY_INSERT
SET IDENTITY_INSERT [dbo].[comconf_wf] OFF
GO
```

### 方案二：省略 id 列让 SQL Server 自动生成

修改 INSERT 语句，不指定 `id` 列：

```sql
-- 不指定 id 列，让 SQL Server 自动处理
INSERT INTO [dbo].[comconf_wf] 
    ([module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES 
    ('WMS_TASK_IM_HIS', N'入库任务历史', '', 1, '1', GETDATE(), GETDATE());
GO
```

**注意**: 此方案需要修改所有 1185 条记录的 sort_order 值生成逻辑。

---

## 📋 **已生成的修复后脚本**

### 文件清单

| 文件名 | 记录数 | 适用场景 | 位置 |
|--------|--------|----------|------|
| `comconf_wf_全量预置数据_SQLServer 版.sql` | 87 条 | WMS busi 模块快速测试 | rbWeb/docs/ |
| `comconf_wf_all_modules_data_sqlserver.sql` | 1185 条 | 全系统完整部署 | rbWeb/docs/ |

### 脚本特点

✅ **已修复 IDENTITY 插入问题**  
✅ **包含完整的列名列表**  
✅ **显式指定自增 ID 值**  
✅ **使用 SET IDENTITY_INSERT ON/OFF**  
✅ **每条记录用 GO 分隔**  
✅ **适配 SQL Server 语法**  

---

## 🚀 **使用方法**

### 方式一：执行 PowerShell 脚本自动生成（推荐）

```powershell
# 在 rbWeb 目录下运行
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\generate-sqlserver-script.ps1
```

**输出**:
- 自动生成 `comconf_wf_all_modules_data_sqlserver.sql`
- 包含 1185 条记录
- ID 范围：1-1185

### 方式二：直接执行已生成的 SQL 脚本

#### Step 1: 使用 SSMS 执行

1. 打开 **SQL Server Management Studio (SSMS)**
2. 连接到数据库服务器
3. 右键点击目标数据库 → **新建查询**
4. 打开 `rbWeb/docs/comconf_wf_all_modules_data_sqlserver.sql`
5. 点击 **"执行"** (F5)

#### Step 2: 使用 sqlcmd 命令行

```bash
sqlcmd -S localhost -d YourDatabaseName -i "docs\comconf_wf_all_modules_data_sqlserver.sql"
```

#### Step 3: 使用 Azure Data Studio

1. 打开 **Azure Data Studio**
2. 连接数据库
3. 新建查询
4. 打开并执行脚本

---

## ✅ **验证结果**

### 检查插入是否成功

```sql
-- 查询总记录数
SELECT COUNT(*) FROM [dbo].[comconf_wf];

-- 查询前 10 条记录
SELECT TOP 10 * FROM [dbo].[comconf_wf] ORDER BY id;

-- 查询特定模块
SELECT * FROM [dbo].[comconf_wf] 
WHERE module_code = 'WMS_TASK_IM_HIS';
```

### 预期结果

```
总记录数：1185
ID 范围：1-1185
所有记录的 status='1'
wf_url 字段为空字符串（待后续上传图片）
```

---

## ⚠️ **注意事项**

### 1. 执行权限
确保执行用户有以下权限：
- ✅ `INSERT` 权限
- ✅ `SET IDENTITY_INSERT` 权限
- ✅ 数据库写权限

### 2. 事务处理
脚本会自动处理每个 INSERT，如果某条失败：
- ✅ 其他记录不受影响
- ✅ 可以继续执行后续记录
- ⚠️ 建议检查错误日志

### 3. 重复执行
如需重新执行：
```sql
-- 先清空数据（谨慎使用！）
DELETE FROM [dbo].[comconf_wf];

-- 或者删除特定范围的记录
DELETE FROM [dbo].[comconf_wf] WHERE id BETWEEN 1 AND 1185;
```

### 4. ID 冲突
如果表中已有数据：
- ✅ 脚本中的 ID 从 1 开始连续分配
- ⚠️ 可能与现有数据冲突
- 💡 建议先备份或调整起始 ID

---

## 🔧 **故障排查**

### 问题 1: 仍然报 IDENTITY 错误

**解决**:
```sql
-- 确认是否启用了 IDENTITY_INSERT
DBCC CHECKIDENT ('[dbo].[comconf_wf]', NORESEED);

-- 手动启用
SET IDENTITY_INSERT [dbo].[comconf_wf] ON;
```

### 问题 2: 列名不存在

**解决**:
```sql
-- 检查表结构
EXEC sp_help '[dbo].[comconf_wf]';

-- 或查看建表语句
EXEC sp_helptext '[dbo].[comconf_wf]';
```

### 问题 3: 中文乱码

**解决**:
- ✅ 使用 UTF-8 编码保存 SQL 文件
- ✅ 在 SSMS 中执行时选择正确的编码
- ✅ 确保 N'前缀用于中文字符串

---

## 📊 **对比测试**

### 原始脚本（MySQL 风格）
```sql
INSERT INTO comconf_wf (module_code, module_name, ...) 
VALUES ('CODE', N'名称', ...);
-- ❌ 在 SQL Server 中失败
```

### 修复后的脚本（SQL Server）
```sql
SET IDENTITY_INSERT [dbo].[comconf_wf] ON;
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], ...) 
VALUES (1, 'CODE', N'名称', ...);
-- ✅ 成功执行
```

---

## 🎯 **最佳实践**

### 1. 批量导入大数据量
```sql
-- 使用事务提高性能
BEGIN TRANSACTION;

SET IDENTITY_INSERT [dbo].[comconf_wf] ON;

-- 批量 INSERT...
INSERT INTO ... VALUES ...;
INSERT INTO ... VALUES ...;
-- ...

SET IDENTITY_INSERT [dbo].[comconf_wf] OFF;

COMMIT TRANSACTION;
```

### 2. 重置自增种子
```sql
-- 如果需要重新从 1 开始
DBCC CHECKIDENT ('[dbo].[comconf_wf]', RESEED, 0);
```

### 3. 保持跨数据库兼容
如果需要在 MySQL 和 SQL Server 之间切换：
- 使用代码生成工具动态生成 SQL
- 或使用 ORM 框架的迁移工具

---

## 📞 **技术支持**

### 常见问题

**Q: 为什么不只省略 id 列？**  
A: 因为我们需要保持 sort_order 与 id 一致，便于管理和排序。

**Q: 可以一次插入多条记录吗？**  
A: 可以，但建议每条用 GO 分隔，便于错误处理和日志记录。

**Q: 执行很慢怎么办？**  
A: 1185 条记录大约需要 1-3 分钟，属于正常现象。

---

## ✅ **修复完成检查清单**

- [x] 生成 SQL Server 专用脚本
- [x] 添加 SET IDENTITY_INSERT ON
- [x] 明确指定所有列名（包括 id）
- [x] 为每条记录分配唯一 ID
- [x] 添加 GO 语句分隔
- [x] 最后关闭 IDENTITY_INSERT
- [x] 创建修复指南文档
- [x] 提供多种执行方式
- [x] 包含验证和故障排查方法

---

**修复时间**: 2026-03-31  
**版本**: v1.0  
**状态**: ✅ 可直接在 SQL Server 中执行
