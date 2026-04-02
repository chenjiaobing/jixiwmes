package com.base.modules.mes.service;

import com.base.modules.mes.domain.ProductionTraceability;

import java.util.List;
import java.util.Map;

/**
 * 生产追溯服务接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface IProductionTraceabilityService {
    
    /**
     * 创建追溯记录
     */
    Map<String, Object> createTraceRecord(ProductionTraceability traceability);
    
    /**
     * 更新追溯记录
     */
    Map<String, Object> updateTraceRecord(Long traceId, ProductionTraceability traceData);
    
    /**
     * 获取追溯记录详情
     */
    ProductionTraceability getTraceDetail(Long traceId);
    
    /**
     * 按批次查询追溯记录
     */
    List<ProductionTraceability> getTraceByBatch(String batchCode);
    
    /**
     * 正向追溯（从原材料到成品）
     */
    List<ProductionTraceability> forwardTrace(String materialBatch);
    
    /**
     * 反向追溯（从成品到原材料）
     */
    List<ProductionTraceability> backwardTrace(String productCode);
    
    /**
     * 全流程追溯查询
     */
    Map<String, Object> fullProcessTrace(String traceCode);
    
    /**
     * 质量追溯分析
     */
    Map<String, Object> qualityTraceAnalysis(String startDate, String endDate, Long productId);
}
