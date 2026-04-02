-- =====================================================
-- Phase 4: 报表分析系统 - 缺料统计分析报表
-- 创建日期：2026-04-11
-- 说明：创建缺料统计分析相关表
-- =====================================================

-- 1. 缺料统计表
CREATE TABLE IF NOT EXISTS rpt_material_shortage (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    material_code VARCHAR(50) NOT NULL COMMENT '物料编码',
    material_name VARCHAR(200) COMMENT '物料名称',
    warehouse_code VARCHAR(50) COMMENT '仓库编码',
    warehouse_name VARCHAR(200) COMMENT '仓库名称',
    current_stock DECIMAL(18,4) DEFAULT 0 COMMENT '当前库存',
    safety_stock DECIMAL(18,4) DEFAULT 0 COMMENT '安全库存',
    shortage_qty DECIMAL(18,4) DEFAULT 0 COMMENT '缺料数量',
    shortage_rate DECIMAL(5,2) DEFAULT 0 COMMENT '缺料率 (%)',
    demand_qty DECIMAL(18,4) DEFAULT 0 COMMENT '需求数量',
    expected_arrival_date DATE COMMENT '预计到货日期',
    shortage_level VARCHAR(10) COMMENT '缺料等级 (HIGH-高，MEDIUM-中，LOW-低)',
    impact_production TEXT COMMENT '影响生产订单',
    stats_date DATE COMMENT '统计日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_material_code (material_code),
    INDEX idx_warehouse_code (warehouse_code),
    INDEX idx_stats_date (stats_date),
    INDEX idx_shortage_rate (shortage_rate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='缺料统计表';

-- 2. 缺料预警汇总表
CREATE TABLE IF NOT EXISTS rpt_material_shortage_daily_summary (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    stats_date DATE NOT NULL COMMENT '统计日期',
    warehouse_code VARCHAR(50) COMMENT '仓库编码',
    warehouse_name VARCHAR(200) COMMENT '仓库名称',
    total_materials INT DEFAULT 0 COMMENT '总物料数',
    shortage_materials INT DEFAULT 0 COMMENT '缺料物料数',
    high_risk_count INT DEFAULT 0 COMMENT '高风险缺料数',
    medium_risk_count INT DEFAULT 0 COMMENT '中等风险缺料数',
    low_risk_count INT DEFAULT 0 COMMENT '低风险缺料数',
    total_shortage_qty DECIMAL(18,4) DEFAULT 0 COMMENT '总缺料数量',
    avg_shortage_rate DECIMAL(5,2) DEFAULT 0 COMMENT '平均缺料率 (%)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_date_warehouse (stats_date, warehouse_code),
    INDEX idx_stats_date (stats_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='缺料预警日汇总表';

-- 3. 插入测试数据
INSERT INTO rpt_material_shortage (id, material_code, material_name, warehouse_code, warehouse_name, 
    current_stock, safety_stock, shortage_qty, shortage_rate, demand_qty, expected_arrival_date, 
    shortage_level, impact_production, stats_date) VALUES
('MS_TEST001', 'M001', '测试物料 1', 'W001', '原材料仓', 
    100, 500, 400, 80.00, 1000, '2026-04-15', 'HIGH', 'PO202604001', '2026-04-10'),
('MS_TEST002', 'M002', '测试物料 2', 'W001', '原材料仓', 
    300, 400, 100, 25.00, 800, '2026-04-12', 'MEDIUM', 'PO202604002', '2026-04-10'),
('MS_TEST003', 'M003', '测试物料 3', 'W002', '半成品仓', 
    50, 200, 150, 75.00, 600, '2026-04-13', 'HIGH', 'MO202604001', '2026-04-10');

-- 4. 插入日汇总测试数据
INSERT INTO rpt_material_shortage_daily_summary (id, stats_date, warehouse_code, warehouse_name, 
    total_materials, shortage_materials, high_risk_count, medium_risk_count, low_risk_count, 
    total_shortage_qty, avg_shortage_rate) VALUES
('SUMMARY_TEST001', '2026-04-10', 'W001', '原材料仓', 
    50, 15, 5, 7, 3, 2000, 35.00),
('SUMMARY_TEST002', '2026-04-10', 'W002', '半成品仓', 
    30, 8, 3, 3, 2, 1200, 28.00);

COMMIT;
