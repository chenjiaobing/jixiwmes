package com.base.modules.wms.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.report.entity.SalesPlanExecution;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 销售计划执行统计表 Mapper 接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Mapper
public interface SalesPlanExecutionMapper extends BaseMapper<SalesPlanExecution> {

    /**
     * 查询销售计划执行列表
     * @param params 查询参数
     * @return 销售计划执行列表
     */
    List<SalesPlanExecution> selectSalesPlanList(@Param("params") Map<String, Object> params);

    /**
     * 统计销售计划执行情况
     * @param params 统计参数
     * @return 统计数据
     */
    List<Map<String, Object>> statisticsSalesPlan(@Param("params") Map<String, Object> params);

    /**
     * 查询月度汇总数据
     * @param statsMonth 统计月份
     * @param customerCode 客户编码
     * @return 月度汇总数据
     */
    List<Map<String, Object>> selectMonthlyStats(@Param("statsMonth") String statsMonth,
                                                  @Param("customerCode") String customerCode);

    /**
     * 分析执行率趋势
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 执行率趋势数据
     */
    List<Map<String, Object>> analyzeExecutionTrend(@Param("startDate") String startDate,
                                                     @Param("endDate") String endDate);

    /**
     * 统计延迟原因分布
     * @param statsMonth 统计月份
     * @return 延迟原因分布
     */
    List<Map<String, Object>> analyzeDelayReasons(@Param("statsMonth") String statsMonth);
}
