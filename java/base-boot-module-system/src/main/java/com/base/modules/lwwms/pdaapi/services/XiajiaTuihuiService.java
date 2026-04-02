package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 下架退回服务类
 *
 * 功能描述：仓库PDA下架退回业务逻辑
 * - 下架操作
 * - 退回仓库
 * - 状态更新
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class XiajiaTuihuiService {

    @Autowired
    private IBusiTaskImService busiTaskImService;

    /**
     * 下架退回主方法
     */
    public String sxXiajiaTuihui(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02();
        String query03 = apiEntity.getQuery03();

        log.info("下架退回开始：query02={}, query03={}", query02, query03);

        try {
            // 1. 查询下架任务
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_XIA_JIA_TUI_HUI);
            qwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
            qwTaskIm.in(BusiTaskIm::getStackNo, query03.split(","));
            List<BusiTaskIm> taskList = busiTaskImService.list(qwTaskIm);

            if (CollectionUtil.isEmpty(taskList)) {
                throw new JeecgBootException("查询不到下架任务");
            }

            // 2. 更新任务状态为下架退回完成
            for (BusiTaskIm taskIm : taskList) {
                taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_WWC_EN);
                busiTaskImService.updateById(taskIm);
            }

            log.info("下架退回完成，处理任务数：{}", taskList.size());
            return "";
        } catch (Exception e) {
            log.error("下架退回失败", e);
            throw new JeecgBootException("下架退回失败：" + e.getMessage());
        }
    }
}