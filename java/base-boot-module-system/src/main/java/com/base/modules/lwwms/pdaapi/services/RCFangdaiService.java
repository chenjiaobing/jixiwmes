package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * RCF 放回服务
 * 功能说明：仓库RCF放回业务
 * - 查询待装车任务
 * - 更新任务属性
 * - 批量处理
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RCFangdaiService {

    private final IBusiTaskImService busiTaskImService;

    /**
     * RCF 放回
     */
    public String rcfFangdai(ApiEntity apiEntity) {
        String stackNo = apiEntity.getQuery03();
        String warehouseCode = apiEntity.getQuery04();

        log.info("开始RCF放回：stackNo={}, warehouseCode={}", stackNo, warehouseCode);

        try {
            // 1. 查询待装车任务
            List<BusiTaskIm> tasks = queryWaitingZhuangcheTasks(stackNo);

            if (CollUtil.isEmpty(tasks)) {
                throw new JeecgBootException("T001(160):未查询到任务信息");
            }

            // 2. 获取批次号
            BusiTaskIm firstTask = tasks.get(0);
            String imBatchNo = firstTask.getImBatchNo();

            // 3. 查询同批次所有待装车任务
            List<BusiTaskIm> sameBatchTasks = querySameBatchTasks(imBatchNo);

            // 4. 批量更新任务属性
            updateTaskAttributes(sameBatchTasks);

            log.info("RCF放回完成");
            return "RCF放回成功";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("RCF放回失败", e);
            throw new JeecgBootException("T001(161):RCF放回失败：" + e.getMessage());
        }
    }

    /**
     * 查询待装车任务
     */
    private List<BusiTaskIm> queryWaitingZhuangcheTasks(String stackNo) {
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getStackNo, stackNo);
        wrapper.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        wrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
        wrapper.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);

        List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);
        log.info("查询到{}条待装车任务", tasks.size());
        return tasks;
    }

    /**
     * 查询同批次所有待装车任务
     */
    private List<BusiTaskIm> querySameBatchTasks(String imBatchNo) {
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getImBatchNo, imBatchNo);
        wrapper.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        wrapper.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
        wrapper.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);

        List<BusiTaskIm> tasks = busiTaskImService.list(wrapper);
        log.info("查询到{}条同批次待装车任务", tasks.size());
        return tasks;
    }

    /**
     * 批量更新任务属性
     */
    private void updateTaskAttributes(List<BusiTaskIm> tasks) {
        for (BusiTaskIm task : tasks) {
            task.setAttr7("1");
        }
        // 批量更新
        busiTaskImService.updateBatchById(tasks);
        log.info("批量更新任务属性完成，共{}条记录", tasks.size());
    }
}