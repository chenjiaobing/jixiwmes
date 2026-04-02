-- Phase 5 Task 2: 库存优化与智能补货系统 - 数据库表结构
-- 创建日期：2026-04-11
-- 作者：AI Assistant

-- ============================================
-- 1. 库存优化策略表
-- ============================================
CREATE TABLE IF NOT EXISTS cfg_inventory_optimization_strategy (
    id VARCHAR(64) PRIMARY KEY,
    strategy_name VARCHAR(100) NOT NULL COMMENT '策略名称',
    strategy_type VARCHAR(50) NOT NULL COMMENT '策略类型 (EOQ/ROP/SafetyStock)',
    material_code VARCHAR(50) NOT NULL COMMENT '物料编码',
    warehouse_code VARCHAR(50) COMMENT '仓库编码',
    
    -- EOQ 经济订货批量参数
    annual_demand DECIMAL(18,4) DEFAULT 0 COMMENT '年需求量',
    ordering_cost DECIMAL(18,4) DEFAULT 0 COMMENT '单次订货成本',
    holding_cost DECIMAL(18,4) DEFAULT 0 COMMENT '单位持有成本',
    eoq_quantity DECIMAL(18,4) DEFAULT 0 COMMENT '经济订货批量',
    
    -- 安全库存参数
    safety_stock DECIMAL(18,4) DEFAULT 0 COMMENT '安全库存',
    reorder_point DECIMAL(18,4) DEFAULT 0 COMMENT '再订货点',
    lead_time_days INT DEFAULT 0 COMMENT '提前期 (天)',
    service_level DECIMAL(5,2) DEFAULT 95.00 COMMENT '服务水平 (%)',
    
    -- 控制参数
    min_order_qty DECIMAL(18,4) DEFAULT 0 COMMENT '最小订货量',
    max_order_qty DECIMAL(18,4) DEFAULT 0 COMMENT '最大订货量',
    order_multiple DECIMAL(18,4) DEFAULT 1 COMMENT '订货倍数',
    
    -- 状态
    is_active TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    priority INT DEFAULT 1 COMMENT '优先级',
    
    create_by VARCHAR(64),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(64),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    remark VARCHAR(500),
    
    INDEX idx_material_code (material_code),
    INDEX idx_warehouse_code (warehouse_code),
    INDEX idx_strategy_type (strategy_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存优化策略配置表';


-- ============================================
-- 2. 库存周转分析表
-- ============================================
CREATE TABLE IF NOT EXISTS rpt_inventory_turnover_analysis (
    id VARCHAR(64) PRIMARY KEY,
    analysis_date DATE NOT NULL COMMENT '分析日期',
    material_code VARCHAR(50) NOT NULL COMMENT '物料编码',
    warehouse_code VARCHAR(50) COMMENT '仓库编码',
    
    -- 库存指标
    beginning_inventory DECIMAL(18,4) DEFAULT 0 COMMENT '期初库存',
    ending_inventory DECIMAL(18,4) DEFAULT 0 COMMENT '期末库存',
    average_inventory DECIMAL(18,4) DEFAULT 0 COMMENT '平均库存',
    
    -- 销售指标
    cost_of_goods_sold DECIMAL(18,4) DEFAULT 0 COMMENT '销售成本',
    sales_quantity DECIMAL(18,4) DEFAULT 0 COMMENT '销售数量',
    
    -- 周转指标
    turnover_ratio DECIMAL(10,4) DEFAULT 0 COMMENT '周转率',
    turnover_days DECIMAL(10,2) DEFAULT 0 COMMENT '周转天数',
    industry_average_days DECIMAL(10,2) DEFAULT 0 COMMENT '行业平均天数',
    
    -- 健康度评估
    health_status VARCHAR(20) DEFAULT 'NORMAL' COMMENT '健康状态 (HEALTHY/WARNING/CRITICAL)',
    improvement_suggestion VARCHAR(500) COMMENT '改善建议',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_analysis_date (analysis_date),
    INDEX idx_material_code (material_code),
    UNIQUE KEY uk_date_material (analysis_date, material_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存周转分析表';


-- ============================================
-- 3. 智能补货建议表
-- ============================================
CREATE TABLE IF NOT EXISTS rpt_replenishment_recommendation (
    id VARCHAR(64) PRIMARY KEY,
    recommendation_no VARCHAR(50) NOT NULL COMMENT '建议单号',
    generate_date DATETIME NOT NULL COMMENT '生成日期',
    material_code VARCHAR(50) NOT NULL COMMENT '物料编码',
    material_name VARCHAR(200) COMMENT '物料名称',
    warehouse_code VARCHAR(50) COMMENT '仓库编码',
    warehouse_name VARCHAR(200) COMMENT '仓库名称',
    
    -- 库存状况
    current_stock DECIMAL(18,4) DEFAULT 0 COMMENT '当前库存',
    available_stock DECIMAL(18,4) DEFAULT 0 COMMENT '可用库存',
    allocated_stock DECIMAL(18,4) DEFAULT 0 COMMENT '已分配库存',
    
    -- 需求预测
    forecast_demand DECIMAL(18,4) DEFAULT 0 COMMENT '预测需求',
    safety_stock DECIMAL(18,4) DEFAULT 0 COMMENT '安全库存',
    
    -- 补货建议
    suggested_order_qty DECIMAL(18,4) DEFAULT 0 COMMENT '建议订货量',
    recommended_date DATE COMMENT '建议订货日期',
    expected_arrival_date DATE COMMENT '预计到货日期',
    
    -- 算法信息
    algorithm_type VARCHAR(50) COMMENT '算法类型',
    confidence_level DECIMAL(5,2) DEFAULT 0 COMMENT '置信度 (%)',
    priority_level VARCHAR(20) DEFAULT 'NORMAL' COMMENT '优先级 (URGENT/HIGH/NORMAL/LOW)',
    
    -- 状态
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '状态 (PENDING/APPROVED/REJECTED/CANCELLED)',
    approved_by VARCHAR(64) COMMENT '审批人',
    approved_time DATETIME COMMENT '审批时间',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_generate_date (generate_date),
    INDEX idx_material_code (material_code),
    INDEX idx_status (status),
    INDEX idx_priority (priority_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='智能补货建议表';


-- ============================================
-- 4. 库存预警表
-- ============================================
CREATE TABLE IF NOT EXISTS alert_inventory_warning (
    id VARCHAR(64) PRIMARY KEY,
    warning_no VARCHAR(50) NOT NULL COMMENT '预警单号',
    warning_type VARCHAR(50) NOT NULL COMMENT '预警类型 (SHORTAGE/OVERSTOCK/SLOW_MOVING/OBSOLETE)',
    warning_level VARCHAR(20) DEFAULT 'MEDIUM' COMMENT '预警级别 (LOW/MEDIUM/HIGH/CRITICAL)',
    
    material_code VARCHAR(50) NOT NULL COMMENT '物料编码',
    material_name VARCHAR(200) COMMENT '物料名称',
    warehouse_code VARCHAR(50) COMMENT '仓库编码',
    warehouse_name VARCHAR(200) COMMENT '仓库名称',
    
    -- 预警信息
    current_stock DECIMAL(18,4) DEFAULT 0 COMMENT '当前库存',
    threshold_value DECIMAL(18,4) DEFAULT 0 COMMENT '阈值',
    shortage_qty DECIMAL(18,4) DEFAULT 0 COMMENT '短缺数量',
    
    -- 影响分析
    affected_orders INT DEFAULT 0 COMMENT '受影响订单数',
    estimated_loss DECIMAL(18,2) DEFAULT 0 COMMENT '预计损失',
    
    -- 处理状态
    status VARCHAR(20) DEFAULT 'UNHANDLED' COMMENT '状态 (UNHANDLED/PROCESSING/RESOLVED/IGNORED)',
    handler VARCHAR(64) COMMENT '处理人',
    handle_time DATETIME COMMENT '处理时间',
    handle_comment VARCHAR(500) COMMENT '处理意见',
    
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_warning_type (warning_type),
    INDEX idx_warning_level (warning_level),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存预警表';


-- ============================================
-- 插入测试数据
-- ============================================

-- 库存优化策略测试数据
INSERT INTO cfg_inventory_optimization_strategy VALUES
('STRAT_EOQ_001', '经济订货批量策略-A 类物料', 'EOQ', 'M001', 'WH001',
 36500, 500, 2.5, 1208, 500, 1500, 7, 95.00,
 100, 5000, 100,
 1, 1, 'AI Assistant', NOW(), 'AI Assistant', NOW(), 'A 类物料优化策略'),
('STRAT_ROP_001', '再订货点策略-B 类物料', 'ROP', 'M002', 'WH001',
 18250, 300, 1.8, 0, 300, 1000, 5, 90.00,
 50, 2000, 50,
 1, 2, 'AI Assistant', NOW(), 'AI Assistant', NOW(), 'B 类物料优化策略'),
('STRAT_SAFETY_001', '安全库存策略-C 类物料', 'SafetyStock', 'M003', 'WH001',
 7300, 200, 1.2, 0, 200, 600, 3, 85.00,
 30, 1000, 30,
 1, 3, 'AI Assistant', NOW(), 'AI Assistant', NOW(), 'C 类物料优化策略');


-- ============================================
-- 视图：库存健康状况总览
-- ============================================
CREATE OR REPLACE VIEW v_inventory_health_overview AS
SELECT 
    r.material_code,
    r.warehouse_code,
    r.analysis_date,
    r.ending_inventory as current_stock,
    r.turnover_days,
    r.health_status,
    CASE 
        WHEN r.health_status = 'HEALTHY' THEN '正常'
        WHEN r.health_status = 'WARNING' THEN '警告'
        WHEN r.health_status = 'CRITICAL' THEN '严重'
        ELSE '未知'
    END as health_status_cn,
    s.strategy_name,
    s.safety_stock,
    s.reorder_point,
    CASE 
        WHEN r.ending_inventory < s.safety_stock THEN '库存不足'
        WHEN r.ending_inventory > s.reorder_point * 2 THEN '库存过高'
        ELSE '库存正常'
    END as stock_status
FROM rpt_inventory_turnover_analysis r
LEFT JOIN cfg_inventory_optimization_strategy s 
    ON r.material_code = s.material_code AND r.warehouse_code = s.warehouse_code
WHERE r.analysis_date = CURDATE();


-- ============================================
-- 存储过程：计算库存周转率
-- ============================================
DELIMITER $$

CREATE PROCEDURE sp_calculate_inventory_turnover(
    IN p_start_date DATE,
    IN p_end_date DATE
)
BEGIN
    INSERT INTO rpt_inventory_turnover_analysis (
        id, analysis_date, material_code, warehouse_code,
        beginning_inventory, ending_inventory, average_inventory,
        cost_of_goods_sold, sales_quantity,
        turnover_ratio, turnover_days, health_status
    )
    SELECT 
        UUID() as id,
        p_end_date as analysis_date,
        i.material_code,
        i.warehouse_code,
        i.beginning_qty as beginning_inventory,
        i.ending_qty as ending_inventory,
        (i.beginning_qty + i.ending_qty) / 2 as average_inventory,
        SUM(o.total_amount) as cost_of_goods_sold,
        SUM(o.quantity) as sales_quantity,
        CASE 
            WHEN (i.beginning_qty + i.ending_qty) / 2 = 0 THEN 0
            ELSE SUM(o.total_amount) / ((i.beginning_qty + i.ending_qty) / 2)
        END as turnover_ratio,
        CASE 
            WHEN SUM(o.total_amount) = 0 THEN 365
            ELSE 365 / (SUM(o.total_amount) / ((i.beginning_qty + i.ending_qty) / 2))
        END as turnover_days,
        CASE 
            WHEN turnover_days <= 30 THEN 'HEALTHY'
            WHEN turnover_days <= 60 THEN 'WARNING'
            ELSE 'CRITICAL'
        END as health_status
    FROM wms_inventory i
    LEFT JOIN busi_sales_order o 
        ON i.material_code = o.material_code 
        AND o.create_time BETWEEN p_start_date AND p_end_date
    GROUP BY i.material_code, i.warehouse_code
    ON DUPLICATE KEY UPDATE
        beginning_inventory = VALUES(beginning_inventory),
        ending_inventory = VALUES(ending_inventory),
        turnover_ratio = VALUES(turnover_ratio),
        turnover_days = VALUES(turnover_days),
        health_status = VALUES(health_status);
END$$

DELIMITER ;
