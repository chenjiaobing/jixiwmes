package com.base.modules.wms.report.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 数据可视化大屏 Mapper 接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Mapper
public interface DashboardMapper {

    /**
     * 查询核心指标
     * @return 核心指标列表
     */
    List<Map<String, Object>> queryCoreMetrics();

    /**
     * 查询供应商地域分布
     * @return 地域分布数据
     */
    List<Map<String, Object>> querySupplierRegion();

    /**
     * 查询绩效排名 TOP20
     * @return 绩效排名数据
     */
    List<Map<String, Object>> queryPerformanceRanking();

    /**
     * 查询月度趋势
     * @return 月度趋势数据
     */
    List<Map<String, Object>> queryMonthlyTrend();

    /**
     * 查询实时动态
     * @param limit 数量限制
     * @return 实时动态数据
     */
    List<Map<String, Object>> queryRealTimeActivities(@Param("limit") Integer limit);
}
