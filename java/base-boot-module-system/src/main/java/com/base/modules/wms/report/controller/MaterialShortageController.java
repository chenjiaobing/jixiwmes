package com.base.modules.wms.report.controller;

import com.base.modules.wms.report.service.IMaterialShortageService;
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
 * 缺料统计分析报表 Controller
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Slf4j
@RestController
@RequestMapping("/api/report/material-shortage")
public class MaterialShortageController {

    @Autowired
    private IMaterialShortageService materialShortageService;

    /**
     * 查询缺料统计列表
     */
    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> queryMaterialShortageList(
            @RequestParam(required = false) String warehouseCode,
            @RequestParam(required = false) String shortageLevel,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        
        log.info("查询缺料统计列表：warehouseCode={}, shortageLevel={}, startDate={}, endDate={}", 
            warehouseCode, shortageLevel, startDate, endDate);
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("warehouseCode", warehouseCode);
            params.put("shortageLevel", shortageLevel);
            params.put("startDate", startDate);
            params.put("endDate", endDate);
            params.put("pageNum", pageNum);
            params.put("pageSize", pageSize);
            
            List<Map<String, Object>> dataList = materialShortageService.queryMaterialShortageList(params);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", dataList);
            result.put("total", dataList.size());
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("查询缺料统计列表失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 统计缺料情况
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> statisticsMaterialShortage(
            @RequestParam(required = false) String statsDate,
            @RequestParam(required = false) String warehouseCode) {
        
        log.info("统计缺料情况：statsDate={}, warehouseCode={}", statsDate, warehouseCode);
        
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("statsDate", statsDate);
            params.put("warehouseCode", warehouseCode);
            
            Map<String, Object> result = materialShortageService.statisticsMaterialShortage(params);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("统计缺料情况失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 查询仓库缺料汇总
     */
    @GetMapping("/warehouse-summary")
    public ResponseEntity<Map<String, Object>> queryWarehouseShortageSummary(
            @RequestParam(required = false) String statsDate,
            @RequestParam(required = false) String warehouseCode) {
        
        log.info("查询仓库缺料汇总：statsDate={}, warehouseCode={}", statsDate, warehouseCode);
        
        try {
            List<Map<String, Object>> dataList = materialShortageService.queryWarehouseShortageSummary(statsDate, warehouseCode);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", dataList);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("查询仓库缺料汇总失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 分析缺料趋势
     */
    @GetMapping("/trend")
    public ResponseEntity<Map<String, Object>> analyzeShortageTrend(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        log.info("分析缺料趋势：startDate={}, endDate={}", startDate, endDate);
        
        try {
            List<Map<String, Object>> trendData = materialShortageService.analyzeShortageTrend(startDate, endDate);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", trendData);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("分析缺料趋势失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    /**
     * 统计缺料等级分布
     */
    @GetMapping("/level-distribution")
    public ResponseEntity<Map<String, Object>> analyzeShortageLevelDistribution(
            @RequestParam(required = false) String statsDate) {
        
        log.info("统计缺料等级分布：statsDate={}", statsDate);
        
        try {
            List<Map<String, Object>> levelData = materialShortageService.analyzeShortageLevelDistribution(statsDate);
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", levelData);
            result.put("success", true);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            log.error("统计缺料等级分布失败", e);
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
        log.info("导出缺料数据 Excel: params={}", params);
        
        try {
            String filePath = materialShortageService.exportToExcel(params);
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
