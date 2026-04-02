-- ============================================
-- WMS 鍏ㄧ郴缁熸搷浣滄寚寮曢厤缃缃暟鎹紙SQL Server 鐗堟湰锛?
-- 鎬昏锛?185 鏉¤褰?
-- 琛ㄥ悕锛歝omconf_wf
-- 鐢熸垚鏃堕棿锛?(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
-- 璇存槑锛氬寘鍚?WMS銆丮ES銆丱MS銆丩WWMS銆乄MSAPP銆丠L 绛夋墍鏈夋ā鍧?
--       宸蹭慨澶?IDENTITY 鎻掑叆闂锛屼娇鐢?SET IDENTITY_INSERT
-- ============================================

SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
SET IDENTITY_INSERT [dbo].[comconf_wf] ON
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1, N'SRC_VIEWS_WMS_BMS_ALLOCATIONLIST', N'a ll oc at io nL is t', '', 1, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (2, N'SRC_VIEWS_WMS_ANALYSIS_ANALYSISBASE', N'A na ly si sB as e', '', 2, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (3, N'SRC_VIEWS_WMS_LWCHART_BILARGESIZEMODULES_AUTOSCROLL', N'A ut oS cr ol l', '', 3, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (4, N'SRC_VIEWS_WMS_BASE_MODULES_BASEAUTHMANAFORM', N'B as eA ut hM an aF or m', '', 4, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (5, N'SRC_VIEWS_WMS_BASE_BASEAUTHMANALIST', N'B as eA ut hM an aL is t', '', 5, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (6, N'SRC_VIEWS_WMS_BASE_MODULES_BASEAUTHMANAMODAL', N'B as eA ut hM an aM od al', '', 6, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (7, N'SRC_VIEWS_WMS_BASE_MODULES_BASEBINFORM', N'B as eB in Fo rm', '', 7, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (8, N'SRC_VIEWS_WMS_BASE_BASEBINLIST', N'B as eB in Li st', '', 8, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (9, N'SRC_VIEWS_WMS_BASE_MODULES_BASEBINLISTMARK', N'B as eB in Li st Ma rk', '', 9, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (10, N'SRC_VIEWS_WMS_BASE_MODULES_BASEBINMODAL', N'B as eB in Mo da l', '', 10, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (11, N'SRC_VIEWS_WMS_BASE_BASEBOMCHILDRENLIST', N'B as eB om Ch il dr en Li st', '', 11, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (12, N'SRC_VIEWS_WMS_BASE_MODULES_BASEBOMCHILDRENMODAL', N'B as eB om Ch il dr en Mo da l', '', 12, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (13, N'SRC_VIEWS_WMS_BASE_SUBTABLES_BASEBOMCHILDRENSUBTABLE', N'B as eB om Ch il dr en Su bT ab le', '', 13, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (14, N'SRC_VIEWS_WMS_BASE_MODULES_BASEBOMFORM', N'B as eB om Fo rm', '', 14, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (15, N'SRC_VIEWS_WMS_BASE_BASEBOMLIST', N'B as eB om Li st', '', 15, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (16, N'SRC_VIEWS_WMS_BASE_MODULES_BASEBOMMODAL', N'B as eB om Mo da l', '', 16, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (17, N'SRC_VIEWS_WMS_BASE_MODULES_BASECARFORM', N'B as eC ar Fo rm', '', 17, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (18, N'SRC_VIEWS_WMS_BASE_BASECARLIST', N'B as eC ar Li st', '', 18, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (19, N'SRC_VIEWS_WMS_BASE_MODULES_BASECARMODAL', N'B as eC ar Mo da l', '', 19, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (20, N'SRC_VIEWS_WMS_BASE_SUBTABLES_BASECHECKDESCSUBTABLE', N'B as eC he ck De sc Su bT ab le', '', 20, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (21, N'SRC_VIEWS_WMS_BASE_MODULES_BASECHECKITEMFORM', N'B as eC he ck it em Fo rm', '', 21, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (22, N'SRC_VIEWS_WMS_BASE_BASECHECKITEMLIST', N'B as eC he ck it em Li st', '', 22, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (23, N'SRC_VIEWS_WMS_BASE_MODULES_BASECHECKITEMMODAL', N'B as eC he ck it em Mo da l', '', 23, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (24, N'SRC_VIEWS_WMS_BASE_MODULES_BASECONTAINERFORM', N'B as eC on ta in er Fo rm', '', 24, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (25, N'SRC_VIEWS_WMS_BASE_BASECONTAINERLIST', N'B as eC on ta in er Li st', '', 25, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (26, N'SRC_VIEWS_WMS_BASE_MODULES_BASECONTAINERMODAL', N'B as eC on ta in er Mo da l', '', 26, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (27, N'SRC_VIEWS_WMS_BASE_BASECONTAINERTYPELIST', N'B as eC on ta in er Ty pe Li st', '', 27, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (28, N'SRC_VIEWS_WMS_BASE_MODULES_BASECONTAINERTYPEMODAL', N'B as eC on ta in er Ty pe Mo da l', '', 28, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (29, N'SRC_VIEWS_WMS_BASE_SUBTABLES_BASECONTAINERTYPESUBTABLE', N'B as eC on ta in er Ty pe Su bT ab le', '', 29, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (30, N'SRC_VIEWS_WMS_BASE_MODULES_BASECUSTOMERFORM', N'B as eC us to me rF or m', '', 30, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (31, N'SRC_VIEWS_WMS_BASE_BASECUSTOMERLIST', N'B as eC us to me rL is t', '', 31, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (32, N'SRC_VIEWS_WMS_BASE_MODULES_BASECUSTOMERMODAL', N'B as eC us to me rM od al', '', 32, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (33, N'SRC_VIEWS_WMS_BASE_MODULES_BASEDEVICEFORM', N'B as eD ev ic eF or m', '', 33, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (34, N'SRC_VIEWS_WMS_BASE_BASEDEVICELIST', N'B as eD ev ic eL is t', '', 34, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (35, N'SRC_VIEWS_WMS_BASE_MODULES_BASEDEVICEMODAL', N'B as eD ev ic eM od al', '', 35, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (36, N'SRC_VIEWS_WMS_BASE_MODULES_BASEDOWNLOADLOGFORM', N'B as eD ow nl oa dL og Fo rm', '', 36, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (37, N'SRC_VIEWS_WMS_BASE_BASEDOWNLOADLOGLIST', N'B as eD ow nl oa dL og Li st', '', 37, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (38, N'SRC_VIEWS_WMS_BASE_MODULES_BASEDOWNLOADLOGMODAL', N'B as eD ow nl oa dL og Mo da l', '', 38, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (39, N'SRC_VIEWS_WMS_BASE_MODULES_BASEDOWNLOADLOGMODAL__STYLE_DRAWER', N'B as eD ow nl oa dL og Mo da l  S ty le#D ra we r', '', 39, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (40, N'SRC_VIEWS_WMS_BASE_MODULES_BASEGOODSCHANGELOGFORM', N'B as eG oo ds Ch an ge Lo gF or m', '', 40, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (41, N'SRC_VIEWS_WMS_BASE_BASEGOODSCHANGELOGLIST', N'B as eG oo ds Ch an ge Lo gL is t', '', 41, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (42, N'SRC_VIEWS_WMS_BASE_MODULES_BASEGOODSCHANGELOGMODAL', N'B as eG oo ds Ch an ge Lo gM od al', '', 42, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (43, N'SRC_VIEWS_WMS_BASE_MODULES_BASEGOODSCHANGELOGMODAL__STYLE_DRAWER', N'B as eG oo ds Ch an ge Lo gM od al  S ty le#D ra we r', '', 43, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (44, N'SRC_VIEWS_WMS_BASE_SUBTABLES_BASEGOODSCHANGEUNITSUBTABLE', N'B as eG oo ds Ch an ge Un it Su bT ab le', '', 44, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (45, N'SRC_VIEWS_WMS_BASE_MODULES_BASEGOODSFORM', N'B as eG oo ds Fo rm', '', 45, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (46, N'SRC_VIEWS_WMS_BASE_BASEGOODSLIST', N'B as eG oo ds Li st', '', 46, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (47, N'SRC_VIEWS_WMS_BASE_MODULES_BASEGOODSMODAL', N'B as eG oo ds Mo da l', '', 47, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (48, N'SRC_VIEWS_WMS_BASE_SUBTABLES_BASEGOODSSTORSUBTABLE', N'B as eG oo ds St or Su bT ab le', '', 48, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (49, N'SRC_VIEWS_WMS_BASE_MODULES_BASEGOODSSUPPLYFORM', N'B as eG oo ds Su pp ly Fo rm', '', 49, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (50, N'SRC_VIEWS_WMS_BASE_BASEGOODSSUPPLYLIST', N'B as eG oo ds Su pp ly Li st', '', 50, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (51, N'SRC_VIEWS_WMS_BASE_MODULES_BASEGOODSSUPPLYMODAL', N'B as eG oo ds Su pp ly Mo da l', '', 51, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (52, N'SRC_VIEWS_WMS_BASE_SUBTABLES_BASEGOODSSUPPLYSUBTABLE', N'B as eG oo ds Su pp ly Su bT ab le', '', 52, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (53, N'SRC_VIEWS_WMS_BASE_SUBTABLES_BASEGOODSTRANSPORTSTORSUBTABLE', N'B as eG oo ds Tr an sp or tS to rS ub Ta bl e', '', 53, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (54, N'SRC_VIEWS_WMS_BASE_MODULES_BASEINTEREXPFORM', N'B as eI nt er Ex pF or m', '', 54, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (55, N'SRC_VIEWS_WMS_BASE_BASEINTEREXPLIST', N'B as eI nt er Ex pL is t', '', 55, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (56, N'SRC_VIEWS_WMS_BASE_MODULES_BASEINTEREXPMODAL', N'B as eI nt er Ex pM od al', '', 56, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (57, N'SRC_VIEWS_WMS_BASE_MODULES_BASEINTEREXPMODAL__STYLE_DRAWER', N'B as eI nt er Ex pM od al  S ty le#D ra we r', '', 57, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (58, N'SRC_VIEWS_WMS_BASE_MODULES_BASEMAILCONFIGFORM', N'B as eM ai lC on fi gF or m', '', 58, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (59, N'SRC_VIEWS_WMS_BASE_BASEMAILCONFIGLIST', N'B as eM ai lC on fi gL is t', '', 59, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (60, N'SRC_VIEWS_WMS_BASE_MODULES_BASEMAILCONFIGMODAL', N'B as eM ai lC on fi gM od al', '', 60, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (61, N'SRC_VIEWS_WMS_BASE_MODULES_BASEMAILCONFIGMODAL__STYLE_DRAWER', N'B as eM ai lC on fi gM od al  S ty le#D ra we r', '', 61, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (62, N'SRC_VIEWS_WMS_BASE_MODULES_BASEMAILLOGFORM', N'B as eM ai lL og Fo rm', '', 62, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (63, N'SRC_VIEWS_WMS_BASE_BASEMAILLOGLIST', N'B as eM ai lL og Li st', '', 63, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (64, N'SRC_VIEWS_WMS_BASE_MODULES_BASEMAILLOGMODAL', N'B as eM ai lL og Mo da l', '', 64, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (65, N'SRC_VIEWS_WMS_BASE_MODULES_BASEMAILLOGMODAL__STYLE_DRAWER', N'B as eM ai lL og Mo da l  S ty le#D ra we r', '', 65, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (66, N'SRC_VIEWS_WMS_BASE_MODULES_BASEMULTILINGUALFORM', N'B as eM ul ti li ng ua lF or m', '', 66, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (67, N'SRC_VIEWS_WMS_BASE_BASEMULTILINGUALLIST', N'B as eM ul ti li ng ua lL is t', '', 67, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (68, N'SRC_VIEWS_WMS_BASE_MODULES_BASEMULTILINGUALMODAL', N'B as eM ul ti li ng ua lM od al', '', 68, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (69, N'SRC_VIEWS_WMS_BASE_MODULES_BASEPDATASKCONFFORM', N'B as eP da Ta sk Co nf Fo rm', '', 69, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (70, N'SRC_VIEWS_WMS_BASE_BASEPDATASKCONFLIST', N'B as eP da Ta sk Co nf Li st', '', 70, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (71, N'SRC_VIEWS_WMS_BASE_MODULES_BASEPDATASKCONFMODAL', N'B as eP da Ta sk Co nf Mo da l', '', 71, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (72, N'SRC_VIEWS_WMS_BASE_SUBTABLES_BASEPDATASKCONFSONSUBTABLE', N'B as eP da Ta sk Co nf So nS ub Ta bl e', '', 72, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (73, N'SRC_VIEWS_WMS_BASE_MODULES_BASEREADCONFIGFORM', N'B as eR ea dC on fi gF or m', '', 73, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (74, N'SRC_VIEWS_WMS_BASE_BASEREADCONFIGLIST', N'B as eR ea dC on fi gL is t', '', 74, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (75, N'SRC_VIEWS_WMS_BASE_MODULES_BASEREADCONFIGMODAL', N'B as eR ea dC on fi gM od al', '', 75, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (76, N'SRC_VIEWS_WMS_BASE_MODULES_BASEREADCONFIGMODAL__STYLE_DRAWER', N'B as eR ea dC on fi gM od al  S ty le#D ra we r', '', 76, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (77, N'SRC_VIEWS_WMS_BASE_MODULES_BASESCHEDULEINFOFORM', N'B as eS ch ed ul eI nf oF or m', '', 77, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (78, N'SRC_VIEWS_WMS_BASE_BASESCHEDULEINFOLIST', N'B as eS ch ed ul eI nf oL is t', '', 78, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (79, N'SRC_VIEWS_WMS_BASE_MODULES_BASESCHEDULEINFOMODAL', N'B as eS ch ed ul eI nf oM od al', '', 79, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (80, N'SRC_VIEWS_WMS_BASE_MODULES_BASESFTPCONFIGFORM', N'B as eS ft pC on fi gF or m', '', 80, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (81, N'SRC_VIEWS_WMS_BASE_BASESFTPCONFIGLIST', N'B as eS ft pC on fi gL is t', '', 81, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (82, N'SRC_VIEWS_WMS_BASE_MODULES_BASESFTPCONFIGMODAL', N'B as eS ft pC on fi gM od al', '', 82, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (83, N'SRC_VIEWS_WMS_BASE_MODULES_BASESFTPCONFIGMODAL__STYLE_DRAWER', N'B as eS ft pC on fi gM od al  S ty le#D ra we r', '', 83, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (84, N'SRC_VIEWS_WMS_BASE_MODULES_BASESFTPLOGFORM', N'B as eS ft pL og Fo rm', '', 84, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (85, N'SRC_VIEWS_WMS_BASE_BASESFTPLOGLIST', N'B as eS ft pL og Li st', '', 85, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (86, N'SRC_VIEWS_WMS_BASE_MODULES_BASESFTPLOGMODAL', N'B as eS ft pL og Mo da l', '', 86, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (87, N'SRC_VIEWS_WMS_BASE_MODULES_BASESFTPLOGMODAL__STYLE_DRAWER', N'B as eS ft pL og Mo da l  S ty le#D ra we r', '', 87, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (88, N'SRC_VIEWS_WMS_BASE_MODULES_BASESUPBINFORM', N'B as eS up Bi nF or m', '', 88, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (89, N'SRC_VIEWS_WMS_BASE_SUBTABLES_BASESUPBINITEMSUBTABLE', N'B as eS up Bi nI te mS ub Ta bl e', '', 89, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (90, N'SRC_VIEWS_WMS_BASE_BASESUPBINLIST', N'B as eS up Bi nL is t', '', 90, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (91, N'SRC_VIEWS_WMS_BASE_MODULES_BASESUPBINMODAL', N'B as eS up Bi nM od al', '', 91, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (92, N'SRC_VIEWS_WMS_BASE_BASESUPPLYFILELIST', N'B as eS up pl yF il eL is t', '', 92, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (93, N'SRC_VIEWS_WMS_BASE_MODULES_BASESUPPLYFILEMODAL', N'B as eS up pl yF il eM od al', '', 93, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (94, N'SRC_VIEWS_WMS_BASE_MODULES_BASESUPPLYFORM', N'B as eS up pl yF or m', '', 94, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (95, N'SRC_VIEWS_WMS_BASE_BASESUPPLYLIST', N'B as eS up pl yL is t', '', 95, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (96, N'SRC_VIEWS_WMS_BASE_MODULES_BASESUPPLYMODAL', N'B as eS up pl yM od al', '', 96, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (97, N'SRC_VIEWS_WMS_BASE_MODULES_BASEUNITFORM', N'B as eU ni tF or m', '', 97, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (98, N'SRC_VIEWS_WMS_BASE_BASEUNITLIST', N'B as eU ni tL is t', '', 98, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (99, N'SRC_VIEWS_WMS_BASE_MODULES_BASEUNITMODAL', N'B as eU ni tM od al', '', 99, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (100, N'SRC_VIEWS_WMS_BASE_MODULES_BASEUNNORMALFORM', N'B as eU nn or ma lF or m', '', 100, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (101, N'SRC_VIEWS_WMS_BASE_BASEUNNORMALLIST', N'B as eU nn or ma lL is t', '', 101, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (102, N'SRC_VIEWS_WMS_BASE_MODULES_BASEUNNORMALMODAL', N'B as eU nn or ma lM od al', '', 102, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (103, N'SRC_VIEWS_WMS_BASE_SUBTABLES_BASEUSERCONFSUBTABLE', N'B as eU se rC on fS ub Ta bl e', '', 103, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (104, N'SRC_VIEWS_WMS_BASE_MODULES_BASEUSERFORM', N'B as eU se rF or m', '', 104, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (105, N'SRC_VIEWS_WMS_BASE_BASEUSERLIST', N'B as eU se rL is t', '', 105, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (106, N'SRC_VIEWS_WMS_BASE_MODULES_BASEUSERMODAL', N'B as eU se rM od al', '', 106, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (107, N'SRC_VIEWS_WMS_BASE_MODULES_BASEWORKTIMEFORM', N'B as eW or kT im eF or m', '', 107, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (108, N'SRC_VIEWS_WMS_BASE_BASEWORKTIMELIST', N'B as eW or kT im eL is t', '', 108, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (109, N'SRC_VIEWS_WMS_BASE_MODULES_BASEWORKTIMEMODAL', N'B as eW or kT im eM od al', '', 109, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (110, N'SRC_VIEWS_WMS_BASE_MODULES_BASEYUKUCONFFORM', N'B as eY uk uC on fF or m', '', 110, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (111, N'SRC_VIEWS_WMS_BASE_BASEYUKUCONFLIST', N'B as eY uk uC on fL is t', '', 111, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (112, N'SRC_VIEWS_WMS_BASE_MODULES_BASEYUKUCONFMODAL', N'B as eY uk uC on fM od al', '', 112, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (113, N'SRC_VIEWS_WMS_ANALYSIS_BATCHTRACEANALYSIS', N'B at ch Tr ac eA na ly si s', '', 113, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (114, N'SRC_VIEWS_WMS_LWCHART_BILARGESIZEMODULES_BILARGESIZETOP1', N'B Il ar ge Si ze To p1', '', 114, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (115, N'SRC_VIEWS_WMS_LWCHART_BILARGESIZEMODULES_BILARGESIZETOP2', N'B Il ar ge Si ze To p2', '', 115, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (116, N'SRC_VIEWS_WMS_LWCHART_BILARGESIZEMODULES_BILARGESIZETOPBOTTOM12', N'B Il ar ge Si ze To pB ot to m12', '', 116, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (117, N'SRC_VIEWS_WMS_LWCHART_BILARGESIZEMODULES_BILARGESIZETOPBOTTOM2', N'B Il ar ge Si ze To pB ot to m2', '', 117, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (118, N'SRC_VIEWS_WMS_LWCHART_BILARGESIZEMODULES_BILARGESIZETOPBOTTOM3', N'B Il ar ge Si ze To pB ot to m3', '', 118, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (119, N'SRC_VIEWS_WMS_BMS_MODULES_BMSBILLHFORM', N'B ms Bi ll HF or m', '', 119, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (120, N'SRC_VIEWS_WMS_BMS_BMSBILLHLIST', N'B ms Bi ll HL is t', '', 120, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (121, N'SRC_VIEWS_WMS_BMS_MODULES_BMSBILLHMODAL', N'B ms Bi ll HM od al', '', 121, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (122, N'SRC_VIEWS_WMS_BMS_MODULES_BMSBILLHMODAL1', N'B ms Bi ll HM od al1', '', 122, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (123, N'SRC_VIEWS_WMS_BMS_SUBTABLES_BMSBILLISUBTABLE', N'B ms Bi ll IS ub Ta bl e', '', 123, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (124, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTDETAILFORM', N'B ms Co st De ta il Fo rm', '', 124, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (125, N'SRC_VIEWS_WMS_BMS_BMSCOSTDETAILLIST', N'B ms Co st De ta il Li st', '', 125, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (126, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTDETAILMODAL', N'B ms Co st De ta il Mo da l', '', 126, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (127, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTFORM', N'B ms Co st Fo rm', '', 127, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (128, N'SRC_VIEWS_WMS_BMS_BMSCOSTLIST', N'B ms Co st Li st', '', 128, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (129, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTMODAL', N'B ms Co st Mo da l', '', 129, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (130, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTRULEHFORM', N'B ms Co st Ru le HF or m', '', 130, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (131, N'SRC_VIEWS_WMS_BMS_BMSCOSTRULEHLIST', N'B ms Co st Ru le HL is t', '', 131, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (132, N'SRC_VIEWS_WMS_BMS_BMSCOSTRULEHLISTBATCH', N'B ms Co st Ru le HL is tB at ch', '', 132, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (133, N'SRC_VIEWS_WMS_BMS_BMSCOSTRULEHLISTBATCH2', N'B ms Co st Ru le HL is tB at ch2', '', 133, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (134, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTRULEHLISTBATCHFORM', N'B ms Co st Ru le HL is tB at ch Fo rm', '', 134, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (135, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTRULEHLISTBATCHMODAL', N'B ms Co st Ru le HL is tB at ch Mo da l', '', 135, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (136, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTRULEHMODAL', N'B ms Co st Ru le HM od al', '', 136, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (137, N'SRC_VIEWS_WMS_BMS_SUBTABLES_BMSCOSTRULEISUBTABLE', N'B ms Co st Ru le IS ub Ta bl e', '', 137, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (138, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTSOURCEFORM', N'B ms Co st So ur ce Fo rm', '', 138, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (139, N'SRC_VIEWS_WMS_BMS_BMSCOSTSOURCELIST', N'B ms Co st So ur ce Li st', '', 139, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (140, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTSOURCEMODAL', N'B ms Co st So ur ce Mo da l', '', 140, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (141, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTSOURCEMODAL2', N'B ms Co st So ur ce Mo da l2', '', 141, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (142, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTTYPEFORM', N'B ms Co st Ty pe Fo rm', '', 142, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (143, N'SRC_VIEWS_WMS_BMS_BMSCOSTTYPELIST', N'B ms Co st Ty pe Li st', '', 143, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (144, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCOSTTYPEMODAL', N'B ms Co st Ty pe Mo da l', '', 144, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (145, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCSTYPEFORM', N'B ms Cs Ty pe Fo rm', '', 145, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (146, N'SRC_VIEWS_WMS_BMS_BMSCSTYPELIST', N'B ms Cs Ty pe Li st', '', 146, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (147, N'SRC_VIEWS_WMS_BMS_MODULES_BMSCSTYPEMODAL', N'B ms Cs Ty pe Mo da l', '', 147, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (148, N'SRC_VIEWS_WMS_BMS_MODULES_BMSFICOMPANYFORM', N'B ms Fi Co mp an yF or m', '', 148, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (149, N'SRC_VIEWS_WMS_BMS_BMSFICOMPANYLIST', N'B ms Fi Co mp an yL is t', '', 149, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (150, N'SRC_VIEWS_WMS_BMS_MODULES_BMSFICOMPANYMODAL', N'B ms Fi Co mp an yM od al', '', 150, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (151, N'SRC_VIEWS_WMS_BMS_MODULES_BMSINVOICEFORM', N'B ms In vo ic eF or m', '', 151, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (152, N'SRC_VIEWS_WMS_BMS_BMSINVOICELIST', N'B ms In vo ic eL is t', '', 152, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (153, N'SRC_VIEWS_WMS_BMS_MODULES_BMSINVOICEMODAL', N'B ms In vo ic eM od al', '', 153, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (154, N'SRC_VIEWS_WMS_BMS_MODULES_BMSINVOICEMODAL2', N'B ms In vo ic eM od al2', '', 154, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (155, N'SRC_VIEWS_WMS_BMS_MODULES_BMSPAYMENTFORM', N'B ms Pa ym en tF or m', '', 155, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (156, N'SRC_VIEWS_WMS_BMS_BMSPAYMENTLIST', N'B ms Pa ym en tL is t', '', 156, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (157, N'SRC_VIEWS_WMS_BMS_MODULES_BMSPAYMENTMODAL', N'B ms Pa ym en tM od al', '', 157, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (158, N'SRC_VIEWS_WMS_BMS_BUDGETLIST', N'b ud ge tL is t', '', 158, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (159, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIALLTASKIMFORM', N'B us iA ll Ta sk Im Fo rm', '', 159, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (160, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIALLTASKIMHISFORM', N'B us iA ll Ta sk Im Hi sF or m', '', 160, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (161, N'SRC_VIEWS_WMS_BUSI_BUSIALLTASKIMHISLIST', N'B us iA ll Ta sk Im Hi sL is t', '', 161, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (162, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIALLTASKIMHISMODAL', N'B us iA ll Ta sk Im Hi sM od al', '', 162, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (163, N'SRC_VIEWS_WMS_BUSI_BUSIALLTASKIMLIST', N'B us iA ll Ta sk Im Li st', '', 163, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (164, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIALLTASKIMMODAL', N'B us iA ll Ta sk Im Mo da l', '', 164, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (165, N'SRC_VIEWS_WMS_BUSI_SUBTABLES_BUSIALLTASKSUBTABLE', N'B us iA ll Ta sk Su bT ab le', '', 165, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (166, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIATTCHFORM', N'B us iA tt ch Fo rm', '', 166, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (167, N'SRC_VIEWS_WMS_BUSI_BUSIATTCHLIST', N'B us iA tt ch Li st', '', 167, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (168, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIATTCHMODAL', N'B us iA tt ch Mo da l', '', 168, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (169, N'SRC_VIEWS_WMS_BUSI_BUSIBAGGING', N'B us iB ag gi ng', '', 169, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (170, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIBINBINDFORM', N'B us iB in Bi nd Fo rm', '', 170, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (171, N'SRC_VIEWS_WMS_BUSI_BUSIBINBINDLIST', N'B us iB in Bi nd Li st', '', 171, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (172, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIBINBINDMODAL', N'B us iB in Bi nd Mo da l', '', 172, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (173, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSICARSEQFORM', N'B us iC ar Se qF or m', '', 173, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (174, N'SRC_VIEWS_WMS_BUSI_BUSICARSEQLIST', N'B us iC ar Se qL is t', '', 174, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (175, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSICARSEQMODAL', N'B us iC ar Se qM od al', '', 175, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (176, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSICARSEQMODAL2', N'B us iC ar Se qM od al2', '', 176, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (177, N'SRC_VIEWS_WMS_BUSI_BUSICARSEQTAB', N'B us iC ar Se qT ab', '', 177, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (178, N'SRC_VIEWS_WMS_BUSI_BUSICHANGEEXPRESS', N'B us iC ha ng eE xp re ss', '', 178, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (179, N'SRC_VIEWS_WMS_BUSI_SUBTABLES_BUSICHECKINFOSUBTABLE', N'B us iC he ck In fo Su bT ab le', '', 179, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (180, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSICHECKLOGFORM', N'B us iC he ck Lo gF or m', '', 180, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (181, N'SRC_VIEWS_WMS_BUSI_BUSICHECKLOGLIST', N'B us iC he ck Lo gL is t', '', 181, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (182, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSICHECKLOGMODAL', N'B us iC he ck Lo gM od al', '', 182, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (183, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIDAYPLANFORM', N'B us iD ay Pl an Fo rm', '', 183, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (184, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIDAYPLANFORM2', N'B us iD ay Pl an Fo rm2', '', 184, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (185, N'SRC_VIEWS_WMS_BUSI_BUSIDAYPLANLIST', N'B us iD ay Pl an Li st', '', 185, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (186, N'SRC_VIEWS_WMS_BUSI_BUSIDAYPLANLIST2', N'B us iD ay Pl an Li st2', '', 186, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (187, N'SRC_VIEWS_WMS_BUSI_BUSIDAYPLANLIST3', N'B us iD ay Pl an Li st3', '', 187, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (188, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIDAYPLANMODAL', N'B us iD ay Pl an Mo da l', '', 188, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (189, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIDAYPLANMODAL2', N'B us iD ay Pl an Mo da l2', '', 189, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (190, N'SRC_VIEWS_WMS_BUSI_BUSIDELIVERYRECEIPT', N'B us iD el iv er yR ec ei pt', '', 190, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (191, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIGDSCANLOGFORM', N'B us iG dS ca nL og Fo rm', '', 191, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (192, N'SRC_VIEWS_WMS_BUSI_BUSIGDSCANLOGLIST', N'B us iG dS ca nL og Li st', '', 192, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (193, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIGDSCANLOGMODAL', N'B us iG dS ca nL og Mo da l', '', 193, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (194, N'SRC_VIEWS_WMS_BUSI_BUSIGOODSAUDIT', N'B us iG oo ds Au di t', '', 194, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (195, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIGOODSAUDITFORM', N'B us iG oo ds Au di tF or m', '', 195, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (196, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIGOODSAUDITMODAL', N'B us iG oo ds Au di tM od al', '', 196, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (197, N'SRC_VIEWS_WMS_BUSI_SUBTABLES_BUSIIMBOXSUBTABLE', N'B us iI mB ox Su bT ab le', '', 197, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (198, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMDSFFORM', N'B us iI mD sf Fo rm', '', 198, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (199, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMFORM', N'B us iI mF or m', '', 199, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (200, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMGYSFORM', N'B us iI mG ys Fo rm', '', 200, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (201, N'SRC_VIEWS_WMS_BUSI_BUSIIMGYSLIST', N'B us iI mG ys Li st', '', 201, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (202, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMGYSMODAL', N'B us iI mG ys Mo da l', '', 202, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (203, N'SRC_VIEWS_WMS_BUSI_SUBTABLES_BUSIIMINFOSUBTABLE', N'B us iI mI nf oS ub Ta bl e', '', 203, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (204, N'SRC_VIEWS_WMS_BUSI_BUSIIMLIST', N'B us iI mL is t', '', 204, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (205, N'SRC_VIEWS_WMS_BUSI_BUSIIMLIST2', N'B us iI mL is t2', '', 205, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (206, N'SRC_VIEWS_WMS_BUSI_BUSIIMLISTDSF', N'B us iI mL is td sf', '', 206, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (207, N'SRC_VIEWS_WMS_BUSI_BUSIIMLISTZJC', N'B us iI mL is tz jc', '', 207, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (208, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMMODAL', N'B us iI mM od al', '', 208, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (209, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMMODAL1', N'B us iI mM od al1', '', 209, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (210, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMMODAL4', N'B us iI mM od al4', '', 210, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (211, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMMODALDSF', N'B us iI mM od al Ds f', '', 211, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (212, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMMODALZJC', N'B us iI mM od al Zj c', '', 212, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (213, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMOMLOGFORM', N'B us iI mO mL og Fo rm', '', 213, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (214, N'SRC_VIEWS_WMS_BUSI_BUSIIMOMLOGLIST', N'B us iI mO mL og Li st', '', 214, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (215, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMOMLOGMODAL', N'B us iI mO mL og Mo da l', '', 215, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (216, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMOMLOGMODAL__STYLE_DRAWER', N'B us iI mO mL og Mo da l  S ty le#D ra we r', '', 216, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (217, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMPOMODAL', N'B us iI mP oM od al', '', 217, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (218, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMREPAIRMODAL', N'B us iI mR ep ai rM od al', '', 218, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (219, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMWORKMODAL', N'B us iI mW or kM od al', '', 219, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (220, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMYUEKUMODAL', N'B us iI mY ue ku Mo da l', '', 220, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (221, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIIMZJCFORM', N'B us iI mZ jc Fo rm', '', 221, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (222, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSILADINGORDERFORM', N'B us iL ad in gO rd er Fo rm', '', 222, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (223, N'SRC_VIEWS_WMS_BUSI_BUSILADINGORDERLIST', N'B us iL ad in gO rd er Li st', '', 223, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (224, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSILADINGORDERMODAL', N'B us iL ad in gO rd er Mo da l', '', 224, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (225, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIMESJOINEPCFORM', N'B us iM es Jo in Ep cF or m', '', 225, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (226, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIMESJOINEPCFORM1', N'B us iM es Jo in Ep cF or m1', '', 226, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (227, N'SRC_VIEWS_WMS_BUSI_BUSIMESJOINEPCLIST', N'B us iM es Jo in Ep cL is t', '', 227, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (228, N'SRC_VIEWS_WMS_BUSI_BUSIMESJOINEPCLIST1', N'B us iM es Jo in Ep cL is t1', '', 228, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (229, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIMESJOINEPCMODAL', N'B us iM es Jo in Ep cM od al', '', 229, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (230, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIMESJOINEPCMODAL__STYLE_DRAWER', N'B us iM es Jo in Ep cM od al  S ty le#D ra we r', '', 230, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (231, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIMESJOINEPCMODAL1', N'B us iM es Jo in Ep cM od al1', '', 231, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (232, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIMESJOINEPCMODALLIST', N'B us iM es Jo in Ep cM od al Li st', '', 232, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (233, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIOMCKMODAL', N'B us iO mC kM od al', '', 233, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (234, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIOMFORM', N'B us iO mF or m', '', 234, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (235, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIOMFORM1', N'B us iO mF or m1', '', 235, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (236, N'SRC_VIEWS_WMS_BUSI_SUBTABLES_BUSIOMINFOSUBTABLE', N'B us iO mI nf oS ub Ta bl e', '', 236, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (237, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIOMKCMODAL', N'B us iO mK cM od al', '', 237, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (238, N'SRC_VIEWS_WMS_BUSI_BUSIOMLIST', N'B us iO mL is t', '', 238, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (239, N'SRC_VIEWS_WMS_BUSI_BUSIOMLIST1', N'B us iO mL is t1', '', 239, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (240, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIOMMODAL', N'B us iO mM od al', '', 240, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (241, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIOMMODAL1', N'B us iO mM od al1', '', 241, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (242, N'SRC_VIEWS_WMS_BUSI_BUSIOUTING', N'B us iO ut in g', '', 242, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (243, N'SRC_VIEWS_WMS_BUSI_BUSIPACK', N'B us iP ac k', '', 243, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (244, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIPANDIANCMPREFORM', N'B us iP an di an Cm pr eF or m', '', 244, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (245, N'SRC_VIEWS_WMS_BUSI_BUSIPANDIANCMPRELIST', N'B us iP an di an Cm pr eL is t', '', 245, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (246, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIPANDIANCMPREMODAL', N'B us iP an di an Cm pr eM od al', '', 246, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (247, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIPANDIANKCMODAL', N'B us iP an di an Kc Mo da l', '', 247, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (248, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIPICKUSERMODAL', N'B us iP ic kU se rM od al', '', 248, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (249, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIPLANFORM', N'B us iP la nF or m', '', 249, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (250, N'SRC_VIEWS_WMS_BUSI_BUSIPLANLIST', N'B us iP la nL is t', '', 250, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (251, N'SRC_VIEWS_WMS_BUSI_BUSIPLANLIST1', N'B us iP la nL is t1', '', 251, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (252, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIPLANMODAL', N'B us iP la nM od al', '', 252, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (253, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIPOHFORM', N'B us iP oH Fo rm', '', 253, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (254, N'SRC_VIEWS_WMS_BUSI_BUSIPOHLIST', N'B us iP oH Li st', '', 254, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (255, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIPOHMODAL', N'B us iP oH Mo da l', '', 255, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (256, N'SRC_VIEWS_WMS_BUSI_SUBTABLES_BUSIPOISUBTABLE', N'B us iP oI Su bT ab le', '', 256, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (257, N'SRC_VIEWS_WMS_BUSI_SUBTABLES_BUSIPROCESSINFOSUBTABLE', N'B us iP ro ce ss In fo Su bT ab le', '', 257, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (258, N'SRC_VIEWS_WMS_BUSI_BUSIPUTAWAY', N'B us iP ut aw ay', '', 258, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (259, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIPUTAWAYFORM', N'B us iP ut aw ay Fo rm', '', 259, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (260, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIPUTAWAYMODAL', N'B us iP ut aw ay Mo da l', '', 260, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (261, N'SRC_VIEWS_WMS_APS_SUBTABLES_BUSIQITAOITEM1SUBTABLE', N'B us iQ it ao It em1S ub Ta bl e', '', 261, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (262, N'SRC_VIEWS_WMS_APS_SUBTABLES_BUSIQITAOITEM2SUBTABLE', N'B us iQ it ao It em2S ub Ta bl e', '', 262, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (263, N'SRC_VIEWS_WMS_APS_MODULES_BUSIQITAOMAINFORM', N'B us iQ it ao Ma in Fo rm', '', 263, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (264, N'SRC_VIEWS_WMS_APS_BUSIQITAOMAINLIST', N'B us iQ it ao Ma in Li st', '', 264, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (265, N'SRC_VIEWS_WMS_APS_MODULES_BUSIQITAOMAINMODAL', N'B us iQ it ao Ma in Mo da l', '', 265, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (266, N'SRC_VIEWS_WMS_APS_MODULES_BUSIQTRESOURCEPLANFORM', N'B us iQ tR es ou rc eP la nF or m', '', 266, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (267, N'SRC_VIEWS_WMS_APS_BUSIQTRESOURCEPLANLIST', N'B us iQ tR es ou rc eP la nL is t', '', 267, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (268, N'SRC_VIEWS_WMS_APS_MODULES_BUSIQTRESOURCEPLANMODAL', N'B us iQ tR es ou rc eP la nM od al', '', 268, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (269, N'SRC_VIEWS_WMS_APS_MODULES_BUSIQTRESOURCEPLANMODAL__STYLE_DRAWER', N'B us iQ tR es ou rc eP la nM od al  S ty le#D ra we r', '', 269, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (270, N'SRC_VIEWS_WMS_APS_SUBTABLES_BUSIQTRESOURCEPLANSUBTABLE', N'B us iQ tR es ou rc eP la nS ub Ta bl e', '', 270, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (271, N'SRC_VIEWS_WMS_BUSI_BUSIQUALITYTEST', N'B us iQ ua li ty Te st', '', 271, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (272, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIRESOURCEPLANFORM', N'B us iR es ou rc eP la nF or m', '', 272, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (273, N'SRC_VIEWS_WMS_BUSI_BUSIRESOURCEPLANLIST', N'B us iR es ou rc eP la nL is t', '', 273, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (274, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIRESOURCEPLANMODAL', N'B us iR es ou rc eP la nM od al', '', 274, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (275, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIRESOURSEUSEFORM', N'B us iR es ou rs eU se Fo rm', '', 275, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (276, N'SRC_VIEWS_WMS_BUSI_BUSIRESOURSEUSELIST', N'B us iR es ou rs eU se Li st', '', 276, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (277, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIRESOURSEUSEMODAL', N'B us iR es ou rs eU se Mo da l', '', 277, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (278, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIRFIDINIFORM', N'B us iR fi dI ni Fo rm', '', 278, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (279, N'SRC_VIEWS_WMS_BUSI_BUSIRFIDINILIST', N'B us iR fi dI ni Li st', '', 279, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (280, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIRFIDINIMODAL', N'B us iR fi dI ni Mo da l', '', 280, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (281, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIRFIDINIMODAL__STYLE_DRAWER', N'B us iR fi dI ni Mo da l  S ty le#D ra we r', '', 281, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (282, N'SRC_VIEWS_WMS_BUSI_BUSIRISING', N'B us iR is in g', '', 282, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (283, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISCANGOODSFORM', N'B us iS ca nG oo ds Fo rm', '', 283, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (284, N'SRC_VIEWS_WMS_BUSI_BUSISCANGOODSLIST', N'B us iS ca nG oo ds Li st', '', 284, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (285, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISCANGOODSMODAL', N'B us iS ca nG oo ds Mo da l', '', 285, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (286, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISCANGOODSMODAL__STYLE_DRAWER', N'B us iS ca nG oo ds Mo da l  S ty le#D ra we r', '', 286, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (287, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISCANLOGFORM', N'B us iS ca nL og Fo rm', '', 287, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (288, N'SRC_VIEWS_WMS_BUSI_BUSISCANLOGLIST', N'B us iS ca nL og Li st', '', 288, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (289, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISCANLOGMODAL', N'B us iS ca nL og Mo da l', '', 289, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (290, N'SRC_VIEWS_WMS_BUSI_BUSISELL', N'B us iS el l', '', 290, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (291, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISHOUHUOCONFIRMFORM', N'B us iS ho uh uo Co nf ir mF or m', '', 291, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (292, N'SRC_VIEWS_WMS_BUSI_BUSISHOUHUOCONFIRMLIST', N'B us iS ho uh uo Co nf ir mL is t', '', 292, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (293, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISHOUHUOCONFIRMMODAL', N'B us iS ho uh uo Co nf ir mM od al', '', 293, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (294, N'SRC_VIEWS_WMS_BUSI_BUSISOLDOUT', N'B us iS ol dO ut', '', 294, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (295, N'SRC_VIEWS_WMS_BUSI_BUSISORTOUT', N'B us iS or tO ut', '', 295, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (296, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKFORM', N'B us iS to ck Fo rm', '', 296, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (297, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKFREEZEFORM', N'B us iS to ck Fr ee ze Fo rm', '', 297, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (298, N'SRC_VIEWS_WMS_BUSI_BUSISTOCKFREEZELIST', N'B us iS to ck Fr ee ze Li st', '', 298, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (299, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKFREEZEMODAL', N'B us iS to ck Fr ee ze Mo da l', '', 299, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (300, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKFREEZEMODAL1', N'B us iS to ck Fr ee ze Mo da l1', '', 300, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (301, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKFREEZEMODAL2', N'B us iS to ck Fr ee ze Mo da l2', '', 301, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (302, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKFREEZEMODALLWPDA', N'B us iS to ck Fr ee ze Mo da ll wp da', '', 302, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (303, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKHISFORM', N'B us iS to ck Hi sF or m', '', 303, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (304, N'SRC_VIEWS_WMS_BUSI_BUSISTOCKHISLIST', N'B us iS to ck Hi sL is t', '', 304, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (305, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKHISMODAL', N'B us iS to ck Hi sM od al', '', 305, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (306, N'SRC_VIEWS_WMS_BUSI_BUSISTOCKLIST', N'B us iS to ck Li st', '', 306, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (307, N'SRC_VIEWS_WMS_BUSI_BUSISTOCKLIST1', N'B us iS to ck Li st1', '', 307, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (308, N'SRC_VIEWS_WMS_BUSI_BUSISTOCKLIST2', N'B us iS to ck Li st2', '', 308, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (309, N'SRC_VIEWS_WMS_BUSI_BUSISTOCKLISTHLKQ', N'B us iS to ck Li st HL KQ', '', 309, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (310, N'SRC_VIEWS_WMS_BUSI_BUSISTOCKLISTHLKW', N'B us iS to ck Li st HL KW', '', 310, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (311, N'SRC_VIEWS_WMS_BUSI_BUSISTOCKLISTSCOPE', N'B us iS to ck Li st Sc op e', '', 311, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (312, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKMODAL', N'B us iS to ck Mo da l', '', 312, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (313, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKMODAL2', N'B us iS to ck Mo da l2', '', 313, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (314, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKMODAL3', N'B us iS to ck Mo da l3', '', 314, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (315, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKTHAWMODAL', N'B us iS to ck Th aw Mo da l', '', 315, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (316, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKTRIMLOGFORM', N'B us iS to ck Tr im Lo gF or m', '', 316, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (317, N'SRC_VIEWS_WMS_BUSI_BUSISTOCKTRIMLOGLIST', N'B us iS to ck Tr im Lo gL is t', '', 317, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (318, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSISTOCKTRIMLOGMODAL', N'B us iS to ck Tr im Lo gM od al', '', 318, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (319, N'SRC_VIEWS_WMS_BUSI_BUSITALLY', N'B us iT al ly', '', 319, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (320, N'SRC_VIEWS_WMS_BUSI_BUSITALLYING', N'B us iT al ly in g', '', 320, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (321, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITALLYINGFORM', N'B us iT al ly in gF or m', '', 321, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (322, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITALLYINGMODAL', N'B us iT al ly in gM od al', '', 322, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (323, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKFALIAOFORM', N'B us iT as kF al ia oF or m', '', 323, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (324, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKFALIAOHISFORM', N'B us iT as kF al ia oH is Fo rm', '', 324, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (325, N'SRC_VIEWS_WMS_BUSI_BUSITASKFALIAOHISLIST', N'B us iT as kF al ia oH is Li st', '', 325, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (326, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKFALIAOHISMODAL', N'B us iT as kF al ia oH is Mo da l', '', 326, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (327, N'SRC_VIEWS_WMS_BUSI_BUSITASKFALIAOLIST', N'B us iT as kF al ia oL is t', '', 327, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (328, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKFALIAOMODAL', N'B us iT as kF al ia oM od al', '', 328, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (329, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKFANBAOFORM', N'B us iT as kF an ba oF or m', '', 329, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (330, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKFANBAOHISFORM', N'B us iT as kF an ba oH is Fo rm', '', 330, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (331, N'SRC_VIEWS_WMS_BUSI_BUSITASKFANBAOHISLIST', N'B us iT as kF an ba oH is Li st', '', 331, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (332, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKFANBAOHISMODAL', N'B us iT as kF an ba oH is Mo da l', '', 332, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (333, N'SRC_VIEWS_WMS_BUSI_BUSITASKFANBAOLIST', N'B us iT as kF an ba oL is t', '', 333, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (334, N'SRC_VIEWS_WMS_BUSI_BUSITASKFANBAOLIST1', N'B us iT as kF an ba oL is t1', '', 334, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (335, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKFANBAOMODAL', N'B us iT as kF an ba oM od al', '', 335, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (336, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKGUIWEIFORM', N'B us iT as kG ui we iF or m', '', 336, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (337, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKGUIWEIHISFORM', N'B us iT as kG ui we iH is Fo rm', '', 337, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (338, N'SRC_VIEWS_WMS_BUSI_BUSITASKGUIWEIHISLIST', N'B us iT as kG ui we iH is Li st', '', 338, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (339, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKGUIWEIHISMODAL', N'B us iT as kG ui we iH is Mo da l', '', 339, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (340, N'SRC_VIEWS_WMS_BUSI_BUSITASKGUIWEILIST', N'B us iT as kG ui we iL is t', '', 340, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (341, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKGUIWEIMODAL', N'B us iT as kG ui we iM od al', '', 341, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (342, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKIMFORM', N'B us iT as kI mF or m', '', 342, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (343, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKIMHISFORM', N'B us iT as kI mH is Fo rm', '', 343, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (344, N'SRC_VIEWS_WMS_BUSI_BUSITASKIMHISLIST', N'B us iT as kI mH is Li st', '', 344, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (345, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKIMHISMODAL', N'B us iT as kI mH is Mo da l', '', 345, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (346, N'SRC_VIEWS_WMS_BUSI_BUSITASKIMLIST', N'B us iT as kI mL is t', '', 346, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (347, N'SRC_VIEWS_WMS_BUSI_BUSITASKIMLIST1', N'B us iT as kI mL is t1', '', 347, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (348, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKIMMODAL', N'B us iT as kI mM od al', '', 348, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (349, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIAGONGFORM', N'B us iT as kJ ia go ng Fo rm', '', 349, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (350, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIAGONGHISFORM', N'B us iT as kJ ia go ng Hi sF or m', '', 350, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (351, N'SRC_VIEWS_WMS_BUSI_BUSITASKJIAGONGHISLIST', N'B us iT as kJ ia go ng Hi sL is t', '', 351, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (352, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIAGONGHISMODAL', N'B us iT as kJ ia go ng Hi sM od al', '', 352, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (353, N'SRC_VIEWS_WMS_BUSI_BUSITASKJIAGONGLIST', N'B us iT as kJ ia go ng Li st', '', 353, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (354, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIAGONGMODAL', N'B us iT as kJ ia go ng Mo da l', '', 354, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (355, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIANYANFORM', N'B us iT as kJ ia ny an Fo rm', '', 355, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (356, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIANYANHISFORM', N'B us iT as kJ ia ny an Hi sF or m', '', 356, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (357, N'SRC_VIEWS_WMS_BUSI_BUSITASKJIANYANHISLIST', N'B us iT as kJ ia ny an Hi sL is t', '', 357, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (358, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIANYANHISMODAL', N'B us iT as kJ ia ny an Hi sM od al', '', 358, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (359, N'SRC_VIEWS_WMS_BUSI_BUSITASKJIANYANLIST', N'B us iT as kJ ia ny an Li st', '', 359, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (360, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIANYANMODAL', N'B us iT as kJ ia ny an Mo da l', '', 360, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (361, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIHEFORM', N'B us iT as kJ ih eF or m', '', 361, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (362, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIHEHISFORM', N'B us iT as kJ ih eH is Fo rm', '', 362, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (363, N'SRC_VIEWS_WMS_BUSI_BUSITASKJIHEHISLIST', N'B us iT as kJ ih eH is Li st', '', 363, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (364, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIHEHISMODAL', N'B us iT as kJ ih eH is Mo da l', '', 364, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (365, N'SRC_VIEWS_WMS_BUSI_BUSITASKJIHELIST', N'B us iT as kJ ih eL is t', '', 365, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (366, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIHEMODAL', N'B us iT as kJ ih eM od al', '', 366, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (367, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIPEIFORM', N'B us iT as kJ ip ei Fo rm', '', 367, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (368, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIPEIHISFORM', N'B us iT as kJ ip ei Hi sF or m', '', 368, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (369, N'SRC_VIEWS_WMS_BUSI_BUSITASKJIPEIHISLIST', N'B us iT as kJ ip ei Hi sL is t', '', 369, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (370, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIPEIHISMODAL', N'B us iT as kJ ip ei Hi sM od al', '', 370, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (371, N'SRC_VIEWS_WMS_BUSI_BUSITASKJIPEILIST', N'B us iT as kJ ip ei Li st', '', 371, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (372, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKJIPEIMODAL', N'B us iT as kJ ip ei Mo da l', '', 372, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (373, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKLOGFORM', N'B us iT as kL og Fo rm', '', 373, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (374, N'SRC_VIEWS_WMS_BUSI_BUSITASKLOGLIST', N'B us iT as kL og Li st', '', 374, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (375, N'SRC_VIEWS_WMS_BUSI_BUSITASKLOGLIST2', N'B us iT as kL og Li st2', '', 375, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (376, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKLOGMODAL', N'B us iT as kL og Mo da l', '', 376, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (377, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKPANDIANFORM', N'B us iT as kP an di an Fo rm', '', 377, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (378, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKPANDIANHISFORM', N'B us iT as kP an di an Hi sF or m', '', 378, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (379, N'SRC_VIEWS_WMS_BUSI_BUSITASKPANDIANHISLIST', N'B us iT as kP an di an Hi sL is t', '', 379, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (380, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKPANDIANHISMODAL', N'B us iT as kP an di an Hi sM od al', '', 380, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (381, N'SRC_VIEWS_WMS_BUSI_BUSITASKPANDIANLIST', N'B us iT as kP an di an Li st', '', 381, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (382, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKPANDIANMODAL', N'B us iT as kP an di an Mo da l', '', 382, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (383, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKSHANGJIAFORM', N'B us iT as kS ha ng ji aF or m', '', 383, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (384, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKSHANGJIAHISFORM', N'B us iT as kS ha ng ji aH is Fo rm', '', 384, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (385, N'SRC_VIEWS_WMS_BUSI_BUSITASKSHANGJIAHISLIST', N'B us iT as kS ha ng ji aH is Li st', '', 385, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (386, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKSHANGJIAHISMODAL', N'B us iT as kS ha ng ji aH is Mo da l', '', 386, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (387, N'SRC_VIEWS_WMS_BUSI_BUSITASKSHANGJIALIST', N'B us iT as kS ha ng ji aL is t', '', 387, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (388, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKSHANGJIAMODAL', N'B us iT as kS ha ng ji aM od al', '', 388, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (389, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKSHANGXIANFORM', N'B us iT as kS ha ng xi an Fo rm', '', 389, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (390, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKSHANGXIANHISFORM', N'B us iT as kS ha ng xi an Hi sF or m', '', 390, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (391, N'SRC_VIEWS_WMS_BUSI_BUSITASKSHANGXIANHISLIST', N'B us iT as kS ha ng xi an Hi sL is t', '', 391, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (392, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKSHANGXIANHISMODAL', N'B us iT as kS ha ng xi an Hi sM od al', '', 392, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (393, N'SRC_VIEWS_WMS_BUSI_BUSITASKSHANGXIANLIST', N'B us iT as kS ha ng xi an Li st', '', 393, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (394, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKSHANGXIANMODAL', N'B us iT as kS ha ng xi an Mo da l', '', 394, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (395, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKSHENGJUFORM', N'B us iT as kS he ng ju Fo rm', '', 395, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (396, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKSHENGJUHISFORM', N'B us iT as kS he ng ju Hi sF or m', '', 396, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (397, N'SRC_VIEWS_WMS_BUSI_BUSITASKSHENGJUHISLIST', N'B us iT as kS he ng ju Hi sL is t', '', 397, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (398, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKSHENGJUHISMODAL', N'B us iT as kS he ng ju Hi sM od al', '', 398, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (399, N'SRC_VIEWS_WMS_BUSI_BUSITASKSHENGJULIST', N'B us iT as kS he ng ju Li st', '', 399, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (400, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKSHENGJUMODAL', N'B us iT as kS he ng ju Mo da l', '', 400, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (401, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKYIKUFORM', N'B us iT as ky ik uF or m', '', 401, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (402, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKYIKUHISFORM', N'B us iT as ky ik uH is Fo rm', '', 402, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (403, N'SRC_VIEWS_WMS_BUSI_BUSITASKYIKUHISLIST', N'B us iT as ky ik uH is Li st', '', 403, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (404, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKYIKUHISMODAL', N'B us iT as ky ik uH is Mo da l', '', 404, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (405, N'SRC_VIEWS_WMS_BUSI_BUSITASKYIKULIST', N'B us iT as ky ik uL is t', '', 405, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (406, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKYIKUMODAL', N'B us iT as ky ik uM od al', '', 406, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (407, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKYUEKUHISFORM', N'B us iT as kY ue ku Hi sF or m', '', 407, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (408, N'SRC_VIEWS_WMS_BUSI_BUSITASKYUEKUHISLIST', N'B us iT as kY ue ku Hi sL is t', '', 408, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (409, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSITASKYUEKUHISMODAL', N'B us iT as kY ue ku Hi sM od al', '', 409, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (410, N'SRC_VIEWS_WMS_BUSI_BUSITOTALOMNBLIST', N'B us iT ot al Om NB Li st', '', 410, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (411, N'SRC_VIEWS_WMS_BUSI_SUBTABLES_BUSIUNNAOMALDEALSUBTABLE', N'B us iU nn ao ma lD ea lS ub Ta bl e', '', 411, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (412, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIUNNORMALFORM', N'B us iU nn or ma lF or m', '', 412, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (413, N'SRC_VIEWS_WMS_BUSI_BUSIUNNORMALLIST', N'B us iU nn or ma lL is t', '', 413, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (414, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIUNNORMALMODAL', N'B us iU nn or ma lM od al', '', 414, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (415, N'SRC_VIEWS_WMS_BUSI_BUSIWEIGH', N'B us iW ei gh', '', 415, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (416, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIWORKFORM', N'B us iW or kF or m', '', 416, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (417, N'SRC_VIEWS_WMS_BUSI_SUBTABLES_BUSIWORKINFOSUBTABLE', N'B us iW or kI nf oS ub Ta bl e', '', 417, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (418, N'SRC_VIEWS_WMS_BUSI_BUSIWORKLIST', N'B us iW or kL is t', '', 418, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (419, N'SRC_VIEWS_WMS_BUSI_SUBTABLES_BUSIWORKLOGINFOSUBTABLE', N'B us iW or kL og In fo Su bT ab le', '', 419, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (420, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIWORKMODAL', N'B us iW or kM od al', '', 420, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (421, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIXXSCANLOGFORM', N'B us iX xS ca nL og Fo rm', '', 421, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (422, N'SRC_VIEWS_WMS_BUSI_BUSIXXSCANLOGLIST', N'B us iX xS ca nL og Li st', '', 422, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (423, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIXXSCANLOGMODAL', N'B us iX xS ca nL og Mo da l', '', 423, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (424, N'SRC_VIEWS_WMS_BUSI_MODULES_BUSIYIKUMODAL', N'B us iY ik uM od al', '', 424, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (425, N'SRC_VIEWS_WMS_COMCONF_COMCONFCALCHART', N'C om co nf Ca lC ha rt', '', 425, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (426, N'SRC_VIEWS_WMS_COMCONF_MODULES_COMCONFCALFORM', N'C om co nf Ca lF or m', '', 426, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (427, N'SRC_VIEWS_WMS_COMCONF_COMCONFCALLIST', N'C om co nf Ca lL is t', '', 427, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (428, N'SRC_VIEWS_WMS_COMCONF_MODULES_COMCONFCALMODAL', N'C om co nf Ca lM od al', '', 428, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (429, N'SRC_VIEWS_WMS_COMCONF_MODULES_COMCONFMODFUNASFORM', N'C om co nf Mo df un As Fo rm', '', 429, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (430, N'SRC_VIEWS_WMS_COMCONF_COMCONFMODFUNASLIST', N'C om co nf Mo df un As Li st', '', 430, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (431, N'SRC_VIEWS_WMS_COMCONF_MODULES_COMCONFMODFUNASMODAL', N'C om co nf Mo df un As Mo da l', '', 431, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (432, N'SRC_VIEWS_WMS_COMCONF_MODULES_COMCONFMODFUNFORM', N'C om co nf Mo df un Fo rm', '', 432, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (433, N'SRC_VIEWS_WMS_COMCONF_COMCONFMODFUNLIST', N'C om co nf Mo df un Li st', '', 433, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (434, N'SRC_VIEWS_WMS_COMCONF_MODULES_COMCONFMODFUNMODAL', N'C om co nf Mo df un Mo da l', '', 434, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (435, N'SRC_VIEWS_WMS_COMCONF_MODULES_COMCONFMODULEFORM', N'C om co nf Mo du le Fo rm', '', 435, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (436, N'SRC_VIEWS_WMS_COMCONF_COMCONFMODULELIST', N'C om co nf Mo du le Li st', '', 436, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (437, N'SRC_VIEWS_WMS_COMCONF_MODULES_COMCONFMODULEMODAL', N'C om co nf Mo du le Mo da l', '', 437, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (438, N'SRC_VIEWS_WMS_COMCONF_MODULES_COMCONFSHIFTFORM', N'C om co nf Sh if tF or m', '', 438, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (439, N'SRC_VIEWS_WMS_COMCONF_COMCONFSHIFTLIST', N'C om co nf Sh if tL is t', '', 439, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (440, N'SRC_VIEWS_WMS_COMCONF_MODULES_COMCONFSHIFTMODAL', N'C om co nf Sh if tM od al', '', 440, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (441, N'SRC_VIEWS_WMS_CONFIG_MODULES_COMCONFWFFORM', N'C om co nf Wf Fo rm', '', 441, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (442, N'SRC_VIEWS_WMS_CONFIG_COMCONFWFLIST', N'C om co nf Wf Li st', '', 442, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (443, N'SRC_VIEWS_WMS_CONFIG_MODULES_COMCONFWFMODAL', N'C om co nf Wf Mo da l', '', 443, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (444, N'SRC_VIEWS_WMS_ANALYSIS_COMPREHENSIVEANALYSIS', N'C om pr eh en si ve An al ys is', '', 444, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (445, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFBINFORMEDFORM', N'C on fB in Fo rm ed Fo rm', '', 445, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (446, N'SRC_VIEWS_WMS_CONFIG_CONFBINFORMEDLIST', N'C on fB in Fo rm ed Li st', '', 446, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (447, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFBINFORMEDMODAL', N'C on fB in Fo rm ed Mo da l', '', 447, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (448, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFBINTYPEFORM', N'C on fB in Ty pe Fo rm', '', 448, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (449, N'SRC_VIEWS_WMS_CONFIG_CONFBINTYPELIST', N'C on fB in Ty pe Li st', '', 449, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (450, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFBINTYPEMODAL', N'C on fB in Ty pe Mo da l', '', 450, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (451, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFCHKUNITFORM', N'C on fC hk Un it Fo rm', '', 451, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (452, N'SRC_VIEWS_WMS_CONFIG_CONFCHKUNITLIST', N'C on fC hk Un it Li st', '', 452, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (453, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFCHKUNITMODAL', N'C on fC hk Un it Mo da l', '', 453, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (454, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFCODEFORM', N'C on fC od eF or m', '', 454, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (455, N'SRC_VIEWS_WMS_CONFIG_CONFCODELIST', N'C on fC od eL is t', '', 455, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (456, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFCODEMODAL', N'C on fC od eM od al', '', 456, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (457, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFDOORFORM', N'C on fD oo rF or m', '', 457, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (458, N'SRC_VIEWS_WMS_CONFIG_CONFDOORLIST', N'C on fD oo rL is t', '', 458, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (459, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFDOORMODAL', N'C on fD oo rM od al', '', 459, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (460, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFFACTORYFORM', N'C on fF ac to ry Fo rm', '', 460, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (461, N'SRC_VIEWS_WMS_CONFIG_CONFFACTORYLIST', N'C on fF ac to ry Li st', '', 461, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (462, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFFACTORYMODAL', N'C on fF ac to ry Mo da l', '', 462, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (463, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFMATSTORTYPEMARKEDFORM', N'C on fM at St or Ty pe Ma rk ed Fo rm', '', 463, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (464, N'SRC_VIEWS_WMS_CONFIG_CONFMATSTORTYPEMARKEDLIST', N'C on fM at St or Ty pe Ma rk ed Li st', '', 464, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (465, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFMATSTORTYPEMARKEDMODAL', N'C on fM at St or Ty pe Ma rk ed Mo da l', '', 465, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (466, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFMATSTORUNITMARKEDFORM', N'C on fM at St or Un it Ma rk ed Fo rm', '', 466, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (467, N'SRC_VIEWS_WMS_CONFIG_CONFMATSTORUNITMARKEDLIST', N'C on fM at St or Un it Ma rk ed Li st', '', 467, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (468, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFMATSTORUNITMARKEDMODAL', N'C on fM at St or Un it Ma rk ed Mo da l', '', 468, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (469, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFPICKUPFORM', N'C on fP ic kU pF or m', '', 469, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (470, N'SRC_VIEWS_WMS_CONFIG_CONFPICKUPLIST', N'C on fP ic kU pL is t', '', 470, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (471, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFPICKUPMODAL', N'C on fP ic kU pM od al', '', 471, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (472, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTORAREAFORM', N'C on fS to rA re aF or m', '', 472, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (473, N'SRC_VIEWS_WMS_CONFIG_CONFSTORAREALIST', N'C on fS to rA re aL is t', '', 473, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (474, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTORAREAMODAL', N'C on fS to rA re aM od al', '', 474, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (475, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTORTYPEFORM', N'C on fS to rT yp eF or m', '', 475, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (476, N'SRC_VIEWS_WMS_CONFIG_CONFSTORTYPELIST', N'C on fS to rT yp eL is t', '', 476, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (477, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTORTYPEMODAL', N'C on fS to rT yp eM od al', '', 477, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (478, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYBINTYPEFORM', N'C on fS tr at eg yB in Ty pe Fo rm', '', 478, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (479, N'SRC_VIEWS_WMS_CONFIG_CONFSTRATEGYBINTYPELIST', N'C on fS tr at eg yB in Ty pe Li st', '', 479, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (480, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYBINTYPEMODAL', N'C on fS tr at eg yB in Ty pe Mo da l', '', 480, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (481, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYGIORDERBYFORM', N'C on fS tr at eg yG iO rd er By Fo rm', '', 481, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (482, N'SRC_VIEWS_WMS_CONFIG_CONFSTRATEGYGIORDERBYLIST', N'C on fS tr at eg yG iO rd er By Li st', '', 482, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (483, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYGIORDERBYMODAL', N'C on fS tr at eg yG iO rd er By Mo da l', '', 483, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (484, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYGRORDERBYFORM', N'C on fS tr at eg yG rO rd er By Fo rm', '', 484, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (485, N'SRC_VIEWS_WMS_CONFIG_CONFSTRATEGYGRORDERBYLIST', N'C on fS tr at eg yG rO rd er By Li st', '', 485, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (486, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYGRORDERBYMODAL', N'C on fS tr at eg yG rO rd er By Mo da l', '', 486, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (487, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYSTORAREAFORM', N'C on fS tr at eg yS to rA re aF or m', '', 487, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (488, N'SRC_VIEWS_WMS_CONFIG_CONFSTRATEGYSTORAREALIST', N'C on fS tr at eg yS to rA re aL is t', '', 488, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (489, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYSTORAREAMODAL', N'C on fS tr at eg yS to rA re aM od al', '', 489, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (490, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYSTORUNITFORM', N'C on fS tr at eg yS to rU ni tF or m', '', 490, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (491, N'SRC_VIEWS_WMS_CONFIG_CONFSTRATEGYSTORUNITLIST', N'C on fS tr at eg yS to rU ni tL is t', '', 491, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (492, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYSTORUNITMODAL', N'C on fS tr at eg yS to rU ni tM od al', '', 492, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (493, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYWHFORM', N'C on fS tr at eg yW hF or m', '', 493, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (494, N'SRC_VIEWS_WMS_CONFIG_CONFSTRATEGYWHLIST', N'C on fS tr at eg yW hL is t', '', 494, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (495, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFSTRATEGYWHMODAL', N'C on fS tr at eg yW hM od al', '', 495, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (496, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFWAVEFORM', N'C on fW av eF or m', '', 496, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (497, N'SRC_VIEWS_WMS_CONFIG_CONFWAVELIST', N'C on fW av eL is t', '', 497, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (498, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFWAVEMODAL', N'C on fW av eM od al', '', 498, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (499, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFWHADDRFORM', N'C on fW hA dd rF or m', '', 499, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (500, N'SRC_VIEWS_WMS_CONFIG_CONFWHADDRLIST', N'C on fW hA dd rL is t', '', 500, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (501, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFWHADDRMODAL', N'C on fW hA dd rM od al', '', 501, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (502, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFWHCONTROLFORM', N'C on fW hC on tr ol Fo rm', '', 502, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (503, N'SRC_VIEWS_WMS_CONFIG_CONFWHCONTROLLIST', N'C on fW hC on tr ol Li st', '', 503, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (504, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFWHCONTROLMODAL', N'C on fW hC on tr ol Mo da l', '', 504, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (505, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFWHFORM', N'C on fW hF or m', '', 505, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (506, N'SRC_VIEWS_WMS_CONFIG_CONFWHLIST', N'C on fW hL is t', '', 506, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (507, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFWHMODAL', N'C on fW hM od al', '', 507, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (508, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFWHPICKFORM', N'C on fW hP ic kF or m', '', 508, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (509, N'SRC_VIEWS_WMS_CONFIG_CONFWHPICKLIST', N'C on fW hP ic kL is t', '', 509, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (510, N'SRC_VIEWS_WMS_CONFIG_MODULES_CONFWHPICKMODAL', N'C on fW hP ic kM od al', '', 510, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (511, N'SRC_VIEWS_WMS_CONT_MODULES_CONTMAINFORM', N'C on tM ai nF or m', '', 511, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (512, N'SRC_VIEWS_WMS_CONT_CONTMAINLIST', N'C on tM ai nL is t', '', 512, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (513, N'SRC_VIEWS_WMS_CONT_MODULES_CONTMAINMODAL', N'C on tM ai nM od al', '', 513, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (514, N'SRC_VIEWS_WMS_CONT_MODULES_CONTRELTYPEFORM', N'C on tR el Ty pe Fo rm', '', 514, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (515, N'SRC_VIEWS_WMS_CONT_CONTRELTYPELIST', N'C on tR el Ty pe Li st', '', 515, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (516, N'SRC_VIEWS_WMS_CONT_MODULES_CONTRELTYPEMODAL', N'C on tR el Ty pe Mo da l', '', 516, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (517, N'SRC_VIEWS_WMS_CONT_MODULES_CONTTYPEFORM', N'C on tT yp eF or m', '', 517, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (518, N'SRC_VIEWS_WMS_CONT_CONTTYPELIST', N'C on tT yp eL is t', '', 518, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (519, N'SRC_VIEWS_WMS_CONT_MODULES_CONTTYPEMODAL', N'C on tT yp eM od al', '', 519, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (520, N'SRC_VIEWS_WMS_CONT_MODULES_CONTYJRULEFORM', N'C on tY jR ul eF or m', '', 520, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (521, N'SRC_VIEWS_WMS_CONT_CONTYJRULELIST', N'C on tY jR ul eL is t', '', 521, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (522, N'SRC_VIEWS_WMS_CONT_MODULES_CONTYJRULEMODAL', N'C on tY jR ul eM od al', '', 522, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (523, N'SRC_VIEWS_WMS_BMS_MODULES_COPYMODAL', N'C op yM od al', '', 523, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (524, N'SRC_VIEWS_WMS_BUSI_MODULES_DATACOMPARISON', N'D at aC om pa ri so n', '', 524, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (525, N'SRC_VIEWS_WMS_DATAREPORT_DATAREPORTNARULIST', N'D at aR ep or tN ar uL is t', '', 525, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (526, N'SRC_VIEWS_WMS_DATAREPORT_MODULES_DATAREPORTNARUMODAL', N'D at aR ep or tN ar uM od al', '', 526, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (527, N'SRC_VIEWS_WMS_DATAREPORT_MODULES_DATAREPORTNARUMODAL1', N'D at aR ep or tN ar uM od al1', '', 527, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (528, N'SRC_VIEWS_WMS_DATAREPORT_DATAREPORTNIXIANGLIST', N'D at aR ep or tN ix ia ng Li st', '', 528, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (529, N'SRC_VIEWS_WMS_DATAREPORT_MODULES_DATAREPORTNIXIANGMODAL', N'D at aR ep or tN ix ia ng Mo da l', '', 529, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (530, N'SRC_VIEWS_WMS_DATAREPORT_DATAREPORTPANDIANLIST', N'D at aR ep or tP an di an Li st', '', 530, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (531, N'SRC_VIEWS_WMS_DATAREPORT_MODULES_DATAREPORTPANDIANMODAL', N'D at aR ep or tP an di an Mo da l', '', 531, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (532, N'SRC_VIEWS_WMS_DATAREPORT_DATAREPORTSHANGXIANLIST', N'D at aR ep or tS ha ng xi an Li st', '', 532, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (533, N'SRC_VIEWS_WMS_DATAREPORT_MODULES_DATAREPORTSHANGXIANMODAL', N'D at aR ep or tS ha ng xi an Mo da l', '', 533, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (534, N'SRC_VIEWS_WMS_DATAREPORT_MODULES_DATAREPORTSONGJIANFANKUMODAL', N'D at aR ep or tS on gj ia nF an ku Mo da l', '', 534, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (535, N'SRC_VIEWS_WMS_DATAREPORT_DATAREPORTSONGJIANLIST', N'D at aR ep or tS on gj ia nL is t', '', 535, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (536, N'SRC_VIEWS_WMS_DATAREPORT_MODULES_DATAREPORTSONGJIANMODAL', N'D at aR ep or tS on gj ia nM od al', '', 536, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (537, N'SRC_VIEWS_WMS_BUSI_MODULES_DELIVERYRECEIPTPRINT', N'D el iv er yR ec ei pt Pr in t', '', 537, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (538, N'SRC_VIEWS_WMS_ANALYSIS_DEMANDFORECASTANALYSIS', N'D em an dF or ec as tA na ly si s', '', 538, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (539, N'SRC_VIEWS_WMS_ANALYSIS_DEVICEUTILIZATIONANALYSIS', N'D ev ic eU ti li za ti on An al ys is', '', 539, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (540, N'SRC_VIEWS_WMS_DI_MODULES_DIITDSFORM', N'D iI tD sF or m', '', 540, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (541, N'SRC_VIEWS_WMS_DI_DIITDSLIST', N'D iI tD sL is t', '', 541, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (542, N'SRC_VIEWS_WMS_DI_MODULES_DIITDSMODAL', N'D iI tD sM od al', '', 542, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (543, N'SRC_VIEWS_WMS_DI_MODULES_DIITLOGFORM', N'D iI tL og Fo rm', '', 543, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (544, N'SRC_VIEWS_WMS_DI_DIITLOGLIST', N'D iI tL og Li st', '', 544, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (545, N'SRC_VIEWS_WMS_DI_MODULES_DIITLOGMODAL', N'D iI tL og Mo da l', '', 545, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (546, N'SRC_VIEWS_WMS_DI_MODULES_DIITMETHODFORM', N'D iI tM et ho dF or m', '', 546, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (547, N'SRC_VIEWS_WMS_DI_DIITMETHODLIST', N'D iI tM et ho dL is t', '', 547, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (548, N'SRC_VIEWS_WMS_DI_MODULES_DIITMETHODMODAL', N'D iI tM et ho dM od al', '', 548, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (549, N'SRC_VIEWS_WMS_DI_MODULES_DIITRULEFORM', N'D iI tR ul eF or m', '', 549, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (550, N'SRC_VIEWS_WMS_DI_DIITRULELIST', N'D iI tR ul eL is t', '', 550, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (551, N'SRC_VIEWS_WMS_DI_MODULES_DIITRULEMODAL', N'D iI tR ul eM od al', '', 551, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (552, N'SRC_VIEWS_WMS_BUSI_MODULES_GOODSNUMBERSCAN', N'g oo ds Nu mb er Sc an', '', 552, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (553, N'SRC_VIEWS_WMS_BUSI_MODULES_HISLISTPUSH', N'h is Li st Pu sh', '', 553, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (554, N'SRC_VIEWS_WMS_BUSI_HLBINGOODSSTOCKLIST', N'H lB in Go od sS to ck Li st', '', 554, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (555, N'SRC_VIEWS_WMS_BUSI_HLBUSIALLTASKIMHISLIST', N'H lB us iA ll Ta sk Im Hi sL is t', '', 555, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (556, N'SRC_VIEWS_WMS_BUSI_HLBUSIALLTASKIMIMHISLIST', N'H lB us iA ll Ta sk Im Im Hi sL is t', '', 556, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (557, N'SRC_VIEWS_WMS_BUSI_MODULES_HLBUSIOMPANDIANFORM', N'H lB us iO mP an Di an Fo rm', '', 557, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (558, N'SRC_VIEWS_WMS_BUSI_HLBUSIOMPANDIANLIST', N'H lB us iO mP an Di an Li st', '', 558, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (559, N'SRC_VIEWS_WMS_BUSI_MODULES_HLBUSIOMPANDIANMODAL', N'H lB us iO mP an Di an Mo da l', '', 559, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (560, N'SRC_VIEWS_WMS_BUSI_HLBUSISTOCKGOODSGROUPLIST', N'H lB us iS to ck Go od sG ro up Li st', '', 560, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (561, N'SRC_VIEWS_WMS_BUSI_HLVXPGKQKCLIST', N'H lV Xp gk qk cL is t', '', 561, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (562, N'SRC_VIEWS_WMS_BUSI_VEHICLE_LEDGERMANAG_INDEX', N'i nd ex', '', 562, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (563, N'SRC_VIEWS_WMS_BUSI_VEHICLE_CONTAINERMANAG_INDEX', N'i nd ex', '', 563, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (564, N'SRC_VIEWS_WMS_BUSI_VEHICLE_CONTAINERMANAG_MODULES_INDEX', N'i nd ex', '', 564, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (565, N'SRC_VIEWS_WMS_BUSI_VEHICLE_LEDGERMANAG_MODULES_INDEX', N'i nd ex', '', 565, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (566, N'SRC_VIEWS_WMS_LWCHART_LWBILARGESIZE', N'l wB Il ar ge Si ze', '', 566, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (567, N'SRC_VIEWS_WMS_MODELING_MODELING', N'm od el in g', '', 567, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (568, N'SRC_VIEWS_WMS_BMS_MODULES_MYCHECKBOX', N'm yC he ck bo x', '', 568, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (569, N'SRC_VIEWS_WMS_BMS_MODULES_MYTABLE', N'm yT ab le', '', 569, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (570, N'SRC_VIEWS_WMS_BUSI_MODULES_OMSORDERDEALFORM', N'O ms Or de rD ea lF or m', '', 570, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (571, N'SRC_VIEWS_WMS_BUSI_MODULES_OMSORDERDEALMODAL', N'O ms Or de rD ea lM od al', '', 571, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (572, N'SRC_VIEWS_WMS_BUSI_MODULES_OMSOUTPUTORDERFORM', N'O ms Ou tp ut Or de rF or m', '', 572, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (573, N'SRC_VIEWS_WMS_BUSI_MODULES_OMSOUTPUTORDERMODAL', N'O ms Ou tp ut Or de rM od al', '', 573, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (574, N'SRC_VIEWS_WMS_LC_OPERATEGUIDANCE', N'O pe ra te Gu id an ce', '', 574, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (575, N'SRC_VIEWS_WMS_OT_MODULES_OTCONTTASKFORM', N'O tC on tT as kF or m', '', 575, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (576, N'SRC_VIEWS_WMS_OT_OTCONTTASKLIST', N'O tC on tT as kL is t', '', 576, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (577, N'SRC_VIEWS_WMS_OT_MODULES_OTCONTTASKMODAL', N'O tC on tT as kM od al', '', 577, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (578, N'SRC_VIEWS_WMS_OT_MODULES_OTCONTTASKOPERFORM', N'O tC on tT as kO pe rF or m', '', 578, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (579, N'SRC_VIEWS_WMS_OT_OTCONTTASKOPERLIST', N'O tC on tT as kO pe rL is t', '', 579, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (580, N'SRC_VIEWS_WMS_OT_MODULES_OTCONTTASKOPERMODAL', N'O tC on tT as kO pe rM od al', '', 580, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (581, N'SRC_VIEWS_WMS_OT_MODULES_OTINSPRECORDFORM', N'O tI ns pR ec or dF or m', '', 581, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (582, N'SRC_VIEWS_WMS_OT_OTINSPRECORDLIST', N'O tI ns pR ec or dL is t', '', 582, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (583, N'SRC_VIEWS_WMS_OT_MODULES_OTINSPRECORDMODAL', N'O tI ns pR ec or dM od al', '', 583, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (584, N'SRC_VIEWS_WMS_OT_MODULES_OTINSPRECORDSONMODAL', N'O tI ns pR ec or dS on Mo da l', '', 584, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (585, N'SRC_VIEWS_WMS_OT_MODULES_OTINSPRULEFORM', N'O tI ns pR ul eF or m', '', 585, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (586, N'SRC_VIEWS_WMS_OT_OTINSPRULELIST', N'O tI ns pR ul eL is t', '', 586, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (587, N'SRC_VIEWS_WMS_OT_MODULES_OTINSPRULEMODAL', N'O tI ns pR ul eM od al', '', 587, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (588, N'SRC_VIEWS_WMS_OT_MODULES_OTINSPRULESONMODAL', N'O tI ns pR ul eS on Mo da l', '', 588, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (589, N'SRC_VIEWS_WMS_OT_MODULES_OTLYNGREASONFORM', N'O tL yN gr ea so nF or m', '', 589, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (590, N'SRC_VIEWS_WMS_OT_OTLYNGREASONLIST', N'O tL yN gr ea so nL is t', '', 590, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (591, N'SRC_VIEWS_WMS_OT_MODULES_OTLYNGREASONMODAL', N'O tL yN gr ea so nM od al', '', 591, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (592, N'SRC_VIEWS_WMS_OT_MODULES_OTLYOPERFORM', N'O tL yO pe rF or m', '', 592, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (593, N'SRC_VIEWS_WMS_OT_OTLYOPERLIST', N'O tL yO pe rL is t', '', 593, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (594, N'SRC_VIEWS_WMS_OT_MODULES_OTLYOPERMODAL', N'O tL yO pe rM od al', '', 594, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (595, N'SRC_VIEWS_WMS_OT_MODULES_OTLYRELDEPFORM', N'O tL yR el de pF or m', '', 595, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (596, N'SRC_VIEWS_WMS_OT_OTLYRELDEPLIST', N'O tL yR el de pL is t', '', 596, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (597, N'SRC_VIEWS_WMS_OT_MODULES_OTLYRELDEPMODAL', N'O tL yR el de pM od al', '', 597, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (598, N'SRC_VIEWS_WMS_OT_MODULES_OTLYSCRAPFORM', N'O tL yS cr ap Fo rm', '', 598, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (599, N'SRC_VIEWS_WMS_OT_OTLYSCRAPLIST', N'O tL yS cr ap Li st', '', 599, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (600, N'SRC_VIEWS_WMS_OT_MODULES_OTLYSCRAPMODAL', N'O tL yS cr ap Mo da l', '', 600, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (601, N'SRC_VIEWS_WMS_OT_MODULES_OTLYTASKFORM', N'O tL yT as kF or m', '', 601, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (602, N'SRC_VIEWS_WMS_OT_OTLYTASKLIST', N'O tL yT as kL is t', '', 602, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (603, N'SRC_VIEWS_WMS_OT_MODULES_OTLYTASKMODAL', N'O tL yT as kM od al', '', 603, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (604, N'SRC_VIEWS_WMS_OT_MODULES_OTMACAREAFORM', N'O tM ac Ar ea Fo rm', '', 604, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (605, N'SRC_VIEWS_WMS_OT_OTMACAREALIST', N'O tM ac Ar ea Li st', '', 605, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (606, N'SRC_VIEWS_WMS_OT_MODULES_OTMACAREAMODAL', N'O tM ac Ar ea Mo da l', '', 606, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (607, N'SRC_VIEWS_WMS_OT_MODULES_OTMACNGREASONFORM', N'O tM ac Ng re as on Fo rm', '', 607, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (608, N'SRC_VIEWS_WMS_OT_OTMACNGREASONLIST', N'O tM ac Ng re as on Li st', '', 608, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (609, N'SRC_VIEWS_WMS_OT_MODULES_OTMACNGREASONMODAL', N'O tM ac Ng re as on Mo da l', '', 609, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (610, N'SRC_VIEWS_WMS_OT_MODULES_OTMACOPERITEMFORM', N'O tM ac Op er It em Fo rm', '', 610, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (611, N'SRC_VIEWS_WMS_OT_OTMACOPERITEMLIST', N'O tM ac Op er It em Li st', '', 611, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (612, N'SRC_VIEWS_WMS_OT_MODULES_OTMACOPERITEMMODAL', N'O tM ac Op er It em Mo da l', '', 612, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (613, N'SRC_VIEWS_WMS_OT_MODULES_OTMACTASKFORM', N'O tM ac Ta sk Fo rm', '', 613, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (614, N'SRC_VIEWS_WMS_OT_OTMACTASKLIST', N'O tM ac Ta sk Li st', '', 614, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (615, N'SRC_VIEWS_WMS_OT_MODULES_OTMACTASKMODAL', N'O tM ac Ta sk Mo da l', '', 615, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (616, N'SRC_VIEWS_WMS_OT_MODULES_OTMACTASKOPERFORM', N'O tM ac Ta sk Op er Fo rm', '', 616, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (617, N'SRC_VIEWS_WMS_OT_OTMACTASKOPERLIST', N'O tM ac Ta sk Op er Li st', '', 617, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (618, N'SRC_VIEWS_WMS_OT_MODULES_OTMACTASKOPERMODAL', N'O tM ac Ta sk Op er Mo da l', '', 618, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (619, N'SRC_VIEWS_WMS_OT_MODULES_OTRECHECKITEMFORM', N'O tR ec he ck It em Fo rm', '', 619, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (620, N'SRC_VIEWS_WMS_OT_OTRECHECKITEMLIST', N'O tR ec he ck It em Li st', '', 620, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (621, N'SRC_VIEWS_WMS_OT_MODULES_OTRECHECKITEMMODAL', N'O tR ec he ck It em Mo da l', '', 621, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (622, N'SRC_VIEWS_WMS_OT_MODULES_OTRECHECKTASKFORM', N'O tR ec he ck Ta sk Fo rm', '', 622, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (623, N'SRC_VIEWS_WMS_OT_OTRECHECKTASKLIST', N'O tR ec he ck Ta sk Li st', '', 623, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (624, N'SRC_VIEWS_WMS_OT_MODULES_OTRECHECKTASKMODAL', N'O tR ec he ck Ta sk Mo da l', '', 624, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (625, N'SRC_VIEWS_WMS_ANALYSIS_PACKAGEOPTIMIZATION', N'P ac ka ge Op ti mi za ti on', '', 625, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (626, N'SRC_VIEWS_WMS_BASE_POSITIONSFIGURE', N'P os it io ns Fi gu re', '', 626, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (627, N'SRC_VIEWS_WMS_BUSI_MODULES_PRINTBUSISTOCKHLKQLIST', N'P ri nt Bu si St oc kH LK QL is t', '', 627, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (628, N'SRC_VIEWS_WMS_BUSI_MODULES_PRINTBUSISTOCKHLKWLIST', N'P ri nt Bu si St oc kH LK WL is t', '', 628, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (629, N'SRC_VIEWS_WMS_BUSI_MODULES_PRINTBUSISTOCKLIST', N'P ri nt Bu si St oc kL is t', '', 629, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (630, N'SRC_VIEWS_WMS_BUSI_MODULES_PRINTCPRKD', N'p ri nt CP RK D', '', 630, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (631, N'SRC_VIEWS_WMS_BUSI_MODULES_PRINTHLBUSISTOCKGOODSGROUPLIST', N'P ri nt Hl Bu si St oc kG oo ds Gr ou pL is t', '', 631, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (632, N'SRC_VIEWS_WMS_PRINT_MODULES_PRINTLOGFORM', N'P ri nt Lo gF or m', '', 632, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (633, N'SRC_VIEWS_WMS_PRINT_PRINTLOGLIST', N'P ri nt Lo gL is t', '', 633, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (634, N'SRC_VIEWS_WMS_PRINT_MODULES_PRINTLOGMODAL', N'P ri nt Lo gM od al', '', 634, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (635, N'SRC_VIEWS_WMS_BUSI_MODULES_PRINTMULTIMODAL', N'p ri nt Mu lt iM od al', '', 635, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (636, N'SRC_VIEWS_WMS_BUSI_MODULES_PRINTMULTIMODAL1', N'p ri nt Mu lt iM od al1', '', 636, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (637, N'SRC_VIEWS_WMS_BUSI_MODULES_PRINTPD', N'p ri nt PD', '', 637, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (638, N'SRC_VIEWS_WMS_PRINT_MODULES_PRINTSERVERFORM', N'P ri nt Se rv er Fo rm', '', 638, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (639, N'SRC_VIEWS_WMS_PRINT_PRINTSERVERLIST', N'P ri nt Se rv er Li st', '', 639, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (640, N'SRC_VIEWS_WMS_PRINT_MODULES_PRINTSERVERMODAL', N'P ri nt Se rv er Mo da l', '', 640, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (641, N'SRC_VIEWS_WMS_PRINT_MODULES_PRINTTEMPFORM', N'P ri nt Te mp Fo rm', '', 641, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (642, N'SRC_VIEWS_WMS_PRINT_PRINTTEMPLIST', N'P ri nt Te mp Li st', '', 642, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (643, N'SRC_VIEWS_WMS_PRINT_MODULES_PRINTTEMPMODAL', N'P ri nt Te mp Mo da l', '', 643, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (644, N'SRC_VIEWS_WMS_BUSI_MODULES_PRINTVXPGKQKCLIST', N'P ri nt VX pg kq kc Li st', '', 644, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (645, N'SRC_VIEWS_WMS_BMS_PROFITANALYSIS', N'p ro fi tA na ly si s', '', 645, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (646, N'SRC_VIEWS_WMS_PZ_MODULES_PZFLOWFORM', N'P zF lo wF or m', '', 646, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (647, N'SRC_VIEWS_WMS_PZ_PZFLOWLIST', N'P zF lo wL is t', '', 647, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (648, N'SRC_VIEWS_WMS_PZ_MODULES_PZFLOWMODAL', N'P zF lo wM od al', '', 648, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (649, N'SRC_VIEWS_WMS_PZ_SUBTABLES_PZFLOWTASKSUBTABLE', N'P zF lo wT as kS ub Ta bl e', '', 649, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (650, N'SRC_VIEWS_WMS_BMS_RECONCILIATIONLIST', N'r ec on ci li at io nL is t', '', 650, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (651, N'SRC_VIEWS_WMS_REPO_REPORTFALIAOLIST', N'R ep or tF al ia oL is t', '', 651, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (652, N'SRC_VIEWS_WMS_REPO_REPORTFANBAOLIST', N'R ep or tF an ba oL is t', '', 652, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (653, N'SRC_VIEWS_WMS_REPO_REPORTJIHUALIST', N'R ep or tj ih ua Li st', '', 653, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (654, N'SRC_VIEWS_WMS_REPO_MODULES_REPORTJIHUAMODAL', N'R ep or tJ ih ua Mo da l', '', 654, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (655, N'SRC_VIEWS_WMS_REPO_MODULES_REPORTJIHUAMODAL1', N'R ep or tJ ih ua Mo da l1', '', 655, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (656, N'SRC_VIEWS_WMS_REPO_REPORTJIPEILIST', N'R ep or tJ ip ei Li st', '', 656, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (657, N'SRC_VIEWS_WMS_REPO_REPORTNARULIST', N'R ep or tN ar uL is t', '', 657, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (658, N'SRC_VIEWS_WMS_REPO_REPORTSHANGJIALIST', N'R ep or tS ha ng ji aL is t', '', 658, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (659, N'SRC_VIEWS_WMS_REPO_REPORTSHANGXIANLIST', N'R ep or tS ha ng xi an Li st', '', 659, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (660, N'SRC_VIEWS_WMS_REPO_REPORTSTOCKHISLIST', N'R ep or tS to ck Hi sL is t', '', 660, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (661, N'SRC_VIEWS_WMS_REPO_REPORTSTOCKHISLWLIST', N'R ep or tS to ck Hi sl wL is t', '', 661, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (662, N'SRC_VIEWS_WMS_REPO_REPORTTASKHISLIST', N'R ep or tT as kH is Li st', '', 662, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (663, N'SRC_VIEWS_WMS_REPO_MODULES_REPORTTOTALIMMODAL', N'R ep or tT ot al Im Mo da l', '', 663, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (664, N'SRC_VIEWS_WMS_REPO_REPORTTOTALLIST', N'R ep or tT ot al Li st', '', 664, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (665, N'SRC_VIEWS_WMS_REPO_REPORTTOTALLIST1', N'R ep or tT ot al Li st1', '', 665, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (666, N'SRC_VIEWS_WMS_REPO_MODULES_REPORTTOTALLYMODAL', N'R ep or tT ot al Ly Mo da l', '', 666, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (667, N'SRC_VIEWS_WMS_REPO_MODULES_REPORTTOTALOMMODAL', N'R ep or tT ot al Om Mo da l', '', 667, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (668, N'SRC_VIEWS_WMS_REPO_MODULES_REPORTTOTALTASKMODAL', N'R ep or tT ot al Ta sk Mo da l', '', 668, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (669, N'SRC_VIEWS_WMS_REPO_MODULES_REPORTTOTALTZMODAL', N'R ep or tT ot al Tz Mo da l', '', 669, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (670, N'SRC_VIEWS_WMS_REPO_MODULES_REPORTTOTALYKMODAL', N'R ep or tT ot al Yk Mo da l', '', 670, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (671, N'SRC_VIEWS_WMS_SPS_MODULES_SPSAGVADDRFORM', N'S ps Ag vA dd rF or m', '', 671, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (672, N'SRC_VIEWS_WMS_SPS_SPSAGVADDRLIST', N'S ps Ag vA dd rL is t', '', 672, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (673, N'SRC_VIEWS_WMS_SPS_MODULES_SPSAGVADDRMODAL', N'S ps Ag vA dd rM od al', '', 673, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (674, N'SRC_VIEWS_WMS_SPS_MODULES_SPSAGVADDRMODAL__STYLE_DRAWER', N'S ps Ag vA dd rM od al  S ty le#D ra we r', '', 674, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (675, N'SRC_VIEWS_WMS_SPS_MODULES_SPSBINDINGAGVFORM', N'S ps Bi nd in gA gv Fo rm', '', 675, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (676, N'SRC_VIEWS_WMS_SPS_SPSBINDINGAGVLIST', N'S ps Bi nd in gA gv Li st', '', 676, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (677, N'SRC_VIEWS_WMS_SPS_MODULES_SPSBINDINGAGVMODAL', N'S ps Bi nd in gA gv Mo da l', '', 677, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (678, N'SRC_VIEWS_WMS_SPS_MODULES_SPSBINDINGAGVMODAL__STYLE_DRAWER', N'S ps Bi nd in gA gv Mo da l  S ty le#D ra we r', '', 678, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (679, N'SRC_VIEWS_WMS_SPS_MODULES_SPSDEVICEFORM', N'S ps De vi ce Fo rm', '', 679, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (680, N'SRC_VIEWS_WMS_SPS_SPSDEVICELIST', N'S ps De vi ce Li st', '', 680, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (681, N'SRC_VIEWS_WMS_SPS_MODULES_SPSDEVICEMODAL', N'S ps De vi ce Mo da l', '', 681, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (682, N'SRC_VIEWS_WMS_SPS_MODULES_SPSDEVICEMODAL__STYLE_DRAWER', N'S ps De vi ce Mo da l  S ty le#D ra we r', '', 682, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (683, N'SRC_VIEWS_WMS_SPS_MODULES_SPSMESSAGEFORM', N'S ps Me ss ag eF or m', '', 683, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (684, N'SRC_VIEWS_WMS_SPS_SPSMESSAGELIST', N'S ps Me ss ag eL is t', '', 684, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (685, N'SRC_VIEWS_WMS_SPS_MODULES_SPSMESSAGEMODAL', N'S ps Me ss ag eM od al', '', 685, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (686, N'SRC_VIEWS_WMS_SPS_MODULES_SPSMESSAGEMODAL__STYLE_DRAWER', N'S ps Me ss ag eM od al  S ty le#D ra we r', '', 686, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (687, N'SRC_VIEWS_WMS_REPORT_STATEMENT', N'S ta te me nt', '', 687, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (688, N'SRC_VIEWS_WMS_ANALYSIS_STOCKHEALTHSCOREANALYSIS', N'S to ck He al th Sc or eA na ly si s', '', 688, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (689, N'SRC_VIEWS_WMS_BUSI_MODULES_SXBUSISTOCKSN', N'S XB us iS to ck SN', '', 689, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (690, N'SRC_VIEWS_WMS_BUSI_SXBUSIwarehouseCodeZTLIST', N'S XB us iW hN oz tL is t', '', 690, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (691, N'SRC_VIEWS_WMS_BUSI_SXBUSIYCKXLHLIST', N'S XB us iY ck Xl hL is t', '', 691, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (692, N'SRC_VIEWS_WMS_BUSI_SXCBBUSISTOCKLIST', N'S XC BB us iS to ck Li st', '', 692, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (693, N'SRC_VIEWS_WMS_BUSI_SXONLINEFIVELIST', N'S XO nl in eF iv eL is t', '', 693, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (694, N'SRC_VIEWS_WMS_BUSI_SXONLINEFOURLIST', N'S XO nl in eF ou rL is t', '', 694, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (695, N'SRC_VIEWS_WMS_BUSI_SXONLINEONEKLIST', N'S XO nl in eO ne kL is t', '', 695, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (696, N'SRC_VIEWS_WMS_BUSI_SXONLINETHREELIST', N'S XO nl in eT hr ee Li st', '', 696, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (697, N'SRC_VIEWS_WMS_BUSI_SXONLINETWOLIST', N'S XO nl in eT wo Li st', '', 697, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (698, N'SRC_VIEWS_WMS_BUSI_SXPMZCHZTSLIST', N'S XP mz Ch zt sL is t', '', 698, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (699, N'SRC_VIEWS_WMS_BUSI_SXXLHBUSISTOCKLIST', N'S XX LH Bu si St oc kL is t', '', 699, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (700, N'SRC_VIEWS_WMS_BUSI_VEHICLE_CONTAINERMANAG_MODULES_TEMPLATES', N't em pl at es', '', 700, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (701, N'SRC_VIEWS_WMS_BUSI_VEHICLE_LEDGERMANAG_MODULES_TEMPLATES', N't em pl at es', '', 701, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (702, N'SRC_VIEWS_WMS_LWCHART_THERMODYNAMICCHART', N'T he rm od yn am ic Ch ar t', '', 702, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (703, N'SRC_VIEWS_WMS_ANALYSIS_TRANSPORTROUTEOPTIMIZATION', N'T ra ns po rt Ro ut eO pt im iz at io n', '', 703, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (704, N'SRC_VIEWS_WMS_BASE_WAREHOUSEMODELING', N'W ar eh ou se Mo de li ng', '', 704, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (705, N'SRC_VIEWS_WMS_BUSI_MODULES_WORKPIDTASKMODAL', N'W or kP id Ta sk Mo da l', '', 705, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (706, N'SRC_VIEWS_WMS_PRINT_MODULES_ZPLPRINTPREVIEW', N'Z PL Pr in tP re vi ew', '', 706, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (707, N'SRC_VIEWS_MES_MD_BOMLIST', N'b om Li st', '', 707, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (708, N'SRC_VIEWS_MES_REPORT_BOM_STRUCTURE', N'b om-s tr uc tu re', '', 708, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (709, N'SRC_VIEWS_MES_BOM_BOMTREEVIEW', N'B om Tr ee Vi ew', '', 709, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (710, N'SRC_VIEWS_MES_SCHEDULE_INDEX', N'i nd ex', '', 710, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (711, N'SRC_VIEWS_MES_WORKORDER_INDEX', N'i nd ex', '', 711, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (712, N'SRC_VIEWS_MES_APS_INDEX', N'i nd ex', '', 712, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (713, N'SRC_VIEWS_MES_BOM_INDEX', N'i nd ex', '', 713, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (714, N'SRC_VIEWS_MES_FEEDBACK_INDEX', N'i nd ex', '', 714, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (715, N'SRC_VIEWS_MES_QM_INSPECTIONLIST', N'i ns pe ct io nL is t', '', 715, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (716, N'SRC_VIEWS_MES_MD_ITEMLIST', N'i te mL is t', '', 716, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (717, N'SRC_VIEWS_MES_EAM_MACHINELIST', N'm ac hi ne Li st', '', 717, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (718, N'SRC_VIEWS_MES_REPORT_PRODUCTION', N'p ro du ct io n', '', 718, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (719, N'SRC_VIEWS_MES_PRO_REPORTLIST', N'r ep or tL is t', '', 719, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (720, N'SRC_VIEWS_MES_MD_ROUTELIST', N'r ou te Li st', '', 720, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (721, N'SRC_VIEWS_MES_MD_WORKCENTERLIST', N'w or kc en te rL is t', '', 721, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (722, N'SRC_VIEWS_MES_PRO_WORKORDERLIST', N'w or ko rd er Li st', '', 722, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (723, N'SRC_VIEWS_OMS_LOG_CALLBACK', N'C al lB ac k', '', 723, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (724, N'SRC_VIEWS_OMS_LOG_MODULES_ECOMMERCEMPDAL', N'E co mm er ce Mp da l', '', 724, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (725, N'SRC_VIEWS_OMS_OUTPUT_MODULES_OMSAFTERSALEFORM', N'O ms Af te rS al eF or m', '', 725, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (726, N'SRC_VIEWS_OMS_OUTPUT_OMSAFTERSALELIST', N'O ms Af te rS al eL is t', '', 726, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (727, N'SRC_VIEWS_OMS_OUTPUT_MODULES_OMSAFTERSALEMODAL', N'O ms Af te rS al eM od al', '', 727, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (728, N'SRC_VIEWS_OMS_INITIALVALUE_OMSBOMCHILDRENLIST', N'O ms Bo mC hi ld re nL is t', '', 728, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (729, N'SRC_VIEWS_OMS_INITIALVALUE_MODULES_OMSBOMCHILDRENMODAL', N'O ms Bo mC hi ld re nM od al', '', 729, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (730, N'SRC_VIEWS_OMS_INITIALVALUE_OMSBOMLIST', N'O ms Bo mL is t', '', 730, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (731, N'SRC_VIEWS_OMS_INITIALVALUE_MODULES_OMSBOMMODAL', N'O ms Bo mM od al', '', 731, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (732, N'SRC_VIEWS_OMS_INITIALVALUE_MODULES_OMSCARFORM', N'O ms Ca rF or m', '', 732, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (733, N'SRC_VIEWS_OMS_INITIALVALUE_OMSCARLIST', N'O ms Ca rL is t', '', 733, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (734, N'SRC_VIEWS_OMS_INITIALVALUE_MODULES_OMSCARMODAL', N'O ms Ca rM od al', '', 734, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (735, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSECOMMERCEACCOUNTFORM', N'O ms Ec om me rc eA cc ou nt Fo rm', '', 735, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (736, N'SRC_VIEWS_OMS_BASICCONF_OMSECOMMERCEACCOUNTLIST', N'O ms Ec om me rc eA cc ou nt Li st', '', 736, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (737, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSECOMMERCEACCOUNTMODAL', N'O ms Ec om me rc eA cc ou nt Mo da l', '', 737, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (738, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSEXPRESSAREARULEFORM', N'O ms Ex pr es sa re aR ul eF or m', '', 738, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (739, N'SRC_VIEWS_OMS_BASICCONF_OMSEXPRESSAREARULELIST', N'O ms Ex pr es sa re aR ul eL is t', '', 739, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (740, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSEXPRESSAREARULEMODAL', N'O ms Ex pr es sa re aR ul eM od al', '', 740, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (741, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSEXPRESSFREIGHTRULEFORM', N'O ms Ex pr es sf re ig ht Ru le Fo rm', '', 741, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (742, N'SRC_VIEWS_OMS_BASICCONF_OMSEXPRESSFREIGHTRULELIST', N'O ms Ex pr es sf re ig ht Ru le Li st', '', 742, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (743, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSEXPRESSFREIGHTRULEMODAL', N'O ms Ex pr es sf re ig ht Ru le Mo da l', '', 743, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (744, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSEXPRESSPLATFORMACCOUNTFORM', N'O ms Ex pr es sp la tf or mA cc ou nt Fo rm', '', 744, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (745, N'SRC_VIEWS_OMS_BASICCONF_OMSEXPRESSPLATFORMACCOUNTLIST', N'O ms Ex pr es sp la tf or mA cc ou nt Li st', '', 745, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (746, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSEXPRESSPLATFORMACCOUNTMODAL', N'O ms Ex pr es sp la tf or mA cc ou nt Mo da l', '', 746, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (747, N'SRC_VIEWS_OMS_FBAORDER_MODULES_OMSFBAORDERSFORM', N'O ms Fb aO rd er sF or m', '', 747, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (748, N'SRC_VIEWS_OMS_FBAORDER_OMSFBAORDERSLIST', N'O ms Fb aO rd er sL is t', '', 748, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (749, N'SRC_VIEWS_OMS_FBAORDER_MODULES_OMSFBAORDERSMODAL', N'O ms Fb aO rd er sM od al', '', 749, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (750, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSFRONTPAGEFORM', N'O ms Fr on tP ag eF or m', '', 750, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (751, N'SRC_VIEWS_OMS_BASICCONF_OMSFRONTPAGELIST', N'O ms Fr on tP ag eL is t', '', 751, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (752, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSFRONTPAGEMODAL', N'O ms Fr on tP ag eM od al', '', 752, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (753, N'SRC_VIEWS_OMS_INITIALVALUE_MODULES_OMSGOODSFORM', N'O ms Go od sF or m', '', 753, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (754, N'SRC_VIEWS_OMS_INITIALVALUE_OMSGOODSLIST', N'O ms Go od sL is t', '', 754, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (755, N'SRC_VIEWS_OMS_INITIALVALUE_MODULES_OMSGOODSMODAL', N'O ms Go od sM od al', '', 755, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (756, N'SRC_VIEWS_OMS_INITIALVALUE_MODULES_OMSLOGISTICSADDRFORM', N'O ms Lo gi st ic sA dd rF or m', '', 756, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (757, N'SRC_VIEWS_OMS_INITIALVALUE_OMSLOGISTICSADDRLIST', N'O ms Lo gi st ic sA dd rL is t', '', 757, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (758, N'SRC_VIEWS_OMS_INITIALVALUE_MODULES_OMSLOGISTICSADDRMODAL', N'O ms Lo gi st ic sA dd rM od al', '', 758, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (759, N'SRC_VIEWS_OMS_LOG_MODULES_OMSLOGISTICSUPLOADLOGFORM', N'O ms Lo gi st ic su pl oa dL og Fo rm', '', 759, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (760, N'SRC_VIEWS_OMS_LOG_OMSLOGISTICSUPLOADLOGLIST', N'O ms Lo gi st ic su pl oa dL og Li st', '', 760, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (761, N'SRC_VIEWS_OMS_LOG_MODULES_OMSLOGISTICSUPLOADLOGMODAL', N'O ms Lo gi st ic su pl oa dL og Mo da l', '', 761, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (762, N'SRC_VIEWS_OMS_OUTPUT_MODULES_OMSORDERDEALFORM', N'O ms Or de rD ea lF or m', '', 762, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (763, N'SRC_VIEWS_OMS_OUTPUT_OMSORDERDEALLIST', N'O ms Or de rD ea lL is t', '', 763, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (764, N'SRC_VIEWS_OMS_OUTPUT_MODULES_OMSORDERDEALMODAL', N'O ms Or de rD ea lM od al', '', 764, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (765, N'SRC_VIEWS_OMS_OUTPUT_MODULES_OMSORDERDELIVERLOGFORM', N'O ms Or de rD el iv er Lo gF or m', '', 765, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (766, N'SRC_VIEWS_OMS_OUTPUT_OMSORDERDELIVERLOGLIST', N'O ms Or de rD el iv er Lo gL is t', '', 766, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (767, N'SRC_VIEWS_OMS_OUTPUT_MODULES_OMSORDERDELIVERLOGMODAL', N'O ms Or de rD el iv er Lo gM od al', '', 767, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (768, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSORDERDOWNLOADCONFIGFORM', N'O ms Or de rd ow nl oa dC on fi gF or m', '', 768, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (769, N'SRC_VIEWS_OMS_BASICCONF_OMSORDERDOWNLOADCONFIGLIST', N'O ms Or de rd ow nl oa dC on fi gL is t', '', 769, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (770, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSORDERDOWNLOADCONFIGMODAL', N'O ms Or de rd ow nl oa dC on fi gM od al', '', 770, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (771, N'SRC_VIEWS_OMS_LOG_MODULES_OMSORDERDOWNLOADLOGFORM', N'O ms Or de rd ow nl oa dL og Fo rm', '', 771, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (772, N'SRC_VIEWS_OMS_LOG_OMSORDERDOWNLOADLOGLIST', N'O ms Or de rd ow nl oa dL og Li st', '', 772, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (773, N'SRC_VIEWS_OMS_LOG_MODULES_OMSORDERDOWNLOADLOGMODAL', N'O ms Or de rd ow nl oa dL og Mo da l', '', 773, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (774, N'SRC_VIEWS_OMS_OUTPUT_MODULES_OMSORDERSEPERFORM', N'O ms Or de rS ep er Fo rm', '', 774, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (775, N'SRC_VIEWS_OMS_OUTPUT_MODULES_OMSORDERSEPERMODEL', N'O ms Or de rS ep er Mo de l', '', 775, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (776, N'SRC_VIEWS_OMS_LOG_MODULES_OMSORDERSOPERATELOGFORM', N'O ms Or de rs Op er at eL og Fo rm', '', 776, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (777, N'SRC_VIEWS_OMS_LOG_OMSORDERSOPERATELOGLIST', N'O ms Or de rs Op er at eL og Li st', '', 777, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (778, N'SRC_VIEWS_OMS_LOG_MODULES_OMSORDERSOPERATELOGMODAL', N'O ms Or de rs Op er at eL og Mo da l', '', 778, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (779, N'SRC_VIEWS_OMS_OUTPUT_MODULES_OMSOUTPUTORDERFORM', N'O ms Ou tp ut Or de rF or m', '', 779, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (780, N'SRC_VIEWS_OMS_OUTPUT_MODULES_OMSOUTPUTORDERMODAL', N'O ms Ou tp ut Or de rM od al', '', 780, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (781, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSPLATFORMEXPRESSDETAILFORM', N'O ms Pl at fo rm ex pr es sD et ai lF or m', '', 781, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (782, N'SRC_VIEWS_OMS_BASICCONF_OMSPLATFORMEXPRESSDETAILLIST', N'O ms Pl at fo rm ex pr es sD et ai lL is t', '', 782, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (783, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSPLATFORMEXPRESSDETAILMODAL', N'O ms Pl at fo rm ex pr es sD et ai lM od al', '', 783, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (784, N'SRC_VIEWS_OMS_PUTIN_OMSPUTINLIST', N'O ms Pu tI nL is t', '', 784, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (785, N'SRC_VIEWS_OMS_PUTIN_MODULES_OMSPUTINLISTFORM', N'O ms Pu tI nL is tF or m', '', 785, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (786, N'SRC_VIEWS_OMS_PUTIN_MODULES_OMSPUTINLISTMODEL', N'O ms Pu tI nL is tM od el', '', 786, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (787, N'SRC_VIEWS_OMS_OUTPUT_MODULES_OMSSALEORDERSFORM', N'O ms Sa le Or de rs Fo rm', '', 787, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (788, N'SRC_VIEWS_OMS_OUTPUT_OMSSALEORDERSLIST', N'O ms Sa le Or de rs Li st', '', 788, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (789, N'SRC_VIEWS_OMS_OUTPUT_MODULES_OMSSALEORDERSMODAL', N'O ms Sa le Or de rs Mo da l', '', 789, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (790, N'SRC_VIEWS_OMS_INVENTORY_MODULES_OMSSTOCKFORM', N'O ms St oc kF or m', '', 790, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (791, N'SRC_VIEWS_OMS_INVENTORY_OMSSTOCKLIST', N'O ms St oc kL is t', '', 791, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (792, N'SRC_VIEWS_OMS_INVENTORY_MODULES_OMSSTOCKMODAL', N'O ms St oc kM od al', '', 792, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (793, N'SRC_VIEWS_OMS_INITIALVALUE_MODULES_OMSSUPPLIERFORM', N'O ms Su pp li er Fo rm', '', 793, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (794, N'SRC_VIEWS_OMS_INITIALVALUE_OMSSUPPLIERLIST', N'O ms Su pp li er Li st', '', 794, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (795, N'SRC_VIEWS_OMS_INITIALVALUE_MODULES_OMSSUPPLIERMODAL', N'O ms Su pp li er Mo da l', '', 795, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (796, N'SRC_VIEWS_OMS_FILECONF_MODULES_OMSTEMPLATEFORM', N'O ms Te mp la te Fo rm', '', 796, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (797, N'SRC_VIEWS_OMS_FILECONF_OMSTEMPLATELIST', N'O ms Te mp la te Li st', '', 797, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (798, N'SRC_VIEWS_OMS_FILECONF_MODULES_OMSTEMPLATEMODAL', N'O ms Te mp la te Mo da l', '', 798, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (799, N'SRC_VIEWS_OMS_OVERSEASSHOPPING_MODULES_OMSTRANSORDERSFORM', N'O ms Tr an sO rd er sF or m', '', 799, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (800, N'SRC_VIEWS_OMS_OVERSEASSHOPPING_OMSTRANSORDERSLIST', N'O ms Tr an sO rd er sL is t', '', 800, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (801, N'SRC_VIEWS_OMS_OVERSEASSHOPPING_MODULES_OMSTRANSORDERSMODAL', N'O ms Tr an sO rd er sM od al', '', 801, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (802, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSUNITFORM', N'O ms Un it Fo rm', '', 802, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (803, N'SRC_VIEWS_OMS_BASICCONF_OMSUNITLIST', N'O ms Un it Li st', '', 803, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (804, N'SRC_VIEWS_OMS_BASICCONF_MODULES_OMSUNITMODAL', N'O ms Un it Mo da l', '', 804, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (805, N'SRC_VIEWS_LWWMS_LWCHART_BILARGESIZEMODULES_AUTOSCROLL', N'A ut oS cr ol l', '', 805, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (806, N'SRC_VIEWS_LWWMS_BASE_SUBTABLES_BASEGOODSCHANGEUNITSUBTABLE', N'B as eG oo ds Ch an ge Un it Su bT ab le', '', 806, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (807, N'SRC_VIEWS_LWWMS_BOX_MODULES_BASEGOODSFORM', N'B as eG oo ds Fo rm', '', 807, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (808, N'SRC_VIEWS_LWWMS_BASE_MODULES_BASEGOODSFORM', N'B as eG oo ds Fo rm', '', 808, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (809, N'SRC_VIEWS_LWWMS_BOX_MODULES_BASEGOODSMODAL', N'B as eG oo ds Mo da l', '', 809, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (810, N'SRC_VIEWS_LWWMS_BASE_MODULES_BASEGOODSMODAL', N'B as eG oo ds Mo da l', '', 810, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (811, N'SRC_VIEWS_LWWMS_BASE_SUBTABLES_BASEGOODSSTORSUBTABLE', N'B as eG oo ds St or Su bT ab le', '', 811, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (812, N'SRC_VIEWS_LWWMS_BASE_SUBTABLES_BASEGOODSSUPPLYSUBTABLE', N'B as eG oo ds Su pp ly Su bT ab le', '', 812, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (813, N'SRC_VIEWS_LWWMS_BASE_SUBTABLES_BASEGOODSTRANSPORTSTORSUBTABLE', N'B as eG oo ds Tr an sp or tS to rS ub Ta bl e', '', 813, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (814, N'SRC_VIEWS_LWWMS_TASK_BFBUSITASKIMLIST', N'B fB us iT as kI mL is t', '', 814, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (815, N'SRC_VIEWS_LWWMS_DOCUMENT_BFDLWDOCUMENTITEMLIST', N'B fd Lw Do cu me nt It em Li st', '', 815, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (816, N'SRC_VIEWS_LWWMS_DOCUMENT_BFDLWDOCUMENTLIST', N'B fd Lw Do cu me nt Li st', '', 816, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (817, N'SRC_VIEWS_LWWMS_LWCHART_BILARGESIZEMODULES_BILARGESIZETOP1', N'B Il ar ge Si ze To p1', '', 817, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (818, N'SRC_VIEWS_LWWMS_LWCHART_BILARGESIZEMODULES_BILARGESIZETOP2', N'B Il ar ge Si ze To p2', '', 818, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (819, N'SRC_VIEWS_LWWMS_LWCHART_BILARGESIZEMODULES_BILARGESIZETOPBOTTOM12', N'B Il ar ge Si ze To pB ot to m12', '', 819, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (820, N'SRC_VIEWS_LWWMS_LWCHART_BILARGESIZEMODULES_BILARGESIZETOPBOTTOM2', N'B Il ar ge Si ze To pB ot to m2', '', 820, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (821, N'SRC_VIEWS_LWWMS_LWCHART_BILARGESIZEMODULES_BILARGESIZETOPBOTTOM3', N'B Il ar ge Si ze To pB ot to m3', '', 821, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (822, N'SRC_VIEWS_LWWMS_BOX_MODULES_BUSIIMBOXFORM', N'B us iI mB ox Fo rm', '', 822, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (823, N'SRC_VIEWS_LWWMS_BOX_MODULES_BUSIIMBOXMODAL', N'B us iI mB ox Mo da l', '', 823, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (824, N'SRC_VIEWS_LWWMS_BOX_MODULES_BUSIIMBOXMODAL__STYLE_DRAWER', N'B us iI mB ox Mo da l  S ty le#D ra we r', '', 824, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (825, N'SRC_VIEWS_LWWMS_BUSI_SUBTABLES_BUSIIMBOXSUBTABLE', N'B us iI mB ox Su bT ab le', '', 825, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (826, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMGYSFORM', N'B us iI mG ys Fo rm', '', 826, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (827, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMGYSFORM1', N'B us iI mG ys Fo rm1', '', 827, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (828, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMGYSMODAL', N'B us iI mG ys Mo da l', '', 828, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (829, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMGYSMODAL1', N'B us iI mG ys Mo da l1', '', 829, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (830, N'SRC_VIEWS_LWWMS_BUSI_SUBTABLES_BUSIIMINFOSUBTABLE', N'B us iI mI nf oS ub Ta bl e', '', 830, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (831, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMMODAL1', N'B us iI mM od al1', '', 831, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (832, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMMODAL4', N'B us iI mM od al4', '', 832, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (833, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMPOMODAL', N'B us iI mP oM od al', '', 833, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (834, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMREPAIRMODAL', N'B us iI mR ep ai rM od al', '', 834, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (835, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMWORKMODAL', N'B us iI mW or kM od al', '', 835, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (836, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIIMYUEKUMODAL', N'B us iI mY ue ku Mo da l', '', 836, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (837, N'SRC_VIEWS_LWWMS_PDA_MODULES_BUSILWPDA01FORM', N'B us iL wP da01F or m', '', 837, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (838, N'SRC_VIEWS_LWWMS_PDA_BUSILWPDA01LIST', N'B us iL wP da01L is t', '', 838, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (839, N'SRC_VIEWS_LWWMS_PDA_MODULES_BUSILWPDA01MODAL', N'B us iL wP da01M od al', '', 839, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (840, N'SRC_VIEWS_LWWMS_PDA_MODULES_BUSILWPDA01MODAL__STYLE_DRAWER', N'B us iL wP da01M od al  S ty le#D ra we r', '', 840, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (841, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIOMCKMODAL', N'B us iO mC kM od al', '', 841, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (842, N'SRC_VIEWS_LWWMS_DOCUMENT_MODULES_BUSIOMFORM', N'B us iO mF or m', '', 842, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (843, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIOMFORM', N'B us iO mF or m', '', 843, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (844, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIOMFORMGM', N'B us iO mF or mG M', '', 844, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (845, N'SRC_VIEWS_LWWMS_BUSI_SUBTABLES_BUSIOMINFOSUBTABLE', N'B us iO mI nf oS ub Ta bl e', '', 845, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (846, N'SRC_VIEWS_LWWMS_DOCUMENT_MODULES_BUSIOMMODAL', N'B us iO mM od al', '', 846, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (847, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIOMMODAL', N'B us iO mM od al', '', 847, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (848, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSIOMMODALGM', N'B us iO mM od al GM', '', 848, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (849, N'SRC_VIEWS_LWWMS_TASK_MODULES_BUSIPICKUSERMODAL', N'B us iP ic kU se rM od al', '', 849, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (850, N'SRC_VIEWS_LWWMS_SX_MODULES_BUSIREPORTFORM', N'B us iR ep or tF or m', '', 850, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (851, N'SRC_VIEWS_LWWMS_SX_BUSIREPORTLIST', N'B us iR ep or tL is t', '', 851, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (852, N'SRC_VIEWS_LWWMS_SX_MODULES_BUSIREPORTMODAL', N'B us iR ep or tM od al', '', 852, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (853, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSITASKFALIAOFORM', N'B us iT as kF al ia oF or m', '', 853, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (854, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSITASKFALIAOMODAL', N'B us iT as kF al ia oM od al', '', 854, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (855, N'SRC_VIEWS_LWWMS_TASK_MODULES_BUSITASKIMFORM', N'B us iT as kI mF or m', '', 855, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (856, N'SRC_VIEWS_LWWMS_TASK_MODULES_BUSITASKIMMODAL', N'B us iT as kI mM od al', '', 856, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (857, N'SRC_VIEWS_LWWMS_BUSI_MODULES_BUSITASKONSHELVES', N'B us iT as kO nS he lv es', '', 857, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (858, N'SRC_VIEWS_LWWMS_DOCUMENT_CBLTDLWDOCUMENTITEMLIST', N'C bl td Lw Do cu me nt It em Li st', '', 858, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (859, N'SRC_VIEWS_LWWMS_DOCUMENT_CBLTDLWDOCUMENTLIST', N'C bl td Lw Do cu me nt Li st', '', 859, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (860, N'SRC_VIEWS_LWWMS_DOCUMENT_CGLWDOCUMENTITEMLIST', N'C gL wD oc um en tI te mL is t', '', 860, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (861, N'SRC_VIEWS_LWWMS_DOCUMENT_CGLWDOCUMENTLIST', N'C gL wD oc um en tL is t', '', 861, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (862, N'SRC_VIEWS_LWWMS_TASK_CKBUSITASKIMLIST', N'C kB us iT as kI mL is t', '', 862, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (863, N'SRC_VIEWS_LWWMS_DATA_CUSRELEVANCYGOODS', N'C us Re le va nc yG oo ds', '', 863, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (864, N'SRC_VIEWS_LWWMS_DATA_MODULES_CUSRELEVANCYGOODSFORM', N'C us Re le va nc yG oo ds Fo rm', '', 864, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (865, N'SRC_VIEWS_LWWMS_DATA_MODULES_CUSRELEVANCYGOODSMODAL', N'C us Re le va nc yG oo ds Mo da l', '', 865, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (866, N'SRC_VIEWS_LWWMS_TASK_CXTLBUSITASKIMLIST', N'C xt lB us iT as kI mL is t', '', 866, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (867, N'SRC_VIEWS_LWWMS_BUSI_MODULES_DATACOMPARISON', N'D at aC om pa ri so n', '', 867, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (868, N'SRC_VIEWS_LWWMS_TASK_DHSHBUSITASKIMLIST', N'D hs hB us iT as kI mL is t', '', 868, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (869, N'SRC_VIEWS_LWWMS_TASK_DJBUSITASKIMLIST', N'D jB us iT as kI mL is t', '', 869, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (870, N'SRC_VIEWS_LWWMS_DOCUMENT_FHLWDOCUMENTITEMLIST', N'F hL wD oc um en tI te mL is t', '', 870, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (871, N'SRC_VIEWS_LWWMS_DOCUMENT_FHLWDOCUMENTLIST', N'F hL wD oc um en tL is t', '', 871, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (872, N'SRC_VIEWS_LWWMS_DATA_GOODSGXB', N'G oo ds GX B', '', 872, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (873, N'SRC_VIEWS_LWWMS_DATA_MODULES_GOODSGXBFORM', N'G oo ds GX BF or m', '', 873, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (874, N'SRC_VIEWS_LWWMS_DATA_MODULES_GOODSGXBMODAL', N'G oo ds GX BM od al', '', 874, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (875, N'SRC_VIEWS_LWWMS_BASE_MODULES_HLBASEGOODSFORM', N'H lB as eG oo ds Fo rm', '', 875, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (876, N'SRC_VIEWS_LWWMS_BASE_HLBASEGOODSLIST', N'H lB as eG oo ds Li st', '', 876, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (877, N'SRC_VIEWS_LWWMS_BASE_MODULES_HLBASEGOODSMODAL', N'H lB as eG oo ds Mo da l', '', 877, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (878, N'SRC_VIEWS_LWWMS_BUSI_MODULES_HLBUSIOMFORM', N'H lB us iO mF or m', '', 878, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (879, N'SRC_VIEWS_LWWMS_BUSI_HLBUSIOMLIST', N'H lB us iO mL is t', '', 879, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (880, N'SRC_VIEWS_LWWMS_BUSI_MODULES_HLBUSIOMMODAL', N'H lB us iO mM od al', '', 880, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (881, N'SRC_VIEWS_LWWMS_BUSI_HLBUSIOMYKLIST', N'H lB us iO mY KL is t', '', 881, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (882, N'SRC_VIEWS_LWWMS_BUSI_MODULES_HLPRINTJHD', N'H Lp ri nt JH D', '', 882, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (883, N'SRC_VIEWS_LWWMS_TASK_JDBUSITASKIMLIST', N'J dB us iT as kI mL is t', '', 883, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (884, N'SRC_VIEWS_LWWMS_DOCUMENT_JDDJDLWDOCUMENTITEMLIST', N'J dD jd Lw Do cu me nt It em Li st', '', 884, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (885, N'SRC_VIEWS_LWWMS_DOCUMENT_JDDJDLWDOCUMENTLIST', N'J dD jd Lw Do cu me nt Li st', '', 885, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (886, N'SRC_VIEWS_LWWMS_BASE_LWBASEGOODSLIST', N'L wB as eG oo ds Li st', '', 886, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (887, N'SRC_VIEWS_LWWMS_LWCHART_LWBILARGESIZE', N'l wB Il ar ge Si ze', '', 887, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (888, N'SRC_VIEWS_LWWMS_BOX_LWBUSIIMBOXLIST', N'L wB us iI mB ox Li st', '', 888, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (889, N'SRC_VIEWS_LWWMS_BUSI_LWBUSIIMLIST', N'L wB us iI mL is t', '', 889, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (890, N'SRC_VIEWS_LWWMS_BUSI_LWBUSIOMLIST', N'L wB us iO mL is t', '', 890, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (891, N'SRC_VIEWS_LWWMS_BUSI_LWBUSIOMLISTGM', N'L wB us iO mL is tG M', '', 891, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (892, N'SRC_VIEWS_LWWMS_BUSI_LWBUSITASKLIST', N'L wB us iT as kL is t', '', 892, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (893, N'SRC_VIEWS_LWWMS_DATA_MODULES_LWCUSWLDATAFORM', N'L wC us Wl Da ta Fo rm', '', 893, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (894, N'SRC_VIEWS_LWWMS_DATA_LWCUSWLDATALIST', N'L wC us Wl Da ta Li st', '', 894, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (895, N'SRC_VIEWS_LWWMS_DATA_MODULES_LWCUSWLDATAMODAL', N'L wC us Wl Da ta Mo da l', '', 895, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (896, N'SRC_VIEWS_LWWMS_DOCUMENT_MODULES_LWDOCUMENTBOMITEMFORM', N'L wD oc um en tB om It em Fo rm', '', 896, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (897, N'SRC_VIEWS_LWWMS_DOCUMENT_LWDOCUMENTBOMITEMLIST', N'L wD oc um en tB om It em Li st', '', 897, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (898, N'SRC_VIEWS_LWWMS_DOCUMENT_MODULES_LWDOCUMENTBOMITEMMODAL', N'L wD oc um en tB om It em Mo da l', '', 898, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (899, N'SRC_VIEWS_LWWMS_DOCUMENT_MODULES_LWDOCUMENTBOMITEMMODAL__STYLE_DRAWER', N'L wD oc um en tB om It em Mo da l  S ty le#D ra we r', '', 899, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (900, N'SRC_VIEWS_LWWMS_DOCUMENT_LWDOCUMENTITEMLIST', N'L wD oc um en tI te mL is t', '', 900, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (901, N'SRC_VIEWS_LWWMS_DOCUMENT_MODULES_LWDOCUMENTITEMMODAL', N'L wD oc um en tI te mM od al', '', 901, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (902, N'SRC_VIEWS_LWWMS_DOCUMENT_LWDOCUMENTLIST', N'L wD oc um en tL is t', '', 902, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (903, N'SRC_VIEWS_LWWMS_DOCUMENT_MODULES_LWDOCUMENTMODAL', N'L wD oc um en tM od al', '', 903, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (904, N'SRC_VIEWS_LWWMS_BUSI_LWGYSBUSIIMLIST', N'L wG ys Bu si Im Li st', '', 904, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (905, N'SRC_VIEWS_LWWMS_PUSH_MODULES_LWPUSHITEMFORM', N'L wP us hI te mF or m', '', 905, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (906, N'SRC_VIEWS_LWWMS_PUSH_LWPUSHITEMLIST', N'L wP us hI te mL is t', '', 906, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (907, N'SRC_VIEWS_LWWMS_PUSH_MODULES_LWPUSHITEMMODAL', N'L wP us hI te mM od al', '', 907, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (908, N'SRC_VIEWS_LWWMS_PUSH_MODULES_LWPUSHITEMMODAL__STYLE_DRAWER', N'L wP us hI te mM od al  S ty le#D ra we r', '', 908, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (909, N'SRC_VIEWS_LWWMS_DATA_PACKINGRELEVANCYGOODS', N'p ac ki ng Re le va nc yG oo ds', '', 909, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (910, N'SRC_VIEWS_LWWMS_DATA_MODULES_PACKINGRELEVANCYGOODSFORM', N'p ac ki ng Re le va nc yG oo ds Fo rm', '', 910, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (911, N'SRC_VIEWS_LWWMS_DATA_MODULES_PACKINGRELEVANCYGOODSMODAL', N'p ac ki ng Re le va nc yG oo ds Mo da l', '', 911, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (912, N'SRC_VIEWS_LWWMS_DOCUMENT_PLTLDLWDOCUMENTITEMLIST', N'P lt ld Lw Do cu me nt It em Li st', '', 912, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (913, N'SRC_VIEWS_LWWMS_DOCUMENT_PLTLDLWDOCUMENTLIST', N'P lt ld Lw Do cu me nt Li st', '', 913, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (914, N'SRC_VIEWS_LWWMS_DOCUMENT_PRINTCBLTDLW', N'P ri nt Cb lt dL w', '', 914, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (915, N'SRC_VIEWS_LWWMS_BUSI_MODULES_PRINTDBD', N'p ri nt DB D', '', 915, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (916, N'SRC_VIEWS_LWWMS_BUSI_MODULES_PRINTHQZY', N'p ri nt HQ ZY', '', 916, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (917, N'SRC_VIEWS_LWWMS_DOCUMENT_MODULES_PRINTJDDJ', N'p ri nt JD DJ', '', 917, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (918, N'SRC_VIEWS_LWWMS_BUSI_MODULES_PRINTJHD', N'p ri nt JH D', '', 918, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (919, N'SRC_VIEWS_LWWMS_BUSI_MODULES_PRINTJHD2', N'p ri nt JH D2', '', 919, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (920, N'SRC_VIEWS_LWWMS_BUSI_MODULES_PRINTJHD3', N'p ri nt JH D3', '', 920, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (921, N'SRC_VIEWS_LWWMS_BUSI_MODULES_PRINTLLD', N'p ri nt LL D', '', 921, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (922, N'SRC_VIEWS_LWWMS_BUSI_MODULES_PRINTMULTIMODAL', N'p ri nt Mu lt iM od al', '', 922, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (923, N'SRC_VIEWS_LWWMS_BUSI_MODULES_PRINTMULTIMODAL1', N'p ri nt Mu lt iM od al1', '', 923, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (924, N'SRC_VIEWS_LWWMS_BUSI_MODULES_PRINTSHD', N'p ri nt SH D', '', 924, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (925, N'SRC_VIEWS_LWWMS_DOCUMENT_PRINTSJD', N'p ri nt SJ D', '', 925, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (926, N'SRC_VIEWS_LWWMS_DOCUMENT_PRINTSJD2', N'p ri nt SJ D2', '', 926, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (927, N'SRC_VIEWS_LWWMS_BUSI_MODULES_PRINTTLD', N'p ri nt tl d', '', 927, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (928, N'SRC_VIEWS_LWWMS_BUSI_MODULES_PRINTXSCKD', N'p ri nt XS CK D', '', 928, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (929, N'SRC_VIEWS_LWWMS_DOCUMENT_SCRKLWDOCUMENTLIST', N'S cr kL wD oc um en tL is t', '', 929, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (930, N'SRC_VIEWS_LWWMS_BOX_MODULES_SHIPPINGMARK', N'S hi pp in gM ar k', '', 930, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (931, N'SRC_VIEWS_LWWMS_BOX_MODULES_SXCBBQ', N'S XC BB Q', '', 931, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (932, N'SRC_VIEWS_LWWMS_BOX_MODULES_SXXLHBQ', N'S XX LH BQ', '', 932, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (933, N'SRC_VIEWS_LWWMS_LWCHART_THERMODYNAMICCHART', N'T he rm od yn am ic Ch ar t', '', 933, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (934, N'SRC_VIEWS_LWWMS_BUSI_VLWDHGZLIST', N'V Lw Dh gz Li st', '', 934, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (935, N'SRC_VIEWS_LWWMS_BUSI_MODULES_VLWHZCXFORM', N'V Lw Hz cx Fo rm', '', 935, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (936, N'SRC_VIEWS_LWWMS_BUSI_VLWHZCXLIST', N'V Lw Hz cx Li st', '', 936, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (937, N'SRC_VIEWS_LWWMS_BUSI_MODULES_VLWHZCXMODAL', N'V Lw Hz cx Mo da l', '', 937, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (938, N'SRC_VIEWS_LWWMS_BUSI_MODULES_VLWHZCXMODAL__STYLE_DRAWER', N'V Lw Hz cx Mo da l  S ty le#D ra we r', '', 938, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (939, N'SRC_VIEWS_LWWMS_BUSI_MODULES_VLWMATNRFORM', N'V Lw Ma tn rF or m', '', 939, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (940, N'SRC_VIEWS_LWWMS_BUSI_VLWMATNRLIST', N'V Lw Ma tn rL is t', '', 940, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (941, N'SRC_VIEWS_LWWMS_BUSI_MODULES_VLWMATNRMODAL', N'V Lw Ma tn rM od al', '', 941, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (942, N'SRC_VIEWS_LWWMS_BUSI_MODULES_VLWMATNRMODAL__STYLE_DRAWER', N'V Lw Ma tn rM od al  S ty le#D ra we r', '', 942, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (943, N'SRC_VIEWS_LWWMS_TASK_XBCRKBUSITASKIMLIST', N'X bc rk Bu si Ta sk Im Li st', '', 943, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (944, N'SRC_VIEWS_LWWMS_TASK_XBCTKBUSITASKIMLIST', N'X bc tk Bu si Ta sk Im Li st', '', 944, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (945, N'SRC_VIEWS_LWWMS_DOCUMENT_XSLWDOCUMENTITEMLIST', N'X sL wD oc um en tI te mL is t', '', 945, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (946, N'SRC_VIEWS_LWWMS_DOCUMENT_XSLWDOCUMENTLIST', N'X sL wD oc um en tL is t', '', 946, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (947, N'SRC_VIEWS_WMSAPP_MODULES_WMSAPPFUNCTIONFORM', N'W ms Ap pF un ct io nF or m', '', 947, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (948, N'SRC_VIEWS_WMSAPP_WMSAPPFUNCTIONLIST', N'W ms Ap pF un ct io nL is t', '', 948, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (949, N'SRC_VIEWS_WMSAPP_MODULES_WMSAPPFUNCTIONMODAL', N'W ms Ap pF un ct io nM od al', '', 949, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (950, N'SRC_VIEWS_WMSAPP_MODULES_WMSAPPROLEFORM', N'W ms Ap pR ol eF or m', '', 950, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (951, N'SRC_VIEWS_WMSAPP_WMSAPPROLELIST', N'W ms Ap pR ol eL is t', '', 951, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (952, N'SRC_VIEWS_WMSAPP_MODULES_WMSAPPROLEMODAL', N'W ms Ap pR ol eM od al', '', 952, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (953, N'SRC_VIEWS_WMSAPP_MODULES_WMSAPPUSERFORM', N'W ms Ap pU se rF or m', '', 953, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (954, N'SRC_VIEWS_WMSAPP_WMSAPPUSERLIST', N'W ms Ap pU se rL is t', '', 954, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (955, N'SRC_VIEWS_WMSAPP_MODULES_WMSAPPUSERMODAL', N'W ms Ap pU se rM od al', '', 955, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (956, N'SRC_VIEWS_HL_MODULES_BSLCHANNELFORM', N'B sl ch an ne lF or m', '', 956, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (957, N'SRC_VIEWS_HL_BSLCHANNELLIST', N'B sl ch an ne lL is t', '', 957, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (958, N'SRC_VIEWS_HL_MODULES_BSLCHANNELMODAL', N'B sl ch an ne lM od al', '', 958, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (959, N'SRC_VIEWS_HL_MODULES_PDSSORTORDERFORM', N'P ds So rt or de rF or m', '', 959, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (960, N'SRC_VIEWS_HL_PDSSORTORDERLIST', N'P ds So rt or de rL is t', '', 960, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (961, N'SRC_VIEWS_HL_MODULES_PDSSORTORDERMODAL', N'P ds So rt or de rM od al', '', 961, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (962, N'SRC_VIEWS_HL_MODULES_PRINTHLBSLCHANNELLIST', N'P ri nt Hl Bs lc ha nn el Li st', '', 962, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (963, N'SRC_VIEWS_HL_MODULES_WCSEQUIPMENTFORM', N'w cs Eq ui pm en tF or m', '', 963, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (964, N'SRC_VIEWS_HL_WCSEQUIPMENTLIST', N'w cs Eq ui pm en tL is t', '', 964, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (965, N'SRC_VIEWS_HL_MODULES_WCSEQUIPMENTMODAL', N'w cs Eq ui pm en tM od al', '', 965, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (966, N'SRC_VIEWS_ACTIVITI_APPLYHOME', N'a pp ly Ho me', '', 966, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (967, N'SRC_VIEWS_ACTIVITI_APPLYLIST', N'a pp ly Li st', '', 967, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (968, N'SRC_VIEWS_ACTIVITI_FORM_AUTHMANAFORM', N'a ut hM an aF or m', '', 968, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (969, N'SRC_VIEWS_ACTIVITI_FORM_BUSIPANDIANFORM', N'b us ip an di an Fo rm', '', 969, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (970, N'SRC_VIEWS_ACTIVITI_FORM_CONTRACTFORM', N'c on tr ac tF or m', '', 970, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (971, N'SRC_VIEWS_ACTIVITI_FORM_COSTDETAILFORM', N'c os tD et ai lF or m', '', 971, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (972, N'SRC_VIEWS_ACTIVITI_DATABASEIMPORT', N'D at ab as eI mp or t', '', 972, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (973, N'SRC_VIEWS_ACTIVITI_FORM_DEMOFORM', N'd em oF or m', '', 973, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (974, N'SRC_VIEWS_ACTIVITI_DONEMANAGE', N'd on eM an ag e', '', 974, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (975, N'SRC_VIEWS_ACTIVITI_HISTORICDETAIL', N'h is to ri cD et ai l', '', 975, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (976, N'SRC_VIEWS_ACTIVITI_FORM_IMFORM', N'i mF or m', '', 976, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (977, N'SRC_VIEWS_ACTIVITI_FORM_LYFORM', N'l yF or m', '', 977, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (978, N'SRC_VIEWS_ACTIVITI_MODELLIST', N'M od el Li st', '', 978, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (979, N'SRC_VIEWS_ACTIVITI_FORM_OTMACFORM', N'o tM ac Fo rm', '', 979, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (980, N'SRC_VIEWS_ACTIVITI_FORM_PANDIANFORM', N'p an di an Fo rm', '', 980, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (981, N'SRC_VIEWS_ACTIVITI_PROCESSFINISHMANAGE', N'p ro ce ss Fi ni sh Ma na ge', '', 981, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (982, N'SRC_VIEWS_ACTIVITI_PROCESSINSMANAGE', N'p ro ce ss In sM an ag e', '', 982, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (983, N'SRC_VIEWS_ACTIVITI_PROCESSMODELLIST', N'P ro ce ss Mo de lL is t', '', 983, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (984, N'SRC_VIEWS_ACTIVITI_FORM_STOCKFREEZEFORM', N's to ck Fr ee ze Fo rm', '', 984, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (985, N'SRC_VIEWS_ACTIVITI_FORM_STOCKTHAWFORM', N's to ck Th aw Fo rm', '', 985, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (986, N'SRC_VIEWS_ACTIVITI_FORM_STOCKTRIMLOGFROM', N's to ck Tr im Lo gF ro m', '', 986, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (987, N'SRC_VIEWS_ACTIVITI_FORM_SUPPLYFILEFORM', N's up pl yF il eF or m', '', 987, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (988, N'SRC_VIEWS_ACTIVITI_TODOMANAGE', N't od oM an ag e', '', 988, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (989, N'SRC_VIEWS_ACTIVITI_FORM_UNNORMALFORM', N'u nn or ma lF or m', '', 989, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (990, N'SRC_VIEWS_DASHBOARD_ANALYSIS', N'A na ly si s', '', 990, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (991, N'SRC_VIEWS_DASHBOARD_COMPONENT_DATESELECT', N'd at eS el ec t', '', 991, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (992, N'SRC_VIEWS_DASHBOARD_INDEXWORKBENCH', N'I nd ex Wo rk be nc h', '', 992, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (993, N'SRC_VIEWS_DASHBOARD_COMPONENT_MACHINETIME', N'M ac hi ne Ti me', '', 993, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (994, N'SRC_VIEWS_DASHBOARD_MONITOR', N'M on it or', '', 994, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (995, N'SRC_VIEWS_DASHBOARD_COMPONENT_MONTHEFFICIENCY', N'M on th Ef fi ci en cy', '', 995, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (996, N'SRC_VIEWS_DASHBOARD_COMPONENT_MYECHARTS', N'm yE ch ar ts', '', 996, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (997, N'SRC_VIEWS_DASHBOARD_OMSHOME', N'O ms Ho me', '', 997, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (998, N'SRC_VIEWS_DASHBOARD_COMPONENT_PLANBOARD', N'P la nB oa rd', '', 998, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (999, N'SRC_VIEWS_DASHBOARD_COMPONENT_RECENTDAYDATA', N'R ec en tD ay Da ta', '', 999, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1000, N'SRC_VIEWS_DASHBOARD_COMPONENT_TODAYDEFECTIVE', N'T od ay De fe ct iv e', '', 1000, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1001, N'SRC_VIEWS_DASHBOARD_COMPONENT_TODAYEFFICIENCY', N'T od ay Ef fi ci en cy', '', 1001, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1002, N'SRC_VIEWS_DASHBOARD_COMPONENT_TODAYPRODUCT', N'T od ay Pr od uc t', '', 1002, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1003, N'SRC_VIEWS_DASHBOARD_COMPONENT_TYPEQUALITY', N'T yp eQ ua li ty', '', 1003, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1004, N'SRC_VIEWS_DASHBOARD_WMSXX', N'W ms XX', '', 1004, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1005, N'SRC_VIEWS_DASHBOARD_WORKCENTER', N'W or kC en te r', '', 1005, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1006, N'SRC_VIEWS_DASHBOARD_WORKPLACE', N'W or kp la ce', '', 1006, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1007, N'SRC_VIEWS_DASHBOARD_COMPONENT_YEARDEFECTIVE', N'Y ea rD ef ec ti ve', '', 1007, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1008, N'SRC_VIEWS_DASHBOARD_COMPONENT_YEARSUBMITDATA', N'Y ea rS ub mi tD at a', '', 1008, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1009, N'SRC_VIEWS_SYSTEM_ADDRESSLIST', N'A dd re ss Li st', '', 1009, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1010, N'SRC_VIEWS_SYSTEM_MODULES_ADDRESSLISTLEFT', N'A dd re ss Li st Le ft', '', 1010, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1011, N'SRC_VIEWS_SYSTEM_MODULES_ADDRESSLISTRIGHT', N'A dd re ss Li st Ri gh t', '', 1011, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1012, N'SRC_VIEWS_SYSTEM_MODULES_DATALOGCOMPAREMODAL', N'D at aL og Co mp ar eM od al', '', 1012, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1013, N'SRC_VIEWS_SYSTEM_DATALOGLIST', N'D at aL og Li st', '', 1013, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1014, N'SRC_VIEWS_SYSTEM_MODULES_DATALOGMODAL', N'D at aL og Mo da l', '', 1014, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1015, N'SRC_VIEWS_SYSTEM_MODULES_DEPARTAUTHMODAL', N'D ep ar tA ut hM od al', '', 1015, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1016, N'SRC_VIEWS_SYSTEM_MODULES_DEPARTDATARULEMODAL', N'D ep ar tD at ar ul eM od al', '', 1016, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1017, N'SRC_VIEWS_SYSTEM_DEPARTLIST', N'D ep ar tL is t', '', 1017, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1018, N'SRC_VIEWS_SYSTEM_DEPARTLIST2', N'D ep ar tL is t2', '', 1018, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1019, N'SRC_VIEWS_SYSTEM_MODULES_DEPARTMODAL', N'D ep ar tM od al', '', 1019, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1020, N'SRC_VIEWS_SYSTEM_DEPARTUSERLIST', N'D ep ar tU se rL is t', '', 1020, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1021, N'SRC_VIEWS_SYSTEM_MODULES_DEPARTWINDOW', N'D ep ar tW in do w', '', 1021, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1022, N'SRC_VIEWS_SYSTEM_MODULES_DEPTBASEINFO', N'D ep tB as eI nf o', '', 1022, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1023, N'SRC_VIEWS_SYSTEM_MODULES_DEPTROLEAUTHMODAL', N'D ep tR ol eA ut hM od al', '', 1023, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1024, N'SRC_VIEWS_SYSTEM_MODULES_DEPTROLEDATARULEMODAL', N'D ep tR ol eD at ar ul eM od al', '', 1024, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1025, N'SRC_VIEWS_SYSTEM_MODULES_DEPTROLEINFO', N'D ep tR ol eI nf o', '', 1025, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1026, N'SRC_VIEWS_SYSTEM_MODULES_DEPTROLEUSERMODAL', N'D ep tR ol eU se rM od al', '', 1026, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1027, N'SRC_VIEWS_SYSTEM_MODULES_DEPTUSERINFO', N'D ep tU se rI nf o', '', 1027, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1028, N'SRC_VIEWS_SYSTEM_DICTDELETELIST', N'D ic tD el et eL is t', '', 1028, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1029, N'SRC_VIEWS_SYSTEM_DICTITEMLIST', N'D ic tI te mL is t', '', 1029, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1030, N'SRC_VIEWS_SYSTEM_MODULES_DICTITEMMODAL', N'D ic tI te mM od al', '', 1030, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1031, N'SRC_VIEWS_SYSTEM_DICTLIST', N'D ic tL is t', '', 1031, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1032, N'SRC_VIEWS_SYSTEM_MODULES_DICTMODAL', N'D ic tM od al', '', 1032, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1033, N'SRC_VIEWS_SYSTEM_MODULES_GATEWAYROUTEMODAL', N'G at eW ay Ro ut eM od al', '', 1033, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1034, N'SRC_VIEWS_SYSTEM_MODULES_ICON_ICONS', N'I co ns', '', 1034, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1035, N'SRC_VIEWS_SYSTEM_LOGLIST', N'L og Li st', '', 1035, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1036, N'SRC_VIEWS_SYSTEM_NEWPERMISSIONLIST', N'N ew Pe rm is si on Li st', '', 1036, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1037, N'SRC_VIEWS_SYSTEM_MODULES_PASSWORDMODAL', N'P as sw or dM od al', '', 1037, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1038, N'SRC_VIEWS_SYSTEM_PERMISSIONDATARULELIST', N'P er mi ss io nD at aR ul eL is t', '', 1038, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1039, N'SRC_VIEWS_SYSTEM_MODULES_PERMISSIONDATARULEMODAL', N'P er mi ss io nD at aR ul eM od al', '', 1039, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1040, N'SRC_VIEWS_SYSTEM_PERMISSIONLIST', N'P er mi ss io nL is t', '', 1040, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1041, N'SRC_VIEWS_SYSTEM_MODULES_PERMISSIONMODAL', N'P er mi ss io nM od al', '', 1041, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1042, N'SRC_VIEWS_SYSTEM_QUARTZJOBLIST', N'Q ua rt zJ ob Li st', '', 1042, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1043, N'SRC_VIEWS_SYSTEM_MODULES_QUARTZJOBMODAL', N'Q ua rt zJ ob Mo da l', '', 1043, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1044, N'SRC_VIEWS_SYSTEM_MODULES_ROLEDATARULEMODAL', N'R ol eD at ar ul eM od al', '', 1044, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1045, N'SRC_VIEWS_SYSTEM_ROLELIST', N'R ol eL is t', '', 1045, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1046, N'SRC_VIEWS_SYSTEM_MODULES_ROLEMODAL', N'R ol eM od al', '', 1046, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1047, N'SRC_VIEWS_SYSTEM_ROLEUSERLIST', N'R ol eU se rL is t', '', 1047, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1048, N'SRC_VIEWS_SYSTEM_MODULES_SELECTUSERLISTMODAL', N'S el ec tU se rL is tM od al', '', 1048, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1049, N'SRC_VIEWS_SYSTEM_MODULES_SELECTUSERMODAL', N'S el ec tU se rM od al', '', 1049, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1050, N'SRC_VIEWS_SYSTEM_SYSANNOUNCEMENTLIST', N'S ys An no un ce me nt Li st', '', 1050, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1051, N'SRC_VIEWS_SYSTEM_MODULES_SYSANNOUNCEMENTMODAL', N'S ys An no un ce me nt Mo da l', '', 1051, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1052, N'SRC_VIEWS_SYSTEM_SYSCATEGORYLIST', N'S ys Ca te go ry Li st', '', 1052, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1053, N'SRC_VIEWS_SYSTEM_MODULES_SYSCATEGORYMODAL', N'S ys Ca te go ry Mo da l', '', 1053, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1054, N'SRC_VIEWS_SYSTEM_SYSCHECKRULELIST', N'S ys Ch ec kR ul eL is t', '', 1054, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1055, N'SRC_VIEWS_SYSTEM_MODULES_SYSCHECKRULEMODAL', N'S ys Ch ec kR ul eM od al', '', 1055, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1056, N'SRC_VIEWS_SYSTEM_MODULES_SYSCHECKRULETESTMODAL', N'S ys Ch ec kR ul eT es tM od al', '', 1056, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1057, N'SRC_VIEWS_SYSTEM_SYSDATASOURCELIST', N'S ys Da ta So ur ce Li st', '', 1057, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1058, N'SRC_VIEWS_SYSTEM_MODULES_SYSDATASOURCEMODAL', N'S ys Da ta So ur ce Mo da l', '', 1058, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1059, N'SRC_VIEWS_SYSTEM_MODULES_SYSDEPARTROLEMODAL', N'S ys De pa rt Ro le Mo da l', '', 1059, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1060, N'SRC_VIEWS_SYSTEM_SYSFILLRULELIST', N'S ys Fi ll Ru le Li st', '', 1060, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1061, N'SRC_VIEWS_SYSTEM_MODULES_SYSFILLRULEMODAL', N'S ys Fi ll Ru le Mo da l', '', 1061, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1062, N'SRC_VIEWS_SYSTEM_SYSGATEWAYROUTELIST', N'S ys Ga te wa yR ou te Li st', '', 1062, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1063, N'SRC_VIEWS_SYSTEM_SYSGATEWAYROUTELIST2', N'S ys Ga te wa yR ou te Li st2', '', 1063, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1064, N'SRC_VIEWS_SYSTEM_SYSPOSITIONLIST', N'S ys Po si ti on Li st', '', 1064, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1065, N'SRC_VIEWS_SYSTEM_MODULES_SYSPOSITIONMODAL', N'S ys Po si ti on Mo da l', '', 1065, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1066, N'SRC_VIEWS_SYSTEM_MODULES_SYSUSERAGENTMODAL', N'S ys Us er Ag en tM od al', '', 1066, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1067, N'SRC_VIEWS_SYSTEM_MODULES_TENANTFORM', N'T en an tF or m', '', 1067, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1068, N'SRC_VIEWS_SYSTEM_TENANTLIST', N'T en an tL is t', '', 1068, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1069, N'SRC_VIEWS_SYSTEM_MODULES_TENANTMODAL', N'T en an tM od al', '', 1069, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1070, N'SRC_VIEWS_SYSTEM_USERANNOUNCEMENTLIST', N'U se rA nn ou nc em en tL is t', '', 1070, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1071, N'SRC_VIEWS_SYSTEM_USERLIST', N'U se rL is t', '', 1071, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1072, N'SRC_VIEWS_SYSTEM_MODULES_USERMODAL', N'U se rM od al', '', 1072, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1073, N'SRC_VIEWS_SYSTEM_MODULES_USERRECYCLEBINMODAL', N'U se rR ec yc le Bi nM od al', '', 1073, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1074, N'SRC_VIEWS_SYSTEM_MODULES_USERROLEMODAL', N'U se rR ol eM od al', '', 1074, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1075, N'SRC_VIEWS_JEECG_REPORT_ANALYSIS', N'A na ly si s', '', 1075, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1076, N'SRC_VIEWS_JEECG_REPORT_ARCHIVESSTATISTICST', N'A rc hi ve sS ta ti st ic st', '', 1076, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1077, N'SRC_VIEWS_JEECG_MODULES_JEDITABLETABLE_DEFAULTTABLE', N'D ef au lt Ta bl e', '', 1077, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1078, N'SRC_VIEWS_JEECG_JVXEDEMO_LAYOUT_DEMO_ERPTEMPLATE', N'E rp Te mp la te', '', 1078, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1079, N'SRC_VIEWS_JEECG_HELLOWORLD', N'h el lo wo rl d', '', 1079, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1080, N'SRC_VIEWS_JEECG_HELLOWORLD2', N'h el lo wo rl d2', '', 1080, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1081, N'SRC_VIEWS_JEECG_IMAGCROPPER', N'I ma gC ro pp er', '', 1081, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1082, N'SRC_VIEWS_JEECG_IMAGPREVIEW', N'I ma gP re vi ew', '', 1082, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1083, N'SRC_VIEWS_JEECG_IMGDRAGSORT', N'I mg Dr ag So rt', '', 1083, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1084, N'SRC_VIEWS_JEECG_IMGTURNPAGE', N'I mg Tu rn Pa ge', '', 1084, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1085, N'SRC_VIEWS_JEECG_JVXEDEMO_LAYOUT_DEMO_INDEX', N'I nd ex', '', 1085, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1086, N'SRC_VIEWS_JEECG_INTERFACETEST', N'I nt er fa ce Te st', '', 1086, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1087, N'SRC_VIEWS_JEECG_JEECGDEMOLIST', N'J ee cg De mo Li st', '', 1087, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1088, N'SRC_VIEWS_JEECG_MODULES_JEECGDEMOMODAL', N'J ee cg De mo Mo da l', '', 1088, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1089, N'SRC_VIEWS_JEECG_MODULES_JEECGDEMOTABSMODAL', N'J ee cg De mo Ta bs Mo da l', '', 1089, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1090, N'SRC_VIEWS_JEECG_JEECGEDITABLETABLEEXAMPLE', N'J ee cg Ed it ab le Ta bl eE xa mp le', '', 1090, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1091, N'SRC_VIEWS_JEECG_TABLIST_JEECGORDERCUSTOMERLIST', N'J ee cg Or de rC us to me rL is t', '', 1091, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1092, N'SRC_VIEWS_JEECG_TABLIST_FORM_JEECGORDERCUSTOMERMODAL', N'J ee cg Or de rC us to me rM od al', '', 1092, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1093, N'SRC_VIEWS_JEECG_TABLIST_JEECGORDERDMAINLIST', N'J ee cg Or de rD Ma in Li st', '', 1093, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1094, N'SRC_VIEWS_JEECG_TABLIST_FORM_JEECGORDERDMAINMODAL', N'J ee cg Or de rD Ma in Mo da l', '', 1094, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1095, N'SRC_VIEWS_JEECG_JEECGORDERMAINLIST', N'J ee cg Or de rM ai nL is t', '', 1095, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1096, N'SRC_VIEWS_JEECG_JEECGORDERMAINLISTFORJEDITABLETABLE', N'J ee cg Or de rM ai nL is tF or JE di ta bl eT ab le', '', 1096, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1097, N'SRC_VIEWS_JEECG_MODULES_JEECGORDERMAINMODAL', N'J ee cg Or de rM ai nM od al', '', 1097, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1098, N'SRC_VIEWS_JEECG_MODULES_JEECGORDERMODALFORJEDITABLETABLE', N'J ee cg Or de rM od al Fo rJ Ed it ab le Ta bl e', '', 1098, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1099, N'SRC_VIEWS_JEECG_TABLIST_JEECGORDERTICKETLIST', N'J ee cg Or de rT ic ke tL is t', '', 1099, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1100, N'SRC_VIEWS_JEECG_TABLIST_FORM_JEECGORDERTICKETMODAL', N'J ee cg Or de rT ic ke tM od al', '', 1100, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1101, N'SRC_VIEWS_JEECG_JEECGPDFVIEW', N'J ee cg Pd fV ie w', '', 1101, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1102, N'SRC_VIEWS_JEECG_JEECGTREETABLE', N'J ee cg Tr ee Ta bl e', '', 1102, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1103, N'SRC_VIEWS_JEECG_JVXEDEMO_DEMO_JSBCDEMO', N'J SB CD em o', '', 1103, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1104, N'SRC_VIEWS_JEECG_JVXEDEMO_JVXEDEMO1', N'J Vx eD em o1', '', 1104, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1105, N'SRC_VIEWS_JEECG_JVXEDEMO_JVXEDEMO2', N'J Vx eD em o2', '', 1105, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1106, N'SRC_VIEWS_JEECG_JVXETABLEDEMO', N'J VX ET ab le De mo', '', 1106, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1107, N'SRC_VIEWS_JEECG_MODULES_PDFPREVIEWMODAL', N'P df Pr ev ie wM od al', '', 1107, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1108, N'SRC_VIEWS_JEECG_JVXEDEMO_DEMO_POPUPSUBTABLE', N'P op up Su bT ab le', '', 1108, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1109, N'SRC_VIEWS_JEECG_PRINTDEMO', N'P ri nt De mo', '', 1109, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1110, N'SRC_VIEWS_JEECG_MODULES_JEDITABLETABLE_READONLYTABLE', N'R ea dO nl yT ab le', '', 1110, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1111, N'SRC_VIEWS_JEECG_ROWSPANTABLE', N'R ow sp an Ta bl e', '', 1111, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1112, N'SRC_VIEWS_JEECG_SELECTDEMO', N'S el ec tD em o', '', 1112, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1113, N'SRC_VIEWS_JEECG_JVXEDEMO_DEMO_SOCKETRELOAD', N'S oc ke tR el oa d', '', 1113, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1114, N'SRC_VIEWS_JEECG_SPLITPANEL', N'S pl it Pa ne l', '', 1114, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1115, N'SRC_VIEWS_JEECG_MODULES_SPLITPANELA', N'S pl it Pa ne lA', '', 1115, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1116, N'SRC_VIEWS_JEECG_MODULES_SPLITPANELB', N'S pl it Pa ne lB', '', 1116, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1117, N'SRC_VIEWS_JEECG_MODULES_SPLITPANELMODAL', N'S pl it Pa ne lM od al', '', 1117, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1118, N'SRC_VIEWS_JEECG_MODULES_SUPERQUERYMODAL', N'S up er Qu er yM od al', '', 1118, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1119, N'SRC_VIEWS_JEECG_TABLEEXPANDESUB', N'T ab le Ex pa nd eS ub', '', 1119, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1120, N'SRC_VIEWS_JEECG_TABLETOTAL', N'T ab le To ta l', '', 1120, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1121, N'SRC_VIEWS_JEECG_JVXEDEMO_LAYOUT_DEMO_TEMPLATE1', N'T em pl at e1', '', 1121, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1122, N'SRC_VIEWS_JEECG_JVXEDEMO_LAYOUT_DEMO_TEMPLATE2', N'T em pl at e2', '', 1122, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1123, N'SRC_VIEWS_JEECG_JVXEDEMO_LAYOUT_DEMO_TEMPLATE3', N'T em pl at e3', '', 1123, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1124, N'SRC_VIEWS_JEECG_JVXEDEMO_LAYOUT_DEMO_TEMPLATE4', N'T em pl at e4', '', 1124, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1125, N'SRC_VIEWS_JEECG_JVXEDEMO_LAYOUT_DEMO_TEMPLATE5', N'T em pl at e5', '', 1125, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1126, N'SRC_VIEWS_JEECG_MODULES_JEDITABLETABLE_THREELINKAGE', N'T hr ee Li nk ag e', '', 1126, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1127, N'SRC_VIEWS_JEECG_REPORT_VISERCHARTDEMO', N'V is er Ch ar tD em o', '', 1127, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1128, N'SRC_VIEWS_JEECG_MODULES_VUECRONMODAL', N'V ue Cr on Mo da l', '', 1128, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1129, N'SRC_VIEWS_ACCOUNT_CENTER_PAGE_APP', N'A pp', '', 1129, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1130, N'SRC_VIEWS_ACCOUNT_CENTER_PAGE_ARTICLE', N'A rt ic le', '', 1130, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1131, N'SRC_VIEWS_ACCOUNT_SETTINGS_AVATARMODAL', N'A va ta rM od al', '', 1131, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1132, N'SRC_VIEWS_ACCOUNT_SETTINGS_BASESETTING', N'B as eS et ti ng', '', 1132, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1133, N'SRC_VIEWS_ACCOUNT_SETTINGS_BINDING', N'B in di ng', '', 1133, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1134, N'SRC_VIEWS_ACCOUNT_SETTINGS_CUSTOM', N'C us to m', '', 1134, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1135, N'SRC_VIEWS_ACCOUNT_SETTINGS_INDEX', N'I nd ex', '', 1135, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1136, N'SRC_VIEWS_ACCOUNT_CENTER_INDEX', N'I nd ex', '', 1136, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1137, N'SRC_VIEWS_ACCOUNT_SETTINGS_NOTIFICATION', N'N ot if ic at io n', '', 1137, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1138, N'SRC_VIEWS_ACCOUNT_CENTER_PAGE_PROJECT', N'P ro je ct', '', 1138, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1139, N'SRC_VIEWS_ACCOUNT_SETTINGS_SECURITY', N'S ec ur it y', '', 1139, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1140, N'SRC_VIEWS_EXAMPLES_PROFILE_ADVANCED_ADVANCED', N'A dv an ce d', '', 1140, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1141, N'SRC_VIEWS_EXAMPLES_FORM_ADVANCEDFORM_ADVANCEDFORM', N'A dv an ce dF or m', '', 1141, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1142, N'SRC_VIEWS_EXAMPLES_FORM_BASICFORM', N'B as ic Fo rm', '', 1142, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1143, N'SRC_VIEWS_EXAMPLES_LIST_CARDLIST', N'C ar dL is t', '', 1143, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1144, N'SRC_VIEWS_EXAMPLES_PROFILE_BASIC_INDEX', N'I nd ex', '', 1144, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1145, N'SRC_VIEWS_EXAMPLES_LIST_PERMISSIONLIST', N'P er mi ss io nL is t', '', 1145, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1146, N'SRC_VIEWS_EXAMPLES_FORM_ADVANCEDFORM_REPOSITORYFORM', N'R ep os it or yF or m', '', 1146, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1147, N'SRC_VIEWS_EXAMPLES_LIST_ROLELIST', N'R ol eL is t', '', 1147, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1148, N'SRC_VIEWS_EXAMPLES_LIST_MODULES_ROLEMODAL', N'R ol eM od al', '', 1148, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1149, N'SRC_VIEWS_EXAMPLES_LIST_SEARCH_SEARCHLAYOUT', N'S ea rc hL ay ou t', '', 1149, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1150, N'SRC_VIEWS_EXAMPLES_LIST_STANDARDLIST', N'S ta nd ar dL is t', '', 1150, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1151, N'SRC_VIEWS_EXAMPLES_FORM_STEPFORM_STEP1', N'S te p1', '', 1151, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1152, N'SRC_VIEWS_EXAMPLES_FORM_STEPFORM_STEP2', N'S te p2', '', 1152, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1153, N'SRC_VIEWS_EXAMPLES_FORM_STEPFORM_STEP3', N'S te p3', '', 1153, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1154, N'SRC_VIEWS_EXAMPLES_FORM_STEPFORM_STEPFORM', N'S te pF or m', '', 1154, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1155, N'SRC_VIEWS_EXAMPLES_LIST_TABLEINNEREDITLIST', N'T ab le In ne rE di tL is t', '', 1155, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1156, N'SRC_VIEWS_EXAMPLES_LIST_TABLELIST', N'T ab le Li st', '', 1156, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1157, N'SRC_VIEWS_EXAMPLES_FORM_ADVANCEDFORM_TASKFORM', N'T as kF or m', '', 1157, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1158, N'SRC_VIEWS_EXAMPLES_LIST_USERLIST', N'U se rL is t', '', 1158, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1159, N'SRC_VIEWS_EXCEPTION_403', N'403', '', 1159, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1160, N'SRC_VIEWS_EXCEPTION_404', N'404', '', 1160, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1161, N'SRC_VIEWS_EXCEPTION_500', N'500', '', 1161, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1162, N'SRC_VIEWS_EXCEPTION_EXCEPTIONPAGE', N'E xc ep ti on Pa ge', '', 1162, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1163, N'SRC_VIEWS_GANTTECHART_GANTT', N'G an tt', '', 1163, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1164, N'SRC_VIEWS_GANTTECHART_GANTTDIALOG', N'G an tt Di al og', '', 1164, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1165, N'SRC_VIEWS_MAIL_MODULES_MAILCONFIGFORM', N'M ai lC on fi gF or m', '', 1165, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1166, N'SRC_VIEWS_MAIL_MAILCONFIGLIST', N'M ai lC on fi gL is t', '', 1166, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1167, N'SRC_VIEWS_MAIL_MODULES_MAILCONFIGMODAL', N'M ai lC on fi gM od al', '', 1167, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1168, N'SRC_VIEWS_MAIL_MODULES_MAILCONFIGMODAL__STYLE_DRAWER', N'M ai lC on fi gM od al  S ty le#D ra we r', '', 1168, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1169, N'SRC_VIEWS_MAIL_MODULES_MAILTASKFORM', N'M ai lT as kF or m', '', 1169, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1170, N'SRC_VIEWS_MAIL_MAILTASKLIST', N'M ai lT as kL is t', '', 1170, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1171, N'SRC_VIEWS_MAIL_MODULES_MAILTASKMODAL', N'M ai lT as kM od al', '', 1171, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1172, N'SRC_VIEWS_MAIL_MODULES_MAILTASKMODAL__STYLE_DRAWER', N'M ai lT as kM od al  S ty le#D ra we r', '', 1172, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1173, N'SRC_VIEWS_RESULT_ERROR', N'E rr or', '', 1173, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1174, N'SRC_VIEWS_RESULT_RESULT', N'R es ul t', '', 1174, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1175, N'SRC_VIEWS_RESULT_SUCCESS', N'S uc ce ss', '', 1175, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1176, N'SRC_VIEWS_USER_ALTERATION_ALTERATION', N'A lt er at io n', '', 1176, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1177, N'SRC_VIEWS_USER_LOGIN', N'L og in', '', 1177, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1178, N'SRC_VIEWS_USER_LOGINSELECTTENANT', N'L og in Se le ct Te na nt', '', 1178, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1179, N'SRC_VIEWS_USER_REGISTER_REGISTER', N'R eg is te r', '', 1179, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1180, N'SRC_VIEWS_USER_REGISTER_REGISTERRESULT', N'R eg is te rR es ul t', '', 1180, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1181, N'SRC_VIEWS_USER_ALTERATION_STEP1', N'S te p1', '', 1181, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1182, N'SRC_VIEWS_USER_ALTERATION_STEP2', N'S te p2', '', 1182, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1183, N'SRC_VIEWS_USER_ALTERATION_STEP3', N'S te p3', '', 1183, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1184, N'SRC_VIEWS_USER_ALTERATION_STEP4', N'S te p4', '', 1184, '1', GETDATE(), GETDATE());
GO

INSERT INTO [dbo].[comconf_wf] ([id], [module_code], [module_name], [wf_url], [sort_order], [status], [create_time], [update_time]) 
VALUES (1185, N'SRC_VIEWS_USER_THIRD_THIRDLOGIN', N'T hi rd Lo gi n', '', 1185, '1', GETDATE(), GETDATE());
GO

-- ============================================
-- 瀹屾垚锛?
-- 鎬昏褰曟暟锛?(1186 - 1)
-- 鎵ц瀹屾垚鍚庤杩愯锛?
-- SET IDENTITY_INSERT [dbo].[comconf_wf] OFF
-- ============================================
SET IDENTITY_INSERT [dbo].[comconf_wf] OFF
GO
