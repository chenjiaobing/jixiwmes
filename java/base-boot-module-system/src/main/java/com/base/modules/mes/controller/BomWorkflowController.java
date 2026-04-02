package com.base.modules.mes.controller;


import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.modules.mes.service.IBomWorkflowService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * BOM 工作流管理 Controller
 * 
 * @author MES
 * @date 2026-03-28
 */
@Api(tags = "BOM 工作流管理")
@RestController
@RequestMapping("/mes/bom/workflow")
public class BomWorkflowController extends BaseController {

    @Autowired
    private IBomWorkflowService bomWorkflowService;

    /**
     * 发起 BOM 变更审批流程
     */
    @ApiOperation("发起 BOM 变更审批流程")
    @PostMapping("/change/start")
    public AjaxResult startBomChangeProcess(
            @RequestParam Long bomId,
            @RequestParam String changeReason) {
        try {
            String userId = getUsername(); // 获取当前登录用户
            String processInstanceId = bomWorkflowService.startBomChangeProcess(bomId, changeReason, userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("processInstanceId", processInstanceId);
            result.put("message", "BOM 变更审批流程已启动");
            
            return AjaxResult.success(result);
        } catch (Exception e) {
            return AjaxResult.error("发起 BOM 变更审批流程失败：" + e.getMessage());
        }
    }

    /**
     * 发起版本发布审批流程
     */
    @ApiOperation("发起版本发布审批流程")
    @PostMapping("/version/start")
    public AjaxResult startVersionReleaseProcess(
            @RequestParam Long versionId,
            @RequestParam String releaseReason) {
        try {
            String userId = getUsername();
            String processInstanceId = bomWorkflowService.startVersionReleaseProcess(versionId, releaseReason, userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("processInstanceId", processInstanceId);
            result.put("message", "版本发布审批流程已启动");
            
            return AjaxResult.success(result);
        } catch (Exception e) {
            return AjaxResult.error("发起版本发布审批流程失败：" + e.getMessage());
        }
    }

    /**
     * 发起替代料启用审批流程
     */
    @ApiOperation("发起替代料启用审批流程")
    @PostMapping("/substitute/start")
    public AjaxResult startSubstituteEnableProcess(
            @RequestParam Long substituteId,
            @RequestParam String enableReason) {
        try {
            String userId = getUsername();
            String processInstanceId = bomWorkflowService.startSubstituteEnableProcess(substituteId, enableReason, userId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("processInstanceId", processInstanceId);
            result.put("message", "替代料启用审批流程已启动");
            
            return AjaxResult.success(result);
        } catch (Exception e) {
            return AjaxResult.error("发起替代料启用审批流程失败：" + e.getMessage());
        }
    }

    /**
     * 审批流程任务
     */
    @ApiOperation("审批流程任务")
    @PostMapping("/task/approve")
    public AjaxResult approveTask(
            @RequestParam String taskId,
            @RequestParam Boolean approved,
            @RequestParam(required = false) String comment) {
        try {
            String userId = getUsername();
            bomWorkflowService.approveProcess(taskId, approved, comment, userId);
            
            String message = approved ? "审批通过" : "审批驳回";
            return AjaxResult.success(message);
        } catch (Exception e) {
            return AjaxResult.error("审批操作失败：" + e.getMessage());
        }
    }

    /**
     * 查询流程变量
     */
    @ApiOperation("查询流程变量")
    @GetMapping("/variables/{processInstanceId}")
    public AjaxResult getProcessVariables(@PathVariable String processInstanceId) {
        try {
            Map<String, Object> variables = bomWorkflowService.getProcessVariables(processInstanceId);
            return AjaxResult.success(variables);
        } catch (Exception e) {
            return AjaxResult.error("查询流程变量失败：" + e.getMessage());
        }
    }
}
