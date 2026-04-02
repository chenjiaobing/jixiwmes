package com.base.modules.wms.report.service.impl;

import com.base.modules.wms.report.mapper.InventoryOptimizationMapper;
import com.base.modules.wms.report.service.IInventoryOptimizationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * <p>
 * 库存优化服务实现类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-12
 */
@Slf4j
@Service
public class InventoryOptimizationServiceImpl implements IInventoryOptimizationService {

    @Autowired
    private InventoryOptimizationMapper inventoryOptimizationMapper;

    /**
     * Z-score 值表 (服务水平对应的标准差倍数)
     */
    private static final Map<String, BigDecimal> Z_SCORES = new HashMap<>();
    
    static {
        Z_SCORES.put("99", new BigDecimal("2.33"));
        Z_SCORES.put("95", new BigDecimal("1.65"));
        Z_SCORES.put("90", new BigDecimal("1.28"));
        Z_SCORES.put("85", new BigDecimal("1.04"));
        Z_SCORES.put("80", new BigDecimal("0.84"));
    }

    @Override
    public List<Map<String, Object>> queryOptimizationStrategyList(Map<String, Object> params) {
        log.info("查询库存优化策略列表：params={}", params);
        try {
            return inventoryOptimizationMapper.selectOptimizationStrategyList(params);
        } catch (Exception e) {
            log.error("查询库存优化策略列表失败", e);
            throw new RuntimeException("查询失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> calculateEOQ(String annualDemand, String orderingCost, String holdingCost) {
        log.info("计算经济订货批量：annualDemand={}, orderingCost={}, holdingCost={}", 
                annualDemand, orderingCost, holdingCost);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            BigDecimal demand = new BigDecimal(annualDemand != null ? annualDemand : "0");
            BigDecimal cost = new BigDecimal(orderingCost != null ? orderingCost : "0");
            BigDecimal holding = new BigDecimal(holdingCost != null ? holdingCost : "0");
            
            // EOQ = √(2DS/H)
            if (holding.compareTo(BigDecimal.ZERO) <= 0) {
                result.put("success", false);
                result.put("message", "持有成本必须大于 0");
                return result;
            }
            
            BigDecimal numerator = demand.multiply(cost).multiply(new BigDecimal("2"));
            // JDK 8 不支持 BigDecimal.sqrt(),使用 Math.sqrt() 替代
            double eoqDouble = Math.sqrt(numerator.divide(holding, 10, RoundingMode.HALF_UP).doubleValue());
            BigDecimal eoq = new BigDecimal(eoqDouble);
            
            // 计算相关指标
            BigDecimal annualOrders = demand.divide(eoq, 2, RoundingMode.HALF_UP);
            BigDecimal orderCycle = new BigDecimal("365").divide(annualOrders, 2, RoundingMode.HALF_UP);
            BigDecimal totalCost = eoq.divide(new BigDecimal("2"), 2, RoundingMode.HALF_UP)
                                     .multiply(holding)
                                     .add(annualOrders.multiply(cost));
            
            result.put("success", true);
            result.put("eoq", eoq.setScale(2, RoundingMode.HALF_UP));
            result.put("annualOrders", annualOrders);
            result.put("orderCycle", orderCycle);
            result.put("totalCost", totalCost.setScale(2, RoundingMode.HALF_UP));
            result.put("message", "EOQ 计算成功");
            
            log.info("EOQ 计算完成：EOQ={}, 年订单数={}, 订货周期={}天", 
                    eoq, annualOrders, orderCycle);
            
        } catch (Exception e) {
            log.error("EOQ 计算失败", e);
            result.put("success", false);
            result.put("message", "计算失败：" + e.getMessage());
        }
        
        return result;
    }

    @Override
    public Map<String, Object> calculateSafetyStock(String avgDailyDemand, Integer leadTimeDays, String serviceLevel) {
        log.info("计算安全库存：avgDailyDemand={}, leadTimeDays={}, serviceLevel={}", 
                avgDailyDemand, leadTimeDays, serviceLevel);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            BigDecimal dailyDemand = new BigDecimal(avgDailyDemand != null ? avgDailyDemand : "0");
            int days = leadTimeDays != null ? leadTimeDays : 0;
            
            // 获取 Z-score
            BigDecimal zScore = Z_SCORES.getOrDefault(serviceLevel != null ? serviceLevel : "95", new BigDecimal("1.65"));
            
            // 假设日需求标准差为平均需求的 20%
            BigDecimal stdDev = dailyDemand.multiply(new BigDecimal("0.2"));
            
            // Safety Stock = Z × σ_d × √L
            BigDecimal safetyStock = zScore.multiply(stdDev)
                                          .multiply(new BigDecimal(Math.sqrt(days)));
            
            // 计算再订货点 ROP = d × L + SS
            BigDecimal reorderPoint = dailyDemand.multiply(new BigDecimal(days)).add(safetyStock);
            
            // 计算最大库存 (ROP + EOQ，假设 EOQ 为 30 天用量)
            BigDecimal maxStock = reorderPoint.add(dailyDemand.multiply(new BigDecimal("30")));
            
            result.put("success", true);
            result.put("safetyStock", safetyStock.setScale(2, RoundingMode.HALF_UP));
            result.put("reorderPoint", reorderPoint.setScale(2, RoundingMode.HALF_UP));
            result.put("maxStock", maxStock.setScale(2, RoundingMode.HALF_UP));
            result.put("zScore", zScore);
            result.put("serviceLevel", serviceLevel + "%");
            result.put("message", "安全库存计算成功");
            
            log.info("安全库存计算完成：SS={}, ROP={}, MaxStock={}", 
                    safetyStock, reorderPoint, maxStock);
            
        } catch (Exception e) {
            log.error("安全库存计算失败", e);
            result.put("success", false);
            result.put("message", "计算失败：" + e.getMessage());
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> generateReplenishmentRecommendation(String materialCode, String warehouseCode) {
        log.info("生成智能补货建议：materialCode={}, warehouseCode={}", materialCode, warehouseCode);
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("materialCode", materialCode);
            params.put("warehouseCode", warehouseCode);
            
            List<Map<String, Object>> recommendations = inventoryOptimizationMapper.generateReplenishmentRecommendation(params);
            
            log.info("生成补货建议 {} 条", recommendations.size());
            
            return recommendations;
            
        } catch (Exception e) {
            log.error("生成补货建议失败", e);
            throw new RuntimeException("生成失败：" + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> queryInventoryTurnoverAnalysis(String startDate, String endDate, String materialCode) {
        log.info("查询库存周转分析：startDate={}, endDate={}, materialCode={}", 
                startDate, endDate, materialCode);
        
        try {
            return inventoryOptimizationMapper.selectInventoryTurnoverAnalysis(startDate, endDate, materialCode);
        } catch (Exception e) {
            log.error("查询库存周转分析失败", e);
            throw new RuntimeException("查询失败：" + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> queryInventoryWarning(String warningType, String warehouseCode) {
        log.info("查询库存预警：warningType={}, warehouseCode={}", warningType, warehouseCode);
        
        try {
            return inventoryOptimizationMapper.selectInventoryWarning(warningType, warehouseCode);
        } catch (Exception e) {
            log.error("查询库存预警失败", e);
            throw new RuntimeException("查询失败：" + e.getMessage());
        }
    }
}
