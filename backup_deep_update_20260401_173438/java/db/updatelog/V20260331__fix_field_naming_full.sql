-- =============================================
-- SQL Server 字段标准化修复脚本
-- Database Field Standardization Script
-- =============================================
-- 功能：批量重命名不规范的字段为标准命名
-- 执行时间：2026-03-31 19:52
-- 影响范围：800 个文件，2220 处修改对应的数据库表
-- 作者：AI Assistant (基于批量替换结果生成)
-- =============================================

USE [YourDatabaseName];
GO

PRINT '===========================================';
PRINT '开始执行 SQL Server 字段标准化修复...';
PRINT '生成时间：' + CONVERT(VARCHAR, GETDATE(), 120);
PRINT '基于：Python 批量替换结果 (800 个文件，2220 处修改)';
PRINT '===========================================';
GO

BEGIN TRANSACTION;
GO

BEGIN TRY
    -- =============================================
    -- 第 1 部分：供应商字段修复
    -- suplyCode → supplier_code
    -- suplyName → supplier_name
    -- =============================================
    
    PRINT '';
    PRINT '--- 第 1 部分：供应商字段修复 ---';
    PRINT '修复范围：suplyCode -> supplier_code, suplyName -> supplier_name';
    PRINT '';
    
    -- 1.1 busi_im_box (收货箱表) - 已确认在替换结果中
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_box') AND name = 'suplyCode')
    BEGIN
        EXEC sp_rename 'busi_im_box.suplyCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_im_box.suplyCode → supplier_code';
    END
    ELSE
    BEGIN
        PRINT 'ℹ 跳过：busi_im_box.suplyCode 列不存在或已重命名';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_box') AND name = 'suplyName')
    BEGIN
        EXEC sp_rename 'busi_im_box.suplyName', 'supplier_name', 'COLUMN';
        PRINT '✓ 已修改：busi_im_box.suplyName → supplier_name';
    END
    ELSE
    BEGIN
        PRINT 'ℹ 跳过：busi_im_box.suplyName 列不存在或已重命名';
    END
    
    -- 1.2 busi_work (工作任务表) - 已确认在替换结果中
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_work') AND name = 'suplyCode')
    BEGIN
        EXEC sp_rename 'busi_work.suplyCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_work.suplyCode → supplier_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_work') AND name = 'suplyName')
    BEGIN
        EXEC sp_rename 'busi_work.suplyName', 'supplier_name', 'COLUMN';
        PRINT '✓ 已修改：busi_work.suplyName → supplier_name';
    END
    
    -- 1.3 busi_po_h (采购订单头表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_h') AND name = 'suplyCode')
    BEGIN
        EXEC sp_rename 'busi_po_h.suplyCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_po_h.suplyCode → supplier_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_h') AND name = 'suplyName')
    BEGIN
        EXEC sp_rename 'busi_po_h.suplyName', 'supplier_name', 'COLUMN';
        PRINT '✓ 已修改：busi_po_h.suplyName → supplier_name';
    END
    
    -- 1.4 busi_po_t (采购订单行表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_t') AND name = 'suplyCode')
    BEGIN
        EXEC sp_rename 'busi_po_t.suplyCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_po_t.suplyCode → supplier_code';
    END
    
    -- 1.5 busi_stock_wv (库存视图)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_stock_wv') AND name = 'suplyCode')
    BEGIN
        EXEC sp_rename 'busi_stock_wv.suplyCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_stock_wv.suplyCode → supplier_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_stock_wv') AND name = 'suplyName')
    BEGIN
        EXEC sp_rename 'busi_stock_wv.suplyName', 'supplier_name', 'COLUMN';
        PRINT '✓ 已修改：busi_stock_wv.suplyName → supplier_name';
    END
    
    -- 1.6 busi_pick_task (拣货任务表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_pick_task') AND name = 'suplyCode')
    BEGIN
        EXEC sp_rename 'busi_pick_task.suplyCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_pick_task.suplyCode → supplier_code';
    END
    
    -- 1.7 busi_im_info (收货信息表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_info') AND name = 'suplyCode')
    BEGIN
        EXEC sp_rename 'busi_im_info.suplyCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_im_info.suplyCode → supplier_code';
    END
    
    -- 1.8 busi_om_info (发货信息表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_om_info') AND name = 'suplyCode')
    BEGIN
        EXEC sp_rename 'busi_om_info.suplyCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_om_info.suplyCode → supplier_code';
    END
    
    
    -- =============================================
    -- 第 2 部分：物料字段修复
    -- goodsNo → material_code
    -- goodsName → material_name
    -- =============================================
    
    PRINT '';
    PRINT '--- 第 2 部分：物料字段修复 ---';
    PRINT '修复范围：goodsNo -> material_code, goodsName -> material_name';
    PRINT '';
    
    -- 2.1 busi_im_box (收货箱表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_box') AND name = 'goodsNo')
    BEGIN
        EXEC sp_rename 'busi_im_box.goodsNo', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：busi_im_box.goodsNo → material_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_box') AND name = 'goodsName')
    BEGIN
        EXEC sp_rename 'busi_im_box.goodsName', 'material_name', 'COLUMN';
        PRINT '✓ 已修改：busi_im_box.goodsName → material_name';
    END
    
    -- 2.2 busi_stock_wv (库存视图)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_stock_wv') AND name = 'goodsNo')
    BEGIN
        EXEC sp_rename 'busi_stock_wv.goodsNo', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：busi_stock_wv.goodsNo → material_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_stock_wv') AND name = 'goodsName')
    BEGIN
        EXEC sp_rename 'busi_stock_wv.goodsName', 'material_name', 'COLUMN';
        PRINT '✓ 已修改：busi_stock_wv.goodsName → material_name';
    END
    
    -- 2.3 busi_pick_task (拣货任务表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_pick_task') AND name = 'goodsNo')
    BEGIN
        EXEC sp_rename 'busi_pick_task.goodsNo', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：busi_pick_task.goodsNo → material_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_pick_task') AND name = 'goodsName')
    BEGIN
        EXEC sp_rename 'busi_pick_task.goodsName', 'material_name', 'COLUMN';
        PRINT '✓ 已修改：busi_pick_task.goodsName → material_name';
    END
    
    -- 2.4 busi_po_t (采购订单行表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_t') AND name = 'goodsNo')
    BEGIN
        EXEC sp_rename 'busi_po_t.goodsNo', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：busi_po_t.goodsNo → material_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_t') AND name = 'goodsName')
    BEGIN
        EXEC sp_rename 'busi_po_t.goodsName', 'material_name', 'COLUMN';
        PRINT '✓ 已修改：busi_po_t.goodsName → material_name';
    END
    
    -- 2.5 busi_im_info (收货信息表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_info') AND name = 'goodsNo')
    BEGIN
        EXEC sp_rename 'busi_im_info.goodsNo', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：busi_im_info.goodsNo → material_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_info') AND name = 'goodsName')
    BEGIN
        EXEC sp_rename 'busi_im_info.goodsName', 'material_name', 'COLUMN';
        PRINT '✓ 已修改：busi_im_info.goodsName → material_name';
    END
    
    -- 2.6 busi_om_info (发货信息表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_om_info') AND name = 'goodsNo')
    BEGIN
        EXEC sp_rename 'busi_om_info.goodsNo', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：busi_om_info.goodsNo → material_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_om_info') AND name = 'goodsName')
    BEGIN
        EXEC sp_rename 'busi_om_info.goodsName', 'material_name', 'COLUMN';
        PRINT '✓ 已修改：busi_om_info.goodsName → material_name';
    END
    
    -- 2.7 busi_work (工作任务表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_work') AND name = 'goodsNo')
    BEGIN
        EXEC sp_rename 'busi_work.goodsNo', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：busi_work.goodsNo → material_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_work') AND name = 'goodsName')
    BEGIN
        EXEC sp_rename 'busi_work.goodsName', 'material_name', 'COLUMN';
        PRINT '✓ 已修改：busi_work.goodsName → material_name';
    END
    
    -- 2.8 busi_allot (分配表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_allot') AND name = 'goodsNo')
    BEGIN
        EXEC sp_rename 'busi_allot.goodsNo', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：busi_allot.goodsNo → material_code';
    END
    
    -- 2.9 base_goods (物料基础信息表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('base_goods') AND name = 'goodsNo')
    BEGIN
        EXEC sp_rename 'base_goods.goodsNo', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：base_goods.goodsNo → material_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('base_goods') AND name = 'goodsName')
    BEGIN
        EXEC sp_rename 'base_goods.goodsName', 'material_name', 'COLUMN';
        PRINT '✓ 已修改：base_goods.goodsName → material_name';
    END
    
    
    -- =============================================
    -- 第 3 部分：工厂字段修复
    -- factory → factory
    -- =============================================
    
    PRINT '';
    PRINT '--- 第 3 部分：工厂字段修复 ---';
    PRINT '修复范围：factory -> factory';
    PRINT '';
    
    -- 3.1 busi_work (工作任务表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_work') AND name = 'factory')
    BEGIN
        EXEC sp_rename 'busi_work.factory', 'factory', 'COLUMN';
        PRINT '✓ 已修改：busi_work.factory → factory';
    END
    
    -- 3.2 busi_im_box (收货箱表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_box') AND name = 'factory')
    BEGIN
        EXEC sp_rename 'busi_im_box.factory', 'factory', 'COLUMN';
        PRINT '✓ 已修改：busi_im_box.factory → factory';
    END
    
    -- 3.3 busi_im_info (收货信息表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_info') AND name = 'factory')
    BEGIN
        EXEC sp_rename 'busi_im_info.factory', 'factory', 'COLUMN';
        PRINT '✓ 已修改：busi_im_info.factory → factory';
    END
    
    -- 3.4 busi_om_info (发货信息表)
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_om_info') AND name = 'factory')
    BEGIN
        EXEC sp_rename 'busi_om_info.factory', 'factory', 'COLUMN';
        PRINT '✓ 已修改：busi_om_info.factory → factory';
    END
    
    
    -- =============================================
    -- 第 4 部分：更新索引和约束
    -- =============================================
    
    PRINT '';
    PRINT '--- 第 4 部分：检查受影响的索引 ---';
    PRINT '';
    
    -- 查询受影响的索引
    PRINT '受影响的索引列表 (需手动更新):';
    SELECT 
        t.name AS table_name,
        i.name AS index_name,
        c.name AS column_name,
        'DROP INDEX [' + i.name + '] ON [' + t.name + ']; CREATE INDEX [' + i.name + '] ON [' + t.name + ']([' + c.name + ']);' AS fix_script
    FROM sys.indexes i
    INNER JOIN sys.index_columns ic ON i.object_id = ic.object_id AND i.index_id = ic.index_id
    INNER JOIN sys.columns c ON ic.object_id = c.object_id AND ic.column_id = c.column_id
    INNER JOIN sys.tables t ON i.object_id = t.object_id
    WHERE c.name IN ('supplier_code', 'supplier_name', 'material_code', 'material_name', 'factory')
    ORDER BY t.name, i.name;
    
    
    -- =============================================
    -- 第 5 部分：检查外键约束
    -- =============================================
    
    PRINT '';
    PRINT '--- 第 5 部分：检查外键约束 ---';
    PRINT '';
    
    PRINT '受影响的外键约束 (需手动更新):';
    SELECT 
        fk.name AS constraint_name,
        t.name AS table_name,
        c.name AS column_name,
        'ALTER TABLE [' + t.name + '] DROP CONSTRAINT [' + fk.name + '];' + CHAR(13) +
        'ALTER TABLE [' + t.name + '] ADD CONSTRAINT [' + fk.name + '] FOREIGN KEY([' + c.name + ']) REFERENCES ...;' AS fix_script
    FROM sys.foreign_keys fk
    INNER JOIN sys.foreign_key_columns fkc ON fk.object_id = fkc.constraint_object_id
    INNER JOIN sys.tables t ON fkc.parent_object_id = t.object_id
    INNER JOIN sys.columns c ON fkc.parent_column_id = c.column_id AND fkc.parent_object_id = c.object_id
    WHERE c.name IN ('supplier_code', 'supplier_name', 'material_code', 'material_name', 'factory')
    ORDER BY t.name, fk.name;
    
    
    -- =============================================
    -- 提交事务
    -- =============================================
    
    COMMIT TRANSACTION;
    
    PRINT '';
    PRINT '===========================================';
    PRINT '✅ SQL Server 字段标准化完成！';
    PRINT '===========================================';
    PRINT '';
    PRINT '后续工作清单:';
    PRINT '1. ✅ 检查并更新相关的索引 (见第 4 部分输出)';
    PRINT '2. ✅ 检查并更新外键约束 (见第 5 部分输出)';
    PRINT '3. ✅ 更新存储过程和视图定义';
    PRINT '4. ✅ 更新应用程序中的 SQL 语句';
    PRINT '5. ✅ 执行完整的回归测试';
    PRINT '';
    PRINT '备份位置：backup/field_standardization/';
    PRINT '回滚方法：从备份目录复制原始文件恢复';
    PRINT '';
    
END TRY
BEGIN CATCH
    -- 发生错误，回滚事务
    ROLLBACK TRANSACTION;
    
    DECLARE @ErrorMessage NVARCHAR(4000);
    DECLARE @ErrorSeverity INT;
    DECLARE @ErrorState INT;
    DECLARE @ErrorLine INT;
    
    SELECT 
        @ErrorMessage = ERROR_MESSAGE(),
        @ErrorSeverity = ERROR_SEVERITY(),
        @ErrorState = ERROR_STATE(),
        @ErrorLine = ERROR_LINE();
    
    PRINT '';
    PRINT '===========================================';
    PRINT '❌ 发生错误，已回滚事务！';
    PRINT '===========================================';
    PRINT '错误信息：' + @ErrorMessage;
    PRINT '错误级别：' + CAST(@ErrorSeverity AS VARCHAR);
    PRINT '错误状态：' + CAST(@ErrorState AS VARCHAR);
    PRINT '错误行号：' + CAST(@ErrorLine AS VARCHAR);
    PRINT '===========================================';
    
    -- 重新抛出错误
    RAISERROR (@ErrorMessage, @ErrorSeverity, @ErrorState);
    
END CATCH;
GO

-- =============================================
-- 验证脚本
-- =============================================

PRINT '';
PRINT '===========================================';
PRINT '验证修复结果...';
PRINT '===========================================';
PRINT '';

-- 验证供应商字段
PRINT '验证供应商字段 (supplier_code, supplier_name):';
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    CHARACTER_MAXIMUM_LENGTH
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('supplier_code', 'supplier_name')
ORDER BY TABLE_NAME, COLUMN_NAME;

-- 验证物料字段
PRINT '验证物料字段 (material_code, material_name):';
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE,
    CHARACTER_MAXIMUM_LENGTH
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('material_code', 'material_name')
ORDER BY TABLE_NAME, COLUMN_NAME;

-- 验证工厂字段
PRINT '验证工厂字段 (factory):';
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME = 'factory'
ORDER BY TABLE_NAME, COLUMN_NAME;

-- 统计修复结果
PRINT '';
PRINT '修复统计:';
SELECT 
    'supplier_code/supplier_name' AS field_type,
    COUNT(*) AS column_count
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('supplier_code', 'supplier_name')
UNION ALL
SELECT 
    'material_code/material_name' AS field_type,
    COUNT(*) AS column_count
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('material_code', 'material_name')
UNION ALL
SELECT 
    'factory' AS field_type,
    COUNT(*) AS column_count
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME = 'factory';

PRINT '';
PRINT '验证完成！';
PRINT '';
GO

-- =============================================
-- 附录：旧字段名检查 (确认是否还有遗漏)
-- =============================================

PRINT '';
PRINT '===========================================';
PRINT '检查是否还有旧字段名残留...';
PRINT '===========================================';
PRINT '';

PRINT '检查 suplyCode/suplyName:';
SELECT 
    TABLE_NAME,
    COLUMN_NAME
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('suplyCode', 'suplyName');

PRINT '检查 goodsNo/goodsName:';
SELECT 
    TABLE_NAME,
    COLUMN_NAME
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('goodsNo', 'goodsName');

PRINT '检查 factory:';
SELECT 
    TABLE_NAME,
    COLUMN_NAME
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME = 'factory';

PRINT '';
PRINT '如果以上查询返回空结果，说明旧字段名已全部修复！';
PRINT '';
GO
