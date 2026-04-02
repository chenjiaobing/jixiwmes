# SQL Server IDENTITY INSERT 问题 - 快速修复指南

## ✅ **问题已修复！**

`rbWeb\docs\comconf_wf_all_modules_data.sql` 文件已成功修复，主要修改：

### 修改内容

1. ✅ **添加 SET IDENTITY_INSERT ON**
   ```sql
   SET IDENTITY_INSERT [dbo].[comconf_wf] ON
   GO
   ```

2. ✅ **修改所有 INSERT 语句包含 [id] 列**
   ```sql
   -- 修改前
   INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
   VALUES ('CODE', N'名称', '', 1, '1', GETDATE(), GETDATE());
   
   -- 修改后
   INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
   VALUES (1, 'CODE', N'名称', '', 1, '1', GETDATE(), GETDATE());
   ```

3. ✅ **添加表架构 [dbo]**
   ```sql
   INSERT INTO [dbo].[comconf_wf] ...
   ```

4. ✅ **在文件末尾添加 SET IDENTITY_INSERT OFF**
   ```sql
   SET IDENTITY_INSERT [dbo].[comconf_wf] OFF
   GO
   ```

---

## 🚀 **如何执行修复后的脚本**

### 方式一：使用 SSMS（推荐）

1. 打开 **SQL Server Management Studio**
2. 连接到数据库服务器
3. 右键目标数据库 → **新建查询**
4. 打开 `rbWeb/docs/comconf_wf_all_modules_data.sql`
5. 按 **F5** 执行

### 方式二：使用 sqlcmd

```bash
sqlcmd -S localhost -d YourDatabaseName -i "docs\comconf_wf_all_modules_data.sql"
```

### 方式三：使用 Azure Data Studio

1. 打开 **Azure Data Studio**
2. 连接数据库
3. 新建查询
4. 打开并执行脚本

---

## ✅ **验证执行结果**

```sql
-- 查询总记录数
SELECT COUNT(*) FROM [dbo].[comconf_wf];

-- 查询前 10 条记录
SELECT TOP 10 * FROM [dbo].[comconf_wf] ORDER BY id;

-- 查询特定模块
SELECT * FROM [dbo].[comconf_wf] 
WHERE module_code LIKE 'WMS%';
```

**预期结果**:
- ✅ 总记录数：1185
- ✅ ID 范围：1-1185
- ✅ 所有记录 status='1'
- ✅ wf_url 字段为空字符串

---

## ⚠️ **注意事项**

### 1. 执行权限
确保有足够权限：
- ✅ INSERT 权限
- ✅ SET IDENTITY_INSERT 权限
- ✅ 数据库写权限

### 2. 重复执行
如需重新执行：
```sql
-- 先清空数据
DELETE FROM [dbo].[comconf_wf];

-- 或者删除特定范围
DELETE FROM [dbo].[comconf_wf] WHERE id BETWEEN 1 AND 1185;
```

### 3. 执行时间
- **预计时间**: 1-3 分钟（1185 条记录）
- **正常现象**: 每条记录用 GO 分隔，便于错误处理

---

## 🔍 **故障排查**

### 仍然报 IDENTITY 错误？

```sql
-- 检查是否启用了 IDENTITY_INSERT
DBCC CHECKIDENT ('[dbo].[comconf_wf]', NORESEED);

-- 手动启用
SET IDENTITY_INSERT [dbo].[comconf_wf] ON;
```

### 中文乱码？

确保：
- ✅ SQL 文件使用 UTF-8 编码保存
- ✅ 在 SSMS 中执行时选择正确的编码
- ✅ 中文字符使用 N'前缀

---

## 📊 **修改对比**

| 项目 | 修改前 | 修改后 |
|------|--------|--------|
| IDENTITY_INSERT | ❌ 未启用 | ✅ 已启用 |
| INSERT 语法 | ❌ 不包含 id | ✅ 包含 [id] 列 |
| 表架构 | ❌ comconf_wf | ✅ [dbo].[comconf_wf] |
| 显式 ID 值 | ❌ 无 | ✅ 1-1185 |
| 结束语句 | ❌ 无 | ✅ SET IDENTITY_INSERT OFF |

---

## 🎯 **为什么这样修复？**

### 问题根源
- SQL Server 的 `id` 列是 `IDENTITY(1,1)` 自增列
- 默认不允许显式插入值
- 但我们的脚本需要指定具体的 ID 值（1-1185）

### 解决方案
- `SET IDENTITY_INSERT ON` 允许临时显式插入 ID
- 必须指定完整的列名列表（包括 id）
- 执行完成后关闭 IDENTITY_INSERT

---

## 📞 **技术支持**

如遇到其他问题，请参考：
- `rbWeb/docs/SQL Server IDENTITY 插入问题修复指南.md`
- `rbWeb/docs/操作指引图片上传简明指南.md`

---

**修复时间**: 2026-03-31  
**版本**: v1.0 (已修复)  
**状态**: ✅ 可直接在 SQL Server 中执行
