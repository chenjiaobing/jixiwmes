-- =============================================
-- BMS 计费管理模块功能增强 - 数据库扩展脚本
-- 版本：V1.0
-- 日期：2026-03-29
-- 说明：新增成本分摊、预算管理、对账管理、成本归集、毛利分析功能
-- =============================================

-- =============================================
-- 1. 成本分摊规则表
-- =============================================
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[bms_alloc_rule]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[bms_alloc_rule] (
        [rule_id] BIGINT IDENTITY(1,1) NOT NULL,
        [rule_no] NVARCHAR(50) NOT NULL,
        [rule_name] NVARCHAR(200) NOT NULL,
        [alloc_dimension] NVARCHAR(20) NOT NULL,
        [alloc_base] NVARCHAR(50) NOT NULL,
        [cost_type_no] NVARCHAR(50),
        [enable_flag] CHAR(1) DEFAULT 'Y',
        [remark] NVARCHAR(500),
        [create_by] NVARCHAR(64),
        [create_time] DATETIME,
        [update_by] NVARCHAR(64),
        [update_time] DATETIME,
        CONSTRAINT [PK_bms_alloc_rule] PRIMARY KEY CLUSTERED ([rule_id])
    );
    
    -- 创建索引
    CREATE NONCLUSTERED INDEX IX_alloc_rule_enable ON [bms_alloc_rule]([enable_flag]);
    CREATE NONCLUSTERED INDEX IX_alloc_rule_dimension ON [bms_alloc_rule]([alloc_dimension]);
    
    PRINT '✓ 创建成本分摊规则表成功';
END
GO

-- =============================================
-- 2. 成本分摊明细表
-- =============================================
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[bms_allocation]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[bms_allocation] (
        [alloc_id] BIGINT IDENTITY(1,1) NOT NULL,
        [rule_id] BIGINT NOT NULL,
        [alloc_date] DATE NOT NULL,
        [cost_obj_type] NVARCHAR(50),
        [cost_obj_no] NVARCHAR(50),
        [cost_obj_name] NVARCHAR(200),
        [alloc_base_qty] DECIMAL(18,4),
        [alloc_ratio] DECIMAL(5,4),
        [original_amount] DECIMAL(18,2),
        [allocated_amount] DECIMAL(18,2),
        [status] NVARCHAR(20) DEFAULT 'PENDING',
        [warehouse_code] NVARCHAR(50),
        [dept_code] NVARCHAR(50),
        [supplier_code] NVARCHAR(50),
        [material_group] NVARCHAR(50),
        [work_order_no] NVARCHAR(50),
        [create_by] NVARCHAR(64),
        [create_time] DATETIME,
        CONSTRAINT [PK_bms_allocation] PRIMARY KEY CLUSTERED ([alloc_id]),
        CONSTRAINT [FK_bms_allocation_rule] FOREIGN KEY ([rule_id]) REFERENCES [bms_alloc_rule]([rule_id])
    );
    
    -- 创建索引
    CREATE NONCLUSTERED INDEX IX_alloc_date ON [bms_allocation]([alloc_date]);
    CREATE NONCLUSTERED INDEX IX_alloc_rule_id ON [bms_allocation]([rule_id]);
    CREATE NONCLUSTERED INDEX IX_alloc_obj ON [bms_allocation]([cost_obj_type], [cost_obj_no]);
    
    PRINT '✓ 创建成本分摊明细表成功';
END
GO

-- =============================================
-- 3. 预算管理表
-- =============================================
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[bms_budget]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[bms_budget] (
        [budget_id] BIGINT IDENTITY(1,1) NOT NULL,
        [budget_no] NVARCHAR(50) NOT NULL,
        [budget_type] NVARCHAR(20) NOT NULL,
        [budget_year] INT NOT NULL,
        [budget_month] INT,
        [dept_code] NVARCHAR(50),
        [warehouse_code] NVARCHAR(50),
        [project_no] NVARCHAR(50),
        [cost_type_no] NVARCHAR(50),
        [budget_amount] DECIMAL(18,2) NOT NULL,
        [actual_amount] DECIMAL(18,2) DEFAULT 0,
        [variance_amount] DECIMAL(18,2) DEFAULT 0,
        [variance_rate] DECIMAL(5,2) DEFAULT 0,
        [warning_threshold] DECIMAL(5,2) DEFAULT 80.00,
        [control_flag] CHAR(1) DEFAULT 'Y',
        [status] NVARCHAR(20) DEFAULT 'ACTIVE',
        [remark] NVARCHAR(500),
        [create_by] NVARCHAR(64),
        [create_time] DATETIME,
        [update_by] NVARCHAR(64),
        [update_time] DATETIME,
        CONSTRAINT [PK_bms_budget] PRIMARY KEY CLUSTERED ([budget_id])
    );
    
    -- 创建唯一索引
    CREATE UNIQUE NONCLUSTERED INDEX UK_budget_unique 
    ON [bms_budget]([budget_type], [budget_year], [budget_month], [dept_code], [cost_type_no]);
    
    -- 创建其他索引
    CREATE NONCLUSTERED INDEX IX_budget_year_month ON [bms_budget]([budget_year], [budget_month]);
    CREATE NONCLUSTERED INDEX IX_budget_dept ON [bms_budget]([dept_code]);
    
    PRINT '✓ 创建预算管理表成功';
