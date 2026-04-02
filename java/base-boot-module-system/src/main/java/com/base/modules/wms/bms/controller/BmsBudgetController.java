package com.base.modules.wms.bms.controller;

import com.base.common.api.vo.Result;
import com.base.modules.wms.bms.entity.BmsBudget;
import com.base.modules.wms.bms.service.IBmsBudgetService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description: 预算管理控制器
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Api(tags = "预算管理")
@RestController
@RequestMapping("/bms/api/budget")
@Slf4j
public class BmsBudgetController {

    @Autowired
    private IBmsBudgetService budgetService;

    /**
     * 编制预算
     */
    @PostMapping("/create")
    @ApiOperation("编制预算")
    public Result<?> createBudget(@RequestBody BmsBudget budget) {
        try {
            log.info("编制预算：{}", budget);
            
            // 生成预算编号
            String budgetNo = generateBudgetNo(budget);
            budget.setBudgetNo(budgetNo);
            budget.setStatus("ACTIVE");
            
            budgetService.save(budget);
            
            Map<String, Object> result = new HashMap<>();
            result.put("budgetId", budget.getBudgetId());
            result.put("budgetNo", budgetNo);
            result.put("budgetAmount", budget.getBudgetAmount());
            
            return Result.OK(result);
        } catch (Exception e) {
            log.error("编制预算失败", e);
            return Result.error("编制失败：" + e.getMessage());
        }
    }

    /**
     * 预算调整
     */
    @PutMapping("/adjust")
    @ApiOperation("预算调整")
    public Result<?> adjustBudget(
            @ApiParam("预算 ID") @RequestParam Long budgetId,
            @ApiParam("调整后金额") @RequestParam BigDecimal adjustAmount,
            @ApiParam("调整原因") @RequestParam String adjustReason) {
        
        try {
            log.info("预算调整：budgetId={}, amount={}, reason={}", budgetId, adjustAmount, adjustReason);
            
            BmsBudget budget = budgetService.getById(budgetId);
            if (budget == null) {
                return Result.error("预算不存在");
            }
            
            budget.setBudgetAmount(adjustAmount);
            budget.setRemark(adjustReason);
            
            budgetService.updateById(budget);
            
            Map<String, Object> result = new HashMap<>();
            result.put("budgetId", budgetId);
            result.put("oldAmount", budget.getBudgetAmount());
            result.put("newAmount", adjustAmount);
            
            return Result.OK(result);
        } catch (Exception e) {
            log.error("预算调整失败", e);
            return Result.error("调整失败：" + e.getMessage());
        }
    }

    /**
     * 预算执行查询
     */
    @GetMapping("/query")
    @ApiOperation("预算执行查询")
    public Result<?> queryBudget(
            @ApiParam("部门编码") @RequestParam String deptCode,
            @ApiParam("年份") @RequestParam Integer year,
            @ApiParam("月份") @RequestParam Integer month) {
        
        try {
            log.info("查询预算：deptCode={}, year={}, month={}", deptCode, year, month);
            
            BmsBudget budget = budgetService.queryBudget(deptCode, year, month);
            if (budget == null) {
                return Result.error("未找到预算数据");
            }
            
            // 计算执行率
            BigDecimal executionRate = budget.getActualAmount() != null 
                ? budget.getActualAmount().divide(budget.getBudgetAmount(), 2, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;
            
            Map<String, Object> result = new HashMap<>();
            result.put("budget", budget);
            result.put("executionRate", executionRate + "%");
            result.put("warningStatus", executionRate.compareTo(budget.getWarningThreshold()) >= 0);
            result.put("remainingAmount", budget.getBudgetAmount().subtract(budget.getActualAmount() != null ? budget.getActualAmount() : BigDecimal.ZERO));
            
            return Result.OK(result);
        } catch (Exception e) {
            log.error("预算查询失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 检查预算
     */
    @GetMapping("/check")
    @ApiOperation("检查预算")
    public Result<?> checkBudget(
            @ApiParam("部门编码") @RequestParam String deptCode,
            @ApiParam("申请金额") @RequestParam BigDecimal amount) {
        
        try {
            boolean passed = budgetService.checkBudget(deptCode, amount);
            
            Map<String, Object> result = new HashMap<>();
            result.put("passed", passed);
            result.put("message", passed ? "预算充足" : "预算不足");
            
            return Result.OK(result);
        } catch (Exception e) {
            log.error("预算检查失败", e);
            return Result.error("检查失败：" + e.getMessage());
        }
    }
    
    /**
     * 生成预算编号
     */
    private String generateBudgetNo(BmsBudget budget) {
        return String.format("BUDGET_%d%02d_%s_%s",
            budget.getBudgetYear(),
            budget.getBudgetMonth() != null ? budget.getBudgetMonth() : 0,
            budget.getBudgetType(),
            budget.getDeptCode() != null ? budget.getDeptCode() : "COMMON");
    }
}
