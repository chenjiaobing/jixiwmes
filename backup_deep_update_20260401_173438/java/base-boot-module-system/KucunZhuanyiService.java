package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.common.util.CommonConstant;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.util.GenerateCodeUtil;
import com.base.modules.wms.util.WmsStockUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.exception.JeecgBootException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 搴撳瓨杞Щ鏈嶅姟绫?
 * 
 * 鍔熻兘鎻忚堪锛氬鐞嗗簱瀛樿浆绉讳笟鍔￠€昏緫
 * - 搴撲綅杞Щ锛圫WZY锛?
 * - 搴忓垪鍙疯浆绉伙紙XLHSWZY锛?
 * - 閮ㄥ垎杞簱/杞粨
 * - 鍐荤粨妫€鏌?
 * - PMZ 鐗规畩楠岃瘉
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class KucunZhuanyiService {

    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IBusiStockWvService busiStockWvService;

    @Autowired
    private IBusiStockService busiStockService;

    @Autowired
    private IBusiTaskYikuHisService busiTaskYikuHisService;

    @Autowired
    private IBusiScanLogWvService busiScanLogWvService;

    @Autowired
    private GenerateCodeUtil generateCodeUtil;

    // 甯搁噺瀹氫箟
    private static final String STOCK_STATUS_ZY = "ZY";
    private static final String STOCK_STATUS_LP = "lp";
    private static final String WAREHOUSE_PMZ = "PMZ";
    private static final String TRANSFER_TYPE_SWZY = "SWZY";
    private static final String TRANSFER_TYPE_XLHSWZY = "XLHSWZY";

    /**
     * 搴撳瓨杞Щ鏂规硶
     * 
     * @param apiEntity API 璇锋眰鍙傛暟
     * @return 澶勭悊缁撴灉
     */
    public String kucunzhuanyi(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 浠撳簱
        String query03 = apiEntity.getQuery03(); // SKU_-搴忓垪鍙?
        String query04 = apiEntity.getQuery04(); // 鍘熶粨浣?
        String query05 = apiEntity.getQuery05(); // 鍙夋澘
        String query06 = apiEntity.getQuery06(); // 鐩爣浠撲綅
        String query07 = apiEntity.getQuery07(); // 搴撲綅灞炴€?
        String query08 = apiEntity.getQuery08(); // 鐩爣鍙夋澘
        String query09 = apiEntity.getQuery09(); // 杞Щ绫诲瀷
        String query10 = apiEntity.getQuery10(); // 杞Щ鏁伴噺
        String query11 = apiEntity.getQuery11(); // 杞Щ鐗╂枡
        String query12 = apiEntity.getQuery12(); // 鐩爣搴撲綅
        
        log.info("寮€濮嬪簱瀛樿浆绉伙細warehouse={}, fromBin={}, toBin={}, type={}", 
            query02, query04, query06, query09);

        try {
            // 1. 楠岃瘉鐩爣浠撲綅
            BaseBin targetBin = validateTargetBin(query06, query02);

            // 2. 鏌ヨ婧愬簱瀛樺苟妫€鏌ュ喕缁?
            List<BusiStockWv> sourceStockList = querySourceStock(query05, query02, query04);
            checkFreezeStatus(sourceStockList, query09);

            // 3. 鏍规嵁杞Щ绫诲瀷鍒嗗埆澶勭悊
            if (TRANSFER_TYPE_XLHSWZY.equals(query09)) {
                // 搴忓垪鍙峰疄鐗╄浆绉?
                processXlhswwzy(sourceStockList, query11);
            } else if (TRANSFER_TYPE_SWZY.equals(query09)) {
                // 搴撲綅杞Щ
                processSwzy(sourceStockList, query06, query02, query08);
            } else {
                // 閮ㄥ垎杞簱/杞粨
                processPartialTransfer(apiEntity, query03, query04, query05, query06, query07, query10, query11, query12);
            }

            log.info("搴撳瓨杞Щ瀹屾垚锛歸arehouse={}, fromBin={}, toBin={}", query02, query04, query06);
            return "";
        } catch (JeecgBootException e) {
            throw e;
        } catch (Exception e) {
            log.error("搴撳瓨杞Щ澶辫触", e);
            throw new JeecgBootException("T001(190):搴撳瓨杞Щ澶辫触锛? + e.getMessage());
        }
    }

    // ==================== 鏍稿績涓氬姟鏂规硶 ====================

    /**
     * 楠岃瘉鐩爣浠撲綅
     */
    private BaseBin validateTargetBin(String binNo, String warehouseNo) {
        BaseBin baseBin = baseBinService.getByBinNoOrRfid(binNo, warehouseNo);
        if (Objects.isNull(baseBin)) {
            throw new JeecgBootException("T001(184):浠撲綅閿欒!");
        }
        return baseBin;
    }

    /**
     * 鏌ヨ婧愬簱瀛?
     */
    private List<BusiStockWv> querySourceStock(String palletNo, String warehouseNo, String binNo) {
        List<String> CB = Arrays.asList(palletNo.split(","));
        
        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(BusiStockWv::getImBatchNo, CB);
        wrapper.in(BusiStockWv::getWarehouseCode, warehouseNo);
        wrapper.eq(BusiStockWv::getStorageCode, binNo);
        wrapper.gt(BusiStockWv::getStockNum, 0);
        wrapper.isNotNull(BusiStockWv::getStorageCode);
        wrapper.ne(BusiStockWv::getStorageCode, "");

        List<BusiStockWv> stockList = busiStockWvService.list(wrapper);

        if (CollUtil.isEmpty(stockList)) {
            throw new JeecgBootException("T001(185):鏌ヨ涓嶅埌搴撳瓨淇℃伅");
        }

        // 妫€鏌ユ槸鍚︽湁鍗犵敤搴撳瓨
        Map<String, List<BusiStockWv>> listMap = stockList.stream()
            .collect(Collectors.groupingBy(BusiStockWv::getStorageType));
        
        if (listMap.containsKey(STOCK_STATUS_ZY)) {
            throw new JeecgBootException("T001(186):鍗犵敤搴撳瓨涓嶅厑璁歌浆绉?);
        }

        return stockList;
    }

    /**
     * 妫€鏌ュ喕缁撶姸鎬?
     */
    private void checkFreezeStatus(List<BusiStockWv> stockList, String transferType) {
        for (BusiStockWv stock : stockList) {
            boolean isFrozen = checkStockFreeze(stock.getStackNo());
            if (isFrozen) {
                if (TRANSFER_TYPE_XLHSWZY.equals(transferType)) {
                    throw new JeecgBootException(String.format("T001(187):%s鎵€鎵簭鍒楀彿鍙夋澘琚喕缁?, stock.getStackNo()));
                } else {
                    throw new JeecgBootException(String.format("T001(188):%s璇ュ弶鏉垮凡琚喕缁撴兂瑕佽繘琛岃浆搴撴垨鑰呰浆浠撹鍏堣繘琛岃В鍐?", stock.getStackNo()));
                }
            }
        }
    }

    /**
     * 澶勭悊搴忓垪鍙峰疄鐗╄浆绉?
     */
    private void processXlhswwzy(List<BusiStockWv> stockList, String goodsNos) {
        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiStockWv::getStorageCode, stockList.get(0).getStorageCode());
        
        String[] split = goodsNos.split(",");
        wrapper.in(BusiStockWv::getMaterialCode, Arrays.asList(split));
        wrapper.gt(BusiStockWv::getStockNum, 0);
        
        List<BusiStockWv> targetStockList = busiStockWvService.list(wrapper);
        
        // TODO: 瀹炵幇搴忓垪鍙峰疄鐗╄浆绉婚€昏緫
        log.debug("澶勭悊搴忓垪鍙峰疄鐗╄浆绉伙細goodsNos={}", goodsNos);
    }

    /**
     * 澶勭悊搴撲綅杞Щ
     */
    private void processSwzy(List<BusiStockWv> sourceStockList, String targetBinNo, 
                              String warehouseNo, String targetPalletNo) {
        // 鎸夌墿鏂欏垎缁?
        Map<String, List<BusiStockWv>> zyMap = sourceStockList.stream()
            .collect(Collectors.groupingBy(BusiStockWv::getMaterialCode));

        // 鏌ヨ鐩爣浠撲綅璐х墿
        List<BusiStockWv> targetStockList = queryTargetStock(targetBinNo, warehouseNo);

        // PMZ 浠撳簱鐗规畩楠岃瘉
        if (WAREHOUSE_PMZ.equals(warehouseNo)) {
            validatePMZTransfer(zyMap, targetStockList);
        } else {
            validateNonPMZTransfer(targetStockList, targetBinNo);
        }

        // 鎵ц搴撳瓨杞Щ
        executeStockTransfer(sourceStockList, targetBinNo, warehouseNo, targetPalletNo);
    }

    /**
     * 鏌ヨ鐩爣浠撲綅搴撳瓨
     */
    private List<BusiStockWv> queryTargetStock(String binNo, String warehouseNo) {
        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiStockWv::getStorageCode, binNo);
        wrapper.in(BusiStockWv::getWarehouseCode, warehouseNo);
        wrapper.gt(BusiStockWv::getStockNum, 0);
        wrapper.isNotNull(BusiStockWv::getStorageCode);
        wrapper.ne(BusiStockWv::getStorageCode, "");

        return busiStockWvService.list(wrapper);
    }

    /**
     * PMZ 杞Щ楠岃瘉
     */
    private void validatePMZTransfer(Map<String, List<BusiStockWv>> zyMap, List<BusiStockWv> targetStockList) {
        if (CollUtil.isNotEmpty(targetStockList)) {
            Map<String, List<BusiStockWv>> tarMap = targetStockList.stream()
                .collect(Collectors.groupingBy(BusiStockWv::getMaterialCode));
            
            for (Map.Entry<String, List<BusiStockWv>> entry : zyMap.entrySet()) {
                String goodsNo = entry.getKey();
                List<BusiStockWv> tarStockWv = tarMap.get(goodsNo);
                
                if (tarStockWv != null && !tarStockWv.isEmpty()) {
                    List<BusiStockWv> stockWvs = entry.getValue();
                    for (BusiStockWv stockWv : stockWvs) {
                        for (BusiStockWv targetStock : tarStockWv) {
                            if (!StrUtil.equals(stockWv.getImDate(), targetStock.getImDate())) {
                                throw new JeecgBootException(String.format("T001(213):PMZ 鍏ュ簱鏃ユ湡涓嶄竴鑷?%s;%s", 
                                    stockWv.getImDate(), targetStock.getImDate()));
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * 闈?PMZ 杞Щ楠岃瘉
     */
    private void validateNonPMZTransfer(List<BusiStockWv> targetStockList, String targetBinNo) {
        if (CollUtil.isNotEmpty(targetStockList)) {
            Integer maxTray = Integer.parseInt(
                StrUtil.isNotBlank(targetStockList.get(0).getMaxTray()) 
                    ? targetStockList.get(0).getMaxTray() 
                    : "1");
            
            if (maxTray <= 1) {
                throw new JeecgBootException(String.format("T001(189):鏈€澶у瓨鏀炬墭鐩樻暟:%s", maxTray));
            }
        }
    }

    /**
     * 鎵ц搴撳瓨杞Щ
     */
    private void executeStockTransfer(List<BusiStockWv> sourceStockList, String targetBinNo, 
                                       String warehouseNo, String targetPalletNo) {
        for (BusiStockWv sourceStock : sourceStockList) {
            // 1. 鐢熸垚璐熷簱瀛橈紙鎵ｅ噺锛?
            BusiStock negativeStock = new BusiStock();
            oConvertUtils.copyProperties(sourceStock, negativeStock);
            negativeStock.setStockNum(sourceStock.getStockNum().negate());
            negativeStock.setUseableNum(sourceStock.getStockNum().negate());
            busiStockService.save(negativeStock);

            // 2. 鐢熸垚鏂板簱瀛橈紙杞叆鐩爣浠撲綅锛?
            BusiStock newStock = createNewStock(sourceStock, targetBinNo, warehouseNo, targetPalletNo);
            busiStockService.save(newStock);

            // 3. 鐢熸垚绉诲簱鍘嗗彶璁板綍
            createTransferHistory(sourceStock, newStock, targetBinNo);
        }
    }

    /**
     * 鍒涘缓鏂板簱瀛?
     */
    private BusiStock createNewStock(BusiStockWv sourceStock, String targetBinNo, 
                                      String warehouseNo, String targetPalletNo) {
        BusiStock newStock = new BusiStock();
        oConvertUtils.copyProperties(sourceStock, newStock);
        
        newStock.setStorageCode(targetBinNo);
        
        // PMZ 浠撳簱鐗规畩澶勭悊
        if (WAREHOUSE_PMZ.equals(warehouseNo)) {
            // TODO: PMZ 鐗规畩閫昏緫
        }
        
        newStock.setUniqueNo(WmsStockUtil.getUniqueNo(newStock));
        
        return newStock;
    }

    /**
     * 鍒涘缓绉诲簱鍘嗗彶璁板綍
     */
    private void createTransferHistory(BusiStockWv sourceStock, BusiStock newStock, String targetBinNo) {
        BusiTaskYikuHis history = new BusiTaskYikuHis();
        history.setSourceStorage(sourceStock.getStorageCode());
        history.setTarStorage(targetBinNo);
        history.setMaterialCode(newStock.getMaterialCode());
        history.setMaterialName(newStock.getMaterialName());
        history.setStackNo(newStock.getStackNo());
        history.setSupplierName(sourceStock.getUseType()); // 杞叆搴撲綅
        history.setUseType(sourceStock.getUseType()); // 杞嚭搴撲綅
        history.setTaskNum(newStock.getStockNum());
        history.setCompleteNum(newStock.getStockNum());
        history.setImBatchNo(newStock.getImBatchNo());
        history.setProduceBatchNo(newStock.getProduceBatchNo());
        history.setTaskStatus("宸插畬鎴?);
        
        String taskNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU, "yiku");
        history.setTaskNo(taskNo);
        history.setTaskType("JZZK"); // 搴撳唴杞Щ
        history.setWarehouseCode(newStock.getWarehouseCode());
        
        busiTaskYikuHisService.save(history);
    }

    /**
     * 澶勭悊閮ㄥ垎杞Щ
     */
    private void processPartialTransfer(ApiEntity apiEntity, String query03, String query04, 
                                         String query05, String query06, String query07, 
                                         String query10, String query11, String query12) {
        if (StrUtil.isEmpty(query03)) {
            // 閮ㄥ垎杞簱
            processPartialTransferInWarehouse(apiEntity, query04, query05, query07, query10, query11, query12);
        } else {
            // 閮ㄥ垎杞粨
            processPartialTransferBetweenWarehouses(apiEntity, query02, query03, query04, query05, query06, query07, query08, query11);
        }
    }

    /**
     * 澶勭悊閮ㄥ垎杞簱
     */
    private void processPartialTransferInWarehouse(ApiEntity apiEntity, String query04, String query05, 
                                                    String query07, String query10, String query11, String query12) {
        if (StrUtil.isEmpty(query10)) return;

        BigDecimal planNum = new BigDecimal(query10);
        
        // 鏌ヨ婧愬簱瀛?
        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiStockWv::getImBatchNo, query05);
        wrapper.eq(BusiStockWv::getStorageCode, query04);
        wrapper.eq(BusiStockWv::getMaterialCode, query11);
        wrapper.eq(BusiStockWv::getUseType, query12);
        wrapper.eq(BusiStockWv::getStorageType, STOCK_STATUS_LP);
        wrapper.gt(BusiStockWv::getStockNum, 0);

        List<BusiStockWv> stockList = busiStockWvService.list(wrapper);

        if (CollUtil.isEmpty(stockList)) {
            throw new JeecgBootException("T001(190):鏌ヨ涓嶅埌搴撳瓨!");
        }

        // 楠岃瘉鏁伴噺鍏呰冻
        BigDecimal totalQty = stockList.stream()
            .map(BusiStockWv::getStockNum)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (planNum.compareTo(totalQty) > 0) {
            throw new JeecgBootException("T001(191):搴撳瓨鏁伴噺涓嶈冻!");
        }

        // 鎵ц閮ㄥ垎杞Щ
        executePartialTransfer(stockList, planNum, query07);
    }

    /**
     * 鎵ц閮ㄥ垎杞Щ
     */
    private void executePartialTransfer(List<BusiStockWv> stockList, BigDecimal planNum, String targetUseType) {
        BigDecimal remaining = planNum;
        List<BusiStock> stockToSave = new ArrayList<>();

        for (BusiStockWv stockWv : stockList) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;

            if (remaining.compareTo(stockWv.getStockNum()) >= 0) {
                // 闇€瑕佽浆绉荤殑鏁伴噺 >= 褰撳墠搴撳瓨锛屽叏閮ㄨ浆绉?
                createNegativeAndNewStock(stockWv, stockWv.getStockNum(), targetUseType, stockToSave);
                remaining = remaining.subtract(stockWv.getStockNum());
            } else {
                // 闇€瑕佽浆绉荤殑鏁伴噺 < 褰撳墠搴撳瓨锛岄儴鍒嗚浆绉?
                createNegativeAndNewStock(stockWv, remaining, targetUseType, stockToSave);
                remaining = BigDecimal.ZERO;
            }
        }

        // TODO: 鎵归噺淇濆瓨
        log.debug("鎵ц閮ㄥ垎杞Щ锛歱lanNum={}, actualNum={}", planNum, planNum.subtract(remaining));
    }

    /**
     * 鍒涘缓璐熷簱瀛樺拰鏂板簱瀛?
     */
    private void createNegativeAndNewStock(BusiStockWv sourceStock, BigDecimal qty, 
                                            String targetUseType, List<BusiStock> stockToSave) {
        // 璐熷簱瀛?
        BusiStock negativeStock = new BusiStock();
        oConvertUtils.copyProperties(sourceStock, negativeStock);
        negativeStock.setId("");
        negativeStock.setStockNum(qty.negate());
        negativeStock.setCompleteNum(qty.negate());
        stockToSave.add(negativeStock);

        // 鏂板簱瀛?
        BusiStock newStock = new BusiStock();
        oConvertUtils.copyProperties(sourceStock, newStock);
        newStock.setId("");
        newStock.setStockNum(qty);
        newStock.setCompleteNum(qty);
        newStock.setUseType(targetUseType);
        newStock.setUniqueNo(WmsStockUtil.getUniqueNo(newStock));
        stockToSave.add(newStock);
    }

    /**
     * 澶勭悊閮ㄥ垎杞粨
     */
    private void processPartialTransferBetweenWarehouses(ApiEntity apiEntity, String query02, String query03, 
                                                          String query04, String query05, String query06, 
                                                          String query07, String query08, String query11) {
        // TODO: 瀹炵幇閮ㄥ垎杞粨閫昏緫
        log.debug("澶勭悊閮ㄥ垎杞粨锛歸arehouse={}, fromBin={}, toBin={}", query02, query04, query06);
    }

    /**
     * 妫€鏌ュ簱瀛樺喕缁撶姸鎬?
     */
    private boolean checkStockFreeze(String stackNo) {
        // TODO: 闇€瑕佹敞鍏?StockFreezeService
        return false;
    }
}