END
GO

-- =============================================
-- 4. 对账管理表
-- =============================================
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[bms_reconciliation]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[bms_reconciliation] (
        [recon_id] BIGINT IDENTITY(1,1) NOT NULL,
        [recon_no] NVARCHAR(50) NOT NULL,
        [recon_date] DATE NOT NULL,
        [recon_type] NVARCHAR(20) NOT NULL,
        [source_system] NVARCHAR(20) NOT NULL,
        [target_system] NVARCHAR(20) NOT NULL,
        [document_no] NVARCHAR(50),
        [wms_qty] DECIMAL(18,4),
        [wms_amount] DECIMAL(18,2),
        [bms_qty] DECIMAL(18,4),
        [bms_amount] DECIMAL(18,2),
        [qty_variance] DECIMAL(18,4),
        [amount_variance] DECIMAL(18,2),
        [recon_status] NVARCHAR(20) DEFAULT 'PENDING',
        [handle_result] NVARCHAR(500),
        [handler] NVARCHAR(64),
        [handle_time] DATETIME,
        [create_time] DATETIME,
        CONSTRAINT [PK_bms_reconciliation] PRIMARY KEY CLUSTERED ([recon_id])
    );
    
    -- 创建索引
    CREATE NONCLUSTERED INDEX IX_recon_date ON [bms_reconciliation]([recon_date]);
    CREATE NONCLUSTERED INDEX IX_recon_document ON [bms_reconciliation]([document_no]);
    CREATE NONCLUSTERED INDEX IX_recon_status ON [bms_reconciliation]([recon_status]);
    
    PRINT '✓ 创建对账管理表成功';
END
GO

-- =============================================
-- 5. 成本归集表
-- =============================================
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[bms_cost_collection]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[bms_cost_collection] (
        [collection_id] BIGINT IDENTITY(1,1) NOT NULL,
        [collection_no] NVARCHAR(50) NOT NULL,
        [collection_date] DATE NOT NULL,
        [cost_obj_type] NVARCHAR(20) NOT NULL,
        [cost_obj_no] NVARCHAR(50) NOT NULL,
        [cost_obj_name] NVARCHAR(200),
        [material_cost] DECIMAL(18,2) DEFAULT 0,
        [labor_cost] DECIMAL(18,2) DEFAULT 0,
        [manufacturing_cost] DECIMAL(18,2) DEFAULT 0,
        [total_cost] DECIMAL(18,2) DEFAULT 0,
        [qty] DECIMAL(18,4),
        [unit_cost] DECIMAL(18,2),
        [warehouse_code] NVARCHAR(50),
        [dept_code] NVARCHAR(50),
        [status] NVARCHAR(20) DEFAULT 'PENDING',
        [remark] NVARCHAR(500),
        [create_by] NVARCHAR(64),
        [create_time] DATETIME,
        [update_time] DATETIME,
        CONSTRAINT [PK_bms_cost_collection] PRIMARY KEY CLUSTERED ([collection_id])
    );
    
    -- 创建索引
    CREATE NONCLUSTERED INDEX IX_collection_obj ON [bms_cost_collection]([cost_obj_type], [cost_obj_no]);
    CREATE NONCLUSTERED INDEX IX_collection_date ON [bms_cost_collection]([collection_date]);
    
    PRINT '✓ 创建成本归集表成功';
END
GO

