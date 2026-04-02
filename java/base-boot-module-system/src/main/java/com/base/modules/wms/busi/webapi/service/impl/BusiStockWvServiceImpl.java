package com.base.modules.wms.busi.webapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.busi.mapper.BusiStockMapper;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.mapper.BusiStockWvMapper;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.base.common.constant.CommonConstant.BASE_PROD_HL;
import static com.base.common.constant.CommonConstant.DICT_CODE_HL_PROD;

/**
 * @Description: 库存视图
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiStockWvServiceImpl extends ServiceImpl<BusiStockWvMapper, BusiStockWv> implements IBusiStockWvService {

    @Autowired
    private BusiStockMapper stockService;

    @Autowired
    private ISysDictService sysDictService;

    @Override
    public List<BusiStockWv> getByUnique(String uniqueNo) {
        LambdaQueryWrapper<BusiStockWv> qwStore = new LambdaQueryWrapper<>();
        String[] uniq = uniqueNo.split(",");
        qwStore.in(BusiStockWv::getUniqueNo,uniq);
        return this.list(qwStore);
    }

    @Override
    public List<Map<String,String>> getStockYj() {
        return stockService.getStockYj();
    }

    @Override
    public List<Map<String, String>> getStockDzwl() {
        return stockService.getStockDzwl();
    }

    @Override
    public List<Map<String, String>> getByXqsx() {
        return stockService.getByXqsx();
    }

    @Override
    public List<BusiStockWv> getStockLpByStorTypeNo(List<String> s) {
        return stockService.getStockLpByStorTypeNo(s);
    }

    @Override
    public List<BusiStockWv> getListByStackNo(String stackNo) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo,stackNo);
        qwStockWv.gt(BusiStockWv::getStockNum,0);
        return list(qwStockWv);
    }

    @Override
    public List<BusiStockWv> getByStackNo(String stackNo, String storageType) {
        LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
        qwStock.in(BusiStockWv::getStackNo,stackNo.split(","));
        qwStock.gt(BusiStockWv::getStockNum,0);
        if (StringUtils.isNotBlank(storageType)) {
            qwStock.in(BusiStockWv::getStorageType,storageType.split(","));
         }
        return list(qwStock);
    }

    public List<BusiStockWv> getByStackNoNotBlank(String stackNo, String storageType) {
        LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
        qwStock.in(BusiStockWv::getStackNo, Arrays.asList(stackNo.split(",")));
        qwStock.gt(BusiStockWv::getStockNum,0);
        if (!StringUtils.isNotBlank(sysDictService.queryDictTextByKey(DICT_CODE_HL_PROD, BASE_PROD_HL))){
            qwStock.ne(BusiStockWv::getStorageCode,"");
        }
        qwStock.isNotNull(BusiStockWv::getStorageCode);
        if (StringUtils.isNotBlank(storageType)) {
            qwStock.in(BusiStockWv::getStorageType,storageType.split(","));
         }
        return list(qwStock);
    }
    @Override
    public List<BusiStockWv> getByStackNo(String warehouseCode,String stackNo, String storageType) {
        return getByStackNo(warehouseCode,stackNo,storageType,null);
    }
    @Override
    public List<BusiStockWv> getByStackNo(String warehouseCode,String stackNo, String storageType,String userType) {
        LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
        qwStock.in(BusiStockWv::getStackNo,stackNo.split(","));
        qwStock.eq(BusiStockWv::getWarehouseCode,warehouseCode);
        qwStock.gt(BusiStockWv::getStockNum,0);
        if (StringUtils.isNotBlank(storageType)) {
            qwStock.in(BusiStockWv::getStorageType,storageType.split(","));
        }
        if (StringUtils.isNotBlank(userType)) {
            qwStock.eq(BusiStockWv::getUseType,userType);
        }
        return list(qwStock);
    }

    @Override
    public List<BusiStockWv> getByStackNo(String warehouseCode,String stackNo, String storageType,String userType,String materialCode) {
        LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
        qwStock.in(BusiStockWv::getStackNo,stackNo.split(","));
        qwStock.eq(BusiStockWv::getWarehouseCode,warehouseCode);
        qwStock.gt(BusiStockWv::getStockNum,0);
        if (StringUtils.isNotBlank(storageType)) {
            qwStock.in(BusiStockWv::getStorageType,storageType.split(","));
        }
        if (StringUtils.isNotBlank(userType)) {
            qwStock.eq(BusiStockWv::getUseType,userType);
        }
        if (StringUtils.isNotBlank(materialCode)) {
            qwStock.eq(BusiStockWv::getMaterialCode,materialCode);
        }
        return list(qwStock);
    }

    @Override
    public List<BusiStockWv> getByBinNo(String sourceStorage, String stockType) {
        LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
        qwStock.eq(BusiStockWv::getStorageCode,sourceStorage);
        qwStock.gt(BusiStockWv::getStockNum,0);
        if (StringUtils.isNotBlank(stockType)) {
            qwStock.eq(BusiStockWv::getStorageType,stockType);
        }
        return list(qwStock);
    }

    @Override
    public BusiStockWv getByUniqueGt(String attr4) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getUniqueNo,attr4);
        qwStockWv.gt(BusiStockWv::getStockNum,0);
        return this.getOne(qwStockWv,false);
    }

    @Override
    public List<BusiStockWv> getListByStackNoNotNullBin(String stackNo) {
        LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
        qwStock.in(BusiStockWv::getStackNo,stackNo.split(","));
        qwStock.gt(BusiStockWv::getStockNum,0);
        qwStock.ne(BusiStockWv::getStorageCode,"");
        qwStock.isNotNull(BusiStockWv::getStorageCode);
        return this.list(qwStock);
    }

    @Override
    public int getCountByStackNo(String sourceStackNo) {
        return this.lambdaQuery().eq(BusiStockWv::getStackNo, sourceStackNo)
                .gt(BusiStockWv::getStockNum, 0).count();
    }
}
