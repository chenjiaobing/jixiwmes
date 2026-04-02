package com.base.modules.wms.report.controller;

import com.base.modules.wms.report.service.ISupplierRiskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 供应商风险评估 Controller
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-12
 */
@Slf4j
@RestController
@RequestMapping("/api/report/supplier-risk")
public class SupplierRiskController {

    @Autowired
    private ISupplierRiskService supplierRiskService;

    /**
     * 查询风险评估指标列表
     */
    @GetMapping("/indicator/list")
    public ResponseEntity<Map<String, Object>> queryIndicatorList(
            @RequestParam(required = false) String indicatorType,
            @RequestParam(defaultValue = "true") Boolean isActive) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("indicatorType", indicatorType);
            params.put("isActive", isActive);
            
            List<Map<String, Object>> data = supplierRiskService.queryRiskIndicatorList(params);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", data);
            result.put("total", data.size());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询风险评估指标列表失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 计算供应商综合风险评分 ⭐核心功能
     */
    @PostMapping("/calculate/{supplierCode}")
    public ResponseEntity<Map<String, Object>> calculateRiskScore(
            @PathVariable String supplierCode,
            @RequestBody Map<String, String> params) {
        
        try {
            String startDate = params.getOrDefault("startDate", LocalDate.now().minusMonths(1).toString());
            String endDate = params.getOrDefault("endDate", LocalDate.now().toString());
            
            Map<String, Object> result = supplierRiskService.calculateSupplierRiskScore(
                supplierCode, startDate, endDate);
            
            if ((Boolean) result.get("success")) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.badRequest().body(result);
            }
            
        } catch (Exception e) {
            log.error("计算供应商风险评分失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 生成风险预警 ⭐核心功能
     */
    @PostMapping("/warning/generate/{supplierCode}")
    public ResponseEntity<Map<String, Object>> generateWarning(
            @PathVariable String supplierCode) {
        
        try {
            List<Map<String, Object>> warnings = supplierRiskService.generateRiskWarning(supplierCode);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", warnings);
            result.put("total", warnings.size());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("生成风险预警失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 查询供应商风险概览
     */
    @GetMapping("/overview")
    public ResponseEntity<Map<String, Object>> queryRiskOverview(
            @RequestParam(required = false) String riskLevel,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("riskLevel", riskLevel);
            params.put("pageNum", pageNum);
            params.put("pageSize", pageSize);
            
            List<Map<String, Object>> data = supplierRiskService.querySupplierRiskOverview(params);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("data", data);
            result.put("total", data.size());
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询供应商风险概览失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 处理风险预警
     */
    @PostMapping("/warning/handle")
    public ResponseEntity<Map<String, Object>> handleWarning(
            @RequestBody Map<String, String> params) {
        
        try {
            String warningId = params.get("warningId");
            String status = params.get("status");
            String handler = params.get("handler");
            String handlePlan = params.get("handlePlan");
            
            boolean success = supplierRiskService.handleRiskWarning(
                warningId, status, handler, handlePlan);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", success);
            result.put("message", success ? "处理成功" : "处理失败");
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("处理风险预警失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }
}
