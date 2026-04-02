package com.base.modules.wms.report.controller;

import com.base.modules.wms.report.service.ISalesPlanExecutionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 销售计划执行报表 Controller
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Slf4j
@RestController
@RequestMapping("/api/report/sales-plan")
public class SalesPlanExecutionController {

    @Autowired
    private ISalesPlanExecutionService salesPlanExecutionService;

    /**
     * 查询销售计划执行列表
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> querySalesPlanList(
            @RequestParam(required = false) String customerCode,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        
        log.info("查询销售计划执行列表：customerCode={}, startDate={}, endDate={}", 
            customerCode, startDate, endDate);
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("customerCode", customerCode);
            params.put("startDate", startDate);
            params.put("endDate", endDate);
            params.put("pageNum", pageNum);
            params.put("pageSize", pageSize);
            
            List<Map<String, Object>> dataList = salesPlanExecutionService.querySalesPlanList(params);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", dataList);
            result.put("total", dataList.size());
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("查询销售计划执行列表失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 统计销售计划执行情况
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> statisticsSalesPlan(
            @RequestParam(required = false) String statsMonth,
            @RequestParam(required = false) String customerCode) {
        
        log.info("统计销售计划执行情况：statsMonth={}, customerCode={}", statsMonth, customerCode);
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("statsMonth", statsMonth);
            params.put("customerCode", customerCode);
            
            Map<String, Object> result = salesPlanExecutionService.statisticsSalesPlan(params);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("统计销售计划执行情况失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 查询月度汇总数据
     */
    @GetMapping("/monthly-stats")
    public ResponseEntity<Map<String, Object>> queryMonthlyStats(
            @RequestParam String statsMonth,
            @RequestParam(required = false) String customerCode) {
        
        log.info("查询月度汇总数据：statsMonth={}, customerCode={}", statsMonth, customerCode);
        
        try {
            List<Map<String, Object>> dataList = salesPlanExecutionService.queryMonthlyStats(statsMonth, customerCode);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", dataList);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("查询月度汇总数据失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 分析执行率趋势
     */
    @GetMapping("/trend")
    public ResponseEntity<Map<String, Object>> analyzeExecutionTrend(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        log.info("分析执行率趋势：startDate={}, endDate={}", startDate, endDate);
        
        try {
            List<Map<String, Object>> trendData = salesPlanExecutionService.analyzeExecutionTrend(startDate, endDate);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", trendData);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("分析执行率趋势失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 统计延迟原因分布
     */
    @GetMapping("/delay-reasons")
    public ResponseEntity<Map<String, Object>> analyzeDelayReasons(
            @RequestParam(required = false) String statsMonth) {
        
        log.info("统计延迟原因分布：statsMonth={}", statsMonth);
        
        try {
            List<Map<String, Object>> reasonData = salesPlanExecutionService.analyzeDelayReasons(statsMonth);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", reasonData);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("统计延迟原因分布失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 导出 Excel
     */
    @PostMapping("/export")
    public ResponseEntity<?> exportToExcel(@RequestBody Map<String, Object> params) {
        log.info("导出销售计划执行 Excel: params={}", params);
        
        try {
            String filePath = salesPlanExecutionService.exportToExcel(params);
            File file = new File(filePath);
            
            if (!file.exists()) {
                throw new RuntimeException("文件不存在：" + filePath);
            }
            
            byte[] data = new byte[(int) file.length()];
            try (FileInputStream fis = new FileInputStream(file)) {
                fis.read(data);
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", 
                new String(file.getName().getBytes(StandardCharsets.UTF_8), StandardCharsets.ISO_8859_1));
            
            return ResponseEntity.ok()
                .headers(headers)
                .body(data);
            
        } catch (IOException e) {
            log.error("导出 Excel 失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            log.error("导出 Excel 失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "导出失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
}
