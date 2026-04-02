package com.base.modules.mes.service.impl;

import com.base.modules.mes.domain.BaseBom;
import com.base.modules.mes.domain.BaseBomCost;
import com.base.modules.mes.service.IBaseBomCostService;
import com.base.modules.wms.base.mapper.BaseBomMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BOM 成本计算 Service 业务层处理
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Service
public class BaseBomCostServiceImpl implements IBaseBomCostService {


    private BaseBomMapper baseBomMapper;

    /**
     * 记忆化搜索缓存：避免重复计算
     */
    private final Map<Long, BigDecimal> materialCostCache = new HashMap<>();

    /**
     * 计算物料成本（自底向上递归累加）
     * 算法思路：
     * 1. 找到该物料的所有子件（BOM 子项）
     * 2. 递归计算每个子件的物料成本
     * 3. 子件成本 * 使用比例 = 该子件对父件的贡献成本
     * 4. 所有子件贡献成本之和 + 自身材料成本 = 总物料成本
     */
    @Override
    public Map<String, Object> calculateMaterialCost(Long itemId) {
        log.info("开始计算物料成本，物料 ID: {}", itemId);
        
        // 清空缓存
        materialCostCache.clear();
        
        Map<String, Object> result = new HashMap<>();
        try {
            BigDecimal totalMaterialCost = calculateMaterialCostRecursive(itemId);
            
            result.put("success", true);
            result.put("itemId", itemId);
            result.put("materialCost", totalMaterialCost);
            result.put("message", "物料成本计算成功");
            
            log.info("物料成本计算完成，物料 ID: {}, 总成本：{}", itemId, totalMaterialCost);
        } catch (Exception e) {
            log.error("物料成本计算失败", e);
            result.put("success", false);
            result.put("message", "物料成本计算失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 递归计算物料成本（带缓存）
     */
    private BigDecimal calculateMaterialCostRecursive(Long itemId) {
        // 1. 检查缓存
        if (materialCostCache.containsKey(itemId)) {
            return materialCostCache.get(itemId);
        }

        // 2. 查询该物料的所有 BOM 子件
        BaseBom queryParam = new BaseBom();
        queryParam.setItemId(itemId);
        List<BaseBom> bomList = baseBomMapper.selectBaseBomList(queryParam);

        // 3. 如果没有子件，说明是叶子节点，返回自身成本（假设为 0，实际应从物料主数据获取）
        if (bomList == null || bomList.isEmpty()) {
            materialCostCache.put(itemId, BigDecimal.ZERO);
            return BigDecimal.ZERO;
        }

        // 4. 递归计算所有子件的成本
        BigDecimal totalCost = BigDecimal.ZERO;
        for (BaseBom bom : bomList) {
            // 递归计算子件成本
            BigDecimal childCost = calculateMaterialCostRecursive(bom.getBomItemId());
            
            // 子件贡献成本 = 子件成本 * 使用比例
            BigDecimal contribution = childCost.multiply(bom.getQuantity());
            
            totalCost = totalCost.add(contribution);
            
            log.debug("物料 ID: {}, 子件 ID: {}, 子件成本：{}, 使用比例：{}, 贡献成本：{}", 
                itemId, bom.getBomItemId(), childCost, bom.getQuantity(), contribution);
        }

        // 5. 缓存结果
        materialCostCache.put(itemId, totalCost);
        return totalCost;
    }

    /**
     * 分摊人工成本（按工序工时比例）
     * 假设场景：
     * - 从生产任务中获取各工序的工时
     * - 按工时比例分摊总人工成本
     */
    @Override
    public Map<String, Object> allocateLaborCost(Long bomId) {
        log.info("开始分摊人工成本，BOM ID: {}", bomId);
        
        Map<String, Object> result = new HashMap<>();
        try {
            // TODO: 实际应从生产任务表获取工序工时数据
            // 这里演示基本逻辑
            
            // 1. 查询 BOM 信息
            BaseBom queryParam = new BaseBom();
            queryParam.setBomId(bomId);
            List<BaseBom> bomList = baseBomMapper.selectBaseBomList(queryParam);
            
            if (bomList == null || bomList.isEmpty()) {
                result.put("success", false);
                result.put("message", "BOM 不存在");
                return result;
            }
            
            BaseBom bom = bomList.get(0);

            // 2. 假设总人工成本（实际应从成本中心或工资系统获取）
            BigDecimal totalLaborCost = new BigDecimal("1000.00");
            
            // 3. 假设各工序工时（实际应从 MES 生产任务获取）
            Map<Long, BigDecimal> processHours = new HashMap<>();
            processHours.put(1L, new BigDecimal("10")); // 工序 1: 10 小时
            processHours.put(2L, new BigDecimal("20")); // 工序 2: 20 小时
            processHours.put(3L, new BigDecimal("30")); // 工序 3: 30 小时
            
            // 4. 计算总工时
            BigDecimal totalHours = processHours.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            // 5. 按工时分摊
            Map<Long, BigDecimal> allocatedCost = new HashMap<>();
            for (Map.Entry<Long, BigDecimal> entry : processHours.entrySet()) {
                BigDecimal ratio = entry.getValue().divide(totalHours, 4, RoundingMode.HALF_UP);
                BigDecimal cost = totalLaborCost.multiply(ratio);
                allocatedCost.put(entry.getKey(), cost);
            }
            
            result.put("success", true);
            result.put("totalLaborCost", totalLaborCost);
            result.put("allocatedCost", allocatedCost);
            result.put("message", "人工成本分摊成功");
            
            log.info("人工成本分摊完成，BOM ID: {}, 总人工成本：{}", bomId, totalLaborCost);
        } catch (Exception e) {
            log.error("人工成本分摊失败", e);
            result.put("success", false);
            result.put("message", "人工成本分摊失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 分摊制造费用（按机器工时/产量）
     */
    @Override
    public Map<String, Object> allocateManufacturingCost(Long bomId, String allocationMethod) {
        log.info("开始分摊制造费用，BOM ID: {}, 分摊方法：{}", bomId, allocationMethod);
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 1. 查询 BOM 信息
            BaseBom queryParam = new BaseBom();
            queryParam.setBomId(bomId);
            List<BaseBom> bomList = baseBomMapper.selectBaseBomList(queryParam);
            
            if (bomList == null || bomList.isEmpty()) {
                result.put("success", false);
                result.put("message", "BOM 不存在");
                return result;
            }
            
            BaseBom bom = bomList.get(0);

            // 2. 假设总制造费用（实际应从财务系统获取）
            BigDecimal totalManufacturingCost = new BigDecimal("5000.00");
            
            // 3. 根据分摊方法进行分摊
            Map<String, BigDecimal> allocatedCost = new HashMap<>();
            
            if ("MACHINE_HOUR".equals(allocationMethod)) {
                // 按机器工时分摊
                Map<Long, BigDecimal> machineHours = new HashMap<>();
                machineHours.put(1L, new BigDecimal("100")); // 设备 1: 100 小时
                machineHours.put(2L, new BigDecimal("200")); // 设备 2: 200 小时
                
                BigDecimal totalHours = machineHours.values().stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                for (Map.Entry<Long, BigDecimal> entry : machineHours.entrySet()) {
                    BigDecimal ratio = entry.getValue().divide(totalHours, 4, RoundingMode.HALF_UP);
                    BigDecimal cost = totalManufacturingCost.multiply(ratio);
                    allocatedCost.put("设备_" + entry.getKey(), cost);
                }
            } else if ("OUTPUT".equals(allocationMethod)) {
                // 按产量分摊
                Map<Long, BigDecimal> outputQty = new HashMap<>();
                outputQty.put(1L, new BigDecimal("500")); // 产品 1: 500 件
                outputQty.put(2L, new BigDecimal("1000")); // 产品 2: 1000 件
                
                BigDecimal totalOutput = outputQty.values().stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                
                for (Map.Entry<Long, BigDecimal> entry : outputQty.entrySet()) {
                    BigDecimal ratio = entry.getValue().divide(totalOutput, 4, RoundingMode.HALF_UP);
                    BigDecimal cost = totalManufacturingCost.multiply(ratio);
                    allocatedCost.put("产品_" + entry.getKey(), cost);
                }
            } else {
                result.put("success", false);
                result.put("message", "不支持的分摊方法：" + allocationMethod);
                return result;
            }
            
            result.put("success", true);
            result.put("totalManufacturingCost", totalManufacturingCost);
            result.put("allocationMethod", allocationMethod);
            result.put("allocatedCost", allocatedCost);
            result.put("message", "制造费用分摊成功");
            
            log.info("制造费用分摊完成，BOM ID: {}, 总制造费用：{}", bomId, totalManufacturingCost);
        } catch (Exception e) {
            log.error("制造费用分摊失败", e);
            result.put("success", false);
            result.put("message", "制造费用分摊失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 核算成品综合成本（物料 + 人工 + 制造费用）
     */
    @Override
    public Map<String, Object> calculateTotalCost(Long itemId) {
        log.info("开始核算成品综合成本，物料 ID: {}", itemId);
        
        Map<String, Object> result = new HashMap<>();
        try {
            // 1. 计算物料成本
            Map<String, Object> materialResult = calculateMaterialCost(itemId);
            BigDecimal materialCost = (BigDecimal) materialResult.get("materialCost");
            
            // 2. 假设人工成本（实际应调用 allocateLaborCost）
            BigDecimal laborCost = new BigDecimal("1000.00");
            
            // 3. 假设制造费用（实际应调用 allocateManufacturingCost）
            BigDecimal manufacturingCost = new BigDecimal("5000.00");
            
            // 4. 计算总成本
            BigDecimal totalCost = materialCost.add(laborCost).add(manufacturingCost);
            
            result.put("success", true);
            result.put("itemId", itemId);
            result.put("materialCost", materialCost != null ? materialCost : BigDecimal.ZERO);
            result.put("laborCost", laborCost);
            result.put("manufacturingCost", manufacturingCost);
            result.put("totalCost", totalCost);
            result.put("message", "成品综合成本核算成功");
            
            log.info("成品综合成本核算完成，物料 ID: {}, 总成本：{}", itemId, totalCost);
        } catch (Exception e) {
            log.error("成品综合成本核算失败", e);
            result.put("success", false);
            result.put("message", "成品综合成本核算失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 查询 BOM 成本明细
     */
    @Override
    public List<BaseBomCost> selectBomCostDetail(Long bomId) {
        // TODO: 实现数据库查询
        return new ArrayList<>();
    }

    /**
     * 保存 BOM 成本
     */
    @Override
    public int insertBomCost(BaseBomCost bomCost) {
        // TODO: 实现数据库插入
        return 0;
    }

    /**
     * 更新 BOM 成本
     */
    @Override
    public int updateBomCost(BaseBomCost bomCost) {
        // TODO: 实现数据库更新
        return 0;
    }
}
