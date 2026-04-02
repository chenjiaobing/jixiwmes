package com.base.boot.basecloud.wms.inventory.mapper;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.boot.basecloud.wms.inventory.webapi.entity.BusiStockWv;
import org.apache.ibatis.annotations.Param;
import com.base.boot.basecloud.wms.inventory.entity.BusiStock;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 库存表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiStockMapper extends BaseMapper<BusiStock> {

    void deleteZW(@Param("materialCode") String materialCode, @Param("binNo") String binNo, @Param("batchNo") String batchNo, @Param("stockStatusZw") String stockStatusZw);

    BigDecimal getSumStockNumByStackNo(@Param("tarStorage") String tarStorage, @Param("stockType") String stockType, @Param("stackNo") String stackNo);

    List<BusiStock> getMergeStock(@Param("materialCode") String materialCode);
    List<BusiStock> getStockDetailList(@Param("stock") BusiStock busiStock);

    IPage<BusiStock> getViewPage(Page<BusiStock> page, @Param("stock") BusiStock busiStock);

    IPage<BusiStock> getStockTotal(Page<BusiStock> page, @Param("stock") BusiStock busiStock);

    BusiStock getViewPage2(@Param("imNo") String imNo);

    List<BusiStock> getJyStockByImNoAndGoods(@Param("imNo") String imNo, @Param("materialCode") String materialCode);

    List<BusiStock> getMergeJyStockByImNoGoodsNo(@Param("imNo") String imNo, @Param("materialCode") String materialCode);

    Integer getBinIsFull(@Param("warehouseCode") String warehouseCode, @Param("supplierCode") String supplierCode);
    Integer getBinIsFull1(@Param("warehouseCode") String warehouseCode, @Param("supplierCode") String supplierCode);

    Integer getCountByBinNo(@Param("binNo") String binNo);

    List<BusiStock> getStockByBinNoAndStackNo(@Param("sourceStorage") String sourceStorage, @Param("stackNo") String stackNo, @Param("materialCode") String materialCode);

    IPage<BusiStock> getStockListPage(Page<BusiStock> page, @Param("stock") BusiStock stock);
    IPage<BusiStock> getSXFreezeZero(Page<BusiStock> page,@Param("stock") BusiStock stock);

    IPage<BusiStock> getgoodsBystock(Page<BusiStock> page, @Param("stock") BusiStock stock);

    Integer getZjcBinIsFull(@Param("zjcNo") String zjcNo);

    Integer getGoodsNum(@Param("materialCode") String materialCode, @Param("supplierCode") String supplierCode);

    List<BusiStock> getXbStock(@Param("storageCode") String storageCode, @Param("materialCode") String materialCode, @Param("storTypeNo") String storTypeNo);

    IPage<BusiStock> getStockJxq(Page<BusiStock> page, @Param("stock") BusiStock stock);

    List<BusiStock> getMergeStockByUnique(@Param("uniqueNo") String uniqueNo);

    IPage<BusiStock> getStockKwkc(Page<BusiStock> page, @Param("stock") BusiStock stock);
    IPage<BusiStock> getSXStockKwkc(Page<BusiStock> page, @Param("stock") BusiStock stock);
    IPage<BusiStock> getStockKwkcOracle(Page<BusiStock> page, @Param("stock") BusiStock stock);

    List<BusiStock> getMergeStock1(@Param("warehouseCode") String warehouseCode, @Param("materialCode") String materialCode, @Param("batchNo") String batchNo, @Param("useType") String useType, @Param("storTypeNos") String storTypeNos, @Param("binv") String binv, @Param("supplierCode") String supplierCode);

    List<BusiStock> getMergeStock2(@Param("warehouseCode") String warehouseCode, @Param("materialCode") String materialCode, @Param("batchNo") String batchNo, @Param("useType") String useType, @Param("storageType") String storageType, @Param("storTypeNos") String storTypeNos);

    List<BusiStock> getListByStorTypeNo(@Param("materialCode") String materialCode, @Param("supplyNo") String supplyNo, @Param("storTypeNo") String storTypeNo, @Param("orderBy") String orderBy);
    List<BusiStock> getListByStorTypeNo1(@Param("materialCode") String materialCode, @Param("supplyNo") String supplyNo, @Param("storTypeNo") String storTypeNo, @Param("orderBy") String orderBy, @Param("list") List<String> list);

    BusiStock getListByStorTypeNoStockNum(@Param("materialCode") String materialCode, @Param("supplyNo") String supplyNo, @Param("storTypeNo") String storTypeNo, int intValue);

    List<Map<String, String>> getStockYj();

    List<Map<String, String>> getStockDzwl();

    List<Map<String, String>> getByXqsx();

    List<BusiStockWv> getStockLpByStorTypeNo(@Param("list") List<String> list);

    BusiStock getStockCountByBinNo(@Param("warehouseCode") String warehouseCode, @Param("binNo") String binNo, @Param("stackNo") String stackNo);

    List<BusiStock> getMergeStock3(@Param("warehouseCode") String warehouseCode, @Param("materialCode") String materialCode, @Param("batchNo") String batchNo, @Param("useType") String useType, @Param("uniqueNo") String uniqueNo);

    IPage<BusiStock> getStockSummary(Page<BusiStock> page, @Param("map") HashMap<String, String> map);

    List<BusiStock> getListkccx(Page<BusiStock> page, @Param("param") Map<String, Object> params);


    List<BusiStock> getMergeStockLw(@Param("warehouseCode") String warehouseCode,
                                    @Param("materialCode") String materialCode,
                                    @Param("batchNo") String batchNo,
                                    @Param("useType") String useType,
                                    @Param("storTypeNos") String storTypeNos,
                                    @Param("binv") String binv,
                                    @Param("supplierCode") String supplierCode,
                                    @Param("macBin") String macBin);

    List<BusiStock> getMergeStockSX(@Param("warehouseCode") String warehouseCode,
                                    @Param("materialCode") String materialCode,
                                    @Param("batchNo") String batchNo,
                                    @Param("useType") String useType,
                                    @Param("storTypeNos") String storTypeNos,
                                    @Param("binv") String binv,
                                    @Param("supplierCode") String supplierCode,
                                    @Param("macBin") String macBin);

    List<BusiStock> getMergeStockLwOracle(@Param("warehouseCode") String warehouseCode,
                                    @Param("materialCode") String materialCode,
                                    @Param("batchNo") String batchNo,
                                    @Param("useType") String useType,
                                    @Param("storTypeNos") String storTypeNos,
                                    @Param("binv") String binv,
                                    @Param("supplierCode") String supplierCode,
                                    @Param("macBin") String macBin);

    List<BusiStock> getMergeStockBinNo(@Param("macBin") String macBin);

    List<BusiStockWv> getStockList(@Param("stock") BusiStock stock);
    List<BusiStock> getStockKwkceq(@Param("stock") BusiStock stock);
}
