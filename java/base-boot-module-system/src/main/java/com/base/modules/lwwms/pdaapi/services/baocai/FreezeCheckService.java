package com.base.modules.lwwms.pdaapi.services.baocai;

import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiStockFreezeService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 冻结检查服务类
 *
 * 功能描述：检查库存冻结状态
 * - 验证任务是否被冻结
 * - 批量检查多个任务
 * - 提供友好的错误信息
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class FreezeCheckService {

    @Autowired
    private IBusiStockFreezeService stockFreezeService;

    /**
     * 检查任务列表的冻结状态
     *
     * @param taskList 任务列表
     * @throws JeecgBootException 当有任务被冻结时抛出异常
     */
    public void checkFreezeStatus(List<BusiTaskIm> taskList) {
        if (taskList == null || taskList.isEmpty()) {
            return;
        }

        log.debug("开始检查冻结状态，任务数：{}", taskList.size());

        for (BusiTaskIm task : taskList) {
            checkSingleTaskFreeze(task);
        }

        log.debug("冻结检查完成，所有任务均未冻结");
    }

    /**
     * 检查单个任务的冻结状态
     */
    private void checkSingleTaskFreeze(BusiTaskIm task) {
        String stackNo = task.getStackNo();

        try {
            boolean isFrozen = stockFreezeService.checkStockFreeze(stackNo);

            if (isFrozen) {
                throw new JeecgBootException(stackNo + " 该叉板已冻结，不允许捆包!");
            }

            log.trace("任务{}未冻结", stackNo);
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("检查冻结状态失败：stackNo={}", stackNo, e);
        }
    }

    /**
     * 检查是否有冻结任务（返回布尔值版本）
     *
     * @param taskList 任务列表
     * @return true-有冻结任务，false-无冻结任务
     */
    public boolean hasFrozenTasks(List<BusiTaskIm> taskList) {
        if (taskList == null || taskList.isEmpty()) {
            return false;
        }

        for (BusiTaskIm task : taskList) {
            if (isTaskFrozen(task)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查单个任务是否冻结
     */
    private boolean isTaskFrozen(BusiTaskIm task) {
        try {
            return stockFreezeService.checkStockFreeze(task.getStackNo());
        } catch (Exception e) {
            log.warn("检查冻结状态异常：stackNo={}", task.getStackNo(), e);
            return false;
        }
    }
}