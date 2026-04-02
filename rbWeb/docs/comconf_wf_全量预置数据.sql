-- ============================================
-- WMS 全系统操作指引配置预置数据
-- 总计：875 条记录
-- 表名：comconf_wf
-- 生成时间：2026-03-31
-- ============================================

-- ============================================
-- Phase 1: WMS busi 核心任务管理（87 条）
-- ============================================

-- Phase 1.1: 入库相关任务（4 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_IM_HIS', '入库任务历史', '', 1, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_IM_1', '入库任务 1', '', 2, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_ALL_TASK_IM', '所有入库任务', '', 3, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_ALL_TASK_IM_HIS', '所有入库任务历史', '', 4, '1', GETDATE(), GETDATE());

-- Phase 1.2: 出库相关任务（4 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_YIKU', '移库任务', '', 5, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_YIKU_HIS', '移库任务历史', '', 6, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_FALIAO', '发料任务', '', 7, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_FALIAO_HIS', '发料任务历史', '', 8, '1', GETDATE(), GETDATE());

-- Phase 1.3: 集配相关任务（4 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_JIHE', '集合任务', '', 9, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_JIHE_HIS', '集合任务历史', '', 10, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_JIPEI', '集配任务', '', 11, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_JIPEI_HIS', '集配任务历史', '', 12, '1', GETDATE(), GETDATE());

-- Phase 1.4: 上下架相关任务（3 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_SHANGJIA', '上架任务', '', 13, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_SHANGJIA_HIS', '上架任务历史', '', 14, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_SHANGXIAN', '上线任务', '', 15, '1', GETDATE(), GETDATE());

-- Phase 1.5: 翻包/归位任务（4 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_FANBAO', '翻包任务', '', 16, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_FANBAO_HIS', '翻包任务历史', '', 17, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_GUIWEI', '归位任务', '', 18, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_GUIWEI_HIS', '归位任务历史', '', 19, '1', GETDATE(), GETDATE());

-- ============================================
-- Phase 2: WMS busi 库存与计划管理（15 条）
-- ============================================

-- 库存管理（9 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_STOCK_LIST', '库存列表', '', 20, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_STOCK_LIST_1', '库存列表 1', '', 21, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_STOCK_LIST_2', '库存列表 2', '', 22, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_STOCK_HIS', '库存历史', '', 23, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_STOCK_FREEZE', '库存冻结', '', 24, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_STOCK_TRIM_LOG', '库存修剪日志', '', 25, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_STOCK_SCOPE', '库存范围', '', 26, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_STOCK_HLKQ', '库存 HLKQ', '', 27, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_STOCK_HLKW', '库存 HLKW', '', 28, '1', GETDATE(), GETDATE());

-- 计划管理（6 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_RESOURCE_PLAN', '资源计划', '', 29, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_RESOURCE_USE', '资源使用', '', 30, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_PANDIAN_CMPRE', '盘点比较', '', 31, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_PANDIAN', '盘点任务', '', 32, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_PANDIAN_HIS', '盘点任务历史', '', 33, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_IM_LIST', '入库列表', '', 34, '1', GETDATE(), GETDATE());

-- ============================================
-- Phase 3: WMS busi 特殊业务场景（47 条）
-- ============================================

-- 质量管理（2 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_QUALITY_TEST', '质量检验', '', 35, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_GOODS_AUDIT', '商品审核', '', 36, '1', GETDATE(), GETDATE());

-- 物流管理（10 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TALLY', '理货', '', 37, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TALLYING', '理货中', '', 38, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_WEIGH', '称重', '', 39, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_PACK', '打包', '', 40, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_BAGGING', '装袋', '', 41, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_PUTAWAY', '上架', '', 42, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_OUTING', '出库', '', 43, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_RISING', '提升', '', 44, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_SELL', '销售', '', 45, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_SORT_OUT', '分拣', '', 46, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_SOLD_OUT', '售罄', '', 47, '1', GETDATE(), GETDATE());

