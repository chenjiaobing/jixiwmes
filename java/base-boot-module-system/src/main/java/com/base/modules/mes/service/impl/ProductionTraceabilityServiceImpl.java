package com.base.modules.mes.service.impl;

import com.base.modules.mes.domain.ProductionTraceability;
import com.base.modules.mes.mapper.ProductionTraceabilityMapper;
import com.base.modules.mes.service.IProductionTraceabilityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 生产追溯服务实现
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Service
public class ProductionTraceabilityServiceImpl implements IProductionTraceabilityService {
    

    private ProductionTraceabilityMapper productionTraceabilityMapper;
    
    /**
     * 创建追溯记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createTraceRecord(ProductionTraceability traceability) {
        log.info("开始创建追溯记录，批次号：{}", traceability.getTraceCode());
        
        try {
            // 1. 生成追溯码（如果未提供）
            if (traceability.getTraceCode() == null || traceability.getTraceCode().isEmpty()) {
                String traceCode = generateTraceCode();
                traceability.setTraceCode(traceCode);
            }
            
            // 2. 设置默认状态
            traceability.setStatus(0); // 生产中
            
            // 3. 保存到数据库
            productionTraceabilityMapper.insertProductionTraceability(traceability);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "追溯记录创建成功");
            result.put("traceId", traceability.getTraceId());
            result.put("traceCode", traceability.getTraceCode());
            
            return result;
            
        } catch (Exception e) {
            log.error("创建追溯记录失败", e);
            throw new RuntimeException("创建追溯记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新追溯记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateTraceRecord(Long traceId, ProductionTraceability traceData) {
        log.info("开始更新追溯记录，ID: {}", traceId);
        
        try {
            ProductionTraceability original = productionTraceabilityMapper.selectProductionTraceabilityById(traceId);
            if (original == null) {
                throw new RuntimeException("追溯记录不存在");
            }
            
            // 更新数据
            original.setQuantity(traceData.getQuantity());
            original.setProductionDate(traceData.getProductionDate());
            original.setProductionLineId(traceData.getProductionLineId());
            original.setProductionLineName(traceData.getProductionLineName());
            original.setTeamId(traceData.getTeamId());
            original.setTeamName(traceData.getTeamName());
            original.setOperatorId(traceData.getOperatorId());
            original.setOperatorName(traceData.getOperatorName());
            original.setMaterialBatch(traceData.getMaterialBatch());
            original.setProcessParameters(traceData.getProcessParameters());
            original.setQualityResult(traceData.getQualityResult());
            original.setEquipmentCodes(traceData.getEquipmentCodes());
            original.setEnvironmentData(traceData.getEnvironmentData());
            original.setPackagingInfo(traceData.getPackagingInfo());
            original.setWarehouseId(traceData.getWarehouseId());
            original.setLocationCode(traceData.getLocationCode());
            original.setStatus(traceData.getStatus());
            
            // 保存更新
            productionTraceabilityMapper.updateProductionTraceability(original);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "追溯记录更新成功");
            result.put("traceId", traceId);
            
            return result;
            
        } catch (Exception e) {
            log.error("更新追溯记录失败", e);
            throw new RuntimeException("更新追溯记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取追溯记录详情
     */
    @Override
    public ProductionTraceability getTraceDetail(Long traceId) {
        return productionTraceabilityMapper.selectProductionTraceabilityById(traceId);
    }
    
    /**
     * 按批次查询追溯记录
     */
    @Override
    public List<ProductionTraceability> getTraceByBatch(String batchCode) {
        Map<String, Object> params = new HashMap<>();
        params.put("traceCode", batchCode);
        
        return productionTraceabilityMapper.selectProductionTraceabilityList(params);
    }
    
    /**
     * 正向追溯（从原材料到成品）
     */
    @Override
    public List<ProductionTraceability> forwardTrace(String materialBatch) {
        log.info("开始正向追溯，物料批次：{}", materialBatch);
        
        // 调用 Mapper 的正向追溯方法
        List<ProductionTraceability> results = productionTraceabilityMapper.forwardTrace(materialBatch);
        
        log.info("正向追溯完成，找到 {} 条记录", results.size());
        
        return results;
    }
    
    /**
     * 反向追溯（从成品到原材料）
     */
    @Override
    public List<ProductionTraceability> backwardTrace(String productCode) {
        log.info("开始反向追溯，产品编码：{}", productCode);
        
        // 调用 Mapper 的反向追溯方法
        List<ProductionTraceability> results = productionTraceabilityMapper.backwardTrace(productCode);
        
        log.info("反向追溯完成，找到 {} 条记录", results.size());
        
        return results;
    }
    
