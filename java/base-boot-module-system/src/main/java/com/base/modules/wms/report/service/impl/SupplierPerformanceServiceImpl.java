package com.base.modules.wms.report.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.report.entity.SupplierPerformance;
import com.base.modules.wms.report.mapper.SupplierPerformanceMapper;
import com.base.modules.wms.report.service.ISupplierPerformanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.*;

/**
 * <p>
 * 供应商绩效服务实现类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Slf4j
@Service
public class SupplierPerformanceServiceImpl implements ISupplierPerformanceService {

    @Autowired
    private SupplierPerformanceMapper supplierPerformanceMapper;

    /**
     * 导出文件目录
     */
    private static final String EXPORT_DIR = System.getProperty("java.io.tmpdir") + "/report_export/";

    static {
        File dir = new File(EXPORT_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    @Override
    public List<Map<String, Object>> querySupplierPerformanceList(Map<String, Object> params) {
        log.info("查询供应商绩效列表：params={}", params);
        
        try {
            List<SupplierPerformance> dataList = supplierPerformanceMapper.selectSupplierPerformanceList(params);
            
            // 转换为 Map 列表
            List<Map<String, Object>> result = new ArrayList<>();
            for (SupplierPerformance item : dataList) {
                Map<String, Object> map = convertToMap(item);
                result.add(map);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("查询供应商绩效列表失败", e);
            throw new RuntimeException("查询失败：" + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> statisticsSupplierPerformance(Map<String, Object> params) {
        log.info("统计供应商绩效情况：params={}", params);
        
        try {
            List<Map<String, Object>> statsData = supplierPerformanceMapper.statisticsSupplierPerformance(params);
            
            Map<String, Object> result = new HashMap<>();
            result.put("statistics", statsData);
            result.put("totalSuppliers", calculateTotal(statsData, "total_suppliers"));
            result.put("gradeACount", calculateTotal(statsData, "grade_a_count"));
            result.put("gradeBCount", calculateTotal(statsData, "grade_b_count"));
            result.put("gradeCCount", calculateTotal(statsData, "grade_c_count"));
            result.put("gradeDCount", calculateTotal(statsData, "grade_d_count"));
            result.put("avgDeliveryScore", calculateAverage(statsData, "avg_delivery_score"));
            result.put("avgQualityScore", calculateAverage(statsData, "avg_quality_score"));
            result.put("avgServiceScore", calculateAverage(statsData, "avg_service_score"));
            result.put("avgTotalScore", calculateAverage(statsData, "avg_total_score"));
            
            return result;
            
        } catch (Exception e) {
            log.error("统计供应商绩效情况失败", e);
            throw new RuntimeException("统计失败：" + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> queryTop10Suppliers(String statsMonth) {
        log.info("查询供应商绩效排名 TOP10: statsMonth={}", statsMonth);
        
        try {
            return supplierPerformanceMapper.selectTop10Suppliers(statsMonth);
            
        } catch (Exception e) {
            log.error("查询供应商绩效排名 TOP10 失败", e);
            throw new RuntimeException("查询失败：" + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> analyzeSupplierPerformanceTrend(String supplierCode, String startDate, String endDate) {
        log.info("分析供应商绩效趋势：supplierCode={}, startDate={}, endDate={}", supplierCode, startDate, endDate);
        
        try {
            return supplierPerformanceMapper.analyzeSupplierPerformanceTrend(supplierCode, startDate, endDate);
            
        } catch (Exception e) {
            log.error("分析供应商绩效趋势失败", e);
            throw new RuntimeException("分析失败：" + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> analyzePerformanceLevelDistribution(String statsMonth) {
        log.info("统计绩效等级分布：statsMonth={}", statsMonth);
        
        try {
            return supplierPerformanceMapper.analyzePerformanceLevelDistribution(statsMonth);
            
        } catch (Exception e) {
            log.error("统计绩效等级分布失败", e);
            throw new RuntimeException("统计失败：" + e.getMessage(), e);
        }
    }

    @Override
    public String exportToExcel(Map<String, Object> params) {
        log.info("导出供应商绩效数据为 Excel: params={}", params);
        
        try {
            String fileName = "供应商绩效报表_" + System.currentTimeMillis() + ".xlsx";
            String filePath = EXPORT_DIR + fileName;
            
            // 查询数据
            List<SupplierPerformance> dataList = supplierPerformanceMapper.selectSupplierPerformanceList(params);
            
            // 使用 EasyExcel 导出
            EasyExcel.write(filePath, SupplierPerformance.class)
                .sheet("供应商绩效表")
                .doWrite(dataList);
            
            log.info("Excel 导出成功：{}", filePath);
            return filePath;
            
        } catch (Exception e) {
            log.error("Excel 导出失败", e);
            throw new RuntimeException("导出失败：" + e.getMessage(), e);
        }
    }

    /**
     * 转换为 Map
     */
    private Map<String, Object> convertToMap(SupplierPerformance item) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", item.getId());
        map.put("supplierCode", item.getSupplierCode());
        map.put("supplierName", item.getSupplierName());
        map.put("deliveryScore", item.getDeliveryScore());
        map.put("qualityScore", item.getQualityScore());
        map.put("serviceScore", item.getServiceScore());
        map.put("totalScore", item.getTotalScore());
        map.put("performanceLevel", item.getPerformanceLevel());
        map.put("totalOrders", item.getTotalOrders());
        map.put("onTimeOrders", item.getOnTimeOrders());
        map.put("qualityPassBatches", item.getQualityPassBatches());
        map.put("totalBatches", item.getTotalBatches());
        map.put("complaintCount", item.getComplaintCount());
        map.put("statsMonth", item.getStatsMonth());
        map.put("ranking", item.getRanking());
        return map;
    }

    /**
     * 计算总计
     */
    private Integer calculateTotal(List<Map<String, Object>> dataList, String field) {
        int total = 0;
        for (Map<String, Object> item : dataList) {
            Object value = item.get(field);
            if (value instanceof Number) {
                total += ((Number) value).intValue();
            }
        }
        return total;
    }

    /**
     * 计算平均值
     */
    private Double calculateAverage(List<Map<String, Object>> dataList, String field) {
        double sum = 0;
        int count = 0;
        for (Map<String, Object> item : dataList) {
            Object value = item.get(field);
            if (value instanceof Number) {
                sum += ((Number) value).doubleValue();
                count++;
            }
        }
        return count > 0 ? sum / count : 0.0;
    }
}
