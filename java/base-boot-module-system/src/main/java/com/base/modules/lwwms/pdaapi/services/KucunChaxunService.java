package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 库存查询服务
 * 功能说明：仓库库存查询业务
 * - 按仓库/库位/物料查询库存
 * - 库存状态检查
 * - 冻结库存处理
 * - 库存汇总统计
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KucunChaxunService {

    private final IBusiStockWvService busiStockWvService;

    /**
     * 库存查询
     */
    public List<StockInfo> kucunChaxun(ApiEntity apiEntity) {
        String warehouseCode = apiEntity.getQuery02();
        String binNo = apiEntity.getQuery03();
        String materialCode = apiEntity.getQuery04();
        String status = apiEntity.getQuery05();

        log.info("开始库存查询：warehouse={}, binNo={}, materialCode={}, status={}",
                warehouseCode, binNo, materialCode, status);

        try {
            LambdaQueryWrapper<BusiStockWv> wrapper = buildQueryWrapper(warehouseCode, binNo, materialCode, status);
            List<BusiStockWv> stockList = busiStockWvService.list(wrapper);
            List<StockInfo> result = convertToStockInfo(stockList);

            log.info("库存查询完成，共{}条记录", result.size());
            return result;
        } catch (Exception e) {
            log.error("库存查询失败", e);
            throw new RuntimeException("T001(130):库存查询失败：" + e.getMessage());
        }
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<BusiStockWv> buildQueryWrapper(String warehouseCode, String binNo,
                                                              String materialCode, String status) {
        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();

        if (StrUtil.isNotEmpty(warehouseCode)) {
            wrapper.eq(BusiStockWv::getWarehouseCode, warehouseCode);
        }
        if (StrUtil.isNotEmpty(binNo)) {
            wrapper.eq(BusiStockWv::getStorageCode, binNo);
        }
        if (StrUtil.isNotEmpty(materialCode)) {
            wrapper.eq(BusiStockWv::getMaterialCode, materialCode);
        }

        // 只查有库存
        wrapper.gt(BusiStockWv::getStockNum, BigDecimal.ZERO);

        // 冻结状态
        if (StrUtil.isNotEmpty(status)) {
            if ("freeze".equals(status)) {
                wrapper.eq(BusiStockWv::getFreezeStatus, "1");
            } else if ("normal".equals(status)) {
                wrapper.eq(BusiStockWv::getFreezeStatus, "0");
            }
        }

        return wrapper;
    }

    /**
     * 转换返回对象
     */
    private List<StockInfo> convertToStockInfo(List<BusiStockWv> stockList) {
        List<StockInfo> result = new ArrayList<>();
        for (BusiStockWv stock : stockList) {
            StockInfo info = new StockInfo();
            info.setStockId(stock.getId());
            info.setWarehouseCode(stock.getWarehouseCode());
            info.setBinNo(stock.getStorageCode());
            info.setMaterialCode(stock.getMaterialCode());
            info.setMaterialName(stock.getMaterialName());
            info.setStockNum(stock.getStockNum());
            info.setUnit(stock.getUnit());
            info.setBatchNo(stock.getBatchNo());
            info.setFreezeStatus(stock.getFreezeStatus());
            info.setStackNo(stock.getStackNo());
            result.add(info);
        }
        return result;
    }

    /**
     * 查询空库位
     */
    public List<String> queryEmptyBins(String warehouseCode) {
        log.info("查询空库位：warehouse={}", warehouseCode);
        try {
            LambdaQueryWrapper<BusiStockWv> stockWrapper = new LambdaQueryWrapper<>();
            stockWrapper.eq(BusiStockWv::getWarehouseCode, warehouseCode);
            stockWrapper.gt(BusiStockWv::getStockNum, BigDecimal.ZERO);
            stockWrapper.isNotNull(BusiStockWv::getStorageCode);

            List<BusiStockWv> stockList = busiStockWvService.list(stockWrapper);
            List<String> occupiedBins = stockList.stream()
                    .map(BusiStockWv::getStorageCode)
                    .filter(StrUtil::isNotEmpty)
                    .distinct()
                    .collect(Collectors.toList());

            log.info("空库位查询完成");
            return new ArrayList<>();
        } catch (Exception e) {
            log.error("空库位查询失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 库存汇总统计
     */
    public StockSummary stockSummary(String warehouseCode) {
        log.info("库存汇总统计：warehouse={}", warehouseCode);
        try {
            LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
            if (StrUtil.isNotEmpty(warehouseCode)) {
                wrapper.eq(BusiStockWv::getWarehouseCode, warehouseCode);
            }
            wrapper.gt(BusiStockWv::getStockNum, BigDecimal.ZERO);

            List<BusiStockWv> stockList = busiStockWvService.list(wrapper);
            Map<String, List<BusiStockWv>> collect = stockList.stream()
                    .collect(Collectors.groupingBy(BusiStockWv::getMaterialCode));

            StockSummary summary = new StockSummary();
            summary.setTotalItems(collect.size());
            summary.setTotalStockNum(stockList.stream()
                    .map(BusiStockWv::getStockNum)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));

            log.info("库存汇总统计完成");
            return summary;
        } catch (Exception e) {
            log.error("库存汇总统计失败", e);
            throw new RuntimeException("T001(131):库存汇总统计失败：" + e.getMessage());
        }
    }

    /**
     * 检查库存是否充足
     */
    public boolean checkStockSufficient(String warehouseCode, String materialCode, BigDecimal requiredNum) {
        log.info("检查库存充足性：warehouse={}, materialCode={}, requiredNum={}",
                warehouseCode, materialCode, requiredNum);

        try {
            LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiStockWv::getWarehouseCode, warehouseCode);
            wrapper.eq(BusiStockWv::getMaterialCode, materialCode);
            wrapper.gt(BusiStockWv::getStockNum, BigDecimal.ZERO);

            List<BusiStockWv> stockList = busiStockWvService.list(wrapper);
            if (CollUtil.isEmpty(stockList)) {
                return false;
            }

            BigDecimal totalStock = stockList.stream()
                    .map(BusiStockWv::getStockNum)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            boolean sufficient = totalStock.compareTo(requiredNum) >= 0;
            log.info("库存检查结果：{}", sufficient);
            return sufficient;
        } catch (Exception e) {
            log.error("库存检查失败", e);
            return false;
        }
    }

    // ==================== 内部实体 ====================
    public static class StockInfo {
        private String stockId;
        private String warehouseCode;
        private String binNo;
        private String materialCode;
        private String materialName;
        private BigDecimal stockNum;
        private String unit;
        private String batchNo;
        private String freezeStatus;
        private String stackNo;

        public String getStockId() {return stockId;}
        public void setStockId(String stockId) {this.stockId = stockId;}
        public String getWarehouseCode() {return warehouseCode;}
        public void setWarehouseCode(String warehouseCode) {this.warehouseCode = warehouseCode;}
        public String getBinNo() {return binNo;}
        public void setBinNo(String binNo) {this.binNo = binNo;}
        public String getMaterialCode() {return materialCode;}
        public void setMaterialCode(String materialCode) {this.materialCode = materialCode;}
        public String getMaterialName() {return materialName;}
        public void setMaterialName(String materialName) {this.materialName = materialName;}
        public BigDecimal getStockNum() {return stockNum;}
        public void setStockNum(BigDecimal stockNum) {this.stockNum = stockNum;}
        public String getUnit() {return unit;}
        public void setUnit(String unit) {this.unit = unit;}
        public String getBatchNo() {return batchNo;}
        public void setBatchNo(String batchNo) {this.batchNo = batchNo;}
        public String getFreezeStatus() {return freezeStatus;}
        public void setFreezeStatus(String freezeStatus) {this.freezeStatus = freezeStatus;}
        public String getStackNo() {return stackNo;}
        public void setStackNo(String stackNo) {this.stackNo = stackNo;}
    }

    public static class StockSummary {
        private Integer totalItems;
        private BigDecimal totalStockNum;

        public Integer getTotalItems() {return totalItems;}
        public void setTotalItems(Integer totalItems) {this.totalItems = totalItems;}
        public BigDecimal getTotalStockNum() {return totalStockNum;}
        public void setTotalStockNum(BigDecimal totalStockNum) {this.totalStockNum = totalStockNum;}
    }
}