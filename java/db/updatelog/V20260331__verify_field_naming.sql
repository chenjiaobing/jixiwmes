-- =============================================
-- SQL Server 字段标准化 - 验证与回滚脚本
-- Validation and Rollback Script
-- =============================================
-- 功能：
--   1. 验证字段重命名是否成功
--   2. 检查依赖对象 (视图/存储过程/函数)
--   3. 提供回滚方案
-- 执行时间：2026-03-31
-- =============================================

USE [YourDatabaseName];
GO

PRINT '===========================================';
PRINT 'SQL Server 字段标准化 - 验证与回滚脚本';
PRINT '生成时间：' + CONVERT(VARCHAR, GETDATE(), 120);
PRINT '===========================================';
GO

-- =============================================
-- 第 1 部分：验证新字段名是否存在
-- =============================================

PRINT '';
PRINT '--- 第 1 部分：验证新字段名 ---';
PRINT '';

-- 1.1 供应商字段验证
PRINT '新增的供应商字段统计:';
SELECT 
    COUNT(*) AS total_columns,
    COUNT(DISTINCT TABLE_NAME) AS affected_tables
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('supplier_code', 'supplier_name');

PRINT '详细列表:';
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('supplier_code', 'supplier_name')
ORDER BY TABLE_NAME, COLUMN_NAME;

-- 1.2 物料字段验证
PRINT '';
PRINT '新增的物料字段统计:';
SELECT 
    COUNT(*) AS total_columns,
    COUNT(DISTINCT TABLE_NAME) AS affected_tables
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('material_code', 'material_name');

PRINT '详细列表:';
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('material_code', 'material_name')
ORDER BY TABLE_NAME, COLUMN_NAME;

-- 1.3 工厂字段验证
PRINT '';
PRINT '新增的工厂字段统计:';
SELECT 
    COUNT(*) AS total_columns,
    COUNT(DISTINCT TABLE_NAME) AS affected_tables
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME = 'factory';

PRINT '详细列表:';
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME = 'factory'
ORDER BY TABLE_NAME;


-- =============================================
-- 第 2 部分：检查旧字段名是否还有残留
-- =============================================

PRINT '';
PRINT '--- 第 2 部分：检查旧字段名残留 ---';
PRINT '';

DECLARE @old_field_count INT;

-- 统计旧字段数量
SELECT @old_field_count = COUNT(*)
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('supplierCode', 'supplierName', 'materialCode', 'materialName', 'factory');

