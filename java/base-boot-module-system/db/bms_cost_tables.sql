-- ============================================
-- BMS 计费管理模块数据库表恢复脚本
-- ============================================
-- 执行日期：2026-03-30
-- 适用系统：JIXIWMS 智能制造平台
-- 数据库：MySQL 5.7+
-- ============================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for bms_cost (计费主表)
-- ----------------------------
DROP TABLE IF EXISTS `bms_cost`;
CREATE TABLE `bms_cost` (
  `id` varchar(64) NOT NULL COMMENT '主键',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `sys_org_code` varchar(50) DEFAULT NULL COMMENT '所属部门',
  `is_del` int(11) DEFAULT 0 COMMENT '逻辑删除',
  `tenant_id` varchar(50) DEFAULT NULL COMMENT '租户 ID',
  `cost_no` varchar(100) DEFAULT NULL COMMENT '计费单号',
  `cost_name` varchar(200) DEFAULT NULL COMMENT '计费名称',
  `cost_type` varchar(50) DEFAULT NULL COMMENT '费用类型',
  `cost_obj_type` varchar(50) DEFAULT NULL COMMENT '计费对象类型',
  `cost_obj_no` varchar(100) DEFAULT NULL COMMENT '计费对象编号',
  `cost_obj_name` varchar(200) DEFAULT NULL COMMENT '计费对象名称',
  `cost_so_sum` decimal(18,4) DEFAULT NULL COMMENT '计费数量',
  `cost_so_unit` varchar(20) DEFAULT NULL COMMENT '计费单位',
  `cost_so_date` datetime DEFAULT NULL COMMENT '计费日期',
  `status` varchar(20) DEFAULT NULL COMMENT '状态',
  `warehouse_code` varchar(50) DEFAULT NULL COMMENT '仓库编号',
  `im_no` varchar(100) DEFAULT NULL COMMENT '关联单号',
  `service_code` varchar(50) DEFAULT NULL COMMENT '增值服务编号',
  `attr1` varchar(200) DEFAULT NULL COMMENT '备用 1',
  `attr2` varchar(200) DEFAULT NULL COMMENT '备用 2',
  `attr3` varchar(200) DEFAULT NULL COMMENT '备用 3',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cost_no` (`cost_no`),
  KEY `idx_cost_type` (`cost_type`),
  KEY `idx_cost_obj_no` (`cost_obj_no`),
  KEY `idx_warehouse_code` (`warehouse_code`),
  KEY `idx_im_no` (`im_no`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费主表';

-- ----------------------------
-- Table structure for bms_cost_detail (计费明细表)
-- ----------------------------
DROP TABLE IF EXISTS `bms_cost_detail`;
CREATE TABLE `bms_cost_detail` (
  `id` varchar(64) NOT NULL COMMENT '主键',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `sys_org_code` varchar(50) DEFAULT NULL COMMENT '所属部门',
  `is_del` int(11) DEFAULT 0 COMMENT '逻辑删除',
  `tenant_id` varchar(50) DEFAULT NULL COMMENT '租户 ID',
  `cost_so_no` varchar(100) DEFAULT NULL COMMENT '计费来源单号',
  `cost_so_name` varchar(200) DEFAULT NULL COMMENT '计费来源名称',
  `cost_obj_type` varchar(50) DEFAULT NULL COMMENT '计费对象类型',
  `cost_obj_no` varchar(100) DEFAULT NULL COMMENT '计费对象编号',
  `cost_obj_name` varchar(200) DEFAULT NULL COMMENT '计费对象名称',
  `cost_so_sum` decimal(18,4) DEFAULT NULL COMMENT '来源数量',
  `cost_so_unit` varchar(20) DEFAULT NULL COMMENT '来源单位',
  `cost_so_date` datetime DEFAULT NULL COMMENT '来源日期',
  `warehouse_code` varchar(50) DEFAULT NULL COMMENT '仓库',
  `im_no` varchar(100) DEFAULT NULL COMMENT '关联单号',
  `attr1` varchar(200) DEFAULT NULL COMMENT '订单类型',
  `attr2` varchar(200) DEFAULT NULL COMMENT '数据类型',
  `status` varchar(20) DEFAULT NULL COMMENT '状态',
  `zhekou_lv` decimal(10,4) DEFAULT NULL COMMENT '折扣率',
  `zhekou_time` datetime DEFAULT NULL COMMENT '折扣时间',
  `zhekou_type` varchar(50) DEFAULT NULL COMMENT '折扣类型',
  `cost_zhekou_co_bhsj` decimal(18,4) DEFAULT NULL COMMENT '折扣前不含税金额',
  `cost_zhekou_co_yhsj` decimal(18,4) DEFAULT NULL COMMENT '折扣前含税金额',
  `service_code` varchar(50) DEFAULT NULL COMMENT '服务编号',
  `material_code` varchar(50) DEFAULT NULL COMMENT '物料件号',
  `material_name` varchar(200) DEFAULT NULL COMMENT '物料名称',
  PRIMARY KEY (`id`),
  KEY `idx_cost_so_no` (`cost_so_no`),
  KEY `idx_cost_obj_no` (`cost_obj_no`),
  KEY `idx_warehouse_code` (`warehouse_code`),
  KEY `idx_im_no` (`im_no`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费明细表';

-- ----------------------------
-- Table structure for bms_cost_source (计费来源表)
-- ----------------------------
DROP TABLE IF EXISTS `bms_cost_source`;
CREATE TABLE `bms_cost_source` (
  `id` varchar(64) NOT NULL COMMENT '主键',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `sys_org_code` varchar(50) DEFAULT NULL COMMENT '所属部门',
  `is_del` int(11) DEFAULT 0 COMMENT '逻辑删除',
  `tenant_id` varchar(50) DEFAULT NULL COMMENT '租户 ID',
  `cost_so_no` varchar(100) DEFAULT NULL COMMENT '计费单号',
  `cost_so_desc` varchar(200) DEFAULT NULL COMMENT '费用描述',
  `cost_obj_type` varchar(50) DEFAULT NULL COMMENT '计费对象类型',
  `cost_obj_no` varchar(100) DEFAULT NULL COMMENT '计费对象编号',
  `cost_obj_name` varchar(200) DEFAULT NULL COMMENT '计费对象名称',
  `material_name` varchar(200) DEFAULT NULL COMMENT '物料名称',
  `material_code` varchar(50) DEFAULT NULL COMMENT '物料件号',
  `cost_so_sum` decimal(18,4) DEFAULT NULL COMMENT '来源数量',
  `cost_so_unit` varchar(20) DEFAULT NULL COMMENT '来源单位',
  `cost_so_date` datetime DEFAULT NULL COMMENT '来源日期',
  `status` varchar(20) DEFAULT NULL COMMENT '状态',
  `warehouse_code` varchar(50) DEFAULT NULL COMMENT '仓库',
  `im_no` varchar(100) DEFAULT NULL COMMENT '关联单号',
  `accessory_no` varchar(100) DEFAULT NULL COMMENT '附件单号',
  `service_code` varchar(50) DEFAULT NULL COMMENT '增值服务编号',
  `attr1` varchar(200) DEFAULT NULL COMMENT '备用 1',
  `attr2` varchar(200) DEFAULT NULL COMMENT '备用 2',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cost_so_no` (`cost_so_no`),
  KEY `idx_cost_obj_no` (`cost_obj_no`),
  KEY `idx_warehouse_code` (`warehouse_code`),
  KEY `idx_im_no` (`im_no`),
  KEY `idx_service_code` (`service_code`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费来源表';

-- ----------------------------
-- Table structure for bms_cost_rule_h (计费规则主表)
-- ----------------------------
DROP TABLE IF EXISTS `bms_cost_rule_h`;
CREATE TABLE `bms_cost_rule_h` (
  `id` varchar(64) NOT NULL COMMENT '主键',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `sys_org_code` varchar(50) DEFAULT NULL COMMENT '所属部门',
  `is_del` int(11) DEFAULT 0 COMMENT '逻辑删除',
  `tenant_id` varchar(50) DEFAULT NULL COMMENT '租户 ID',
  `rule_no` varchar(100) DEFAULT NULL COMMENT '规则编号',
  `rule_name` varchar(200) DEFAULT NULL COMMENT '规则名称',
  `rule_type` varchar(50) DEFAULT NULL COMMENT '规则类型',
  `cost_type` varchar(50) DEFAULT NULL COMMENT '费用类型',
  `warehouse_code` varchar(50) DEFAULT NULL COMMENT '适用仓库',
  `goods_type` varchar(50) DEFAULT NULL COMMENT '适用物料类型',
  `supplier_code` varchar(50) DEFAULT NULL COMMENT '适用供应商',
  `dept_code` varchar(50) DEFAULT NULL COMMENT '适用部门',
  `price_formula` varchar(500) DEFAULT NULL COMMENT '计价公式',
  `unit_price` decimal(18,4) DEFAULT NULL COMMENT '单价',
  `min_qty` decimal(18,4) DEFAULT NULL COMMENT '最小计费数量',
  `max_qty` decimal(18,4) DEFAULT NULL COMMENT '最大计费数量',
  `zhekou_lv` decimal(10,4) DEFAULT NULL COMMENT '折扣率',
  `zhekou_time` datetime DEFAULT NULL COMMENT '折扣时间',
  `zhekou_type` varchar(50) DEFAULT NULL COMMENT '折扣类型',
  `status` varchar(20) DEFAULT NULL COMMENT '状态',
  `start_date` datetime DEFAULT NULL COMMENT '生效日期',
  `end_date` datetime DEFAULT NULL COMMENT '失效日期',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_rule_no` (`rule_no`),
  KEY `idx_rule_type` (`rule_type`),
  KEY `idx_cost_type` (`cost_type`),
  KEY `idx_warehouse_code` (`warehouse_code`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费规则主表';

-- ----------------------------
-- Table structure for bms_cost_rule_i (计费规则明细表)
-- ----------------------------
DROP TABLE IF EXISTS `bms_cost_rule_i`;
CREATE TABLE `bms_cost_rule_i` (
  `id` varchar(64) NOT NULL COMMENT '主键',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `sys_org_code` varchar(50) DEFAULT NULL COMMENT '所属部门',
  `is_del` int(11) DEFAULT 0 COMMENT '逻辑删除',
  `tenant_id` varchar(50) DEFAULT NULL COMMENT '租户 ID',
  `rule_h_id` varchar(64) DEFAULT NULL COMMENT '主表 ID',
  `rule_no` varchar(100) DEFAULT NULL COMMENT '规则编号',
  `item_type` varchar(50) DEFAULT NULL COMMENT '项目类型',
  `item_code` varchar(100) DEFAULT NULL COMMENT '项目编码',
  `item_name` varchar(200) DEFAULT NULL COMMENT '项目名称',
  `item_value` varchar(500) DEFAULT NULL COMMENT '项目值',
  `calc_order` int(11) DEFAULT 0 COMMENT '计算顺序',
  `is_active` int(11) DEFAULT 1 COMMENT '是否启用',
  PRIMARY KEY (`id`),
  KEY `idx_rule_h_id` (`rule_h_id`),
  KEY `idx_rule_no` (`rule_no`),
  KEY `idx_item_type` (`item_type`),
  KEY `idx_calc_order` (`calc_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计费规则明细表';

-- ----------------------------
-- Table structure for bms_cost_type (费用类型表)
-- ----------------------------
DROP TABLE IF EXISTS `bms_cost_type`;
CREATE TABLE `bms_cost_type` (
  `id` varchar(64) NOT NULL COMMENT '主键',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `sys_org_code` varchar(50) DEFAULT NULL COMMENT '所属部门',
  `is_del` int(11) DEFAULT 0 COMMENT '逻辑删除',
  `tenant_id` varchar(50) DEFAULT NULL COMMENT '租户 ID',
  `type_code` varchar(50) NOT NULL COMMENT '类型编码',
  `type_name` varchar(200) NOT NULL COMMENT '类型名称',
  `parent_code` varchar(50) DEFAULT NULL COMMENT '父级编码',
  `level` int(11) DEFAULT 1 COMMENT '层级',
  `sort` int(11) DEFAULT 0 COMMENT '排序',
  `is_leaf` int(11) DEFAULT 1 COMMENT '是否叶子节点',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `status` varchar(20) DEFAULT '1' COMMENT '状态',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_code` (`type_code`),
  KEY `idx_parent_code` (`parent_code`),
  KEY `idx_level` (`level`),
  KEY `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='费用类型表';

-- ----------------------------
-- 初始化费用类型基础数据
-- ----------------------------
INSERT INTO `bms_cost_type` (`id`, `type_code`, `type_name`, `parent_code`, `level`, `sort`, `is_leaf`, `description`, `status`) VALUES
('1', 'TRANSPORT', '运输费', NULL, 1, 1, 1, '包括送货、提货等运输费用', '1'),
('2', 'STORAGE', '仓储费', NULL, 1, 2, 1, '包括仓储保管费用', '1'),
('3', 'HANDLING', '装卸费', NULL, 1, 3, 1, '包括装卸、搬运费用', '1'),
('4', 'PROCESSING', '加工费', NULL, 1, 4, 1, '包括分拣、包装等加工费用', '1'),
('5', 'SERVICE', '服务费', NULL, 1, 5, 1, '包括增值服务费', '1'),
('6', 'OTHER', '其他费用', NULL, 1, 6, 1, '其他杂项费用', '1');

-- ----------------------------
-- 示例数据：计费规则（可根据实际情况调整）
-- ----------------------------
INSERT INTO `bms_cost_rule_h` (`id`, `rule_no`, `rule_name`, `rule_type`, `cost_type`, `warehouse_code`, `price_formula`, `unit_price`, `status`, `start_date`) VALUES
('RULE001', 'RULE-TRANS-001', '标准运输费率', 'FIXED', 'TRANSPORT', NULL, 'qty * unit_price', 5.00, '1', NOW()),
('RULE002', 'RULE-STOR-001', '标准仓储费率', 'FIXED', 'STORAGE', NULL, 'qty * unit_price * days', 0.50, '1', NOW());

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 数据库表恢复完成
-- ============================================
-- 总计创建 6 个表：
-- 1. bms_cost - 计费主表
-- 2. bms_cost_detail - 计费明细表
-- 3. bms_cost_source - 计费来源表
-- 4. bms_cost_rule_h - 计费规则主表
-- 5. bms_cost_rule_i - 计费规则明细表
-- 6. bms_cost_type - 费用类型表
--
-- 初始化数据：
-- - 6 条费用类型基础数据
-- - 2 条示例计费规则
-- ============================================
