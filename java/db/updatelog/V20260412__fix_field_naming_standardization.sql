-- ============================================================
-- 全栈字段命名标准化 - 数据库迁移脚本
-- ============================================================
-- 执行时间：2026-04-12
-- 描述：将所有不规范字段统一为标准命名规范
-- 
-- 映射规则:
--   warehouse_code → warehouse_code
--   supplier_code/supplier_code → supplier_code
--   supplier_name/supplier_name → supplier_name
--   material_code → material_code
--   material_name → material_name
--   factory → factory
-- ============================================================

-- 开启事务
BEGIN TRANSACTION;

-- 设置错误处理
SET NOCOUNT ON;

DECLARE @error_count INT = 0;
DECLARE @sql NVARCHAR(MAX);
DECLARE @table_name NVARCHAR(255);
DECLARE @old_column_name NVARCHAR(255);
DECLARE @new_column_name NVARCHAR(255);
DECLARE @data_type NVARCHAR(255);
DECLARE @max_length INT;
DECLARE @precision INT;
DECLARE @scale INT;

-- 创建临时表存储需要重命名的字段
IF OBJECT_ID('tempdb..#fields_to_rename') IS NOT NULL
    DROP TABLE #fields_to_rename;

CREATE TABLE #fields_to_rename (
    table_name NVARCHAR(255),
    old_column_name NVARCHAR(255),
    new_column_name NVARCHAR(255),
    data_type NVARCHAR(255),
    max_length INT,
    precision INT,
    scale INT
);

-- 插入需要重命名的字段 (warehouse_code → warehouse_code)
INSERT INTO #fields_to_rename
SELECT 
    t.name AS table_name,
    c.name AS old_column_name,
    'warehouse_code' AS new_column_name,
    ty.name AS data_type,
    c.max_length,
    c.precision,
    c.scale
FROM sys.tables t
INNER JOIN sys.columns c ON t.object_id = c.object_id
INNER JOIN sys.types ty ON c.user_type_id = ty.user_type_id
WHERE c.name = 'warehouse_code'
AND t.type = 'U';

-- 插入需要重命名的字段 (supplier_code → supplier_code)
INSERT INTO #fields_to_rename
SELECT 
    t.name AS table_name,
    c.name AS old_column_name,
    'supplier_code' AS new_column_name,
    ty.name AS data_type,
    c.max_length,
    c.precision,
    c.scale
FROM sys.tables t
INNER JOIN sys.columns c ON t.object_id = c.object_id
INNER JOIN sys.types ty ON c.user_type_id = ty.user_type_id
WHERE c.name = 'supplier_code'
AND t.type = 'U';

-- 插入需要重命名的字段 (supplier_code → supplier_code)
INSERT INTO #fields_to_rename
SELECT 
    t.name AS table_name,
    c.name AS old_column_name,
    'supplier_code' AS new_column_name,
    ty.name AS data_type,
    c.max_length,
    c.precision,
    c.scale
FROM sys.tables t
INNER JOIN sys.columns c ON t.object_id = c.object_id
INNER JOIN sys.types ty ON c.user_type_id = ty.user_type_id
WHERE c.name = 'supplier_code'
AND t.type = 'U';

-- 插入需要重命名的字段 (supplier_name → supplier_name)
INSERT INTO #fields_to_rename
SELECT 
    t.name AS table_name,
    c.name AS old_column_name,
    'supplier_name' AS new_column_name,
    ty.name AS data_type,
    c.max_length,
    c.precision,
    c.scale
FROM sys.tables t
INNER JOIN sys.columns c ON t.object_id = c.object_id
INNER JOIN sys.types ty ON c.user_type_id = ty.user_type_id
WHERE c.name = 'supplier_name'
AND t.type = 'U';

-- 插入需要重命名的字段 (supplier_name → supplier_name)
INSERT INTO #fields_to_rename
SELECT 
    t.name AS table_name,
    c.name AS old_column_name,
    'supplier_name' AS new_column_name,
    ty.name AS data_type,
    c.max_length,
    c.precision,
    c.scale
FROM sys.tables t
INNER JOIN sys.columns c ON t.object_id = c.object_id
INNER JOIN sys.types ty ON c.user_type_id = ty.user_type_id
WHERE c.name = 'supplier_name'
AND t.type = 'U';

-- 插入需要重命名的字段 (material_code → material_code)
INSERT INTO #fields_to_rename
SELECT 
    t.name AS table_name,
    c.name AS old_column_name,
    'material_code' AS new_column_name,
    ty.name AS data_type,
    c.max_length,
    c.precision,
    c.scale
