package com.base.modules.wms.report.service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 供应商风险评估服务接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-12
 */
public interface ISupplierRiskService {

    /**
     * 查询风险评估指标列表
     * @param params 查询参数
     * @return 指标列表
     */
    List<Map<String, Object>> queryRiskIndicatorList(Map<String, Object> params);

    /**
     * 计算供应商综合风险评分 ⭐核心功能
     * @param supplierCode 供应商编码
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 风险评估结果
     */
    Map<String, Object> calculateSupplierRiskScore(
        String supplierCode, 
        String startDate, 
        String endDate
    );

    /**
     * 生成风险预警 ⭐核心功能
     * @param supplierCode 供应商编码
     * @return 预警列表
     */
    List<Map<String, Object>> generateRiskWarning(String supplierCode);

    /**
     * 查询供应商风险概览
     * @param params 查询参数
     * @return 风险概览数据
     */
    List<Map<String, Object>> querySupplierRiskOverview(Map<String, Object> params);

    /**
     * 处理风险预警
     * @param warningId 预警 ID
     * @param status 处理状态
     * @param handler 处理人
     * @param handlePlan 处理方案
     * @return 是否成功
     */
    boolean handleRiskWarning(
        String warningId, 
        String status, 
        String handler, 
        String handlePlan
    );
}
