package com.base.modules.wms.bms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.modules.wms.bms.entity.BmsAllocation;
import com.base.modules.wms.bms.service.IBmsAllocationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import lombok.var;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 成本分摊管理控制器
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Api(tags = "成本分摊管理")
@RestController
@RequestMapping("/bms/api/allocation")
@Slf4j
public class BmsAllocationController {

    @Autowired
    private IBmsAllocationService allocationService;

    /**
     * 执行费用分摊
     */
    @PostMapping("/execute")
    @ApiOperation("执行费用分摊")
    public Result<?> executeAllocation(
            @ApiParam("规则 ID") @RequestParam Long ruleId,
            @ApiParam("分摊日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date allocDate,
            @ApiParam("待分摊总额") @RequestParam BigDecimal totalAmount) {
        
        try {
            log.info("执行费用分摊：ruleId={}, date={}, amount={}", ruleId, allocDate, totalAmount);
            
            List<BmsAllocation> allocations = allocationService.executeAllocation(ruleId, allocDate, totalAmount);
            
            Map<String, Object> result = new HashMap<>();
            result.put("totalCount", allocations.size());
            result.put("totalAmount", totalAmount);
            result.put("allocations", allocations);
            
            return Result.OK(result);
        } catch (Exception e) {
            log.error("执行费用分摊失败", e);
            return Result.error("执行失败：" + e.getMessage());
        }
    }

    /**
     * 查询分摊明细列表
     */
    @GetMapping("/list")
    @ApiOperation("查询分摊明细列表")
    public Result<?> list(
            @ApiParam("规则 ID") @RequestParam(required = false) Long ruleId,
            @ApiParam("分摊日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date allocDate,
            @ApiParam("成本对象编号") @RequestParam(required = false) String costObjNo,
            @ApiParam(value = "当前页", defaultValue = "1") @RequestParam(defaultValue = "1") Integer current,
            @ApiParam(value = "每页数量", defaultValue = "10") @RequestParam(defaultValue = "10") Integer size) {
        
        try {
            QueryWrapper<BmsAllocation> queryWrapper = new QueryWrapper<>();
            
            if (ruleId != null) {
                queryWrapper.eq("rule_id", ruleId);
            }
            if (allocDate != null) {
                queryWrapper.eq("alloc_date", allocDate);
            }
            if (costObjNo != null && !costObjNo.isEmpty()) {
                queryWrapper.eq("cost_obj_no", costObjNo);
            }
            
            Page<BmsAllocation> page = new Page<>(current, size);
            var pageResult = allocationService.page(page, queryWrapper);
            
            return Result.OK(pageResult);
        } catch (Exception e) {
            log.error("查询分摊明细失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}
