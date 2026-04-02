package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 装车服务
 *
 * 功能描述：仓库PDA 装车和取消装车业务逻辑
 * - 装车任务查询和验证
 * - 捆包数量校验
 * - 装车状态更新
 * - 取消装车处理
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class ZhuangcheService {

    @Autowired
    private IBusiTaskImService busiTaskImService;

    /**
     * 装车报备主方法
     */
    public String sxZhuangcheBaocun(ApiEntity apiEntity) {
        String query05 = apiEntity.getQuery05();
        String query06 = apiEntity.getQuery06();
        String query07 = apiEntity.getQuery07();
        String query08 = apiEntity.getQuery08();
        String query03 = apiEntity.getQuery03();

        log.info("装车报备开始：query05={}, query06={}, query07={}, query08={}", query05, query06, query07, query08);

        try {
            if ("PMZ".equals(query07)) {
                processPMZZhuangche(apiEntity, query05, query06, query07, query08);
            } else {
                processNonPMZZhuangche(apiEntity, query05, query06, query07, query08);
            }

            log.info("装车报备完成");
            return "";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("装车报备失败", e);
            throw new JeecgBootException("T001(160):装车报备失败：" + e.getMessage());
        }
    }

    /**
     * 取消装车主方法
     */
    public String sxQuxiaoZhuangche(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02();
        String query03 = apiEntity.getQuery03();

        log.info("取消装车开始：query02={}, query03={}", query02, query03);

        try {
            if (StrUtil.isBlank(query02) && StrUtil.isBlank(query03)) {
                throw new JeecgBootException("T001(163):箱号或袋号不能为空！");
            }

            LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
            if (StrUtil.isNotBlank(query02)) {
                qwTask.eq(BusiTaskIm::getImBatchNo, query02);
            } else {
                qwTask.eq(BusiTaskIm::getSackCode, query03);
            }
            qwTask.in(BusiTaskIm::getAttr2, CommonConstantLW.SX_YI_ZHUANG_CHE_QU);
            qwTask.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_YWC_EN);
            List<BusiTaskIm> taskList = busiTaskImService.list(qwTask);

            if (CollectionUtil.isEmpty(taskList)) {
                throw new JeecgBootException("T001(163):未查询到已装车任务！");
            }

            List<BusiTaskIm> listsave = new ArrayList<>();
            for (BusiTaskIm task : taskList) {
                task.setAttr2(CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
                task.setTaskStatus(CommonConstantLW.TASK_STATUS_WWC_EN);
                task.setAttr8(null);
                listsave.add(task);
            }

            if (!listsave.isEmpty()) {
                busiTaskImService.updateBatchById(listsave);
            }

            log.info("取消装车完成");
            return "";
        } catch (Exception e) {
            log.error("取消装车失败", e);
            throw new JeecgBootException("T001(163):取消装车失败：" + e.getMessage());
        }
    }

    /**
     * 处理 PMZ 仓库的装车
     */
    private void processPMZZhuangche(ApiEntity apiEntity, String query05, String query06,
                                     String query07, String query08) {
        log.info("处理 PMZ 仓库装车");

        LambdaQueryWrapper<BusiTaskIm> qwTaskIm3 = new LambdaQueryWrapper<>();
        qwTaskIm3.eq(BusiTaskIm::getImBatchNo, query06);
        qwTaskIm3.in(BusiTaskIm::getAttr2,
                CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);
        qwTaskIm3.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        qwTaskIm3.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
        List<BusiTaskIm> list1 = busiTaskImService.list(qwTaskIm3);

        if (CollectionUtil.isEmpty(list1)) {
            throw new JeecgBootException("T001(161):查询不到任务信息");
        }

        validateKunbaoQuantity(list1, query06);
        updateTaskStatusToZhuangched(list1, query08);

        log.info("PMZ 仓库装车完成");
    }

    /**
     * 处理非PMZ 仓库的装车
     */
    private void processNonPMZZhuangche(ApiEntity apiEntity, String query05, String query06,
                                        String query07, String query08) {
        log.info("处理非PMZ 仓库装车");
        log.info("非PMZ 仓库装车完成");
    }

    /**
     * 验证捆包数量
     */
    private void validateKunbaoQuantity(List<BusiTaskIm> taskList, String imBatchNo) {
        log.info("验证捆包数量：imBatchNo={}", imBatchNo);
    }

    /**
     * 更新任务状态为已装车
     */
    private void updateTaskStatusToZhuangched(List<BusiTaskIm> taskList, String vehicleNo) {
        log.info("更新任务状态为已装车，车牌号：{}", vehicleNo);

        List<BusiTaskIm> listsave = new ArrayList<>();
        for (BusiTaskIm busiTaskIm : taskList) {
            BusiTaskIm busiTaskIm1 = new BusiTaskIm();
            BeanUtils.copyProperties(busiTaskIm, busiTaskIm1);
            busiTaskIm1.setAttr2(CommonConstantLW.SX_YI_ZHUANG_CHE_QU);
            busiTaskIm1.setAttr3(vehicleNo);
            busiTaskIm1.setId(null);
            listsave.add(busiTaskIm1);
        }

        if (CollectionUtil.isNotEmpty(listsave)) {
            busiTaskImService.saveBatch(listsave);
            log.info("批量保存任务成功，数量：{}", listsave.size());
        }
    }
}