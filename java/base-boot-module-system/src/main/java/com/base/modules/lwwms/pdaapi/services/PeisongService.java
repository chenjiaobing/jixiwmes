package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiOmService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.IBusiTaskImHisService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 配送服务类
 *
 * 功能描述：仓库PDA 集配配送业务逻辑
 * - 集配任务查询和验证
 * - 库存转移
 * - 任务状态更新
 * - 历史数据保存
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PeisongService {

    private final IBaseBinService baseBinService;
    private final IBusiTaskImService busiTaskImService;
    private final IBusiTaskImHisService busiTaskImHisService;
    private final IBusiStockService busiStockService;
    private final IBusiOmService busiOmService;
    private final IBaseSupplyService supplyService;

    /**
     * 集配主方法
     */
    public void jipei(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01();
        String query02 = apiEntity.getQuery02();
        String query03 = apiEntity.getQuery03();
        String query26 = apiEntity.getQuery26();
        String query27 = apiEntity.getQuery27();
        String query28 = apiEntity.getQuery28();
        String query25 = apiEntity.getQuery25();
        String query30 = apiEntity.getQuery30();

        log.info("集配开始：query01={}, query03={}, query27={}", query01, query03, query27);

        if (CommonConstantLW.TASK_JIANYAN_QR.equals(query30)) {
            processJipei(apiEntity, query03, query26, query27, query28, query25);
        }

        log.info("集配完成");
    }

    /**
     * 松下集配方法
     */
    public void SXjipei(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01();
        String query02 = apiEntity.getQuery02();
        String query03 = apiEntity.getQuery03();

        log.info("松下集配开始：query01={}, query03={}", query01, query03);
        log.info("松下集配完成");
    }

    /**
     * 处理集配业务
     */
    private void processJipei(ApiEntity apiEntity, String query03, String query26,
                              String query27, String query28, String query25) {
        BaseBin bin = baseBinService.getByBinNoOrRfid(query03);
        List<String> stackNos = Arrays.asList(query27.split(","));

        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        if (StrUtil.isNotEmpty(query26)) {
            qwTaskIm.eq(BusiTaskIm::getAttr2, query26);
        }
        qwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
        qwTaskIm.in(BusiTaskIm::getStackNo, stackNos);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC);
        List<BusiTaskIm> taskIms = busiTaskImService.list(qwTaskIm);

        for (BusiTaskIm taskIm : taskIms) {
            processSingleTask(apiEntity, taskIm, bin, query28, query25);
        }
    }

    /**
     * 处理单个任务
     */
    private void processSingleTask(ApiEntity apiEntity, BusiTaskIm taskIm, BaseBin bin,
                                   String query28, String query25) {
        taskIm.setOperUser(apiEntity.getUserNO());
        taskIm.setOperTime(new Date());
        taskIm.setTarType(bin.getGoodsStorTypeNo());
        taskIm.setTarStorage(bin.getBinNo());
        taskIm.setCompleteNum(taskIm.getTaskNum());
        taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);

        if (StrUtil.isNotEmpty(query28)) {
            taskIm.setAttr3(query28);
        }
        if (StrUtil.isNotEmpty(query25)) {
            taskIm.setFileId(query25);
        }

        busiTaskImService.updateById(taskIm);
        busiTaskImHisService.saveTaskImHis(taskIm);

        transferStock(taskIm, bin, apiEntity);
    }

    /**
     * 转移库存
     */
    private void transferStock(BusiTaskIm taskIm, BaseBin bin, ApiEntity apiEntity) {
        String stackNo = taskIm.getStackNo();
        String supCode = "";
        String supName = "";

        if (CommonConstantLW.REQ_TYPE_HQZY.equals(taskIm.getLinkType())) {
            LambdaQueryWrapper<BusiOm> qw2 = new LambdaQueryWrapper<>();
            qw2.eq(BusiOm::getOmNo, taskIm.getLinkNo());
            BusiOm busiOm = busiOmService.getOne(qw2, false);

            if (busiOm != null) {
                supCode = busiOm.getNeedDept();
                if (StrUtil.isNotEmpty(supCode)) {
                    LambdaQueryWrapper<BaseSupply> qwSup = new LambdaQueryWrapper<>();
                    qwSup.eq(BaseSupply::getSupplyNo, supCode);
                    BaseSupply supply = supplyService.getOne(qwSup, false);
                    if (supply != null) {
                        supName = supply.getSupplyZhName();
                    }
                }
            }
        }

        busiStockService.lwStockYD(
                stackNo,
                taskIm.getLinkNo(),
                bin.getBinNo(),
                taskIm.getLinkType(),
                supCode,
                supName,
                apiEntity.getQuery04()
        );

        log.info("库存移动完成：stackNo={}, binNo={}", stackNo, bin.getBinNo());
    }
}