-- =============================================
-- 6. 毛利分析表
-- =============================================
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[bms_profit_analysis]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[bms_profit_analysis] (
        [profit_id] BIGINT IDENTITY(1,1) NOT NULL,
        [sale_no] NVARCHAR(50) NOT NULL,
        [sale_date] DATE NOT NULL,
        [customer_code] NVARCHAR(50),
        [customer_name] NVARCHAR(200),
        [material_code] NVARCHAR(50),
        [material_name] NVARCHAR(200),
        [sales_qty] DECIMAL(18,4),
        [sales_price] DECIMAL(18,2),
        [sales_revenue] DECIMAL(18,2),
        [cogs_qty] DECIMAL(18,4),
        [cogs_price] DECIMAL(18,2),
        [cogs_amount] DECIMAL(18,2),
        [gross_profit] DECIMAL(18,2),
        [gross_profit_rate] DECIMAL(5,2),
        [warehouse_code] NVARCHAR(50),
        [sales_dept] NVARCHAR(50),
        [profit_month] NVARCHAR(7),
        [remark] NVARCHAR(500),
        [create_time] DATETIME,
        CONSTRAINT [PK_bms_profit_analysis] PRIMARY KEY CLUSTERED ([profit_id])
    );
    
    -- 创建索引
    CREATE NONCLUSTERED INDEX IX_profit_sale_no ON [bms_profit_analysis]([sale_no]);
    CREATE NONCLUSTERED INDEX IX_profit_month ON [bms_profit_analysis]([profit_month]);
    CREATE NONCLUSTERED INDEX IX_profit_goods ON [bms_profit_analysis]([material_code]);
    
    PRINT '✓ 创建毛利分析表成功';
END
GO

-- =============================================
-- 7. 扩展现有表字段
-- =============================================

-- 扩展 bms_cost_detail 添加对账状态
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID(N'[dbo].[bms_cost_detail]') AND name = 'recon_status')
BEGIN
    ALTER TABLE [bms_cost_detail] ADD [recon_status] NVARCHAR(20) DEFAULT 'PENDING';
    ALTER TABLE [bms_cost_detail] ADD [recon_time] DATETIME;
    ALTER TABLE [bms_cost_detail] ADD [variance_handle_result] NVARCHAR(500);
    
    CREATE INDEX IX_bms_cost_detail_recon_status ON [bms_cost_detail]([recon_status]);
    
    PRINT '✓ 扩展 bms_cost_detail 表成功';
END

-- 扩展 bms_cost_rule_h 添加分摊规则
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID(N'[dbo].[bms_cost_rule_h]') AND name = 'is_allocatable')
BEGIN
    ALTER TABLE [bms_cost_rule_h] ADD [alloc_rule_id] BIGINT;
    ALTER TABLE [bms_cost_rule_h] ADD [is_allocatable] CHAR(1) DEFAULT 'N';
    ALTER TABLE [bms_cost_rule_h] ADD [alloc_dimension] NVARCHAR(20);
    
    CREATE INDEX IX_bms_cost_rule_h_alloc ON [bms_cost_rule_h]([is_allocatable]);
    
    PRINT '✓ 扩展 bms_cost_rule_h 表成功';
END
GO

-- =============================================
-- 8. 插入初始化数据
-- =============================================
PRINT '开始插入初始化数据...';

-- 插入成本分摊规则示例数据
IF NOT EXISTS (SELECT 1 FROM [bms_alloc_rule] WHERE rule_no = 'ALLOC_RULE_001')
BEGIN
    INSERT INTO [bms_alloc_rule] (
        [rule_no], [rule_name], [alloc_dimension], [alloc_base], 
        [cost_type_no], [enable_flag], [remark], [create_time]
    ) VALUES (
        'ALLOC_RULE_001', '制造费用按工时分摊', 'DEPT', 'LABOR_HOURS', 
        'MANUFACTURING_COST', 'Y', '生产部门制造费用按实际工时分摊', GETDATE()
    );
    
    INSERT INTO [bms_alloc_rule] (
        [rule_no], [rule_name], [alloc_dimension], [alloc_base], 
        [cost_type_no], [enable_flag], [remark], [create_time]
    ) VALUES (
        'ALLOC_RULE_002', '仓储费用按库存金额分摊', 'WH', 'AMOUNT', 
        'WAREHOUSE_COST', 'Y', '仓库费用按库存金额比例分摊', GETDATE()
    );
    
    PRINT '✓ 插入成本分摊规则示例数据成功';
END

-- 插入预算示例数据
IF NOT EXISTS (SELECT 1 FROM [bms_budget] WHERE budget_no = 'BUDGET_202603_DEPT001')
BEGIN
    INSERT INTO [bms_budget] (
        [budget_no], [budget_type], [budget_year], [budget_month],
        [dept_code], [cost_type_no], [budget_amount], [warning_threshold],
        [control_flag], [status], [create_time]
    ) VALUES (
        'BUDGET_202603_DEPT001', 'DEPT', 2026, 3,
        'DEPT001', 'MANUFACTURING_COST', 500000.00, 80.00,
        'Y', 'ACTIVE', GETDATE()
    );
    
    PRINT '✓ 插入预算示例数据成功';
END

PRINT '=================================================';
PRINT 'BMS 功能增强 - 数据库扩展脚本执行完成！';
PRINT '新增表：6 个';
PRINT '扩展表：2 个';
PRINT '初始化数据：已插入';
PRINT '=================================================';
GO
