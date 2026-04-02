-- ============================================
-- JIXIWMS 微服务数据库初始化脚本
-- 数据库：wms_basic (WMS 基础数据服务)
-- 创建日期：2026-03-29
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `wms_basic` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `wms_basic`;

-- ============================================
-- 1. 仓库表
-- ============================================
DROP TABLE IF EXISTS `base_warehouse`;
CREATE TABLE `base_warehouse` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `warehouse_code` varchar(50) NOT NULL COMMENT '仓库编码',
  `wh_name` varchar(100) NOT NULL COMMENT '仓库名称',
  `wh_type` varchar(20) DEFAULT NULL COMMENT '仓库类型 (原料仓/成品仓/半成品仓)',
  `address` varchar(200) DEFAULT NULL COMMENT '仓库地址',
  `manager` varchar(50) DEFAULT NULL COMMENT '负责人',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态 (0 停用/1 启用)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(4) DEFAULT '0' COMMENT '删除标识 (0 未删除/1 已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_warehouse_code` (`warehouse_code`),
  KEY `idx_wh_name` (`wh_name`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库信息表';

-- ============================================
-- 2. 仓位表
-- ============================================
DROP TABLE IF EXISTS `base_bin`;
CREATE TABLE `base_bin` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `bin_no` varchar(50) NOT NULL COMMENT '仓位编码',
  `bin_name` varchar(100) NOT NULL COMMENT '仓位名称',
  `warehouse_code` varchar(50) NOT NULL COMMENT '所属仓库编码',
  `storage_code` varchar(50) DEFAULT NULL COMMENT '储位编码',
  `bin_type` varchar(20) DEFAULT NULL COMMENT '仓位类型 (货架/平面/立体库)',
  `area_code` varchar(50) DEFAULT NULL COMMENT '区域编码',
  `row_no` varchar(20) DEFAULT NULL COMMENT '行号',
  `column_no` varchar(20) DEFAULT NULL COMMENT '列号',
  `level_no` varchar(20) DEFAULT NULL COMMENT '层号',
  `max_weight` decimal(10,2) DEFAULT NULL COMMENT '最大承重 (kg)',
  `max_volume` decimal(10,2) DEFAULT NULL COMMENT '最大容积 (m³)',
  `x_coordinate` int(11) DEFAULT NULL COMMENT 'X 坐标',
  `y_coordinate` int(11) DEFAULT NULL COMMENT 'Y 坐标',
  `z_coordinate` int(11) DEFAULT NULL COMMENT 'Z 坐标',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态 (0 停用/1 启用)',
  `lock_status` tinyint(4) DEFAULT '0' COMMENT '锁定状态 (0 未锁定/1 已锁定)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(4) DEFAULT '0' COMMENT '删除标识 (0 未删除/1 已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bin_no` (`bin_no`),
  KEY `idx_warehouse_code` (`warehouse_code`),
  KEY `idx_bin_name` (`bin_name`),
  KEY `idx_storage_code` (`storage_code`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓位信息表';

-- ============================================
-- 3. 物料表
-- ============================================
DROP TABLE IF EXISTS `base_goods`;
CREATE TABLE `base_goods` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `material_code` varchar(50) NOT NULL COMMENT '物料编码',
  `material_name` varchar(200) NOT NULL COMMENT '物料名称',
  `goods_spec` varchar(200) DEFAULT NULL COMMENT '规格型号',
  `goods_type` varchar(20) DEFAULT NULL COMMENT '物料类型 (原材料/半成品/成品)',
  `unit` varchar(20) DEFAULT NULL COMMENT '基本单位',
  `weight` decimal(10,3) DEFAULT NULL COMMENT '单重 (kg)',
  `volume` decimal(10,3) DEFAULT NULL COMMENT '体积 (m³)',
  `length` decimal(10,2) DEFAULT NULL COMMENT '长度 (mm)',
  `width` decimal(10,2) DEFAULT NULL COMMENT '宽度 (mm)',
  `height` decimal(10,2) DEFAULT NULL COMMENT '高度 (mm)',
  `category_id` bigint(20) DEFAULT NULL COMMENT '分类 ID',
  `brand` varchar(100) DEFAULT NULL COMMENT '品牌',
  `origin` varchar(100) DEFAULT NULL COMMENT '产地',
  `shelf_life` int(11) DEFAULT NULL COMMENT '保质期 (天)',
  `storage_condition` varchar(200) DEFAULT NULL COMMENT '存储条件',
  `dangerous_level` varchar(20) DEFAULT NULL COMMENT '危险等级',
  `batch_manage` tinyint(4) DEFAULT '1' COMMENT '是否批次管理 (0 否/1 是)',
  `sn_manage` tinyint(4) DEFAULT '0' COMMENT '是否序列号管理 (0 否/1 是)',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态 (0 停用/1 启用)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(4) DEFAULT '0' COMMENT '删除标识 (0 未删除/1 已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_material_code` (`material_code`),
  KEY `idx_material_name` (`material_name`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物料信息表';

-- ============================================
-- 4. 供应商表
-- ============================================
DROP TABLE IF EXISTS `base_supply`;
CREATE TABLE `base_supply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `supplier_code` varchar(50) NOT NULL COMMENT '供应商编码',
  `supplier_name` varchar(200) NOT NULL COMMENT '供应商名称',
  `supply_type` varchar(20) DEFAULT NULL COMMENT '供应商类型 (生产商/经销商/物流商)',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) DEFAULT NULL COMMENT '联系邮箱',
  `address` varchar(200) DEFAULT NULL COMMENT '地址',
  `province` varchar(50) DEFAULT NULL COMMENT '省份',
  `city` varchar(50) DEFAULT NULL COMMENT '城市',
  `district` varchar(50) DEFAULT NULL COMMENT '区县',
  `credit_code` varchar(100) DEFAULT NULL COMMENT '统一社会信用代码',
  `tax_no` varchar(100) DEFAULT NULL COMMENT '税务登记号',
  `bank_name` varchar(100) DEFAULT NULL COMMENT '开户银行',
  `bank_account` varchar(50) DEFAULT NULL COMMENT '银行账号',
  `payment_terms` varchar(50) DEFAULT NULL COMMENT '付款条件',
  `delivery_lead_time` int(11) DEFAULT NULL COMMENT '交货提前期 (天)',
  `min_order_qty` int(11) DEFAULT NULL COMMENT '最小起订量',
  `quality_level` varchar(20) DEFAULT NULL COMMENT '质量等级 (A/B/C)',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态 (0 停用/1 启用)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(4) DEFAULT '0' COMMENT '删除标识 (0 未删除/1 已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_supplier_code` (`supplier_code`),
  KEY `idx_supplier_name` (`supplier_name`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商信息表';

-- ============================================
-- 5. 客户表
-- ============================================
DROP TABLE IF EXISTS `base_customer`;
CREATE TABLE `base_customer` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `customer_code` varchar(50) NOT NULL COMMENT '客户编码',
  `customer_name` varchar(200) NOT NULL COMMENT '客户名称',
  `customer_type` varchar(20) DEFAULT NULL COMMENT '客户类型 (经销商/终端客户/电商)',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) DEFAULT NULL COMMENT '联系邮箱',
  `address` varchar(200) DEFAULT NULL COMMENT '地址',
  `province` varchar(50) DEFAULT NULL COMMENT '省份',
  `city` varchar(50) DEFAULT NULL COMMENT '城市',
  `district` varchar(50) DEFAULT NULL COMMENT '区县',
  `credit_code` varchar(100) DEFAULT NULL COMMENT '统一社会信用代码',
  `payment_terms` varchar(50) DEFAULT NULL COMMENT '付款条件',
  `credit_limit` decimal(15,2) DEFAULT NULL COMMENT '信用额度',
  `sales_level` varchar(20) DEFAULT NULL COMMENT '销售等级 (VIP/普通)',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态 (0 停用/1 启用)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(4) DEFAULT '0' COMMENT '删除标识 (0 未删除/1 已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_customer_code` (`customer_code`),
  KEY `idx_customer_name` (`customer_name`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户信息表';

-- ============================================
-- 6. 字典表
-- ============================================
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `dict_code` varchar(50) NOT NULL COMMENT '字典编码',
  `dict_name` varchar(100) NOT NULL COMMENT '字典名称',
  `dict_type` varchar(20) DEFAULT NULL COMMENT '字典类型',
  `parent_id` bigint(20) DEFAULT '0' COMMENT '父级 ID',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态 (0 停用/1 启用)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(4) DEFAULT '0' COMMENT '删除标识 (0 未删除/1 已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dict_code` (`dict_code`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典表';

-- ============================================
-- 7. 字典项表
-- ============================================
DROP TABLE IF EXISTS `sys_dict_item`;
CREATE TABLE `sys_dict_item` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `dict_id` bigint(20) NOT NULL COMMENT '字典 ID',
  `item_code` varchar(50) NOT NULL COMMENT '字典项编码',
  `item_name` varchar(100) NOT NULL COMMENT '字典项名称',
  `item_value` varchar(200) DEFAULT NULL COMMENT '字典项值',
  `extend1` varchar(200) DEFAULT NULL COMMENT '扩展字段 1',
  `extend2` varchar(200) DEFAULT NULL COMMENT '扩展字段 2',
  `sort` int(11) DEFAULT '0' COMMENT '排序',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态 (0 停用/1 启用)',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(4) DEFAULT '0' COMMENT '删除标识 (0 未删除/1 已删除)',
  PRIMARY KEY (`id`),
  KEY `idx_dict_id` (`dict_id`),
  KEY `idx_item_code` (`item_code`),
  KEY `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典项表';

-- ============================================
-- 初始化测试数据
-- ============================================

-- 插入仓库数据
INSERT INTO `base_warehouse` (`warehouse_code`, `wh_name`, `wh_type`, `address`, `manager`, `phone`, `status`) VALUES
('WH001', '原材料仓库', '原料仓', '广东省深圳市南山区科技园路 1 号', '张三', '13800138001', 1),
('WH002', '半成品仓库', '半成品仓', '广东省深圳市南山区科技园路 2 号', '李四', '13800138002', 1),
('WH003', '成品仓库', '成品仓', '广东省深圳市南山区科技园路 3 号', '王五', '13800138003', 1);

-- 插入仓位数据
INSERT INTO `base_bin` (`bin_no`, `bin_name`, `warehouse_code`, `storage_code`, `bin_type`, `area_code`, `row_no`, `column_no`, `level_no`, `status`) VALUES
('BIN001', 'A 区 -01 行 -01 列 -01 层', 'WH001', 'ST001', '货架', 'AREA-A', '01', '01', '01', 1),
('BIN002', 'A 区 -01 行 -01 列 -02 层', 'WH001', 'ST002', '货架', 'AREA-A', '01', '01', '02', 1),
('BIN003', 'A 区 -01 行 -02 列 -01 层', 'WH001', 'ST003', '货架', 'AREA-A', '01', '02', '01', 1),
('BIN004', 'B 区 -01 行 -01 列 -01 层', 'WH002', 'ST004', '货架', 'AREA-B', '01', '01', '01', 1),
('BIN005', 'C 区 -01 行 -01 列 -01 层', 'WH003', 'ST005', '平面', 'AREA-C', '01', '01', '01', 1);

-- 插入物料数据
INSERT INTO `base_goods` (`material_code`, `material_name`, `goods_spec`, `goods_type`, `unit`, `weight`, `category_id`, `batch_manage`, `status`) VALUES
('MAT001', '电阻器', 'RT-10KΩ-±1%', '原材料', '个', 0.001, 1, 1, 1),
('MAT002', '电容器', 'CC-100nF-±10%', '原材料', '个', 0.002, 1, 1, 1),
('MAT003', '集成电路', 'IC-ATMEGA328P', '原材料', '个', 0.005, 1, 1, 1),
('PROD001', '智能控制器', 'ZK-2026-A', '成品', '台', 0.5, 2, 1, 1),
('PROD002', '物联网网关', 'IOT-GW-001', '成品', '台', 1.2, 2, 1, 1);

-- 插入供应商数据
INSERT INTO `base_supply` (`supplier_code`, `supplier_name`, `supply_type`, `contact_person`, `contact_phone`, `address`, `quality_level`, `status`) VALUES
('SUP001', '深圳电子科技有限公司', '生产商', '陈经理', '13900139001', '深圳市福田区', 'A', 1),
('SUP002', '上海元器件有限公司', '经销商', '刘经理', '13900139002', '上海市浦东新区', 'A', 1),
('SUP003', '北京半导体公司', '生产商', '张经理', '13900139003', '北京市海淀区', 'B', 1);

-- 插入客户数据
INSERT INTO `base_customer` (`customer_code`, `customer_name`, `customer_type`, `contact_person`, `contact_phone`, `address`, `sales_level`, `status`) VALUES
('CUST001', '华为技术有限公司', '终端客户', '赵经理', '13700137001', '深圳市龙岗区', 'VIP', 1),
('CUST002', '中兴通讯股份有限公司', '终端客户', '钱经理', '13700137002', '深圳市南山区', 'VIP', 1),
('CUST003', '比亚迪股份有限公司', '终端客户', '孙经理', '13700137003', '深圳市坪山区', '普通', 1);

-- 插入字典数据
INSERT INTO `sys_dict` (`dict_code`, `dict_name`, `dict_type`, `parent_id`, `sort`, `status`) VALUES
('WAREHOUSE_TYPE', '仓库类型', 'wms', 0, 1, 1),
('BIN_TYPE', '仓位类型', 'wms', 0, 2, 1),
('GOODS_TYPE', '物料类型', 'wms', 0, 3, 1),
('UNIT', '单位', 'wms', 0, 4, 1);

INSERT INTO `sys_dict_item` (`dict_id`, `item_code`, `item_name`, `item_value`, `sort`, `status`) VALUES
(1, 'RAW', '原料仓', '1', 1, 1),
(1, 'SEMI', '半成品仓', '2', 2, 1),
(1, 'FINISHED', '成品仓', '3', 3, 1),
(2, 'SHELF', '货架', '1', 1, 1),
(2, 'FLAT', '平面', '2', 2, 1),
(2, 'AUTO', '立体库', '3', 3, 1),
(3, 'RAW_MAT', '原材料', '1', 1, 1),
(3, 'SEMI_PROD', '半成品', '2', 2, 1),
(3, 'FINISHED_PROD', '成品', '3', 3, 1),
(4, 'PCS', '个', '1', 1, 1),
(4, 'SET', '套', '2', 2, 1),
(4, 'BOX', '箱', '3', 3, 1);

-- ============================================
-- 其他 WMS 微服务数据库说明
-- ============================================

-- wms_inbound (入库服务数据库)
-- 主要表：busi_im (入库单), busi_im_box (入庫箱明细), busi_im_info (入库单明细)

-- wms_outbound (出库服务数据库)
-- 主要表：busi_om (出库单), busi_om_info (出库单明细), busi_pick (拣货任务)

-- wms_inventory (库存服务数据库)
-- 主要表：busi_stock (库存), busi_stock_wv (库存视图), busi_task (任务), busi_task_im (入库任务), busi_task_om (出库任务)

-- wms_pda (PDA 服务数据库)
-- 主要表：lw_pda_check_log (PDA 校验日志), busi_scan_log (扫描记录)

-- wms_print (打印服务数据库)
-- 主要表：print_template (打印模板), print_log (打印日志)

-- wms_agv (AGV 服务数据库)
-- 主要表：agv_task (AGV 任务), agv_device (AGV 设备), sps_binding (SPS 绑定关系)
