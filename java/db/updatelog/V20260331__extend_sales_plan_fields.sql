-- 销售计划驱动的生产与供应链联动闭环流程 - 数据模型扩展
-- 执行时间：2026-03-31
-- 说明：扩展现有表结构，支持销售计划、生产排程、采购协同功能

-- ========================================
-- 扩展 busi_stock 表
-- ========================================
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_stock') AND name = 'sales_plan_no')
BEGIN
    ALTER TABLE busi_stock ADD sales_plan_no NVARCHAR(64);
    PRINT '已为 busi_stock 表添加 sales_plan_no 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_stock') AND name = 'schedule_no')
BEGIN
    ALTER TABLE busi_stock ADD schedule_no NVARCHAR(64);
    PRINT '已为 busi_stock 表添加 schedule_no 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_stock') AND name = 'demand_type')
BEGIN
    ALTER TABLE busi_stock ADD demand_type NVARCHAR(32);
    PRINT '已为 busi_stock 表添加 demand_type 字段';
END

-- ========================================
-- 扩展 busi_om 表
-- ========================================
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_om') AND name = 'sales_plan_no')
BEGIN
    ALTER TABLE busi_om ADD sales_plan_no NVARCHAR(64);
    PRINT '已为 busi_om 表添加 sales_plan_no 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_om') AND name = 'trigger_type')
BEGIN
    ALTER TABLE busi_om ADD trigger_type NVARCHAR(32);
    PRINT '已为 busi_om 表添加 trigger_type 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_om') AND name = 'schedule_no')
BEGIN
    ALTER TABLE busi_om ADD schedule_no NVARCHAR(64);
    PRINT '已为 busi_om 表添加 schedule_no 字段';
END

-- ========================================
-- 扩展 busi_im 表
-- ========================================
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im') AND name = 'purchase_req_no')
BEGIN
    ALTER TABLE busi_im ADD purchase_req_no NVARCHAR(64);
    PRINT '已为 busi_im 表添加 purchase_req_no 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im') AND name = 'appointment_no')
BEGIN
    ALTER TABLE busi_im ADD appointment_no NVARCHAR(64);
    PRINT '已为 busi_im 表添加 appointment_no 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_im') AND name = 'sales_plan_no')
BEGIN
    ALTER TABLE busi_im ADD sales_plan_no NVARCHAR(64);
    PRINT '已为 busi_im 表添加 sales_plan_no 字段';
END

-- ========================================
-- 扩展 busi_day_plan 表
-- ========================================
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_day_plan') AND name = 'sales_plan_no')
BEGIN
    ALTER TABLE busi_day_plan ADD sales_plan_no NVARCHAR(64);
    PRINT '已为 busi_day_plan 表添加 sales_plan_no 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_day_plan') AND name = 'schedule_type')
BEGIN
    ALTER TABLE busi_day_plan ADD schedule_type NVARCHAR(32);
    PRINT '已为 busi_day_plan 表添加 schedule_type 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_day_plan') AND name = 'mrp_status')
BEGIN
    ALTER TABLE busi_day_plan ADD mrp_status INT DEFAULT 0;
    PRINT '已为 busi_day_plan 表添加 mrp_status 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_day_plan') AND name = 'shortage_flag')
BEGIN
    ALTER TABLE busi_day_plan ADD shortage_flag INT DEFAULT 0;
    PRINT '已为 busi_day_plan 表添加 shortage_flag 字段';
END

-- ========================================
-- 扩展 busi_work 表
-- ========================================
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_work') AND name = 'sales_plan_no')
BEGIN
    ALTER TABLE busi_work ADD sales_plan_no NVARCHAR(64);
    PRINT '已为 busi_work 表添加 sales_plan_no 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_work') AND name = 'schedule_no')
BEGIN
    ALTER TABLE busi_work ADD schedule_no NVARCHAR(64);
    PRINT '已为 busi_work 表添加 schedule_no 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_work') AND name = 'bom_id')
BEGIN
    ALTER TABLE busi_work ADD bom_id BIGINT;
    PRINT '已为 busi_work 表添加 bom_id 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_work') AND name = 'trigger_type')
BEGIN
    ALTER TABLE busi_work ADD trigger_type NVARCHAR(32);
    PRINT '已为 busi_work 表添加 trigger_type 字段';
END

-- ========================================
-- 扩展 busi_po_h 表
-- ========================================
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_h') AND name = 'purchase_req_no')
BEGIN
    ALTER TABLE busi_po_h ADD purchase_req_no NVARCHAR(64);
    PRINT '已为 busi_po_h 表添加 purchase_req_no 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_h') AND name = 'sales_plan_no')
BEGIN
    ALTER TABLE busi_po_h ADD sales_plan_no NVARCHAR(64);
    PRINT '已为 busi_po_h 表添加 sales_plan_no 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_h') AND name = 'urgent_flag')
BEGIN
    ALTER TABLE busi_po_h ADD urgent_flag INT DEFAULT 0;
    PRINT '已为 busi_po_h 表添加 urgent_flag 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_h') AND name = 'po_type')
BEGIN
    ALTER TABLE busi_po_h ADD po_type NVARCHAR(32);
    PRINT '已为 busi_po_h 表添加 po_type 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_h') AND name = 'audit_remark')
BEGIN
    ALTER TABLE busi_po_h ADD audit_remark NVARCHAR(500);
    PRINT '已为 busi_po_h 表添加 audit_remark 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('busi_po_h') AND name = 'audit_time')
BEGIN
    ALTER TABLE busi_po_h ADD audit_time DATETIME;
    PRINT '已为 busi_po_h 表添加 audit_time 字段';
END

-- ========================================
-- 扩展 base_bom 表 (MES 模块)
-- ========================================
IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('base_bom') AND name = 'material_level')
BEGIN
    ALTER TABLE base_bom ADD material_level INT;
    PRINT '已为 base_bom 表添加 material_level 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('base_bom') AND name = 'lead_time')
BEGIN
    ALTER TABLE base_bom ADD lead_time INT;
    PRINT '已为 base_bom 表添加 lead_time 字段';
END

IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id = OBJECT_ID('base_bom') AND name = 'safety_stock')
BEGIN
    ALTER TABLE base_bom ADD safety_stock DECIMAL(18,4);
    PRINT '已为 base_bom 表添加 safety_stock 字段';
END

-- ========================================
-- 创建销售计划关联表 (可选)
-- ========================================
IF NOT EXISTS (SELECT 1 FROM sys.objects WHERE object_id = OBJECT_ID('busi_sales_plan_link') AND type = 'U')
BEGIN
    CREATE TABLE busi_sales_plan_link (
        id NVARCHAR(64) PRIMARY KEY,
        sales_plan_no NVARCHAR(64),
        link_type NVARCHAR(32),
        link_no NVARCHAR(64),
        link_id NVARCHAR(64),
        status NVARCHAR(8),
        create_time DATETIME DEFAULT GETDATE()
    );
    
    CREATE INDEX idx_sales_plan ON busi_sales_plan_link(sales_plan_no);
    CREATE INDEX idx_link ON busi_sales_plan_link(link_type, link_no);
    
    PRINT '已创建 busi_sales_plan_link 表';
END

PRINT '========================================';
PRINT '数据库扩展脚本执行完成！';
PRINT '========================================';
