package com.base.boot.basecloud.wms.inbound.service.impl;
import java.util.Date;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.constant.CommonConstant;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseContainerType;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseContainerTypeService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.boot.basecloud.wms.inbound.entity.BusiImOmLog;
import com.base.boot.basecloud.wms.inbound.entity.BusiResourseUse;
import com.base.boot.basecloud.wms.inbound.entity.BusiStock;
import com.base.boot.basecloud.wms.inbound.mapper.BusiImOmLogMapper;
import com.base.boot.basecloud.wms.inbound.service.IBusiImOmLogService;
import com.base.boot.basecloud.wms.inbound.service.IBusiResourseUseService;
import com.base.boot.basecloud.wms.inbound.service.IBusiStockService;
import com.base.boot.basecloud.wms.inbound.webapi.entity.BusiStockWv;
import com.base.boot.basecloud.wms.inbound.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.util.WmsRedisUtil;
import com.base.modules.wms.util.WmsStockUtil;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: busi_im_om_log
 * @Author: base-boot
 * @Date:   2022-12-20
 * @Version: V1.0
 */
@Service
public class BusiImOmLogServiceImpl extends ServiceImpl<BusiImOmLogMapper, BusiImOmLog> implements IBusiImOmLogService {

    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBaseContainerTypeService containerTypeService;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBusiResourseUseService resourseUseService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBaseGoodsService goodsService;
    @Autowired
    private ISysDictService sysDictService;


    @Override
    public void updateStock(BusiImOmLog busiImOmLog) {
        if (!TASK_TYPE_OM.equals(busiImOmLog.getStype())){
            return;
        }
        String stackNo = busiImOmLog.getStackNo();
        String storTypeNo = busiImOmLog.getStorTypeNo();
        String binNo = busiImOmLog.getBinNo();
        String materialCode = busiImOmLog.getMaterialCode();

        BigDecimal planNum = busiImOmLog.getPlanNum();

        BaseContainerType con = containerTypeService.getByStackNo(stackNo);

        BaseBin bin = binService.getByBinNoOrRfid(binNo);
        if (bin == null){
            return;
        }
        ConfStorType confStorType = wmsRedisUtil.queryStorType(CommonConstant.BASE_DEFAULT_factory_1000, busiImOmLog.getWarehouseCode());


        binNo = bin.getBinNo();
        storTypeNo = bin.getGoodsStorTypeNo();

        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo,stackNo);
        qwStockWv.eq(BusiStockWv::getStorageCode,binNo);
        qwStockWv.eq(BusiStockWv::getStorTypeNo,storTypeNo);
        qwStockWv.eq(BusiStockWv::getMaterialCode,materialCode);
        qwStockWv.eq(BusiStockWv::getStorageType,STOCK_STATUS_ZY);
        qwStockWv.gt(BusiStockWv::getStockNum,0);
        List<BusiStockWv> list = stockWvService.list(qwStockWv);

        if (list == null || list.size() == 0) {
            return;
        }
        BusiStock stockXx = new BusiStock();

        BigDecimal temp = busiImOmLog.getPlanNum();
        for (BusiStockWv stockWv : list) {
            BigDecimal stockNum = stockWv.getStockNum();
            if (temp.compareTo(stockNum) >= 0) {
                stockService.saveFkc(stockWv.getUniqueNo(),stockNum,busiImOmLog.getOrderNo());
                temp = temp.subtract(stockNum);
            }else{
                stockService.saveFkc(stockWv.getUniqueNo(),temp,busiImOmLog.getOrderNo());
                temp = BigDecimal.ZERO;
            }
            if (temp.compareTo(BigDecimal.ZERO) == 0) {
                BeanUtils.copyProperties(stockWv,stockXx);
                break;
            }
        }


        stockXx.setStockNum(planNum.subtract(temp));
        stockXx.setUseableNum(BigDecimal.ZERO);
        stockXx.setStorageType(STOCK_STATUS_XX);
        stockXx.setStackNo("xx00001");
        stockXx.setStorTypeNo(CommonConstant.BASE_DEFAULT_factory_1000);
        if (confStorType != null) {
            stockXx.setStorTypeName(confStorType.getStorTypeName());
        }
        stockXx.setStorageCode("GA-D-72");
        String stockNo = WmsStockUtil.getUniqueNo(stockXx);
        stockXx.setUniqueNo(stockNo);
        stockService.save(stockXx);

        if (con != null) {
            con.setIsUse("0");
            con.setNowAddr("");
            containerTypeService.updateById(con);
        }

