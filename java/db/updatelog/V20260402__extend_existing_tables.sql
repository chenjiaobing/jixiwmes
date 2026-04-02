-- =====================================================
-- Phase 3: 供应商协同门户 - 扩展现有表字段
-- 创建日期：2026-04-02
-- 说明：扩展采购订单和入库单相关字段
-- =====================================================

-- 1. 扩展 busi_po_h 表，添加供应商门户相关字段
ALTER TABLE busi_po_h 
ADD COLUMN supplier_confirm_status VARCHAR(10) DEFAULT '0' COMMENT '供应商确认状态 (0-待确认，1-已确认，2-已拒绝)',
ADD COLUMN supplier_confirm_time DATETIME COMMENT '供应商确认时间',
ADD COLUMN delivery_notice_created VARCHAR(10) DEFAULT '0' COMMENT '是否已创建送货通知 (0-否，1-是)',
ADD COLUMN reconciliation_no VARCHAR(50) COMMENT '关联对账单号',
ADD COLUMN settlement_no VARCHAR(50) COMMENT '关联结算单号';

-- 2. 扩展 busi_im 表，添加供应商关联字段
ALTER TABLE busi_im
ADD COLUMN schedule_no VARCHAR(50) COMMENT '送货预约单号',
ADD COLUMN notice_no VARCHAR(50) COMMENT '送货通知单号',
ADD COLUMN supplier_code VARCHAR(50) COMMENT '供应商编码',
ADD COLUMN appointment_date DATE COMMENT '预约送货日期';

-- 3. 为 busi_po_h 表添加索引
CREATE INDEX IF NOT EXISTS idx_supplier_confirm_status ON busi_po_h(supplier_confirm_status);
CREATE INDEX IF NOT EXISTS idx_reconciliation_no ON busi_po_h(reconciliation_no);

-- 4. 为 busi_im 表添加索引
CREATE INDEX IF NOT EXISTS idx_schedule_no ON busi_im(schedule_no);
CREATE INDEX IF NOT EXISTS idx_notice_no ON busi_im(notice_no);
CREATE INDEX IF NOT EXISTS idx_supplier_code ON busi_im(supplier_code);

COMMIT;
