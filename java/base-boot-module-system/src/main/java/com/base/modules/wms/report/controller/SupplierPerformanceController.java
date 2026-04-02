package com.base.modules.wms.report.controller;

import com.base.modules.wms.report.service.ISupplierPerformanceService;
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
 * 供应商绩效报表 Controller
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Slf4j
@RestController
@RequestMapping("/api/report/supplier-performance")
public class SupplierPerformanceController {

    @Autowired
    private ISupplierPerformanceService supplierPerformanceService;

    /**
     * 查询供应商绩效列表
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> querySupplierPerformanceList(
            @RequestParam(required = false) String supplierCode,
            @RequestParam(required = false) String performanceLevel,
            @RequestParam(required = false) String statsMonth,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        
        log.info("查询供应商绩效列表：supplierCode={}, performanceLevel={}, statsMonth={}", 
            supplierCode, performanceLevel, statsMonth);
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("supplierCode", supplierCode);
            params.put("performanceLevel", performanceLevel);
            params.put("statsMonth", statsMonth);
            params.put("pageNum", pageNum);
            params.put("pageSize", pageSize);
            
            List<Map<String, Object>> dataList = supplierPerformanceService.querySupplierPerformanceList(params);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", dataList);
            result.put("total", dataList.size());
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("查询供应商绩效列表失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 统计供应商绩效情况
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> statisticsSupplierPerformance(
            @RequestParam(required = false) String statsMonth) {
        
        log.info("统计供应商绩效情况：statsMonth={}", statsMonth);
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("statsMonth", statsMonth);
            
            Map<String, Object> result = supplierPerformanceService.statisticsSupplierPerformance(params);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("统计供应商绩效情况失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 查询供应商绩效排名 TOP10
     */
    @GetMapping("/top10")
    public ResponseEntity<Map<String, Object>> queryTop10Suppliers(
            @RequestParam(required = false) String statsMonth) {
        
        log.info("查询供应商绩效排名 TOP10: statsMonth={}", statsMonth);
        
        try {
            List<Map<String, Object>> dataList = supplierPerformanceService.queryTop10Suppliers(statsMonth);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", dataList);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("查询供应商绩效排名 TOP10 失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 分析供应商绩效趋势
     */
    @GetMapping("/trend")
    public ResponseEntity<Map<String, Object>> analyzeSupplierPerformanceTrend(
            @RequestParam String supplierCode,
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        log.info("分析供应商绩效趋势：supplierCode={}, startDate={}, endDate={}", supplierCode, startDate, endDate);
        
        try {
            List<Map<String, Object>> trendData = supplierPerformanceService.analyzeSupplierPerformanceTrend(
                supplierCode, startDate, endDate);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", trendData);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("分析供应商绩效趋势失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 统计绩效等级分布
     */
    @GetMapping("/level-distribution")
    public ResponseEntity<Map<String, Object>> analyzePerformanceLevelDistribution(
            @RequestParam(required = false) String statsMonth) {
        
        log.info("统计绩效等级分布：statsMonth={}", statsMonth);
        
        try {
            List<Map<String, Object>> levelData = supplierPerformanceService.analyzePerformanceLevelDistribution(statsMonth);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", levelData);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("统计绩效等级分布失败", e);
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
        log.info("导出供应商绩效 Excel: params={}", params);
        
        try {
            String filePath = supplierPerformanceService.exportToExcel(params);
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
