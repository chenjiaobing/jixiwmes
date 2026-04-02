-- =====================================================
-- Phase 4: 报表分析系统 - 采购及时率报表
-- 创建日期：2026-04-11
-- 说明：创建采购及时率统计相关表
-- =====================================================

-- 1. 采购订单执行统计表
CREATE TABLE IF NOT EXISTS rpt_purchase_order_execution (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    order_no VARCHAR(50) NOT NULL COMMENT '采购订单号',
    supplier_code VARCHAR(50) COMMENT '供应商编码',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    material_code VARCHAR(50) COMMENT '物料编码',
    material_name VARCHAR(200) COMMENT '物料名称',
    order_qty DECIMAL(18,4) DEFAULT 0 COMMENT '订单数量',
    received_qty DECIMAL(18,4) DEFAULT 0 COMMENT '已收货数量',
    fulfillment_rate DECIMAL(5,2) DEFAULT 0 COMMENT '订单满足率 (%)',
    order_date DATE COMMENT '订单日期',
    expected_delivery_date DATE COMMENT '期望交货日期',
    actual_delivery_date DATE COMMENT '实际交货日期',
    delivery_status VARCHAR(10) COMMENT '交货状态 (ON_TIME-准时，DELAY-延迟)',
    delay_days INT DEFAULT 0 COMMENT '延迟天数',
    delay_reason TEXT COMMENT '延迟原因',
    stats_month DATE COMMENT '统计月份',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_date (order_date),
    INDEX idx_supplier_code (supplier_code),
    INDEX idx_stats_month (stats_month),
    INDEX idx_fulfillment_rate (fulfillment_rate)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单执行统计表';

-- 2. 供应商交货月度汇总表
CREATE TABLE IF NOT EXISTS rpt_supplier_delivery_monthly_stats (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    stats_month DATE NOT NULL COMMENT '统计月份',
    supplier_code VARCHAR(50) COMMENT '供应商编码',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    total_orders INT DEFAULT 0 COMMENT '总订单数',
    on_time_orders INT DEFAULT 0 COMMENT '准时交货订单数',
    delayed_orders INT DEFAULT 0 COMMENT '延迟交货订单数',
    total_order_qty DECIMAL(18,4) DEFAULT 0 COMMENT '总订单数量',
    total_received_qty DECIMAL(18,4) DEFAULT 0 COMMENT '总收货数量',
    avg_fulfillment_rate DECIMAL(5,2) DEFAULT 0 COMMENT '平均订单满足率 (%)',
    avg_on_time_rate DECIMAL(5,2) DEFAULT 0 COMMENT '平均准时交货率 (%)',
    total_delay_days INT DEFAULT 0 COMMENT '总延迟天数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_month_supplier (stats_month, supplier_code),
    INDEX idx_stats_month (stats_month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商交货月度汇总表';

-- 3. 插入测试数据
INSERT INTO rpt_purchase_order_execution (id, order_no, supplier_code, supplier_name, material_code, material_name, 
    order_qty, received_qty, fulfillment_rate, order_date, expected_delivery_date, actual_delivery_date, 
    delivery_status, delay_days, delay_reason, stats_month) VALUES
('PO_TEST001', 'PO202604001', 'S001', '测试供应商 A', 'M001', '测试物料 1', 
    1000, 1000, 100.00, '2026-04-01', '2026-04-08', '2026-04-08', 'ON_TIME', 0, NULL, '2026-04-01'),
('PO_TEST002', 'PO202604002', 'S001', '测试供应商 A', 'M002', '测试物料 2', 
    800, 720, 90.00, '2026-04-02', '2026-04-09', '2026-04-09', 'ON_TIME', 0, NULL, '2026-04-01'),
('PO_TEST003', 'PO202604003', 'S002', '测试供应商 B', 'M001', '测试物料 1', 
    1200, 1080, 90.00, '2026-04-03', '2026-04-10', '2026-04-12', 'DELAY', 2, '产能不足', '2026-04-01'),
('PO_TEST004', 'PO202604004', 'S002', '测试供应商 B', 'M003', '测试物料 3', 
    600, 600, 100.00, '2026-04-04', '2026-04-11', '2026-04-11', 'ON_TIME', 0, NULL, '2026-04-01');

-- 4. 插入月度汇总测试数据
INSERT INTO rpt_supplier_delivery_monthly_stats (id, stats_month, supplier_code, supplier_name, 
    total_orders, on_time_orders, delayed_orders, 
    total_order_qty, total_received_qty, avg_fulfillment_rate, avg_on_time_rate, total_delay_days) VALUES
('SUP_STATS001', '2026-04-01', 'S001', '测试供应商 A', 
    10, 9, 1, 10000, 9800, 98.00, 90.00, 1),
('SUP_STATS002', '2026-04-01', 'S002', '测试供应商 B', 
    8, 6, 2, 8000, 7200, 90.00, 75.00, 4);

COMMIT;
