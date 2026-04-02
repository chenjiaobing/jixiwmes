package com.base.modules.wms.report.service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 销售计划执行服务接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
public interface ISalesPlanExecutionService {

    /**
     * 查询销售计划执行列表
     * @param params 查询参数
     * @return 销售计划执行列表
     */
    List<Map<String, Object>> querySalesPlanList(Map<String, Object> params);

    /**
     * 统计销售计划执行情况
     * @param params 统计参数
     * @return 统计数据
     */
    Map<String, Object> statisticsSalesPlan(Map<String, Object> params);

    /**
     * 查询月度汇总数据
     * @param statsMonth 统计月份
     * @param customerCode 客户编码
     * @return 月度汇总数据
     */
    List<Map<String, Object>> queryMonthlyStats(String statsMonth, String customerCode);

    /**
     * 分析执行率趋势
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 执行率趋势数据
     */
    List<Map<String, Object>> analyzeExecutionTrend(String startDate, String endDate);

    /**
     * 统计延迟原因分布
     * @param statsMonth 统计月份
     * @return 延迟原因分布
     */
    List<Map<String, Object>> analyzeDelayReasons(String statsMonth);

    /**
     * 导出销售计划执行数据为 Excel
     * @param params 查询参数
     * @return Excel 文件路径
     */
    String exportToExcel(Map<String, Object> params);
}