IF @old_field_count > 0
BEGIN
    PRINT '⚠️ 警告：发现 ' + CAST(@old_field_count AS VARCHAR) + ' 个旧字段名残留!';
    PRINT '详细列表:';
    
    SELECT 
        TABLE_NAME,
        COLUMN_NAME,
        DATA_TYPE,
        'EXEC sp_rename ''' + TABLE_NAME + '.' + COLUMN_NAME + ''', ''[new_name]'', ''COLUMN'';' AS fix_script
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE COLUMN_NAME IN ('supplierCode', 'supplierName', 'materialCode', 'materialName', 'factory')
    ORDER BY TABLE_NAME, COLUMN_NAME;
END
ELSE
BEGIN
    PRINT '✅ 通过：未发现旧字段名残留！';
END


-- =============================================
-- 第 3 部分：检查依赖对象
-- =============================================

PRINT '';
PRINT '--- 第 3 部分：检查依赖对象 (视图/存储过程/函数) ---';
PRINT '';

-- 3.1 依赖的视图
PRINT '可能受影响的视图:';
SELECT 
    v.name AS view_name,
    m.definition,
    '需手动更新视图定义' AS action_required
FROM sys.views v
INNER JOIN sys.sql_modules m ON v.object_id = m.object_id
WHERE m.definition LIKE '%supplierCode%' 
   OR m.definition LIKE '%supplierName%'
   OR m.definition LIKE '%materialCode%'
   OR m.definition LIKE '%materialName%'
   OR m.definition LIKE '%factory%';

-- 3.2 依赖的存储过程
PRINT '';
PRINT '可能受影响的存储过程:';
SELECT 
    p.name AS proc_name,
    m.definition,
    '需手动更新存储过程' AS action_required
FROM sys.procedures p
INNER JOIN sys.sql_modules m ON p.object_id = m.object_id
WHERE m.definition LIKE '%supplierCode%' 
   OR m.definition LIKE '%supplierName%'
   OR m.definition LIKE '%materialCode%'
   OR m.definition LIKE '%materialName%'
   OR m.definition LIKE '%factory%';

-- 3.3 依赖的函数
PRINT '';
PRINT '可能受影响的标量函数/表值函数:';
SELECT 
    f.name AS function_name,
    f.type_desc AS function_type,
    m.definition,
    '需手动更新函数定义' AS action_required
FROM sys.objects f
INNER JOIN sys.sql_modules m ON f.object_id = m.object_id
WHERE f.type IN ('FN', 'IF', 'TF')
  AND (m.definition LIKE '%supplierCode%' 
    OR m.definition LIKE '%supplierName%'
    OR m.definition LIKE '%materialCode%'
    OR m.definition LIKE '%materialName%'
    OR m.definition LIKE '%factory%');


-- =============================================
-- 第 4 部分：回滚脚本生成
-- =============================================

PRINT '';
PRINT '--- 第 4 部分：回滚脚本 (仅在需要时执行) ---';
PRINT '';

PRINT '如果需要回滚，请执行以下脚本:';
PRINT '';

-- 生成回滚 SQL
SELECT 
    '-- 回滚 ' + TABLE_NAME + '.' + COLUMN_NAME + CHAR(13) +
    'IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID(''' + TABLE_NAME + ''') AND name = ''' + 
    CASE 
        WHEN COLUMN_NAME = 'supplier_code' THEN 'supplierCode'
        WHEN COLUMN_NAME = 'supplier_name' THEN 'supplierName'
        WHEN COLUMN_NAME = 'material_code' THEN 'materialCode'
        WHEN COLUMN_NAME = 'material_name' THEN 'materialName'
        WHEN COLUMN_NAME = 'factory' THEN 'factory'
    END + ''')' + CHAR(13) +
    'BEGIN' + CHAR(13) +
    '    EXEC sp_rename ''' + TABLE_NAME + '.' + COLUMN_NAME + ''', ''' + 
    CASE 
        WHEN COLUMN_NAME = 'supplier_code' THEN 'supplierCode'
        WHEN COLUMN_NAME = 'supplier_name' THEN 'supplierName'
        WHEN COLUMN_NAME = 'material_code' THEN 'materialCode'
        WHEN COLUMN_NAME = 'material_name' THEN 'materialName'
        WHEN COLUMN_NAME = 'factory' THEN 'factory'
    END + ''', ''COLUMN'';' + CHAR(13) +
    '    PRINT ''✓ 已回滚：' + TABLE_NAME + '.' + COLUMN_NAME + ' → ' + 
    CASE 
        WHEN COLUMN_NAME = 'supplier_code' THEN 'supplierCode'
        WHEN COLUMN_NAME = 'supplier_name' THEN 'supplierName'
        WHEN COLUMN_NAME = 'material_code' THEN 'materialCode'
        WHEN COLUMN_NAME = 'material_name' THEN 'materialName'
        WHEN COLUMN_NAME = 'factory' THEN 'factory'
    END + ''';' + CHAR(13) +
    'END' + CHAR(13) +
    'ELSE' + CHAR(13) +
    '    PRINT ''ℹ 跳过：' + TABLE_NAME + '.' + COLUMN_NAME + ' 不存在'';' + CHAR(13) +
    'GO' + CHAR(13)
AS rollback_script
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('supplier_code', 'supplier_name', 'material_code', 'material_name', 'factory')
ORDER BY TABLE_NAME, COLUMN_NAME;


