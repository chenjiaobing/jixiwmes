package com.base.modules.mes.controller;

import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.modules.mes.domain.QualityInspection;
import com.base.modules.mes.service.IQualityManagementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 质量管理 Controller
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Api(tags = "质量管理")
@RestController
@RequestMapping("/mes/quality")
public class QualityManagementController extends BaseController {
    
    @Autowired
    private IQualityManagementService qualityManagementService;
    
    /**
     * 创建检验单
     */
    @ApiOperation("创建检验单")
    @PostMapping("/inspection/create")
    public AjaxResult createInspection(@RequestBody QualityInspection inspection) {
        try {
            Map<String, Object> result = qualityManagementService.createInspection(inspection);
            return AjaxResult.success((String) result.get("message"), result);
        } catch (Exception e) {
            log.error("创建检验单失败", e);
            return AjaxResult.error("创建检验单失败：" + e.getMessage());
        }
    }
    
    /**
     * 执行检验
     */
    @ApiOperation("执行检验")
    @PostMapping("/inspection/perform")
    public AjaxResult performInspection(@RequestParam Long inspectionId, 
                                         @RequestBody QualityInspection inspectionData) {
        try {
            Map<String, Object> result = qualityManagementService.performInspection(inspectionId, inspectionData);
            return AjaxResult.success((String) result.get("message"), result);
        } catch (Exception e) {
            log.error("执行检验失败", e);
            return AjaxResult.error("执行检验失败：" + e.getMessage());
        }
    }
    
    /**
     * 审核检验单
     */
    @ApiOperation("审核检验单")
    @PostMapping("/inspection/approve")
    public AjaxResult approveInspection(@RequestParam Long inspectionId,
                                         @RequestParam String approvalResult,
                                         @RequestParam(required = false) String remark) {
        try {
            Map<String, Object> result = qualityManagementService.approveInspection(
                inspectionId, approvalResult, remark);
            return AjaxResult.success((String) result.get("message"), result);
        } catch (Exception e) {
            log.error("审核失败", e);
            return AjaxResult.error("审核失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取检验单详情
     */
    @ApiOperation("获取检验单详情")
    @GetMapping("/inspection/{inspectionId}")
    public AjaxResult getInspectionDetail(@PathVariable Long inspectionId) {
        try {
            QualityInspection inspection = qualityManagementService.getInspectionDetail(inspectionId);
            return AjaxResult.success(inspection);
        } catch (Exception e) {
            log.error("获取检验单详情失败", e);
            return AjaxResult.error("获取检验单详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取待检验列表
     */
    @ApiOperation("获取待检验列表")
    @GetMapping("/inspection/pending/{workorderId}")
    public AjaxResult getPendingInspections(@PathVariable Long workorderId) {
        try {
            List<QualityInspection> inspections = qualityManagementService.getPendingInspections(workorderId);
            return AjaxResult.success(inspections);
        } catch (Exception e) {
            log.error("获取待检验列表失败", e);
            return AjaxResult.error("获取待检验列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 质量统计分析
     */
    @ApiOperation("质量统计分析")
    @GetMapping("/analysis/statistics")
    public AjaxResult qualityStatisticsAnalysis(@RequestParam String startDate,
                                                 @RequestParam String endDate,
                                                 @RequestParam(required = false) Long productId) {
        try {
            Map<String, Object> result = qualityManagementService.qualityStatisticsAnalysis(
                startDate, endDate, productId);
            return AjaxResult.success(result);
        } catch (Exception e) {
            log.error("质量统计分析失败", e);
            return AjaxResult.error("质量统计分析失败：" + e.getMessage());
        }
    }
    
    /**
     * 不合格品处理
     */
    @ApiOperation("不合格品处理")
    @PostMapping("/inspection/handle-unqualified")
    public AjaxResult handleUnqualifiedProduct(@RequestParam Long inspectionId,
                                                @RequestParam String handlingMethod,
                                                @RequestParam(required = false) String remark) {
        try {
            Map<String, Object> result = qualityManagementService.handleUnqualifiedProduct(
                inspectionId, handlingMethod, remark);
            return AjaxResult.success((String) result.get("message"), result);
        } catch (Exception e) {
            log.error("不合格品处理失败", e);
            return AjaxResult.error("不合格品处理失败：" + e.getMessage());
        }
    }
    
    /**
     * 质量追溯查询
     */
    @ApiOperation("质量追溯查询")
    @GetMapping("/trace/history")
    public AjaxResult traceQualityHistory(@RequestParam Long productId,
                                           @RequestParam String startDate,
                                           @RequestParam String endDate) {
        try {
            List<QualityInspection> inspections = qualityManagementService.traceQualityHistory(
                productId, startDate, endDate);
            return AjaxResult.success(inspections);
        } catch (Exception e) {
            log.error("质量追溯查询失败", e);
            return AjaxResult.error("质量追溯查询失败：" + e.getMessage());
        }
    }
}
