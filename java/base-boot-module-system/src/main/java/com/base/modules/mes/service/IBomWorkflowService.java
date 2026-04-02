package com.base.modules.mes.service;

import java.util.Map;

/**
 * BOM 工作流 Service 接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface IBomWorkflowService {

    /**
     * 发起 BOM 变更审批流程
     * @param bomId BOM ID
     * @param changeReason 变更原因
     * @param userId 发起人 ID
     * @return 流程实例 ID
     */
    String startBomChangeProcess(Long bomId, String changeReason, String userId);

    /**
     * 发起版本发布审批流程
     * @param versionId 版本 ID
     * @param releaseReason 发布原因
     * @param userId 发起人 ID
     * @return 流程实例 ID
     */
    String startVersionReleaseProcess(Long versionId, String releaseReason, String userId);

    /**
     * 发起替代料启用审批流程
     * @param substituteId 替代料 ID
     * @param enableReason 启用原因
     * @param userId 发起人 ID
     * @return 流程实例 ID
     */
    String startSubstituteEnableProcess(Long substituteId, String enableReason, String userId);

    /**
     * 审批流程
     * @param taskId 任务 ID
     * @param approved 是否通过
     * @param comment 审批意见
     * @param userId 审批人 ID
     */
    void approveProcess(String taskId, Boolean approved, String comment, String userId);

    /**
     * 查询流程变量
     * @param processInstanceId 流程实例 ID
     * @return 流程变量
     */
    Map<String, Object> getProcessVariables(String processInstanceId);

    /**
     * 获取当前待办任务列表
     * @param userId 用户 ID
     * @return 待办任务列表
     */
    // TODO: 需要返回 Task 对象列表
}
