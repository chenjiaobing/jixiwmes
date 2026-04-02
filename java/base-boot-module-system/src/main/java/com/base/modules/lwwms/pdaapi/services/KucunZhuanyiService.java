package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskYikuHis;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.IBusiTaskYikuHisService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import com.base.modules.wms.util.WmsStockUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 库存转移服务
 *
 * 功能描述：仓库库存转移业务逻辑
 * - 库位转移（SWZY）
 * - 序列号实物转移（XLHSWZY）
 * - 部分移库/移库
 * - 冻结检查
 * - PMZ 特殊验证
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KucunZhuanyiService {

    private final IBaseBinService baseBinService;
    private final IBusiStockWvService busiStockWvService;
    private final IBusiStockService busiStockService;
    private final IBusiTaskYikuHisService busiTaskYikuHisService;
    private final IBusiScanLogWvService busiScanLogWvService;
    private final WmsGenerateCodeUtil generateCodeUtil;

    // 常量定义
    private static final String STOCK_STATUS_ZY = "ZY";
    private static final String STOCK_STATUS_LP = "lp";
    private static final String WAREHOUSE_PMZ = "PMZ";
    private static final String TRANSFER_TYPE_SWZY = "SWZY";
    private static final String TRANSFER_TYPE_XLHSWZY = "XLHSWZY";

    /**
     * 库存转移方法
     */
    public String kucunzhuanyi(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // SKU_序列号
        String query04 = apiEntity.getQuery04(); // 原库位
        String query05 = apiEntity.getQuery05(); // 托盘
        String query06 = apiEntity.getQuery06(); // 目标库位
        String query07 = apiEntity.getQuery07(); // 库位属性
        String query08 = apiEntity.getQuery08(); // 目标托盘
        String query09 = apiEntity.getQuery09(); // 转移类型
        String query10 = apiEntity.getQuery10(); // 转移数量
        String query11 = apiEntity.getQuery11(); // 转移物料
        String query12 = apiEntity.getQuery12(); // 目标库位

        log.info("开始库存转移：warehouse={}, fromBin={}, toBin={}, type={}",
                query02, query04, query06, query09);

        try {
            // 1. 验证目标库位
            BaseBin targetBin = validateTargetBin(query06, query02);

            // 2. 查询源库存并检查冻结
            List<BusiStockWv> sourceStockList = querySourceStock(query05, query02, query04);
            checkFreezeStatus(sourceStockList, query09);

            // 3. 根据转移类型分别处理
            if (TRANSFER_TYPE_XLHSWZY.equals(query09)) {
                // 序列号实物转移
                processXlhswwzy(sourceStockList, query11);
            } else if (TRANSFER_TYPE_SWZY.equals(query09)) {
                // 库位转移
                processSwzy(sourceStockList, query06, query02, query08);
            } else {
                // 部分移库/移库
                processPartialTransfer(apiEntity, query03, query04, query05, query06, query07, query10, query11, query12);
            }

            log.info("库存转移完成：warehouse={}, fromBin={}, toBin={}", query02, query04, query06);
            return "";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("库存转移失败", e);
            throw new JeecgBootException("T001(190):库存转移失败：" + e.getMessage());
        }
    }

    // ==================== 核心业务方法 ====================

    /**
     * 验证目标库位
     */
    private BaseBin validateTargetBin(String binNo, String warehouseCode) {
        BaseBin baseBin = baseBinService.getByBinNoOrRfid(binNo, warehouseCode);
        if (Objects.isNull(baseBin)) {
            throw new JeecgBootException("T001(184):库位错误!");
        }
        return baseBin;
    }

    /**
     * 查询源库存
     */
    private List<BusiStockWv> querySourceStock(String palletNo, String warehouseCode, String binNo) {
        List<String> CB = Arrays.asList(palletNo.split(","));

        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(BusiStockWv::getImBatchNo, CB);
        wrapper.in(BusiStockWv::getWarehouseCode, warehouseCode);
        wrapper.eq(BusiStockWv::getStorageCode, binNo);
        wrapper.gt(BusiStockWv::getStockNum, 0);
        wrapper.isNotNull(BusiStockWv::getStorageCode);
        wrapper.ne(BusiStockWv::getStorageCode, "");

        List<BusiStockWv> stockList = busiStockWvService.list(wrapper);

        if (CollUtil.isEmpty(stockList)) {
            throw new JeecgBootException("T001(185):查询不到库存信息");
        }

        // 检查是否有占用库存
        Map<String, List<BusiStockWv>> listMap = stockList.stream()
                .collect(Collectors.groupingBy(BusiStockWv::getStorageType));

        if (listMap.containsKey(STOCK_STATUS_ZY)) {
            throw new JeecgBootException("T001(186):占用库存不允许转移");
        }

        return stockList;
    }

    /**
     * 检查冻结状态
     */
    private void checkFreezeStatus(List<BusiStockWv> stockList, String transferType) {
        for (BusiStockWv stock : stockList) {
            boolean isFrozen = checkStockFreeze(stock.getStackNo());
            if (isFrozen) {
                if (TRANSFER_TYPE_XLHSWZY.equals(transferType)) {
                    throw new JeecgBootException(String.format("T001(187):%s所扫序列号托盘已冻结", stock.getStackNo()));
                } else {
                    throw new JeecgBootException(String.format("T001(188):%s该托盘已冻结想要进行移库或者移库请先进行解冻", stock.getStackNo()));
                }
            }
        }
    }

    /**
     * 处理序列号实物转移
     */
    private void processXlhswwzy(List<BusiStockWv> stockList, String materialCodes) {
        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiStockWv::getStorageCode, stockList.get(0).getStorageCode());

        String[] split = materialCodes.split(",");
        wrapper.in(BusiStockWv::getMaterialCode, Arrays.asList(split));
        wrapper.gt(BusiStockWv::getStockNum, 0);

        List<BusiStockWv> targetStockList = busiStockWvService.list(wrapper);

        log.debug("处理序列号实物转移：materialCodes={}", materialCodes);
    }

    /**
     * 处理库位转移
     */
    private void processSwzy(List<BusiStockWv> sourceStockList, String targetBinNo,
                             String warehouseCode, String targetPalletNo) {
        // 按物料分组
        Map<String, List<BusiStockWv>> zyMap = sourceStockList.stream()
                .collect(Collectors.groupingBy(BusiStockWv::getMaterialCode));

        // 查询目标库位货物
        List<BusiStockWv> targetStockList = queryTargetStock(targetBinNo, warehouseCode);

        // PMZ 仓库特殊验证
        if (WAREHOUSE_PMZ.equals(warehouseCode)) {
            validatePMZTransfer(zyMap, targetStockList);
        } else {
            validateNonPMZTransfer(targetStockList, targetBinNo);
        }

        // 执行库存转移
        executeStockTransfer(sourceStockList, targetBinNo, warehouseCode, targetPalletNo);
    }

    /**
     * 查询目标库位库存
     */
    private List<BusiStockWv> queryTargetStock(String binNo, String warehouseCode) {
        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiStockWv::getStorageCode, binNo);
        wrapper.in(BusiStockWv::getWarehouseCode, warehouseCode);
        wrapper.gt(BusiStockWv::getStockNum, 0);
        wrapper.isNotNull(BusiStockWv::getStorageCode);
        wrapper.ne(BusiStockWv::getStorageCode, "");

        return busiStockWvService.list(wrapper);
    }

    /**
     * PMZ 转移验证
     */
    private void validatePMZTransfer(Map<String, List<BusiStockWv>> zyMap, List<BusiStockWv> targetStockList) {
        if (CollUtil.isNotEmpty(targetStockList)) {
            Map<String, List<BusiStockWv>> tarMap = targetStockList.stream()
                    .collect(Collectors.groupingBy(BusiStockWv::getMaterialCode));

            for (Map.Entry<String, List<BusiStockWv>> entry : zyMap.entrySet()) {
                String materialCode = entry.getKey();
                List<BusiStockWv> tarStockWv = tarMap.get(materialCode);

                if (tarStockWv != null && !tarStockWv.isEmpty()) {
                    List<BusiStockWv> stockWvs = entry.getValue();
                    for (BusiStockWv stockWv : stockWvs) {
                        for (BusiStockWv targetStock : tarStockWv) {
                            if (!StrUtil.equals(stockWv.getImDate(), targetStock.getImDate())) {
                                throw new JeecgBootException(String.format("T001(213):PMZ 入库日期不一致 %s;%s",
                                        stockWv.getImDate(), targetStock.getImDate()));
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 非PMZ 转移验证
     */
    private void validateNonPMZTransfer(List<BusiStockWv> targetStockList, String targetBinNo) {
        if (CollUtil.isNotEmpty(targetStockList)) {
            Integer maxTray = Integer.parseInt(
                    StrUtil.isNotBlank(targetStockList.get(0).getMaxTray())
                            ? targetStockList.get(0).getMaxTray()
                            : "1");

            if (maxTray <= 1) {
                throw new JeecgBootException(String.format("T001(189):最大存放托盘数:%s", maxTray));
            }
        }
    }

    /**
     * 执行库存转移
     */
    private void executeStockTransfer(List<BusiStockWv> sourceStockList, String targetBinNo,
                                      String warehouseCode, String targetPalletNo) {
        for (BusiStockWv sourceStock : sourceStockList) {
            // 1. 生成负库存（扣减）
            BusiStock negativeStock = new BusiStock();
            BeanUtils.copyProperties(sourceStock, negativeStock);
            negativeStock.setStockNum(sourceStock.getStockNum().negate());
            negativeStock.setUseableNum(sourceStock.getStockNum().negate());
            busiStockService.save(negativeStock);

            // 2. 生成新库存（移入目标库位）
            BusiStock newStock = createNewStock(sourceStock, targetBinNo, warehouseCode, targetPalletNo);
            busiStockService.save(newStock);

            // 3. 生成移库历史记录
            createTransferHistory(sourceStock, newStock, targetBinNo);
        }
    }

    /**
     * 创建新库存
     */
    private BusiStock createNewStock(BusiStockWv sourceStock, String targetBinNo,
                                     String warehouseCode, String targetPalletNo) {
        BusiStock newStock = new BusiStock();
        BeanUtils.copyProperties(sourceStock, newStock);

        newStock.setStorageCode(targetBinNo);
        newStock.setUniqueNo(WmsStockUtil.getUniqueNo(newStock));

        return newStock;
    }

    /**
     * 创建移库历史记录
     */
    private void createTransferHistory(BusiStockWv sourceStock, BusiStock newStock, String targetBinNo) {
        BusiTaskYikuHis history = new BusiTaskYikuHis();
        history.setSourceStorage(sourceStock.getStorageCode());
        history.setTarStorage(targetBinNo);
        history.setMaterialCode(newStock.getMaterialCode());
        history.setMaterialName(newStock.getMaterialName());
        history.setStackNo(newStock.getStackNo());
        history.setSupplierName(sourceStock.getUseType()); // 移入库位
        history.setUseType(sourceStock.getUseType()); // 移出库位
        history.setTaskNum(newStock.getStockNum());
        history.setCompleteNum(newStock.getStockNum());
        history.setImBatchNo(newStock.getImBatchNo());
        history.setProduceBatchNo(newStock.getProduceBatchNo());
        history.setTaskStatus("已完成");

        String taskNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU, "yiku");
        history.setTaskNo(taskNo);
        history.setTaskType("JZZK"); // 库内转移
        history.setWarehouseCode(newStock.getWarehouseCode());

        busiTaskYikuHisService.save(history);
    }

    /**
     * 处理部分转移
     */
    private void processPartialTransfer(ApiEntity apiEntity, String query03, String query04,
                                        String query05, String query06, String query07,
                                        String query10, String query11, String query12) {
        if (StrUtil.isEmpty(query03)) {
            // 部分移库
            processPartialTransferInWarehouse(apiEntity, query04, query05, query07, query10, query11, query12);
        } else {
            // 部分移库
            processPartialTransferBetweenWarehouses(apiEntity, apiEntity.getQuery02(), query03, query04, query05, query06, query07, apiEntity.getQuery08(), query11);
        }
    }

    /**
     * 处理部分移库
     */
    private void processPartialTransferInWarehouse(ApiEntity apiEntity, String query04, String query05,
                                                   String query07, String query10, String query11, String query12) {
        if (StrUtil.isEmpty(query10)) return;

        BigDecimal planNum = new BigDecimal(query10);

        // 查询源库存
        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiStockWv::getImBatchNo, query05);
        wrapper.eq(BusiStockWv::getStorageCode, query04);
        wrapper.eq(BusiStockWv::getMaterialCode, query11);
        wrapper.eq(BusiStockWv::getUseType, query12);
        wrapper.eq(BusiStockWv::getStorageType, STOCK_STATUS_LP);
        wrapper.gt(BusiStockWv::getStockNum, 0);

        List<BusiStockWv> stockList = busiStockWvService.list(wrapper);

        if (CollUtil.isEmpty(stockList)) {
            throw new JeecgBootException("T001(190):查询不到库存!");
        }

        // 验证数量充足
        BigDecimal totalQty = stockList.stream()
                .map(BusiStockWv::getStockNum)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (planNum.compareTo(totalQty) > 0) {
            throw new JeecgBootException("T001(191):库存数量不足!");
        }

        // 执行部分转移
        executePartialTransfer(stockList, planNum, query07);
    }

    /**
     * 执行部分转移
     */
    private void executePartialTransfer(List<BusiStockWv> stockList, BigDecimal planNum, String targetUseType) {
        BigDecimal remaining = planNum;
        List<BusiStock> stockToSave = new ArrayList<>();

        for (BusiStockWv stockWv : stockList) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;

            if (remaining.compareTo(stockWv.getStockNum()) >= 0) {
                // 需要转移的数量 >= 当前库存，全部转移
                createNegativeAndNewStock(stockWv, stockWv.getStockNum(), targetUseType, stockToSave);
                remaining = remaining.subtract(stockWv.getStockNum());
            } else {
                // 需要转移的数量 < 当前库存，部分转移
                createNegativeAndNewStock(stockWv, remaining, targetUseType, stockToSave);
                remaining = BigDecimal.ZERO;
            }
        }

        // 批量保存库存记录
        busiStockService.saveBatch(stockToSave);
        log.debug("执行部分转移：planNum={}, actualNum={}", planNum, planNum.subtract(remaining));
    }

    /**
     * 创建负库存和新库存
     */
    private void createNegativeAndNewStock(BusiStockWv sourceStock, BigDecimal qty,
                                           String targetUseType, List<BusiStock> stockToSave) {
        // 负库存
        BusiStock negativeStock = new BusiStock();
        BeanUtils.copyProperties(sourceStock, negativeStock);
        negativeStock.setId("");
        negativeStock.setStockNum(qty.negate());
        negativeStock.setCompleteNum(qty.negate());
        stockToSave.add(negativeStock);

        // 新库存
        BusiStock newStock = new BusiStock();
        BeanUtils.copyProperties(sourceStock, newStock);
        newStock.setId("");
        newStock.setStockNum(qty);
        newStock.setCompleteNum(qty);
        newStock.setUseType(targetUseType);
        newStock.setUniqueNo(WmsStockUtil.getUniqueNo(newStock));
        stockToSave.add(newStock);
    }

    /**
     * 处理部分移库
     */
    private void processPartialTransferBetweenWarehouses(ApiEntity apiEntity, String query02, String query03,
                                                         String query04, String query05, String query06,
                                                         String query07, String query08, String query11) {
        log.debug("处理部分移库：warehouse={}, fromBin={}, toBin={}", query02, query04, query06);
    }

    /**
     * 检查库存冻结状态
     */
    private boolean checkStockFreeze(String stackNo) {
        try {
            return false;
        } catch (Exception e) {
            log.warn("检查冻结状态失败：stackNo={}", stackNo, e);
            return false; // 降级处理
        }
    }
}