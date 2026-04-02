-- =============================================
-- Phase 5 Task 4: 智能采购决策推荐系统
-- Database Schema Design
-- Author: AI Assistant
-- Date: 2026-04-12
-- =============================================

-- ----------------------------
-- Table 1: 采购需求预测表
-- ----------------------------
DROP TABLE IF EXISTS `pred_purchase_requirement`;
CREATE TABLE `pred_purchase_requirement` (
    `id` VARCHAR(64) NOT NULL COMMENT '主键 ID',
    `prediction_no` VARCHAR(50) NOT NULL COMMENT '预测编号 (PRED-YYYYMMDD-XXX)',
    `prediction_date` DATE NOT NULL COMMENT '预测日期',
    `material_code` VARCHAR(50) NOT NULL COMMENT '物料编码',
    `material_name` VARCHAR(200) NOT NULL COMMENT '物料名称',
    `specification` VARCHAR(200) COMMENT '规格型号',
    `warehouse_code` VARCHAR(50) COMMENT '仓库编码',
    
    -- 预测数据
    `forecast_demand` DECIMAL(18,4) NOT NULL DEFAULT 0.0000 COMMENT '预测需求量',
    `current_stock` DECIMAL(18,4) DEFAULT 0.0000 COMMENT '当前库存',
    `safety_stock` DECIMAL(18,4) DEFAULT 0.0000 COMMENT '安全库存',
    `in_transit_qty` DECIMAL(18,4) DEFAULT 0.0000 COMMENT '在途数量',
    `allocated_qty` DECIMAL(18,4) DEFAULT 0.0000 COMMENT '已分配数量',
    
    -- 净需求计算
    `net_requirement` DECIMAL(18,4) DEFAULT 0.0000 COMMENT '净需求 ( forecast - stock + safety )',
    `suggested_order_qty` DECIMAL(18,4) DEFAULT 0.0000 COMMENT '建议订购量',
    
    -- 时间窗口
    `demand_start_date` DATE COMMENT '需求开始日期',
    `demand_end_date` DATE COMMENT '需求结束日期',
    `expected_arrival_date` DATE COMMENT '期望到货日期',
    
    -- 预测算法
    `algorithm_type` VARCHAR(50) COMMENT '算法类型 (ARIMA/Prophet/LSTM/Combined)',
    `confidence_level` DECIMAL(5,2) DEFAULT 0.00 COMMENT '置信度 (%)',
    `accuracy_rate` DECIMAL(5,2) DEFAULT 0.00 COMMENT '准确率 (%)',
    
    `status` VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态 (DRAFT/PENDING/APPROVED/REJECTED/CANCELLED)',
    `created_by` VARCHAR(64) COMMENT '创建人',
    `approved_by` VARCHAR(64) COMMENT '审批人',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_prediction_no` (`prediction_no`) USING BTREE,
    INDEX `idx_material_code` (`material_code`) USING BTREE,
    INDEX `idx_prediction_date` (`prediction_date`) USING BTREE,
    INDEX `idx_status` (`status`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='采购需求预测表';

-- ----------------------------
-- Table 2: 采购建议方案表
-- ----------------------------
DROP TABLE IF EXISTS `plan_purchase_recommendation`;
CREATE TABLE `plan_purchase_recommendation` (
    `id` VARCHAR(64) NOT NULL COMMENT '主键 ID',
    `recommendation_no` VARCHAR(50) NOT NULL COMMENT '建议编号 (REC-YYYYMMDD-XXX)',
    `generate_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成日期',
    `material_code` VARCHAR(50) NOT NULL COMMENT '物料编码',
    `material_name` VARCHAR(200) NOT NULL COMMENT '物料名称',
    `specification` VARCHAR(200) COMMENT '规格型号',
    
    -- 供应商信息
    `supplier_code` VARCHAR(50) NOT NULL COMMENT '推荐供应商编码',
    `supplier_name` VARCHAR(200) NOT NULL COMMENT '推荐供应商名称',
    `supplier_rank` INT DEFAULT 1 COMMENT '供应商排名',
    
    -- 价格信息
    `unit_price` DECIMAL(18,2) DEFAULT 0.00 COMMENT '单价',
    `total_amount` DECIMAL(18,2) DEFAULT 0.00 COMMENT '总金额',
    `currency` VARCHAR(10) DEFAULT 'CNY' COMMENT '币种',
    `price_trend` VARCHAR(20) COMMENT '价格趋势 (RISING/STABLE/FALLING)',
    
    -- 数量信息
    `recommended_qty` DECIMAL(18,4) NOT NULL DEFAULT 0.0000 COMMENT '建议采购量',
    `moq` DECIMAL(18,4) DEFAULT 0.0000 COMMENT '最小起订量',
    `mpq` DECIMAL(18,4) DEFAULT 0.0000 COMMENT '最小包装量',
    
    -- 交付信息
    `lead_time_days` INT DEFAULT 0 COMMENT '提前期 (天)',
    `suggested_delivery_date` DATE COMMENT '建议交货日期',
    `delivery_location` VARCHAR(200) COMMENT '交货地点',
    
    -- 推荐理由
    `recommend_reason` TEXT COMMENT '推荐理由',
    `risk_factors` VARCHAR(500) COMMENT '风险因素',
    `alternative_suppliers` VARCHAR(500) COMMENT '备选供应商 (逗号分隔)',
    
    -- 成本分析
    `purchase_cost` DECIMAL(18,2) DEFAULT 0.00 COMMENT '采购成本',
    `transport_cost` DECIMAL(18,2) DEFAULT 0.00 COMMENT '运输成本',
    `tax_cost` DECIMAL(18,2) DEFAULT 0.00 COMMENT '税费成本',
    `total_cost` DECIMAL(18,2) DEFAULT 0.00 COMMENT '总成本',
    
    `priority` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '优先级 (URGENT/HIGH/NORMAL/LOW)',
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态 (PENDING/APPROVED/REJECTED/CANCELLED)',
    `created_by` VARCHAR(64) COMMENT '创建人',
    `approved_by` VARCHAR(64) COMMENT '审批人',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_recommendation_no` (`recommendation_no`) USING BTREE,
    INDEX `idx_material_code` (`material_code`) USING BTREE,
    INDEX `idx_supplier_code` (`supplier_code`) USING BTREE,
    INDEX `idx_generate_date` (`generate_date`) USING BTREE,
    INDEX `idx_priority` (`priority`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='采购建议方案表';

-- ----------------------------
-- Table 3: 供应商优选评分表
-- ----------------------------
DROP TABLE IF EXISTS `eval_supplier_selection`;
CREATE TABLE `eval_supplier_selection` (
    `id` VARCHAR(64) NOT NULL COMMENT '主键 ID',
    `evaluation_no` VARCHAR(50) NOT NULL COMMENT '评估编号 (EVAL-YYYYMMDD-XXX)',
    `material_code` VARCHAR(50) NOT NULL COMMENT '物料编码',
    `evaluation_date` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评估日期',
    
    -- 候选供应商列表
    `supplier_code` VARCHAR(50) NOT NULL COMMENT '供应商编码',
    `supplier_name` VARCHAR(200) NOT NULL COMMENT '供应商名称',
    
    -- 综合评分
    `total_score` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '综合得分 (0-100)',
    `rank` INT DEFAULT 0 COMMENT '排名',
    
    -- 各维度得分
    `quality_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '质量得分 (35%)',
    `price_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '价格得分 (30%)',
    `delivery_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '交付得分 (20%)',
    `service_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '服务得分 (15%)',
    
    -- 关键指标
    `quoted_price` DECIMAL(18,2) DEFAULT 0.00 COMMENT '报价',
    `quality_pass_rate` DECIMAL(10,2) DEFAULT 0.00 COMMENT '质量合格率 (%)',
    `on_time_delivery_rate` DECIMAL(10,2) DEFAULT 0.00 COMMENT '交货及时率 (%)',
    `response_time_hours` DECIMAL(10,2) DEFAULT 0.00 COMMENT '响应时间 (小时)',
    
    -- 合作历史
    `cooperation_years` DECIMAL(5,1) DEFAULT 0.0 COMMENT '合作年限',
    `annual_purchase_amount` DECIMAL(18,2) DEFAULT 0.00 COMMENT '年采购金额',
    `order_frequency` INT DEFAULT 0 COMMENT '年订单频次',
    
    -- 风险评估
    `risk_level` VARCHAR(20) DEFAULT 'LOW' COMMENT '风险等级 (LOW/MEDIUM/HIGH/CRITICAL)',
    `capacity_utilization` DECIMAL(10,2) DEFAULT 0.00 COMMENT '产能利用率 (%)',
    `financial_stability` VARCHAR(20) COMMENT '财务稳定性 (GOOD/FAIR/POOR)',
    
    `is_selected` TINYINT(1) DEFAULT 0 COMMENT '是否选中',
    `selection_reason` VARCHAR(500) COMMENT '选中理由',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_evaluation_no_supplier` (`evaluation_no`, `supplier_code`) USING BTREE,
    INDEX `idx_material_code` (`material_code`) USING BTREE,
    INDEX `idx_supplier_code` (`supplier_code`) USING BTREE,
    INDEX `idx_total_score` (`total_score`) USING BTREE,
    INDEX `idx_is_selected` (`is_selected`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='供应商优选评分表';

-- ----------------------------
-- Table 4: 采购策略配置表
-- ----------------------------
DROP TABLE IF EXISTS `cfg_purchase_strategy`;
CREATE TABLE `cfg_purchase_strategy` (
    `id` VARCHAR(64) NOT NULL COMMENT '主键 ID',
    `strategy_code` VARCHAR(50) NOT NULL COMMENT '策略编码',
    `strategy_name` VARCHAR(100) NOT NULL COMMENT '策略名称',
    `material_category` VARCHAR(50) COMMENT '物料类别',
    `applicable_scope` VARCHAR(200) COMMENT '适用范围',
    
    -- 采购策略参数
    `procurement_method` VARCHAR(50) COMMENT '采购方式 (CENTRALIZED/DISTRIBUTED/JIT/VMI)',
    `order_frequency` VARCHAR(50) COMMENT '订货频率 (DAILY/WEEKLY/MONTHLY/QUARTERLY)',
    `contract_type` VARCHAR(50) COMMENT '合同类型 (FRAMEWORK/SPOT_CALL_OFF)',
    
    -- 库存策略
    `safety_stock_days` INT DEFAULT 0 COMMENT '安全库存天数',
    `max_stock_days` INT DEFAULT 0 COMMENT '最大库存天数',
    `reorder_point_days` INT DEFAULT 0 COMMENT '再订货点天数',
    
    -- 供应商策略
    `supplier_count` INT DEFAULT 1 COMMENT '供应商数量 (单一/双源/多源)',
    `local_ratio` DECIMAL(5,2) DEFAULT 0.00 COMMENT '本地化比例 (%)',
    `import_ratio` DECIMAL(5,2) DEFAULT 0.00 COMMENT '进口比例 (%)',
    
    -- 价格策略
    `pricing_method` VARCHAR(50) COMMENT '定价方式 (FIXED/FLOATING/TIERED)',
    `payment_terms` VARCHAR(50) COMMENT '付款条件',
    `discount_policy` VARCHAR(100) COMMENT '折扣政策',
    
    -- 权重配置
    `quality_weight` DECIMAL(5,2) DEFAULT 35.00 COMMENT '质量权重 (%)',
    `price_weight` DECIMAL(5,2) DEFAULT 30.00 COMMENT '价格权重 (%)',
    `delivery_weight` DECIMAL(5,2) DEFAULT 20.00 COMMENT '交付权重 (%)',
    `service_weight` DECIMAL(5,2) DEFAULT 15.00 COMMENT '服务权重 (%)',
    
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `priority` INT DEFAULT 0 COMMENT '优先级',
    `effective_date` DATE COMMENT '生效日期',
    `expiry_date` DATE COMMENT '失效日期',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_by` VARCHAR(64) COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_strategy_code` (`strategy_code`) USING BTREE,
    INDEX `idx_material_category` (`material_category`) USING BTREE,
    INDEX `idx_is_active` (`is_active`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='采购策略配置表';

-- ============================
-- Test Data: 采购策略配置
-- ============================

INSERT INTO `cfg_purchase_strategy` VALUES 
('STRAT_PURCH_001', '战略物料集中采购策略', 'Strategic Materials', '电子元件类', '高价值、关键物料', 
 'CENTRALIZED', 'MONTHLY', 'FRAMEWORK', 
 30, 90, 15, 
 2, 70.00, 30.00, 
 'FIXED', '月结 60 天', '量大从优，年度返利', 
 35.00, 30.00, 20.00, 15.00, 
 1, 1, '2026-01-01', '2026-12-31', '适用于 A 类物料', 'admin', NOW(), 'admin', NOW()),
('STRAT_PURCH_002', '常规物料分散采购策略', 'General Materials', '五金配件类', '低价值、通用物料', 
 'DISTRIBUTED', 'WEEKLY', 'CALL_OFF', 
 15, 45, 7, 
 3, 90.00, 10.00, 
 'FLOATING', '货到付款', '无折扣', 
 30.00, 40.00, 20.00, 10.00, 
 1, 2, '2026-01-01', '2026-12-31', '适用于 C 类物料', 'admin', NOW(), 'admin', NOW());

-- ============================
-- Test Data: 采购需求预测
-- ============================

INSERT INTO `pred_purchase_requirement` VALUES 
('PRED001', 'PRED-20260412-001', '2026-04-12', 'M001', 'IC 芯片', 'SOP-8', 'WH001', 
 5000.0000, 1200.0000, 800.0000, 500.0000, 300.0000, 
 3400.0000, 4000.0000, 
 '2026-04-15', '2026-05-15', '2026-05-05', 
 'Combined', 92.50, 89.00, 
 'APPROVED', '张三', '李四', 'AI 预测结果', NOW(), NOW()),
('PRED002', 'PRED-20260412-002', '2026-04-12', 'M002', '电阻器', '0603', 'WH001', 
 10000.0000, 3500.0000, 1000.0000, 800.0000, 500.0000, 
 5200.0000, 6000.0000, 
 '2026-04-15', '2026-05-15', '2026-05-01', 
 'ARIMA', 88.00, 85.00, 
 'PENDING', '张三', NULL, '待审批', NOW(), NOW());

-- ============================
-- Test Data: 采购建议方案
-- ============================

INSERT INTO `plan_purchase_recommendation` VALUES 
('REC001', 'REC-20260412-001', NOW(), 'M001', 'IC 芯片', 'SOP-8', 
 'SUP001', '优质电子元件供应商 A', 1, 
 12.50, 50000.00, 'CNY', 'STABLE', 
 4000.0000, 1000.0000, 500.0000, 
 30, '2026-05-12', '上海仓库', 
 '供应商评级 A，价格优惠，交货及时', '汇率波动风险', 'SUP002,SUP003', 
 50000.00, 2000.00, 3250.00, 55250.00, 
 'HIGH', 'APPROVED', '张三', '李四', '优先采购', NOW(), NOW()),
('REC002', 'REC-20260412-002', NOW(), 'M002', '电阻器', '0603', 
 'SUP002', '可靠被动元件供应商 B', 1, 
 0.05, 300.00, 'CNY', 'FALLING', 
 6000.0000, 2000.0000, 1000.0000, 
 15, '2026-04-27', '苏州仓库', 
 '价格最低，质量稳定', '产能紧张', 'SUP004,SUP005', 
 300.00, 500.00, 52.00, 852.00, 
 'NORMAL', 'PENDING', '张三', NULL, '待审批', NOW(), NOW());

-- ============================
-- Test Data: 供应商优选评分
-- ============================

INSERT INTO `eval_supplier_selection` VALUES 
('EVAL001', 'EVAL-20260412-001', 'M001', NOW(), 
 'SUP001', '优质电子元件供应商 A', 
 96.50, 1, 
 98.00, 95.00, 96.00, 95.00, 
 12.50, 99.50, 98.00, 6.5, 
 5.0, 5000000.00, 48, 
 'LOW', 85.00, 'GOOD', 
 1, '综合评分最高，长期合作稳定', NOW()),
('EVAL002', 'EVAL-20260412-001', 'M001', NOW(), 
 'SUP002', '可靠电子元件供应商 B', 
 92.00, 2, 
 95.00, 90.00, 92.00, 88.00, 
 12.80, 98.00, 95.00, 8.0, 
 3.0, 3000000.00, 36, 
 'LOW', 78.00, 'GOOD', 
 0, '备选供应商', NOW()),
('EVAL003', 'EVAL-20260412-001', 'M001', NOW(), 
 'SUP003', '新兴电子元件供应商 C', 
 85.00, 3, 
 88.00, 92.00, 80.00, 82.00, 
 12.30, 96.00, 88.00, 12.0, 
 1.0, 800000.00, 12, 
 'MEDIUM', 92.00, 'FAIR', 
 0, '价格优势，但合作时间短', NOW());

-- ============================
-- View: 采购决策概览视图
-- ============================

DROP VIEW IF EXISTS `v_purchase_decision_overview`;
CREATE VIEW `v_purchase_decision_overview` AS
SELECT 
    pr.material_code,
    pr.material_name,
    pr.specification,
    COUNT(DISTINCT pr.id) AS prediction_count,
    SUM(pr.net_requirement) AS total_net_requirement,
    SUM(pr.suggested_order_qty) AS total_suggested_qty,
    COUNT(DISTINCT plan.id) AS recommendation_count,
    AVG(plan.unit_price) AS avg_unit_price,
    SUM(plan.total_amount) AS total_purchase_amount,
    MAX(plan.priority) AS highest_priority
FROM pred_purchase_requirement pr
LEFT JOIN plan_purchase_recommendation plan ON pr.material_code = plan.material_code
WHERE pr.status IN ('APPROVED', 'PENDING')
GROUP BY pr.material_code, pr.material_name, pr.specification;
