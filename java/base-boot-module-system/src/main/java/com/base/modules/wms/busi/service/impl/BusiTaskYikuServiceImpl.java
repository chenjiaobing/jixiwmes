package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantLW;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseSupBinItemService;
import com.base.modules.wms.base.service.IBaseSupBinService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.mapper.BusiImBoxMapper;
import com.base.modules.wms.busi.mapper.BusiTaskYikuMapper;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.ot.entity.OtLyTask;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 移库任务
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
@Service
@Slf4j
public class BusiTaskYikuServiceImpl extends ServiceImpl<BusiTaskYikuMapper, BusiTaskYiku> implements IBusiTaskYikuService {
    @Autowired
    private GenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBaseGoodsService goodsService;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private IBaseSupBinItemService supBinItemService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBaseSupBinService supBinService;
    @Autowired
    private IBusiTaskImService taskImService;
    @Autowired
    private IBusiTaskYikuHisService taskYikuHisService;
    @Autowired
    private WmsContainerUtil wmsContainerUtil;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    ExecutorService executor = Executors.newFixedThreadPool(100);
    @Autowired
    private BusiImBoxMapper busiImBoxMapper;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private ISysBaseAPI sysBaseAPI;
    @Autowired
    private IConfWhPickService confWhPickService;
    @Autowired
    private ISysDictService dictService;
    /**
     * 领用任务回收不良品
     * @return
     */
    @Override
    public BusiTaskYiku generateTaskYiku(OtLyTask ly){
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            login = new LoginUser();
            login.setUsername(BUSI_DEFAULT_CREATE_BY);
            login.setWorkNo(BUSI_DEFAULT_CREATE_BY);
        }
        String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,ly.getTaskType());
        BusiTaskYiku yiku = new BusiTaskYiku();
        yiku.setAttr1(null);
        yiku.setTaskNo(no);
        yiku.setTaskType(CommonConstant.TASK_TYPE_STYIKU);
        yiku.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        yiku.setLinkName("");


        LambdaQueryWrapper<BaseGoods> qwGoods = new LambdaQueryWrapper<>();
        qwGoods.eq(BaseGoods::getMaterialCode,ly.getMaterialCode());
        BaseGoods goods = goodsService.getOne(qwGoods);
        String warehouseCode = goods.getWarehouseCode();

        BaseBin baseBin =  binService.getByBinNoOrRfid(ly.getReturnBinNo());

        if (baseBin != null) {
            yiku.setSourceType(baseBin.getGoodsStorTypeNo());
        }
        yiku.setSourceStorage(ly.getReturnBinNo());
        if (StringUtils.isNotBlank(ly.getAttr5())) {
            yiku.setStackNo(ly.getAttr5());
        }else{
            yiku.setStackNo("xx00001");
        }

        yiku.setTaskNum(ly.getReturnSum());
        yiku.setTaskUnit(ly.getUnit());
        yiku.setCompleteNum(BigDecimal.ZERO);

        String bc = WmsUtil.getBc(new Date());
        yiku.setWorkClass(bc);

        yiku.setReqUser(login.getWorkNo());
        yiku.setReqTime(new Date());


        yiku.setStandardHour(new BigDecimal("0"));

        BigDecimal workTime = imService.getWorkTime(ly.getNgNum(), ly.getMaterialCode(), warehouseCode,yiku.getTaskType());

        yiku.setLimitHour(workTime);
        yiku.setPriority("0");

        yiku.setIsUnnormal(0);
        yiku.setProduceBatchNo("");
        yiku.setImBatchNo(ly.getImBatchNo());

        yiku.setLinkNo(ly.getTaskNo());
        yiku.setLinkType(BASE_YKLX_BLPTK);
        yiku.setLinkLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
        yiku.setLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);

        yiku.setMaterialCode(ly.getMaterialCode());
        yiku.setMaterialName(ly.getMaterialName());


        yiku.setWarehouseCode(warehouseCode);
        yiku.setUseType(ly.getAttr1());
        yiku.setSupplierCode(ly.getSupplierCode());
        yiku.setSupplierName(ly.getSupplierName());
        yiku.setOperUser(imService.getOperUser(new Date(),bc,yiku.getTaskType(),ly.getTaskNo(),goods.getMaterialCode(),CommonConstant.PRIORITY_0,workTime,yiku.getWarehouseCode(),yiku.getTarStorage(),yiku.getSupplierCode()));

          this.save(yiku);

        return yiku;
    }

    @Override
    public List<BusiTaskYiku> generateTaskYikuByUniqueNo(List<BusiImBox> boxs,
                                                         String type,
                                                         String stackNo,
                                                         String binNo){
        BaseBin bin = binService.getByBinNoOrRfid(binNo);
        List<BusiStockWv> stockWvs = stockWvService.getByStackNo(stackNo, "");
        BusiStockWv stockWv = stockWvs.get(0);
        List<BusiTaskYiku> list = new ArrayList<>();
        for (BusiImBox box : boxs) {
            String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,BASE_DEFAULT_CODE_TYPE_10);
            BusiTaskYiku yiku = new BusiTaskYiku();
            yiku.setTaskNo(no);
            yiku.setTaskType(CommonConstant.TASK_TYPE_STYIKU);
            yiku.setLinkName("");
            yiku.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
            yiku.setSourceStorage(bin.getBinNo());
            yiku.setSourceType(bin.getGoodsStorTypeNo());
            yiku.setTarType(bin.getGoodsStorTypeNo());
            yiku.setTarStorage(bin.getBinNo());
            yiku.setTaskNum(box.getBoxNum());
            yiku.setTaskUnit(stockWv.getUnit());
            yiku.setCompleteNum(box.getBoxNum());
            yiku.setReqUser(USER_DATA_AUTH_ADMIN);
            yiku.setReqTime(new Date());
            yiku.setStandardHour(new BigDecimal("0"));
            yiku.setAttr2("");
            yiku.setAttr5("");
            yiku.setPriority(BUSI_DEFAULT_STATUS_0);
            yiku.setIsUnnormal(Integer.parseInt(BUSI_DEFAULT_STATUS_0));
            yiku.setProduceBatchNo(stockWv.getProduceBatchNo());
            yiku.setImBatchNo(stockWv.getImBatchNo());
            yiku.setLinkNo(stockWv.getUniqueNo());
            yiku.setLinkType(type);
            yiku.setLinkLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
            yiku.setLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
            yiku.setStackNo(stockWv.getStackNo());
            yiku.setTarStackNo(box.getBoxNo());
            yiku.setMaterialCode(stockWv.getMaterialCode());
            yiku.setMaterialName(stockWv.getMaterialName());
            yiku.setWarehouseCode(stockWv.getWarehouseCode());
            yiku.setTarWhNo(bin.getWarehouseCode());
            yiku.setSupplierCode(stockWv.getSupplierCode());
            yiku.setSupplierName(stockWv.getSupplierName());
            yiku.setUseType(stockWv.getUseType());
            list.add(yiku);
        }
        this.saveBatch(list);
        return list;
    }


    @Override
    public List<BusiTaskYiku> generateTaskYikuByUniqueNo1(List<BusiImBox> boxs,
                                                         String type,
                                                         String stackNo,
                                                         String binNo){
        BaseBin bin = binService.getByBinNoOrRfid(binNo);
        List<BusiTaskYiku> list = new ArrayList<>();
        for (BusiImBox box : boxs) {
            LambdaQueryWrapper<BusiStockWv> qwstock = new LambdaQueryWrapper<>();
            qwstock.eq(BusiStockWv::getStackNo,stackNo);
            qwstock.eq(BusiStockWv::getMaterialCode,box.getMaterialCode());
            qwstock.eq(BusiStockWv::getSupplierCode,box.getSupplierCode());
            qwstock.eq(BusiStockWv::getStorageType,"zy");
            qwstock.gt(BusiStockWv::getStockNum,0);
            qwstock.isNotNull(BusiStockWv::getStorageCode);
            List<BusiStockWv> list1 = stockWvService.list(qwstock);
            BusiStockWv stockWv = list1.get(0);

            String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,BASE_DEFAULT_CODE_TYPE_10);
            BusiTaskYiku yiku = new BusiTaskYiku();
            yiku.setTaskNo(no);
            yiku.setTaskType(CommonConstant.TASK_TYPE_STYIKU);
            yiku.setLinkName("");
            yiku.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
            yiku.setSourceStorage(bin.getBinNo());
            yiku.setSourceType(bin.getGoodsStorTypeNo());
            yiku.setTarType(bin.getGoodsStorTypeNo());
            yiku.setTarStorage(bin.getBinNo());
            yiku.setTaskNum(box.getBoxNum());
            yiku.setTaskUnit(stockWv.getUnit());
            yiku.setCompleteNum(box.getBoxNum());
            yiku.setReqUser(USER_DATA_AUTH_ADMIN);
            yiku.setReqTime(new Date());
            yiku.setStandardHour(new BigDecimal("0"));
            yiku.setAttr2("");
            yiku.setAttr5("");
            yiku.setPriority(BUSI_DEFAULT_STATUS_0);
            yiku.setIsUnnormal(Integer.parseInt(BUSI_DEFAULT_STATUS_0));
            yiku.setProduceBatchNo(stockWv.getProduceBatchNo());
            yiku.setImBatchNo(stockWv.getImBatchNo());
            yiku.setLinkNo(stockWv.getUniqueNo());
            yiku.setLinkType(type);
            yiku.setLinkLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
            yiku.setLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
            yiku.setStackNo(stockWv.getStackNo());
            yiku.setTarStackNo(box.getBoxNo());
            yiku.setMaterialCode(box.getMaterialCode());
            yiku.setMaterialName(box.getMaterialName());
            yiku.setWarehouseCode(box.getWarehouseCode());
            yiku.setTarWhNo(bin.getWarehouseCode());
            yiku.setSupplierCode(box.getSupplierCode());
            yiku.setSupplierName(box.getSupplierName());
            yiku.setUseType(box.getAttr3());
            list.add(yiku);
        }
        this.saveBatch(list);
        return list;
    }

    /**
     * 线边退库
     * @param stockWv
     */
    @Override
    public void generateTaskYikuByUniqueNo(BusiStockWv stockWv){
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            login = new LoginUser();
            login.setUsername(BUSI_DEFAULT_CREATE_BY);
            login.setWorkNo(BUSI_DEFAULT_CREATE_BY);
        }

        String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,BASE_DEFAULT_CODE_TYPE_10);
        BusiTaskYiku yiku = new BusiTaskYiku();
        yiku.setTaskNo(no);
        yiku.setTaskType(CommonConstant.TASK_TYPE_STYIKU);
        yiku.setLinkName("");
        yiku.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        String warehouseCode = stockWv.getWarehouseCode();
        yiku.setSourceStorage(stockWv.getStorageCode());
        yiku.setSourceType(stockWv.getStorTypeNo());
        yiku.setTarType(BASE_STORETYPE_JIPEI);
        yiku.setTaskNum(stockWv.getStockNum());
        yiku.setTaskUnit(stockWv.getUnit());
        yiku.setCompleteNum(BigDecimal.ZERO);
        String bc = WmsUtil.getBc(new Date());
        yiku.setWorkClass(bc);
        yiku.setReqUser(login.getWorkNo());
        yiku.setReqTime(new Date());
        yiku.setStandardHour(new BigDecimal("0"));
        BigDecimal workTime = imService.getWorkTime(stockWv.getStockNum(), stockWv.getMaterialCode(), warehouseCode,yiku.getTaskType());
        yiku.setLimitHour(workTime);
        yiku.setAttr2("");
        yiku.setAttr5("");
        yiku.setPriority(BUSI_DEFAULT_STATUS_0);
        yiku.setIsUnnormal(Integer.parseInt(BUSI_DEFAULT_STATUS_0));
        yiku.setProduceBatchNo(stockWv.getProduceBatchNo());
        yiku.setImBatchNo(stockWv.getImBatchNo());
        yiku.setLinkNo(stockWv.getUniqueNo());
        yiku.setLinkType(BASE_YKLX_XBTK);
        yiku.setLinkLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
        yiku.setLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
