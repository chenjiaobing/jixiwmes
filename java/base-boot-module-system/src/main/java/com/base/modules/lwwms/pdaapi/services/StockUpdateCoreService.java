package com.base.modules.lwwms.pdaapi.services;

import org.springframework.beans.BeanUtils;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.util.WmsCheckUtil;
import com.base.modules.wms.util.WmsStockUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 库存更新核心服务
 *
 * 功能描述：仓库库存更新的核心业务逻辑
 * - 插入负库存（占用库存扣减）
 * - 释放良品库存（占用转良品）
 * - 生成下架库存
 * - 线下特殊库存更新逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockUpdateCoreService {

    private final IBusiStockService busiStockService;
    private final IBusiStockWvService busiStockWvService;
    private final ISysDictService dictService;
    private final WmsCheckUtil wmsCheckUtil;

    // 常量定义
    private static final String XIAJIACHECK_DEFAULT = "0,1,1,1,0";

    /**
     * 库存更新主方法
     */
    public void updateStock(BusiStockWv stockWv, BigDecimal qty, String boxNo, String type, String taskNo) {
        log.info("开始库存更新：taskNo={}, boxNo={}, qty={}", taskNo, boxNo, qty);

        try {
            // 1. 插入负库存（占用库存扣减）
            createNegativeStock(stockWv, qty, taskNo);

            // 2. 如果是良品库位，释放占用库存
            if (CommonConstantLW.BUSI_STOCK_TYPE_LP.equals(stockWv.getStorageType())) {
                releaseGoodStock(stockWv, qty, taskNo);
            }

            // 3. 生成下架库存（部分类型不生成）
            if (shouldGenerateXiajiaStock(type)) {
                createXiajiaStock(stockWv, qty, boxNo, taskNo);
            }

            log.info("库存更新完成：taskNo={}", taskNo);
        } catch (Exception e) {
            log.error("库存更新失败：taskNo={}", taskNo, e);
            throw new RuntimeException("库存更新失败：" + e.getMessage());
        }
    }

    /**
     * 库存更新（线下版本，带库位参数）
     */
    public void updateStockSx(BusiStockWv stockWv, BigDecimal qty, String boxNo, String type,
                              String taskNo, String binNo) {
        log.info("开始库存更新（线下版）：taskNo={}, boxNo={}, binNo={}, qty={}", taskNo, boxNo, binNo, qty);

        try {
            // 1. 插入负库存
            createNegativeStock(stockWv, qty, taskNo);

            // 2. 如果是良品库位，释放占用库存
            if (CommonConstantLW.BUSI_STOCK_TYPE_LP.equals(stockWv.getStorageType())) {
                releaseGoodStockSx(stockWv, qty, taskNo, binNo);
            }

            // 3. 生成下架库存
            if (shouldGenerateXiajiaStock(type)) {
                createXiajiaStock(stockWv, qty, boxNo, taskNo);
            }

            log.info("库存更新完成（线下版）：taskNo={}", taskNo);
        } catch (Exception e) {
            log.error("库存更新失败（线下版）：taskNo={}", taskNo, e);
            throw new RuntimeException("库存更新失败：" + e.getMessage());
        }
    }

    // ==================== 核心业务方法 ====================

    /**
     * 插入负库存（占用库存扣减）
     */
    private void createNegativeStock(BusiStockWv stockWv, BigDecimal qty, String taskNo) {
        BusiStock negativeStock = new BusiStock();
        BeanUtils.copyProperties(stockWv, negativeStock);

        negativeStock.setStockNum(qty.negate());
        negativeStock.setUseableNum(qty.negate());
        negativeStock.setAttr1("任务单号:" + taskNo + " 扣减库存:" + qty.negate());

        busiStockService.save(negativeStock);
        log.debug("插入负库存：taskNo={}, qty={}", taskNo, qty.negate());
    }

    /**
     * 释放良品库存（通用版本）
     */
    private void releaseGoodStock(BusiStockWv stockWv, BigDecimal qty, String taskNo) {
        log.info("任务单号:{} 下架释放库存开始", taskNo);

        BigDecimal remainingQty = qty;
        String useType = stockWv.getUseType();

        // 1. 构建查询条件
        LambdaQueryWrapper<BusiStockWv> queryWrapper = buildReleaseStockQuery(stockWv, useType);

        // 2. 查询可释放的库存
        long startTime = System.currentTimeMillis();
        List<BusiStockWv> availableStockList = busiStockWvService.list(queryWrapper);
        long endTime = System.currentTimeMillis();
        log.info("下架 IO 耗时:{} 任务 id:{}", endTime - startTime, taskNo);

        // 3. 遍历释放库存
        if (availableStockList != null && !availableStockList.isEmpty()) {
            for (BusiStockWv taskStock : availableStockList) {
                remainingQty = releaseSingleStock(taskStock, remainingQty, taskNo);

                // 如果已释放完毕，退出循环
                if (remainingQty.compareTo(BigDecimal.ZERO) == 0) {
                    break;
                }
            }
        } else {
            log.info("任务单号:{} 下架释放库存未找到可释放库存", taskNo);
        }

        // 4. 记录日志
        BigDecimal releasedQty = qty.subtract(remainingQty);
        log.info("任务单号:{} 下架应释放库存{} 下架实际释放库存:{}", taskNo, qty, releasedQty);
    }

    /**
     * 释放良品库存（线下版本，带库位检查）
     */
    private void releaseGoodStockSx(BusiStockWv stockWv, BigDecimal qty, String taskNo, String binNo) {
        log.info("任务单号:{} 下架释放库存开始（线下版，binNo={})", taskNo, binNo);

        BigDecimal remainingQty = qty;
        String useType = stockWv.getUseType();

        // 1. 构建查询条件（增加库位检查）
        LambdaQueryWrapper<BusiStockWv> queryWrapper = buildReleaseStockQuery(stockWv, useType);
        if (StrUtil.isNotBlank(binNo)) {
            queryWrapper.eq(BusiStockWv::getBinv, binNo);
        }

        // 2. 查询可释放的库存
        List<BusiStockWv> availableStockList = busiStockWvService.list(queryWrapper);

        // 3. 遍历释放库存
        if (availableStockList != null && !availableStockList.isEmpty()) {
            for (BusiStockWv taskStock : availableStockList) {
                remainingQty = releaseSingleStock(taskStock, remainingQty, taskNo);

                if (remainingQty.compareTo(BigDecimal.ZERO) == 0) {
                    break;
                }
            }
        }

        // 4. 记录日志
        BigDecimal releasedQty = qty.subtract(remainingQty);
        log.info("任务单号:{} 下架应释放库存{} 下架实际释放库存:{} (线下版)", taskNo, qty, releasedQty);
    }

    /**
     * 释放单个库存记录
     */
    private BigDecimal releaseSingleStock(BusiStockWv taskStock, BigDecimal remainingQty, String taskNo) {
        BigDecimal stockNum = taskStock.getStockNum();

        if (stockNum.compareTo(remainingQty) >= 0) {
            // 当前库存记录足够释放
            releaseExactStock(taskStock, remainingQty, taskNo);
            return BigDecimal.ZERO;
        } else {
            // 当前库存记录不足，全部释放
            releaseExactStock(taskStock, stockNum, taskNo);
            return remainingQty.subtract(stockNum);
        }
    }

    /**
     * 释放精确数量的库存
     */
    private void releaseExactStock(BusiStockWv taskStock, BigDecimal qty, String taskNo) {
        // 1. 扣减占用库存（负数）
        BusiStock decreaseStock = new BusiStock();
        BeanUtils.copyProperties(taskStock, decreaseStock);
        decreaseStock.setStockNum(qty.negate());
        decreaseStock.setUseableNum(qty.negate());
        decreaseStock.setAttr1("任务单号:" + taskNo + " 下架释放库存:" + qty.negate());
        busiStockService.save(decreaseStock);

        // 2. 增加良品库存（正数）
        BusiStock increaseStock = new BusiStock();
        BeanUtils.copyProperties(taskStock, increaseStock);
        increaseStock.setStorageType(CommonConstantLW.BUSI_STOCK_TYPE_LP);
        increaseStock.setStockNum(qty);
        increaseStock.setUseableNum(qty);
        increaseStock.setAttr1("任务单号:" + taskNo + " 下架释放库存:" + qty);

        String uniqueNo = WmsStockUtil.getUniqueNo(increaseStock);
        increaseStock.setUniqueNo(uniqueNo);
        busiStockService.save(increaseStock);

        log.debug("释放库存：taskNo={}, qty={}", taskNo, qty);
    }

    /**
     * 生成下架库存
     */
    private void createXiajiaStock(BusiStockWv stockWv, BigDecimal qty, String boxNo, String taskNo) {
        BusiStock xiajiaStock = new BusiStock();
        BeanUtils.copyProperties(stockWv, xiajiaStock);

        xiajiaStock.setStorageCode(""); // 清空库位
        xiajiaStock.setStockNum(qty);
        xiajiaStock.setUseableNum(qty);

        if (StrUtil.isNotBlank(boxNo)) {
            xiajiaStock.setStackNo(boxNo);
        }

        xiajiaStock.setStorageType(CommonConstantLW.BUSI_STOCK_TYPE_ZY); // 设置为占用状态

        String uniqueNo = WmsStockUtil.getUniqueNo(xiajiaStock);
        xiajiaStock.setUniqueNo(uniqueNo);

        busiStockService.save(xiajiaStock);
        log.debug("生成下架库存：taskNo={}, boxNo={}, qty={}", taskNo, boxNo, qty);
    }

    // ==================== 辅助方法 ====================

    /**
     * 构建释放库存查询条件
     */
    private LambdaQueryWrapper<BusiStockWv> buildReleaseStockQuery(BusiStockWv stockWv, String useType) {
        LambdaQueryWrapper<BusiStockWv> queryWrapper = new LambdaQueryWrapper<>();

        // 基本条件
        queryWrapper.ne(BusiStockWv::getStackNo, stockWv.getStackNo());
        queryWrapper.eq(BusiStockWv::getMaterialCode, stockWv.getMaterialCode());
        queryWrapper.eq(BusiStockWv::getStorageType, CommonConstantLW.BUSI_STOCK_TYPE_ZY);
        queryWrapper.gt(BusiStockWv::getStockNum, 0);
        queryWrapper.ne(BusiStockWv::getStorageCode, "");
        queryWrapper.isNotNull(BusiStockWv::getStorageCode);
        queryWrapper.eq(BusiStockWv::getWarehouseCode, stockWv.getWarehouseCode());

        // 获取下架检查配置
        String xiajiacheck = getXiajiaCheckConfig();
        String[] checks = parseXiajiaCheckConfig(xiajiacheck);

        // 应用各种检查策略
        applySupplierCondition(queryWrapper, stockWv.getSupplierCode(), checks[0]);
        applyBinCondition(queryWrapper, stockWv.getBinv(), checks[1]);
        applyBatchCondition(queryWrapper, stockWv.getImBatchNo(), checks[2]);
        applyUseTypeCondition(queryWrapper, useType, checks[3]);
        applyStorageCodeCondition(queryWrapper, stockWv.getStorageCode(), checks[4]);

        return queryWrapper;
    }

    /**
     * 获取下架检查配置
     */
    private String getXiajiaCheckConfig() {
        try {
            return dictService.getTextByCode("BusiXijiaConfig", "xiajiacheck");
        } catch (Exception e) {
            log.warn("获取下架检查配置失败，使用默认配置", e);
            return XIAJIACHECK_DEFAULT;
        }
    }

    /**
     * 解析下架检查配置
     */
    private String[] parseXiajiaCheckConfig(String config) {
        String[] checks = new String[]{"0", "1", "1", "1", "0"};
        try {
            String[] split = config.split(",");
            if (split.length >= 5) {
                checks = split;
            }
        } catch (Exception e) {
            log.warn("解析下架检查配置失败", e);
        }
        return checks;
    }

    /**
     * 应用供应商条件
     */
    private void applySupplierCondition(LambdaQueryWrapper<BusiStockWv> wrapper,
                                        String supplierCode, String checkFlag) {
        if (!"1".equals(checkFlag)) {
            return;
        }

        if (StrUtil.isNotBlank(supplierCode)) {
            wrapper.eq(BusiStockWv::getSupplierCode, supplierCode);
        } else {
            wrapper.and(w -> w.eq(BusiStockWv::getSupplierCode, "")
                    .or().isNull(BusiStockWv::getSupplierCode));
        }
    }

    /**
     * 应用 BIN 码条件
     */
    private void applyBinCondition(LambdaQueryWrapper<BusiStockWv> wrapper,
                                   String binv, String checkFlag) {
        if (!"1".equals(checkFlag)) {
            return;
        }

        if (StrUtil.isNotBlank(binv)) {
            wrapper.eq(BusiStockWv::getBinv, binv);
        } else {
            wrapper.and(w -> w.eq(BusiStockWv::getBinv, "")
                    .or().isNull(BusiStockWv::getBinv));
        }
    }

    /**
     * 应用批次条件
     */
    private void applyBatchCondition(LambdaQueryWrapper<BusiStockWv> wrapper,
                                     String imBatchNo, String checkFlag) {
        if (!"1".equals(checkFlag)) {
            return;
        }

        if (StrUtil.isNotBlank(imBatchNo)) {
            wrapper.eq(BusiStockWv::getImBatchNo, imBatchNo);
        } else {
            wrapper.and(w -> w.eq(BusiStockWv::getImBatchNo, "")
                    .or().isNull(BusiStockWv::getImBatchNo));
        }
    }

    /**
     * 应用特殊库存类型条件
     */
    private void applyUseTypeCondition(LambdaQueryWrapper<BusiStockWv> wrapper,
                                       String useType, String checkFlag) {
        if (!"1".equals(checkFlag)) {
            return;
        }

        String finalUseType = useType;
        if (StrUtil.isNotBlank(finalUseType)) {
            finalUseType = finalUseType.toUpperCase();
        }

        if (StrUtil.isBlank(finalUseType) || "Z".equalsIgnoreCase(finalUseType)) {
            wrapper.and(w -> w.eq(BusiStockWv::getUseType, "")
                    .or().isNull(BusiStockWv::getUseType)
                    .or().eq(BusiStockWv::getUseType, "Z"));
        } else {
            wrapper.eq(BusiStockWv::getUseType, finalUseType);
        }
    }

    /**
     * 应用库位条件
     */
    private void applyStorageCodeCondition(LambdaQueryWrapper<BusiStockWv> wrapper,
                                           String storageCode, String checkFlag) {
        if (!"1".equals(checkFlag)) {
            return;
        }

        if (StrUtil.isNotBlank(storageCode)) {
            wrapper.eq(BusiStockWv::getStorageCode, storageCode);
        }
    }

    /**
     * 判断是否应该生成下架库存
     */
    private boolean shouldGenerateXiajiaStock(String type) {
        return wmsCheckUtil.getIsGenTaskByType(type);
    }
}