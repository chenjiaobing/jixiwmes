package com.base.modules.wms.busi.webapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;

import java.util.List;
import java.util.Map;

/**
 * @Description: 库存视图
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiStockWvService extends IService<BusiStockWv> {

    List<BusiStockWv> getByUnique(String unique);

    List<Map<String,String>> getStockYj();

    List<Map<String,String>> getStockDzwl();

    List<Map<String,String>> getByXqsx();

    List<BusiStockWv> getStockLpByStorTypeNo(List<String> s);

    List<BusiStockWv> getListByStackNo(String stackNo);

    List<BusiStockWv> getByStackNo(String stackNo, String storageType);
    List<BusiStockWv> getByStackNo(String warehouseCode,String stackNo, String storageType);
    List<BusiStockWv> getByStackNo(String warehouseCode,String stackNo, String storageType, String userType);
    List<BusiStockWv> getByStackNo(String warehouseCode,String stackNo, String storageType, String userType,String materialCode);
    List<BusiStockWv> getByStackNoNotBlank(String stackNo, String storageType);

    List<BusiStockWv> getByBinNo(String sourceStorage, String stockStatusLp);

    BusiStockWv getByUniqueGt(String attr4);

    List<BusiStockWv> getListByStackNoNotNullBin(String stackNo);

    int getCountByStackNo(String sourceStackNo);
}
