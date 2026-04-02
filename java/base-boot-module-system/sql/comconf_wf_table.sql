-- =============================================
-- 操作指引配置表建表脚本
-- 数据库类型：SQL Server
-- 创建日期：2026-03-31
-- 说明：用于存储各业务模块的操作指引配置
-- =============================================

USE [rbwms]
GO

-- 检查表是否已存在，不存在则创建
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[comconf_wf]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[comconf_wf](
        [id] [nvarchar](32) NOT NULL,
        [create_by] [nvarchar](32) NULL,
        [create_time] [datetime2](0) NULL,
        [update_by] [nvarchar](32) NULL,
        [update_time] [datetime2](0) NULL,
        [sys_org_code] [nvarchar](32) NULL,
        [tenant_id] [nvarchar](32) NULL,
        [is_del] [nvarchar](2) NULL,
        [module_code] [nvarchar](100) NULL,
        [module_name] [nvarchar](200) NULL,
        [wf_url] [nvarchar](500) NULL,
        [remark] [nvarchar](500) NULL,
        [role] [nvarchar](100) NULL,
        [type] [nvarchar](50) NULL,
        CONSTRAINT [PK_comconf_wf] PRIMARY KEY CLUSTERED ([id] ASC)
    ) ON [PRIMARY]
    
    PRINT '创建表 comconf_wf 成功'
END
ELSE
BEGIN
    PRINT '表 comconf_wf 已存在，跳过创建'
END
GO

-- 添加扩展属性说明
EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'主键 ID',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'id'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'创建人',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'create_by'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'创建时间',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'create_time'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'更新人',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'update_by'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'更新时间',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'update_time'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'所属部门',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'sys_org_code'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'租户',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'tenant_id'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'是否删除 (0-未删除，1-已删除)',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'is_del'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'模块编号（如：INBOUND, OUTBOUND, BMS_ALLOCATION）',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'module_code'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'模块名称',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'module_name'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'操作指引图片地址或步骤说明 JSON',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'wf_url'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'备注说明',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'remark'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'适用角色（可选，用于区分不同角色的指引）',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'role'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'类型（可选，用于进一步分类）',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf',
    @level2type = N'COLUMN', @level2column = N'type'
GO

EXEC sp_addextendedproperty 
    @name = N'MS_Description',
    @value = N'操作指引配置表',
    @level0type = N'SCHEMA', @level0object = N'dbo',
    @level1type = N'TABLE',  @level1object = N'comconf_wf'
GO

-- 创建索引以提高查询性能
IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'IX_comconf_wf_module_code')
BEGIN
    CREATE NONCLUSTERED INDEX IX_comconf_wf_module_code 
    ON [dbo].[comconf_wf]([module_code])
    INCLUDE ([module_name], [wf_url], [remark], [role], [type])
    PRINT '创建索引 IX_comconf_wf_module_code 成功'
END
GO

IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'IX_comconf_wf_is_del')
BEGIN
    CREATE NONCLUSTERED INDEX IX_comconf_wf_is_del 
    ON [dbo].[comconf_wf]([is_del])
    PRINT '创建索引 IX_comconf_wf_is_del 成功'
END
GO

PRINT '========================================='
PRINT '操作指引配置表创建完成！'
PRINT '========================================='
GO

-- =============================================
-- 预置数据示例
-- =============================================
PRINT '开始插入预置数据...'
GO

-- BMS 模块预置数据
IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'BMS_ALLOCATION')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'BMS_ALLOCATION', '成本分摊管理', '',
        '成本分摊是将总费用按照一定规则分配到不同的成本对象。分配基数包括工时、机器工时、数量、金额等维度。',
        '', 'BMS'
    )
    PRINT '插入 BMS_ALLOCATION 配置成功'
END

IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'BMS_BUDGET')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'BMS_BUDGET', '预算控制管理', '',
        '预算管理用于控制和监控各部门的费用支出情况。执行率 = 实际金额 / 预算金额 × 100%，建议控制在 80% 以内。',
        '', 'BMS'
    )
    PRINT '插入 BMS_BUDGET 配置成功'
END

IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'BMS_RECONCILIATION')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'BMS_RECONCILIATION', '对账管理', '',
        '对账管理用于自动发现和处理 WMS 与 BMS 两个系统间的数据差异。差异金额超过 0.01 元将标记为"有差异"状态。',
        '', 'BMS'
    )
    PRINT '插入 BMS_RECONCILIATION 配置成功'
END

IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'BMS_PROFIT')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'BMS_PROFIT', '毛利分析', '',
        '毛利分析用于评估各客户或产品的盈利能力。毛利率 = (销售收入 - 销售成本) / 销售收入 × 100%。',
        '', 'BMS'
    )
    PRINT '插入 BMS_PROFIT 配置成功'
END

-- WMS 模块预置数据
IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'INBOUND')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'INBOUND', '入库管理', '',
        '入库管理用于管理物料的入库流程，包括入库计划、验收、上架等环节。所有入库操作都需要经过验收环节。',
        '', 'WMS'
    )
    PRINT '插入 INBOUND 配置成功'
END

IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'OUTBOUND')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'OUTBOUND', '出库管理', '',
        '出库管理用于管理物料的出库流程，包括出库申请、拣货、复核、发货等环节。请确保出库单审核通过后再进行拣货。',
        '', 'WMS'
    )
    PRINT '插入 OUTBOUND 配置成功'
END

IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'INVENTORY')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'INVENTORY', '库存管理', '',
        '库存管理用于管理仓库的库存数量、货位、盘点等业务。定期进行盘点以确保账实相符。',
        '', 'WMS'
    )
    PRINT '插入 INVENTORY 配置成功'
END

IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'BASE')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'BASE', '基础数据管理', '',
        '基础数据管理用于维护物料、供应商、仓库、货位等基础信息。确保数据的准确性和完整性。',
        '', 'WMS'
    )
    PRINT '插入 BASE 配置成功'
END

-- WMS 入库管理预置数据
IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'INBOUND_IM')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'INBOUND_IM', '入库管理', '',
        '入库管理用于管理物料的入库流程，包括入库计划、验收、上架等环节。所有入库操作都需要经过验收环节，确保物料质量符合要求。',
        '', 'WMS'
    )
    PRINT '插入 INBOUND_IM 配置成功'
END

-- WMS 出库管理预置数据
IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'OUTBOUND_OM')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'OUTBOUND_OM', '出库管理', '',
        '出库管理用于管理物料的出库流程，包括出库申请、拣货、复核、发货等环节。请确保出库单审核通过后再进行拣货，避免错发漏发。',
        '', 'WMS'
    )
    PRINT '插入 OUTBOUND_OM 配置成功'
END

-- WMS 库存管理预置数据
IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'INVENTORY_STOCK')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'INVENTORY_STOCK', '库存管理', '',
        '库存管理用于管理仓库的库存数量、货位、盘点等业务。定期进行盘点以确保账实相符，及时发现和处理库存差异。',
        '', 'WMS'
    )
    PRINT '插入 INVENTORY_STOCK 配置成功'
END

-- MES 物料定义预置数据
IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'MES_ITEM')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'MES_ITEM', '物料定义管理', '',
        '物料定义用于管理企业生产所需的各类物料基础信息。请确保物料编码、名称、规格型号等信息准确完整，这是生产计划的基础数据。',
        '', 'MES'
    )
    PRINT '插入 MES_ITEM 配置成功'
END

-- MES BOM 管理预置数据
IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'MES_BOM')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'MES_BOM', 'BOM 管理', '',
        'BOM（物料清单）是产品组成的结构化描述，包含所有子件物料及其用量。请确保 BOM 结构准确，用量正确，这是 MRP 运算和生产领料的依据。',
        '', 'MES'
    )
    PRINT '插入 MES_BOM 配置成功'
END

-- MES APS 排程预置数据
IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'MES_APS')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'MES_APS', 'APS 排程', '',
        'APS（高级计划与排程）用于优化生产计划，平衡产能和订单需求。排程前请确保工单、工艺路线、工作中心等基础数据准确。排程结果可通过甘特图查看和调整。',
        '', 'MES'
    )
    PRINT '插入 MES_APS 配置成功'
END

-- =============================================
-- Phase 1: WMS busi 模块核心任务管理预置数据
-- =============================================

-- WMS_TASK_IM_HIS 入库任务历史
IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'WMS_TASK_IM_HIS')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'WMS_TASK_IM_HIS', '入库任务历史', '',
        '入库任务历史用于查询和追溯已完成的入库任务记录。支持按任务单号、物料、供应商、操作时间等条件筛选，可查看任务的完整执行过程。',
        '', 'WMS'
    )
    PRINT '插入 WMS_TASK_IM_HIS 配置成功'
END

-- WMS_TASK_IM_1 入库任务 1
IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'WMS_TASK_IM_1')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'WMS_TASK_IM_1', '入库任务 1', '',
        '入库任务变体版本，用于特殊的入库任务管理场景。功能与标准入库任务类似，但针对特定业务场景进行了优化。',
        '', 'WMS'
    )
    PRINT '插入 WMS_TASK_IM_1 配置成功'
END

-- WMS_ALL_TASK_IM 所有入库任务
IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'WMS_ALL_TASK_IM')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'WMS_ALL_TASK_IM', '所有入库任务', '',
        '汇总查看所有入库相关任务，包括当前任务和歷史任务。支持综合查询和统计分析，帮助管理人员全面掌握入库业务情况。',
        '', 'WMS'
    )
    PRINT '插入 WMS_ALL_TASK_IM 配置成功'
END

-- WMS_ALL_TASK_IM_HIS 所有入库任务历史
IF NOT EXISTS (SELECT 1 FROM [dbo].[comconf_wf] WHERE module_code = 'WMS_ALL_TASK_IM_HIS')
BEGIN
    INSERT INTO [dbo].[comconf_wf] (
        [id], [create_by], [create_time], [is_del],
        [module_code], [module_name], [wf_url], [remark], [role], [type]
    ) VALUES (
        NEWID(), 'admin', GETDATE(), '0',
        'WMS_ALL_TASK_IM_HIS', '所有入库任务历史', '',
        '归档查看所有历史入库任务数据，用于长期数据追溯和趋势分析。支持按时间段、仓库、物料等多维度统计。',
        '', 'WMS'
    )
    PRINT '插入 WMS_ALL_TASK_IM_HIS 配置成功'
END

PRINT 'Phase 1 预置数据插入完成！'

PRINT '预置数据插入完成！'
PRINT '========================================='
PRINT '请使用以下 SQL 验证数据:'
PRINT 'SELECT module_code, module_name, remark FROM [dbo].[comconf_wf] WHERE is_del = ''0'''
PRINT '========================================='
GO
