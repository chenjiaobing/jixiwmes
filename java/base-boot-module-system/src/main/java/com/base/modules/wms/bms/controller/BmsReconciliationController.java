package com.base.modules.wms.bms.controller;

import com.base.common.api.vo.Result;
import com.base.modules.wms.bms.entity.BmsReconciliation;
import com.base.modules.wms.bms.service.IBmsReconciliationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 对账管理控制器
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Api(tags = "对账管理")
@RestController
@RequestMapping("/bms/api/reconcile")
@Slf4j
public class BmsReconciliationController {

    @Autowired
    private IBmsReconciliationService reconciliationService;

    /**
     * 执行自动对账
     */
    @PostMapping("/auto")
    @ApiOperation("执行自动对账")
    public Result<?> executeAutoReconciliation(
            @ApiParam("对账日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date reconDate,
            @ApiParam("对账类型") @RequestParam String reconType) {
        
        try {
            log.info("执行自动对账：date={}, type={}", reconDate, reconType);
            
            int count = reconciliationService.executeAutoReconciliation(reconDate, reconType);
            
            Map<String, Object> result = new HashMap<>();
            result.put("reconDate", reconDate);
            result.put("reconType", reconType);
            result.put("totalCount", count);
            
            return Result.OK(result);
        } catch (Exception e) {
            log.error("自动对账失败", e);
            return Result.error("对账失败：" + e.getMessage());
        }
    }

    /**
     * 处理对账差异
     */
    @PostMapping("/handle")
    @ApiOperation("处理对账差异")
    public Result<?> handleVariance(
            @ApiParam("对账 ID") @RequestParam Long reconId,
            @ApiParam("处理结果") @RequestParam String handleResult,
            @ApiParam("处理人") @RequestParam String handler) {
        
        try {
            log.info("处理对账差异：reconId={}, handler={}", reconId, handler);
            
            boolean success = reconciliationService.handleVariance(reconId, handleResult, handler);
            
            return success ? Result.OK("处理成功") : Result.error("处理失败");
        } catch (Exception e) {
            log.error("处理对账差异失败", e);
            return Result.error("处理失败：" + e.getMessage());
        }
    }

    /**
     * 查询对账记录
     */
    @GetMapping("/list")
    @ApiOperation("查询对账记录")
    public Result<?> listByDate(
            @ApiParam("对账日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date reconDate) {
        
        try {
            List<BmsReconciliation> list = reconciliationService.listByDate(reconDate);
            return Result.OK(list);
        } catch (Exception e) {
            log.error("查询对账记录失败", e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }
}
