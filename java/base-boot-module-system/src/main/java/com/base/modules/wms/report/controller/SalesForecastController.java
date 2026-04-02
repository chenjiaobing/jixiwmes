package com.base.modules.wms.report.controller;

import com.base.modules.wms.report.service.ISalesForecastService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 销售预测 Controller
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Slf4j
@RestController
@RequestMapping("/api/report/sales-forecast")
public class SalesForecastController {

    @Autowired
    private ISalesForecastService salesForecastService;

    /**
     * 查询销售预测列表
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> querySalesForecastList(
            @RequestParam(required = false) String customerCode,
            @RequestParam(required = false) String materialCode,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("customerCode", customerCode);
            params.put("materialCode", materialCode);
            params.put("startDate", startDate);
            params.put("endDate", endDate);
            params.put("pageNum", pageNum);
            params.put("pageSize", pageSize);
            
            List<Map<String, Object>> data = salesForecastService.querySalesForecastList(params);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", data);
            result.put("total", data.size()); // TODO: 实际应该查询总数
            result.put("success", true);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询销售预测列表失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 统计销售预测情况
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> statisticsSalesForecast(
            @RequestParam(required = false) String customerCode,
            @RequestParam(required = false) String materialCode,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("customerCode", customerCode);
            params.put("materialCode", materialCode);
            params.put("startDate", startDate);
            params.put("endDate", endDate);
            
            Map<String, Object> result = salesForecastService.statisticsSalesForecast(params);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("统计销售预测情况失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 生成销售预测 (AI 算法)
     */
    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generateSalesForecast(
            @RequestBody Map<String, Object> params) {
        
        try {
            String customerCode = (String) params.get("customerCode");
            String materialCode = (String) params.get("materialCode");
            String forecastType = (String) params.getOrDefault("forecastType", "DAILY");
            Integer horizon = (Integer) params.getOrDefault("horizon", 7);
            
            Map<String, Object> result = salesForecastService.generateSalesForecast(
                customerCode, materialCode, forecastType, horizon);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("生成销售预测失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 分析销售预测趋势
     */
    @GetMapping("/trend")
    public ResponseEntity<List<Map<String, Object>>> analyzeSalesForecastTrend(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        try {
            List<Map<String, Object>> data = salesForecastService.analyzeSalesForecastTrend(
                startDate, endDate);
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            log.error("分析销售预测趋势失败", e);
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 查询算法配置
     */
    @GetMapping("/algorithms")
    public ResponseEntity<Map<String, Object>> queryAlgorithmConfig() {
        try {
            List<Map<String, Object>> data = salesForecastService.queryAlgorithmConfig();
            Map<String, Object> result = new HashMap<>();
            result.put("data", data);
            result.put("success", true);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询算法配置失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 查询预测准确率评估
     */
    @GetMapping("/accuracy-evaluation")
    public ResponseEntity<Map<String, Object>> queryAccuracyEvaluation(
            @RequestParam String evaluationDate) {
        
        try {
            List<Map<String, Object>> data = salesForecastService.queryAccuracyEvaluation(
                evaluationDate);
            Map<String, Object> result = new HashMap<>();
            result.put("data", data);
            result.put("success", true);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询预测准确率评估失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(500).body(result);
        }
    }
}
