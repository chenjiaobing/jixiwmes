package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 集配服务类
 *
 * 功能描述：仓库集配业务逻辑
 * - 集配任务完成
 * - 库存转移
 * - 任务状态更新
 * - 历史记录保存
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class JipeiService {

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IBaseSupplyService supplyService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;

    @Autowired
    private IBusiOmService busiOmService;

    @Autowired
    private IBusiStockService busiStockService;

    // 常量定义
    private static final String TASK_TYPE_JIPEI = "jipei";
    private static final String TASK_TYPE_FALIAO = "faliao";
    private static final String TASK_STATUS_WWC = "wwc";
    private static final String TASK_STATUS_YWC = "ywc";

    /**
     * 集配方法
     */
    public void jipei(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01();  // 数量
        String query02 = apiEntity.getQuery02();  // 推荐库位
        String query03 = apiEntity.getQuery03();  // 目标库位
        String query26 = apiEntity.getQuery26();  // 类型
        String query27 = apiEntity.getQuery27();  // 箱号
        String query28 = apiEntity.getQuery28();  // 车号
        String query29 = apiEntity.getQuery29();  // 退料类型
        String query25 = apiEntity.getQuery25();  // 车辆照片
        String query15 = apiEntity.getQuery15();  // 仓库
        String query30 = apiEntity.getQuery30();

        log.info("开始集配：warehouse={}, type={}, boxNo={}, carNo={}",
                query15, query26, query27, query28);

        try {
            // 质检确认时处理
            if (CommonConstantLW.TASK_JIANYAN_QR.equals(query30)) {
                processJipeiForJianyan(apiEntity, query03, query15, query26, query27, query28, query29, query25);
            }

            log.info("集配完成");
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("集配失败", e);
            throw new JeecgBootException("T001(120):集配失败" + e.getMessage());
        }
    }

    /**
     * 处理质检确认时的集配逻辑
     */
    private void processJipeiForJianyan(ApiEntity apiEntity, String targetBinNo, String warehouseCode,
                                        String taskType, String boxNos, String carNo,
                                        String returnType, String carPhoto) {
        // 1. 验证目标库位
        BaseBin targetBin = validateTargetBin(targetBinNo, warehouseCode);

        // 2. 解析箱号列表
        List<String> stackNos = Arrays.asList(boxNos.split(","));

        // 3. 查询待完成集配任务
        List<BusiTaskIm> taskIms = queryWaitingTasks(stackNos, taskType);

        if (CollUtil.isEmpty(taskIms)) {
            log.warn("未找到待完成的集配任务：stackNos={}", stackNos);
            return;
        }

        // 4. 同步处理（加锁）
        synchronized (this) {
            // 5. 处理退料逻辑（如果有）
            if (StrUtil.isNotEmpty(returnType)) {
                processReturnLogic(stackNos);
            }

            // 6. 更新集配任务状态
            updateTaskStatus(taskIms, targetBin, carNo, carPhoto);

            // 7. 转移库存
            transferStock(taskIms, warehouseCode);
        }
    }

    /**
     * 验证目标库位
     */
    private BaseBin validateTargetBin(String binNo, String warehouseCode) {
        BaseBin bin = baseBinService.getByBinNoOrRfid(binNo, warehouseCode);
        if (bin == null) {
            throw new JeecgBootException("T001(121):目标库位不存在：" + binNo);
        }
        return bin;
    }

    /**
     * 查询待完成的集配任务
     */
    private List<BusiTaskIm> queryWaitingTasks(List<String> stackNos, String taskType) {
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotEmpty(taskType)) {
            wrapper.eq(BusiTaskIm::getAttr2, taskType);
        }

        wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
        wrapper.in(BusiTaskIm::getStackNo, stackNos);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);

        return busiTaskImService.list(wrapper);
    }

    /**
     * 处理退料逻辑
     */
    private void processReturnLogic(List<String> stackNos) {
        // 1. 查询待完成的任务
        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
        wrapper.in(BusiTaskIm::getStackNo, stackNos);

        List<BusiTaskIm> taskIms = busiTaskImService.list(wrapper);
        if (CollUtil.isNotEmpty(taskIms)) {
            for (BusiTaskIm taskIm : taskIms) {
                taskIm.setDealStatus("TH");
            }
            busiTaskImService.updateBatchById(taskIms);
        }

        // 2. 查询历史表
        LambdaQueryWrapper<BusiTaskImHis> wrapperHis = new LambdaQueryWrapper<>();
        wrapperHis.eq(BusiTaskImHis::getTaskType, TASK_TYPE_FALIAO);
        wrapperHis.eq(BusiTaskImHis::getTaskStatus, TASK_STATUS_YWC);
        wrapperHis.in(BusiTaskImHis::getStackNo, stackNos);

        List<BusiTaskImHis> taskImsHis = busiTaskImHisService.list(wrapperHis);
        if (CollUtil.isNotEmpty(taskImsHis)) {
            for (BusiTaskImHis taskImHis : taskImsHis) {
                taskImHis.setDealStatus("TH");
            }
            busiTaskImHisService.updateBatchById(taskImsHis);
        }
    }

    /**
     * 更新任务状态
     */
    private void updateTaskStatus(List<BusiTaskIm> taskIms, BaseBin targetBin,
                                  String carNo, String carPhoto) {
        for (BusiTaskIm taskIm : taskIms) {
            // 设置目标信息
            taskIm.setTarType(targetBin.getGoodsStorTypeNo());
            taskIm.setTarStorage(targetBin.getBinNo());
            taskIm.setCompleteNum(taskIm.getTaskNum());
            taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);

            // 设置车辆信息
            if (StrUtil.isNotEmpty(carNo)) {
                taskIm.setAttr3(carNo);
            }
            if (StrUtil.isNotEmpty(carPhoto)) {
                taskIm.setFileId(carPhoto);
            }

            // 更新任务
            busiTaskImService.updateById(taskIm);

            // 保存到历史
            busiTaskImHisService.saveTaskImHis(taskIm);

            log.info("更新任务状态：taskNo={}, status=YWC", taskIm.getTaskNo());
        }
    }

    /**
     * 转移库存
     */
    private void transferStock(List<BusiTaskIm> taskIms, String warehouseCode) {
        for (BusiTaskIm taskIm : taskIms) {
            String stackNo = taskIm.getStackNo();

            // 获取供应商信息（如果是 HQZY 类型）
            String supCode = "";
            String supName = "";

            if ("HQZY".equals(taskIm.getLinkType())) {
                SupplierInfo supplierInfo = querySupplierInfo(taskIm.getLinkNo());
                supCode = supplierInfo.getSupCode();
                supName = supplierInfo.getSupName();
            }

            // 执行库存转移
            busiStockService.stockYD(stackNo, taskIm.getLinkNo(),
                    taskIm.getTarStorage(), warehouseCode);

            log.info("库存转移完成：stackNo={}, linkNo={}, binNo={}, warehouseCode={}",
                    stackNo, taskIm.getLinkNo(), taskIm.getTarStorage(), warehouseCode);
        }
    }

    /**
     * 查询供应商信息
     */
    private SupplierInfo querySupplierInfo(String omNo) {
        LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiOm::getOmNo, omNo);

        BusiOm busiOm = busiOmService.getOne(wrapper, false);
        if (busiOm == null) {
            return new SupplierInfo("", "");
        }

        String supCode = busiOm.getNeedDept();
        if (StrUtil.isEmpty(supCode)) {
            return new SupplierInfo("", "");
        }

        // 查询供应商名称
        LambdaQueryWrapper<BaseSupply> wrapperSup = new LambdaQueryWrapper<>();
        wrapperSup.eq(BaseSupply::getSupplyNo, supCode);
        BaseSupply supply = supplyService.getOne(wrapperSup, false);

        String supName = supply != null ? supply.getSupplyZhName() : "";

        return new SupplierInfo(supCode, supName);
    }

    /**
     * 供应商信息内部类
     */
    private static class SupplierInfo {
        private final String supCode;
        private final String supName;

        public SupplierInfo(String supCode, String supName) {
            this.supCode = supCode;
            this.supName = supName;
        }

        public String getSupCode() {
            return supCode;
        }

        public String getSupName() {
            return supName;
        }
    }
}
