-- MES 生产工单管理模块 - 数据库表结构
-- 版本：v1.0
-- 日期：2026-04-01

-- 生产工单表
CREATE TABLE IF NOT EXISTS `mes_production_order` (
  `id` varchar(64) NOT NULL COMMENT '主键 ID',
  `order_no` varchar(64) NOT NULL COMMENT '工单编号',
  `product_code` varchar(64) DEFAULT NULL COMMENT '产品编码',
  `product_name` varchar(255) DEFAULT NULL COMMENT '产品名称',
  `product_spec` varchar(255) DEFAULT NULL COMMENT '产品规格型号',
  `plan_qty` int(11) DEFAULT NULL COMMENT '计划数量',
  `completed_qty` int(11) DEFAULT 0 COMMENT '已完成数量',
  `reject_qty` int(11) DEFAULT 0 COMMENT '不合格品数量',
  `unit` varchar(32) DEFAULT NULL COMMENT '单位',
  `plan_start_date` datetime DEFAULT NULL COMMENT '计划开始日期',
  `plan_end_date` datetime DEFAULT NULL COMMENT '计划结束日期',
  `actual_start_date` datetime DEFAULT NULL COMMENT '实际开始日期',
  `actual_end_date` datetime DEFAULT NULL COMMENT '实际结束日期',
  `priority` int(11) DEFAULT 3 COMMENT '优先级 (1-紧急，2-优先，3-普通，4-低)',
  `status` varchar(16) DEFAULT '0' COMMENT '状态 (0-待下达，1-已下达，2-生产中，3-已完工，4-已关闭)',
  `workshop_code` varchar(64) DEFAULT NULL COMMENT '车间编码',
  `production_line_code` varchar(64) DEFAULT NULL COMMENT '生产线编码',
  `work_center_code` varchar(64) DEFAULT NULL COMMENT '工作中心编码',
  `process_route_code` varchar(64) DEFAULT NULL COMMENT '工艺路线编码',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `sys_org_code` varchar(64) DEFAULT NULL COMMENT '所属部门',
  `del_flag` int(11) DEFAULT 0 COMMENT '删除标志 (0-未删除，1-已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_product_code` (`product_code`),
  KEY `idx_status` (`status`),
  KEY `idx_workshop` (`workshop_code`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MES 生产工单表';

-- 工序计划表
CREATE TABLE IF NOT EXISTS `mes_operation_plan` (
  `id` varchar(64) NOT NULL COMMENT '主键 ID',
  `production_order_id` varchar(64) DEFAULT NULL COMMENT '工单 ID',
  `order_no` varchar(64) DEFAULT NULL COMMENT '工单编号',
  `operation_code` varchar(64) DEFAULT NULL COMMENT '工序编码',
  `operation_name` varchar(255) DEFAULT NULL COMMENT '工序名称',
  `operation_seq` int(11) DEFAULT NULL COMMENT '工序顺序',
  `work_center_code` varchar(64) DEFAULT NULL COMMENT '工作中心编码',
  `work_center_name` varchar(255) DEFAULT NULL COMMENT '工作中心名称',
  `plan_qty` int(11) DEFAULT NULL COMMENT '计划数量',
  `pass_qty` int(11) DEFAULT 0 COMMENT '合格数量',
  `reject_qty` int(11) DEFAULT 0 COMMENT '不合格数量',
  `scrap_qty` int(11) DEFAULT 0 COMMENT '报废数量',
  `standard_time` decimal(10,2) DEFAULT NULL COMMENT '标准工时 (分钟)',
  `actual_time` decimal(10,2) DEFAULT NULL COMMENT '实际工时 (分钟)',
  `plan_start_time` datetime DEFAULT NULL COMMENT '计划开始时间',
  `plan_end_time` datetime DEFAULT NULL COMMENT '计划结束时间',
  `actual_start_time` datetime DEFAULT NULL COMMENT '实际开始时间',
  `actual_end_time` datetime DEFAULT NULL COMMENT '实际结束时间',
  `status` varchar(16) DEFAULT '0' COMMENT '状态 (0-待生产，1-生产中，2-已完成，3-已暂停)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建日期',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新日期',
  `del_flag` int(11) DEFAULT 0 COMMENT '删除标志 (0-未删除，1-已删除)',
  PRIMARY KEY (`id`),
  KEY `idx_production_order_id` (`production_order_id`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_operation_code` (`operation_code`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MES 工序计划表';

-- 初始化测试数据
INSERT INTO `mes_production_order` VALUES 
('MO202604001', 'MO202604001', 'P001', '产品 A', 'A-001', 100, 0, 0, 'PCS', 
 '2026-04-10 08:00:00', '2026-04-15 18:00:00', NULL, NULL, 2, '0', 
 'WS001', 'PL001', 'WC001', 'PR001', '紧急工单', 'admin', NOW(), NULL, NULL, 'PROD', 0),
 
('MO202604002', 'MO202604002', 'P002', '产品 B', 'B-002', 200, 0, 0, 'PCS',
 '2026-04-12 08:00:00', '2026-04-18 18:00:00', NULL, NULL, 3, '0',
 'WS001', 'PL002', 'WC002', 'PR002', '常规生产', 'admin', NOW(), NULL, NULL, 'PROD', 0);

-- 工序计划测试数据
INSERT INTO `mes_operation_plan` VALUES
('OP202604001', 'MO202604001', 'MO202604001', 'OP001', '下料', 10, 'WC001', '下料中心', 
 100, 0, 0, 0, 60.00, NULL,
 '2026-04-10 08:00:00', '2026-04-10 18:00:00', NULL, NULL, '0', '第一道工序', 
 'admin', NOW(), NULL, NULL, 0),
 
('OP202604002', 'MO202604001', 'MO202604001', 'OP002', '加工', 20, 'WC002', '加工中心',
 100, 0, 0, 0, 120.00, NULL,
 '2026-04-11 08:00:00', '2026-04-12 18:00:00', NULL, NULL, '0', '第二道工序',
 'admin', NOW(), NULL, NULL, 0),
 
('OP202604003', 'MO202604001', 'MO202604001', 'OP003', '组装', 30, 'WC003', '组装线',
 100, 0, 0, 0, 90.00, NULL,
 '2026-04-13 08:00:00', '2026-04-14 18:00:00', NULL, NULL, '0', '第三道工序',
 'admin', NOW(), NULL, NULL, 0),
 
('OP202604004', 'MO202604001', 'MO202604001', 'OP004', '检验', 40, 'WC004', '质检中心',
 100, 0, 0, 0, 30.00, NULL,
 '2026-04-15 08:00:00', '2026-04-15 18:00:00', NULL, NULL, '0', '第四道工序',
 'admin', NOW(), NULL, NULL, 0);
