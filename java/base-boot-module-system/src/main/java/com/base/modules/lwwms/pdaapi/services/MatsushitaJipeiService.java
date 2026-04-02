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
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiTaskImHis;
import com.base.modules.wms.busi.service.IBusiOmService;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.IBusiTaskImHisService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 松下配货服务
 *
 * 功能描述：仓库松下特殊的配货业务逻辑
 * - 带仓库参数的目标库位查询
 * - 退货类型处理（更新发料任务状态）
 * - 同步控制（synchronized）
 * - 主机厂供应商信息获取
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MatsushitaJipeiService {

    private final IBaseBinService baseBinService;
    private final IBusiTaskImService busiTaskImService;
    private final IBusiTaskImHisService busiTaskImHisService;
    private final IBusiOmService busiOmService;
    private final IBaseSupplyService supplyService;
    private final IBusiStockService busiStockService;

    // 常量定义
    private static final String TASK_TYPE_JIPEI = "jipei";
    private static final String TASK_TYPE_FALIAO = "faliao";
    private static final String TASK_STATUS_WWC = "wwc";
    private static final String TASK_STATUS_YWC = "ywc";
    private static final String TASK_JIANYAN_QR = "qr";
    private static final String DEAL_STATUS_TH = "TH";

    /**
     * 松下配货方法
     */
    public void sxJipei(ApiEntity apiEntity) {
        String query03 = apiEntity.getQuery03();
        String query15 = apiEntity.getQuery15();
        String query26 = apiEntity.getQuery26();
        String query27 = apiEntity.getQuery27();
        String query28 = apiEntity.getQuery28();
        String query29 = apiEntity.getQuery29();
        String query25 = apiEntity.getQuery25();
        String query30 = apiEntity.getQuery30();

        log.info("开始松下配货：boxNos={}, targetBin={}, warehouseCode={}, carNo={}",
                query27, query03, query15, query28);

        try {
            // 1. 验证质检确认
            if (!TASK_JIANYAN_QR.equals(query30)) {
                throw new RuntimeException("未通过质检确认");
            }

            // 2. 查询目标库位（带仓库参数）
            BaseBin bin = getTargetBinWithWarehouse(query03, query15);

            // 3. 解析箱号列表
            List<String> stackNos = parseStackNos(query27);

            // 4. 同步执行（防止并发问题）
            synchronized (this) {
                // 5. 查询待完成的集配任务
                List<BusiTaskIm> taskIms = queryJipeiTasks(stackNos, query26);

                if (taskIms.isEmpty()) {
                    log.warn("未找到待完成的集配任务：boxNos={}", stackNos);
                    return;
                }

                // 6. 如果是退货类型，更新发料任务状态
                if (StrUtil.isNotEmpty(query29)) {
                    processReturnTasks(stackNos);
                }

                // 7. 处理每个集配任务
                for (BusiTaskIm taskIm : taskIms) {
                    processMatsushitaTask(taskIm, bin, apiEntity);
                }

                log.info("松下配货完成，处理{}个任务", taskIms.size());
            }
        } catch (Exception e) {
            log.error("松下配货失败", e);
            throw new RuntimeException("松下配货失败：" + e.getMessage());
        }
    }

    // ==================== 核心业务方法 ====================

    /**
     * 获取目标库位（带仓库参数）
     */
    private BaseBin getTargetBinWithWarehouse(String binNo, String warehouseCode) {
        if (StrUtil.isBlank(binNo)) {
            throw new RuntimeException("目标库位不能为空");
        }

        BaseBin bin = baseBinService.getByBinNoOrRfid(binNo, warehouseCode);
        if (bin == null) {
            throw new RuntimeException("目标库位不存在：binNo=" + binNo + ", warehouseCode=" + warehouseCode);
        }

        log.debug("找到目标库位：binNo={}, warehouseCode={}, storTypeNo={}",
                bin.getBinNo(), bin.getWarehouseCode(), bin.getGoodsStorTypeNo());
        return bin;
    }

    /**
     * 查询集配任务列表
     */
    private List<BusiTaskIm> queryJipeiTasks(List<String> stackNos, String attr2) {
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();

        if (StrUtil.isNotEmpty(attr2)) {
            qwTaskIm.eq(BusiTaskIm::getAttr2, attr2);
        }

        qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
        qwTaskIm.in(BusiTaskIm::getStackNo, stackNos);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);

        List<BusiTaskIm> taskIms = busiTaskImService.list(qwTaskIm);
        log.info("查询到{}个待完成的集配任务", taskIms.size());

        return taskIms;
    }

    /**
     * 处理退货任务（更新发料任务状态为 TH）
     */
    private void processReturnTasks(List<String> stackNos) {
        log.info("开始处理退货任务：boxNos={}", stackNos);

        // 1. 查询已完成的发料任务
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
        qwTaskIm.in(BusiTaskIm::getStackNo, stackNos);

        List<BusiTaskIm> taskIms = busiTaskImService.list(qwTaskIm);

        if (CollUtil.isNotEmpty(taskIms)) {
            for (BusiTaskIm taskIm : taskIms) {
                taskIm.setDealStatus(DEAL_STATUS_TH);
            }
            busiTaskImService.updateBatchById(taskIms);
            log.info("更新{}个发料任务状态为 TH", taskIms.size());
        }

        // 2. 更新发料任务历史
        LambdaQueryWrapper<BusiTaskImHis> qwTaskImHis = new LambdaQueryWrapper<>();
        qwTaskImHis.eq(BusiTaskImHis::getTaskType, TASK_TYPE_FALIAO);
        qwTaskImHis.eq(BusiTaskImHis::getTaskStatus, TASK_STATUS_YWC);
        qwTaskImHis.in(BusiTaskImHis::getStackNo, stackNos);

        List<BusiTaskImHis> taskImsHis = busiTaskImHisService.list(qwTaskImHis);

        if (CollUtil.isNotEmpty(taskImsHis)) {
            for (BusiTaskImHis taskImHis : taskImsHis) {
                taskImHis.setDealStatus(DEAL_STATUS_TH);
            }
            busiTaskImHisService.updateBatchById(taskImsHis);
            log.info("更新{}个发料任务历史状态为 TH", taskImsHis.size());
        }
    }

    /**
     * 处理单个松下集配任务
     */
    private void processMatsushitaTask(BusiTaskIm taskIm, BaseBin bin, ApiEntity apiEntity) {
        log.debug("处理松下集配任务：taskNo={}, stackNo={}", taskIm.getId(), taskIm.getStackNo());

        try {
            // 1. 更新任务信息
            updateTaskInfo(taskIm, bin, apiEntity);

            // 2. 保存任务历史
            busiTaskImHisService.saveTaskImHis(taskIm);

            // 3. 获取供应商信息
            String supCode = "";
            String supName = "";

            if (isHqzyType(taskIm.getLinkType())) {
                SupplierInfo supplierInfo = getSupplierInfo(taskIm.getLinkNo());
                supCode = supplierInfo.getCode();
                supName = supplierInfo.getName();
            }

            // 4. 转移库存（松下版本）
            transferStockSx(taskIm, bin, supCode, supName, apiEntity);

            log.info("松下集配任务处理完成：taskNo={}", taskIm.getId());
        } catch (Exception e) {
            log.error("处理松下集配任务失败：taskNo={}", taskIm.getId(), e);
            throw new RuntimeException("处理松下集配任务失败：" + e.getMessage());
        }
    }

    /**
     * 更新任务信息
     */
    private void updateTaskInfo(BusiTaskIm taskIm, BaseBin bin, ApiEntity apiEntity) {
        taskIm.setTarType(bin.getGoodsStorTypeNo());
        taskIm.setTarStorage(bin.getBinNo());

        taskIm.setCompleteNum(taskIm.getTaskNum());
        taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);

        if (StrUtil.isNotEmpty(apiEntity.getQuery28())) {
            taskIm.setAttr3(apiEntity.getQuery28());
        }
        if (StrUtil.isNotEmpty(apiEntity.getQuery25())) {
            taskIm.setFileId(apiEntity.getQuery25());
        }

        busiTaskImService.updateById(taskIm);
        log.debug("任务信息已更新：taskNo={}", taskIm.getId());
    }

    /**
     * 获取供应商信息（主机厂专用）
     */
    private SupplierInfo getSupplierInfo(String omNo) {
        SupplierInfo result = new SupplierInfo();

        try {
            LambdaQueryWrapper<BusiOm> qw2 = new LambdaQueryWrapper<>();
            qw2.eq(BusiOm::getOmNo, omNo);
            BusiOm busiOm = busiOmService.getOne(qw2, false);

            if (busiOm != null) {
                String supCode = busiOm.getNeedDept();

                if (StrUtil.isNotEmpty(supCode)) {
                    LambdaQueryWrapper<BaseSupply> qwSup = new LambdaQueryWrapper<>();
                    qwSup.eq(BaseSupply::getSupplyNo, supCode);
                    BaseSupply supply = supplyService.getOne(qwSup, false);

                    if (supply != null) {
                        result.setCode(supply.getSupplyNo());
                        result.setName(supply.getSupplyZhName());
                        log.debug("找到供应商信息：code={}, name={}", supCode, supply.getSupplyZhName());
                    } else {
                        log.warn("未找到供应商信息：supplyNo={}", supCode);
                    }
                }
            } else {
                log.warn("未找到OM单：omNo={}", omNo);
            }
        } catch (Exception e) {
            log.error("获取供应商信息失败：omNo={}", omNo, e);
        }

        return result;
    }

    /**
     * 转移库存（松下版本）
     */
    private void transferStockSx(BusiTaskIm taskIm, BaseBin bin, String supCode,
                                 String supName, ApiEntity apiEntity) {
        String stackNo = taskIm.getStackNo();
        String warehouseCode = apiEntity.getQuery15();

        log.debug("开始转移库存（松下特版）：stackNo={}, binNo={}, warehouseCode={}",
                stackNo, bin.getBinNo(), warehouseCode);

        busiStockService.stockYD(
                stackNo,
                taskIm.getLinkNo(),
                bin.getBinNo(),
                warehouseCode
        );

        log.info("库存转移完成（松下版）：stackNo={}, binNo={}", stackNo, bin.getBinNo());
    }

    // ==================== 辅助方法 ====================

    private List<String> parseStackNos(String query27) {
        return Arrays.asList(query27.split(","));
    }

    private boolean isHqzyType(String linkType) {
        return "HQZY".equals(linkType);
    }

    // ==================== 内部类 ====================

    /**
     * 供应商信息包装类
     */
    private static class SupplierInfo {
        private String code;
        private String name;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}