-- =============================================
-- 第 5 部分：数据完整性检查
-- =============================================

PRINT '';
PRINT '--- 第 5 部分：数据完整性检查 ---';
PRINT '';

-- 检查是否有数据丢失
PRINT '检查主要表的数据行数:';

DECLARE @table_name NVARCHAR(128);
DECLARE @sql NVARCHAR(MAX);
DECLARE @row_count BIGINT;

-- 创建临时表存储结果
CREATE TABLE #table_counts (
    table_name NVARCHAR(128),
    row_count BIGINT
);

-- 检查的关键表
DECLARE tables_cursor CURSOR FOR
SELECT TABLE_NAME 
FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_NAME IN (
    'busi_im_box', 'busi_work', 'busi_po_h', 'busi_po_t',
    'busi_stock_wv', 'busi_pick_task', 'busi_im_info', 'busi_om_info',
    'base_goods'
);

OPEN tables_cursor;
FETCH NEXT FROM tables_cursor INTO @table_name;

WHILE @@FETCH_STATUS = 0
BEGIN
    SET @sql = 'SELECT ''' + @table_name + ''', COUNT(*) FROM ' + @table_name + ' WITH (NOLOCK)';
    INSERT INTO #table_counts EXEC sp_executesql @sql;
    FETCH NEXT FROM tables_cursor INTO @table_name;
END

CLOSE tables_cursor;
DEALLOCATE tables_cursor;

SELECT * FROM #table_counts ORDER BY table_name;
DROP TABLE #table_counts;


-- =============================================
-- 第 6 部分：测试建议
-- =============================================

PRINT '';
PRINT '--- 第 6 部分：测试建议 ---';
PRINT '';

PRINT '建议执行以下测试:';
PRINT '1. ✅ 查询测试：SELECT supplier_code, material_code FROM busi_im_box LIMIT 10';
PRINT '2. ✅ 插入测试：INSERT INTO busi_im_box (supplier_code, material_code) VALUES (...)';
PRINT '3. ✅ 更新测试：UPDATE busi_im_box SET supplier_code = ... WHERE ...';
PRINT '4. ✅ 关联查询：SELECT * FROM busi_im_box JOIN base_goods ON busi_im_box.material_code = base_goods.material_code';
PRINT '5. ✅ 应用程序测试：运行所有相关业务模块';
PRINT '6. ✅ 性能测试：检查索引是否仍然有效';
PRINT '';


-- =============================================
-- 完成报告
-- =============================================

PRINT '';
PRINT '===========================================';
PRINT '验证完成报告';
PRINT '===========================================';
PRINT '';

DECLARE @new_fields_count INT;
DECLARE @old_fields_count INT;

SELECT @new_fields_count = COUNT(*)
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('supplier_code', 'supplier_name', 'material_code', 'material_name', 'factory');

SELECT @old_fields_count = COUNT(*)
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('supplierCode', 'supplierName', 'materialCode', 'materialName', 'factory');

PRINT '统计汇总:';
PRINT '- 新增标准字段数：' + CAST(@new_fields_count AS VARCHAR);
PRINT '- 旧字段残留数：' + CAST(@old_fields_count AS VARCHAR);

IF @old_fields_count = 0
BEGIN
    PRINT '';
    PRINT '🎉 恭喜！字段标准化修复完全成功！';
    PRINT '';
    PRINT '下一步:';
    PRINT '1. 更新相关的索引和约束';
    PRINT '2. 更新视图和存储过程定义';
    PRINT '3. 修改应用程序代码';
    PRINT '4. 执行完整的回归测试';
END
ELSE
BEGIN
    PRINT '';
    PRINT '⚠️ 注意：仍有旧字段残留，建议继续执行修复脚本！';
END

PRINT '';
PRINT '报告生成时间：' + CONVERT(VARCHAR, GETDATE(), 120);
PRINT '===========================================';
PRINT '';
GO
