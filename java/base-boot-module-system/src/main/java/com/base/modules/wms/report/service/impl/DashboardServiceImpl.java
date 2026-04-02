package com.base.modules.wms.report.service.impl;

import com.base.modules.wms.report.mapper.DashboardMapper;
import com.base.modules.wms.report.service.IDashboardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 数据可视化大屏服务实现类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Slf4j
@Service
public class DashboardServiceImpl implements IDashboardService {

    @Autowired
    private DashboardMapper dashboardMapper;

    @Override
    public List<Map<String, Object>> queryCoreMetrics() {
        log.info("查询核心指标");
        return dashboardMapper.queryCoreMetrics();
    }

    @Override
    public List<Map<String, Object>> querySupplierRegion() {
        log.info("查询供应商地域分布");
        return dashboardMapper.querySupplierRegion();
    }

    @Override
    public List<Map<String, Object>> queryPerformanceRanking() {
        log.info("查询绩效排名 TOP20");
        return dashboardMapper.queryPerformanceRanking();
    }

    @Override
    public List<Map<String, Object>> queryMonthlyTrend() {
        log.info("查询月度趋势");
        return dashboardMapper.queryMonthlyTrend();
    }

    @Override
    public List<Map<String, Object>> queryRealTimeActivities(Integer limit) {
        log.info("查询实时动态");
        return dashboardMapper.queryRealTimeActivities(limit);
    }
}
