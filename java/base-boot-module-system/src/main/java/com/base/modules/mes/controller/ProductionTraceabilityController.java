package com.base.modules.mes.controller;

import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.modules.mes.domain.ProductionTraceability;
import com.base.modules.mes.service.IProductionTraceabilityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 生产追溯管理 Controller
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Api(tags = "生产追溯管理")
@RestController
@RequestMapping("/mes/production/trace")
public class ProductionTraceabilityController extends BaseController {
    
    @Autowired
    private IProductionTraceabilityService productionTraceabilityService;
    
    /**
     * 创建追溯记录
     */
    @ApiOperation("创建追溯记录")
    @PostMapping("/record/create")
    public AjaxResult createTraceRecord(@RequestBody ProductionTraceability traceability) {
        try {
            Map<String, Object> result = productionTraceabilityService.createTraceRecord(traceability);
            return AjaxResult.success((String) result.get("message"), result);
        } catch (Exception e) {
            log.error("创建追溯记录失败", e);
            return AjaxResult.error("创建追溯记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新追溯记录
     */
    @ApiOperation("更新追溯记录")
    @PostMapping("/record/update/{traceId}")
    public AjaxResult updateTraceRecord(@PathVariable Long traceId, 
                                         @RequestBody ProductionTraceability traceData) {
        try {
            Map<String, Object> result = productionTraceabilityService.updateTraceRecord(traceId, traceData);
            return AjaxResult.success((String) result.get("message"), result);
        } catch (Exception e) {
            log.error("更新追溯记录失败", e);
            return AjaxResult.error("更新追溯记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取追溯记录详情
     */
    @ApiOperation("获取追溯记录详情")
    @GetMapping("/{traceId}")
    public AjaxResult getTraceDetail(@PathVariable Long traceId) {
        try {
            ProductionTraceability trace = productionTraceabilityService.getTraceDetail(traceId);
            return AjaxResult.success(trace);
        } catch (Exception e) {
            log.error("获取追溯记录详情失败", e);
            return AjaxResult.error("获取追溯记录详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 按批次查询追溯记录
     */
    @ApiOperation("按批次查询追溯记录")
    @GetMapping("/batch/{batchCode}")
    public AjaxResult getTraceByBatch(@PathVariable String batchCode) {
        try {
            List<ProductionTraceability> traces = productionTraceabilityService.getTraceByBatch(batchCode);
            return AjaxResult.success(traces);
        } catch (Exception e) {
            log.error("按批次查询追溯记录失败", e);
            return AjaxResult.error("按批次查询追溯记录失败：" + e.getMessage());
        }
    }
    
    /**
     * 正向追溯查询
     */
    @ApiOperation("正向追溯（从原材料到成品）")
    @GetMapping("/forward")
    public AjaxResult forwardTrace(@RequestParam String materialBatch) {
        try {
            List<ProductionTraceability> results = productionTraceabilityService.forwardTrace(materialBatch);
            return AjaxResult.success(results);
        } catch (Exception e) {
            log.error("正向追溯查询失败", e);
            return AjaxResult.error("正向追溯查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 反向追溯查询
     */
    @ApiOperation("反向追溯（从成品到原材料）")
    @GetMapping("/backward")
    public AjaxResult backwardTrace(@RequestParam String productCode) {
        try {
            List<ProductionTraceability> results = productionTraceabilityService.backwardTrace(productCode);
            return AjaxResult.success(results);
        } catch (Exception e) {
            log.error("反向追溯查询失败", e);
            return AjaxResult.error("反向追溯查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 全流程追溯查询
     */
    @ApiOperation("全流程追溯查询")
    @GetMapping("/full-process")
    public AjaxResult fullProcessTrace(@RequestParam String traceCode) {
        try {
            Map<String, Object> result = productionTraceabilityService.fullProcessTrace(traceCode);
            return AjaxResult.success((String) result.get("message"), result);
        } catch (Exception e) {
            log.error("全流程追溯查询失败", e);
            return AjaxResult.error("全流程追溯查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 质量追溯分析
     */
    @ApiOperation("质量追溯分析")
    @GetMapping("/analysis/quality")
    public AjaxResult qualityTraceAnalysis(@RequestParam String startDate,
                                            @RequestParam String endDate,
                                            @RequestParam(required = false) Long productId) {
        try {
            Map<String, Object> result = productionTraceabilityService.qualityTraceAnalysis(
                startDate, endDate, productId);
            return AjaxResult.success(result);
        } catch (Exception e) {
            log.error("质量追溯分析失败", e);
            return AjaxResult.error("质量追溯分析失败：" + e.getMessage());
        }
    }
}
