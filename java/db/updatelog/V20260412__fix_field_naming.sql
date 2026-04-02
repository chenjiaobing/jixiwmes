-- =============================================
-- 数据库字段标准化修复脚本
-- Database Field Standardization Fix Script
-- =============================================
-- 功能：批量重命名不规范的字段为标准命名
-- 支持：事务处理、回滚机制、错误处理
-- 作者：AI Assistant
-- 日期：2026-04-12
-- =============================================

USE [YourDatabaseName];
GO

PRINT '===========================================';
PRINT '开始执行数据库字段标准化修复...';
PRINT '生成时间：' + CONVERT(VARCHAR, GETDATE(), 120);
PRINT '===========================================';
GO

BEGIN TRANSACTION;
GO

BEGIN TRY
    -- =============================================
    -- 第 1 部分：供应商字段修复
    -- =============================================
    
    PRINT '';
    PRINT '--- 第 1 部分：供应商字段修复 ---';
    PRINT '';
    
    -- 1.1 busi_po_h 表
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_h') AND name = 'supplierCode')
    BEGIN
        EXEC sp_rename 'busi_po_h.supplierCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_po_h.supplierCode → supplier_code';
    END
    ELSE
    BEGIN
        PRINT 'ℹ 跳过：busi_po_h.supplierCode 列不存在';
    END
    
    -- 1.2 busi_work 表
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_work') AND name = 'supplierCode')
    BEGIN
        EXEC sp_rename 'busi_work.supplierCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_work.supplierCode → supplier_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_work') AND name = 'supplierName')
    BEGIN
        EXEC sp_rename 'busi_work.supplierName', 'supplier_name', 'COLUMN';
        PRINT '✓ 已修改：busi_work.supplierName → supplier_name';
    END
    
    -- 1.3 busi_im_box 表
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_box') AND name = 'supplierCode')
    BEGIN
        EXEC sp_rename 'busi_im_box.supplierCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_im_box.supplierCode → supplier_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_box') AND name = 'supplierName')
    BEGIN
        EXEC sp_rename 'busi_im_box.supplierName', 'supplier_name', 'COLUMN';
        PRINT '✓ 已修改：busi_im_box.supplierName → supplier_name';
    END
    
    -- 1.4 busi_stock_wv 表
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_stock_wv') AND name = 'supplierCode')
    BEGIN
        EXEC sp_rename 'busi_stock_wv.supplierCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_stock_wv.supplierCode → supplier_code';
    END
    
    -- 1.5 busi_pick_task 表
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_pick_task') AND name = 'supplierCode')
    BEGIN
        EXEC sp_rename 'busi_pick_task.supplierCode', 'supplier_code', 'COLUMN';
        PRINT '✓ 已修改：busi_pick_task.supplierCode → supplier_code';
    END
    
    
    -- =============================================
    -- 第 2 部分：物料字段修复
    -- =============================================
    
    PRINT '';
    PRINT '--- 第 2 部分：物料字段修复 ---';
    PRINT '';
    
    -- 2.1 busi_im_box 表
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_box') AND name = 'materialCode')
    BEGIN
        EXEC sp_rename 'busi_im_box.materialCode', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：busi_im_box.materialCode → material_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_box') AND name = 'materialName')
    BEGIN
        EXEC sp_rename 'busi_im_box.materialName', 'material_name', 'COLUMN';
        PRINT '✓ 已修改：busi_im_box.materialName → material_name';
    END
    
    -- 2.2 busi_stock_wv 表
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_stock_wv') AND name = 'materialCode')
    BEGIN
        EXEC sp_rename 'busi_stock_wv.materialCode', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：busi_stock_wv.materialCode → material_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_stock_wv') AND name = 'materialName')
    BEGIN
        EXEC sp_rename 'busi_stock_wv.materialName', 'material_name', 'COLUMN';
        PRINT '✓ 已修改：busi_stock_wv.materialName → material_name';
    END
    
    -- 2.3 busi_pick_task 表
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_pick_task') AND name = 'materialCode')
    BEGIN
        EXEC sp_rename 'busi_pick_task.materialCode', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：busi_pick_task.materialCode → material_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_pick_task') AND name = 'materialName')
    BEGIN
        EXEC sp_rename 'busi_pick_task.materialName', 'material_name', 'COLUMN';
        PRINT '✓ 已修改：busi_pick_task.materialName → material_name';
    END
    
    -- 2.4 busi_po_t 表
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_t') AND name = 'materialCode')
    BEGIN
        EXEC sp_rename 'busi_po_t.materialCode', 'material_code', 'COLUMN';
        PRINT '✓ 已修改：busi_po_t.materialCode → material_code';
    END
    
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_t') AND name = 'materialName')
    BEGIN
        EXEC sp_rename 'busi_po_t.materialName', 'material_name', 'COLUMN';
        PRINT '✓ 已修改：busi_po_t.materialName → material_name';
    END
    
    
    -- =============================================
    -- 第 3 部分：工厂字段修复
    -- =============================================
    
    PRINT '';
    PRINT '--- 第 3 部分：工厂字段修复 ---';
    PRINT '';
    
    -- 3.1 busi_work 表
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_work') AND name = 'factory')
    BEGIN
        EXEC sp_rename 'busi_work.factory', 'factory', 'COLUMN';
        PRINT '✓ 已修改：busi_work.factory → factory';
    END
    
    -- 3.2 busi_im_box 表
    IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im_box') AND name = 'factory')
    BEGIN
        EXEC sp_rename 'busi_im_box.factory', 'factory', 'COLUMN';
        PRINT '✓ 已修改：busi_im_box.factory → factory';
    END
    
    
    -- =============================================
    -- 第 4 部分：更新相关索引和约束
    -- =============================================
    
    PRINT '';
    PRINT '--- 第 4 部分：更新索引和约束 (需要手动确认) ---';
    PRINT '';
    
    PRINT '⚠️ 注意：以下索引和约束可能需要手动更新:';
    PRINT '  - 检查所有包含旧字段名的索引';
    PRINT '  - 检查所有包含旧字段名的外键约束';
    PRINT '  - 检查所有包含旧字段名的默认值约束';
    PRINT '';
    
    -- 查询受影响的索引
    PRINT '受影响的索引列表:';
    SELECT 
        t.name AS table_name,
        i.name AS index_name,
        c.name AS column_name
    FROM sys.indexes i
    INNER JOIN sys.index_columns ic ON i.object_id = ic.object_id AND i.index_id = ic.index_id
    INNER JOIN sys.columns c ON ic.object_id = c.object_id AND ic.column_id = c.column_id
    INNER JOIN sys.tables t ON i.object_id = t.object_id
    WHERE c.name IN ('supplier_code', 'supplier_name', 'material_code', 'material_name', 'factory')
    ORDER BY t.name, i.name;
    
    
    -- =============================================
    -- 第 5 部分：更新视图和存储过程
    -- =============================================
    
    PRINT '';
    PRINT '--- 第 5 部分：视图和存储过程 (需要手动更新) ---';
    PRINT '';
    
    PRINT '⚠️ 注意：请手动检查并更新以下对象:';
    
    -- 查询依赖的视图
    PRINT '可能受影响的视图:';
    SELECT 
        v.name AS view_name,
        m.definition
    FROM sys.views v
    INNER JOIN sys.sql_modules m ON v.object_id = m.object_id
    WHERE m.definition LIKE '%supplierCode%' 
       OR m.definition LIKE '%supplierName%'
       OR m.definition LIKE '%materialCode%'
       OR m.definition LIKE '%materialName%'
       OR m.definition LIKE '%factory%';
    
    -- 查询依赖的存储过程
    PRINT '可能受影响的存储过程:';
    SELECT 
        p.name AS proc_name,
        m.definition
    FROM sys.procedures p
    INNER JOIN sys.sql_modules m ON p.object_id = m.object_id
    WHERE m.definition LIKE '%supplierCode%' 
       OR m.definition LIKE '%supplierName%'
       OR m.definition LIKE '%materialCode%'
       OR m.definition LIKE '%materialName%'
       OR m.definition LIKE '%factory%';
    
    
    -- =============================================
    -- 提交事务
    -- =============================================
    
    COMMIT TRANSACTION;
    
    PRINT '';
    PRINT '===========================================';
    PRINT '✅ 数据库字段标准化完成！';
    PRINT '===========================================';
    PRINT '';
    PRINT '后续工作:';
    PRINT '1. 检查并更新相关的索引和约束';
    PRINT '2. 检查并更新视图和存储过程';
    PRINT '3. 更新应用程序中的 SQL 语句';
    PRINT '4. 执行完整的回归测试';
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
PRINT '验证供应商字段:';
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('supplier_code', 'supplier_name')
ORDER BY TABLE_NAME, COLUMN_NAME;

-- 验证物料字段
PRINT '验证物料字段:';
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME IN ('material_code', 'material_name')
ORDER BY TABLE_NAME, COLUMN_NAME;

-- 验证工厂字段
PRINT '验证工厂字段:';
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE COLUMN_NAME = 'factory'
ORDER BY TABLE_NAME, COLUMN_NAME;

PRINT '';
PRINT '验证完成！';
PRINT '';
GO
