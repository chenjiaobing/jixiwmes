package com.base.modules.wms.report.mapper;

import com.base.modules.wms.report.entity.SupplierRiskAssessment;
import com.base.modules.wms.report.entity.SupplierRiskIndicator;
import com.base.modules.wms.report.entity.SupplierRiskWarning;
import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 供应商风险评估 Mapper 接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-12
 */
@Mapper
public interface SupplierRiskMapper extends BaseMapper<SupplierRiskAssessment> {

    /**
     * 查询风险评估指标列表
     * @param params 查询参数
     * @return 指标列表
     */
    List<Map<String, Object>> selectRiskIndicatorList(@Param("params") Map<String, Object> params);

    /**
     * 计算供应商综合风险评分
     * @param supplierCode 供应商编码
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 风险评估结果
     */
    Map<String, Object> calculateRiskScore(
        @Param("supplierCode") String supplierCode,
        @Param("startDate") String startDate,
        @Param("endDate") String endDate
    );

    /**
     * 生成风险预警
     * @param params 预警参数
     * @return 预警列表
     */
    List<Map<String, Object>> generateRiskWarning(@Param("params") Map<String, Object> params);

    /**
     * 查询供应商风险概览
     * @param params 查询参数
     * @return 风险概览数据
     */
    List<Map<String, Object>> selectSupplierRiskOverview(@Param("params") Map<String, Object> params);

    /**
     * 查询绩效历史数据
     * @param supplierCode 供应商编码
     * @param periodType 周期类型
     * @return 绩效数据列表
     */
    List<Map<String, Object>> selectPerformanceHistory(
        @Param("supplierCode") String supplierCode,
        @Param("periodType") String periodType
    );

    /**
     * 更新预警状态
     * @param warningId 预警 ID
     * @param status 新状态
     * @param handler 处理人
     * @param handlePlan 处理方案
     * @return 影响行数
     */
    int updateWarningStatus(
        @Param("warningId") String warningId,
        @Param("status") String status,
        @Param("handler") String handler,
        @Param("handlePlan") String handlePlan
    );
}
