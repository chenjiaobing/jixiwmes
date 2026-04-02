-- =============================================
-- Phase 5 Task 3: 供应商风险评估与预警系统
-- Database Schema Design
-- Author: AI Assistant
-- Date: 2026-04-12
-- =============================================

-- ----------------------------
-- Table 1: 供应商风险评估指标配置表
-- ----------------------------
DROP TABLE IF EXISTS `cfg_supplier_risk_indicator`;
CREATE TABLE `cfg_supplier_risk_indicator` (
    `id` VARCHAR(64) NOT NULL COMMENT '主键 ID',
    `indicator_code` VARCHAR(50) NOT NULL COMMENT '指标编码 (QUALITY/DELIVERY/COST/SERVICE)',
    `indicator_name` VARCHAR(100) NOT NULL COMMENT '指标名称',
    `indicator_type` VARCHAR(50) NOT NULL COMMENT '指标类型 (定量/定性)',
    `weight` DECIMAL(5,2) NOT NULL DEFAULT 0.00 COMMENT '权重 (%)',
    `calculation_method` VARCHAR(100) COMMENT '计算方法 (公式)',
    `data_source` VARCHAR(100) COMMENT '数据来源表',
    `threshold_warning` DECIMAL(10,2) COMMENT '预警阈值',
    `threshold_critical` DECIMAL(10,2) COMMENT '严重预警阈值',
    `is_active` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    `priority` INT DEFAULT 0 COMMENT '优先级',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_by` VARCHAR(64) COMMENT '创建人',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) COMMENT '更新人',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_indicator_code` (`indicator_code`) USING BTREE,
    INDEX `idx_indicator_type` (`indicator_type`) USING BTREE,
    INDEX `idx_is_active` (`is_active`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='供应商风险评估指标配置表';

-- ----------------------------
-- Table 2: 供应商风险评估结果表
-- ----------------------------
DROP TABLE IF EXISTS `rpt_supplier_risk_assessment`;
CREATE TABLE `rpt_supplier_risk_assessment` (
    `id` VARCHAR(64) NOT NULL COMMENT '主键 ID',
    `assessment_no` VARCHAR(50) NOT NULL COMMENT '评估编号 (RISK-YYYYMMDD-XXX)',
    `supplier_code` VARCHAR(50) NOT NULL COMMENT '供应商编码',
    `supplier_name` VARCHAR(200) NOT NULL COMMENT '供应商名称',
    `assessment_date` DATE NOT NULL COMMENT '评估日期',
    `assessment_period` VARCHAR(50) COMMENT '评估周期 (月度/季度/年度)',
    
    -- 综合评分
    `total_score` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '综合得分 (0-100)',
    `risk_level` VARCHAR(20) NOT NULL COMMENT '风险等级 (LOW/MEDIUM/HIGH/CRITICAL)',
    `risk_score` DECIMAL(10,2) COMMENT '风险分值 (0-100，越高风险越高)',
    
    -- 各维度得分
    `quality_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '质量维度得分',
    `delivery_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '交付维度得分',
    `cost_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本维度得分',
    `service_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '服务维度得分',
    
    -- 关键指标
    `defect_rate` DECIMAL(10,4) DEFAULT 0.0000 COMMENT '来料不良率 (%)',
    `on_time_delivery_rate` DECIMAL(10,2) DEFAULT 0.00 COMMENT '交货及时率 (%)',
    `price_variance_rate` DECIMAL(10,2) DEFAULT 0.00 COMMENT '价格波动率 (%)',
    `response_time_hours` DECIMAL(10,2) DEFAULT 0.00 COMMENT '平均响应时间 (小时)',
    
    -- 评估结论
    `conclusion` VARCHAR(500) COMMENT '评估结论',
    `improvement_suggestion` TEXT COMMENT '改进建议',
    `next_assessment_date` DATE COMMENT '下次评估日期',
    
    `status` VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态 (PENDING/COMPLETED/APPROVED/REJECTED)',
    `assessed_by` VARCHAR(64) COMMENT '评估人',
    `approved_by` VARCHAR(64) COMMENT '审批人',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_assessment_no` (`assessment_no`) USING BTREE,
    INDEX `idx_supplier_code` (`supplier_code`) USING BTREE,
    INDEX `idx_assessment_date` (`assessment_date`) USING BTREE,
    INDEX `idx_risk_level` (`risk_level`) USING BTREE,
    INDEX `idx_status` (`status`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='供应商风险评估结果表';

-- ----------------------------
-- Table 3: 供应商风险预警表
-- ----------------------------
DROP TABLE IF EXISTS `alert_supplier_risk_warning`;
CREATE TABLE `alert_supplier_risk_warning` (
    `id` VARCHAR(64) NOT NULL COMMENT '主键 ID',
    `warning_no` VARCHAR(50) NOT NULL COMMENT '预警编号 (WARN-YYYYMMDD-XXX)',
    `supplier_code` VARCHAR(50) NOT NULL COMMENT '供应商编码',
    `supplier_name` VARCHAR(200) NOT NULL COMMENT '供应商名称',
    
    -- 预警信息
    `warning_type` VARCHAR(50) NOT NULL COMMENT '预警类型 (QUALITY/DELIVERY/COST/SERVICE/COMPREHENSIVE)',
    `warning_level` VARCHAR(20) NOT NULL COMMENT '预警级别 (LOW/MEDIUM/HIGH/CRITICAL)',
    `warning_title` VARCHAR(200) NOT NULL COMMENT '预警标题',
    `warning_content` TEXT NOT NULL COMMENT '预警内容',
    `trigger_reason` VARCHAR(500) COMMENT '触发原因',
    `affected_orders` INT DEFAULT 0 COMMENT '影响订单数',
    `estimated_loss` DECIMAL(18,2) DEFAULT 0.00 COMMENT '预计损失金额',
    
    -- 处理信息
    `status` VARCHAR(20) DEFAULT 'UNHANDLED' COMMENT '状态 (UNHANDLED/PROCESSING/RESOLVED/IGNORED)',
    `handler` VARCHAR(64) COMMENT '处理人',
    `handle_plan` TEXT COMMENT '处理方案',
    `handle_result` TEXT COMMENT '处理结果',
    `handle_time` DATETIME COMMENT '处理时间',
    
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_warning_no` (`warning_no`) USING BTREE,
    INDEX `idx_supplier_code` (`supplier_code`) USING BTREE,
    INDEX `idx_warning_type` (`warning_type`) USING BTREE,
    INDEX `idx_warning_level` (`warning_level`) USING BTREE,
    INDEX `idx_status` (`status`) USING BTREE,
    INDEX `idx_create_time` (`create_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='供应商风险预警表';

-- ----------------------------
-- Table 4: 供应商绩效指标历史表
-- ----------------------------
DROP TABLE IF EXISTS `his_supplier_performance`;
CREATE TABLE `his_supplier_performance` (
    `id` VARCHAR(64) NOT NULL COMMENT '主键 ID',
    `supplier_code` VARCHAR(50) NOT NULL COMMENT '供应商编码',
    `performance_date` DATE NOT NULL COMMENT '绩效日期',
    `period_type` VARCHAR(20) NOT NULL COMMENT '周期类型 (MONTHLY/QUARTERLY/YEARLY)',
    
    -- 质量指标
    `inspection_batch_count` INT DEFAULT 0 COMMENT '检验批次总数',
    `qualified_batch_count` INT DEFAULT 0 COMMENT '合格批次数量',
    `quality_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '质量得分',
    
    -- 交付指标
    `total_orders` INT DEFAULT 0 COMMENT '总订单数',
    `on_time_deliveries` INT DEFAULT 0 COMMENT '及时交付次数',
    `delivery_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '交付得分',
    
    -- 成本指标
    `total_amount` DECIMAL(18,2) DEFAULT 0.00 COMMENT '采购总金额',
    `cost_reduction_rate` DECIMAL(10,2) DEFAULT 0.00 COMMENT '降本率 (%)',
    `cost_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本得分',
    
    -- 服务指标
    `complaint_count` INT DEFAULT 0 COMMENT '投诉次数',
    `response_satisfaction` DECIMAL(10,2) DEFAULT 0.00 COMMENT '响应满意度',
    `service_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '服务得分',
    
    `total_score` DECIMAL(10,2) DEFAULT 0.00 COMMENT '综合得分',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_supplier_code` (`supplier_code`) USING BTREE,
    INDEX `idx_performance_date` (`performance_date`) USING BTREE,
    INDEX `idx_period_type` (`period_type`) USING BTREE,
    UNIQUE KEY `uk_supplier_period` (`supplier_code`, `performance_date`, `period_type`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='供应商绩效指标历史表';

-- ============================
-- Test Data: 评估指标配置
-- ============================

INSERT INTO `cfg_supplier_risk_indicator` VALUES 
('IND001', 'QUALITY', '来料合格率', 'QUANTITATIVE', 35.00, '(合格批次/总批次)*100%', 'wms_inspection', 95.00, 90.00, 1, 1, '核心质量指标', 'admin', NOW(), 'admin', NOW()),
('IND002', 'DELIVERY', '交货及时率', 'QUANTITATIVE', 30.00, '(及时交付次数/总订单数)*100%', 'busi_purchase_order', 95.00, 90.00, 1, 2, '核心交付指标', 'admin', NOW(), 'admin', NOW()),
('IND003', 'COST', '价格稳定性', 'QUANTITATIVE', 20.00, '100 - 价格波动率', 'busi_purchase_order', 95.00, 90.00, 1, 3, '成本控制指标', 'admin', NOW(), 'admin', NOW()),
('IND004', 'SERVICE', '响应及时性', 'QUANTITATIVE', 15.00, '24 / 平均响应时间*100', 'base_supplier_complaint', 90.00, 80.00, 1, 4, '服务质量指标', 'admin', NOW(), 'admin', NOW());

-- ============================
-- Test Data: 绩效历史数据
-- ============================

INSERT INTO `his_supplier_performance` VALUES 
('PERF001', 'SUP001', '2026-03-31', 'MONTHLY', 100, 98, 98.00, 50, 48, 96.00, 500000.00, 2.5, 97.50, 1, 95.00, 96.50, 97.00, '表现优秀', NOW()),
('PERF002', 'SUP002', '2026-03-31', 'MONTHLY', 80, 72, 90.00, 40, 35, 87.50, 300000.00, 1.8, 98.20, 2, 88.00, 90.00, 89.00, '表现良好', NOW()),
('PERF003', 'SUP003', '2026-03-31', 'MONTHLY', 60, 48, 80.00, 30, 24, 80.00, 200000.00, -1.2, 98.80, 5, 75.00, 82.00, 80.00, '需要改进', NOW());

-- ============================
-- Test Data: 风险评估结果
-- ============================

INSERT INTO `rpt_supplier_risk_assessment` VALUES 
('RISK001', 'RISK-20260412-001', 'SUP001', '优质电子元件供应商 A', '2026-04-12', 'MONTHLY', 
 97.00, 'LOW', 15.00,
 98.00, 96.00, 97.50, 96.00,
 0.0200, 96.00, 2.5, 8.5,
 '供应商表现优秀，各项指标均达到预期', '继续保持当前质量水平', '2026-05-12',
 'COMPLETED', '张三', '李四', '月度评估优秀', NOW(), NOW()),
('RISK002', 'RISK-20260412-002', 'SUP002', '包装材料供应商 B', '2026-04-12', 'MONTHLY', 
 89.00, 'MEDIUM', 45.00,
 90.00, 87.50, 98.20, 88.00,
 0.0500, 87.50, 1.8, 12.0,
 '交付及时率略有下降，需关注产能情况', '加强与供应商沟通，提前确认产能', '2026-05-12',
 'COMPLETED', '张三', '李四', '交付指标需改进', NOW(), NOW()),
('RISK003', 'RISK-20260412-003', 'SUP003', '五金配件供应商 C', '2026-04-12', 'MONTHLY', 
 80.00, 'HIGH', 72.00,
 80.00, 80.00, 98.80, 75.00,
 0.1200, 80.00, -1.2, 24.0,
 '质量不良率偏高，响应速度慢', '要求供应商提供改进报告，增加检验频次', '2026-04-20',
 'APPROVED', '张三', '王五', '重点关注供应商', NOW(), NOW());

-- ============================
-- Test Data: 风险预警记录
-- ============================

INSERT INTO `alert_supplier_risk_warning` VALUES 
('WARN001', 'WARN-20260412-001', 'SUP003', '五金配件供应商 C', 
 'QUALITY', 'HIGH', '来料不良率超标预警', 
 '供应商 SUP003 近 3 批次来料检验不良率超过 10%，严重影响生产质量', 
 '连续 3 批次来料不良率超标，最高达 12%', 5, 50000.00,
 'PROCESSING', '赵六', '已通知供应商改进，增加出厂检验', '待验证改进效果', NOW(),
 NOW(), NOW()),
('WARN002', 'WARN-20260412-002', 'SUP002', '包装材料供应商 B', 
 'DELIVERY', 'MEDIUM', '交货及时率下降预警', 
 '供应商 SUP002 近 2 周交货及时率降至 85%，低于目标值 95%', 
 '供应商产能不足，导致交货延迟', 3, 15000.00,
 'RESOLVED', '赵六', '协调替代供应商，确保供应', '已解决，恢复正常供货', '2026-04-10',
 '2026-04-08 10:30:00', NOW());

-- ============================
-- View: 供应商风险概览视图
-- ============================

DROP VIEW IF EXISTS `v_supplier_risk_overview`;
CREATE VIEW `v_supplier_risk_overview` AS
SELECT 
    s.supplier_code,
    s.supplier_name,
    s.supplier_category,
    COUNT(DISTINCT r.id) AS assessment_count,
    MAX(r.total_score) AS latest_score,
    MAX(r.risk_level) AS current_risk_level,
    SUM(CASE WHEN w.status = 'UNHANDLED' THEN 1 ELSE 0 END) AS unhandled_warnings,
    SUM(CASE WHEN w.warning_level = 'CRITICAL' THEN 1 ELSE 0 END) AS critical_warnings
FROM base_supplier_info s
LEFT JOIN rpt_supplier_risk_assessment r ON s.supplier_code = r.supplier_code
LEFT JOIN alert_supplier_risk_warning w ON s.supplier_code = w.supplier_code
WHERE s.is_active = 1
GROUP BY s.supplier_code, s.supplier_name, s.supplier_category;
