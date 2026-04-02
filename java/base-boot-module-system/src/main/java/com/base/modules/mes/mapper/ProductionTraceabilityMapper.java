package com.base.modules.mes.mapper;

import com.base.modules.mes.domain.ProductionTraceability;

import java.util.List;
import java.util.Map;

/**
 * 生产追溯 Mapper 接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface ProductionTraceabilityMapper {
    
    /**
     * 查询追溯记录
     */
    ProductionTraceability selectProductionTraceabilityById(Long traceId);
    
    /**
     * 查询追溯记录列表
     */
    List<ProductionTraceability> selectProductionTraceabilityList(Map<String, Object> params);
    
    /**
     * 插入追溯记录
     */
    int insertProductionTraceability(ProductionTraceability productionTraceability);
    
    /**
     * 更新追溯记录
     */
    int updateProductionTraceability(ProductionTraceability productionTraceability);
    
    /**
     * 删除追溯记录
     */
    int deleteProductionTraceabilityById(Long traceId);
    
    /**
     * 正向追溯查询（从原材料到成品）
     */
    List<ProductionTraceability> forwardTrace(String materialBatch);
    
    /**
     * 反向追溯查询（从成品到原材料）
     */
    List<ProductionTraceability> backwardTrace(String productCode);
}
