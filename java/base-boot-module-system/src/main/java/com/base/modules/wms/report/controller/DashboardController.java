package com.base.modules.wms.report.controller;

import com.base.modules.wms.report.service.IDashboardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 数据可视化大屏 Controller
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Slf4j
@RestController
@RequestMapping("/api/report/dashboard")
public class DashboardController {

    @Autowired
    private IDashboardService dashboardService;

    /**
     * 查询核心指标
     */
    @GetMapping("/core-metrics")
    public ResponseEntity<Map<String, Object>> queryCoreMetrics() {
        try {
            List<Map<String, Object>> data = dashboardService.queryCoreMetrics();
            Map<String, Object> result = new HashMap<>();
            result.put("data", data);
            result.put("success", true);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询核心指标失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.unprocessableEntity().body(result);
        }
    }

    /**
     * 查询供应商地域分布
     */
    @GetMapping("/supplier-region")
    public ResponseEntity<Map<String, Object>> querySupplierRegion() {
        try {
            List<Map<String, Object>> data = dashboardService.querySupplierRegion();
            Map<String, Object> result = new HashMap<>();
            result.put("data", data);
            result.put("success", true);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询供应商地域分布失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.unprocessableEntity().body(result);
        }
    }

    /**
     * 查询绩效排名
     */
    @GetMapping("/performance-ranking")
    public ResponseEntity<Map<String, Object>> queryPerformanceRanking() {
        try {
            List<Map<String, Object>> data = dashboardService.queryPerformanceRanking();
            Map<String, Object> result = new HashMap<>();
            result.put("data", data);
            result.put("success", true);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询绩效排名失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.unprocessableEntity().body(result);
        }
    }

    /**
     * 查询月度趋势
     */
    @GetMapping("/monthly-trend")
    public ResponseEntity<Map<String, Object>> queryMonthlyTrend() {
        try {
            List<Map<String, Object>> data = dashboardService.queryMonthlyTrend();
            Map<String, Object> result = new HashMap<>();
            result.put("data", data);
            result.put("success", true);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询月度趋势失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.unprocessableEntity().body(result);
        }
    }

    /**
     * 查询实时动态
     */
    @GetMapping("/real-time-activities")
    public ResponseEntity<Map<String, Object>> queryRealTimeActivities(
            @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Map<String, Object>> data = dashboardService.queryRealTimeActivities(limit);
            Map<String, Object> result = new HashMap<>();
            result.put("data", data);
            result.put("success", true);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("查询实时动态失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.unprocessableEntity().body(result);
        }
    }
}
