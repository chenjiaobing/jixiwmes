-- =====================================================
-- Phase 5: 智能预测与决策支持系统
-- Task 1: 销售智能预测系统
-- 创建日期：2026-04-11
-- 说明：创建销售预测相关数据库表
-- =====================================================

-- 1. 销售预测结果表
CREATE TABLE IF NOT EXISTS rpt_sales_forecast (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    forecast_no VARCHAR(50) NOT NULL COMMENT '预测单号',
    customer_code VARCHAR(50) COMMENT '客户编码',
    customer_name VARCHAR(200) COMMENT '客户名称',
    material_code VARCHAR(50) COMMENT '物料编码',
    material_name VARCHAR(200) COMMENT '物料名称',
    forecast_date DATE NOT NULL COMMENT '预测日期',
    forecast_qty DECIMAL(18,4) DEFAULT 0 COMMENT '预测数量',
    actual_qty DECIMAL(18,4) DEFAULT 0 COMMENT '实际数量',
    forecast_accuracy DECIMAL(5,2) DEFAULT 0 COMMENT '预测准确率 (%)',
    algorithm_type VARCHAR(50) COMMENT '算法类型 (ARIMA/PROPHET/LSTM/COMBINED)',
    confidence_level DECIMAL(5,2) DEFAULT 0 COMMENT '置信度 (%)',
    forecast_type VARCHAR(20) COMMENT '预测类型 (DAILY/WEEKLY/MONTHLY)',
    forecast_horizon INT COMMENT '预测周期 (天)',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态 (ACTIVE/HISTORICAL)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_forecast_date (forecast_date),
    INDEX idx_customer_code (customer_code),
    INDEX idx_material_code (material_code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售预测结果表';

-- 2. 预测算法配置表
CREATE TABLE IF NOT EXISTS cfg_forecast_algorithm (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    algorithm_name VARCHAR(100) NOT NULL COMMENT '算法名称',
    algorithm_type VARCHAR(50) NOT NULL COMMENT '算法类型 (ARIMA/PROPHET/LSTM/COMBINED)',
    algorithm_version VARCHAR(20) COMMENT '算法版本',
    parameters TEXT COMMENT '算法参数 (JSON 格式)',
    weight DECIMAL(5,2) DEFAULT 0 COMMENT '权重 (组合预测时使用)',
    is_active TINYINT(1) DEFAULT 1 COMMENT '是否启用 (0-否，1-是)',
    is_default TINYINT(1) DEFAULT 0 COMMENT '是否默认算法',
    description VARCHAR(500) COMMENT '算法描述',
    created_by VARCHAR(50) COMMENT '创建人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_algorithm_name (algorithm_name),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预测算法配置表';

-- 3. 预测准确率评估表
CREATE TABLE IF NOT EXISTS rpt_forecast_accuracy_evaluation (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    evaluation_date DATE NOT NULL COMMENT '评估日期',
    algorithm_type VARCHAR(50) COMMENT '算法类型',
    mae DECIMAL(18,4) DEFAULT 0 COMMENT '平均绝对误差 (MAE)',
    mse DECIMAL(18,4) DEFAULT 0 COMMENT '均方误差 (MSE)',
    rmse DECIMAL(18,4) DEFAULT 0 COMMENT '均方根误差 (RMSE)',
    mape DECIMAL(18,4) DEFAULT 0 COMMENT '平均绝对百分比误差 (MAPE %)',
    accuracy_rate DECIMAL(5,2) DEFAULT 0 COMMENT '平均准确率 (%)',
    total_samples INT DEFAULT 0 COMMENT '样本总数',
    evaluation_period VARCHAR(20) COMMENT '评估周期 (DAILY/WEEKLY/MONTHLY)',
    remarks VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_evaluation_date (evaluation_date),
    INDEX idx_algorithm_type (algorithm_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预测准确率评估表';

-- 4. 预测特征配置表
CREATE TABLE IF NOT EXISTS cfg_forecast_feature (
    id VARCHAR(64) PRIMARY KEY COMMENT '主键 ID',
    feature_name VARCHAR(100) NOT NULL COMMENT '特征名称',
    feature_type VARCHAR(50) COMMENT '特征类型 (TIME/TREND/SEASONAL/PROMOTION)',
    feature_weight DECIMAL(5,2) DEFAULT 0 COMMENT '特征权重',
    is_enabled TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    data_source VARCHAR(200) COMMENT '数据来源表',
    calculation_logic TEXT COMMENT '计算逻辑',
    description VARCHAR(500) COMMENT '特征描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_feature_name (feature_name),
    INDEX idx_feature_type (feature_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预测特征配置表';

-- 5. 插入测试数据 - 算法配置
INSERT INTO cfg_forecast_algorithm VALUES
('ALG_ARIMA_001', 'ARIMA 时间序列预测', 'ARIMA', 'v1.0', 
 '{"p": 2, "d": 1, "q": 2, "seasonal": false}', 100.00, 1, 0, 
 '适用于短期预测，对趋势变化敏感', 'AI Assistant', NOW(), NOW()),
('ALG_PROPHET_001', 'Prophet 季节性预测', 'PROPHET', 'v1.0', 
 '{"changepoint_prior_scale": 0.05, "seasonality_mode": "additive"}', 100.00, 1, 0,
 '适用于中期预测，擅长处理季节性因素', 'AI Assistant', NOW(), NOW()),
('ALG_LSTM_001', 'LSTM 深度学习预测', 'LSTM', 'v1.0', 
 '{"epochs": 100, "batch_size": 32, "learning_rate": 0.001}', 100.00, 0, 0,
 '适用于长期预测，需要大量训练数据', 'AI Assistant', NOW(), NOW()),
('ALG_COMBINED_001', '组合预测 (加权平均)', 'COMBINED', 'v1.0', 
 '{"arima_weight": 0.4, "prophet_weight": 0.4, "lstm_weight": 0.2}', 100.00, 1, 1,
 '综合多种算法优势，提升预测准确率', 'AI Assistant', NOW(), NOW());

-- 6. 插入测试数据 - 特征配置
INSERT INTO cfg_forecast_feature VALUES
('FEAT_TIME_001', '时间趋势', 'TIME', 30.00, 1, 
 'rpt_sales_forecast', '基于历史数据的线性/非线性趋势', '捕捉销售的上升或下降趋势', NOW(), NOW()),
('FEAT_SEASONAL_001', '季节性因素', 'SEASONAL', 40.00, 1,
 'rpt_sales_forecast', '月度/季度/年度周期性波动', '处理节假日、季节等周期性影响', NOW(), NOW()),
('FEAT_PROMO_001', '促销活动', 'PROMOTION', 20.00, 1,
 'busi_sales_order', '促销期间的销量增幅系数', '考虑促销活动对销量的拉动作用', NOW(), NOW()),
('FEAT_TREND_001', '市场趋势', 'TREND', 10.00, 1,
 'external_market_data', '行业增长率、市场份额变化', '考虑整体市场环境的影响', NOW(), NOW());

-- 7. 插入测试数据 - 预测结果 (模拟)
INSERT INTO rpt_sales_forecast VALUES
('FC_TEST001', 'FC20260411001', 'C001', '测试客户 A', 'M001', '测试物料 1', 
 '2026-04-15', 1000.0000, 0, 0, 'COMBINED', 92.50, 'DAILY', 7, 'ACTIVE', NOW(), NOW()),
('FC_TEST002', 'FC20260411002', 'C001', '测试客户 A', 'M001', '测试物料 1', 
 '2026-04-16', 1050.0000, 0, 0, 'COMBINED', 91.80, 'DAILY', 7, 'ACTIVE', NOW(), NOW()),
('FC_TEST003', 'FC20260411003', 'C002', '测试客户 B', 'M002', '测试物料 2', 
 '2026-04-15', 800.0000, 0, 0, 'PROPHET', 89.20, 'DAILY', 7, 'ACTIVE', NOW(), NOW());

-- 8. 插入测试数据 - 准确率评估 (模拟)
INSERT INTO rpt_forecast_accuracy_evaluation VALUES
('EVAL_TEST001', '2026-04-10', 'COMBINED', 
 50.0000, 3000.0000, 54.7700, 8.50, 91.50, 100, 'DAILY', 
 '组合预测表现最佳，MAPE 控制在 8.5%', NOW());

COMMIT;
