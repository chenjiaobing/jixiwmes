package com.base.modules.wms.report.controller;

import com.base.modules.wms.report.service.IInventoryOptimizationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 库存优化 Controller
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-12
 */
@Slf4j
@RestController
@RequestMapping("/api/report/inventory-optimization")
public class InventoryOptimizationController {

    @Autowired
    private IInventoryOptimizationService inventoryOptimizationService;

    /**
     * 查询库存优化策略列表
     */
    @GetMapping("/strategy/list")
    public ResponseEntity<Map<String, Object>> queryStrategyList(
            @RequestParam(required = false) String strategyType,
            @RequestParam(required = false) String materialCode,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("strategyType", strategyType);
            params.put("materialCode", materialCode);
            params.put("pageNum", pageNum);
            params.put("pageSize", pageSize);
            
            List<Map<String, Object>> data = inventoryOptimizationService.queryOptimizationStrategyList(params);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", data);
            result.put("total", data.size());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询库存优化策略列表失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 计算经济订货批量 (EOQ) ⭐核心功能
     */
    @PostMapping("/calculate/eoq")
    public ResponseEntity<Map<String, Object>> calculateEOQ(
            @RequestBody Map<String, String> params) {
        
        try {
            String annualDemand = params.get("annualDemand");
            String orderingCost = params.get("orderingCost");
            String holdingCost = params.get("holdingCost");
            
            Map<String, Object> result = inventoryOptimizationService.calculateEOQ(
                annualDemand, orderingCost, holdingCost);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("计算 EOQ 失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 计算安全库存和再订货点 ⭐核心功能
     */
    @PostMapping("/calculate/safety-stock")
    public ResponseEntity<Map<String, Object>> calculateSafetyStock(
            @RequestBody Map<String, Object> params) {
        
        try {
            String avgDailyDemand = (String) params.get("avgDailyDemand");
            Integer leadTimeDays = (Integer) params.get("leadTimeDays");
            String serviceLevel = (String) params.get("serviceLevel");
            
            Map<String, Object> result = inventoryOptimizationService.calculateSafetyStock(
                avgDailyDemand, leadTimeDays, serviceLevel);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("计算安全库存失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 生成智能补货建议 ⭐核心功能
     */
    @PostMapping("/replenishment/generate")
    public ResponseEntity<Map<String, Object>> generateReplenishment(
            @RequestBody Map<String, String> params) {
        
        try {
            String materialCode = params.get("materialCode");
            String warehouseCode = params.get("warehouseCode");
            
            List<Map<String, Object>> recommendations = 
                inventoryOptimizationService.generateReplenishmentRecommendation(
                    materialCode, warehouseCode);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", recommendations);
            result.put("total", recommendations.size());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("生成补货建议失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 查询库存周转分析
     */
    @GetMapping("/turnover/analysis")
    public ResponseEntity<Map<String, Object>> queryTurnoverAnalysis(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam(required = false) String materialCode) {
        
        try {
            List<Map<String, Object>> data = inventoryOptimizationService
                .queryInventoryTurnoverAnalysis(startDate, endDate, materialCode);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", data);
            result.put("total", data.size());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询库存周转分析失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 查询库存预警
     */
    @GetMapping("/warning/list")
    public ResponseEntity<Map<String, Object>> queryInventoryWarning(
            @RequestParam(required = false) String warningType,
            @RequestParam(required = false) String warehouseCode) {
        
        try {
            List<Map<String, Object>> data = inventoryOptimizationService
                .queryInventoryWarning(warningType, warehouseCode);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", data);
            result.put("total", data.size());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询库存预警失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }
}
