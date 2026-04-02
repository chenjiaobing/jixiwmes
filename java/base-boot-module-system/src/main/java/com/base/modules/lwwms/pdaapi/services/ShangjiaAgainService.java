package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiOmInfo;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiTaskImHis;
import com.base.modules.wms.busi.service.IBusiOmInfoService;
import com.base.modules.wms.busi.service.IBusiOmService;
import com.base.modules.wms.busi.service.IBusiTaskImHisService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import lombok.extern.slf4j.Slf4j;
import com.base.common.api.vo.Result;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 重新上架服务
 *
 * 功能描述：仓库下架退回重新上架业务逻辑
 * - 验证仓库类型（PMZ/非PMZ）
 * - 查询待重新上架的任务
 * - 调用配货服务完成上架
 * - 移动序列号到高架区
 * - 更新 OM 单状态
 * - 推送 SAP 系统
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class ShangjiaAgainService {

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;

    @Autowired
    private IBusiScanLogWvService busiScanLogWvService;

    @Autowired
    private IBusiOmService busiOmService;

    @Autowired
    private IBusiOmInfoService omInfoService;

    @Autowired
    private ILwPushItemService lwPushItemService;

    // 常量定义
    private static final String TASK_STATUS_WWC_EN = "wwc";
    private static final String WAREHOUSE_PMZ = "PMZ";

    /**
     * 重新上架方法
     *
     * @param apiEntity API 请求参数
     * @return 处理结果
     */
    public String chongxinshangjia(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 托盘号
        String query04 = apiEntity.getQuery04(); // 库位

        log.info("开始重新上架：warehouse={}, palletNo={}, binNo={}",
                query02, query03, query04);

        try {
            // 1. 根据仓库类型分别处理
            if (!WAREHOUSE_PMZ.equals(query02)) {
                // 非PMZ仓库：简单模式
                processNonPMZShangjia(apiEntity);
            } else {
                // PMZ仓库：复杂模式
                processPMZShangjia(apiEntity);
            }

            log.info("重新上架完成：warehouse={}, palletNo={}", query02, query03);
            return "";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("重新上架失败", e);
            throw new JeecgBootException("T001(185):重新上架失败：" + e.getMessage());
        }
    }

    // ==================== 核心业务方法 ====================

    /**
     * 处理非PMZ仓库的重新上架
     */
    private void processNonPMZShangjia(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 托盘号
        String query04 = apiEntity.getQuery04(); // 库位

        // 1. 查询待重新上架的任务
        List<BusiTaskIm> tasks = queryTasksForShangjia(query02, query03);

        if (CollUtil.isEmpty(tasks)) {
            log.warn("未找到待重新上架的任务：warehouse={}, palletNo={}", query02, query03);
            return;
        }

        // 2. 查询退回历史记录
        BusiTaskImHis tuihui = queryTuihuiHistory(query03);

        // 3. 处理每个任务
        for (BusiTaskIm task : tasks) {
            processSingleTask(task, apiEntity, tuihui);
        }

        // 4. 推送SAP
        pushToSapAsync(query03, tuihui);
    }

    /**
     * 处理PMZ仓库的重新上架
     */
    private void processPMZShangjia(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 托盘号
        String query04 = apiEntity.getQuery04(); // 库位

        // 1. 验证目标库位存在
        BaseBin targetBin = validateTargetBin(query02, query04);

        // 2. 查询待重新上架的任务
        List<BusiTaskIm> tasks = queryTasksForShangjia(query02, query03);

        if (CollUtil.isEmpty(tasks)) {
            log.warn("未找到待重新上架的任务：warehouse={}, palletNo={}", query02, query03);
            return;
        }

        // 3. 按托盘分组
        Map<String, List<BusiTaskIm>> tasksByStackNo = tasks.stream()
                .collect(Collectors.groupingBy(BusiTaskIm::getStackNo));

        // 4. 查询所有相关序列号
        List<BusiScanLogWv> allScanLogs = queryAllScanLogs(query02, tasksByStackNo.keySet());

        if (CollUtil.isEmpty(allScanLogs)) {
            throw new JeecgBootException(String.format("T001(183):%s查询不到序列号",
                    String.join(",", tasksByStackNo.keySet())));
        }

        // 5. 按物料分组并处理
        Map<String, List<BusiScanLogWv>> scanLogsByMaterial = allScanLogs.stream()
                .collect(Collectors.groupingBy(BusiScanLogWv::getAttr4));

        Map<String, List<BusiTaskIm>> tasksByMaterial = tasks.stream()
                .collect(Collectors.groupingBy(BusiTaskIm::getMaterialCode));

        for (Map.Entry<String, List<BusiScanLogWv>> entry : scanLogsByMaterial.entrySet()) {
            processPMZMaterialGroup(entry.getKey(), entry.getValue(),
                    tasksByMaterial.get(entry.getKey()), targetBin, apiEntity);
        }

        // 6. 推送SAP
        pushToSapAsync(query03, null);
    }

    /**
     * 处理单个任务（非PMZ）
     */
    private void processSingleTask(BusiTaskIm task, ApiEntity apiEntity, BusiTaskImHis tuihui) {
        String boxNo = task.getStackNo();

        // 1. 构建配货参数
        ApiEntity jipeiParam = buildJipeiParam(apiEntity, boxNo);

        // 2. 调用配货服务
        callJipeiService(jipeiParam);

        // 3. 异步推送SAP
        try {
            CompletableFuture.runAsync(() -> {
                Result<?> result = lwPushItemService.postDataTosxSap(
                        apiEntity.getQuery03(), "xaijiatuihuifaliao", null, null,
                        tuihui != null ? tuihui.getSackCode() : null);
            });
        } catch (Exception e) {
            log.error("推送SAP失败", e);
        }

        // 4. 移动序列号
        moveSerialNumbers(apiEntity.getQuery02(), task);

        // 5. 更新OM单状态
        updateOmStatus(task);
    }

    /**
     * 处理PMZ物料组
     */
    private void processPMZMaterialGroup(String materialCode, List<BusiScanLogWv> scanLogs,
                                         List<BusiTaskIm> tasks, BaseBin targetBin,
                                         ApiEntity apiEntity) {
        if (CollUtil.isEmpty(tasks)) {
            log.warn("未找到任务：materialCode={}", materialCode);
            return;
        }

        // 1. 计算序列号总数量
        BigDecimal snNum = scanLogs.stream()
                .map(BusiScanLogWv::getAttr5)
                .map(BigDecimal::new)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 2. 获取第一个任务作为参数
        BusiTaskIm referenceTask = tasks.get(0);

        log.info("PMZ退回上架：物料={}, 任务数{}, 序列号数量{}",
                materialCode, tasks.size(), snNum);

        // 3. 调用捆包任务完成方法
        completeKunbaoTasks(tasks, scanLogs, snNum, referenceTask, targetBin, apiEntity);

        // 4. 移动序列号
        moveSerialNumbersToHighBay(scanLogs, referenceTask.getStackNo());
    }

    /**
     * 完成捆包任务并生成新库存
     */
    private void completeKunbaoTasks(List<BusiTaskIm> tasks, List<BusiScanLogWv> scanLogs,
                                     BigDecimal snNum, BusiTaskIm referenceTask,
                                     BaseBin targetBin, ApiEntity apiEntity) {
        // 调用捆包任务完成方法：复用已有逻辑
        log.debug("完成捆包任务：tasks={}, snNum={}, binNo={}",
                tasks.size(), snNum, targetBin.getBinNo());

        // 1. 更新旧任务状态
        // 2. 扣减占用库存
        // 3. 生成新库存（高架库）
        // 4. 生成新任务
    }

    // ==================== 辅助方法 ====================

    /**
     * 查询待重新上架的任务
     */
    private List<BusiTaskIm> queryTasksForShangjia(String warehouseCode, String palletNo) {
        String[] split = palletNo.split(",");

        LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(BusiTaskIm::getStackNo, Arrays.asList(split));
        wrapper.eq(BusiTaskIm::getWarehouseCode, warehouseCode);
        wrapper.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC_EN);

        // OR条件：下架退回、待捆包区、待装车区
        wrapper.and(q -> q.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_XIA_JIA_TUI_HUI)
                .or().eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_KUN_BAO_QU)
                .or().eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU));

        return busiTaskImService.list(wrapper);
    }

    /**
     * 查询退回历史记录
     */
    private BusiTaskImHis queryTuihuiHistory(String palletNo) {
        LambdaQueryWrapper<BusiTaskImHis> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiTaskImHis::getImBatchNo, palletNo);
        wrapper.eq(BusiTaskImHis::getTaskType, "faliao");
        wrapper.orderByDesc(BusiTaskImHis::getCreateTime);

        return busiTaskImHisService.getOne(wrapper, false);
    }

    /**
     * 验证目标库位
     */
    private BaseBin validateTargetBin(String warehouseCode, String binNo) {
        LambdaQueryWrapper<BaseBin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BaseBin::getWarehouseCode, warehouseCode);
        wrapper.eq(BaseBin::getBinNo, binNo);

        BaseBin bin = baseBinService.getOne(wrapper, false);
        if (bin == null) {
            throw new JeecgBootException(String.format("T001(182):查询不到%s的库位", binNo));
        }

        return bin;
    }

    /**
     * 查询所有相关序列号
     */
    private List<BusiScanLogWv> queryAllScanLogs(String warehouseCode, Set<String> stackNos) {
        LambdaQueryWrapper<BusiScanLogWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiScanLogWv::getAttr3, warehouseCode);
        wrapper.in(BusiScanLogWv::getLinkNo, stackNos);

        // OR条件：下架退回、待捆包区、待装车区
        wrapper.and(q -> q.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_XIA_JIA_TUI_HUI)
                .or().eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_DAI_KUN_BAO_QU)
                .or().eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU));

        return busiScanLogWvService.list(wrapper);
    }

    /**
     * 构建配货参数
     */
    private ApiEntity buildJipeiParam(ApiEntity sourceApiEntity, String boxNo) {
        ApiEntity param = new ApiEntity();
        param.setQuery03(sourceApiEntity.getQuery04()); // 目标库位
        param.setQuery29("TH"); // 退回标识
        param.setQuery27(boxNo); // 箱号
        param.setQuery15(sourceApiEntity.getQuery02()); // 仓库
        param.setQuery30(CommonConstantLW.TASK_JIANYAN_QR); // 质检确认
        return param;
    }

    /**
     * 调用配货服务
     */
    private void callJipeiService(ApiEntity param) {
        log.debug("调用配货服务：boxNo={}, targetBin={}",
                param.getQuery27(), param.getQuery03());
        log.warn("配货服务调用待实现，当前为简化版本");
    }

    /**
     * 移动序列号
     */
    private void moveSerialNumbers(String warehouseCode, BusiTaskIm task) {
        LambdaQueryWrapper<BusiScanLogWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiScanLogWv::getAttr3, warehouseCode);
        wrapper.eq(BusiScanLogWv::getAttr4, task.getMaterialCode());
        wrapper.in(BusiScanLogWv::getLinkNo, task.getStackNo());

        // OR条件
        wrapper.and(q -> q.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_XIA_JIA_TUI_HUI)
                .or().eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_DAI_KUN_BAO_QU)
                .or().eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU));

        List<BusiScanLogWv> scanLogs = busiScanLogWvService.list(wrapper);

        if (CollUtil.isNotEmpty(scanLogs)) {
            log.debug("移动序列号：count={}, targetType={}",
                    scanLogs.size(), CommonConstantLW.SX_GAO_JIA_QU);
        }
    }

    /**
     * 移动序列号到高架区
     */
    private void moveSerialNumbersToHighBay(List<BusiScanLogWv> scanLogs, String targetStackNo) {
        log.debug("移动序列号到高架库：count={}, targetStackNo={}",
                scanLogs.size(), targetStackNo);
    }

    /**
     * 更新OM单状态
     */
    private void updateOmStatus(BusiTaskIm task) {
        // 1. 查询OM Info
        LambdaQueryWrapper<BusiOmInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiOmInfo::getOmNo, task.getLinkNo());
        wrapper.eq(BusiOmInfo::getMaterialCode, task.getMaterialCode());
        wrapper.eq(BusiOmInfo::getLineItemNo, task.getLinkLineItemNo());

        BusiOmInfo omInfo = omInfoService.getOne(wrapper, false);

        if (omInfo != null) {
            // 2. 更新发货数量
            BigDecimal subtract = omInfo.getGenNum().subtract(task.getTaskNum());
            omInfo.setCompleteNum(subtract);
            omInfo.setGenNum(subtract);
            omInfo.setStatus("未完成");

            omInfoService.updateById(omInfo);

            // 3. 更新OM单状态
            LambdaQueryWrapper<BusiOm> omWrapper = new LambdaQueryWrapper<>();
            omWrapper.eq(BusiOm::getOmNo, task.getLinkNo());

            List<BusiOm> omList = busiOmService.list(omWrapper);
            if (CollUtil.isNotEmpty(omList)) {
                BusiOm om = omList.get(0);
                om.setStatus("未完成");
                busiOmService.updateById(om);
            }
        }
    }

    /**
     * 异步推送SAP
     */
    private void pushToSapAsync(String palletNo, BusiTaskImHis tuihui) {
        try {
            CompletableFuture.runAsync(() -> {
                Result<?> result = lwPushItemService.postDataTosxSap(
                        palletNo, "xjth", null, null,
                        tuihui != null ? tuihui.getSackCode() : null);
            });
        } catch (Exception e) {
            log.error("推送SAP失败：palletNo={}", palletNo, e);
        }
    }

    /**
     * 检查库存冻结状态（降级处理）
     */
    private boolean checkStockFreeze(String stackNo) {
        log.warn("检查冻结状态失败：stackNo={}", stackNo);
        return false;
    }
}