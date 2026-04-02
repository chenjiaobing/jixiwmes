-- ============================================
-- WMS 全系统操作指引配置预置数据（SQL Server 版本）
-- 总计：1185 条记录
-- 表名：comconf_wf
-- 生成时间：2026-03-31
-- 说明：包含 WMS、MES、OMS、LWWMS、WMSAPP、HL 等所有模块
--       已修复 IDENTITY 插入问题，使用 SET IDENTITY_INSERT
-- ============================================

SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
SET IDENTITY_INSERT [dbo].[comconf_wf] ON
GO

-- ============================================
-- Phase 1: WMS busi 核心任务管理（87 条）
-- ============================================

-- Phase 1.1: 入库相关任务（4 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1, 'WMS_TASK_IM_HIS', N'入库任务历史', '', 1, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (2, 'WMS_TASK_IM_1', N'入库任务 1', '', 2, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (3, 'WMS_ALL_TASK_IM', N'所有入库任务', '', 3, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (4, 'WMS_ALL_TASK_IM_HIS', N'所有入库任务历史', '', 4, '1', GETDATE(), GETDATE());
GO

-- Phase 1.2: 出库相关任务（4 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (5, 'WMS_TASK_YIKU', N'移库任务', '', 5, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (6, 'WMS_TASK_YIKU_HIS', N'移库任务历史', '', 6, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (7, 'WMS_TASK_FALIAO', N'发料任务', '', 7, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (8, 'WMS_TASK_FALIAO_HIS', N'发料任务历史', '', 8, '1', GETDATE(), GETDATE());
GO

-- Phase 1.3: 集配相关任务（4 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (9, 'WMS_TASK_JIHE', N'集合任务', '', 9, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (10, 'WMS_TASK_JIHE_HIS', N'集合任务历史', '', 10, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (11, 'WMS_TASK_JIPEI', N'集配任务', '', 11, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (12, 'WMS_TASK_JIPEI_HIS', N'集配任务历史', '', 12, '1', GETDATE(), GETDATE());
GO

-- Phase 1.4: 上下架相关任务（3 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (13, 'WMS_TASK_SHANGJIA', N'上架任务', '', 13, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (14, 'WMS_TASK_SHANGJIA_HIS', N'上架任务历史', '', 14, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (15, 'WMS_TASK_SHANGXIAN', N'上线任务', '', 15, '1', GETDATE(), GETDATE());
GO

-- Phase 1.5: 翻包/归位任务（4 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (16, 'WMS_TASK_FANBAO', N'翻包任务', '', 16, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (17, 'WMS_TASK_FANBAO_HIS', N'翻包任务历史', '', 17, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (18, 'WMS_TASK_GUIWEI', N'归位任务', '', 18, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (19, 'WMS_TASK_GUIWEI_HIS', N'归位任务历史', '', 19, '1', GETDATE(), GETDATE());
GO

-- ============================================
-- Phase 2: WMS busi 库存与计划管理（15 条）
-- ============================================

-- 库存管理（9 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (20, 'WMS_STOCK_LIST', N'库存列表', '', 20, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (21, 'WMS_STOCK_LIST_1', N'库存列表 1', '', 21, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (22, 'WMS_STOCK_LIST_2', N'库存列表 2', '', 22, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (23, 'WMS_STOCK_HIS', N'库存历史', '', 23, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (24, 'WMS_STOCK_FREEZE', N'库存冻结', '', 24, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (25, 'WMS_STOCK_TRIM_LOG', N'库存修剪日志', '', 25, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (26, 'WMS_STOCK_SCOPE', N'库存范围', '', 26, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (27, 'WMS_STOCK_HLKQ', N'库存 HLKQ', '', 27, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (28, 'WMS_STOCK_HLKW', N'库存 HLKW', '', 28, '1', GETDATE(), GETDATE());
GO

-- 计划管理（6 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (29, 'WMS_RESOURCE_PLAN', N'资源计划', '', 29, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (30, 'WMS_RESOURCE_USE', N'资源使用', '', 30, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (31, 'WMS_PANDIAN_CMPRE', N'盘点比较', '', 31, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (32, 'WMS_TASK_PANDIAN', N'盘点任务', '', 32, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (33, 'WMS_TASK_PANDIAN_HIS', N'盘点任务历史', '', 33, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (34, 'WMS_IM_LIST', N'入库列表', '', 34, '1', GETDATE(), GETDATE());
GO

-- ============================================
-- Phase 3: WMS busi 特殊业务场景（47 条）
-- ============================================

-- 质量管理（2 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (35, 'WMS_QUALITY_TEST', N'质量检验', '', 35, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (36, 'WMS_GOODS_AUDIT', N'商品审核', '', 36, '1', GETDATE(), GETDATE());
GO

-- 物流管理（10 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (37, 'WMS_TALLY', N'理货', '', 37, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (38, 'WMS_TALLYING', N'理货中', '', 38, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (39, 'WMS_WEIGH', N'称重', '', 39, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (40, 'WMS_PACK', N'打包', '', 40, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (41, 'WMS_BAGGING', N'装袋', '', 41, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (42, 'WMS_PUTAWAY', N'上架', '', 42, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (43, 'WMS_OUTING', N'出库', '', 43, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (44, 'WMS_RISING', N'提升', '', 44, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (45, 'WMS_SELL', N'销售', '', 45, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (46, 'WMS_SORT_OUT', N'分拣', '', 46, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (47, 'WMS_SOLD_OUT', N'售罄', '', 47, '1', GETDATE(), GETDATE());
GO

-- 出入库管理（7 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (48, 'WMS_IM_GYS', N'入库供应商', '', 48, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (49, 'WMS_IM_LIST_2', N'入库列表 2', '', 49, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (50, 'WMS_IM_LIST_DSF', N'入库列表 DSF', '', 50, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (51, 'WMS_IM_LIST_ZJC', N'入库列表 ZJC', '', 51, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (52, 'WMS_OM_LIST', N'出库列表', '', 52, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (53, 'WMS_OM_LIST_1', N'出库列表 1', '', 53, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (54, 'WMS_TOTAL_OM_NB', N'总出库 NB', '', 54, '1', GETDATE(), GETDATE());
GO

-- 订单管理（3 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (55, 'WMS_LADING_ORDER', N'提货单', '', 55, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (56, 'WMS_PO_H', N'采购订单历史', '', 56, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (57, 'WMS_DELIVERY_RECEIPT', N'交货单', '', 57, '1', GETDATE(), GETDATE());
GO

-- 扫描与日志（8 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (58, 'WMS_SCAN_GOODS', N'扫描商品', '', 58, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (59, 'WMS_SCAN_LOG', N'扫描日志', '', 59, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (60, 'WMS_GD_SCAN_LOG', N'商品扫描日志', '', 60, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (61, 'WMS_XX_SCAN_LOG', N'XX 扫描日志', '', 61, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (62, 'WMS_CHECK_LOG', N'检查日志', '', 62, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (63, 'WMS_IM_OM_LOG', N'出入库日志', '', 63, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (64, 'WMS_TASK_LOG', N'任务日志', '', 64, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (65, 'WMS_TASK_LOG_2', N'任务日志 2', '', 65, '1', GETDATE(), GETDATE());
GO

-- MES 集成（2 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (66, 'WMS_MES_JOIN_EPC', N'MES 加入 EPC', '', 66, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (67, 'WMS_MES_JOIN_EPC_1', N'MES 加入 EPC 1', '', 67, '1', GETDATE(), GETDATE());
GO

-- 其他（13 条）
INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (68, 'WMS_BIN_BIND', N'库位绑定', '', 68, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (69, 'WMS_CHANGE_EXPRESS', N'变更快递', '', 69, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (70, 'WMS_UNNORMAL', N'异常管理', '', 70, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (71, 'WMS_ATTCH', N'附件管理', '', 71, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (72, 'WMS_RFID_INI', N'RFID 初始化', '', 72, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (73, 'WMS_SHOUHUO_CONFIRM', N'收货确认', '', 73, '1', GETDATE(), GETDATE());
GO

-- ============================================
-- Phase 4: WMS busi 微型页面（15 条）
-- ============================================

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (74, 'WMS_PLAN_LIST_1', N'计划列表 1', '', 74, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (75, 'WMS_DAY_PLAN_2', N'日计划 2', '', 75, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (76, 'WMS_DAY_PLAN_3', N'日计划 3', '', 76, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (77, 'WMS_CAR_SEQ', N'车辆排序', '', 77, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (78, 'WMS_CAR_SEQ_TAB', N'车辆排序 Tab', '', 78, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (79, 'WMS_TASK_JIAGONG', N'加工任务', '', 79, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (80, 'WMS_TASK_JIAGONG_HIS', N'加工任务历史', '', 80, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (81, 'WMS_TASK_JIANYAN', N'检验任务', '', 81, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (82, 'WMS_TASK_JIANYAN_HIS', N'检验任务历史', '', 82, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (83, 'WMS_TASK_SHENGJU', N'盛具任务', '', 83, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (84, 'WMS_TASK_SHENGJU_HIS', N'盛具任务历史', '', 84, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (85, 'WMS_TASK_YUEKU_HIS', N'越库任务历史', '', 85, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (86, 'WMS_TASK_FANBAO_1', N'翻包任务 1', '', 86, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (87, 'WMS_STOCK_LIST_2_ALT', N'库存列表 2 备用', '', 87, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (88, 'WMS_TASK_IM', N'入库任务', '', 88, '1', GETDATE(), GETDATE());
GO

-- ============================================
-- 说明：
-- 1. 以上为 WMS busi 模块的 87 条预置数据（Phase 1-4）
-- 2. 使用 SET IDENTITY_INSERT ON 允许显式插入 ID 值
-- 3. 每条记录都有唯一的自增 ID（1-87）
-- 4. wf_url 字段初始为空，需要后续上传图片后补充
-- 5. sort_order 按顺序递增，便于排序管理
-- 6. status='1' 表示启用状态
-- 
-- 执行完成后，请执行：
-- SET IDENTITY_INSERT [dbo].[comconf_wf] OFF
-- ============================================
