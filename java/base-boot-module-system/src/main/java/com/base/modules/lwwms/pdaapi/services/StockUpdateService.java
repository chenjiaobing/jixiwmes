package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.util.WmsStockUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 库存更新服务
 *
 * 功能描述：仓库库存更新业务逻辑
 * - 负库存插入
 * - 占用库存转良品
 * - 下架库存生成
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class StockUpdateService {

    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private IBusiStockWvService busiStockWvService;

    @Autowired
    private ISysDictService dictService;

    /**
     * 更新库存方法（下架场景）
     */
    public void updateStock(BusiStockWv stockWv, BigDecimal big, String boxNo, String type, String taskNo) {
        // 1. 插入负库存
        createNegativeStock(stockWv, big);

        // 2. 如果是良品库位，释放占用库存
        if (CommonConstantLW.BUSI_STOCK_TYPE_LP.equals(stockWv.getStorageType())) {
            releaseGoodStock(stockWv, big, taskNo);
        }

        // 3. 生成下架库存
        if (shouldGenerateXiajiaStock(type)) {
            createXiajiaStock(stockWv, big, boxNo);
        }
    }

    /**
     * 更新库存方法（带库位参数）
     */
    public void updateStockSx(BusiStockWv stockWv, BigDecimal big, String boxNo, String type, String taskNo, String binNo) {
        log.info("updateStockSx 方法待实现，taskNo={}", taskNo);
    }

    /**
     * 创建负库存
     */
    private void createNegativeStock(BusiStockWv stockWv, BigDecimal big) {
        BusiStock fkc = new BusiStock();
        BeanUtils.copyProperties(stockWv, fkc);
        fkc.setStockNum(big.negate());
        fkc.setUseableNum(big.negate());
        busiStockService.save(fkc);
        log.debug("创建负库存：{}", big.negate());
    }

    /**
     * 释放良品库存
     */
    private void releaseGoodStock(BusiStockWv stockWv, BigDecimal big, String taskNo) {
        log.info("任务单号:{} 下架释放库存开始", taskNo);

        BigDecimal remainingAmount = big;
        String useType = stockWv.getUseType();

        // 1. 构建查询条件
        LambdaQueryWrapper<BusiStockWv> qwStockWv = buildReleaseStockQuery(stockWv, useType);

        // 2. 查询可释放的库存
        long start = System.currentTimeMillis();
        List<BusiStockWv> availableStockList = busiStockWvService.list(qwStockWv);
        long end = System.currentTimeMillis();
        log.info("下架 IO 耗时:{} 任务 id:{}", end - start, taskNo);

        // 3. 处理释放逻辑
        if (availableStockList != null && !availableStockList.isEmpty()) {
            for (BusiStockWv taskStock : availableStockList) {
                BigDecimal stockNum = taskStock.getStockNum();

                if (stockNum.compareTo(remainingAmount) >= 0) {
                    releaseStock(taskStock, remainingAmount, taskNo, "足额释放");
                    remainingAmount = BigDecimal.ZERO;
                } else {
                    releaseStock(taskStock, stockNum, taskNo, "部分释放");
                    remainingAmount = remainingAmount.subtract(stockNum);
                }

                if (remainingAmount.compareTo(BigDecimal.ZERO) == 0) {
                    break;
                }
            }
        } else {
            log.info("任务单号:{} 下架释放库存未找到可释放库存", taskNo);
        }

        log.info("任务单号:{} 下架应释放库存{} 下架实际释放库存:{}", taskNo, big, big.subtract(remainingAmount));
    }

    /**
     * 构建释放库存查询条件
     */
    private LambdaQueryWrapper<BusiStockWv> buildReleaseStockQuery(BusiStockWv stockWv, String useType) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.ne(BusiStockWv::getStackNo, stockWv.getStackNo());
        qwStockWv.eq(BusiStockWv::getMaterialCode, stockWv.getMaterialCode());

        // 获取下架检查配置
        String xiajiacheck = "";
        try {
            xiajiacheck = dictService.getTextByCode("BusiXijiaConfig", "xiajiacheck");
        } catch (Exception e) {
            log.warn("获取下架配置失败，使用默认值");
            xiajiacheck = "0,1,1,1,0";
        }

        String[] checks = parseCheckConfig(xiajiacheck);
        String kucunTypeCheck = checks[0];
        String batchCheck = checks[1];
        String chuweiCheck = checks[2];
        String supCheck = checks[3];
        String binCheck = checks[4];

        // 供应商检查
        if ("1".equals(supCheck)) {
            applySupplierCondition(qwStockWv, stockWv.getSupplierCode());
        }

        // 库位检查
        if ("1".equals(binCheck)) {
            applyBinCondition(qwStockWv, stockWv.getBinv());
        }

        // 储位检查
        if ("1".equals(chuweiCheck)) {
            qwStockWv.eq(BusiStockWv::getStorageCode, stockWv.getStorageCode());
        }

        // 批次检查
        if ("1".equals(batchCheck)) {
            applyBatchCondition(qwStockWv, stockWv.getImBatchNo());
        }

        // 特殊库存类型检查
        if ("1".equals(kucunTypeCheck)) {
            applyUseTypeCondition(qwStockWv, useType);
        }

        // 其他固定条件
        qwStockWv.eq(BusiStockWv::getStorageType, CommonConstantLW.BUSI_STOCK_TYPE_ZY);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.ne(BusiStockWv::getStorageCode, "");
        qwStockWv.isNotNull(BusiStockWv::getStorageCode);
        qwStockWv.eq(BusiStockWv::getWarehouseCode, stockWv.getWarehouseCode());

        return qwStockWv;
    }

    /**
     * 解析检查配置
     */
    private String[] parseCheckConfig(String config) {
        String[] result = new String[]{"0", "1", "1", "1", "0"};
        try {
            if (StrUtil.isNotBlank(config)) {
                String[] split = config.split(",");
                System.arraycopy(split, 0, result, 0, Math.min(split.length, result.length));
            }
        } catch (Exception e) {
            log.warn("解析下架检查配置失败，使用默认值", e);
        }
        return result;
    }

    /**
     * 应用供应商条件
     */
    private void applySupplierCondition(LambdaQueryWrapper<BusiStockWv> qw, String supplierCode) {
        if (StrUtil.isNotBlank(supplierCode)) {
            qw.eq(BusiStockWv::getSupplierCode, supplierCode);
        } else {
            qw.and(q -> q.eq(BusiStockWv::getSupplierCode, "").or().isNull(BusiStockWv::getSupplierCode));
        }
    }

    /**
     * 应用库位条件
     */
    private void applyBinCondition(LambdaQueryWrapper<BusiStockWv> qw, String binv) {
        if (StrUtil.isNotBlank(binv)) {
            qw.eq(BusiStockWv::getBinv, binv);
        } else {
            qw.and(q -> q.eq(BusiStockWv::getBinv, "").or().isNull(BusiStockWv::getBinv));
        }
    }

    /**
     * 应用批次条件
     */
    private void applyBatchCondition(LambdaQueryWrapper<BusiStockWv> qw, String imBatchNo) {
        if (StrUtil.isNotBlank(imBatchNo)) {
            qw.eq(BusiStockWv::getImBatchNo, imBatchNo);
        } else {
            qw.and(q -> q.eq(BusiStockWv::getImBatchNo, "").or().isNull(BusiStockWv::getImBatchNo));
        }
    }

    /**
     * 应用库存类型条件
     */
    private void applyUseTypeCondition(LambdaQueryWrapper<BusiStockWv> qw, String useType) {
        if (StrUtil.isNotBlank(useType)) {
            useType = useType.toUpperCase();
        }
        if (StrUtil.isBlank(useType) || "Z".equalsIgnoreCase(useType)) {
            qw.and(q -> q.eq(BusiStockWv::getUseType, "").or().isNull(BusiStockWv::getUseType).or().eq(BusiStockWv::getUseType, "Z"));
        } else {
            qw.eq(BusiStockWv::getUseType, useType);
        }
    }

    /**
     * 执行库存释放
     */
    private void releaseStock(BusiStockWv taskStock, BigDecimal amount, String taskNo, String type) {
        // 1. 创建负的占用库存
        BusiStock taskFkc = new BusiStock();
        BeanUtils.copyProperties(taskStock, taskFkc);
        taskFkc.setStockNum(amount.negate());
        taskFkc.setUseableNum(amount.negate());
        taskFkc.setAttr1("任务单号:" + taskNo + " " + type + ":" + amount.negate());
        busiStockService.save(taskFkc);

        // 2. 创建正的良品库存
        BusiStock taskZkc = new BusiStock();
        BeanUtils.copyProperties(taskStock, taskZkc);
        taskZkc.setStorageType(CommonConstantLW.BUSI_STOCK_TYPE_LP);
        taskZkc.setStockNum(amount);
        taskZkc.setUseableNum(amount);
        taskZkc.setAttr1("任务单号:" + taskNo + " " + type + ":" + amount);
        String stockNo = WmsStockUtil.getUniqueNo(taskZkc);
        taskZkc.setUniqueNo(stockNo);
        busiStockService.save(taskZkc);

        log.debug("{}库存：{} 任务号{}", type, amount, taskNo);
    }

    /**
     * 是否应该生成下架库存
     */
    private boolean shouldGenerateXiajiaStock(String type) {
        return true;
    }

    /**
     * 创建下架库存
     */
    private void createXiajiaStock(BusiStockWv stockWv, BigDecimal big, String boxNo) {
        BusiStock xjkc = new BusiStock();
        BeanUtils.copyProperties(stockWv, xjkc);
        xjkc.setStorageCode("");
        xjkc.setStockNum(big);
        xjkc.setUseableNum(big);
        if (StrUtil.isNotBlank(boxNo)) {
            xjkc.setStackNo(boxNo);
        }
        xjkc.setStorageType(CommonConstantLW.BUSI_STOCK_TYPE_ZY);
        String stockNo = WmsStockUtil.getUniqueNo(xjkc);
        xjkc.setUniqueNo(stockNo);
        busiStockService.save(xjkc);
        log.debug("创建下架库存：{} 箱号:{}", big, boxNo);
    }
}