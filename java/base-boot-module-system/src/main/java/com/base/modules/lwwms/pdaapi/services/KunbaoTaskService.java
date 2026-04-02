package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollectionUtil;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 捆包任务服务
 *
 * 功能描述：仓库捆包任务完成业务逻辑
 * - 任务完成确认
 * - 状态更新
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KunbaoTaskService {

    private final IBusiTaskImService busiTaskImService;

    /**
     * 捆包任务完成方法
     *
     * @param taskIms 任务列表
     * @return 空字符串
     */
    public String sxKunbaoRenwuWancheng(List<BusiTaskIm> taskIms) {
        log.info("捆包任务完成开始，任务数量：{}", taskIms.size());

        try {
            if (CollectionUtil.isEmpty(taskIms)) {
                throw new RuntimeException("任务列表为空");
            }

            // 1. 更新任务状态为已完成
            for (BusiTaskIm taskIm : taskIms) {
                // 设置完成数量为任务总数
                taskIm.setCompleteNum(taskIm.getTaskNum());
                // 更新状态为已完成
                taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);
                // 更新任务
                busiTaskImService.updateById(taskIm);
            }

            log.info("捆包任务完成，处理任务数：{}", taskIms.size());
            return "";
        } catch (Exception e) {
            log.error("捆包任务完成失败", e);
            throw new RuntimeException("捆包任务完成失败：" + e.getMessage());
        }
    }
}