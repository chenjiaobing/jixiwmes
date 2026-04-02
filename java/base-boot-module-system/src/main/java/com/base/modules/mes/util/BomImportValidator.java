package com.base.modules.mes.util;

import com.base.modules.mes.domain.BaseBom;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

/**
 * BOM 导入数据校验器
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Component
public class BomImportValidator {

    /**
     * 校验结果类
     */
    public static class ValidationResult {
        private boolean success;
        private final List<String> errors;
        private final List<BaseBom> validData;

        public ValidationResult() {
            this.success = true;
            this.errors = new ArrayList<>();
            this.validData = new ArrayList<>();
        }

        public void addError(String error) {
            this.success = false;
            this.errors.add(error);
        }

        public boolean isSuccess() {
            return success;
        }
    }

    /**
     * 批量校验 BOM 数据
     */
    public ValidationResult validate(List<BaseBom> bomList, List<BaseBom> existingBoms) {
        log.info("开始校验 BOM 导入数据，共 {} 条", bomList.size());
        
        ValidationResult result = new ValidationResult();
        
        if (bomList == null || bomList.isEmpty()) {
            result.addError("导入数据为空");
            return result;
        }

        // 1. 构建现有物料编码集合（用于校验有效性）
        Set<String> existingItemCodes = new HashSet<>();
        if (existingBoms != null) {
            for (BaseBom bom : existingBoms) {
                existingItemCodes.add(bom.getBomItemCode());
            }
        }

        // 2. 逐行校验
        for (int i = 0; i < bomList.size(); i++) {
            BaseBom bom = bomList.get(i);
            int rowNum = i + 2; // Excel 行号（从第 2 行开始是数据）
            
            ValidationResult rowResult = validateSingleRow(bom, rowNum, existingItemCodes);
            if (!rowResult.isSuccess()) {
                result.success = false;
                result.errors.addAll(rowResult.errors);
            } else {
                result.validData.add(bom);
            }
        }

        // 3. 如果单行校验都通过，进行循环依赖检测
        if (result.success && !result.validData.isEmpty()) {
            ValidationResult cycleResult = validateNoCycle(result.validData);
            if (!cycleResult.isSuccess()) {
                result.success = false;
                result.errors.addAll(cycleResult.errors);
            }
        }

        log.info("BOM 导入校验完成，成功：{}, 失败记录数：{}", 
            result.success, bomList.size() - result.validData.size());
        
        return result;
    }

    /**
     * 单行数据校验
     */
    private ValidationResult validateSingleRow(BaseBom bom, int rowNum, Set<String> existingItemCodes) {
        ValidationResult result = new ValidationResult();
        
        // 1. 必填字段校验
        if (bom.getItemId() == null) {
            result.addError(String.format("第%d行：父项物料 ID 不能为空", rowNum));
        }
        
        if (bom.getBomItemId() == null) {
            result.addError(String.format("第%d行：子项物料 ID 不能为空", rowNum));
        }
        
        if (StringUtils.isBlank(bom.getBomItemCode())) {
            result.addError(String.format("第%d行：子项物料编码不能为空", rowNum));
        }
        
        if (StringUtils.isBlank(bom.getBomItemName())) {
            result.addError(String.format("第%d行：子项物料名称不能为空", rowNum));
        }
        
        if (bom.getQuantity() == null) {
            result.addError(String.format("第%d行：使用比例不能为空", rowNum));
        } else if (bom.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            result.addError(String.format("第%d行：使用比例必须大于 0", rowNum));
        }

        // 2. 自环校验（产品不能作为自身的 BOM 物料）
        if (bom.getItemId() != null && bom.getItemId().equals(bom.getBomItemId())) {
            result.addError(String.format("第%d行：产品不能作为自身的 BOM 物料（ID: %d）", rowNum, bom.getItemId()));
        }

        // 3. 物料编码有效性校验（可选，如果启用则取消注释）
        /*
        if (StringUtils.isNotBlank(bom.getBomItemCode()) && !existingItemCodes.contains(bom.getBomItemCode())) {
            result.addWarning(String.format("第%d行：子项物料编码 '%s' 在系统中不存在，请确认", rowNum, bom.getBomItemCode()));
        }
        */

        // 4. 启用标志校验
        if (StringUtils.isNotBlank(bom.getEnableFlag())) {
            if (!"Y".equals(bom.getEnableFlag()) && !"N".equals(bom.getEnableFlag())) {
                result.addError(String.format("第%d行：是否启用只能填写 Y 或 N", rowNum));
            }
        } else {
            bom.setEnableFlag("Y"); // 默认启用
        }

        return result;
    }

    /**
     * 循环依赖检测
     */
    private ValidationResult validateNoCycle(List<BaseBom> bomList) {
        ValidationResult result = new ValidationResult();
        
        try {
            // 构建图结构
            Map<Long, List<Long>> graph = new HashMap<>();
            for (BaseBom bom : bomList) {
                graph.computeIfAbsent(bom.getItemId(), k -> new ArrayList<>()).add(bom.getBomItemId());
            }

            // DFS 检测环
            Set<Long> visited = new HashSet<>();
            Set<Long> recStack = new HashSet<>();

            for (Long nodeId : graph.keySet()) {
                if (!visited.contains(nodeId)) {
                    if (hasCycle(nodeId, graph, visited, recStack, null)) {
                        result.addError("检测到 BOM 闭环依赖，请检查物料关系！");
                        break;
                    }
                }
            }
        } catch (Exception e) {
            log.error("循环依赖检测失败", e);
            result.addError("循环依赖检测异常：" + e.getMessage());
        }

        return result;
    }

    /**
     * DFS 检测环的工具方法
     */
    private boolean hasCycle(Long node, Map<Long, List<Long>> graph, 
                            Set<Long> visited, Set<Long> recStack, Long parent) {
        visited.add(node);
        recStack.add(node);

        List<Long> children = graph.get(node);
        if (children != null) {
            for (Long child : children) {
                if (!visited.contains(child)) {
                    if (hasCycle(child, graph, visited, recStack, node)) {
                        return true;
                    }
                } else if (recStack.contains(child)) {
                    log.warn("检测到环路：{} -> {}", node, child);
                    return true;
                }
            }
        }

        recStack.remove(node);
        return false;
    }
}
