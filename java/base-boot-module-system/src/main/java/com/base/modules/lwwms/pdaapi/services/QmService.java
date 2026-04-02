package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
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
 * 质量管理服务
 *
 * 功能描述：仓库PDA 质量管理业务逻辑
 * - 质量检验
 * - 质量判定
 * - 状态更新
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QmService {

    private final IBusiTaskImService busiTaskImService;

    /**
     * 质量管理主方法
     */
    public void qmsave(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02();
        String query03 = apiEntity.getQuery03();
        String qualityStatus = apiEntity.getQuery04();

        log.info("质量管理开始：query02={}, query03={}, qualityStatus={}", query02, query03, qualityStatus);

        try {
            // 1. 查询任务
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getAttr2, CommonConstant.SX_ZHI_LIANG_JIAN_YAN);
            qwTaskIm.in(BusiTaskIm::getStackNo, Arrays.asList(query03.split(",")));
            List<BusiTaskIm> taskList = busiTaskImService.list(qwTaskIm);

            if (taskList.isEmpty()) {
                throw new RuntimeException("查询不到质量管理任务");
            }

            // 2. 更新质量状态
            for (BusiTaskIm taskIm : taskList) {
                taskIm.setAttr4(qualityStatus);
                busiTaskImService.updateById(taskIm);
            }

            log.info("质量管理完成，处理任务数：{}", taskList.size());
        } catch (Exception e) {
            log.error("质量管理失败", e);
            throw new RuntimeException("质量管理失败：" + e.getMessage());
        }
    }

    /**
     * 质量判定方法
     */
    public void qcpd(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02();
        String query03 = apiEntity.getQuery03();
        String qcResult = apiEntity.getQuery04();
        String qcRemark = apiEntity.getQuery05();

        log.info("质量判定开始：query02={}, query03={}, qcResult={}", query02, query03, qcResult);

        try {
            // 1. 查询任务
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_ZHI_LIANG_PAN_DING);
            qwTaskIm.in(BusiTaskIm::getStackNo, Arrays.asList(query03.split(",")));
            List<BusiTaskIm> taskList = busiTaskImService.list(qwTaskIm);

            if (taskList.isEmpty()) {
                throw new RuntimeException("查询不到质量判定任务");
            }

            // 2. 更新 QC 判定结果
            for (BusiTaskIm taskIm : taskList) {
                taskIm.setAttr5(qcResult);
                if (StrUtil.isNotEmpty(qcRemark)) {
                    taskIm.setRemark(qcRemark);
                }

                // 根据判定结果更新任务状态
                if ("PASS".equals(qcResult)) {
                    taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);
                } else if ("REJECT".equals(qcResult)) {
                    taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_WWC_EN);
                }

                busiTaskImService.updateById(taskIm);
            }

            log.info("质量判定完成，处理任务数：{}", taskList.size());
        } catch (Exception e) {
            log.error("质量判定失败", e);
            throw new RuntimeException("质量判定失败：" + e.getMessage());
        }
    }
}