package com.base.boot.basecloud.wms.inventory.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.boot.basecloud.wms.busi.entity.*;
import com.base.boot.basecloud.wms.busi.service.*;
import com.base.boot.basecloud.wms.busi.entity.BusiStock;
import com.base.boot.basecloud.wms.busi.entity.BusiTaskIm;
// TODO: 改为 Feign Client 调用
    // import com.base.boot.basecloud.wms.basic.busi.service.IBusiStockService;
// TODO: 改为 Feign Client 调用
    // import com.base.boot.basecloud.wms.basic.busi.service.IBusiTaskImService;
import com.base.boot.basecloud.wms.busi.entity.BusiStockWv;
// TODO: 改为 Feign Client 调用
    // import com.base.boot.basecloud.wms.basic.busi.webapi.service.IBusiStockWvService;
// TODO: 通过 Feign Client 调用 basic 服务的配置
    // import com.base.boot.basecloud.wms.basic.config.entity.ConfStorType;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
public class WmsStockUtil {
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBusiStockWvService busiStockWvService;

    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private IBusiTaskImService busiTaskImService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBaseContainerTypeService baseContainerTypeService;
    @Autowired
    private IBaseContainerService baseContainerService;
    @Autowired
    private IBaseBinService binService;


    public List<BusiStockWv> getStock(String warehouseCode,String binNo) {
        LambdaQueryWrapper<BusiStockWv> qwStore = new LambdaQueryWrapper<>();
        qwStore.eq(BusiStockWv::getWarehouseCode,warehouseCode);
        qwStore.eq(BusiStockWv::getStorageCode,binNo);
        qwStore.ge(BusiStockWv::getStockNum,0);
        return busiStockWvService.list(qwStore);
    }

    public static String getUniqueNo(BusiStock obj){
        return getUniqueNo(obj.getWarehouseCode(),obj.getStorTypeNo(),obj.getStorageCode(),obj.getStackNo(),obj.getMaterialCode(),obj.getSupplierCode(),obj.getProduceBatchNo(),obj.getStorageType(),obj.getUseType(),obj.getBinv(),obj.getImBatchNo(),obj.getImDate());
    }
    public static String getUniqueNo(BusiStockWv obj){
        return getUniqueNo(obj.getWarehouseCode(),obj.getStorTypeNo(),obj.getStorageCode(),obj.getStackNo(),obj.getMaterialCode(),obj.getSupplierCode(),obj.getProduceBatchNo(),obj.getStorageType(),obj.getUseType(),obj.getBinv(),obj.getImBatchNo(),obj.getImDate());
    }

