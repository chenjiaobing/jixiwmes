package com.base.modules.wms.report.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.report.entity.MaterialShortage;
import com.base.modules.wms.report.mapper.MaterialShortageMapper;
import com.base.modules.wms.report.service.IMaterialShortageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.*;

/**
 * <p>
 * 缺料统计服务实现类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-11
 */
@Slf4j
@Service
public class MaterialShortageServiceImpl implements IMaterialShortageService {

    @Autowired
    private MaterialShortageMapper materialShortageMapper;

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
    public List<Map<String, Object>> queryMaterialShortageList(Map<String, Object> params) {
        log.info("查询缺料统计列表：params={}", params);
        
        try {
            List<MaterialShortage> dataList = materialShortageMapper.selectMaterialShortageList(params);
            
            // 转换为 Map 列表
            List<Map<String, Object>> result = new ArrayList<>();
            for (MaterialShortage item : dataList) {
                Map<String, Object> map = convertToMap(item);
                result.add(map);
            }
            
            return result;
            
        } catch (Exception e) {
            log.error("查询缺料统计列表失败", e);
            throw new RuntimeException("查询失败：" + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> statisticsMaterialShortage(Map<String, Object> params) {
        log.info("统计缺料情况：params={}", params);
        
        try {
            List<Map<String, Object>> statsData = materialShortageMapper.statisticsMaterialShortage(params);
            
            Map<String, Object> result = new HashMap<>();
            result.put("statistics", statsData);
            result.put("totalMaterials", calculateTotal(statsData, "total_materials"));
            result.put("shortageMaterials", calculateTotal(statsData, "shortage_materials"));
            result.put("highRiskCount", calculateTotal(statsData, "high_risk_count"));
            result.put("mediumRiskCount", calculateTotal(statsData, "medium_risk_count"));
            result.put("lowRiskCount", calculateTotal(statsData, "low_risk_count"));
            result.put("avgShortageRate", calculateAverage(statsData, "avg_shortage_rate"));
            
            return result;
            
        } catch (Exception e) {
            log.error("统计缺料情况失败", e);
            throw new RuntimeException("统计失败：" + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> queryWarehouseShortageSummary(String statsDate, String warehouseCode) {
        log.info("查询仓库缺料汇总：statsDate={}, warehouseCode={}", statsDate, warehouseCode);
        
        try {
            return materialShortageMapper.selectWarehouseShortageSummary(statsDate, warehouseCode);
            
        } catch (Exception e) {
            log.error("查询仓库缺料汇总失败", e);
            throw new RuntimeException("查询失败：" + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> analyzeShortageTrend(String startDate, String endDate) {
        log.info("分析缺料趋势：startDate={}, endDate={}", startDate, endDate);
        
        try {
            return materialShortageMapper.analyzeShortageTrend(startDate, endDate);
            
        } catch (Exception e) {
            log.error("分析缺料趋势失败", e);
            throw new RuntimeException("分析失败：" + e.getMessage(), e);
        }
    }

    @Override
    public List<Map<String, Object>> analyzeShortageLevelDistribution(String statsDate) {
        log.info("统计缺料等级分布：statsDate={}", statsDate);
        
        try {
            return materialShortageMapper.analyzeShortageLevelDistribution(statsDate);
            
        } catch (Exception e) {
            log.error("统计缺料等级分布失败", e);
            throw new RuntimeException("统计失败：" + e.getMessage(), e);
        }
    }

    @Override
    public String exportToExcel(Map<String, Object> params) {
        log.info("导出缺料数据为 Excel: params={}", params);
        
        try {
            String fileName = "缺料统计报表_" + System.currentTimeMillis() + ".xlsx";
            String filePath = EXPORT_DIR + fileName;
            
            // 查询数据
            List<MaterialShortage> dataList = materialShortageMapper.selectMaterialShortageList(params);
            
            // 使用 EasyExcel 导出
            EasyExcel.write(filePath, MaterialShortage.class)
                .sheet("缺料统计表")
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
    private Map<String, Object> convertToMap(MaterialShortage item) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", item.getId());
        map.put("materialCode", item.getMaterialCode());
        map.put("materialName", item.getMaterialName());
        map.put("warehouseCode", item.getWarehouseCode());
        map.put("warehouseName", item.getWarehouseName());
        map.put("currentStock", item.getCurrentStock());
        map.put("safetyStock", item.getSafetyStock());
        map.put("shortageQty", item.getShortageQty());
        map.put("shortageRate", item.getShortageRate());
        map.put("demandQty", item.getDemandQty());
        map.put("expectedArrivalDate", item.getExpectedArrivalDate());
        map.put("shortageLevel", item.getShortageLevel());
        map.put("impactProduction", item.getImpactProduction());
        map.put("statsDate", item.getStatsDate());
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
