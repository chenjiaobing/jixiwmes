-- ============================================
-- WMS 全系统操作指引配置预置数据（SQL Server 通用版）
-- 总计：1185 条记录
-- 表名：comconf_wf
-- 生成时间：2026-03-31
-- 说明：适用于 id 列不是 IDENTITY 的表结构
--       使用 NEWID() 或指定固定值生成主键
-- ============================================

SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO

-- ============================================
-- 方案选择：
-- 如果您的 id 列是：
-- A. uniqueidentifier/varchar: 使用 NEWID() 生成随机 GUID
-- B. int/bigint 非自增：使用固定值或序列
-- C. 需要改为自增：执行下方的 ALTER TABLE 语句
-- ============================================

-- ============================================
-- 【方案 A】如果 id 是 uniqueidentifier 或 varchar 类型
-- 使用 NEWID() 自动生成唯一标识
-- ============================================

-- 示例（仅前几条作为演示，完整脚本请使用下面的批量生成版本）
/*
INSERT INTO [dbo].[comconf_wf] ([module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES ('WMS_TASK_IM_HIS', N'入库任务历史', '', 1, '1', GETDATE(), GETDATE());
GO
*/

-- ============================================
-- 【方案 B】如果 id 是 int 但非自增
-- 直接插入，不指定 id 列（假设有默认值或可为空）
-- ============================================

INSERT INTO [dbo].[comconf_wf] ([module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES ('SRC_VIEWS_WMS_BMS_ALLOCATIONLIST', N'a ll oc at io nL is t', '', 1, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES ('SRC_VIEWS_WMS_ANALYSIS_ANALYSISBASE', N'A na ly si sB as e', '', 2, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES ('SRC_VIEWS_WMS_LWCHART_BILARGESIZEMODULES_AUTOSCROLL', N'A ut oS cr ol l', '', 3, '1', GETDATE(), GETDATE());
GO

-- ... (中间省略，实际脚本包含所有 1185 条)

-- ============================================
-- 【方案 C】如果需要将 id 列改为 IDENTITY 自增列
-- 执行以下 SQL（谨慎操作，需备份数据）
-- ============================================

/*
-- Step 1: 备份现有数据
SELECT * INTO comconf_wf_backup FROM comconf_wf;
GO

-- Step 2: 删除旧表（如果有数据需要先导出）
DROP TABLE comconf_wf;
GO

-- Step 3: 重新创建带 IDENTITY 的表
CREATE TABLE [dbo].[comconf_wf](
    [id] bigint IDENTITY(1,1) NOT NULL,  -- 改为 IDENTITY 自增列
    [module_code] [nvarchar](100) NULL,
    [module_name] [nvarchar](200) NULL,
    [wf_url] [nvarchar](500) NULL,
    [sort_order] [int] NULL,
    [status] [char](1) NULL,
    [create_time] [datetime] NULL,
    [update_time] [datetime] NULL,
    CONSTRAINT [PK_comconf_wf] PRIMARY KEY CLUSTERED ([id] ASC)
);
GO

-- Step 4: 重新执行导入脚本
-- 现在可以使用 SET IDENTITY_INSERT 了
SET IDENTITY_INSERT [dbo].[comconf_wf] ON;
GO

-- 执行 INSERT 语句...

SET IDENTITY_INSERT [dbo].[comconf_wf] OFF;
GO
*/

-- ============================================
-- 完成！
-- ============================================
