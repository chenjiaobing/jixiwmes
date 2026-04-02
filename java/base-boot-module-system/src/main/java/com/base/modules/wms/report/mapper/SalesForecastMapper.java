package com.base.modules.wms.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.report.entity.SalesForecast;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 销售预测 Mapper 接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Mapper
public interface SalesForecastMapper extends BaseMapper<SalesForecast> {

    /**
     * 查询销售预测列表
     * @param params 查询参数
     * @return 销售预测列表
     */
    List<Map<String, Object>> selectSalesForecastList(@Param("params") Map<String, Object> params);

    /**
     * 统计销售预测情况
     * @param params 统计参数
     * @return 统计数据
     */
    List<Map<String, Object>> statisticsSalesForecast(@Param("params") Map<String, Object> params);

    /**
     * 分析销售预测趋势
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 趋势数据
     */
    List<Map<String, Object>> analyzeSalesForecastTrend(
        @Param("startDate") String startDate,
        @Param("endDate") String endDate);

    /**
     * 查询算法配置列表
     * @return 算法配置列表
     */
    List<Map<String, Object>> selectAlgorithmConfigList();

    /**
     * 查询准确率评估数据
     * @param evaluationDate 评估日期
     * @return 准确率评估数据
     */
    List<Map<String, Object>> selectAccuracyEvaluation(@Param("evaluationDate") String evaluationDate);
}
