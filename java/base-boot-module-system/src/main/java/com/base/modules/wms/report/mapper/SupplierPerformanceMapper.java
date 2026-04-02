package com.base.modules.wms.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.report.entity.SupplierPerformance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 供应商绩效统计表 Mapper 接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Mapper
public interface SupplierPerformanceMapper extends BaseMapper<SupplierPerformance> {

    /**
     * 查询供应商绩效列表
     * @param params 查询参数
     * @return 供应商绩效列表
     */
    List<SupplierPerformance> selectSupplierPerformanceList(@Param("params") Map<String, Object> params);

    /**
     * 统计供应商绩效情况
     * @param params 统计参数
     * @return 统计数据
     */
    List<Map<String, Object>> statisticsSupplierPerformance(@Param("params") Map<String, Object> params);

    /**
     * 查询供应商绩效排名 TOP10
     * @param statsMonth 统计月份
     * @return 供应商绩效排名 TOP10
     */
    List<Map<String, Object>> selectTop10Suppliers(@Param("statsMonth") String statsMonth);

    /**
     * 分析供应商绩效趋势
     * @param supplierCode 供应商编码
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 供应商绩效趋势数据
     */
    List<Map<String, Object>> analyzeSupplierPerformanceTrend(
        @Param("supplierCode") String supplierCode,
        @Param("startDate") String startDate,
        @Param("endDate") String endDate);

    /**
     * 统计绩效等级分布
     * @param statsMonth 统计月份
     * @return 绩效等级分布
     */
    List<Map<String, Object>> analyzePerformanceLevelDistribution(@Param("statsMonth") String statsMonth);
}
