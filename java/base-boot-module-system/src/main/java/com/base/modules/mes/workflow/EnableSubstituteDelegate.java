package com.base.modules.mes.workflow;

import lombok.extern.slf4j.Slf4j;
import org.activiti.engine.delegate.DelegateExecution;
import org.activiti.engine.delegate.JavaDelegate;
import org.springframework.stereotype.Component;

/**
 * 替代料启用服务任务委托类
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Component
public class EnableSubstituteDelegate implements JavaDelegate {

    /**
     * 执行替代料启用逻辑
     */
    @Override
    public void execute(DelegateExecution execution) {
        log.info("========== 开始执行替代料启用 ==========");
        
        try {
            // 获取流程变量
            Long substituteId = (Long) execution.getVariable("substituteId");
            String enableReason = (String) execution.getVariable("enableReason");
            
            log.info("替代料 ID: {}", substituteId);
            log.info("启用原因：{}", enableReason);
            
            // TODO: 实际业务逻辑
            // 1. 更新替代料状态为已启用
            // 2. 记录启用时间
            // 3. 通知相关人员
            
            execution.setVariable("enableStatus", "SUCCESS");
            execution.setVariable("enableTime", new java.util.Date());
            
            log.info("========== 替代料启用完成 ==========");
            
        } catch (Exception e) {
            log.error("替代料启用失败", e);
            execution.setVariable("enableStatus", "FAILED");
            throw new RuntimeException("替代料启用失败：" + e.getMessage());
        }
    }
}
