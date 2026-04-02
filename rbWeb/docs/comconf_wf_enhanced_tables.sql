-- ============================================
-- WMS 操作指引增强功能 - 数据库建表脚本
-- 包含：操作视频指引 + FAQ 配置管理
-- 数据库：SQL Server
-- 生成时间：2026-03-31
-- ============================================

SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO

-- ============================================
-- 【表 1】操作视频指引表
-- ============================================
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[comconf_wf_video]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[comconf_wf_video](
        [id] [varchar](36) NOT NULL,
        [create_by] [varchar](50) NULL,
        [create_time] [datetime] NULL,
        [update_by] [varchar](50) NULL,
        [update_time] [datetime] NULL,
        [sys_org_code] [varchar](50) NULL,
        [tenant_id] [varchar](50) NULL,
        [is_del] [char](1) DEFAULT '0' NOT NULL,
        [module_code] [nvarchar](100) NULL,
        [module_name] [nvarchar](200) NULL,
        [video_url] [nvarchar](500) NULL,
        [cover_image] [nvarchar](500) NULL,
        [duration] [int] DEFAULT 0 NULL,
        [file_size] [decimal](10,2) DEFAULT 0 NULL,
        [play_count] [int] DEFAULT 0 NULL,
        [role] [nvarchar](50) NULL,
        [type] [nvarchar](50) NULL,
        [remark] [nvarchar](1000) NULL,
        CONSTRAINT [PK_comconf_wf_video] PRIMARY KEY CLUSTERED ([id] ASC)
    ) ON [PRIMARY]
    
    -- 添加扩展属性
    EXECUTE sp_addextendedproperty N'MS_Description', N'主键', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'id'
    EXECUTE sp_addextendedproperty N'MS_Description', N'创建人', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'create_by'
    EXECUTE sp_addextendedproperty N'MS_Description', N'创建日期', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'create_time'
    EXECUTE sp_addextendedproperty N'MS_Description', N'更新人', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'update_by'
    EXECUTE sp_addextendedproperty N'MS_Description', N'更新日期', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'update_time'
    EXECUTE sp_addextendedproperty N'MS_Description', N'所属部门', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'sys_org_code'
    EXECUTE sp_addextendedproperty N'MS_Description', N'租户', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'tenant_id'
    EXECUTE sp_addextendedproperty N'MS_Description', N'是否删除', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'is_del'
    EXECUTE sp_addextendedproperty N'MS_Description', N'模块编码', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'module_code'
    EXECUTE sp_addextendedproperty N'MS_Description', N'模块名称', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'module_name'
    EXECUTE sp_addextendedproperty N'MS_Description', N'视频 URL', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'video_url'
    EXECUTE sp_addextendedproperty N'MS_Description', N'封面图片 URL', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'cover_image'
    EXECUTE sp_addextendedproperty N'MS_Description', N'视频时长（秒）', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'duration'
    EXECUTE sp_addextendedproperty N'MS_Description', N'文件大小（MB）', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'file_size'
    EXECUTE sp_addextendedproperty N'MS_Description', N'播放次数', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'play_count'
    EXECUTE sp_addextendedproperty N'MS_Description', N'角色', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'role'
    EXECUTE sp_addextendedproperty N'MS_Description', N'类型', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'type'
    EXECUTE sp_addextendedproperty N'MS_Description', N'备注说明', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', 'COLUMN', N'remark'
    EXECUTE sp_addextendedproperty N'MS_Description', N'操作视频指引', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_video', NULL, NULL
END
GO

