package com.base.modules.wms.report.service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 供应商绩效服务接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
public interface ISupplierPerformanceService {

    /**
     * 查询供应商绩效列表
     * @param params 查询参数
     * @return 供应商绩效列表
     */
    List<Map<String, Object>> querySupplierPerformanceList(Map<String, Object> params);

    /**
     * 统计供应商绩效情况
     * @param params 统计参数
     * @return 统计数据
     */
    Map<String, Object> statisticsSupplierPerformance(Map<String, Object> params);

    /**
     * 查询供应商绩效排名 TOP10
     * @param statsMonth 统计月份
     * @return 供应商绩效排名 TOP10
     */
    List<Map<String, Object>> queryTop10Suppliers(String statsMonth);

    /**
     * 分析供应商绩效趋势
     * @param supplierCode 供应商编码
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 供应商绩效趋势数据
     */
    List<Map<String, Object>> analyzeSupplierPerformanceTrend(String supplierCode, String startDate, String endDate);

    /**
     * 统计绩效等级分布
     * @param statsMonth 统计月份
     * @return 绩效等级分布
     */
    List<Map<String, Object>> analyzePerformanceLevelDistribution(String statsMonth);

    /**
     * 导出供应商绩效数据为 Excel
     * @param params 查询参数
     * @return Excel 文件路径
     */
    String exportToExcel(Map<String, Object> params);
}