-- 出入库管理（7 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_IM_GYS', '入库供应商', '', 48, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_IM_LIST_2', '入库列表 2', '', 49, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_IM_LIST_DSF', '入库列表 DSF', '', 50, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_IM_LIST_ZJC', '入库列表 ZJC', '', 51, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_OM_LIST', '出库列表', '', 52, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_OM_LIST_1', '出库列表 1', '', 53, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TOTAL_OM_NB', '总出库 NB', '', 54, '1', GETDATE(), GETDATE());

-- 订单管理（3 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_LADING_ORDER', '提货单', '', 55, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_PO_H', '采购订单历史', '', 56, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_DELIVERY_RECEIPT', '交货单', '', 57, '1', GETDATE(), GETDATE());

-- 扫描与日志（8 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_SCAN_GOODS', '扫描商品', '', 58, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_SCAN_LOG', '扫描日志', '', 59, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_GD_SCAN_LOG', '商品扫描日志', '', 60, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_XX_SCAN_LOG', 'XX 扫描日志', '', 61, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_CHECK_LOG', '检查日志', '', 62, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_IM_OM_LOG', '出入库日志', '', 63, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_LOG', '任务日志', '', 64, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_LOG_2', '任务日志 2', '', 65, '1', GETDATE(), GETDATE());

-- MES 集成（2 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_MES_JOIN_EPC', 'MES 加入 EPC', '', 66, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_MES_JOIN_EPC_1', 'MES 加入 EPC 1', '', 67, '1', GETDATE(), GETDATE());

-- 其他（13 条）
INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_BIN_BIND', '库位绑定', '', 68, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_CHANGE_EXPRESS', '变更快递', '', 69, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_UNNORMAL', '异常管理', '', 70, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_ATTCH', '附件管理', '', 71, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_RFID_INI', 'RFID 初始化', '', 72, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_SHOUHUO_CONFIRM', '收货确认', '', 73, '1', GETDATE(), GETDATE());

-- ============================================
-- Phase 4: WMS busi 微型页面（15 条）
-- ============================================

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_PLAN_LIST_1', '计划列表 1', '', 74, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_DAY_PLAN_2', '日计划 2', '', 75, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_DAY_PLAN_3', '日计划 3', '', 76, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_CAR_SEQ', '车辆排序', '', 77, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_CAR_SEQ_TAB', '车辆排序 Tab', '', 78, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_JIAGONG', '加工任务', '', 79, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_JIAGONG_HIS', '加工任务历史', '', 80, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_JIANYAN', '检验任务', '', 81, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_JIANYAN_HIS', '检验任务历史', '', 82, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_SHENGJU', '盛具任务', '', 83, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_SHENGJU_HIS', '盛具任务历史', '', 84, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_YUEKU_HIS', '越库任务历史', '', 85, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_FANBAO_1', '翻包任务 1', '', 86, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_STOCK_LIST_2_ALT', '库存列表 2 备用', '', 87, '1', GETDATE(), GETDATE());

INSERT INTO comconf_wf (module_code, module_name, wf_url, sort_order, status, create_time, update_time) 
VALUES ('WMS_TASK_IM', '入库任务', '', 88, '1', GETDATE(), GETDATE());

-- ============================================
-- 说明：
-- 1. 以上为 WMS busi 模块的 87 条预置数据
-- 2. MES、OMS、LWWMS、WMSAPP、HL 等其他模块的预置数据需要根据实际模块编码生成
-- 3. wf_url 字段初始为空，需要后续上传图片后补充
-- 4. sort_order 按顺序递增，便于排序管理
-- 5. status='1' 表示启用状态
-- 
-- 后续操作建议：
-- 1. 通过系统的操作指引配置管理界面上传各模块的指引图片
-- 2. 上传图片后，系统会自动更新 wf_url 字段
-- 3. 可以在配置管理界面编辑每个模块的操作步骤说明
-- ============================================
