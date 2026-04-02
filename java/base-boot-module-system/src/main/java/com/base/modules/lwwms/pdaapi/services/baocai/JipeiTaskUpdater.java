package com.base.modules.lwwms.pdaapi.services.baocai;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 集配任务更新服务�?
 * 
 * 功能描述：更新集配任务信�?
 * - 查询集配任务
 * - 更新库位信息
 * - 设置区域类型
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class JipeiTaskUpdater {

    @Autowired
    private IBusiTaskImService busiTaskImService;

    /**
     * 更新集配任务到目标库�?
     * 
     * @param stackNo 箱号
     * @param warehouseCode 仓库编号
     * @param targetBinNo 目标库位�?
     * @return 更新后的任务
     */
    public BusiTaskIm updateJipeiTask(String stackNo, String warehouseCode, String targetBinNo) {
        // 1. 查询集配任务
        BusiTaskIm task = queryJipeiTask(stackNo, warehouseCode);
        
        if (task == null) {
            log.warn("未找到集配任务：stackNo={}, warehouseCode={}", stackNo, warehouseCode);
            return null;
        }

        // 2. 更新任务信息
        updateTaskLocation(task, targetBinNo, warehouseCode);
        
        // 3. 保存更新
        busiTaskImService.updateById(task);
        log.info("集配任务更新完成：taskId={}, binNo={}", task.getId(), targetBinNo);
        
        return task;
    }

    /**
     * 查询集配任务
     */
    private BusiTaskIm queryJipeiTask(String stackNo, String warehouseCode) {
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.eq(BusiTaskIm::getStackNo, stackNo);
        qwTask.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        qwTask.eq(BusiTaskIm::getWarehouseCode, warehouseCode);
        qwTask.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
        
        BusiTaskIm task = busiTaskImService.getOne(qwTask, false);
        log.debug("查询集配任务：stackNo={}, warehouseCode={}, found={}", 
                  stackNo, warehouseCode, task != null);
        
        return task;
    }

    /**
     * 更新任务库位信息
     */
    private void updateTaskLocation(BusiTaskIm task, String targetBinNo, String warehouseCode) {
        // 设置目标库位
        task.setSourceStorage(targetBinNo);
        task.setTarStorage(targetBinNo);
        
        // 根据仓库类型设置区域
        if ("PMZ".equals(warehouseCode)) {
            // 产业移动到待捆包�?
            task.setAttr2(CommonConstantLW.SX_DAI_KUN_BAO_QU);
            task.setSourceType("700");
            task.setTarType("700");
        } else {
            // 车载/PWD 移动到装车区
            task.setAttr2(CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
            task.setSourceType("800");
            task.setTarType("800");
        }
        
        log.debug("更新任务库位：taskId={}, from={}, to={}", 
                  task.getId(), task.getSourceStorage(), targetBinNo);
    }

    /**
     * 批量更新集配任务
     */
    public void updateBatchJipeiTasks(java.util.List<BusiTaskIm> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            log.warn("没有需要更新的集配任务");
            return;
        }

        busiTaskImService.updateBatchById(tasks);
        log.info("批量更新集配任务完成：count={}", tasks.size());
    }
}
