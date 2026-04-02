package com.base.modules.mes.service.impl;

import com.base.modules.mes.domain.BaseBom;
import com.base.modules.mes.domain.BaseBomWorkflowConfig;
import com.base.modules.mes.service.IBomWorkflowService;
import com.base.modules.wms.base.mapper.BaseBomMapper;
import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.HistoryService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.RuntimeService;
import org.activiti.engine.TaskService;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BOM 工作流 Service 业务层处理
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Service
public class BomWorkflowServiceImpl implements IBomWorkflowService {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private RepositoryService repositoryService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private BaseBomMapper baseBomMapper;

    /**
     * 发起 BOM 变更审批流程
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String startBomChangeProcess(Long bomId, String changeReason, String userId) {
        log.info("发起 BOM 变更审批流程，bomId: {}, 变更原因：{}, 发起人：{}", bomId, changeReason, userId);
        
        try {
            // 1. 查询工作流配置
            BaseBomWorkflowConfig config = getWorkflowConfig("BOM_CHANGE");
            if (config == null) {
                throw new RuntimeException("未找到 BOM 变更审批流程配置");
            }
            
            // 2. 准备流程变量
            Map<String, Object> variables = new HashMap<>();
            variables.put("bomId", bomId);
            variables.put("changeReason", changeReason);
            variables.put("applyUserId", userId);
            variables.put("businessType", "BOM_CHANGE");
            
            // 3. 查询 BOM 信息
            BaseBom queryParam = new BaseBom();
            queryParam.setBomId(bomId);
            List<BaseBom> bomList = baseBomMapper.selectBaseBomList(queryParam);
            if (bomList != null && !bomList.isEmpty()) {
                BaseBom bom = bomList.get(0);
                variables.put("bomCode", bom.getBomItemCode());
                variables.put("bomName", bom.getBomItemName());
            }
            
            // 4. 启动流程实例
            ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(
                config.getProcessKey(), 
                "BOM_CHANGE_" + bomId, 
                variables
            );
            
            log.info("BOM 变更审批流程启动成功，流程实例 ID: {}", processInstance.getId());
            return processInstance.getId();
            
        } catch (Exception e) {
            log.error("发起 BOM 变更审批流程失败", e);
            throw new RuntimeException("发起 BOM 变更审批流程失败：" + e.getMessage());
        }
    }

    /**
     * 发起版本发布审批流程
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String startVersionReleaseProcess(Long versionId, String releaseReason, String userId) {
        log.info("发起版本发布审批流程，versionId: {}, 发布原因：{}, 发起人：{}", versionId, releaseReason, userId);
        
        try {
            // 1. 查询工作流配置
            BaseBomWorkflowConfig config = getWorkflowConfig("VERSION_RELEASE");
            if (config == null) {
                throw new RuntimeException("未找到版本发布审批流程配置");
            }
            
            // 2. 准备流程变量
            Map<String, Object> variables = new HashMap<>();
            variables.put("versionId", versionId);
            variables.put("releaseReason", releaseReason);
            variables.put("applyUserId", userId);
            variables.put("businessType", "VERSION_RELEASE");
            
            // 3. 启动流程实例
            ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(
                config.getProcessKey(),
                "VERSION_RELEASE_" + versionId,
                variables
            );
            
            log.info("版本发布审批流程启动成功，流程实例 ID: {}", processInstance.getId());
            return processInstance.getId();
            
        } catch (Exception e) {
            log.error("发起版本发布审批流程失败", e);
            throw new RuntimeException("发起版本发布审批流程失败：" + e.getMessage());
        }
    }

    /**
     * 发起替代料启用审批流程
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String startSubstituteEnableProcess(Long substituteId, String enableReason, String userId) {
        log.info("发起替代料启用审批流程，substituteId: {}, 启用原因：{}, 发起人：{}", substituteId, enableReason, userId);
        
        try {
            // 1. 查询工作流配置
            BaseBomWorkflowConfig config = getWorkflowConfig("SUBSTITUTE_ENABLE");
            if (config == null) {
                throw new RuntimeException("未找到替代料启用审批流程配置");
            }
            
            // 2. 准备流程变量
            Map<String, Object> variables = new HashMap<>();
            variables.put("substituteId", substituteId);
            variables.put("enableReason", enableReason);
            variables.put("applyUserId", userId);
            variables.put("businessType", "SUBSTITUTE_ENABLE");
            
            // 3. 启动流程实例
            ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(
                config.getProcessKey(),
                "SUBSTITUTE_ENABLE_" + substituteId,
                variables
            );
            
            log.info("替代料启用审批流程启动成功，流程实例 ID: {}", processInstance.getId());
            return processInstance.getId();
            
        } catch (Exception e) {
            log.error("发起替代料启用审批流程失败", e);
            throw new RuntimeException("发起替代料启用审批流程失败：" + e.getMessage());
        }
    }

    /**
     * 审批流程
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveProcess(String taskId, Boolean approved, String comment, String userId) {
        log.info("审批流程任务，taskId: {}, 是否通过：{}, 审批意见：{}, 审批人：{}", taskId, approved, comment, userId);
        
        try {
            if (approved) {
                // 通过审批
                taskService.complete(taskId);
                log.info("任务 {} 审批通过", taskId);
            } else {
                // 驳回申请
                // 获取任务信息
                Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
                if (task != null) {
                    String processInstanceId = task.getProcessInstanceId();
                    
                    // 终止流程实例
                    runtimeService.deleteProcessInstance(processInstanceId, "审批驳回：" + comment);
                    log.info("流程实例 {} 已终止（审批驳回）", processInstanceId);
                }
            }
            
            // 添加审批意见
            if (comment != null && !comment.isEmpty()) {
                taskService.addComment(taskId, userId, comment);
            }
            
        } catch (Exception e) {
            log.error("审批流程任务失败", e);
            throw new RuntimeException("审批流程任务失败：" + e.getMessage());
        }
    }

    /**
     * 查询流程变量
     */
    @Override
    public Map<String, Object> getProcessVariables(String processInstanceId) {
        try {
            return runtimeService.getVariables(processInstanceId);
        } catch (Exception e) {
            log.error("查询流程变量失败", e);
            return new HashMap<>();
        }
    }

    /**
     * 获取工作流配置
     */
    private BaseBomWorkflowConfig getWorkflowConfig(String workflowType) {
        // TODO: 实际应从数据库查询
        // 这里返回模拟配置
        BaseBomWorkflowConfig config = new BaseBomWorkflowConfig();
        
        if ("BOM_CHANGE".equals(workflowType)) {
            config.setProcessKey("bomChangeProcess");
            config.setProcessName("BOM 变更审批流程");
            config.setApprovalLevels(2);
        } else if ("VERSION_RELEASE".equals(workflowType)) {
            config.setProcessKey("versionReleaseProcess");
            config.setProcessName("版本发布审批流程");
            config.setApprovalLevels(2);
        } else if ("SUBSTITUTE_ENABLE".equals(workflowType)) {
            config.setProcessKey("substituteEnableProcess");
            config.setProcessName("替代料启用审批流程");
            config.setApprovalLevels(1);
        }
        
        return config;
    }
}
