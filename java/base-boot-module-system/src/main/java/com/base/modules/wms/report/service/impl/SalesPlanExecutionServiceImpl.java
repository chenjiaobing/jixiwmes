package com.base.modules.wms.report.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.report.entity.SalesPlanExecution;
import com.base.modules.wms.report.mapper.SalesPlanExecutionMapper;
import com.base.modules.wms.report.service.ISalesPlanExecutionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.*;

/**
 * <p>
 * 销售计划执行服务实现类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Slf4j
@Service
public class SalesPlanExecutionServiceImpl implements ISalesPlanExecutionService {

    @Autowired
    private SalesPlanExecutionMapper salesPlanExecutionMapper;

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
    public List<Map<String, Object>> querySalesPlanList(Map<String, Object> params) {
        log.info("查询销售计划执行列表：params={}", params);
        
        try {
            List<SalesPlanExecution> dataList = salesPlanExecutionMapper.selectSalesPlanList(params);
            
            // 转换为 Map 列表
            List<Map<String, Object>> result = new ArrayList<>();
            for (SalesPlanExecution item : dataList) {
                Map<String, Object> map = convertToMap(item);
                result.add(map);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("查询销售计划执行列表失败", e);
            throw new RuntimeException("查询失败：" + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> statisticsSalesPlan(Map<String, Object> params) {
        log.info("统计销售计划执行情况：params={}", params);
        
        try {
            List<Map<String, Object>> statsData = salesPlanExecutionMapper.statisticsSalesPlan(params);
            
            Map<String, Object> result = new HashMap<>();
            result.put("statistics", statsData);
            result.put("totalPlans", calculateTotal(statsData, "total_plans"));
            result.put("completedPlans", calculateTotal(statsData, "completed_plans"));
            result.put("onTimePlans", calculateTotal(statsData, "on_time_plans"));
            result.put("avgExecutionRate", calculateAverage(statsData, "avg_execution_rate"));
            result.put("avgOnTimeRate", calculateAverage(statsData, "avg_on_time_rate"));
            
            return result;
            
        } catch (Exception e) {
            log.error("统计销售计划执行情况失败", e);
            throw new RuntimeException("统计失败：" + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> queryMonthlyStats(String statsMonth, String customerCode) {
        log.info("查询月度汇总数据：statsMonth={}, customerCode={}", statsMonth, customerCode);
        
        try {
            return salesPlanExecutionMapper.selectMonthlyStats(statsMonth, customerCode);
            
        } catch (Exception e) {
            log.error("查询月度汇总数据失败", e);
            throw new RuntimeException("查询失败：" + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> analyzeExecutionTrend(String startDate, String endDate) {
        log.info("分析执行率趋势：startDate={}, endDate={}", startDate, endDate);
        
        try {
            return salesPlanExecutionMapper.analyzeExecutionTrend(startDate, endDate);
            
        } catch (Exception e) {
            log.error("分析执行率趋势失败", e);
            throw new RuntimeException("分析失败：" + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> analyzeDelayReasons(String statsMonth) {
        log.info("统计延迟原因分布：statsMonth={}", statsMonth);
        
        try {
            return salesPlanExecutionMapper.analyzeDelayReasons(statsMonth);
            
        } catch (Exception e) {
            log.error("统计延迟原因分布失败", e);
            throw new RuntimeException("统计失败：" + e.getMessage(), e);
        }
    }

    @Override
    public String exportToExcel(Map<String, Object> params) {
        log.info("导出销售计划执行数据为 Excel: params={}", params);
        
        try {
            String fileName = "销售计划执行报表_" + System.currentTimeMillis() + ".xlsx";
            String filePath = EXPORT_DIR + fileName;
            
            // 查询数据
            List<SalesPlanExecution> dataList = salesPlanExecutionMapper.selectSalesPlanList(params);
            
            // 使用 EasyExcel 导出
            EasyExcel.write(filePath, SalesPlanExecution.class)
                .sheet("销售计划执行表")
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
    private Map<String, Object> convertToMap(SalesPlanExecution item) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", item.getId());
        map.put("planNo", item.getPlanNo());
        map.put("customerCode", item.getCustomerCode());
        map.put("customerName", item.getCustomerName());
        map.put("productCode", item.getProductCode());
        map.put("productName", item.getProductName());
        map.put("planQty", item.getPlanQty());
        map.put("actualQty", item.getActualQty());
        map.put("executionRate", item.getExecutionRate());
        map.put("onTimeDeliveryRate", item.getOnTimeDeliveryRate());
        map.put("planDate", item.getPlanDate());
        map.put("actualDate", item.getActualDate());
        map.put("deliveryStatus", item.getDeliveryStatus());
        map.put("delayDays", item.getDelayDays());
        map.put("delayReason", item.getDelayReason());
        map.put("statsMonth", item.getStatsMonth());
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