        LambdaUpdateWrapper<BusiResourseUse> upUse = new LambdaUpdateWrapper<>();
        upUse.eq(BusiResourseUse::getResourseNo,stackNo);
        upUse.set(BusiResourseUse::getStatus,CommonConstant.RESOURCE_STATUS_RELEASE);
        resourseUseService.update(upUse);
        save(busiImOmLog);

    }

    @Override
    public synchronized void jpck(String isFz,String storTypeNo) {
        if (StringUtils.isBlank(storTypeNo)){
            storTypeNo = "700";
        }

//        LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
//        qwStock.eq(BusiStockWv::getStorTypeNo,storTypeNo);
//        qwStock.eq(BusiStockWv::getStorageType,CommonConstant.STOCK_STATUS_ZY);
//        qwStock.gt(BusiStockWv::getStockNum,0);
//        List<BusiStockWv> list = stockWvService.list(qwStock);
        BusiStock stock = new BusiStock();
        stock.setStorageType(CommonConstant.STOCK_STATUS_ZY);
        stock.setStorTypeNo(storTypeNo);
        stock.setStockNum(BigDecimal.ZERO);
        List<BusiStockWv> list = stockService.getStockList(stock);

        String MaterialTypesFz = sysDictService.queryDictTextByKey(CommonConstant.DICT_CODE_PC_FALIAO_GOODS_TYPE, DICT_PC_TEXT_FZ);
        if (StringUtils.isBlank(MaterialTypesFz)){
            MaterialTypesFz = "";
        }
        for (BusiStockWv stockWv : list) {
            String materialCode = stockWv.getMaterialCode();
            BaseGoods byGoodsNo = goodsService.getByGoodsNo(materialCode);
            String MaterialType = byGoodsNo.getMaterialType();
            if ("1".equals(isFz) && !MaterialTypesFz.contains(MaterialType)){
                continue;
            }
            String storageCode = stockWv.getStorageCode();
            BaseBin bin = binService.getByBinNoOrRfid(storageCode);
            if (bin == null) {
                continue;
            }

            BusiImOmLog omLog = new BusiImOmLog();
            omLog.setStype("om");
            omLog.setOrderType("出库");
            omLog.setOrderNo(UUID.randomUUID().toString().replaceAll("-",""));
            omLog.setSupplierCode(stockWv.getSupplierCode());
            omLog.setSupplierName(stockWv.getSupplierName());
            omLog.setCusNo("");
            omLog.setDateTime(new Date());
            omLog.setCarNo("");
            omLog.setShPlace("");
            omLog.setNeedDept("");
            omLog.setOutmType("出库");
            omLog.setWarehouseCode(stockWv.getWarehouseCode());
            omLog.setMaterialCode(stockWv.getMaterialCode());
            omLog.setMaterialName(stockWv.getMaterialName());
            omLog.setPlanNum(stockWv.getStockNum());
            omLog.setStorTypeNo(stockWv.getStorTypeNo());
            omLog.setBinNo(stockWv.getStorageCode());
            omLog.setStackNo(stockWv.getStackNo());
            omLog.setRemark("一键出库");
            save(omLog);

            BusiStock fkc = new BusiStock();
            BeanUtils.copyProperties(stockWv,fkc);
            fkc.setStockNum(stockWv.getStockNum().negate());
            fkc.setUseableNum(stockWv.getUseableNum().negate());
            stockService.save(fkc);

            BusiStock zkc = new BusiStock();
            BeanUtils.copyProperties(stockWv,zkc);
            zkc.setStorageType(STOCK_STATUS_XX);
            zkc.setStorageCode("GA-D-72");
            zkc.setStackNo("xx00001");
            zkc.setUseableNum(BigDecimal.ZERO);
            zkc.setStorTypeNo(CommonConstant.BASE_DEFAULT_factory_1000);
            ConfStorType confStorType = wmsRedisUtil.queryStorType(CommonConstant.BASE_DEFAULT_factory_1000, zkc.getWarehouseCode());
            if (confStorType != null) {
                zkc.setStorTypeName(confStorType.getStorTypeName());
            }
            String stockNo = WmsStockUtil.getUniqueNo(zkc);
            zkc.setUniqueNo(stockNo);
            stockService.save(zkc);

            BaseContainerType con = containerTypeService.getByStackNo(stockWv.getStackNo());
            if (con != null) {
                con.setIsUse("0");
                con.setNowAddr("");
                containerTypeService.updateById(con);
            }
            LambdaUpdateWrapper<BusiResourseUse> upUse = new LambdaUpdateWrapper<>();
            upUse.eq(BusiResourseUse::getResourseNo,stockWv.getStackNo());
            upUse.set(BusiResourseUse::getStatus,CommonConstant.RESOURCE_STATUS_RELEASE);
            resourseUseService.update(upUse);
        }
    }
}
