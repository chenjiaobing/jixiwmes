package com.base.modules.wms.bms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.bms.entity.BmsAllocRule;
import com.base.modules.wms.bms.entity.BmsAllocation;
import com.base.modules.wms.bms.mapper.BmsAllocationMapper;
import com.base.modules.wms.bms.service.BmsDataIntegrationService;
import com.base.modules.wms.bms.service.IBmsAllocRuleService;
import com.base.modules.wms.bms.service.IBmsAllocationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Description: 成本分摊明细 Service 实现
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Service
@Slf4j
public class BmsAllocationServiceImpl extends ServiceImpl<BmsAllocationMapper, BmsAllocation> implements IBmsAllocationService {

    @Autowired
    private IBmsAllocRuleService allocRuleService;

    @Autowired
    private BmsDataIntegrationService dataIntegrationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<BmsAllocation> executeAllocation(Long ruleId, Date allocDate, BigDecimal totalAmount) {
        log.info("开始执行成本分摊，ruleId: {}, date: {}, amount: {}", ruleId, allocDate, totalAmount);
        
        // 1. 获取分摊规则
        BmsAllocRule rule = allocRuleService.getById(ruleId);
        if (rule == null) {
            throw new RuntimeException("分摊规则不存在");
        }
        
        // 2. 获取待分摊的成本对象列表（从其他系统获取）
        // TODO: 这里需要集成 WMS/MES 获取实际的成本对象数据
        List<String> costObjects = getCostObjects(rule.getAllocDimension(), allocDate);
        
        // 3. 计算每个对象的分配基数和比例
        List<BmsAllocation> allocations = new ArrayList<>();
        BigDecimal totalBase = calculateTotalAllocationBase(costObjects, rule.getAllocBase());
        
        for (String costObj : costObjects) {
            BmsAllocation allocation = new BmsAllocation();
            allocation.setRuleId(ruleId);
            allocation.setAllocDate(allocDate);
            
            // 设置成本对象信息
            String[] parts = costObj.split(":");
            allocation.setCostObjType(parts[0]);
            allocation.setCostObjNo(parts[1]);
            allocation.setCostObjName(parts.length > 2 ? parts[2] : "");
            
            // 计算分配基数
            BigDecimal baseQty = getAllocationBase(costObj, rule.getAllocBase());
            allocation.setAllocBaseQty(baseQty);
            
            // 计算分配比例
            BigDecimal ratio = totalBase.compareTo(BigDecimal.ZERO) > 0 
                ? baseQty.divide(totalBase, 4, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
            allocation.setAllocRatio(ratio);
            
            // 计算分配金额
            BigDecimal allocatedAmount = totalAmount.multiply(ratio).setScale(2, RoundingMode.HALF_UP);
            allocation.setOriginalAmount(totalAmount);
            allocation.setAllocatedAmount(allocatedAmount);
            
            // 设置状态
            allocation.setStatus("PENDING");
            
            allocations.add(allocation);
        }
        
        // 4. 批量保存
        this.saveBatch(allocations);
        
        log.info("成本分摊完成，共{}条记录", allocations.size());
        return allocations;
    }

    @Override
    public List<BmsAllocation> listByDate(Date allocDate) {
        LambdaQueryWrapper<BmsAllocation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsAllocation::getAllocDate, allocDate);
        return this.list(queryWrapper);
    }

    @Override
    public List<BmsAllocation> listByCostObject(String costObjType, String costObjNo) {
        LambdaQueryWrapper<BmsAllocation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsAllocation::getCostObjType, costObjType)
                    .eq(BmsAllocation::getCostObjNo, costObjNo);
        return this.list(queryWrapper);
    }
    
    /**
     * 获取成本对象列表（需要根据维度从实际业务系统获取）
     */
    private List<String> getCostObjects(String dimension, Date date) {
        // TODO: 根据维度从不同业务表获取
        // DEPT: 从部门表获取
        // WH: 从仓库表获取
        // SUPPLIER: 从供应商表获取
        // MATERIAL_GROUP: 从物料组获取
        // ORDER: 从工单/订单表获取
        List<String> mockList = new ArrayList<>();
        mockList.add("DEPT:DEPT001:生产一部");
        mockList.add("DEPT:DEPT002:生产二部");
        return mockList;
    }
    
    /**
     * 计算总分配基数
     */
    private BigDecimal calculateTotalAllocationBase(List<String> costObjects, String allocBase) {
        BigDecimal total = BigDecimal.ZERO;
        for (String costObj : costObjects) {
            BigDecimal base = getAllocationBase(costObj, allocBase);
            total = total.add(base);
        }
        return total;
    }
    
    /**
     * 获取单个对象的分配基数
     */
    private BigDecimal getAllocationBase(String costObject, String allocBase) {
        // TODO: 根据基数类型从实际业务表获取数据
        // LABOR_HOURS: 从工时表获取
        // MACHINE_HOURS: 从机时表获取
        // QTY: 从数量表获取
        // AMOUNT: 从金额表获取
        return new BigDecimal("100.00"); // 示例数据
    }
}