//        yiku.setStackNo(stockWv.getStackNo());
//        yiku.setTarStackNo(stockWv.getStackNo());
        yiku.setMaterialCode(stockWv.getMaterialCode());
        yiku.setMaterialName(stockWv.getMaterialName());
        yiku.setWarehouseCode(warehouseCode);
        yiku.setUseType(stockWv.getUseType());
//        yiku.setSupplierCode(stockWv.getSupplierCode());
//        yiku.setSupplierName(stockWv.getSupplierName());
        yiku.setOperUser(imService.getOperUser(new Date(),bc,yiku.getTaskType(),yiku.getTaskNo(),stockWv.getMaterialCode(),CommonConstant.PRIORITY_0,workTime,yiku.getWarehouseCode(),yiku.getTarStorage(),yiku.getSupplierCode()));

        this.save(yiku);
    }


    /**
     * 移库任务添加
     */
    @Override
    public void generateTaskYikuByStock(BusiStockWv stockWv) {
        BusiStock stock = new BusiStock();
        BeanUtils.copyProperties(stockWv,stock);
        generateTaskYikuByStock(stock);
    }

    /**
     * 移库任务添加
     * @param busiStock
     */
    @Override
    public void generateTaskYikuByStock(BusiStock busiStock) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        BusiTaskYiku busiTaskYiku = new BusiTaskYiku();
        String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,"yiku");
        busiTaskYiku.setTaskNo(no);
        busiTaskYiku.setTaskNum(busiStock.getStockNum());
        busiTaskYiku.setAttr1(busiStock.getStorageType());
        busiTaskYiku.setTaskType(CommonConstant.TASK_TYPE_STYIKU);
        busiTaskYiku.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        busiTaskYiku.setSourceType(busiStock.getStorTypeNo());
        busiTaskYiku.setSourceStorage(busiStock.getStorageCode());

        busiTaskYiku.setTaskUnit(busiStock.getUnit());
        busiTaskYiku.setAttr4(busiStock.getUniqueNo());
        if(busiStock.getCompleteNum() != null){
            busiTaskYiku.setCompleteNum(busiStock.getCompleteNum());
        }
        if(busiTaskYiku.getCompleteNum() == null ){
            busiTaskYiku.setCompleteNum(new BigDecimal("0"));
        }
      /*  //目标盛具
        busiTaskYiku.setTarStackNo(busiStock.getTarStackNo());
        //目标储位
        busiTaskYiku.setTarStorage(busiStock.getTarStorage());*/
        //移库类型
        busiTaskYiku.setYikuDesc(busiStock.getServiceType());
        //服务编号
        busiTaskYiku.setServiceCode(busiStock.getServiceType());
        //可用类型
        busiTaskYiku.setUseType(busiStock.getUseType());


        String bc = WmsUtil.getBc(new Date());
        busiTaskYiku.setWorkClass(bc);
        busiTaskYiku.setReqUser(login.getWorkNo());
        busiTaskYiku.setReqTime(new Date());
        busiTaskYiku.setOperUser(login.getWorkNo());

        busiTaskYiku.setPriority(BUSI_DEFAULT_STATUS_0);
        busiTaskYiku.setProduceBatchNo(busiStock.getProduceBatchNo());
        busiTaskYiku.setImBatchNo(busiStock.getImBatchNo());

        busiTaskYiku.setLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
        busiTaskYiku.setStackNo(busiStock.getStackNo());

        busiTaskYiku.setMaterialCode(busiStock.getMaterialCode());
        busiTaskYiku.setMaterialName(busiStock.getMaterialName());

        BaseGoods goods = goodsService.getOne(Wrappers.<BaseGoods>lambdaQuery().eq(BaseGoods::getMaterialCode, busiStock.getMaterialCode()));
        String warehouseCode = goods.getWarehouseCode();

        busiTaskYiku.setWarehouseCode(warehouseCode);
        busiTaskYiku.setSupplierCode(busiStock.getSupplierCode());
        busiTaskYiku.setSupplierName(busiStock.getSupplierName());
        busiTaskYiku.setDjqx(busiStock.getDjqx());
        this.save(busiTaskYiku);

    }

    /**
     * 移库任务添加
     */
    @Override
    public void generateTaskImByStock(String warehouseCode,String storTypeNo,String linkNo,String stackNo,BigDecimal taskNum) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        ConfStorType confStorType = wmsRedisUtil.queryStorType(storTypeNo, warehouseCode);
        if (confStorType == null || STOCK_STATUS_LP.equals(confStorType.getStockType())) {
            log.info("取消计划单号："+linkNo+" 托盘:"+stackNo+" 数量:"+taskNum+" 当前库存在良品区不需要生成移库");
            return;
        }
        List<BusiStockWv> list = stockWvService.getByStackNo(stackNo, STOCK_STATUS_LP);
        if (list == null || list.isEmpty()){
            return;
        }
        BusiStockWv busiStock = list.get(0);
        LambdaQueryWrapper<BusiTaskYiku> qwYiku = new LambdaQueryWrapper<>();
        qwYiku.eq(BusiTaskYiku::getStackNo,stackNo);
        qwYiku.eq(BusiTaskYiku::getAttr1,busiStock.getStorageType());
        qwYiku.eq(BusiTaskYiku::getTaskStatus,TASK_STATUS_WWC);
        qwYiku.le(BusiTaskYiku::getCompleteNum,0);
        List<BusiTaskYiku> list1 = this.list(qwYiku);
        if (list1 != null && !list1.isEmpty()) {
            BusiTaskYiku taskYiku = list1.get(0);
            taskYiku.setTaskNum(busiStock.getStockNum());
            this.updateById(taskYiku);
            log.info("取消计划单号："+linkNo+" 托盘:"+stackNo+" 数量:"+taskNum+" 当前托盘有移库任务更新移库数量");
        }else{
            BusiTaskYiku busiTaskYiku = new BusiTaskYiku();
            String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,"yiku");
            busiTaskYiku.setTaskNo(no);
            busiTaskYiku.setTaskNum(taskNum);
            busiTaskYiku.setAttr1(busiStock.getStorageType());
            busiTaskYiku.setTaskType(CommonConstant.TASK_TYPE_STYIKU);
            busiTaskYiku.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
            busiTaskYiku.setSourceType(busiStock.getStorTypeNo());
            busiTaskYiku.setSourceStorage(busiStock.getStorageCode());
            busiTaskYiku.setTaskUnit(busiStock.getUnit());
            busiTaskYiku.setAttr4(busiStock.getUniqueNo());
            busiTaskYiku.setCompleteNum(new BigDecimal("0"));
            //可用类型
            busiTaskYiku.setUseType(busiStock.getUseType());
            String bc = WmsUtil.getBc(new Date());
            busiTaskYiku.setWorkClass(bc);
            busiTaskYiku.setReqUser(login.getWorkNo());
            busiTaskYiku.setReqTime(new Date());
            busiTaskYiku.setOperUser(login.getWorkNo());
            busiTaskYiku.setPriority(BUSI_DEFAULT_STATUS_0);
            busiTaskYiku.setProduceBatchNo(busiStock.getProduceBatchNo());
            busiTaskYiku.setImBatchNo(busiStock.getImBatchNo());
            busiTaskYiku.setLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
            busiTaskYiku.setStackNo(busiStock.getStackNo());
            busiTaskYiku.setMaterialCode(busiStock.getMaterialCode());
            busiTaskYiku.setMaterialName(busiStock.getMaterialName());
            busiTaskYiku.setWarehouseCode(busiStock.getWarehouseCode());
            busiTaskYiku.setSupplierCode(busiStock.getSupplierCode());
            busiTaskYiku.setSupplierName(busiStock.getSupplierName());
            busiTaskYiku.setUseType(busiStock.getUseType());
            busiTaskYiku.setLinkNo(linkNo);
            busiTaskYiku.setLinkType(CommonConstant.TASK_TYPE_JHQXFK);
            this.save(busiTaskYiku);
            log.info("取消计划单号："+linkNo+" 托盘:"+stackNo+" 数量:"+taskNum+" 生成jhqxfk移库任务");
        }
    }

    /**
     * 不良品移库
     * @param busiStock
     * @param big
     * @param i
     * @param taskIm
     * @param yikuType
     */
    @Override
    public void generateTaskYikuByStockWv(BusiStockWv busiStock, BigDecimal big, Integer i, BusiTaskIm taskIm,String yikuType) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        BusiTaskYiku busiTaskYiku = new BusiTaskYiku();
        String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,"yiku");
        busiTaskYiku.setTaskNo(no);
        busiTaskYiku.setTaskType(yikuType);
        busiTaskYiku.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        busiTaskYiku.setSourceType(busiStock.getStorTypeNo());
        busiTaskYiku.setSourceStorage(busiStock.getStorageCode());

        busiTaskYiku.setTaskUnit(busiStock.getUnit());
        busiTaskYiku.setAttr4(busiStock.getUniqueNo());
        busiTaskYiku.setTaskNum(big);
        busiTaskYiku.setCompleteNum(new BigDecimal("0"));

        String bc = WmsUtil.getBc(new Date());
        busiTaskYiku.setWorkClass(bc);
        busiTaskYiku.setReqUser(login.getWorkNo());
        busiTaskYiku.setReqTime(new Date());
        busiTaskYiku.setOperUser(login.getWorkNo());
        busiTaskYiku.setAttr1(busiStock.getStorageType());

        busiTaskYiku.setPriority(BUSI_DEFAULT_STATUS_0);
        busiTaskYiku.setProduceBatchNo(busiStock.getProduceBatchNo());
        busiTaskYiku.setImBatchNo(busiStock.getImBatchNo());

        busiTaskYiku.setLineItemNo(i + "");
        if (STACK_NO_BLP_Q.equals(busiStock.getStackNo())) {
            busiTaskYiku.setStackNo(busiStock.getStackNo());
        }else{
            busiTaskYiku.setStackNo(null);
        }

        busiTaskYiku.setMaterialCode(busiStock.getMaterialCode());
        busiTaskYiku.setMaterialName(busiStock.getMaterialName());

        BaseGoods goods = goodsService.getOne(Wrappers.<BaseGoods>lambdaQuery().eq(BaseGoods::getMaterialCode, busiStock.getMaterialCode()));
        String warehouseCode = goods.getWarehouseCode();

        busiTaskYiku.setWarehouseCode(warehouseCode);
        busiTaskYiku.setUseType(busiStock.getUseType());
        busiTaskYiku.setSupplierCode(busiStock.getSupplierCode());
        busiTaskYiku.setSupplierName(busiStock.getSupplierName());
        busiTaskYiku.setLinkNo(taskIm.getLinkNo());
        busiTaskYiku.setLinkLineItemNo(taskIm.getLineItemNo());

        this.save(busiTaskYiku);

    }

    @Async
    @Override
    public void generateTaskYikuByImNo(String linkNo) {
        BusiIm im = imService.getByImNo(linkNo);
        String supplierCode = im.getSupplierCode();
        // 查询供应商储位是否已满，满了就生成理货任务

        // 供应商已用库位
        int supBinFullNum = stockService.getBinIsFull(im.getWarehouseCode(),supplierCode);

        LambdaQueryWrapper<BaseSupBin> qwSupBin = new LambdaQueryWrapper<>();
        qwSupBin.eq(BaseSupBin::getSupplyNo,supplierCode);
        BaseSupBin supBin = supBinService.getOne(qwSupBin, false);

        if (supBin == null){
            return;
        }

        // 供应商签约库位
        BigDecimal binSum = supBin.getBinSum();
        if (supBinFullNum < binSum.intValue()){
            // 查询供应商签约库位是否被占
//            List<BaseSupBinItem> supBinItems = supBinItemService.selectByMainId(supplierCode);
//            List<String> bins = supBinItems.stream().map(BaseSupBinItem::getBinNo).collect(Collectors.toList());

            // 查询被占用的储位
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.inSql(BusiStockWv::getStorageCode,"select bin_no from base_sup_bin_item where supply_no = '" + supplierCode + "'");
            qwStockWv.ne(BusiStockWv::getSupplierCode,supplierCode);
            qwStockWv.gt(BusiStockWv::getStockNum,0);
            qwStockWv.eq(BusiStockWv::getWarehouseCode,im.getWarehouseCode());
            qwStockWv.apply("cast(stor_type_no as  DECIMAL (10, 0)) >= 500 and cast(stor_type_no as  DECIMAL (10, 0)) < 600");
            List<BusiStockWv> stockWvs = stockWvService.list(qwStockWv);

            Map<String, List<BusiStockWv>> listMap = stockWvs.stream().collect(Collectors.groupingBy(BusiStockWv::getSupplierCode, Collectors.toList()));

            for (Map.Entry<String, List<BusiStockWv>> entry : listMap.entrySet()) {
                String supplierCode1 = entry.getKey();
                int supBinFullNum1 = stockService.getBinIsFull(im.getWarehouseCode(),supplierCode1);
                LambdaQueryWrapper<BaseSupBinItem> qwSupBin1 = new LambdaQueryWrapper<>();
                qwSupBin1.eq(BaseSupBinItem::getSupplyNo,supplierCode1);
                int supBin1 = supBinItemService.count(qwSupBin1);
                // 供应商签约库位
                int blank = supBin1 - supBinFullNum1;

                if (blank > 0) {
                    int i = 0;
                    int lineItemNo = 10;
                    for (BusiStockWv stockWv : entry.getValue()) {
                        if (i == blank) {
                            break;
                        }
                        i++;
                        String uniqueNo = stockWv.getUniqueNo();
                        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
                        qwTask.ne(BusiTaskIm::getTaskStatus,TASK_STATUS_YWC);
                        qwTask.eq(BusiTaskIm::getAttr4,uniqueNo);
                        int count = taskImService.count();

                        if (count > 0) {
                            continue;
                        }
                        taskImService.generateTaskShangjia(stockWv,lineItemNo);
                        lineItemNo += 10;

                    }

                }

            }


        }

    }

    @Override
    public void addZTyiku(String stackNo, String binNo) {
        addZTyiku(stackNo,binNo,null,null);
    }

    @Override
    public void addZTyiku3(String stackNo, String binNo,String type,String useType,String warehouseCode) {
        //移库，寄售转非限制，非限制转寄售，直投，直退，盛具9999换箱码
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isBlank(stackNo)){
            return;
        }
        if(login == null){
            login = new LoginUser();
            login.setUsername("admin");
            login.setWorkNo("admin");
        }
        BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);
        if (containerType != null) {
            stackNo = containerType.getContainerNo();
        }
        String GoodsStorTypeNo = "";
        String StorTypeName = "";
        String binNOnew = "";
        String warehouseCode1 = "";
        String tarStackNo = "";
        String stockSum="";
        String useableNum="";
        if("chaibaozt".equals(type)){
            tarStackNo = stackNo+ "-SJZX-" + System.currentTimeMillis();
        }else{
            tarStackNo = stackNo;

            BaseBin bintemp = binService.getByBinNoOrRfid(binNo,warehouseCode);

            if (bintemp == null){
                log.info("整托移库:{} 仓位不存在:{}",stackNo,binNo);
                return;
            }else{
                binNo = bintemp.getBinNo();
                binNOnew = bintemp.getBinNo();
                warehouseCode1 = bintemp.getWarehouseCode();
            }
            ConfStorType storType = wmsRedisUtil.queryStorType(bintemp.getGoodsStorTypeNo(), bintemp.getWarehouseCode());
            if (storType == null){
                log.info("整托移库:{} 存储类型不存在:{}",stackNo,bintemp.getGoodsStorTypeNo());
                String content = "";
                String formatstr = "整托移库:%s 存储类型不存在:%s";
                content = String.format(formatstr, stackNo,bintemp.getGoodsStorTypeNo(),formatstr);
                try{
                    sysBaseAPI.sendMessage("", login, login, "WMS后台操作失败！",
                            content, true);
                }catch(Exception e){
                    e.printStackTrace();
                }
                return;
            }else{
                GoodsStorTypeNo = storType.getStorTypeNo();
                StorTypeName = storType.getStorTypeName();
            }
        }


        LambdaQueryWrapper<BusiTaskYiku> qwYiku = new LambdaQueryWrapper<>();
        qwYiku.eq(BusiTaskYiku::getStackNo,stackNo);
        qwYiku.eq(BusiTaskYiku::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
        qwYiku.eq(BusiTaskYiku::getTaskType,CommonConstant.TASK_TYPE_ZTYIKU);
        List<BusiTaskYiku> taskYikus = this.list(qwYiku);

        if (CollectionUtils.isEmpty(taskYikus)){
//            BusiStock stock = new BusiStock();
//            stock.setStackNo(stackNo);
//            if("chaibaozt".equals(type)){
//                stock.setWarehouseCode("9999");
//            }
//            stock.setStorageType(STOCK_STATUS_LP);
//            List<BusiStockWv> list = stockService.getStockList(stock);
            LambdaQueryWrapper<BusiStockWv> qwStockWv2 = new LambdaQueryWrapper<>();
            qwStockWv2.eq(BusiStockWv::getStackNo, stackNo);
            qwStockWv2.eq(BusiStockWv::getStorageType, "lp");
            qwStockWv2.ne(BusiStockWv::getStorageCode, "");
            qwStockWv2.isNotNull(BusiStockWv::getStorageCode);
            qwStockWv2.gt(BusiStockWv::getStockNum,0);
            qwStockWv2.orderByAsc(BusiStockWv::getImBatchNo);
            List<BusiStockWv> list = stockWvService.list(qwStockWv2);
            String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,"yiku");
            int i = 10;
            for (BusiStockWv busiStock : list) {
                if("chaibaozt".equals(type)){
                    GoodsStorTypeNo = busiStock.getStorTypeNo();
                    StorTypeName = busiStock.getStorTypeName();
                    binNOnew = busiStock.getStorageCode();
                    warehouseCode1 = busiStock.getWarehouseCode();
                }
                BusiTaskYiku busiTaskYiku = new BusiTaskYiku();
                busiTaskYiku.setTaskNo(no);
                busiTaskYiku.setTaskType(CommonConstant.TASK_TYPE_ZTYIKU);
                busiTaskYiku.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                busiTaskYiku.setSourceType(busiStock.getStorTypeNo());
                busiTaskYiku.setSourceStorage(busiStock.getStorageCode());
                busiTaskYiku.setLinkType(type);
                busiTaskYiku.setUseType(busiStock.getUseType());
                busiTaskYiku.setTaskUnit(busiStock.getUnit());
                busiTaskYiku.setAttr4(busiStock.getUniqueNo());
                busiTaskYiku.setAttr1(busiStock.getStorageType());
                busiTaskYiku.setTaskNum(busiStock.getStockNum());
                busiTaskYiku.setCompleteNum(busiStock.getStockNum());

                String bc = WmsUtil.getBc(new Date());
                busiTaskYiku.setWorkClass(bc);
                busiTaskYiku.setReqUser(login.getWorkNo());
                busiTaskYiku.setReqTime(new Date());
                busiTaskYiku.setOperUser(login.getWorkNo());

                busiTaskYiku.setPriority(BUSI_DEFAULT_STATUS_0);
                busiTaskYiku.setProduceBatchNo(busiStock.getProduceBatchNo());
                busiTaskYiku.setImBatchNo(busiStock.getImBatchNo());

                busiTaskYiku.setLineItemNo(i + "");
                i+=10;
                busiTaskYiku.setStackNo(busiStock.getStackNo());
                busiTaskYiku.setTarStackNo(tarStackNo);

                busiTaskYiku.setMaterialCode(busiStock.getMaterialCode());
                busiTaskYiku.setMaterialName(busiStock.getMaterialName());
                busiTaskYiku.setWarehouseCode(busiStock.getWarehouseCode());
                busiTaskYiku.setTarWhNo(warehouseCode1);
                busiTaskYiku.setTarType(GoodsStorTypeNo);
                busiTaskYiku.setTarStorage(binNOnew);
                busiTaskYiku.setSupplierCode(busiStock.getSupplierCode());
                busiTaskYiku.setSupplierName(busiStock.getSupplierName());
                busiTaskYiku.setOperTime(new Date());
                // 找到对应库存   添加负库存

                BusiStock newStock = new BusiStock();
                BeanUtils.copyProperties(busiStock,newStock);
                newStock.setId(null);
                newStock.setCreateBy(null);
                newStock.setCreateTime(null);
                newStock.setUpdateTime(null);
                newStock.setUpdateBy(null);

                BusiStock newStock1 = new BusiStock();
                BeanUtils.copyProperties(newStock,newStock1);

                newStock.setStockNum(busiStock.getStockNum().negate());
                newStock.setUseableNum(busiStock.getUseableNum().negate());

//                String stockNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_STOCK, CommonConstant.STOCK_UNIQUE_NO);
                newStock1.setStockNum(busiStock.getStockNum());
                newStock1.setStackNo(busiTaskYiku.getTarStackNo());
                newStock1.setUseableNum(busiStock.getStockNum());
                newStock1.setStorTypeNo(GoodsStorTypeNo);
                newStock1.setStorTypeName(StorTypeName);
                newStock1.setStorageCode(binNOnew);
                if (CommonConstantLW.TASK_TYPE_JSZFXZ.equals(type)
                        ||CommonConstantLW.TASK_TYPE_FXZZJS.equals(type)
                        ||CommonConstantLW.TASK_TYPE_YIKU.equals(type)) {
                    newStock1.setUseType(useType);
                }
                newStock1.setWarehouseCode(warehouseCode1);
                String stockNo = WmsStockUtil.getUniqueNo(newStock1);
                newStock1.setUniqueNo(stockNo);

                busiTaskYiku.setAttr3(stockNo);
                BusiTaskYikuHis yikuHis = new BusiTaskYikuHis();
                BeanUtils.copyProperties(busiTaskYiku,yikuHis);
                this.save(busiTaskYiku);
                stockService.save(newStock);
                stockService.save(newStock1);
                stockService.updateStockTime(newStock1);

                // 查询一下当前托盘收货编号是否有任务有的话就更新仓位信息
                LambdaQueryWrapper<BusiTaskIm> qwTaskfl = new LambdaQueryWrapper<>();
                qwTaskfl.eq(BusiTaskIm::getAttr4,busiStock.getUniqueNo());
                qwTaskfl.and(q -> {
                    q.ne(BusiTaskIm::getTaskStatus,CommonConstant.TASK_STATUS_YWC)
                            .or()
                            .isNull(BusiTaskIm::getTaskStatus);
                });
                List<BusiTaskIm> flTaskIms = taskImService.list(qwTaskfl);
                for (BusiTaskIm fl : flTaskIms) {
                    fl.setSourceType(GoodsStorTypeNo);
                    fl.setSourceStorage(binNo);
                    fl.setStackNo(busiTaskYiku.getTarStackNo());
                    fl.setAttr4(stockNo);
                    taskImService.updateById(fl);
                }
                //设置目标仓库
                yikuHis.setWarehouseCode(warehouseCode1);
                yikuHis.setAttr1(busiTaskYiku.getWarehouseCode());//原始仓库
                yikuHis.setUseType(newStock1.getUseType());

                taskYikuHisService.save(yikuHis);

            }
        }else{
            for (BusiTaskYiku yiku : taskYikus) {

                BusiStockWv store = stockWvService.getByUnique(yiku.getAttr4()).get(0);

                yiku.setOperUser(login.getWorkNo());
                yiku.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                yiku.setOperTime(new Date());
                yiku.setTarType(GoodsStorTypeNo);
                yiku.setTarStorage(binNOnew);
                yiku.setTarStackNo(tarStackNo);
                yiku.setLinkType(type);
                // 找到对应库存   添加负库存

                BusiStock newStock = new BusiStock();
                BeanUtils.copyProperties(store,newStock);
                newStock.setId(null);
                newStock.setCreateBy(null);
                newStock.setCreateTime(null);
                newStock.setUpdateTime(null);
                newStock.setUpdateBy(null);

                BusiStock newStock1 = new BusiStock();
                BeanUtils.copyProperties(newStock,newStock1);

                newStock.setStockNum(store.getStockNum().negate());
                newStock.setUseableNum(store.getUseableNum().negate());
                stockService.saveFkc(newStock.getUniqueNo(),store.getStockNum(),yiku.getTaskNo());

//                String stockNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_STOCK, CommonConstant.STOCK_UNIQUE_NO);
                newStock1.setStockNum(store.getStockNum());
                newStock1.setStackNo(yiku.getTarStackNo());
                newStock1.setUseableNum(store.getUseableNum());
                newStock1.setStorTypeNo(GoodsStorTypeNo);
                newStock1.setStorTypeName(StorTypeName);
                newStock1.setStorageCode(binNOnew);
                newStock1.setWarehouseCode(warehouseCode1);
                if (CommonConstantLW.TASK_TYPE_JSZFXZ.equals(type)
                        ||CommonConstantLW.TASK_TYPE_FXZZJS.equals(type)
                        ||CommonConstantLW.TASK_TYPE_YIKU.equals(type)) {
                    newStock1.setUseType(useType);
                }
                String stockNo = WmsStockUtil.getUniqueNo(newStock1);
                newStock1.setUniqueNo(stockNo);
                stockService.save(newStock1);
                stockService.updateStockTime(newStock1);

                // 查询一下当前托盘收货编号是否有任务有的话就更新仓位信息

                LambdaQueryWrapper<BusiTaskIm> qwTaskfl = new LambdaQueryWrapper<>();
                qwTaskfl.eq(BusiTaskIm::getAttr4,store.getUniqueNo());
                qwTaskfl.eq(BusiTaskIm::getStackNo,store.getStackNo());
                qwTaskfl.and(q -> {
                    q.ne(BusiTaskIm::getTaskStatus,CommonConstant.TASK_STATUS_YWC)
                            .or()
                            .isNull(BusiTaskIm::getTaskStatus);
                });
                List<BusiTaskIm> flTaskIms = taskImService.list(qwTaskfl);
                for (BusiTaskIm fl : flTaskIms) {
                    fl.setSourceType(GoodsStorTypeNo);
                    fl.setSourceStorage(binNo);
                    fl.setStackNo(stackNo);
                    fl.setAttr4(stockNo);
                    taskImService.updateById(fl);
                }

                yiku.setAttr3(stockNo);
                BusiTaskYikuHis yikuHis = new BusiTaskYikuHis();
                BeanUtils.copyProperties(yiku,yikuHis);
                this.updateById(yiku);
                //设置目标仓库
                yikuHis.setWarehouseCode(warehouseCode1);
                yikuHis.setUseType(newStock1.getUseType());

                taskYikuHisService.save(yikuHis);
            }
        }
    }



    @Override
    public void addZTyiku(String stackNo, String binNo,String type,String useType) {
        //移库，寄售转非限制，非限制转寄售，直投，直退，盛具9999换箱码
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isBlank(stackNo)){
            return;
        }
        if(login == null){
            login = new LoginUser();
            login.setUsername("admin");
            login.setWorkNo("admin");
        }
        BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);
        if (containerType != null) {
            stackNo = containerType.getContainerNo();
        }
        String GoodsStorTypeNo = "";
        String StorTypeName = "";
        String binNOnew = "";
        String warehouseCode = "";
        String tarStackNo = "";
        String stockSum="";
        String useableNum="";
        if("chaibaozt".equals(type)){
            tarStackNo = stackNo+ "-SJZX-" + System.currentTimeMillis();
        }else{
            tarStackNo = stackNo;

            BaseBin bintemp = binService.getByBinNoOrRfid(binNo);

            if (bintemp == null){
                log.info("整托移库:{} 仓位不存在:{}",stackNo,binNo);
                return;
            }else{
                binNo = bintemp.getBinNo();
                binNOnew = bintemp.getBinNo();
                warehouseCode = bintemp.getWarehouseCode();
            }
            ConfStorType storType = wmsRedisUtil.queryStorType(bintemp.getGoodsStorTypeNo(), bintemp.getWarehouseCode());
            if (storType == null){
                log.info("整托移库:{} 存储类型不存在:{}",stackNo,bintemp.getGoodsStorTypeNo());
                String content = "";
                String formatstr = "整托移库:%s 存储类型不存在:%s";
                content = String.format(formatstr, stackNo,bintemp.getGoodsStorTypeNo(),formatstr);
                try{
                    sysBaseAPI.sendMessage("", login, login, "WMS后台操作失败！",
                            content, true);
                }catch(Exception e){
                    e.printStackTrace();
                }
                return;
            }else{
                GoodsStorTypeNo = storType.getStorTypeNo();
                StorTypeName = storType.getStorTypeName();
            }
        }


        LambdaQueryWrapper<BusiTaskYiku> qwYiku = new LambdaQueryWrapper<>();
        qwYiku.eq(BusiTaskYiku::getStackNo,stackNo);
        qwYiku.eq(BusiTaskYiku::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
        qwYiku.eq(BusiTaskYiku::getTaskType,CommonConstant.TASK_TYPE_ZTYIKU);
        List<BusiTaskYiku> taskYikus = this.list(qwYiku);

        if (CollectionUtils.isEmpty(taskYikus)){
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getStackNo,stackNo);
            if("chaibaozt".equals(type)){
                qwStockWv.eq(BusiStockWv::getWarehouseCode,"9999");
            }
            qwStockWv.gt(BusiStockWv::getStockNum,0);
            List<BusiStockWv> list = stockWvService.list(qwStockWv);

            String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,"yiku");
            int i = 10;
            for (BusiStockWv busiStock : list) {
                if("chaibaozt".equals(type)){
                     GoodsStorTypeNo = busiStock.getStorTypeNo();
                     StorTypeName = busiStock.getStorTypeName();
                     binNOnew = busiStock.getStorageCode();
                     warehouseCode = busiStock.getWarehouseCode();
                }
                BusiTaskYiku busiTaskYiku = new BusiTaskYiku();
                busiTaskYiku.setTaskNo(no);
                busiTaskYiku.setTaskType(CommonConstant.TASK_TYPE_ZTYIKU);
                busiTaskYiku.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                busiTaskYiku.setSourceType(busiStock.getStorTypeNo());
                busiTaskYiku.setSourceStorage(busiStock.getStorageCode());
                busiTaskYiku.setLinkType(type);
                busiTaskYiku.setUseType(busiStock.getUseType());
                busiTaskYiku.setTaskUnit(busiStock.getUnit());
                busiTaskYiku.setAttr4(busiStock.getUniqueNo());
                busiTaskYiku.setAttr1(busiStock.getStorageType());
                busiTaskYiku.setTaskNum(busiStock.getStockNum());
                busiTaskYiku.setCompleteNum(busiStock.getStockNum());

                String bc = WmsUtil.getBc(new Date());
                busiTaskYiku.setWorkClass(bc);
                busiTaskYiku.setReqUser(login.getWorkNo());
                busiTaskYiku.setReqTime(new Date());
                busiTaskYiku.setOperUser(login.getWorkNo());

                busiTaskYiku.setPriority(BUSI_DEFAULT_STATUS_0);
                busiTaskYiku.setProduceBatchNo(busiStock.getProduceBatchNo());
                busiTaskYiku.setImBatchNo(busiStock.getImBatchNo());

                busiTaskYiku.setLineItemNo(i + "");
                i+=10;
                busiTaskYiku.setStackNo(busiStock.getStackNo());
                busiTaskYiku.setTarStackNo(tarStackNo);

                busiTaskYiku.setMaterialCode(busiStock.getMaterialCode());
                busiTaskYiku.setMaterialName(busiStock.getMaterialName());
                busiTaskYiku.setWarehouseCode(busiStock.getWarehouseCode());
                busiTaskYiku.setTarWhNo(warehouseCode);
                busiTaskYiku.setTarType(GoodsStorTypeNo);
                busiTaskYiku.setTarStorage(binNOnew);
                busiTaskYiku.setSupplierCode(busiStock.getSupplierCode());
                busiTaskYiku.setSupplierName(busiStock.getSupplierName());
                busiTaskYiku.setOperTime(new Date());
                // 找到对应库存   添加负库存

                BusiStock newStock = new BusiStock();
                BeanUtils.copyProperties(busiStock,newStock);
                newStock.setId(null);
                newStock.setCreateBy(null);
                newStock.setCreateTime(null);
                newStock.setUpdateTime(null);
                newStock.setUpdateBy(null);

                BusiStock newStock1 = new BusiStock();
                BeanUtils.copyProperties(newStock,newStock1);

                newStock.setStockNum(busiStock.getStockNum().negate());
                newStock.setUseableNum(busiStock.getUseableNum().negate());

//                String stockNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_STOCK, CommonConstant.STOCK_UNIQUE_NO);
                newStock1.setStockNum(busiStock.getStockNum());
                newStock1.setStackNo(busiTaskYiku.getTarStackNo());
                newStock1.setUseableNum(busiStock.getStockNum());
                newStock1.setStorTypeNo(GoodsStorTypeNo);
                newStock1.setStorTypeName(StorTypeName);
                newStock1.setStorageCode(binNOnew);
                if (CommonConstantLW.TASK_TYPE_JSZFXZ.equals(type)
                        ||CommonConstantLW.TASK_TYPE_FXZZJS.equals(type)
                        ||CommonConstantLW.TASK_TYPE_YIKU.equals(type)) {
                    newStock1.setUseType(useType);
                }
                newStock1.setWarehouseCode(warehouseCode);
                String stockNo = WmsStockUtil.getUniqueNo(newStock1);
                newStock1.setUniqueNo(stockNo);

                busiTaskYiku.setAttr3(stockNo);
                BusiTaskYikuHis yikuHis = new BusiTaskYikuHis();
                BeanUtils.copyProperties(busiTaskYiku,yikuHis);
                this.save(busiTaskYiku);
                stockService.save(newStock);
                stockService.save(newStock1);
                stockService.updateStockTime(newStock1);

                // 查询一下当前托盘收货编号是否有任务有的话就更新仓位信息
                LambdaQueryWrapper<BusiTaskIm> qwTaskfl = new LambdaQueryWrapper<>();
                qwTaskfl.eq(BusiTaskIm::getAttr4,busiStock.getUniqueNo());
                qwTaskfl.and(q -> {
                    q.ne(BusiTaskIm::getTaskStatus,CommonConstant.TASK_STATUS_YWC)
                            .or()
                            .isNull(BusiTaskIm::getTaskStatus);
                });
                List<BusiTaskIm> flTaskIms = taskImService.list(qwTaskfl);
                for (BusiTaskIm fl : flTaskIms) {
                    fl.setSourceType(GoodsStorTypeNo);
                    fl.setSourceStorage(binNo);
                    fl.setStackNo(busiTaskYiku.getTarStackNo());
                    fl.setAttr4(stockNo);
                    taskImService.updateById(fl);
                }
                //设置目标仓库
                yikuHis.setWarehouseCode(warehouseCode);
                yikuHis.setAttr1(busiTaskYiku.getWarehouseCode());//原始仓库
                yikuHis.setUseType(newStock1.getUseType());

                taskYikuHisService.save(yikuHis);

            }
        }else{
            for (BusiTaskYiku yiku : taskYikus) {

                BusiStockWv store = stockWvService.getByUnique(yiku.getAttr4()).get(0);

                yiku.setOperUser(login.getWorkNo());
                yiku.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                yiku.setOperTime(new Date());
                yiku.setTarType(GoodsStorTypeNo);
                yiku.setTarStorage(binNOnew);
                yiku.setTarStackNo(tarStackNo);
                yiku.setLinkType(type);
                // 找到对应库存   添加负库存

                BusiStock newStock = new BusiStock();
                BeanUtils.copyProperties(store,newStock);
                newStock.setId(null);
                newStock.setCreateBy(null);
                newStock.setCreateTime(null);
                newStock.setUpdateTime(null);
                newStock.setUpdateBy(null);

                BusiStock newStock1 = new BusiStock();
                BeanUtils.copyProperties(newStock,newStock1);

                newStock.setStockNum(store.getStockNum().negate());
                newStock.setUseableNum(store.getUseableNum().negate());
                stockService.saveFkc(newStock.getUniqueNo(),store.getStockNum(),yiku.getTaskNo());

//                String stockNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_STOCK, CommonConstant.STOCK_UNIQUE_NO);
                newStock1.setStockNum(store.getStockNum());
                newStock1.setStackNo(yiku.getTarStackNo());
                newStock1.setUseableNum(store.getUseableNum());
                newStock1.setStorTypeNo(GoodsStorTypeNo);
                newStock1.setStorTypeName(StorTypeName);
                newStock1.setStorageCode(binNOnew);
                newStock1.setWarehouseCode(warehouseCode);
                if (CommonConstantLW.TASK_TYPE_JSZFXZ.equals(type)
                        ||CommonConstantLW.TASK_TYPE_FXZZJS.equals(type)
                        ||CommonConstantLW.TASK_TYPE_YIKU.equals(type)) {
                    newStock1.setUseType(useType);
                }
                String stockNo = WmsStockUtil.getUniqueNo(newStock1);
                newStock1.setUniqueNo(stockNo);
                stockService.save(newStock1);
                stockService.updateStockTime(newStock1);

                // 查询一下当前托盘收货编号是否有任务有的话就更新仓位信息

                LambdaQueryWrapper<BusiTaskIm> qwTaskfl = new LambdaQueryWrapper<>();
                qwTaskfl.eq(BusiTaskIm::getAttr4,store.getUniqueNo());
                qwTaskfl.eq(BusiTaskIm::getStackNo,store.getStackNo());
                qwTaskfl.and(q -> {
                    q.ne(BusiTaskIm::getTaskStatus,CommonConstant.TASK_STATUS_YWC)
                            .or()
                            .isNull(BusiTaskIm::getTaskStatus);
                });
                List<BusiTaskIm> flTaskIms = taskImService.list(qwTaskfl);
                for (BusiTaskIm fl : flTaskIms) {
                    fl.setSourceType(GoodsStorTypeNo);
                    fl.setSourceStorage(binNo);
                    fl.setStackNo(stackNo);
                    fl.setAttr4(stockNo);
                    taskImService.updateById(fl);
                }

                yiku.setAttr3(stockNo);
                BusiTaskYikuHis yikuHis = new BusiTaskYikuHis();
                BeanUtils.copyProperties(yiku,yikuHis);
                this.updateById(yiku);
                //设置目标仓库
                yikuHis.setWarehouseCode(warehouseCode);
                yikuHis.setUseType(newStock1.getUseType());

                taskYikuHisService.save(yikuHis);
            }
        }
    }



    @Override
    public void addZTyiku2(String stackNo, String binNo,String type,String useType,String stockNums,String uniqueno,String newBoxNo,String linkno) {
        //移库，寄售转非限制，非限制转寄售，直投，直退，盛具9999换箱码
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isBlank(stackNo)){
            return;
        }
        BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);
        if (containerType != null) {
            stackNo = containerType.getContainerNo();
        }
        String GoodsStorTypeNo = "";
        String StorTypeName = "";
        String binNOnew = "";
        String warehouseCode = "";
        String factory = "";
        String lgort = "";
        String tarStackNo = "";
        String stockNumStr = stockNums;
        BigDecimal stockNum = new BigDecimal(stockNumStr);
        BaseBin bin = binService.getByBinNoOrRfid(binNo);
        if (bin != null) {
            warehouseCode = bin.getWarehouseCode();
        }
        ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, warehouseCode).one();
        if (one != null) {
            factory = one.getFactory();
            lgort = one.getAddrNo();
        }
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo,stackNo);
        qwStockWv.eq(BusiStockWv::getUniqueNo, uniqueno);
        qwStockWv.gt(BusiStockWv::getStockNum,0);
        qwStockWv.isNotNull(BusiStockWv::getStackNo);
        List<BusiStockWv> list = stockWvService.list(qwStockWv);
