-- ----------------------------
-- Database structure for MES 主数据管理模块
-- ----------------------------
DROP DATABASE IF EXISTS `mes_md`;
CREATE DATABASE `mes_md` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `mes_md`;

-- ----------------------------
-- Table structure for md_item (物料主数据表)
-- ----------------------------
DROP TABLE IF EXISTS `md_item`;
CREATE TABLE `md_item` (
  `item_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '物料 ID',
  `item_code` VARCHAR(64) NOT NULL COMMENT '物料编码',
  `item_name` VARCHAR(255) NOT NULL COMMENT '物料名称',
  `item_type` VARCHAR(32) DEFAULT 'PRODUCT' COMMENT '物料类型 (PRODUCT 产品/SEMI 半成品/MATERIAL 原材料/AUXILIARY 辅料)',
  `spec_model` VARCHAR(255) DEFAULT NULL COMMENT '规格型号',
  `unit` VARCHAR(32) DEFAULT 'PCS' COMMENT '单位 (PCS 个/KG 千克/M 米)',
  `safety_stock` DECIMAL(14,2) DEFAULT 0 COMMENT '安全库存',
  `max_stock` DECIMAL(14,2) DEFAULT 0 COMMENT '最大库存',
  `enable_flag` CHAR(1) DEFAULT 'Y' COMMENT '是否启用 (Y 是/N 否)',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志 (0 代表存在 1 代表删除)',
  PRIMARY KEY (`item_id`),
  UNIQUE KEY `uk_item_code` (`item_code`) USING BTREE,
  KEY `idx_item_type` (`item_type`) USING BTREE,
  KEY `idx_enable_flag` (`enable_flag`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='物料主数据表';

-- ----------------------------
-- Table structure for md_item_category (物料分类表)
-- ----------------------------
DROP TABLE IF EXISTS `md_item_category`;
CREATE TABLE `md_item_category` (
  `category_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类 ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父分类 ID',
  `category_code` VARCHAR(64) NOT NULL COMMENT '分类编码',
  `category_name` VARCHAR(128) NOT NULL COMMENT '分类名称',
  `order_num` INT DEFAULT 0 COMMENT '排序',
  `enable_flag` CHAR(1) DEFAULT 'Y' COMMENT '是否启用',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`category_id`),
  UNIQUE KEY `uk_category_code` (`category_code`) USING BTREE,
  KEY `idx_parent_id` (`parent_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='物料分类表';

-- ----------------------------
-- Table structure for md_bom (BOM 主表)
-- ----------------------------
DROP TABLE IF EXISTS `md_bom`;
CREATE TABLE `md_bom` (
  `bom_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'BOM ID',
  `bom_code` VARCHAR(64) NOT NULL COMMENT 'BOM 编码',
  `bom_name` VARCHAR(255) NOT NULL COMMENT 'BOM 名称',
  `product_id` BIGINT NOT NULL COMMENT '产品物料 ID',
  `product_code` VARCHAR(64) NOT NULL COMMENT '产品编码',
  `product_name` VARCHAR(255) NOT NULL COMMENT '产品名称',
  `version` VARCHAR(32) DEFAULT 'V1.0' COMMENT '版本号',
  `status` VARCHAR(32) DEFAULT 'PREPARE' COMMENT '状态 (PREPARE 准备/ACTIVE 生效/OBSOLETE 作废)',
  `enable_flag` CHAR(1) DEFAULT 'Y' COMMENT '是否启用',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`bom_id`),
  UNIQUE KEY `uk_bom_code` (`bom_code`) USING BTREE,
  KEY `idx_product_id` (`product_id`) USING BTREE,
  KEY `idx_version` (`version`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='BOM 主表';

-- ----------------------------
-- Table structure for md_bom_item (BOM 子项表)
-- ----------------------------
DROP TABLE IF EXISTS `md_bom_item`;
CREATE TABLE `md_bom_item` (
  `bom_item_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'BOM 子项 ID',
  `bom_id` BIGINT NOT NULL COMMENT 'BOM ID',
  `item_id` BIGINT NOT NULL COMMENT '子项物料 ID',
  `item_code` VARCHAR(64) NOT NULL COMMENT '子项物料编码',
  `item_name` VARCHAR(255) NOT NULL COMMENT '子项物料名称',
  `quantity` DECIMAL(14,2) NOT NULL DEFAULT 0 COMMENT '用量',
  `unit` VARCHAR(32) DEFAULT 'PCS' COMMENT '单位',
  `loss_rate` DECIMAL(5,2) DEFAULT 0 COMMENT '损耗率 (%)',
  `order_num` INT DEFAULT 0 COMMENT '排序',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`bom_item_id`),
  KEY `idx_bom_id` (`bom_id`) USING BTREE,
  KEY `idx_item_id` (`item_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='BOM 子项表';

-- ----------------------------
-- Table structure for md_route (工艺路线主表)
-- ----------------------------
DROP TABLE IF EXISTS `md_route`;
CREATE TABLE `md_route` (
  `route_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '工艺路线 ID',
  `route_code` VARCHAR(64) NOT NULL COMMENT '工艺路线编码',
  `route_name` VARCHAR(255) NOT NULL COMMENT '工艺路线名称',
  `product_id` BIGINT DEFAULT NULL COMMENT '适用产品 ID',
  `product_code` VARCHAR(64) DEFAULT NULL COMMENT '适用产品编码',
  `version` VARCHAR(32) DEFAULT 'V1.0' COMMENT '版本号',
  `status` VARCHAR(32) DEFAULT 'PREPARE' COMMENT '状态 (PREPARE 准备/ACTIVE 生效/OBSOLETE 作废)',
  `enable_flag` CHAR(1) DEFAULT 'Y' COMMENT '是否启用',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`route_id`),
  UNIQUE KEY `uk_route_code` (`route_code`) USING BTREE,
  KEY `idx_product_id` (`product_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='工艺路线主表';

-- ----------------------------
-- Table structure for md_route_process (工艺路线工序明细表)
-- ----------------------------
DROP TABLE IF EXISTS `md_route_process`;
CREATE TABLE `md_route_process` (
  `route_process_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '路线工序 ID',
  `route_id` BIGINT NOT NULL COMMENT '工艺路线 ID',
  `process_id` BIGINT NOT NULL COMMENT '工序 ID',
  `process_code` VARCHAR(64) NOT NULL COMMENT '工序编码',
  `process_name` VARCHAR(128) NOT NULL COMMENT '工序名称',
  `order_num` INT NOT NULL DEFAULT 0 COMMENT '工序顺序',
  `workcenter_id` BIGINT DEFAULT NULL COMMENT '工作中心 ID',
  `default_pre_time` INT DEFAULT 0 COMMENT '标准准备时间 (分钟)',
  `default_suf_time` INT DEFAULT 0 COMMENT '标准后处理时间 (分钟)',
  `color_code` VARCHAR(32) DEFAULT NULL COMMENT '甘特图显示颜色',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`route_process_id`),
  KEY `idx_route_id` (`route_id`) USING BTREE,
  KEY `idx_process_id` (`process_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='工艺路线工序明细表';

-- ----------------------------
-- Table structure for md_workcenter (工作中心表)
-- ----------------------------
DROP TABLE IF EXISTS `md_workcenter`;
CREATE TABLE `md_workcenter` (
  `workcenter_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '工作中心 ID',
  `workcenter_code` VARCHAR(64) NOT NULL COMMENT '工作中心编码',
  `workcenter_name` VARCHAR(128) NOT NULL COMMENT '工作中心名称',
  `workcenter_type` VARCHAR(32) DEFAULT 'WORKSTATION' COMMENT '类型 (WORKSTATION 工作站/PRODUCTION_LINE 生产线)',
  `capacity` DECIMAL(14,2) DEFAULT 0 COMMENT '产能',
  `capacity_unit` VARCHAR(32) DEFAULT 'PCS' COMMENT '产能单位',
  `enable_flag` CHAR(1) DEFAULT 'Y' COMMENT '是否启用',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`workcenter_id`),
  UNIQUE KEY `uk_workcenter_code` (`workcenter_code`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='工作中心表';

-- ----------------------------
-- Table structure for md_machine (设备台账表)
-- ----------------------------
DROP TABLE IF EXISTS `md_machine`;
CREATE TABLE `md_machine` (
  `machine_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '设备 ID',
  `machine_code` VARCHAR(64) NOT NULL COMMENT '设备编码',
  `machine_name` VARCHAR(255) NOT NULL COMMENT '设备名称',
  `workcenter_id` BIGINT DEFAULT NULL COMMENT '所属工作中心 ID',
  `spec_model` VARCHAR(255) DEFAULT NULL COMMENT '规格型号',
  `manufacturer` VARCHAR(255) DEFAULT NULL COMMENT '制造商',
  `purchase_date` DATE DEFAULT NULL COMMENT '购买日期',
  `enable_flag` CHAR(1) DEFAULT 'Y' COMMENT '是否启用',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`machine_id`),
  UNIQUE KEY `uk_machine_code` (`machine_code`) USING BTREE,
  KEY `idx_workcenter_id` (`workcenter_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='设备台账表';

-- ----------------------------
-- Table structure for md_process (标准工序库表)
-- ----------------------------
DROP TABLE IF EXISTS `md_process`;
CREATE TABLE `md_process` (
  `process_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '工序 ID',
  `process_code` VARCHAR(64) NOT NULL COMMENT '工序编码',
  `process_name` VARCHAR(128) NOT NULL COMMENT '工序名称',
  `process_type` VARCHAR(32) DEFAULT 'MANUAL' COMMENT '工序类型 (MANUAL 手动/AUTO 自动)',
  `attention` VARCHAR(500) DEFAULT NULL COMMENT '工艺要求/注意事项',
  `enable_flag` CHAR(1) DEFAULT 'Y' COMMENT '是否启用',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志',
  PRIMARY KEY (`process_id`),
  UNIQUE KEY `uk_process_code` (`process_code`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='标准工序库表';

-- ----------------------------
-- Initial data for demonstration
-- ----------------------------

-- 插入物料分类示例数据
INSERT INTO `md_item_category` VALUES 
(1, 0, 'CAT001', '成品', 1, 'Y', NULL, 'admin', NOW(), '', NOW(), '0'),
(2, 0, 'CAT002', '半成品', 2, 'Y', NULL, 'admin', NOW(), '', NOW(), '0'),
(3, 0, 'CAT003', '原材料', 3, 'Y', NULL, 'admin', NOW(), '', NOW(), '0');

-- 插入工作中心示例数据
INSERT INTO `md_workcenter` VALUES 
(1, 'WC001', '机加工中心工作中心', 'WORKSTATION', 1000.00, 'PCS', 'Y', NULL, 'admin', NOW(), '', NOW(), '0'),
(2, 'WC002', '装配线', 'PRODUCTION_LINE', 500.00, 'PCS', 'Y', NULL, 'admin', NOW(), '', NOW(), '0');

-- 插入标准工序示例数据
INSERT INTO `md_process` VALUES 
(1, 'PROC001', '下料', 'MANUAL', '注意材料利用率', 'Y', NULL, 'admin', NOW(), '', NOW(), '0'),
(2, 'PROC002', '粗加工', 'AUTO', '精度控制在±0.1mm', 'Y', NULL, 'admin', NOW(), '', NOW(), '0'),
(3, 'PROC003', '精加工', 'AUTO', '精度控制在±0.01mm', 'Y', NULL, 'admin', NOW(), '', NOW(), '0'),
(4, 'PROC004', '组装', 'MANUAL', '按装配工艺要求操作', 'Y', NULL, 'admin', NOW(), '', NOW(), '0'),
(5, 'PROC005', '检验', 'MANUAL', '按检验标准执行', 'Y', NULL, 'admin', NOW(), '', NOW(), '0');