-- ============================================
-- 【表 2】常见问题 FAQ 表
-- ============================================
IF NOT EXISTS (SELECT * FROM sys.objects WHERE object_id = OBJECT_ID(N'[dbo].[comconf_wf_faq]') AND type in (N'U'))
BEGIN
    CREATE TABLE [dbo].[comconf_wf_faq](
        [id] [varchar](36) NOT NULL,
        [create_by] [varchar](50) NULL,
        [create_time] [datetime] NULL,
        [update_by] [varchar](50) NULL,
        [update_time] [datetime] NULL,
        [sys_org_code] [varchar](50) NULL,
        [tenant_id] [varchar](50) NULL,
        [is_del] [char](1) DEFAULT '0' NOT NULL,
        [module_code] [nvarchar](100) NULL,
        [module_name] [nvarchar](200) NULL,
        [question] [nvarchar](500) NOT NULL,
        [answer] [text] NULL,
        [category] [nvarchar](50) NULL,
        [sort_order] [int] DEFAULT 0 NULL,
        [view_count] [int] DEFAULT 0 NULL,
        [is_hot] [char](1) DEFAULT '0' NULL,
        [role] [nvarchar](50) NULL,
        [type] [nvarchar](50) NULL,
        [remark] [nvarchar](1000) NULL,
        CONSTRAINT [PK_comconf_wf_faq] PRIMARY KEY CLUSTERED ([id] ASC)
    ) ON [PRIMARY] TEXTIMAGE_ON [PRIMARY]
    
    -- 添加扩展属性
    EXECUTE sp_addextendedproperty N'MS_Description', N'主键', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'id'
    EXECUTE sp_addextendedproperty N'MS_Description', N'创建人', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'create_by'
    EXECUTE sp_addextendedproperty N'MS_Description', N'创建日期', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'create_time'
    EXECUTE sp_addextendedproperty N'MS_Description', N'更新人', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'update_by'
    EXECUTE sp_addextendedproperty N'MS_Description', N'更新日期', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'update_time'
    EXECUTE sp_addextendedproperty N'MS_Description', N'所属部门', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'sys_org_code'
    EXECUTE sp_addextendedproperty N'MS_Description', N'租户', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'tenant_id'
    EXECUTE sp_addextendedproperty N'MS_Description', N'是否删除', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'is_del'
    EXECUTE sp_addextendedproperty N'MS_Description', N'模块编码', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'module_code'
    EXECUTE sp_addextendedproperty N'MS_Description', N'模块名称', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'module_name'
    EXECUTE sp_addextendedproperty N'MS_Description', N'问题标题', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'question'
    EXECUTE sp_addextendedproperty N'MS_Description', N'答案内容', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'answer'
    EXECUTE sp_addextendedproperty N'MS_Description', N'问题分类', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'category'
    EXECUTE sp_addextendedproperty N'MS_Description', N'排序', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'sort_order'
    EXECUTE sp_addextendedproperty N'MS_Description', N'浏览次数', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'view_count'
    EXECUTE sp_addextendedproperty N'MS_Description', N'是否热门', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'is_hot'
    EXECUTE sp_addextendedproperty N'MS_Description', N'角色', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'role'
    EXECUTE sp_addextendedproperty N'MS_Description', N'类型', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'type'
    EXECUTE sp_addextendedproperty N'MS_Description', N'备注说明', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', 'COLUMN', N'remark'
    EXECUTE sp_addextendedproperty N'MS_Description', N'常见问题 FAQ', 'SCHEMA', N'dbo', 'TABLE', N'comconf_wf_faq', NULL, NULL
END
GO

-- ============================================
-- 创建索引（提升查询性能）
-- ============================================

-- 视频指引表索引
IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'IX_video_module' AND object_id = OBJECT_ID(N'[dbo].[comconf_wf_video]'))
CREATE NONCLUSTERED INDEX [IX_video_module] ON [dbo].[comconf_wf_video] ([module_code] ASC, [is_del] ASC) INCLUDE ([play_count])
GO

IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'IX_video_type' AND object_id = OBJECT_ID(N'[dbo].[comconf_wf_video]'))
CREATE NONCLUSTERED INDEX [IX_video_type] ON [dbo].[comconf_wf_video] ([type] ASC, [role] ASC)
GO

-- FAQ 表索引
IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'IX_faq_module' AND object_id = OBJECT_ID(N'[dbo].[comconf_wf_faq]'))
CREATE NONCLUSTERED INDEX [IX_faq_module] ON [dbo].[comconf_wf_faq] ([module_code] ASC, [is_del] ASC) INCLUDE ([sort_order], [view_count])
GO

IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'IX_faq_category' AND object_id = OBJECT_ID(N'[dbo].[comconf_wf_faq]'))
CREATE NONCLUSTERED INDEX [IX_faq_category] ON [dbo].[comconf_wf_faq] ([category] ASC, [is_hot] ASC)
GO

IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'IX_faq_search' AND object_id = OBJECT_ID(N'[dbo].[comconf_wf_faq]'))
CREATE NONCLUSTERED INDEX [IX_faq_search] ON [dbo].[comconf_wf_faq] ([question] ASC, [answer] ASC) INCLUDE ([module_code])
GO

PRINT '✅ 数据库建表脚本执行完成！'
PRINT '========================================'
PRINT '已创建表：'
PRINT '  1. comconf_wf_video (操作视频指引)'
PRINT '  2. comconf_wf_faq (常见问题 FAQ)'
PRINT ''
PRINT '已创建索引：'
PRINT '  1. IX_video_module (模块编码 + 播放次数)'
PRINT '  2. IX_video_type (类型 + 角色)'
PRINT '  3. IX_faq_module (模块编码 + 排序 + 浏览)'
PRINT '  4. IX_faq_category (分类 + 热门)'
PRINT '  5. IX_faq_search (问题 + 答案全文搜索)'
PRINT '========================================'
GO
