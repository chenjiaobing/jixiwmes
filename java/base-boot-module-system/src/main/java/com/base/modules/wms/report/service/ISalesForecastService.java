package com.base.modules.wms.report.service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 销售预测服务接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
public interface ISalesForecastService {

    /**
     * 查询销售预测列表
     * @param params 查询参数
     * @return 销售预测列表
     */
    List<Map<String, Object>> querySalesForecastList(Map<String, Object> params);

    /**
     * 统计销售预测情况
     * @param params 统计参数
     * @return 统计数据
     */
    Map<String, Object> statisticsSalesForecast(Map<String, Object> params);

    /**
     * 生成销售预测 (调用 AI 算法)
     * @param customerCode 客户编码
     * @param materialCode 物料编码
     * @param forecastType 预测类型
     * @param horizon 预测周期
     * @return 预测结果
     */
    Map<String, Object> generateSalesForecast(
        String customerCode, 
        String materialCode, 
        String forecastType, 
        Integer horizon);

    /**
     * 分析销售预测趋势
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 趋势数据
     */
    List<Map<String, Object>> analyzeSalesForecastTrend(String startDate, String endDate);

    /**
     * 查询算法配置
     * @return 算法配置列表
     */
    List<Map<String, Object>> queryAlgorithmConfig();

    /**
     * 查询预测准确率评估
     * @param evaluationDate 评估日期
     * @return 准确率评估数据
     */
    List<Map<String, Object>> queryAccuracyEvaluation(String evaluationDate);
}
