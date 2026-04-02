-- =====================================================
-- Phase 4: 报表分析系统 - 供应商绩效报表
-- 创建日期：2026-04-11
-- 说明：创建供应商绩效统计相关表
-- =====================================================

-- 1. 供应商绩效统计表
CREATE TABLE IF NOT EXISTS rpt_supplier_performance (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    supplier_code VARCHAR(50) NOT NULL COMMENT '供应商编码',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    delivery_score DECIMAL(5,2) DEFAULT 0 COMMENT '交货评分 (40%)',
    quality_score DECIMAL(5,2) DEFAULT 0 COMMENT '质量评分 (40%)',
    service_score DECIMAL(5,2) DEFAULT 0 COMMENT '服务评分 (20%)',
    total_score DECIMAL(5,2) DEFAULT 0 COMMENT '综合评分',
    performance_level VARCHAR(10) COMMENT '绩效等级 (A/B/C/D)',
    total_orders INT DEFAULT 0 COMMENT '总订单数',
    on_time_orders INT DEFAULT 0 COMMENT '准时交货订单数',
    quality_pass_batches INT DEFAULT 0 COMMENT '合格批次',
    total_batches INT DEFAULT 0 COMMENT '总批次',
    complaint_count INT DEFAULT 0 COMMENT '投诉次数',
    stats_month DATE COMMENT '统计月份',
    ranking INT DEFAULT 0 COMMENT '排名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_supplier_code (supplier_code),
    INDEX idx_stats_month (stats_month),
    INDEX idx_total_score (total_score),
    INDEX idx_performance_level (performance_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商绩效统计表';

-- 2. 供应商绩效月度汇总表
CREATE TABLE IF NOT EXISTS rpt_supplier_performance_monthly_summary (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    stats_month DATE NOT NULL COMMENT '统计月份',
    total_suppliers INT DEFAULT 0 COMMENT '总供应商数',
    grade_a_count INT DEFAULT 0 COMMENT 'A 级供应商数量',
    grade_b_count INT DEFAULT 0 COMMENT 'B 级供应商数量',
    grade_c_count INT DEFAULT 0 COMMENT 'C 级供应商数量',
    grade_d_count INT DEFAULT 0 COMMENT 'D 级供应商数量',
    avg_delivery_score DECIMAL(5,2) DEFAULT 0 COMMENT '平均交货评分',
    avg_quality_score DECIMAL(5,2) DEFAULT 0 COMMENT '平均质量评分',
    avg_service_score DECIMAL(5,2) DEFAULT 0 COMMENT '平均服务评分',
    avg_total_score DECIMAL(5,2) DEFAULT 0 COMMENT '平均综合评分',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_month (stats_month),
    INDEX idx_stats_month (stats_month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商绩效月度汇总表';

-- 3. 插入测试数据
INSERT INTO rpt_supplier_performance (id, supplier_code, supplier_name, 
    delivery_score, quality_score, service_score, total_score, performance_level,
    total_orders, on_time_orders, quality_pass_batches, total_batches, complaint_count, 
    stats_month, ranking) VALUES
('PERF_TEST001', 'S001', '测试供应商 A', 
    95.00, 98.00, 92.00, 95.60, 'A', 50, 48, 49, 50, 0, '2026-04', 1),
('PERF_TEST002', 'S002', '测试供应商 B', 
    88.00, 92.00, 85.00, 89.00, 'B', 40, 35, 38, 40, 1, '2026-04', 2),
('PERF_TEST003', 'S003', '测试供应商 C', 
    75.00, 80.00, 70.00, 76.00, 'C', 30, 22, 25, 30, 3, '2026-04', 3),
('PERF_TEST004', 'S004', '测试供应商 D', 
    60.00, 65.00, 55.00, 60.50, 'D', 20, 12, 14, 20, 5, '2026-04', 4);

-- 4. 插入月度汇总测试数据
INSERT INTO rpt_supplier_performance_monthly_summary (id, stats_month, 
    total_suppliers, grade_a_count, grade_b_count, grade_c_count, grade_d_count,
    avg_delivery_score, avg_quality_score, avg_service_score, avg_total_score) VALUES
('SUMMARY_PERF001', '2026-04', 10, 3, 4, 2, 1, 85.50, 88.00, 82.00, 85.20);

COMMIT;
