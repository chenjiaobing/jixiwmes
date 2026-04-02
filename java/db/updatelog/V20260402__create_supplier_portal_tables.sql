-- =====================================================
-- Phase 3: 供应商协同门户 - 数据库表创建脚本
-- 创建日期：2026-04-02
-- 说明：创建供应商门户核心业务表
-- =====================================================

-- 1. 供应商基本信息表
CREATE TABLE IF NOT EXISTS sup_supplier_info (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    supplier_code VARCHAR(50) NOT NULL UNIQUE COMMENT '供应商编码',
    supplier_name VARCHAR(200) NOT NULL COMMENT '供应商名称',
    supplier_type VARCHAR(20) COMMENT '供应商类型 (RAW-原材料，SEMI-半成品)',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    address VARCHAR(500) COMMENT '地址',
    bank_name VARCHAR(100) COMMENT '开户银行',
    bank_account VARCHAR(50) COMMENT '银行账号',
    tax_no VARCHAR(50) COMMENT '税号',
    status VARCHAR(10) DEFAULT '1' COMMENT '状态 (0-停用，1-启用)',
    login_account VARCHAR(50) UNIQUE COMMENT '登录账号',
    login_password VARCHAR(100) COMMENT '登录密码 (加密)',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark TEXT COMMENT '备注',
    INDEX idx_supplier_code (supplier_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商基本信息表';

-- 2. 送货通知单表
CREATE TABLE IF NOT EXISTS sup_delivery_notice (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    notice_no VARCHAR(50) NOT NULL UNIQUE COMMENT '送货通知单号',
    order_no VARCHAR(50) NOT NULL COMMENT '采购订单号',
    supplier_code VARCHAR(50) NOT NULL COMMENT '供应商编码',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    warehouse_code VARCHAR(50) COMMENT '仓库编码',
    warehouse_name VARCHAR(100) COMMENT '仓库名称',
    delivery_date DATE COMMENT '要求送货日期',
    total_qty DECIMAL(18,4) DEFAULT 0 COMMENT '总数量',
    total_amount DECIMAL(18,2) DEFAULT 0 COMMENT '总金额',
    status VARCHAR(10) DEFAULT '0' COMMENT '状态 (0-待确认，1-已确认，2-已收货，3-已完成)',
    confirm_time DATETIME COMMENT '确认时间',
    receive_time DATETIME COMMENT '收货时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark TEXT COMMENT '备注',
    INDEX idx_notice_no (notice_no),
    INDEX idx_order_no (order_no),
    INDEX idx_supplier_code (supplier_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='送货通知单表';

-- 3. 送货通知明细表
CREATE TABLE IF NOT EXISTS sup_delivery_notice_item (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    notice_id VARCHAR(64) NOT NULL COMMENT '送货通知单 ID',
    line_no INT DEFAULT 1 COMMENT '行号',
    material_code VARCHAR(50) NOT NULL COMMENT '物料编码',
    material_name VARCHAR(200) COMMENT '物料名称',
    specification VARCHAR(200) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    plan_qty DECIMAL(18,4) DEFAULT 0 COMMENT '计划数量',
    received_qty DECIMAL(18,4) DEFAULT 0 COMMENT '已收数量',
    price DECIMAL(18,4) DEFAULT 0 COMMENT '单价',
    amount DECIMAL(18,2) DEFAULT 0 COMMENT '金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_notice_id (notice_id),
    INDEX idx_material_code (material_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='送货通知明细表';

-- 4. 送货预约时间表
CREATE TABLE IF NOT EXISTS sup_delivery_schedule (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    schedule_no VARCHAR(50) NOT NULL UNIQUE COMMENT '预约单号',
    notice_no VARCHAR(50) NOT NULL COMMENT '送货通知单号',
    supplier_code VARCHAR(50) NOT NULL COMMENT '供应商编码',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    warehouse_code VARCHAR(50) COMMENT '仓库编码',
    warehouse_name VARCHAR(100) COMMENT '仓库名称',
    appointment_date DATE NOT NULL COMMENT '预约日期',
    appointment_time_start TIME NOT NULL COMMENT '开始时间段',
    appointment_time_end TIME NOT NULL COMMENT '结束时间段',
    car_no VARCHAR(20) COMMENT '车牌号',
    driver_name VARCHAR(50) COMMENT '司机姓名',
    driver_phone VARCHAR(20) COMMENT '司机电话',
    status VARCHAR(10) DEFAULT '0' COMMENT '状态 (0-待审核，1-已通过，2-已拒绝，3-已取消，4-已完成)',
    audit_time DATETIME COMMENT '审核时间',
    audit_remark VARCHAR(500) COMMENT '审核备注',
    actual_arrive_time DATETIME COMMENT '实际到达时间',
    actual_finish_time DATETIME COMMENT '实际完成时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark TEXT COMMENT '备注',
    INDEX idx_schedule_no (schedule_no),
    INDEX idx_notice_no (notice_no),
    INDEX idx_supplier_code (supplier_code),
    INDEX idx_appointment_date (appointment_date),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='送货预约时间表';

-- 5. 对账单表
CREATE TABLE IF NOT EXISTS sup_reconciliation (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    reconciliation_no VARCHAR(50) NOT NULL UNIQUE COMMENT '对账单号',
    supplier_code VARCHAR(50) NOT NULL COMMENT '供应商编码',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    start_date DATE NOT NULL COMMENT '对账开始日期',
    end_date DATE NOT NULL COMMENT '对账结束日期',
    total_qty DECIMAL(18,4) DEFAULT 0 COMMENT '总数量',
    total_amount DECIMAL(18,2) DEFAULT 0 COMMENT '总金额',
    tax_rate DECIMAL(5,2) DEFAULT 0 COMMENT '税率 (%)',
    tax_amount DECIMAL(18,2) DEFAULT 0 COMMENT '税额',
    final_amount DECIMAL(18,2) DEFAULT 0 COMMENT '最终金额',
    status VARCHAR(10) DEFAULT '0' COMMENT '状态 (0-待确认，1-已确认，2-有异议，3-已完成)',
    confirm_time DATETIME COMMENT '确认时间',
    dispute_reason TEXT COMMENT '异议原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark TEXT COMMENT '备注',
    INDEX idx_reconciliation_no (reconciliation_no),
    INDEX idx_supplier_code (supplier_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账单表';

-- 6. 对账单明细表
CREATE TABLE IF NOT EXISTS sup_reconciliation_item (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    reconciliation_id VARCHAR(64) NOT NULL COMMENT '对账单 ID',
    line_no INT DEFAULT 1 COMMENT '行号',
    order_no VARCHAR(50) COMMENT '采购订单号',
    receipt_no VARCHAR(50) COMMENT '入库单号',
    receipt_date DATE COMMENT '入库日期',
    material_code VARCHAR(50) NOT NULL COMMENT '物料编码',
    material_name VARCHAR(200) COMMENT '物料名称',
    specification VARCHAR(200) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    qty DECIMAL(18,4) DEFAULT 0 COMMENT '数量',
    price DECIMAL(18,4) DEFAULT 0 COMMENT '单价',
    amount DECIMAL(18,2) DEFAULT 0 COMMENT '金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_reconciliation_id (reconciliation_id),
    INDEX idx_order_no (order_no),
    INDEX idx_receipt_no (receipt_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对账单明细表';

-- 7. 结算单表
CREATE TABLE IF NOT EXISTS sup_settlement (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    settlement_no VARCHAR(50) NOT NULL UNIQUE COMMENT '结算单号',
    reconciliation_no VARCHAR(50) NOT NULL COMMENT '对账单号',
    supplier_code VARCHAR(50) NOT NULL COMMENT '供应商编码',
    supplier_name VARCHAR(200) COMMENT '供应商名称',
    invoice_no VARCHAR(50) COMMENT '发票号码',
    invoice_amount DECIMAL(18,2) DEFAULT 0 COMMENT '开票金额',
    pay_amount DECIMAL(18,2) DEFAULT 0 COMMENT '付款金额',
    pay_date DATE COMMENT '付款日期',
    pay_status VARCHAR(10) DEFAULT '0' COMMENT '付款状态 (0-未付款，1-部分付款，2-已付款)',
    status VARCHAR(10) DEFAULT '0' COMMENT '状态 (0-待确认，1-已确认，2-已完成)',
    confirm_time DATETIME COMMENT '确认时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark TEXT COMMENT '备注',
    INDEX idx_settlement_no (settlement_no),
    INDEX idx_reconciliation_no (reconciliation_no),
    INDEX idx_supplier_code (supplier_code),
    INDEX idx_pay_status (pay_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='结算单表';

-- 8. 供应商消息通知表
CREATE TABLE IF NOT EXISTS sup_message (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    message_no VARCHAR(50) NOT NULL UNIQUE COMMENT '消息编号',
    supplier_code VARCHAR(50) NOT NULL COMMENT '供应商编码',
    message_type VARCHAR(20) COMMENT '消息类型 (ORDER-订单，DELIVERY-送货，RECONCILE-对账，SETTLE-结算，SYSTEM-系统)',
    title VARCHAR(200) NOT NULL COMMENT '消息标题',
    content TEXT NOT NULL COMMENT '消息内容',
    is_read VARCHAR(10) DEFAULT '0' COMMENT '是否已读 (0-未读，1-已读)',
    read_time DATETIME COMMENT '阅读时间',
    send_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    remark TEXT COMMENT '备注',
    INDEX idx_supplier_code (supplier_code),
    INDEX idx_message_type (message_type),
    INDEX idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商消息通知表';

-- 插入测试数据
INSERT INTO sup_supplier_info (id, supplier_code, supplier_name, supplier_type, contact_person, contact_phone, contact_email, address, bank_name, bank_account, tax_no, status, login_account, login_password, remark) 
VALUES 
('SUP001', 'S001', '深圳芯片科技有限公司', 'RAW', '张三', '13800138001', 'zhangsan@szchip.com', '深圳市南山区科技园路 1 号', '中国银行深圳分行', '6227001234567890123', '91440300MA5XXXXX', '1', 's001', '$2a$10$test_password_hash', '测试供应商 - 芯片'),
('SUP002', 'S002', '东莞电子元件厂', 'RAW', '李四', '13800138002', 'lisi@dgelec.com', '东莞市长安镇工业园路 2 号', '工商银行东莞分行', '6222009876543210987', '91441900MA5YYYYY', '1', 's002', '$2a$10$test_password_hash', '测试供应商 - 电子元件');

COMMIT;
