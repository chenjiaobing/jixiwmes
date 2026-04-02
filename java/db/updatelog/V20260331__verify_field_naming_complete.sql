-- =============================================
-- SQL Server 字段标准化验证脚本
-- Database Field Standardization Verification Script
-- =============================================
-- 功能：检查数据库中是否存在旧字段名
-- 用途：在程序运行前验证数据库字段与代码的一致性
-- 配套脚本：V20260331__fix_field_naming_full.sql
-- 执行时间：2026-03-31 20:30
-- =============================================

USE [YourDatabaseName];
GO

PRINT '===========================================';
PRINT 'SQL Server 字段标准化验证脚本';
PRINT '生成时间：' + CONVERT(VARCHAR, GETDATE(), 120);
PRINT '配套脚本：V20260331__fix_field_naming_full.sql';
PRINT '===========================================';
PRINT '';

-- =============================================
-- 第 1 部分：统计概览
-- =============================================

PRINT '';
PRINT '--- 第 1 部分：统计概览 ---';
PRINT '';

-- 统计旧字段名的总体分布
PRINT '【旧字段名统计】';
SELECT 
    'supplierCode' AS old_field_name,
    COUNT(*) AS occurrence_count
FROM sys.columns 
WHERE name = 'supplierCode'
UNION ALL
SELECT 
    'supplierName' AS old_field_name,
    COUNT(*) AS occurrence_count
FROM sys.columns 
WHERE name = 'supplierName'
UNION ALL
SELECT 
    'materialCode' AS old_field_name,
    COUNT(*) AS occurrence_count
FROM sys.columns 
WHERE name = 'materialCode'
UNION ALL
SELECT 
    'materialName' AS old_field_name,
    COUNT(*) AS occurrence_count
FROM sys.columns 
WHERE name = 'materialName'
UNION ALL
SELECT 
    'factory' AS old_field_name,
    COUNT(*) AS occurrence_count
FROM sys.columns 
WHERE name = 'factory'
ORDER BY occurrence_count DESC;

PRINT '';
PRINT '【新字段名统计】';
SELECT 
    'supplier_code' AS new_field_name,
    COUNT(*) AS occurrence_count
FROM sys.columns 
WHERE name = 'supplier_code'
UNION ALL
SELECT 
    'supplier_name' AS new_field_name,
    COUNT(*) AS occurrence_count
FROM sys.columns 
WHERE name = 'supplier_name'
UNION ALL
SELECT 
    'material_code' AS new_field_name,
    COUNT(*) AS occurrence_count
FROM sys.columns 
WHERE name = 'material_code'
UNION ALL
SELECT 
    'material_name' AS new_field_name,
    COUNT(*) AS occurrence_count
FROM sys.columns 
WHERE name = 'material_name'
UNION ALL
SELECT 
    'factory' AS new_field_name,
    COUNT(*) AS occurrence_count
FROM sys.columns 
WHERE name = 'factory'
ORDER BY occurrence_count DESC;


-- =============================================
-- 第 2 部分：供应商字段详细检查
-- =============================================

PRINT '';
PRINT '--- 第 2 部分：供应商字段详细检查 ---';
PRINT '';

