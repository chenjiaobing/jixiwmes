package com.base.modules.wms.report.service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 缺料统计服务接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
public interface IMaterialShortageService {

    /**
     * 查询缺料统计列表
     * @param params 查询参数
     * @return 缺料统计列表
     */
    List<Map<String, Object>> queryMaterialShortageList(Map<String, Object> params);

    /**
     * 统计缺料情况
     * @param params 统计参数
     * @return 统计数据
     */
    Map<String, Object> statisticsMaterialShortage(Map<String, Object> params);

    /**
     * 查询仓库缺料汇总
     * @param statsDate 统计日期
     * @param warehouseCode 仓库编码
     * @return 仓库缺料汇总
     */
    List<Map<String, Object>> queryWarehouseShortageSummary(String statsDate, String warehouseCode);

    /**
     * 分析缺料趋势
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 缺料趋势数据
     */
    List<Map<String, Object>> analyzeShortageTrend(String startDate, String endDate);

    /**
     * 统计缺料等级分布
     * @param statsDate 统计日期
     * @return 缺料等级分布
     */
    List<Map<String, Object>> analyzeShortageLevelDistribution(String statsDate);

    /**
     * 导出缺料数据为 Excel
     * @param params 查询参数
     * @return Excel 文件路径
     */
    String exportToExcel(Map<String, Object> params);
}
