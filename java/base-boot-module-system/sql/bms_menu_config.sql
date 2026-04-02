-- =============================================
-- BMS 计费管理模块菜单配置脚本
-- 数据库类型：SQL Server
-- 创建日期：2026-03-29
-- 说明：创建 BMS 计费管理模块的菜单配置
-- 适配表结构：sys_permission
-- =============================================

USE [rbwms]
GO

-- =============================================
-- 1. 创建主菜单：BMS 计费管理（一级菜单 menu_type=0）
-- =============================================
INSERT INTO [dbo].[sys_permission] (
    [id],
    [parent_id], 
    [name], 
    [url], 
    [component], 
    [component_name], 
    [redirect], 
    [menu_type], 
    [perms], 
    [perms_type], 
    [sort_no], 
    [always_show], 
    [icon], 
    [is_route], 
    [is_leaf], 
    [keep_alive], 
    [hidden], 
    [description], 
    [create_by], 
    [create_time], 
    [update_by], 
    [update_time], 
    [del_flag], 
    [rule_flag], 
    [status], 
    [internal_or_external]
) VALUES (
    NEWID(),                          -- id (生成新 GUID)
    '0',                              -- parent_id (0 表示顶级菜单)
    N'BMS 计费管理',                   -- name (菜单标题)
    N'/wms/bms',                      -- url (路径)
    NULL,                             -- component (目录级为 NULL)
    NULL,                             -- component_name
    N'/wms/bms/allocation',           -- redirect (默认跳转到成本分摊)
    0,                                -- menu_type (0:一级菜单)
    N'bms',                           -- perms (权限标识)
    N'1',                             -- perms_type (1:显示)
    5.0,                              -- sort_no (显示顺序)
    0,                                -- always_show (不聚合子路由)
    N'money-collect',                 -- icon (菜单图标)
    1,                                -- is_route (是路由菜单)
    0,                                -- is_leaf (不是叶子节点)
    0,                                -- keep_alive (不缓存)
    0,                                -- hidden (不隐藏)
    N'BMS 计费管理模块',                -- description (描述)
    N'admin',                         -- create_by
    GETDATE(),                        -- create_time
    NULL,                             -- update_by
    NULL,                             -- update_time
    0,                                -- del_flag (未删除)
    0,                                -- rule_flag (无数据权限)
    N'1',                             -- status (有效)
    0                                 -- internal_or_external (内部打开)
)
GO

-- 获取刚插入的主菜单 ID
DECLARE @ParentId NVARCHAR(32) = SCOPE_IDENTITY()
PRINT N'BMS 计费管理主菜单 ID: ' + CAST(@ParentId AS NVARCHAR(50))

-- =============================================
-- 2. 创建子菜单：成本分摊（二级菜单 menu_type=1）
-- =============================================
INSERT INTO [dbo].[sys_permission] (
    [id],
    [parent_id], 
    [name], 
    [url], 
    [component], 
    [component_name], 
    [redirect], 
    [menu_type], 
    [perms], 
    [perms_type], 
    [sort_no], 
    [always_show], 
    [icon], 
    [is_route], 
    [is_leaf], 
    [keep_alive], 
    [hidden], 
    [description], 
    [create_by], 
    [create_time], 
    [update_by], 
    [update_time], 
    [del_flag], 
    [rule_flag], 
    [status], 
    [internal_or_external]
) VALUES (
    NEWID(),                          -- id
    @ParentId,                        -- parent_id (引用主菜单 ID)
    N'成本分摊',                       -- name
    N'/wms/bms/allocation',           -- url
    N'wms/bms/allocationList',        -- component (组件路径)
    N'BmsAllocationList',             -- component_name (组件名字)
    NULL,                             -- redirect
    1,                                -- menu_type (1:子菜单)
    N'bms:allocation:list',           -- perms (权限编码)
    N'1',                             -- perms_type
    1.0,                              -- sort_no
    0,                                -- always_show
    N'exchange',                      -- icon
    1,                                -- is_route
    1,                                -- is_leaf (是叶子节点)
    0,                                -- keep_alive
    0,                                -- hidden
    N'成本分摊管理',                   -- description
    N'admin',                         -- create_by
    GETDATE(),                        -- create_time
    NULL,                             -- update_by
    NULL,                             -- update_time
    0,                                -- del_flag
    0,                                -- rule_flag
    N'1',                             -- status
    0                                 -- internal_or_external
)
GO