FROM sys.tables t
INNER JOIN sys.columns c ON t.object_id = c.object_id
INNER JOIN sys.types ty ON c.user_type_id = ty.user_type_id
WHERE c.name = 'material_code'
AND t.type = 'U';

-- 插入需要重命名的字段 (material_name → material_name)
INSERT INTO #fields_to_rename
SELECT 
    t.name AS table_name,
    c.name AS old_column_name,
    'material_name' AS new_column_name,
    ty.name AS data_type,
    c.max_length,
    c.precision,
    c.scale
FROM sys.tables t
INNER JOIN sys.columns c ON t.object_id = c.object_id
INNER JOIN sys.types ty ON c.user_type_id = ty.user_type_id
WHERE c.name = 'material_name'
AND t.type = 'U';

-- 插入需要重命名的字段 (factory → factory)
INSERT INTO #fields_to_rename
SELECT 
    t.name AS table_name,
    c.name AS old_column_name,
    'factory' AS new_column_name,
    ty.name AS data_type,
    c.max_length,
    c.precision,
    c.scale
FROM sys.tables t
INNER JOIN sys.columns c ON t.object_id = c.object_id
INNER JOIN sys.types ty ON c.user_type_id = ty.user_type_id
WHERE c.name = 'factory'
AND t.type = 'U';

-- 输出统计信息
PRINT '========================================';
PRINT '字段重命名统计';
PRINT '========================================';
PRINT '';

SELECT 
    old_column_name,
    new_column_name,
    COUNT(*) AS affected_tables
INTO #summary
FROM #fields_to_rename
GROUP BY old_column_name, new_column_name;

SELECT * FROM #summary;
PRINT '';
PRINT '总计影响表数：' + CAST((SELECT COUNT(*) FROM #fields_to_rename) AS VARCHAR);
PRINT '';

-- 开始执行重命名
DECLARE rename_cursor CURSOR FOR
SELECT table_name, old_column_name, new_column_name, data_type, max_length, precision, scale
FROM #fields_to_rename
ORDER BY table_name, old_column_name;

OPEN rename_cursor;
FETCH NEXT FROM rename_cursor INTO @table_name, @old_column_name, @new_column_name, @data_type, @max_length, @precision, @scale;

WHILE @@FETCH_STATUS = 0
BEGIN
    BEGIN TRY
        -- 检查旧字段是否存在
        IF COL_LENGTH(@table_name, @old_column_name) IS NOT NULL
        BEGIN
            -- 检查新字段是否已存在
            IF COL_LENGTH(@table_name, @new_column_name) IS NULL
            BEGIN
                -- 构建重命名 SQL
                SET @sql = 'EXEC sp_rename ''' + @table_name + '.' + @old_column_name + ''', ''' + @new_column_name + ''', ''COLUMN''';
                
                PRINT '重命名：[' + @table_name + '].' + @old_column_name + ' → ' + @new_column_name;
                EXEC sp_executesql @sql;
            END
            ELSE
            BEGIN
                PRINT '跳过：[' + @table_name + '].' + @old_column_name + ' (目标字段 ' + @new_column_name + ' 已存在)';
            END
        END
        ELSE
        BEGIN
            PRINT '跳过：[' + @table_name + '].' + @old_column_name + ' (字段不存在)';
        END
    END TRY
    BEGIN CATCH
        SET @error_count = @error_count + 1;
        PRINT '错误：[' + @table_name + '].' + @old_column_name + ' - ' + ERROR_MESSAGE();
    END CATCH
    
    FETCH NEXT FROM rename_cursor INTO @table_name, @old_column_name, @new_column_name, @data_type, @max_length, @precision, @scale;
END

CLOSE rename_cursor;
DEALLOCATE rename_cursor;

-- 清理临时表
DROP TABLE #fields_to_rename;
DROP TABLE #summary;

-- 错误处理
IF @error_count > 0
BEGIN
    PRINT '';
    PRINT '========================================';
    PRINT '执行完成，但有 ' + CAST(@error_count AS VARCHAR) + ' 个错误';
    PRINT '========================================';
    ROLLBACK TRANSACTION;
    PRINT '已回滚事务';
END
ELSE
BEGIN
    PRINT '';
    PRINT '========================================';
    PRINT '所有字段重命名成功!';
    PRINT '========================================';
    COMMIT TRANSACTION;
    PRINT '已提交事务';
END

GO
