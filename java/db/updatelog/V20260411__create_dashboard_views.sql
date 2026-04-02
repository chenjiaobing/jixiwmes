-- =====================================================
-- Phase 4: 报表分析系统 - 数据可视化大屏
-- 创建日期：2026-04-11
-- 说明：创建数据可视化大屏聚合查询视图
-- =====================================================

-- 1. 供应链核心指标实时统计视图
CREATE OR REPLACE VIEW v_dashboard_core_metrics AS
SELECT 
    '订单统计' as metric_type,
    COUNT(*) as total_count,
    SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) as completed_count,
    SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending_count
FROM busi_po_h
WHERE create_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)

UNION ALL

SELECT 
    '送货统计' as metric_type,
    COUNT(*) as total_count,
    SUM(CASE WHEN delivery_status = 'DELIVERED' THEN 1 ELSE 0 END) as completed_count,
    SUM(CASE WHEN delivery_status = 'IN_TRANSIT' THEN 1 ELSE 0 END) as pending_count
FROM sup_delivery_notice
WHERE create_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)

UNION ALL

SELECT 
    '缺料预警' as metric_type,
    COUNT(*) as total_count,
    SUM(CASE WHEN shortage_level = 'HIGH' THEN 1 ELSE 0 END) as high_risk_count,
    SUM(CASE WHEN shortage_level IN ('MEDIUM', 'LOW') THEN 1 ELSE 0 END) as other_risk_count
FROM rpt_material_shortage
WHERE stats_date = CURDATE();

-- 2. 供应商地域分布视图
CREATE OR REPLACE VIEW v_dashboard_supplier_region AS
SELECT 
    CASE 
        WHEN province LIKE '%广东%' THEN '华南'
        WHEN province LIKE '%江苏%' OR province LIKE '%浙江%' OR province LIKE '%上海%' THEN '华东'
        WHEN province LIKE '%山东%' OR province LIKE '%河北%' THEN '华北'
        WHEN province LIKE '%湖北%' OR province LIKE '%湖南%' THEN '华中'
        WHEN province LIKE '%四川%' OR province LIKE '%重庆%' THEN '西南'
        ELSE '其他'
    END as region,
    COUNT(*) as supplier_count,
    AVG(credit_score) as avg_credit_score
FROM sup_supplier_info
WHERE status = 'ACTIVE'
GROUP BY region;

-- 3. 实时绩效排名视图 (当月)
CREATE OR REPLACE VIEW v_dashboard_performance_ranking AS
SELECT 
    supplier_code,
    supplier_name,
    total_score,
    delivery_score,
    quality_score,
    service_score,
    performance_level,
    ranking
FROM rpt_supplier_performance
WHERE stats_month = DATE_FORMAT(CURDATE(), '%Y-%m-01')
ORDER BY total_score DESC
LIMIT 20;

-- 4. 月度趋势统计视图
CREATE OR REPLACE VIEW v_dashboard_monthly_trend AS
SELECT 
    DATE_FORMAT(stats_month, '%Y-%m') as month,
    COUNT(DISTINCT supplier_code) as active_suppliers,
    AVG(avg_total_score) as avg_performance_score,
    SUM(total_orders) as total_orders,
    SUM(on_time_orders) * 100.0 / NULLIF(SUM(total_orders), 0) as on_time_rate
FROM rpt_supplier_performance_monthly_summary
WHERE stats_month >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH)
GROUP BY DATE_FORMAT(stats_month, '%Y-%m')
ORDER BY month;

-- 5. 插入测试数据
INSERT INTO v_dashboard_core_metrics VALUES ('订单统计', 500, 450, 50);
INSERT INTO v_dashboard_core_metrics VALUES ('送货统计', 380, 360, 20);
INSERT INTO v_dashboard_core_metrics VALUES ('缺料预警', 25, 8, 17);

COMMIT;
