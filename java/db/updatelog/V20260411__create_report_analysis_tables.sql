-- =====================================================
-- Phase 4: 报表分析系统 - 销售计划执行率报表
-- 创建日期：2026-04-11
-- 说明：创建销售计划执行统计相关表
-- =====================================================

-- 1. 销售计划执行统计表
CREATE TABLE IF NOT EXISTS rpt_sales_plan_execution (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    plan_no VARCHAR(50) NOT NULL COMMENT '计划号',
    customer_code VARCHAR(50) COMMENT '客户编码',
    customer_name VARCHAR(200) COMMENT '客户名称',
    product_code VARCHAR(50) COMMENT '产品编码',
    product_name VARCHAR(200) COMMENT '产品名称',
    plan_qty DECIMAL(18,4) DEFAULT 0 COMMENT '计划数量',
    actual_qty DECIMAL(18,4) DEFAULT 0 COMMENT '实际数量',
    execution_rate DECIMAL(5,2) DEFAULT 0 COMMENT '执行率 (%)',
    on_time_delivery_rate DECIMAL(5,2) DEFAULT 0 COMMENT '准时交付率 (%)',
    plan_date DATE COMMENT '计划日期',
    actual_date DATE COMMENT '实际日期',
    delivery_status VARCHAR(10) COMMENT '交付状态 (ON_TIME-准时，DELAY-延迟)',
    delay_days INT DEFAULT 0 COMMENT '延迟天数',
    delay_reason TEXT COMMENT '延迟原因',
    stats_month DATE COMMENT '统计月份',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_plan_date (plan_date),
    INDEX idx_customer_code (customer_code),
    INDEX idx_stats_month (stats_month),
    INDEX idx_execution_rate (execution_rate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售计划执行统计表';

-- 2. 销售计划执行月度汇总表
CREATE TABLE IF NOT EXISTS rpt_sales_plan_monthly_stats (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    stats_month DATE NOT NULL COMMENT '统计月份',
    customer_code VARCHAR(50) COMMENT '客户编码',
    customer_name VARCHAR(200) COMMENT '客户名称',
    total_plans INT DEFAULT 0 COMMENT '总计划数',
    completed_plans INT DEFAULT 0 COMMENT '已完成计划数',
    on_time_plans INT DEFAULT 0 COMMENT '准时交付计划数',
    delayed_plans INT DEFAULT 0 COMMENT '延迟计划数',
    total_plan_qty DECIMAL(18,4) DEFAULT 0 COMMENT '总计划数量',
    total_actual_qty DECIMAL(18,4) DEFAULT 0 COMMENT '总实际数量',
    avg_execution_rate DECIMAL(5,2) DEFAULT 0 COMMENT '平均执行率 (%)',
    avg_on_time_rate DECIMAL(5,2) DEFAULT 0 COMMENT '平均准时交付率 (%)',
    total_delay_days INT DEFAULT 0 COMMENT '总延迟天数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_month_customer (stats_month, customer_code),
    INDEX idx_stats_month (stats_month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售计划执行月度汇总表';

-- 3. 插入测试数据
INSERT INTO rpt_sales_plan_execution (id, plan_no, customer_code, customer_name, product_code, product_name, 
    plan_qty, actual_qty, execution_rate, on_time_delivery_rate, plan_date, actual_date, 
    delivery_status, delay_days, delay_reason, stats_month) VALUES
('TEST001', 'PLAN202604001', 'C001', '测试客户 A', 'P001', '测试产品 1', 
    1000, 950, 95.00, 100.00, '2026-04-01', '2026-04-01', 'ON_TIME', 0, NULL, '2026-04-01'),
('TEST002', 'PLAN202604002', 'C001', '测试客户 A', 'P002', '测试产品 2', 
    800, 720, 90.00, 100.00, '2026-04-02', '2026-04-02', 'ON_TIME', 0, NULL, '2026-04-01'),
('TEST003', 'PLAN202604003', 'C002', '测试客户 B', 'P001', '测试产品 1', 
    1200, 1080, 90.00, 0.00, '2026-04-03', '2026-04-05', 'DELAY', 2, '原材料短缺', '2026-04-01'),
('TEST004', 'PLAN202604004', 'C002', '测试客户 B', 'P003', '测试产品 3', 
    600, 600, 100.00, 100.00, '2026-04-04', '2026-04-04', 'ON_TIME', 0, NULL, '2026-04-01');

-- 4. 插入月度汇总测试数据
INSERT INTO rpt_sales_plan_monthly_stats (id, stats_month, customer_code, customer_name, 
    total_plans, completed_plans, on_time_plans, delayed_plans, 
    total_plan_qty, total_actual_qty, avg_execution_rate, avg_on_time_rate, total_delay_days) VALUES
('STATS001', '2026-04-01', 'C001', '测试客户 A', 
    10, 10, 9, 1, 10000, 9500, 95.00, 90.00, 2),
('STATS002', '2026-04-01', 'C002', '测试客户 B', 
    8, 8, 6, 2, 8000, 7200, 90.00, 75.00, 5);

COMMIT;
