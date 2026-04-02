package com.base.modules.wms.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.report.entity.InventoryOptimizationStrategy;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 库存优化策略 Mapper 接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-12
 */
@Mapper
public interface InventoryOptimizationMapper extends BaseMapper<InventoryOptimizationStrategy> {

    /**
     * 查询库存优化策略列表
     * @param params 查询参数
     * @return 库存优化策略列表
     */
    List<Map<String, Object>> selectOptimizationStrategyList(@Param("params") Map<String, Object> params);

    /**
     * 计算经济订货批量 (EOQ)
     * @param annualDemand 年需求量
     * @param orderingCost 单次订货成本
     * @param holdingCost 单位持有成本
     * @return EOQ 值
     */
    BigDecimal calculateEOQ(
        @Param("annualDemand") BigDecimal annualDemand,
        @Param("orderingCost") BigDecimal orderingCost,
        @Param("holdingCost") BigDecimal holdingCost
    );

    /**
     * 计算安全库存
     * @param avgDailyDemand 平均日需求
     * @param leadTimeDays 提前期
     * @param serviceLevel 服务水平
     * @return 安全库存
     */
    BigDecimal calculateSafetyStock(
        @Param("avgDailyDemand") BigDecimal avgDailyDemand,
        @Param("leadTimeDays") Integer leadTimeDays,
        @Param("serviceLevel") BigDecimal serviceLevel
    );

    /**
     * 计算再订货点
     * @param avgDailyDemand 平均日需求
     * @param leadTimeDays 提前期
     * @param safetyStock 安全库存
     * @return 再订货点
     */
    BigDecimal calculateReorderPoint(
        @Param("avgDailyDemand") BigDecimal avgDailyDemand,
        @Param("leadTimeDays") Integer leadTimeDays,
        @Param("safetyStock") BigDecimal safetyStock
    );

    /**
     * 查询库存周转分析数据
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param materialCode 物料编码
     * @return 周转分析数据
     */
    List<Map<String, Object>> selectInventoryTurnoverAnalysis(
        @Param("startDate") String startDate,
        @Param("endDate") String endDate,
        @Param("materialCode") String materialCode
    );

    /**
     * 生成智能补货建议
     * @param params 补货参数
     * @return 补货建议列表
     */
    List<Map<String, Object>> generateReplenishmentRecommendation(@Param("params") Map<String, Object> params);

    /**
     * 查询库存预警数据
     * @param warningType 预警类型
     * @param warehouseCode 仓库编码
     * @return 预警数据
     */
    List<Map<String, Object>> selectInventoryWarning(
        @Param("warningType") String warningType,
        @Param("warehouseCode") String warehouseCode
    );
}
