-- =============================================
-- 供应商协同门户 (sup) 模块数据库表结构
-- 数据库：MySQL
-- 版本：v1.0
-- 日期：2026-04-01
-- =============================================

-- 禁用外键检查
SET FOREIGN_KEY_CHECKS = 0;

-- =============================================
-- 1. 供应商信息表
-- =============================================
DROP TABLE IF EXISTS `sup_supplier_info`;
CREATE TABLE `sup_supplier_info` (
  `id` varchar(64) NOT NULL COMMENT '主键 ID',
  `supplier_code` varchar(64) NOT NULL COMMENT '供应商编码',
  `supplier_name` varchar(255) NOT NULL COMMENT '供应商名称',
  `contact_person` varchar(64) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(32) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(128) DEFAULT NULL COMMENT '邮箱',
  `address` varchar(512) DEFAULT NULL COMMENT '地址',
  `credit_level` varchar(16) DEFAULT NULL COMMENT '信用等级 (AAA/AA/A/BBB/BB/B/CCC/CC/C)',
  `credit_score` decimal(5,2) DEFAULT NULL COMMENT '信用分数 (0-100)',
  `last_assess_time` datetime DEFAULT NULL COMMENT '最后评估时间',
  `status` varchar(16) DEFAULT 'ACTIVE' COMMENT '状态 (ACTIVE 启用/INACTIVE 停用)',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `del_flag` tinyint(1) DEFAULT 0 COMMENT '删除标志 (0-未删除，1-已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_supplier_code` (`supplier_code`),
  KEY `idx_supplier_name` (`supplier_name`),
  KEY `idx_credit_level` (`credit_level`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商信息表';

-- =============================================
-- 2. 供应商信用记录表
-- =============================================
DROP TABLE IF EXISTS `sup_credit_record`;
CREATE TABLE `sup_credit_record` (
  `id` varchar(64) NOT NULL COMMENT '主键 ID',
  `supplier_code` varchar(64) NOT NULL COMMENT '供应商编码',
  `record_type` varchar(32) DEFAULT NULL COMMENT '记录类型 (ASSESSMENT 评估/REWARD 奖励/PENALTY 惩罚)',
  `score_change` decimal(5,2) DEFAULT NULL COMMENT '分数变化 (+/-)',
  `reason` varchar(512) DEFAULT NULL COMMENT '原因',
  `reference_no` varchar(64) DEFAULT NULL COMMENT '关联单号',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_code` (`supplier_code`),
  KEY `idx_record_type` (`record_type`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商信用记录表';

-- =============================================
-- 3. 供应商绩效统计表
-- =============================================
DROP TABLE IF EXISTS `sup_performance_stats`;
CREATE TABLE `sup_performance_stats` (
  `id` varchar(64) NOT NULL COMMENT '主键 ID',
  `supplier_code` varchar(64) NOT NULL COMMENT '供应商编码',
  `stats_month` varchar(16) NOT NULL COMMENT '统计月份 (yyyy-MM)',
  `total_orders` int(11) DEFAULT 0 COMMENT '总订单数',
  `on_time_deliveries` int(11) DEFAULT 0 COMMENT '及时交货数',
  `total_qty` decimal(16,4) DEFAULT 0 COMMENT '总数量',
  `pass_qty` decimal(16,4) DEFAULT 0 COMMENT '合格数量',
  `reconciliation_count` int(11) DEFAULT 0 COMMENT '对账次数',
  `accurate_reconciliations` int(11) DEFAULT 0 COMMENT '准确对账数',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_supplier_month` (`supplier_code`, `stats_month`),
  KEY `idx_stats_month` (`stats_month`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商绩效统计表';

-- =============================================
-- 4. 供应商交货计划表
-- =============================================
DROP TABLE IF EXISTS `sup_delivery_schedule`;
CREATE TABLE `sup_delivery_schedule` (
  `id` varchar(64) NOT NULL COMMENT '主键 ID',
  `supplier_code` varchar(64) NOT NULL COMMENT '供应商编码',
  `delivery_no` varchar(64) NOT NULL COMMENT '交货单号',
  `plan_delivery_date` date DEFAULT NULL COMMENT '计划交货日期',
  `actual_delivery_date` date DEFAULT NULL COMMENT '实际交货日期',
  `status` varchar(16) DEFAULT 'PLANNED' COMMENT '状态 (PLANNED 计划/SCHEDULED 已排程/IN_PROGRESS 进行中/COMPLETED 已完成/CANCELLED 已取消)',
  `warehouse_code` varchar(64) DEFAULT NULL COMMENT '仓库编码',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_delivery_no` (`delivery_no`),
  KEY `idx_supplier_code` (`supplier_code`),
  KEY `idx_plan_delivery_date` (`plan_delivery_date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商交货计划表';

-- =============================================
-- 5. 供应商交货通知表
-- =============================================
DROP TABLE IF EXISTS `sup_delivery_notice`;
CREATE TABLE `sup_delivery_notice` (
  `id` varchar(64) NOT NULL COMMENT '主键 ID',
  `supplier_code` varchar(64) NOT NULL COMMENT '供应商编码',
  `notice_no` varchar(64) NOT NULL COMMENT '通知单号',
  `delivery_no` varchar(64) DEFAULT NULL COMMENT '交货单号',
  `plan_delivery_date` date DEFAULT NULL COMMENT '计划交货日期',
  `warehouse_code` varchar(64) DEFAULT NULL COMMENT '仓库编码',
  `status` varchar(16) DEFAULT 'PENDING' COMMENT '状态 (PENDING 待处理/CONFIRMED 已确认/REJECTED 已拒绝)',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_notice_no` (`notice_no`),
  KEY `idx_supplier_code` (`supplier_code`),
  KEY `idx_delivery_no` (`delivery_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商交货通知表';

-- =============================================
-- 6. 供应商对账单表
-- =============================================
DROP TABLE IF EXISTS `sup_reconciliation`;
CREATE TABLE `sup_reconciliation` (
  `id` varchar(64) NOT NULL COMMENT '主键 ID',
  `supplier_code` varchar(64) NOT NULL COMMENT '供应商编码',
  `reconciliation_no` varchar(64) NOT NULL COMMENT '对账单号',
  `start_date` date DEFAULT NULL COMMENT '开始日期',
  `end_date` date DEFAULT NULL COMMENT '结束日期',
  `total_amount` decimal(16,2) DEFAULT 0 COMMENT '总金额',
  `status` varchar(16) DEFAULT 'PENDING' COMMENT '状态 (PENDING 待确认/CONFIRMED 已确认/CANCELLED 已取消)',
  `confirm_by` varchar(64) DEFAULT NULL COMMENT '确认人',
  `confirm_date` date DEFAULT NULL COMMENT '确认日期',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_reconciliation_no` (`reconciliation_no`),
  KEY `idx_supplier_code` (`supplier_code`),
  KEY `idx_start_date` (`start_date`),
  KEY `idx_end_date` (`end_date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商对账单表';

-- =============================================
-- 7. 供应商消息通知表
-- =============================================
DROP TABLE IF EXISTS `sup_message`;
CREATE TABLE `sup_message` (
  `id` varchar(64) NOT NULL COMMENT '主键 ID',
  `supplier_code` varchar(64) NOT NULL COMMENT '供应商编码',
  `message_type` varchar(32) DEFAULT NULL COMMENT '消息类型 (DELIVERY 交货/RECONCILIATION 对账/CREDIT 信用)',
  `title` varchar(255) DEFAULT NULL COMMENT '标题',
  `content` text COMMENT '内容',
  `is_read` tinyint(1) DEFAULT 0 COMMENT '是否已读 (0-未读，1-已读)',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `send_time` datetime DEFAULT NULL COMMENT '发送时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_supplier_code` (`supplier_code`),
  KEY `idx_message_type` (`message_type`),
  KEY `idx_is_read` (`is_read`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商消息通知表';

-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- =============================================
-- 初始化数据
-- =============================================

-- 插入测试供应商数据
INSERT INTO `sup_supplier_info` VALUES 
('1001', 'SUP001', '某某原材料供应商 A', '张三', '13800138001', 'zhangsan@sup001.com', 'XX 省 XX 市 XX 区', 'AAA', 95.50, NOW(), 'ACTIVE', '优质供应商', 'admin', NOW(), 'admin', NOW(), 0),
('1002', 'SUP002', '某某零部件供应商 B', '李四', '13800138002', 'lisi@sup002.com', 'XX 省 XX 市 XX 区', 'AA', 88.00, NOW(), 'ACTIVE', '良好供应商', 'admin', NOW(), 'admin', NOW(), 0),
('1003', 'SUP003', '某某包装材料供应商 C', '王五', '13800138003', 'wangwu@sup003.com', 'XX 省 XX 市 XX 区', 'A', 82.50, NOW(), 'ACTIVE', '一般供应商', 'admin', NOW(), 'admin', NOW(), 0);

-- 插入测试绩效统计数据
INSERT INTO `sup_performance_stats` VALUES 
('2001', 'SUP001', '2026-04', 50, 48, 5000.0000, 4900.0000, 1, 1, NOW(), NOW()),
('2002', 'SUP002', '2026-04', 30, 27, 3000.0000, 2850.0000, 1, 1, NOW(), NOW()),
('2003', 'SUP003', '2026-04', 20, 18, 2000.0000, 1900.0000, 1, 0, NOW(), NOW());

-- =============================================
-- 说明
-- =============================================
-- 1. 所有表使用 InnoDB 引擎，支持事务
-- 2. 字符集使用 utf8mb4，支持 emoji 等特殊字符
-- 3. 主键统一使用 varchar(64)，可使用 UUID
-- 4. 金额字段使用 decimal 类型，保证精度
-- 5. 日期时间使用 datetime 类型
-- 6. 索引覆盖常用查询条件
-- 7. 包含软删除字段 (del_flag)
-- 8. 包含审计字段 (create_by, create_time, update_by, update_time)