    public static String getUniqueNo(String warehouseCode,String storeTypeNo,String binNo,String stackNo,String materialCode,String supplierCode,String proBatchNo,String storageType,String useType,String binv,String imBatchNo,String imDate) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.isNotBlank(warehouseCode)){
            sb.append(warehouseCode);
        }
        if(StringUtils.isNotBlank(storeTypeNo)){
            sb.append(storeTypeNo);
        }
        if(StringUtils.isNotBlank(binNo)){
            sb.append(binNo);
        }
        if(StringUtils.isNotBlank(stackNo)){
            sb.append(stackNo);
        }
        if(StringUtils.isNotBlank(materialCode)){
            sb.append(materialCode);
        }
        if(StringUtils.isNotBlank(supplierCode)){
            sb.append(supplierCode);
        }
        if(StringUtils.isNotBlank(proBatchNo)){
            sb.append(proBatchNo);
        }
        if(StringUtils.isNotBlank(imBatchNo)){
            sb.append(imBatchNo);
        }
        if(StringUtils.isNotBlank(imDate)){
            sb.append(imDate);
        }
        if(StringUtils.isNotBlank(storageType)){
            sb.append(storageType);
        }
        if(StringUtils.isNotBlank(useType)){
            sb.append(useType);
        }
        if(StringUtils.isNotBlank(binv)){
            sb.append(binv);
        }
        return sb.toString();
    }


    public void updateJyStock2LP(String linkNo,String materialCode) {
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getLinkNo,linkNo);
        qwTaskIm.eq(BusiTaskIm::getMaterialCode,materialCode);
        qwTaskIm.in(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_PEISONG,CommonConstant.TASK_TYPE_FALIAO,CommonConstant.TASK_TYPE_SHANGJIA,CommonConstant.TASK_TYPE_JIPEI);
        qwTaskIm.ne(BusiTaskIm::getTaskStatus, CommonConstant.TASK_STATUS_YWC);
        List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);

        if (!CollectionUtils.isEmpty(list)){
            for (BusiTaskIm taskIm : list) {
                String attr4 = taskIm.getAttr4();

                List<BusiStockWv> stockWvs = stockWvService.getByUnique(attr4);
                if (!CollectionUtils.isEmpty(stockWvs)){
                    BusiStockWv stockWv = stockWvs.get(0);
                    if (!CommonConstant.STOCK_STATUS_JY.equals(stockWv.getStorageType())){
                        continue;
                    }
                }else{
                    continue;
                }
                stockService.saveFkc(attr4,taskIm.getTaskNum(),taskIm.getLinkNo());
                BusiTaskIm cpTaskIm = new BusiTaskIm();
                BeanUtils.copyProperties(taskIm,cpTaskIm);
                cpTaskIm.setTarType(taskIm.getSourceType());
                cpTaskIm.setTarStorage(taskIm.getSourceStorage());
                String stockType = CommonConstant.STOCK_STATUS_LP;
                if ("1".equals(taskIm.getIsYueku())){
                    stockType = CommonConstant.STOCK_STATUS_ZY;
                }
                String unique = stockService.saveStock(null, cpTaskIm,stockType, taskIm.getTaskNum(),taskIm.getTaskNum());
                taskIm.setAttr4(unique);
                busiTaskImService.updateById(taskIm);
            }
        }

    }

    /**
     * 是否允许重复使用托盘
     * @param stackNo
     * @param warehouseCode
     * @return
     */
    public boolean isExist(String stackNo,String warehouseCode) {
        BaseContainerType containerType = baseContainerTypeService.getByStackNo(stackNo);
        if (containerType == null) {
            return false;
        }
        stackNo = containerType.getContainerNo();

        ConfStorType storType = wmsRedisUtil.queryStorType("200", "100");
        String attr1 = "1";
        if (storType != null) {
            attr1 = storType.getAttr1();
        }

        if (!"1".equals(attr1)){
            return false;
        }

        if (StringUtils.isNotBlank(warehouseCode)) {
            BigDecimal stackNum = stockService.getSumStockNumByStackNo(null, null, stackNo);
            return stackNum != null && stackNum.compareTo(BigDecimal.ZERO) != 0;
        }else{
            List<BusiStockWv> list = busiStockWvService.getListByStackNo(stackNo);
            boolean flag = false;
            for (BusiStockWv stockWv : list) {
                String storageCode = stockWv.getStorageCode();
                BaseBin bin = binService.getByBinNoOrRfid(storageCode);
                if (bin != null){
                    flag = true;
                }
            }
            return flag;
        }

    }

    public List<BusiStockWv> getStockByStack(String warehouseCode,String stackNo) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getWarehouseCode,warehouseCode);
        qwStockWv.eq(BusiStockWv::getStackNo,stackNo);
        qwStockWv.gt(BusiStockWv::getStockNum,0);
        return stockWvService.list(qwStockWv);
    }

    public String generateStockZKC(BusiStockWv stockWv1, String tarType, String tarStorage) {
        BusiStock stock = new BusiStock();
        BeanUtils.copyProperties(stockWv1,stock);
        stock.setStorTypeNo(tarType);
        try {
            ConfStorType storType = wmsRedisUtil.queryStorType(tarType, stockWv1.getWarehouseCode());
            stock.setStorTypeName(storType.getStorTypeName());
        } catch (Exception e) {
        }
        stock.setStorageCode(tarStorage);
        String uniqueNo = getUniqueNo(stock);
        stock.setUniqueNo(uniqueNo);
        stockService.save(stock);
        return uniqueNo;
    }
}
