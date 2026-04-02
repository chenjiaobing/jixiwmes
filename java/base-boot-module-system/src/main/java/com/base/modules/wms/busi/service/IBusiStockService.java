package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.busi.entity.*;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 库存表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiStockService extends IService<BusiStock> {

    void deleteZW(String materialCode, String binNo, String batchNo, String stockStatusZw);

    String saveStock(BusiImInfo imInfo, BusiTaskIm taskIm, String stockType, BigDecimal storNum,BigDecimal useableNum);
    String saveStock(BusiTaskFanbao taskIm, String stockType, BigDecimal storNum,BigDecimal useableNum);
    String saveStock(BusiStockWv stockWv, BigDecimal stockNum, BigDecimal useableNum, String storageTyp);

    BigDecimal getSumStockNumByStackNo(String tarStorage, String stockType, String stackNo);

    List<BusiStock> getMergeStock(String materialCode);
    List<BusiStock> getStockDetailList(BusiStock busiStock);

    IPage<BusiStock> getViewPage(Page<BusiStock> page, BusiStock busiStock);
    IPage<BusiStock> getStockTotal(Page<BusiStock> page, BusiStock busiStock);

    BusiStock getViewPage2(String imNo);

    List<BusiStock> getJyStockByImNoAndGoods(String imNo, String materialCode);

    List<BusiStock> getMergeJyStockByImNoGoodsNo(String imNo, String materialCode);

    Integer getBinIsFull(String warehouseCode,String supplierCode);

    Integer getCountByBinNo(String binNo);

    List<BusiStock> getStockByBinNoAndStackNo(String sourceStorage, String stackNo, String materialCode);

    void yikuUpdateStock(String id,String newGoodsNo);
    void yikuUpdateStock1(BusiTaskYiku yiku,String newGoodsNo);

    void fulfilYiku(String id,String newGoodsNo);
    void fulfilYiku1(BusiTaskYiku yiku,String newGoodsNo);

    IPage<BusiStock> getStockListPage(Page<BusiStock> page, BusiStock busiStock);
    IPage<BusiStock> getSXFreezeZero(Page<BusiStock> page,BusiStock busiStock);
    IPage<BusiStock> getgoodsBystock(Page<BusiStock> page, BusiStock busiStock);

    Integer getZjcBinIsFull(String supplierCode);

    Integer getGoodsNum(String materialCode, String supplierCode);

    void updateXbStock(BusiXxScanLog busiScanLog);
    List<BusiStock> getXbStock(String macId, String sonNo1, String storTypeNo);

    IPage<BusiStock> getStockJxq(Page<BusiStock> page, BusiStock busiStock);

    BusiStockWv saveFkc(String uniqueNo,BigDecimal taskNum,String linkNo);
    void updateStock(String stackNo);
    void saveFkc(BusiStockWv stockWv,BigDecimal taskNum,String linkNo);
    void saveFkc(BusiStockWv stockWv,BigDecimal taskNum,BigDecimal useNum,String linkNo);
    void saveFkc(BusiStock stock,BigDecimal taskNum,String linkNo);
    String stockYD(String stackNo,String linkNo,String binNo);
    String stockYD(String stackNo,String linkNo,String binNo,String warehouseCode);
    void stockYD(List<BusiStockWv> stockWvs,String binNo,String stackNo,String imBatchNo);
    void lwStockYD(String stackNo,String linkNo,String binNo,String linkType,String supCode,String supName,String taskNum);

    void changeStockNum(BusiStockTrimLog stockTrimLog);

    void updateStockNum(String tableId);

    List<BusiStock> getMergeStockByUnique(String uniqueNo);

    IPage<BusiStock> getStockKwkc(Page<BusiStock> page, BusiStock busiStock);
    IPage<BusiStock> getSXStockKwkc(Page<BusiStock> page, BusiStock busiStock);
    IPage<BusiStock> getStockKwkcOracle(Page<BusiStock> page, BusiStock busiStock);

    List<BusiStock> getMergeStock1(String warehouseCode,String materialCode, String batchNo,String useType,String storTypeNos,String binv,String supplierCode,String macBin);

    List<BusiStock> getMergeStockBinNo(String macBin);

    List<BusiStock> getMergeStock3(String warehouseCode,String materialCode, String batchNo,String useType,String uniqueNo);

    List<BusiStock> getMergeStock2(String warehouseCode,String materialCode, String batchNo,String useType,String storageType,String storTypeNos);

    IPage<BusiStock> getListkccx(Page<BusiStock> page, Map<String, Object> params);

    void saveFkcTH(String linkLineItemNo, BigDecimal storNum);

    List<BusiStock> getListByStorTypeNo(String sonNo1, String zjSupplyNo,String storTypeNo,String orderBy);

    BusiStock getListByStorTypeNoStockNum(String materialCode, String supply, String storTypeNo, int intValue);

    void cancelZyKu(String attr4);
    void updateXbStock(String mesNo, String macId, String macNo, Map<String, List<BaseGoods>> goodsMap, String isSps);
    void spsTransferStockBath(String stackNo, String tarBinNo);

    BusiStock getStockCountByBinNo(String binNo);

    BusiStock getStockCountByBinNo(String warehouseCode,String binNo,String stackNo);

    IPage<BusiStock> getStockSummary(Page<BusiStock> page, HashMap<String,String> map);

    void updateStockTime(BusiStock newStock1);

    void changeStorageType(List<BusiStockWv> list, String busiStockTypeLp);

    int getBinIsFull1(String warehouseCode, String supplierCode);

    String stockYD1(BusiTaskIm taskIm, String linkNo, String tarStorage);

    List<BusiStockWv> getStockList(BusiStock stock);

    List<BusiStock> getMergeStockLw(String warehouseCode, String materialCode, String batchNo, String imGoodsType, String storTypeNos, String binv, String supplierCode, String macBIn);

    List<BusiStock> getMergeStockSX(String warehouseCode, String materialCode, String batchNo, String imGoodsType, String storTypeNos, String binv, String supplierCode, String macBIn);

    List<BusiStock> getStockKwkceq(BusiStock busiStock);

    void updateStockStorageCode(String stackNo, String storageCode);
}
