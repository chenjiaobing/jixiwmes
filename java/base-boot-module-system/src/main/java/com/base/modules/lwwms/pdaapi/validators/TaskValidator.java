package com.base.modules.lwwms.pdaapi.validators;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 任务验证器
 * 从 LWWmsCheckUtil 拆分而来
 * 
 * 功能说明：
 * - 任务单号验证
 * - 任务状态检查
 * - 任务类型验证
 * - 任务可用性检查
 */
@Slf4j
@Component
public class TaskValidator {

    @Autowired
    private IBusiTaskImService busiTaskImService;
    
    /**
     * 执行验证
     * @param apiEntity API 实体
     * @param login 登录用户
     * @return 错误消息，空表示验证通过
     */
    public String validate(ApiEntity apiEntity, LoginUser login) {
        try {
            // 1. 获取任务相关参数
            String query01 = apiEntity.getQuery01(); // 任务类型
            String query27 = apiEntity.getQuery27(); // 任务单号/箱号
            
            if (StrUtil.isBlank(query27)) {
                log.warn("任务单号为空");
                return "T001(001): 任务单号不能为空";
            }
            
            // 2. 检查任务是否存在
            String result = checkTaskExists(query27);
            if (StrUtil.isNotEmpty(result)) {
                return result;
            }
            
            // 3. 任务状态检查（如果需要）
            if (shouldCheckTaskStatus(apiEntity)) {
                String statusResult = checkTaskStatus(query27);
                if (StrUtil.isNotEmpty(statusResult)) {
                    return statusResult;
                }
            }
            
            // 4. 任务类型验证（如果需要）
            if (shouldCheckTaskType(apiEntity)) {
                String typeResult = checkTaskType(query27, query01);
                if (StrUtil.isNotEmpty(typeResult)) {
                    return typeResult;
                }
            }
            
            // 5. 任务可用性检查（如果需要）
            if (shouldCheckTaskAvailable(apiEntity)) {
                String availableResult = checkTaskAvailable(query27);
                if (StrUtil.isNotEmpty(availableResult)) {
                    return availableResult;
                }
            }
            
            log.debug("任务验证通过：taskNo={}", query27);
            return "";
            
        } catch (JeecgBootException e) {
            log.error("业务验证异常：{}", e.getMessage());
            return e.getMessage();
        } catch (Exception e) {
            log.error("系统异常", e);
            return "T001(999): 系统异常：" + e.getMessage();
        }
    }
    
    /**
     * 检查任务是否存在
     * @param taskNo 任务单号
     * @return 错误消息，空表示存在
     */
    private String checkTaskExists(String taskNo) {
        LambdaQueryWrapper<BusiTaskIm> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BusiTaskIm::getTaskNo, taskNo);
        
        List<BusiTaskIm> taskList = busiTaskImService.list(queryWrapper);
        
        if (taskList == null || taskList.isEmpty()) {
            log.warn("任务不存在：{}", taskNo);
            return String.format("T001(002): 任务%s 不存在！", taskNo);
        }
        
        return "";
    }
    
    /**
     * 检查任务状态
     * @param taskNo 任务单号
     * @return 错误消息，空表示状态正常
     */
    private String checkTaskStatus(String taskNo) {
        LambdaQueryWrapper<BusiTaskIm> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BusiTaskIm::getTaskNo, taskNo);
        
        List<BusiTaskIm> taskList = busiTaskImService.list(queryWrapper);
        
        if (taskList != null && !taskList.isEmpty()) {
            BusiTaskIm task = taskList.get(0);
            String taskStatus = task.getTaskStatus();
            
            // 检查任务是否已完成
            if (CommonConstantLW.TASK_STATUS_YWC_EN.equals(taskStatus)) {
                log.warn("任务已完成：taskNo={}, status={}", taskNo, taskStatus);
                return String.format("T001(003): 任务%s 已完成，不允许重复操作！", taskNo);
            }
            
            // 检查任务是否被取消（使用正确的常量）
            if ("qx".equals(taskStatus) || "cancelled".equalsIgnoreCase(taskStatus)) {
                log.warn("任务已取消：taskNo={}, status={}", taskNo, taskStatus);
                return String.format("T001(004): 任务%s 已取消，不允许操作！", taskNo);
            }
        }
        
        return "";
    }
    
    /**
     * 检查任务类型
     * @param taskNo 任务单号
     * @param expectedType 期望的任务类型
     * @return 错误消息，空表示类型匹配
     */
    private String checkTaskType(String taskNo, String expectedType) {
        if (StrUtil.isBlank(expectedType)) {
            log.warn("任务类型为空");
            return "T001(005): 任务类型不能为空";
        }
        
        LambdaQueryWrapper<BusiTaskIm> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BusiTaskIm::getTaskNo, taskNo);
        
        List<BusiTaskIm> taskList = busiTaskImService.list(queryWrapper);
        
        if (taskList != null && !taskList.isEmpty()) {
            BusiTaskIm task = taskList.get(0);
            String actualType = task.getTaskType();
            
            if (!expectedType.equals(actualType)) {
                log.warn("任务类型不匹配：taskNo={}, 期望={}, 实际={}", taskNo, expectedType, actualType);
                return String.format("T001(006): 任务%s 类型不匹配，期望%s，实际%s！", taskNo, expectedType, actualType);
            }
        }
        
        return "";
    }
    
    /**
     * 检查任务可用性
     * @param taskNo 任务单号
     * @return 错误消息，空表示可用
     */
    private String checkTaskAvailable(String taskNo) {
        // TODO: 需要检查任务是否可用
        // 例如：检查任务是否被锁定、是否有其他处理中等
        
        // 当前暂时返回可用
        log.debug("检查任务可用性：taskNo={}, 结果=可用 (临时实现)", taskNo);
        return "";
    }
    
    /**
     * 是否需要检查任务状态
     * @param apiEntity API 实体
     * @return true-需要检查，false-不需要检查
     */
    private boolean shouldCheckTaskStatus(ApiEntity apiEntity) {
        // 默认检查，可根据 listType 或其他参数决定
        return true;
    }
    
    /**
     * 是否需要检查任务类型
     * @param apiEntity API 实体
     * @return true-需要检查，false-不需要检查
     */
    private boolean shouldCheckTaskType(ApiEntity apiEntity) {
        // 默认检查，可根据 listType 或其他参数决定
        return true;
    }
    
    /**
     * 是否需要检查任务可用性
     * @param apiEntity API 实体
     * @return true-需要检查，false-不需要检查
     */
    private boolean shouldCheckTaskAvailable(ApiEntity apiEntity) {
        // 默认不检查，可根据 listType 或其他参数决定
        return false;
    }
}