//        String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,"yiku");
        int i = 10;
        for (BusiStockWv busiStock : list) {
            BusiTaskYiku busiTaskYiku = new BusiTaskYiku();
            busiTaskYiku.setTaskNo(linkno);
            busiTaskYiku.setTaskType(CommonConstant.TASK_TYPE_ZTYIKU);
            busiTaskYiku.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
            busiTaskYiku.setSourceType(busiStock.getStorTypeNo());
            busiTaskYiku.setSourceStorage(busiStock.getStorageCode());
            busiTaskYiku.setLinkType(type);
            busiTaskYiku.setUseType(busiStock.getUseType());
            busiTaskYiku.setTaskUnit(busiStock.getUnit());
            busiTaskYiku.setAttr1(busiStock.getStorageType());
            busiTaskYiku.setTaskNum(stockNum);
            busiTaskYiku.setCompleteNum(stockNum);

            String bc = WmsUtil.getBc(new Date());
            busiTaskYiku.setWorkClass(bc);
            busiTaskYiku.setReqUser(login.getWorkNo());
            busiTaskYiku.setReqTime(new Date());
            busiTaskYiku.setOperUser(login.getWorkNo());
            busiTaskYiku.setPriority(BUSI_DEFAULT_STATUS_0);
            busiTaskYiku.setProduceBatchNo(busiStock.getProduceBatchNo());
            busiTaskYiku.setImBatchNo(busiStock.getImBatchNo());

            busiTaskYiku.setLineItemNo(i + "");
            i += 10;
            busiTaskYiku.setStackNo(busiStock.getStackNo());
            busiTaskYiku.setMaterialCode(busiStock.getMaterialCode());
            busiTaskYiku.setMaterialName(busiStock.getMaterialName());
            busiTaskYiku.setWarehouseCode(busiStock.getWarehouseCode());
            busiTaskYiku.setTarType(GoodsStorTypeNo);
            busiTaskYiku.setTarStorage(binNOnew);
            busiTaskYiku.setSupplierCode(busiStock.getSupplierCode());
            busiTaskYiku.setSupplierName(busiStock.getSupplierName());
            busiTaskYiku.setOperTime(new Date());

            // 找到对应库存   添加负库存
            BusiStock newStock = new BusiStock();
            BeanUtils.copyProperties(busiStock, newStock);
            newStock.setId(null);
            newStock.setCreateBy(null);
            newStock.setCreateTime(null);
            newStock.setUpdateTime(null);
            newStock.setUpdateBy(null);
            newStock.setStockNum(stockNum.negate());
            newStock.setUseableNum(stockNum.negate());
            stockService.save(newStock);

            BusiStockWv newNo = stockWvService.lambdaQuery().eq(BusiStockWv::getStackNo, newBoxNo).one();
            busiTaskYiku.setTarStackNo(newBoxNo);//新
            busiTaskYiku.setAttr4(uniqueno);//旧
            busiTaskYiku.setAttr3(newNo.getUniqueNo());//新
            BusiTaskYikuHis yikuHis = new BusiTaskYikuHis();
            BeanUtils.copyProperties(busiTaskYiku, yikuHis);
            this.save(busiTaskYiku);
            //设置目标仓库
            yikuHis.setWarehouseCode(warehouseCode);
            yikuHis.setAttr1(busiTaskYiku.getWarehouseCode());//原始仓库
            yikuHis.setUseType(busiStock.getUseType());
            taskYikuHisService.save(yikuHis);
        }
    }


    @Override
    public void addZTyiku(String stackNo, String binNo,String type,String useType,String newGoodsNo) {
        //只是形态转换用
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (StringUtils.isBlank(stackNo)){
            return;
        }
        BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);
        if (containerType != null) {
            stackNo = containerType.getContainerNo();
        }
        BaseBin bin = binService.getByBinNoOrRfid(binNo);
        if (bin == null){
            log.info("整托移库:{} 仓位不存在:{}",stackNo,binNo);
            return;
        }
        ConfStorType storType = wmsRedisUtil.queryStorType(bin.getGoodsStorTypeNo(), bin.getWarehouseCode());
        if (storType == null){
            log.info("整托移库:{} 存储类型不存在:{}",stackNo,bin.getGoodsStorTypeNo());
            return;
        }
        binNo = bin.getBinNo();
        BaseGoods goods = null;
        String goodsname="";
        if (StringUtil.isNotEmpty(newGoodsNo)) {
               goods = wmsGoodsUtil.getGoods(newGoodsNo);
            if (goods != null) {
                goodsname = goods.getMaterialName();
            }
        }
        LambdaQueryWrapper<BusiTaskYiku> qwYiku = new LambdaQueryWrapper<>();
        qwYiku.eq(BusiTaskYiku::getStackNo,stackNo);
        qwYiku.eq(BusiTaskYiku::getTaskStatus,CommonConstant.TASK_STATUS_WWC);
        qwYiku.eq(BusiTaskYiku::getTaskType,CommonConstant.TASK_TYPE_ZTYIKU);
        List<BusiTaskYiku> taskYikus = this.list(qwYiku);

        if (CollectionUtils.isEmpty(taskYikus)){
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getStackNo,stackNo);
            qwStockWv.gt(BusiStockWv::getStockNum,0);
            List<BusiStockWv> list = stockWvService.list(qwStockWv);
            String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,"yiku");
            int i = 10;
            for (BusiStockWv busiStock : list) {
                BusiTaskYiku busiTaskYiku = new BusiTaskYiku();
                busiTaskYiku.setTaskNo(no);
                busiTaskYiku.setTaskType(CommonConstant.TASK_TYPE_ZTYIKU);
                busiTaskYiku.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                busiTaskYiku.setSourceType(busiStock.getStorTypeNo());
                busiTaskYiku.setSourceStorage(busiStock.getStorageCode());
                busiTaskYiku.setLinkType(type);

                busiTaskYiku.setTaskUnit(busiStock.getUnit());
                busiTaskYiku.setUseType(busiStock.getUseType());
                busiTaskYiku.setAttr4(busiStock.getUniqueNo());
                busiTaskYiku.setAttr1(busiStock.getStorageType());
                busiTaskYiku.setTaskNum(busiStock.getStockNum());
                busiTaskYiku.setCompleteNum(busiStock.getStockNum());

                String bc = WmsUtil.getBc(new Date());
                busiTaskYiku.setWorkClass(bc);
                busiTaskYiku.setReqUser(login.getWorkNo());
                busiTaskYiku.setReqTime(new Date());
                busiTaskYiku.setOperUser(login.getWorkNo());

                busiTaskYiku.setPriority(BUSI_DEFAULT_STATUS_0);
                busiTaskYiku.setProduceBatchNo(busiStock.getProduceBatchNo());
                busiTaskYiku.setImBatchNo(busiStock.getImBatchNo());

                busiTaskYiku.setLineItemNo(i + "");
                i+=10;
                busiTaskYiku.setStackNo(busiStock.getStackNo());
                if(CommonConstantLW.TASK_TYPE_XTZH.equals(type)){
                    busiTaskYiku.setTarStackNo(stackNo+"-XTZH");
                }else{
                    busiTaskYiku.setTarStackNo(stackNo);
                }

                busiTaskYiku.setMaterialCode(busiStock.getMaterialCode());
                busiTaskYiku.setMaterialName(busiStock.getMaterialName());
                busiTaskYiku.setWarehouseCode(busiStock.getWarehouseCode());
                busiTaskYiku.setTarType(bin.getGoodsStorTypeNo());
                busiTaskYiku.setTarStorage(binNo);
                busiTaskYiku.setSupplierCode(busiStock.getSupplierCode());
                busiTaskYiku.setSupplierName(busiStock.getSupplierName());
                busiTaskYiku.setOperTime(new Date());
                // 找到对应库存   添加负库存

                BusiStock newStock = new BusiStock();
                BeanUtils.copyProperties(busiStock,newStock);
                newStock.setId(null);
                newStock.setCreateBy(null);
                newStock.setCreateTime(null);
                newStock.setUpdateTime(null);
                newStock.setUpdateBy(null);

                BusiStock newStock1 = new BusiStock();
                BeanUtils.copyProperties(newStock,newStock1);

                newStock.setStockNum(busiStock.getStockNum().negate());
                newStock.setUseableNum(busiStock.getUseableNum().negate());
                stockService.save(newStock);

//                String stockNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_STOCK, CommonConstant.STOCK_UNIQUE_NO);
                newStock1.setStockNum(busiStock.getStockNum());
                newStock1.setStackNo(busiTaskYiku.getTarStackNo());
                newStock1.setUseableNum(busiStock.getStockNum());
                newStock1.setStorTypeNo(bin.getGoodsStorTypeNo());
                newStock1.setStorTypeName(storType.getStorTypeName());
                newStock1.setStorageCode(binNo);
                if (CommonConstantLW.TASK_TYPE_JSZFXZ.equals(type)
                        ||CommonConstantLW.TASK_TYPE_FXZZJS.equals(type)) {
                    newStock1.setUseType(useType);
                }
                newStock1.setWarehouseCode(bin.getWarehouseCode());
                if(StringUtil.isNotEmpty(newGoodsNo)){
                    newStock1.setMaterialCode(newGoodsNo);
                    newStock1.setMaterialName(goodsname);
                    newStock1.setStackNo(busiTaskYiku.getTarStackNo());
                }
                String stockNo = WmsStockUtil.getUniqueNo(newStock1);
                newStock1.setUniqueNo(stockNo);

                stockService.save(newStock1);
                stockService.updateStockTime(newStock1);

                // 查询一下当前托盘收货编号是否有任务有的话就更新仓位信息
                LambdaQueryWrapper<BusiTaskIm> qwTaskfl = new LambdaQueryWrapper<>();
                qwTaskfl.eq(BusiTaskIm::getAttr4,busiStock.getUniqueNo());
                qwTaskfl.and(q -> {
                    q.ne(BusiTaskIm::getTaskStatus,CommonConstant.TASK_STATUS_YWC)
                            .or()
                            .isNull(BusiTaskIm::getTaskStatus);
                });
                List<BusiTaskIm> flTaskIms = taskImService.list(qwTaskfl);
                for (BusiTaskIm fl : flTaskIms) {
                    fl.setSourceType(bin.getGoodsStorTypeNo());
                    fl.setSourceStorage(binNo);
                    fl.setStackNo(busiTaskYiku.getTarStackNo());
                    fl.setAttr4(stockNo);
                    taskImService.updateById(fl);
                }

                busiTaskYiku.setAttr3(stockNo);
                BusiTaskYikuHis yikuHis = new BusiTaskYikuHis();
                BeanUtils.copyProperties(busiTaskYiku,yikuHis);
                this.save(busiTaskYiku);
                //设置目标仓库
                yikuHis.setWarehouseCode(bin.getWarehouseCode());

                yikuHis.setUseType(newStock1.getUseType());
                if(StringUtil.isNotEmpty(newGoodsNo)){
                    yikuHis.setMaterialCode(newGoodsNo);
                    yikuHis.setMaterialName(goodsname);
                    yikuHis.setStackNo(busiTaskYiku.getTarStackNo());
                    // 开始生成箱标实体
                    BusiImBox box = new BusiImBox();
                    // 开始生成箱号  生成规则 0000~9999
                    box.setBoxNo( busiTaskYiku.getTarStackNo());
                    box.setBoxNum(busiTaskYiku.getTaskNum());
                    // 开始生成托盘号  生成规则 0000~9999
//                    box.setStackNo(getStrNum(CommonConstant.PREFIX_STACK_AA+dateTime,(i/stackNum)));
                    box.setMaterialCode(newGoodsNo);
                    box.setMaterialName(goodsname);
                    box.setUnit(goods.getBasicUnit());
                    box.setSupplierCode(busiTaskYiku.getSupplierCode());
                    box.setSupplierName(busiTaskYiku.getSupplierName());
                    box.setLinkNo(busiTaskYiku.getTaskNo());
                    box.setLinkType(type);
                    box.setLineLinkItemNo("10");
//                    box.setImInfoId(im.getId());
                    box.setProcharg(busiTaskYiku.getProduceBatchNo());
                    box.setCharg(busiTaskYiku.getImBatchNo());
//                    box.setBinv(imInfo.getBinv());
                     //bdt
//                    box.setInfoId(imInfo.getId());
//                    if (CommonConstant.BUSI_DEFAULT_STATUS_1.equals(im.getIsGenerate())) {
//                        box.setAttr2(CommonConstant.TASK_STATUS_YWC);
//                    }else{
//                        box.setAttr2(CommonConstant.TASK_STATUS_WWC);
//                    }
                    box.setAssboxno(stackNo);
                    box.setAttr3(busiTaskYiku.getUseType());
                    busiImBoxMapper.insert(box);
                }
                taskYikuHisService.save(yikuHis);
            }
        }else{
            for (BusiTaskYiku yiku : taskYikus) {

                BusiStockWv store = stockWvService.getByUnique(yiku.getAttr4()).get(0);

                yiku.setOperUser(login.getWorkNo());
                yiku.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
                yiku.setOperTime(new Date());
                yiku.setTarType(bin.getGoodsStorTypeNo());
                yiku.setTarStorage(binNo);
                yiku.setTarStackNo(stackNo);
                yiku.setLinkType(type);
                // 找到对应库存   添加负库存

                BusiStock newStock = new BusiStock();
                BeanUtils.copyProperties(store,newStock);
                newStock.setId(null);
                newStock.setCreateBy(null);
                newStock.setCreateTime(null);
                newStock.setUpdateTime(null);
                newStock.setUpdateBy(null);

                BusiStock newStock1 = new BusiStock();
                BeanUtils.copyProperties(newStock,newStock1);

                newStock.setStockNum(store.getStockNum().negate());
                newStock.setUseableNum(store.getUseableNum().negate());
                stockService.saveFkc(newStock.getUniqueNo(),store.getStockNum(),yiku.getTaskNo());

//                String stockNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_STOCK, CommonConstant.STOCK_UNIQUE_NO);
                newStock1.setStockNum(store.getStockNum());
                newStock1.setStackNo(yiku.getTarStackNo());
                newStock1.setUseableNum(store.getUseableNum());
                newStock1.setStorTypeNo(bin.getGoodsStorTypeNo());
                newStock1.setStorTypeName(storType.getStorTypeName());
                newStock1.setStorageCode(bin.getBinNo());
                newStock1.setWarehouseCode(bin.getWarehouseCode());
                if (CommonConstantLW.TASK_TYPE_JSZFXZ.equals(type)
                        ||CommonConstantLW.TASK_TYPE_FXZZJS.equals(type)) {
                    newStock1.setUseType(useType);
                }
                if(StringUtil.isNotEmpty(newGoodsNo)){
                    newStock1.setMaterialCode(newGoodsNo);
                    newStock1.setMaterialName(goodsname);
                    newStock1.setStackNo(yiku.getTarStackNo()+"-1");
                }
                String stockNo = WmsStockUtil.getUniqueNo(newStock1);
                newStock1.setUniqueNo(stockNo);

                stockService.save(newStock1);
                stockService.updateStockTime(newStock1);

                // 查询一下当前托盘收货编号是否有任务有的话就更新仓位信息
                LambdaQueryWrapper<BusiTaskIm> qwTaskfl = new LambdaQueryWrapper<>();
                qwTaskfl.eq(BusiTaskIm::getAttr4,store.getUniqueNo());
                qwTaskfl.eq(BusiTaskIm::getStackNo,store.getStackNo());
                qwTaskfl.and(q -> {
                    q.ne(BusiTaskIm::getTaskStatus,CommonConstant.TASK_STATUS_YWC)
                            .or()
                            .isNull(BusiTaskIm::getTaskStatus);
                });
                List<BusiTaskIm> flTaskIms = taskImService.list(qwTaskfl);
                for (BusiTaskIm fl : flTaskIms) {
                    fl.setSourceType(bin.getGoodsStorTypeNo());
                    fl.setSourceStorage(binNo);
                    fl.setStackNo(stackNo);
                    fl.setAttr4(stockNo);
                    taskImService.updateById(fl);
                }
                yiku.setAttr3(stockNo);
                BusiTaskYikuHis yikuHis = new BusiTaskYikuHis();
                BeanUtils.copyProperties(yiku,yikuHis);
                this.updateById(yiku);
                //设置目标仓库
                yikuHis.setWarehouseCode(bin.getWarehouseCode());
                yikuHis.setUseType(newStock1.getUseType());
                if(StringUtil.isNotEmpty(newGoodsNo)){
                    yikuHis.setMaterialCode(newGoodsNo);
                    yikuHis.setMaterialName(goodsname);
                    yikuHis.setStackNo(yikuHis.getTarStackNo()+"-1");
                }
                taskYikuHisService.save(yikuHis);
            }
        }
    }

    @Override
    public void cancelYiku(String linkNo, String stackNo, BigDecimal taskNum) {
        LambdaQueryWrapper<BusiTaskYiku> qwYiku = new LambdaQueryWrapper<>();
        qwYiku.eq(BusiTaskYiku::getStackNo,stackNo);
        qwYiku.le(BusiTaskYiku::getCompleteNum,0);
        qwYiku.eq(BusiTaskYiku::getAttr1,STOCK_STATUS_LP);
        qwYiku.eq(BusiTaskYiku::getTaskStatus,TASK_STATUS_WWC);
        List<BusiTaskYiku> list = this.list(qwYiku);
        if (list != null && !list.isEmpty()){
            BusiTaskYiku taskYiku = list.get(0);
            String remark = StringUtils.isNotBlank(taskYiku.getRemark()) ? taskYiku.getRemark():"";
            BigDecimal subtract = taskYiku.getTaskNum().subtract(taskNum);
            if (subtract.compareTo(BigDecimal.ZERO) == 0){
                taskYiku.setTaskNum(subtract);
                taskYiku.setTaskStatus(TASK_STATUS_YWC);
                taskYiku.setRemark(remark+" 生成发料任务取消移库:"+linkNo);
            }else{
                taskYiku.setTaskNum(subtract);
                taskYiku.setRemark(remark+" 生成发料任务取消移库:"+linkNo+" 数量:"+ taskNum);
            }
            this.updateById(taskYiku);
        }
    }

    @Override
    public void addZTyikuLw(List<BusiStockWv> list, String binNo, String type) {
        //移库，寄售转非限制，非限制转寄售，直投，直退，盛具9999换箱码
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if(login == null){
            login = new LoginUser();
            login.setUsername("admin");
            login.setWorkNo("admin");
        }
        BaseBin bintemp = binService.getByBinNoOrRfid(binNo);
        if (bintemp == null){
            log.info("整托移库:{} 仓位不存在:{}",list.get(0).getStackNo(),binNo);
            String content = "";
            String formatstr = "整托移库:%s 仓位不存在:%s";
            content = String.format(formatstr, list.get(0).getStackNo(),binNo,formatstr);
            try{
                sysBaseAPI.sendMessage("", login, login, "WMS后台操作失败！",
                        content, true);
            }catch(Exception e){
                e.printStackTrace();
            }
            return;
        }
        ConfStorType storType = wmsRedisUtil.queryStorType(bintemp.getGoodsStorTypeNo(), bintemp.getWarehouseCode());
        if (storType == null){
            log.info("整托移库:{} 存储类型不存在:{}",list.get(0).getStackNo(),bintemp.getGoodsStorTypeNo());
            String content = "";
            String formatstr = "整托移库:%s 存储类型不存在:%s";
            content = String.format(formatstr, list.get(0).getStackNo(),bintemp.getGoodsStorTypeNo(),formatstr);
            try{
                sysBaseAPI.sendMessage("", login, login, "WMS后台操作失败！",
                        content, true);
            }catch(Exception e){
                e.printStackTrace();
            }
            return;
        }
        ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, bintemp.getWarehouseCode()).one();
        String factory = "";
        String lgort = "";
        if (one != null) {
            factory = one.getFactory();
            lgort = one.getAddrNo();
        }
        List<BusiTaskYiku> saveYikus = new ArrayList<>();
        List<BusiStock> saveStocks = new ArrayList<>();
        List<BusiTaskYikuHis> saveYikuHiss = new ArrayList<>();
        String factory411k = dictService.queryDictTextByKey("wmsykbwart", "factory411k");
        String lgort411k = dictService.queryDictTextByKey("wmsykbwart", "lgort411k");
        int i = 10;
        for (BusiStockWv busiStock : list) {
            String useType = busiStock.getUseType();
            if (StringUtil.isNotEmpty(factory411k)
                    && factory411k.contains(factory)
                    && StringUtil.isNotEmpty(lgort411k)
                    && lgort411k.contains(lgort)
                    && StringUtil.isNotEmpty(busiStock.getUseType()) &&
                    (busiStock.getUseType().contains("K") || busiStock.getUseType().contains("k")
                            && CommonConstantLW.TASK_TYPE_YIKU.equals(type))
            ) {
                useType = "";
            }
            String stackNo = busiStock.getStackNo();
            String GoodsStorTypeNo = "";
            String StorTypeName = "";
            String binNOnew = "";
            String warehouseCode = "";
            String tarStackNo = "";

            tarStackNo = stackNo;
            binNOnew = bintemp.getBinNo();
            warehouseCode = bintemp.getWarehouseCode();
            GoodsStorTypeNo = storType.getStorTypeNo();
            StorTypeName = storType.getStorTypeName();

            String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU,"yiku");
            BusiTaskYiku busiTaskYiku = new BusiTaskYiku();
            busiTaskYiku.setTaskNo(no);
            busiTaskYiku.setTaskType(CommonConstant.TASK_TYPE_ZTYIKU);
            busiTaskYiku.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
            busiTaskYiku.setSourceType(busiStock.getStorTypeNo());
            busiTaskYiku.setSourceStorage(busiStock.getStorageCode());
            busiTaskYiku.setLinkType(type);
            busiTaskYiku.setUseType(busiStock.getUseType());
            busiTaskYiku.setTaskUnit(busiStock.getUnit());
            busiTaskYiku.setAttr4(busiStock.getUniqueNo());
            busiTaskYiku.setAttr1(busiStock.getStorageType());
            busiTaskYiku.setTaskNum(busiStock.getStockNum());
            busiTaskYiku.setCompleteNum(busiStock.getStockNum());

            String bc = WmsUtil.getBc(new Date());
            busiTaskYiku.setWorkClass(bc);
            busiTaskYiku.setReqUser(login.getWorkNo());
            busiTaskYiku.setReqTime(new Date());
            busiTaskYiku.setOperUser(login.getWorkNo());

            busiTaskYiku.setPriority(BUSI_DEFAULT_STATUS_0);
            busiTaskYiku.setProduceBatchNo(busiStock.getProduceBatchNo());
            busiTaskYiku.setImBatchNo(busiStock.getImBatchNo());

            busiTaskYiku.setLineItemNo(i + "");
            i+=10;
            busiTaskYiku.setStackNo(busiStock.getStackNo());
            busiTaskYiku.setTarStackNo(tarStackNo);

            busiTaskYiku.setMaterialCode(busiStock.getMaterialCode());
            busiTaskYiku.setMaterialName(busiStock.getMaterialName());
            busiTaskYiku.setWarehouseCode(busiStock.getWarehouseCode());
            busiTaskYiku.setTarWhNo(warehouseCode);
            busiTaskYiku.setTarType(GoodsStorTypeNo);
            busiTaskYiku.setTarStorage(binNOnew);
            busiTaskYiku.setSupplierCode(busiStock.getSupplierCode());
            busiTaskYiku.setSupplierName(busiStock.getSupplierName());
            busiTaskYiku.setOperTime(new Date());
            // 找到对应库存   添加负库存

            BusiStock newStock = new BusiStock();
            BeanUtils.copyProperties(busiStock,newStock);
            newStock.setId(null);
            newStock.setCreateBy(null);
            newStock.setCreateTime(null);
            newStock.setUpdateTime(null);
            newStock.setUpdateBy(null);

            BusiStock newStock1 = new BusiStock();
            BeanUtils.copyProperties(newStock,newStock1);

            newStock.setStockNum(busiStock.getStockNum().negate());
            newStock.setUseableNum(busiStock.getUseableNum().negate());

            newStock1.setStockNum(busiStock.getStockNum());
            newStock1.setStackNo(busiTaskYiku.getTarStackNo());
            newStock1.setUseableNum(busiStock.getStockNum());
            newStock1.setStorTypeNo(GoodsStorTypeNo);
            newStock1.setStorTypeName(StorTypeName);
            newStock1.setStorageCode(binNOnew);
            if (CommonConstantLW.TASK_TYPE_JSZFXZ.equals(type)
                    ||CommonConstantLW.TASK_TYPE_FXZZJS.equals(type)
                    ||CommonConstantLW.TASK_TYPE_YIKU.equals(type)) {
                newStock1.setUseType(useType);
            }
            newStock1.setWarehouseCode(warehouseCode);
            String stockNo = WmsStockUtil.getUniqueNo(newStock1);
            newStock1.setUniqueNo(stockNo);

            busiTaskYiku.setAttr3(stockNo);
            BusiTaskYikuHis yikuHis = new BusiTaskYikuHis();
            BeanUtils.copyProperties(busiTaskYiku,yikuHis);
            saveYikus.add(busiTaskYiku);
            saveStocks.add(newStock);
            saveStocks.add(newStock1);

            //设置目标仓库
            yikuHis.setWarehouseCode(warehouseCode);
            yikuHis.setAttr1(busiStock.getWarehouseCode());//原始仓库
            saveYikuHiss.add(yikuHis);
        }
        this.saveBatch(saveYikus);
        taskYikuHisService.saveBatch(saveYikuHiss);
        stockService.saveBatch(saveStocks);
    }
}