-- 2.1 检查 supplierCode (应改为 supplier_code)
PRINT '【检查 supplierCode - 应改为 supplier_code】';
SELECT 
    t.name AS table_name,
    c.name AS column_name,
    TYPE_NAME(c.user_type_id) AS data_type,
    c.max_length,
    c.is_nullable,
    'EXEC sp_rename ''' + t.name + '.' + c.name + ''', ''supplier_code'', ''COLUMN'';' AS fix_script
FROM sys.columns c
INNER JOIN sys.tables t ON c.object_id = t.object_id
WHERE c.name = 'supplierCode'
ORDER BY t.name;

-- 2.2 检查 supplierName (应改为 supplier_name)
PRINT '';
PRINT '【检查 supplierName - 应改为 supplier_name】';
SELECT 
    t.name AS table_name,
    c.name AS column_name,
    TYPE_NAME(c.user_type_id) AS data_type,
    c.max_length,
    c.is_nullable,
    'EXEC sp_rename ''' + t.name + '.' + c.name + ''', ''supplier_name'', ''COLUMN'';' AS fix_script
FROM sys.columns c
INNER JOIN sys.tables t ON c.object_id = t.object_id
WHERE c.name = 'supplierName'
ORDER BY t.name;


-- =============================================
-- 第 3 部分：物料字段详细检查
-- =============================================

PRINT '';
PRINT '--- 第 3 部分：物料字段详细检查 ---';
PRINT '';

-- 3.1 检查 materialCode (应改为 material_code)
PRINT '【检查 materialCode - 应改为 material_code】';
SELECT 
    t.name AS table_name,
    c.name AS column_name,
    TYPE_NAME(c.user_type_id) AS data_type,
    c.max_length,
    c.is_nullable,
    'EXEC sp_rename ''' + t.name + '.' + c.name + ''', ''material_code'', ''COLUMN'';' AS fix_script
FROM sys.columns c
INNER JOIN sys.tables t ON c.object_id = t.object_id
WHERE c.name = 'materialCode'
ORDER BY t.name;

-- 3.2 检查 materialName (应改为 material_name)
PRINT '';
PRINT '【检查 materialName - 应改为 material_name】';
SELECT 
    t.name AS table_name,
    c.name AS column_name,
    TYPE_NAME(c.user_type_id) AS data_type,
    c.max_length,
    c.is_nullable,
    'EXEC sp_rename ''' + t.name + '.' + c.name + ''', ''material_name'', ''COLUMN'';' AS fix_script
FROM sys.columns c
INNER JOIN sys.tables t ON c.object_id = t.object_id
WHERE c.name = 'materialName'
ORDER BY t.name;


-- =============================================
-- 第 4 部分：工厂字段详细检查
-- =============================================

PRINT '';
PRINT '--- 第 4 部分：工厂字段详细检查 ---';
PRINT '';

-- 4.1 检查 factory (应改为 factory)
PRINT '【检查 factory - 应改为 factory】';
SELECT 
    t.name AS table_name,
    c.name AS column_name,
    TYPE_NAME(c.user_type_id) AS data_type,
    c.max_length,
    c.is_nullable,
    'EXEC sp_rename ''' + t.name + '.' + c.name + ''', ''factory'', ''COLUMN'';' AS fix_script
FROM sys.columns c
INNER JOIN sys.tables t ON c.object_id = t.object_id
WHERE c.name = 'factory'
ORDER BY t.name;


-- =============================================
-- 第 5 部分：仓库字段检查
-- =============================================

PRINT '';
PRINT '--- 第 5 部分：仓库字段检查 ---';
PRINT '';

-- 5.1 检查 warehouse_code/warehouseCode (应改为 warehouse_code)
PRINT '【检查 warehouse_code - 应改为 warehouse_code】';
SELECT 
    t.name AS table_name,
    c.name AS column_name,
    TYPE_NAME(c.user_type_id) AS data_type,
    c.max_length,
    c.is_nullable,
    'EXEC sp_rename ''' + t.name + '.' + c.name + ''', ''warehouse_code'', ''COLUMN'';' AS fix_script
FROM sys.columns c
INNER JOIN sys.tables t ON c.object_id = t.object_id
WHERE c.name IN ('warehouse_code')
ORDER BY t.name;


-- =============================================
-- 第 6 部分：按表分组统计
-- =============================================

PRINT '';
PRINT '--- 第 6 部分：按表分组统计 ---';
PRINT '';

PRINT '【包含旧字段名的表统计】';
SELECT 
    t.name AS table_name,
    COUNT(*) AS old_field_count,
    STRING_AGG(c.name, ', ') WITHIN GROUP (ORDER BY c.name) AS old_field_names
FROM sys.columns c
INNER JOIN sys.tables t ON c.object_id = t.object_id
WHERE c.name IN ('supplierCode', 'supplierName', 'materialCode', 'materialName', 'factory', 'warehouse_code')
GROUP BY t.name
ORDER BY old_field_count DESC, t.name;


-- =============================================
-- 第 7 部分：字段映射关系检查
-- =============================================

PRINT '';
PRINT '--- 第 7 部分：字段映射关系检查 ---';
PRINT '';

PRINT '【新旧字段对照表】';
SELECT 
    '供应商编码' AS field_category,
    'supplierCode' AS old_name,
    'supplier_code' AS new_name,
    (SELECT COUNT(*) FROM sys.columns WHERE name = 'supplierCode') AS old_exists,
    (SELECT COUNT(*) FROM sys.columns WHERE name = 'supplier_code') AS new_exists
UNION ALL
SELECT 
    '供应商名称' AS field_category,
    'supplierName' AS old_name,
    'supplier_name' AS new_name,
    (SELECT COUNT(*) FROM sys.columns WHERE name = 'supplierName') AS old_exists,
    (SELECT COUNT(*) FROM sys.columns WHERE name = 'supplier_name') AS new_exists
UNION ALL
SELECT 
    '物料编码' AS field_category,
    'materialCode' AS old_name,
    'material_code' AS new_name,
    (SELECT COUNT(*) FROM sys.columns WHERE name = 'materialCode') AS old_exists,
    (SELECT COUNT(*) FROM sys.columns WHERE name = 'material_code') AS new_exists
UNION ALL
SELECT 
    '物料名称' AS field_category,
    'materialName' AS old_name,
    'material_name' AS new_name,
    (SELECT COUNT(*) FROM sys.columns WHERE name = 'materialName') AS old_exists,
    (SELECT COUNT(*) FROM sys.columns WHERE name = 'material_name') AS new_exists
UNION ALL
SELECT 
    '工厂' AS field_category,
    'factory' AS old_name,
    'factory' AS new_name,
    (SELECT COUNT(*) FROM sys.columns WHERE name = 'factory') AS old_exists,
    (SELECT COUNT(*) FROM sys.columns WHERE name = 'factory') AS new_exists
UNION ALL
SELECT 
    '仓库编号' AS field_category,
    'warehouse_code' AS old_name,
    'warehouse_code' AS new_name,
    (SELECT COUNT(*) FROM sys.columns WHERE name = 'warehouse_code') AS old_exists,
    (SELECT COUNT(*) FROM sys.columns WHERE name = 'warehouse_code') AS new_exists;


-- =============================================
-- 第 8 部分：兼容性警告
-- =============================================

PRINT '';
PRINT '--- 第 8 部分：兼容性警告 ---';
PRINT '';

PRINT '【同时存在新旧字段的表 (可能导致冲突)】';
SELECT 
    t.name AS table_name,
    old_cols.old_field_names,
    new_cols.new_field_names,
    '⚠️ 警告：该表同时存在新旧字段，可能导致数据不一致!' AS warning
FROM sys.tables t
INNER JOIN (
    SELECT 
        object_id,
        STRING_AGG(name, ', ') WITHIN GROUP (ORDER BY name) AS old_field_names
    FROM sys.columns
    WHERE name IN ('supplierCode', 'supplierName', 'materialCode', 'materialName', 'factory', 'warehouse_code')
    GROUP BY object_id
) old_cols ON t.object_id = old_cols.object_id
INNER JOIN (
    SELECT 
        object_id,
        STRING_AGG(name, ', ') WITHIN GROUP (ORDER BY name) AS new_field_names
    FROM sys.columns
    WHERE name IN ('supplier_code', 'supplier_name', 'material_code', 'material_name', 'factory', 'warehouse_code')
    GROUP BY object_id
) new_cols ON t.object_id = new_cols.object_id
ORDER BY t.name;


-- =============================================
-- 第 9 部分：验证总结
-- =============================================

PRINT '';
PRINT '===========================================';
PRINT '验证总结';
PRINT '===========================================';
PRINT '';

DECLARE @total_old_fields INT;
DECLARE @total_new_fields INT;
DECLARE @tables_with_old_fields INT;
DECLARE @tables_with_new_fields INT;

-- 统计旧字段总数
SELECT @total_old_fields = COUNT(*)
FROM sys.columns 
WHERE name IN ('supplierCode', 'supplierName', 'materialCode', 'materialName', 'factory', 'warehouse_code');

-- 统计新字段总数
SELECT @total_new_fields = COUNT(*)
FROM sys.columns 
WHERE name IN ('supplier_code', 'supplier_name', 'material_code', 'material_name', 'factory', 'warehouse_code');

-- 统计包含旧字段的表数
SELECT @tables_with_old_fields = COUNT(DISTINCT object_id)
FROM sys.columns 
WHERE name IN ('supplierCode', 'supplierName', 'materialCode', 'materialName', 'factory', 'warehouse_code');

-- 统计包含新字段的表数
SELECT @tables_with_new_fields = COUNT(DISTINCT object_id)
FROM sys.columns 
WHERE name IN ('supplier_code', 'supplier_name', 'material_code', 'material_name', 'factory', 'warehouse_code');

PRINT '统计结果:';
PRINT '- 旧字段总数：' + CAST(@total_old_fields AS VARCHAR);
PRINT '- 新字段总数：' + CAST(@total_new_fields AS VARCHAR);
PRINT '- 包含旧字段的表数：' + CAST(@tables_with_old_fields AS VARCHAR);
PRINT '- 包含新字段的表数：' + CAST(@tables_with_new_fields AS VARCHAR);
PRINT '';

IF @total_old_fields > 0
BEGIN
    PRINT '⚠️ 警告：发现 ' + CAST(@total_old_fields AS VARCHAR) + ' 个旧字段名!';
    PRINT '建议：执行 V20260331__fix_field_naming_full.sql 进行修复';
END
ELSE
BEGIN
    PRINT '✅ 通过：未发现旧字段名，数据库字段已完全标准化!';
END

IF @tables_with_old_fields > 0 AND @tables_with_new_fields > 0
BEGIN
    PRINT '⚠️ 警告：发现 ' + CAST(@tables_with_old_fields AS VARCHAR) + ' 个表同时存在新旧字段!';
    PRINT '建议：检查这些表的数据一致性，避免重复字段导致的问题';
END

PRINT '';
PRINT '===========================================';
PRINT '验证完成';
PRINT '===========================================';
PRINT '';
PRINT '下一步行动:';
PRINT '1. 如果发现旧字段名，请执行 V20260331__fix_field_naming_full.sql';
PRINT '2. 如果同时存在新旧字段，请检查数据一致性';
PRINT '3. 执行完成后，重新运行此验证脚本确认';
PRINT '4. 验证通过后，启动应用程序进行测试';
PRINT '';
GO
