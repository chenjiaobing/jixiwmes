-- =====================================================
-- Phase 3: 供应商协同门户 - 信用等级优化
-- 创建日期：2026-04-10
-- 说明：添加供应商信用评级相关字段
-- =====================================================

-- 1. 为 sup_supplier_info 表添加信用等级字段
ALTER TABLE sup_supplier_info 
ADD COLUMN credit_level VARCHAR(10) DEFAULT 'B' COMMENT '信用等级 (AAA,AA,A,BBB,BB,B)',
ADD COLUMN credit_score DECIMAL(5,2) DEFAULT 70.00 COMMENT '信用分数 (0-100)',
ADD COLUMN last_assessment_time DATETIME COMMENT '最近评估时间',
ADD COLUMN on_time_delivery_rate DECIMAL(5,2) DEFAULT 0 COMMENT '交货及时率 (%)',
ADD COLUMN quality_pass_rate DECIMAL(5,2) DEFAULT 0 COMMENT '质量合格率 (%)',
ADD COLUMN reconciliation_accuracy_rate DECIMAL(5,2) DEFAULT 0 COMMENT '对账准确率 (%)';

-- 2. 创建供应商信用记录表
CREATE TABLE IF NOT EXISTS sup_credit_record (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    supplier_code VARCHAR(50) NOT NULL COMMENT '供应商编码',
    record_type VARCHAR(20) NOT NULL COMMENT '记录类型 (DELIVERY-交货，QUALITY-质量，RECONCILE-对账，ORDER-订单)',
    score_change DECIMAL(5,2) DEFAULT 0 COMMENT '分数变化',
    reason TEXT COMMENT '原因说明',
    reference_no VARCHAR(50) COMMENT '关联单号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    remark TEXT COMMENT '备注',
    INDEX idx_supplier_code (supplier_code),
    INDEX idx_record_type (record_type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商信用记录表';

-- 3. 创建供应商绩效统计表
CREATE TABLE IF NOT EXISTS sup_performance_stats (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    supplier_code VARCHAR(50) NOT NULL COMMENT '供应商编码',
    stats_month DATE NOT NULL COMMENT '统计月份',
    total_orders INT DEFAULT 0 COMMENT '总订单数',
    on_time_deliveries INT DEFAULT 0 COMMENT '及时交货数',
    late_deliveries INT DEFAULT 0 COMMENT '延迟交货数',
    total_qty DECIMAL(18,4) DEFAULT 0 COMMENT '总数量',
    pass_qty DECIMAL(18,4) DEFAULT 0 COMMENT '合格数量',
    total_amount DECIMAL(18,2) DEFAULT 0 COMMENT '总金额',
    reconciliation_count INT DEFAULT 0 COMMENT '对账次数',
    accurate_reconciliations INT DEFAULT 0 COMMENT '准确对账数',
    credit_score_start DECIMAL(5,2) DEFAULT 0 COMMENT '期初分数',
    credit_score_end DECIMAL(5,2) DEFAULT 0 COMMENT '期末分数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_supplier_month (supplier_code, stats_month),
    INDEX idx_stats_month (stats_month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商绩效统计表';

-- 4. 更新测试数据
UPDATE sup_supplier_info SET 
    credit_level = 'A',
    credit_score = 85.00,
    on_time_delivery_rate = 95.00,
    quality_pass_rate = 98.00,
    reconciliation_accuracy_rate = 100.00,
    last_assessment_time = NOW()
WHERE supplier_code = 'S001';

UPDATE sup_supplier_info SET 
    credit_level = 'BBB',
    credit_score = 75.00,
    on_time_delivery_rate = 85.00,
    quality_pass_rate = 92.00,
    reconciliation_accuracy_rate = 95.00,
    last_assessment_time = NOW()
WHERE supplier_code = 'S002';

COMMIT;