-- =============================================
-- 3. 创建子菜单：预算控制
-- =============================================
INSERT INTO [dbo].[sys_permission] (
    [id],
    [parent_id], 
    [name], 
    [url], 
    [component], 
    [component_name], 
    [redirect], 
    [menu_type], 
    [perms], 
    [perms_type], 
    [sort_no], 
    [always_show], 
    [icon], 
    [is_route], 
    [is_leaf], 
    [keep_alive], 
    [hidden], 
    [description], 
    [create_by], 
    [create_time], 
    [update_by], 
    [update_time], 
    [del_flag], 
    [rule_flag], 
    [status], 
    [internal_or_external]
) VALUES (
    NEWID(),
    @ParentId,
    N'预算控制',
    N'/wms/bms/budget',
    N'wms/bms/budgetList',
    N'BmsBudgetList',
    NULL,
    1,
    N'bms:budget:list',
    N'1',
    2.0,
    0,
    N'control',
    1,
    1,
    0,
    0,
    N'预算控制管理',
    N'admin',
    GETDATE(),
    NULL,
    NULL,
    0,
    0,
    N'1',
    0
)
GO

-- =============================================
-- 4. 创建子菜单：对账管理
-- =============================================
INSERT INTO [dbo].[sys_permission] (
    [id],
    [parent_id], 
    [name], 
    [url], 
    [component], 
    [component_name], 
    [redirect], 
    [menu_type], 
    [perms], 
    [perms_type], 
    [sort_no], 
    [always_show], 
    [icon], 
    [is_route], 
    [is_leaf], 
    [keep_alive], 
    [hidden], 
    [description], 
    [create_by], 
    [create_time], 
    [update_by], 
    [update_time], 
    [del_flag], 
    [rule_flag], 
    [status], 
    [internal_or_external]
) VALUES (
    NEWID(),
    @ParentId,
    N'对账管理',
    N'/wms/bms/reconciliation',
    N'wms/bms/reconciliationList',
    N'BmsReconciliationList',
    NULL,
    1,
    N'bms:reconciliation:list',
    N'1',
    3.0,
    0,
    N'check-circle',
    1,
    1,
    0,
    0,
    N'对账管理',
    N'admin',
    GETDATE(),
    NULL,
    NULL,
    0,
    0,
    N'1',
    0
)
GO

-- =============================================
-- 5. 创建子菜单：毛利分析
-- =============================================
INSERT INTO [dbo].[sys_permission] (
    [id],
    [parent_id], 
    [name], 
    [url], 
    [component], 
    [component_name], 
    [redirect], 
    [menu_type], 
    [perms], 
    [perms_type], 
    [sort_no], 
    [always_show], 
    [icon], 
    [is_route], 
    [is_leaf], 
    [keep_alive], 
    [hidden], 
    [description], 
    [create_by], 
    [create_time], 
    [update_by], 
    [update_time], 
    [del_flag], 
    [rule_flag], 
    [status], 
    [internal_or_external]
) VALUES (
    NEWID(),
    @ParentId,
    N'毛利分析',
    N'/wms/bms/profit',
    N'wms/bms/profitAnalysis',
    N'BmsProfitAnalysis',
    NULL,
    1,
    N'bms:profit:list',
    N'1',
    4.0,
    0,
    N'line-chart',
    1,
    1,
    0,
    0,
    N'毛利分析报表',
    N'admin',
    GETDATE(),
    NULL,
    NULL,
    0,
    0,
    N'1',
    0
)
GO

-- =============================================
-- 验证插入结果
-- =============================================
PRINT N'========================================='
PRINT N'BMS 计费管理模块菜单配置完成！'
PRINT N'========================================='

SELECT 
    [id] AS '菜单 ID',
    [name] AS '菜单名称',
    [parent_id] AS '父菜单 ID',
    [url] AS '路由地址',
    [component] AS '组件路径',
    [perms] AS '权限标识',
    [icon] AS '图标',
    [sort_no] AS '显示顺序',
    [menu_type] AS '菜单类型',
    [status] AS '状态'
FROM [dbo].[sys_permission]
WHERE [name] LIKE N'%BMS%' OR [name] IN (N'成本分摊', N'预算控制', N'对账管理', N'毛利分析')
ORDER BY [parent_id], [sort_no]

GO
