package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 收货复核服务
 *
 * 功能描述：仓库PDA 收货复核业务逻辑
 * - 收货复核
 * - 数据验证
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ShouhuoFuheService {

    private final IBusiTaskImService busiTaskImService;

    /**
     * 收货复核方法
     */
    public String sxShouhuoFuhe(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02();
        String query03 = apiEntity.getQuery03();
        String fuheNum = apiEntity.getQuery04();

        log.info("收货复核开始：query02={}, query03={}, fuheNum={}", query02, query03, fuheNum);

        try {
            // 1. 查询收货复核任务
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_SHOU_HUO_FU_HE);
            qwTaskIm.in(BusiTaskIm::getStackNo, Arrays.asList(query03.split(",")));
            List<BusiTaskIm> taskList = busiTaskImService.list(qwTaskIm);

            if (CollectionUtil.isEmpty(taskList)) {
                throw new RuntimeException("查询不到收货复核任务");
            }

            // 2. 验证和处理复核数量
            for (BusiTaskIm taskIm : taskList) {
                // 记录复核数量
                taskIm.setAttr5(fuheNum);
                // 更新任务状态为已完成
                taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);
                busiTaskImService.updateById(taskIm);
            }

            log.info("收货复核完成，处理任务数：{}", taskList.size());
            return "";
        } catch (Exception e) {
            log.error("收货复核失败", e);
            throw new RuntimeException("收货复核失败：" + e.getMessage());
        }
    }
}