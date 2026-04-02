-- =====================================================
-- Phase 3: 供应商协同门户 - 数据库索引优化
-- 创建日期：2026-04-10
-- 说明：添加复合索引和覆盖索引，提升查询性能
-- =====================================================

-- 1. sup_supplier_info 表索引优化
CREATE INDEX idx_supplier_status_type ON sup_supplier_info(status, supplier_type);
CREATE INDEX idx_supplier_login_account ON sup_supplier_info(login_account);
CREATE INDEX idx_supplier_credit_level ON sup_supplier_info(credit_level, credit_score);

-- 2. sup_message 表索引优化
CREATE INDEX idx_message_supplier_read ON sup_message(supplier_code, is_read);
CREATE INDEX idx_message_send_time ON sup_message(send_time);
CREATE INDEX idx_message_type_time ON sup_message(message_type, send_time);

-- 3. sup_delivery_notice 表索引优化 (如果已存在则跳过)
CREATE INDEX IF NOT EXISTS idx_delivery_po_no ON sup_delivery_notice(po_no);
CREATE INDEX IF NOT EXISTS idx_delivery_supplier_date ON sup_delivery_notice(supplier_code, delivery_date);
CREATE INDEX IF NOT EXISTS idx_delivery_status ON sup_delivery_notice(delivery_status);

-- 4. sup_delivery_schedule 表索引优化
CREATE INDEX idx_schedule_supplier_warehouse ON sup_delivery_schedule(supplier_code, warehouse_code);
CREATE INDEX idx_schedule_appointment_time ON sup_delivery_schedule(appointment_time);
CREATE INDEX IF NOT EXISTS idx_schedule_status ON sup_delivery_schedule(schedule_status);

-- 5. sup_reconciliation 表索引优化
CREATE INDEX idx_reconcile_supplier_month ON sup_reconciliation(supplier_code, reconcile_month);
CREATE INDEX idx_reconcile_status ON sup_reconciliation(reconcile_status);
CREATE INDEX idx_reconcile_create_time ON sup_reconciliation(create_time);

-- 6. sup_settlement 表索引优化
CREATE INDEX idx_settle_supplier_status ON sup_settlement(supplier_code, settle_status);
CREATE INDEX idx_settle_reconcile_no ON sup_settlement(reconciliation_no);

-- 7. sup_credit_record 表索引优化
CREATE INDEX idx_credit_record_supplier_type ON sup_credit_record(supplier_code, record_type);
CREATE INDEX idx_credit_record_time ON sup_credit_record(create_time);

-- 8. sup_performance_stats 表索引优化
CREATE INDEX idx_performance_supplier_month ON sup_performance_stats(supplier_code, stats_month);
CREATE INDEX idx_performance_month ON sup_performance_stats(stats_month);

-- 9. busi_po_h 表扩展字段索引 (Phase 3 关联表)
CREATE INDEX idx_po_supplier_confirm ON busi_po_h(supplier_code, supplier_confirm_status);
CREATE INDEX idx_po_supplier_confirm_time ON busi_po_h(supplier_confirm_time);

-- 10. busi_im 表扩展字段索引 (Phase 3 关联表)
CREATE INDEX idx_im_delivery_notice ON busi_im(delivery_notice_no);
CREATE INDEX idx_im_delivery_schedule ON busi_im(delivery_schedule_no);

COMMIT;
