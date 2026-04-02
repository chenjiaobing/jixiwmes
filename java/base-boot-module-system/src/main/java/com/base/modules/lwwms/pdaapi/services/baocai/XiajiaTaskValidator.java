package com.base.modules.lwwms.pdaapi.services.baocai;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 下架任务验证器
 * 
 * 功能描述：验证下架任务的合法性和完整性
 * - 验证任务是否存在
 * - 验证任务状态
 * - 验证仓库类型
 * - 验证序列号
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Component
public class XiajiaTaskValidator {

    @Autowired
    private IBusiTaskImService busiTaskImService;

    /**
     * 验证下架任务（非 PMZ 仓库）
     * 
     * @param stackNos 箱码列表（逗号分隔）
     * @param warehouseCode 仓库编号
     * @return 验证通过的任务列表
     */
    public List<BusiTaskIm> validateForNonPMZ(String stackNos, String warehouseCode) {
        List<String> stackNoList = Arrays.asList(stackNos.split(","));
        
        // 1. 查询待发料任务
        LambdaQueryWrapper<BusiTaskIm> qwTask = buildQueryForFaliaoTasks(stackNoList, warehouseCode);
        List<BusiTaskIm> taskList = busiTaskImService.list(qwTask);
        
        // 2. 验证任务存在性
        if (CollUtil.isEmpty(taskList)) {
            throw new JeecgBootException("T001(132):任务查询不到");
        }
        
        // 3. 获取第一个任务用于 OM 单验证
        BusiTaskIm firstTask = taskList.get(0);
        
        // 3. 验证 OM 单（在 SackCodeCalculator 中处理）
        log.info("验证通过，找到任务数：{}", taskList.size());
        
        return taskList;
    }

    /**
     * 验证下架任务（通用版本）
     * 
     * @param stackNos 箱码列表（逗号分隔）
     * @param expressNo 柜号
     * @param warehouseCode 仓库编号
     * @return 验证通过的任务列表
     */
    public List<BusiTaskIm> validateWithExpressNo(String stackNos, String expressNo, String warehouseCode) {
        List<String> stackNoList = Arrays.asList(stackNos.split(","));
        
        // 1. 构建查询条件
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.in(BusiTaskIm::getStackNo, stackNoList);
        qwTask.eq(BusiTaskIm::getExpressNo, expressNo);
        qwTask.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        qwTask.eq(BusiTaskIm::getWarehouseCode, warehouseCode);
        qwTask.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);
        
        // 2. 查询任务
        List<BusiTaskIm> taskList = busiTaskImService.list(qwTask);
        
        // 3. 验证任务存在性
        if (CollUtil.isEmpty(taskList)) {
            throw new JeecgBootException("T001(134):查询不到任务信息");
        }
        
        log.info("验证通过，找到任务数：{}, 柜号:{}", taskList.size(), expressNo);
        
        return taskList;
    }

    /**
     * 验证序列号（仅 PMZ 仓库）
     * 
     * @param serialNumbers 序列号字符串
     * @throws JeecgBootException 当序列号为空时抛出异常
     */
    public void validateSerialNumbersForPMZ(String serialNumbers) {
        if (StrUtil.isEmpty(serialNumbers)) {
            throw new JeecgBootException("T001(133):序列号为空");
        }
        log.debug("PMZ 仓库序列号验证通过：{}", serialNumbers);
    }

    /**
     * 构建待发料任务查询条件
     */
    private LambdaQueryWrapper<BusiTaskIm> buildQueryForFaliaoTasks(List<String> stackNoList, String warehouseCode) {
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.in(BusiTaskIm::getStackNo, stackNoList);
        qwTask.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        qwTask.eq(BusiTaskIm::getWarehouseCode, warehouseCode);
        qwTask.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);
        return qwTask;
    }
}