    /**
     * 全流程追溯查询
     */
    @Override
    public Map<String, Object> fullProcessTrace(String traceCode) {
        log.info("开始全流程追溯查询，追溯码：{}", traceCode);
        
        // 1. 查询该批次的所有追溯记录
        List<ProductionTraceability> allRecords = getTraceByBatch(traceCode);
        
        if (allRecords.isEmpty()) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("success", false);
            empty.put("message", "未找到追溯信息");
            return empty;
        }
        
        // 2. 构建全流程追溯树
        Map<String, Object> traceTree = buildTraceTree(allRecords);
        
        // 3. 统计关键指标
        Map<String, Object> statistics = calculateTraceStatistics(allRecords);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "全流程追溯查询成功");
        result.put("traceTree", traceTree);
        result.put("statistics", statistics);
        result.put("recordCount", allRecords.size());
        
        return result;
    }
    
    /**
     * 质量追溯分析
     */
    @Override
    public Map<String, Object> qualityTraceAnalysis(String startDate, String endDate, Long productId) {
        log.info("开始质量追溯分析，时间范围：{} - {}", startDate, endDate);
        
        Map<String, Object> params = new HashMap<>();
        params.put("startDate", startDate);
        params.put("endDate", endDate);
        params.put("productId", productId);
        
        List<ProductionTraceability> records = productionTraceabilityMapper.selectProductionTraceabilityList(params);
        
        // 统计分析
        int totalRecords = records.size();
        int qualifiedCount = 0;
        int unqualifiedCount = 0;
        
        for (ProductionTraceability record : records) {
            if (record.getQualityResult() != null) {
                if ("PASS".equals(record.getQualityResult())) {
                    qualifiedCount++;
                } else if ("FAIL".equals(record.getQualityResult())) {
                    unqualifiedCount++;
                }
            }
        }
        
        double passRate = totalRecords > 0 ? (double) qualifiedCount / totalRecords * 100 : 0;
        
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("totalRecords", totalRecords);
        analysis.put("qualifiedCount", qualifiedCount);
        analysis.put("unqualifiedCount", unqualifiedCount);
        analysis.put("passRate", passRate);
        analysis.put("startDate", startDate);
        analysis.put("endDate", endDate);
        
        return analysis;
    }
    
    /**
     * 构建追溯树
     */
    private Map<String, Object> buildTraceTree(List<ProductionTraceability> records) {
        Map<String, Object> tree = new LinkedHashMap<>();
        
        // 按生产日期排序
        records.sort(Comparator.comparing(ProductionTraceability::getProductionDate));
        
        // 构建树结构
        List<Map<String, Object>> nodes = new ArrayList<>();
        for (ProductionTraceability record : records) {
            Map<String, Object> node = new HashMap<>();
            node.put("traceId", record.getTraceId());
            node.put("traceCode", record.getTraceCode());
            node.put("productionDate", record.getProductionDate());
            node.put("quantity", record.getQuantity());
            node.put("productionLine", record.getProductionLineName());
            node.put("operator", record.getOperatorName());
            node.put("qualityResult", record.getQualityResult());
            node.put("status", record.getStatus());
            
            nodes.add(node);
        }
        
        tree.put("nodes", nodes);
        tree.put("totalNodes", nodes.size());
        
        return tree;
    }
    
    /**
     * 计算追溯统计
     */
    private Map<String, Object> calculateTraceStatistics(List<ProductionTraceability> records) {
        Map<String, Object> stats = new HashMap<>();
        
        // 总数量
        long totalQuantity = records.stream()
            .mapToLong(r -> r.getQuantity() != null ? r.getQuantity().longValue() : 0)
            .sum();
        
        // 按生产线分组统计
        Map<String, Long> byProductionLine = new HashMap<>();
        for (ProductionTraceability record : records) {
            String line = record.getProductionLineName() != null ? record.getProductionLineName() : "未知";
            byProductionLine.merge(line, record.getQuantity() != null ? record.getQuantity().longValue() : 0, Long::sum);
        }
        
        // 按班组分组统计
        Map<String, Long> byTeam = new HashMap<>();
        for (ProductionTraceability record : records) {
            String team = record.getTeamName() != null ? record.getTeamName() : "未知";
            byTeam.merge(team, record.getQuantity() != null ? record.getQuantity().longValue() : 0, Long::sum);
        }
        
        stats.put("totalQuantity", totalQuantity);
        stats.put("byProductionLine", byProductionLine);
        stats.put("byTeam", byTeam);
        
        return stats;
    }
    
    /**
     * 生成追溯码
     */
    private String generateTraceCode() {
        String prefix = "PT";
        String dateStr = new java.text.SimpleDateFormat("yyyyMMdd").format(new Date());
        String randomStr = String.format("%04d", new Random().nextInt(10000));
        return prefix + dateStr + randomStr;
    }
}
