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
 * 集配核心服务
 *
 * 功能描述：仓库集配业务逻辑
 * - 验证质检确认状态
 * - 查询待完成的集配任务
 * - 更新任务信息并转移库存
 * - 获取供应商信息
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JipeiCoreService {

    private final IBaseBinService baseBinService;
    private final IBusiTaskImService busiTaskImService;
    private final IBusiTaskImHisService busiTaskImHisService;
    private final IBusiOmService busiOmService;
    private final IBaseSupplyService supplyService;
    private final IBusiStockService busiStockService;

    // 常量定义
    private static final String TASK_TYPE_JIPEI = "jipei";
    private static final String TASK_STATUS_WWC = "wwc";
    private static final String TASK_JIANYAN_QR = "qr";

    /**
     * 集配方法（通用版本）
     */
    public void jipei(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01(); // 数量
        String query03 = apiEntity.getQuery03(); // 目标库位
        String query26 = apiEntity.getQuery26(); // 类型
        String query27 = apiEntity.getQuery27(); // 箱号
        String query28 = apiEntity.getQuery28(); // 车号
        String query25 = apiEntity.getQuery25(); // 车辆照片
        String query30 = apiEntity.getQuery30(); // 质检确认状态

        log.info("开始集配：boxNos={}, targetBin={}, carNo={}", query27, query03, query28);

        try {
            // 1. 验证质检确认
            if (!TASK_JIANYAN_QR.equals(query30)) {
                throw new RuntimeException("未通过质检确认");
            }

            // 2. 查询目标库位
            BaseBin bin = getTargetBin(query03);

            // 3. 查询待完成的集配任务
            List<String> stackNos = parseStackNos(query27);
            List<BusiTaskIm> taskIms = queryJipeiTasks(stackNos, query26);

            if (taskIms.isEmpty()) {
                log.warn("未找到待完成的集配任务：boxNos={}", stackNos);
                return;
            }

            // 4. 处理每个集配任务
            for (BusiTaskIm taskIm : taskIms) {
                processJipeiTask(taskIm, bin, apiEntity);
            }

            log.info("集配完成：处理{}个任务", taskIms.size());
        } catch (Exception e) {
            log.error("集配失败", e);
            throw new RuntimeException("集配失败：" + e.getMessage());
        }
    }

    // ==================== 核心业务方法 ====================

    /**
     * 获取目标库位
     */
    private BaseBin getTargetBin(String binNo) {
        if (StrUtil.isBlank(binNo)) {
            throw new RuntimeException("目标库位不能为空");
        }

        BaseBin bin = baseBinService.getByBinNoOrRfid(binNo);
        if (bin == null) {
            throw new RuntimeException("目标库位不存在：" + binNo);
        }

        log.debug("找到目标库位：binNo={}, warehouseCode={}", bin.getBinNo(), bin.getWarehouseCode());
        return bin;
    }

    /**
     * 查询集配任务列表
     */
    private List<BusiTaskIm> queryJipeiTasks(List<String> stackNos, String attr2) {
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();

        // 设置查询条件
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
     * 处理单个集配任务
     */
    private void processJipeiTask(BusiTaskIm taskIm, BaseBin bin, ApiEntity apiEntity) {
        log.debug("处理集配任务：taskNo={}, stackNo={}", taskIm.getId(), taskIm.getStackNo());

        try {
            // 1. 更新任务信息
            updateTaskInfo(taskIm, bin, apiEntity);

            // 2. 保存任务历史
            busiTaskImHisService.saveTaskImHis(taskIm);

            // 3. 获取供应商信息并转移库存
            String supCode = "";
            String supName = "";

            if (isHqzyType(taskIm.getLinkType())) {
                SupplierInfo supplierInfo = getSupplierInfo(taskIm.getLinkNo());
                supCode = supplierInfo.getCode();
                supName = supplierInfo.getName();
            }

            // 4. 转移库存
            transferStock(taskIm, bin, supCode, supName, apiEntity.getQuery04());

            log.info("集配任务处理完成：taskNo={}", taskIm.getId());
        } catch (Exception e) {
            log.error("处理集配任务失败：taskNo={}", taskIm.getId(), e);
            throw new RuntimeException("处理集配任务失败：" + e.getMessage());
        }
    }

    /**
     * 更新任务信息
     */
    private void updateTaskInfo(BusiTaskIm taskIm, BaseBin bin, ApiEntity apiEntity) {
        // 设置操作人和操作时间
        taskIm.setOperUser(apiEntity.getUserNO());
        taskIm.setOperTime(new Date());

        // 设置目标库位信息
        taskIm.setTarType(bin.getGoodsStorTypeNo());
        taskIm.setTarStorage(bin.getBinNo());

        // 设置完成数量和状态
        taskIm.setCompleteNum(taskIm.getTaskNum());
        taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);

        // 设置车辆信息（如果有）
        if (StrUtil.isNotEmpty(apiEntity.getQuery28())) {
            taskIm.setAttr3(apiEntity.getQuery28()); // 车号
        }
        if (StrUtil.isNotEmpty(apiEntity.getQuery25())) {
            taskIm.setFileId(apiEntity.getQuery25()); // 车辆照片
        }

        // 保存更新
        busiTaskImService.updateById(taskIm);
        log.debug("任务信息已更新：taskNo={}", taskIm.getId());
    }

    /**
     * 获取供应商信息
     */
    private SupplierInfo getSupplierInfo(String omNo) {
        SupplierInfo result = new SupplierInfo();

        try {
            // 查询 OM 单
            LambdaQueryWrapper<BusiOm> qw2 = new LambdaQueryWrapper<>();
            qw2.eq(BusiOm::getOmNo, omNo);
            BusiOm busiOm = busiOmService.getOne(qw2, false);

            if (busiOm != null) {
                String supCode = busiOm.getNeedDept();

                if (StrUtil.isNotEmpty(supCode)) {
                    // 查询供应商信息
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
                log.warn("未找到 OM 单：omNo={}", omNo);
            }
        } catch (Exception e) {
            log.error("获取供应商信息失败：omNo={}", omNo, e);
        }

        return result;
    }

    /**
     * 转移库存
     */
    private void transferStock(BusiTaskIm taskIm, BaseBin bin, String supCode,
                               String supName, String extraParam) {
        String stackNo = taskIm.getStackNo();

        log.debug("开始转移库存：stackNo={}, binNo={}, linkNo={}",
                stackNo, bin.getBinNo(), taskIm.getLinkNo());

        // 调用库存转移方法
        busiStockService.lwStockYD(
                stackNo,
                taskIm.getLinkNo(),
                bin.getBinNo(),
                taskIm.getLinkType(),
                supCode,
                supName,
                extraParam
        );

        log.info("库存转移完成：stackNo={}, binNo={}", stackNo, bin.getBinNo());
    }

    // ==================== 辅助方法 ====================

    /**
     * 解析箱号列表
     */
    private List<String> parseStackNos(String query27) {
        return Arrays.asList(query27.split(","));
    }

    /**
     * 判断是否为主机厂ZY类型
     */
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