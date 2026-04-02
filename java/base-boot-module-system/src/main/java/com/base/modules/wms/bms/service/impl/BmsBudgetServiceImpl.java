package com.base.modules.wms.bms.service.impl;

import com.base.modules.wms.bms.entity.BmsBudget;
import com.base.modules.wms.bms.mapper.BmsBudgetMapper;
import com.base.modules.wms.bms.service.IBmsBudgetService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @Description: 预算管理 Service 实现
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Service
@Slf4j
public class BmsBudgetServiceImpl extends ServiceImpl<BmsBudgetMapper, BmsBudget> implements IBmsBudgetService {

    @Override
    public BmsBudget queryBudget(String deptCode, Integer year, Integer month) {
        log.info("查询预算：deptCode={}, year={}, month={}", deptCode, year, month);
        
        LambdaQueryWrapper<BmsBudget> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsBudget::getDeptCode, deptCode)
                    .eq(BmsBudget::getBudgetYear, year)
                    .eq(BmsBudget::getBudgetMonth, month)
                    .eq(BmsBudget::getStatus, "ACTIVE");
        
        BmsBudget budget = this.getOne(queryWrapper);
        
        if (budget != null) {
            // 计算执行率和预警状态
            BigDecimal executionRate = calculateExecutionRate(budget);
            log.info("预算执行率：{}%", executionRate);
        }
        
        return budget;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateActualAmount(Long budgetId, BigDecimal actualAmount) {
        log.info("更新实际发生金额：budgetId={}, actualAmount={}", budgetId, actualAmount);
        
        BmsBudget budget = this.getById(budgetId);
        if (budget == null) {
            throw new RuntimeException("预算不存在");
        }
        
        // 更新实际金额
        budget.setActualAmount(actualAmount);
        
        // 计算差异
        BigDecimal varianceAmount = budget.getBudgetAmount().subtract(actualAmount);
        budget.setVarianceAmount(varianceAmount);
        
        // 计算差异率
        BigDecimal varianceRate = varianceAmount.divide(budget.getBudgetAmount(), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
        budget.setVarianceRate(varianceRate);
        
        // 检查是否超预算
        if (actualAmount.compareTo(budget.getBudgetAmount()) > 0) {
            log.warn("预算已超支！预算金额：{}, 实际金额：{}", budget.getBudgetAmount(), actualAmount);
            if ("Y".equals(budget.getControlFlag())) {
                throw new RuntimeException("预算已超支，系统禁止超支行为");
            }
        }
        
        // 检查是否需要预警
        BigDecimal executionRate = calculateExecutionRate(budget);
        if (executionRate.compareTo(budget.getWarningThreshold()) >= 0) {
            log.warn("预算达到预警阈值！执行率：{}%, 阈值：{}%", executionRate, budget.getWarningThreshold());
        }
        
        return this.updateById(budget);
    }

    @Override
    public boolean checkBudget(String deptCode, BigDecimal amount) {
        log.info("检查预算：deptCode={}, amount={}", deptCode, amount);
        
        // 查询当前月份的预算
        BmsBudget budget = getCurrentMonthBudget(deptCode);
        if (budget == null) {
            log.warn("未找到预算数据，允许支出");
            return true;
        }
        
        // 计算预计执行率
        BigDecimal currentActual = budget.getActualAmount() != null ? budget.getActualAmount() : BigDecimal.ZERO;
        BigDecimal projectedActual = currentActual.add(amount);
        BigDecimal projectedRate = projectedActual.divide(budget.getBudgetAmount(), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
        
        log.info("预计执行率：{}%", projectedRate);
        
        // 如果超预算且启用控制
        if (projectedRate.compareTo(new BigDecimal("100")) > 0 && "Y".equals(budget.getControlFlag())) {
            log.error("预算不足！预算金额：{}, 已使用：{}, 申请金额：{}, 预计执行率：{}%", 
                budget.getBudgetAmount(), currentActual, amount, projectedRate);
            return false;
        }
        
        // 如果达到预警阈值
        if (projectedRate.compareTo(budget.getWarningThreshold()) >= 0) {
            log.warn("预算即将用尽！当前执行率：{}%, 预警阈值：{}%", projectedRate, budget.getWarningThreshold());
        }
        
        return true;
    }
    
    /**
     * 计算预算执行率
     */
    private BigDecimal calculateExecutionRate(BmsBudget budget) {
        if (budget.getBudgetAmount() == null || budget.getBudgetAmount().compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal actualAmount = budget.getActualAmount() != null ? budget.getActualAmount() : BigDecimal.ZERO;
        return actualAmount.divide(budget.getBudgetAmount(), 2, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
    }
    
    /**
     * 获取当前月份预算
     */
    private BmsBudget getCurrentMonthBudget(String deptCode) {
        // TODO: 根据当前日期查询对应月份的预算
        // 这里简化处理，查询最新的有效预算
        LambdaQueryWrapper<BmsBudget> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsBudget::getDeptCode, deptCode)
                    .eq(BmsBudget::getStatus, "ACTIVE")
                    .orderByDesc(BmsBudget::getBudgetYear)
                    .orderByDesc(BmsBudget::getBudgetMonth);
        
        return this.getOne(queryWrapper);
    }
}
