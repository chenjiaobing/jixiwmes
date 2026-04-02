package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * IM 相关服务
 *
 * 功能描述：仓库 IM 相关业务逻辑
 * - IM 操作
 * - 状态更新
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class ImService {

    private static final String TASK_STATUS_JXZ = "JXZ"; // 进行中
    private static final String TASK_STATUS_YJQ =  "YJQ"; // 已暂停
    private static final String TASK_STATUS_YQX =  "YQX"; // 已取消
    private static final String SX_IM_CAU_ZUO = "SX_IM_CAU_ZUO"; // IM 操作标识
    @Autowired
    private IBusiTaskImService busiTaskImService;

    /**
     * IM 操作方法
     */
    public void imAct(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 任务号/箱号
        String action = apiEntity.getQuery04();  // 操作类型

        log.info("IM 操作开始：query02={}, query03={}, action={}", query02, query03, action);

        try {
            // 1. 查询 IM 任务
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getAttr2, SX_IM_CAU_ZUO);
            qwTaskIm.in(BusiTaskIm::getStackNo, query03.split(","));
            List<BusiTaskIm> taskList = busiTaskImService.list(qwTaskIm);

            if (CollectionUtil.isEmpty(taskList)) {
                throw new RuntimeException("查询不到 IM 任务");
            }

            // 2. 根据操作类型处理
            for (BusiTaskIm taskIm : taskList) {
                if ("START".equals(action)) {
                    // 开始操作
                    taskIm.setTaskStatus(TASK_STATUS_JXZ);
                } else if ("PAUSE".equals(action)) {
                    // 暂停操作
                    taskIm.setTaskStatus(TASK_STATUS_YJQ);
                } else if ("RESUME".equals(action)) {
                    // 恢复操作
                    taskIm.setTaskStatus(TASK_STATUS_JXZ);
                } else if ("CANCEL".equals(action)) {
                    // 取消操作
                    taskIm.setTaskStatus(TASK_STATUS_YQX);
                }
                busiTaskImService.updateById(taskIm);
            }

            log.info("IM 操作完成，处理任务数：{}", taskList.size());
        } catch (Exception e) {
            log.error("IM 操作失败", e);
            throw new RuntimeException("IM 操作失败：" + e.getMessage());
        }
    }
}
