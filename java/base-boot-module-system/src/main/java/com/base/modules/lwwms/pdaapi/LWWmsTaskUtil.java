package com.base.modules.lwwms.pdaapi;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantLW;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.common.util.lwutil.ReqSrmHeadBO;
import com.base.common.util.lwutil.ReqSrmZhiJianBO;
import com.base.common.util.lwutil.ReqSrmZhiJianListBO;
import com.base.common.util.lwutil.constant.ReqTypeConstant;
import com.base.modules.SXMD.controller.pdaPost;
import com.base.modules.lwwms.pda.service.IBusiLwPda01Service;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import com.base.modules.system.service.ISysDictItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysLogService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfStorTypeService;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static com.base.common.constant.CommonConstant.TASK_TYPE_JIPEI;
import static com.base.common.constant.CommonConstant.TASK_TYPE_SHANGJIA;

@Slf4j
@Component
public class LWWmsTaskUtil {
    
    private final ExecutorService executor = Executors.newFixedThreadPool(100);

    private final IBusiCheckLogService busiCheckLogService;
    private final ISysLogService logService;
    private final WmsGenerateCodeUtil generateCodeUtil;
    private final IBusiImService busiImService;
    private final IBusiImInfoService busiImInfoService;
    private final WmsRedisUtil wmsRedisUtil;
    private final IBusiLwPda01Service busiLwPda01Service;
    private final IBusiStockFreezeService busiStockFreezeService;
    private final IBusiTaskImService busiTaskImService;
    private final IBusiTaskImHisService busiTaskImHisService;
    private final IBusiImBoxService busiImBoxService;
    private final IBusiStockWvService busiStockWvService;
    private final pdaPost pdaPost;
    private final IBusiStockService busiStockService;
    private final IBaseBinService baseBinService;
    private final IConfStorTypeService confStorTypeService;
    private final IBusiStockFreezeService stockFreezeService;
    private final ILwPushItemService lwPushItemService;
    private final ISysDictService sysDictService;
    private final ISysDictItemService sysDictItemService;
    private final WmsGenerateTaskUtil wmsGenerateTaskUtil;
    private final WmsCheckUtil wmsCheckUtil;
    private final IBusiTaskYikuHisService busiTaskYikuHisService;
    private final IBusiTaskYikuService busiTaskYikuService;
    private final WmsGoodsUtil wmsGoodsUtil;
    private final LwWmsPdaUtil lwWmsPdaUtil;
    private final IConfWhPickService confWhPickService;
    private final IBusiOmService busiOmService;
    private final ISysBaseAPI sysBaseAPI;
    private final IBaseSupplyService supplyService;
    private final ISysDictService dictService;
    private final IBusiWorkService busiWorkService;
    private final WmsBusiboxUtil wmsBusiboxUtil;
    private final RedisUtil redisUtil;
    private final IBusiWorkInfoService workInfoService;
    private final RedissonClient redissonClient;
    private final IBusiWorkLogInfoService iBusiWorkLogInfoService;

    public LWWmsTaskUtil(IBusiCheckLogService busiCheckLogService, ISysLogService logService, WmsGenerateCodeUtil generateCodeUtil, IBusiImService busiImService, IBusiImInfoService busiImInfoService, WmsRedisUtil wmsRedisUtil, IBusiLwPda01Service busiLwPda01Service, IBusiStockFreezeService busiStockFreezeService, IBusiTaskImService busiTaskImService, IBusiTaskImHisService busiTaskImHisService, IBusiImBoxService busiImBoxService, IBusiStockWvService busiStockWvService, pdaPost pdaPost, IBusiStockService busiStockService, IBaseBinService baseBinService, IConfStorTypeService confStorTypeService, IBusiStockFreezeService stockFreezeService, ILwPushItemService lwPushItemService, ISysDictService sysDictService, ISysDictItemService sysDictItemService, WmsGenerateTaskUtil wmsGenerateTaskUtil, WmsCheckUtil wmsCheckUtil, IBusiTaskYikuHisService busiTaskYikuHisService, IBusiTaskYikuService busiTaskYikuService, WmsGoodsUtil wmsGoodsUtil, LwWmsPdaUtil lwWmsPdaUtil, IConfWhPickService confWhPickService, IBusiOmService busiOmService, ISysBaseAPI sysBaseAPI, IBaseSupplyService supplyService, ISysDictService dictService, IBusiWorkService busiWorkService, WmsBusiboxUtil wmsBusiboxUtil, RedisUtil redisUtil, IBusiWorkInfoService workInfoService, RedissonClient redissonClient, IBusiWorkLogInfoService iBusiWorkLogInfoService) {
        this.busiCheckLogService = busiCheckLogService;
        this.logService = logService;
        this.generateCodeUtil = generateCodeUtil;
        this.busiImService = busiImService;
        this.busiImInfoService = busiImInfoService;
        this.wmsRedisUtil = wmsRedisUtil;
        this.busiLwPda01Service = busiLwPda01Service;
        this.busiStockFreezeService = busiStockFreezeService;
        this.busiTaskImService = busiTaskImService;
        this.busiTaskImHisService = busiTaskImHisService;
        this.busiImBoxService = busiImBoxService;
        this.busiStockWvService = busiStockWvService;
        this.pdaPost = pdaPost;
        this.busiStockService = busiStockService;
        this.baseBinService = baseBinService;
        this.confStorTypeService = confStorTypeService;
        this.stockFreezeService = stockFreezeService;
        this.lwPushItemService = lwPushItemService;
        this.sysDictService = sysDictService;
        this.sysDictItemService = sysDictItemService;
        this.wmsGenerateTaskUtil = wmsGenerateTaskUtil;
        this.wmsCheckUtil = wmsCheckUtil;
        this.busiTaskYikuHisService = busiTaskYikuHisService;
        this.busiTaskYikuService = busiTaskYikuService;
        this.wmsGoodsUtil = wmsGoodsUtil;
        this.lwWmsPdaUtil = lwWmsPdaUtil;
        this.confWhPickService = confWhPickService;
        this.busiOmService = busiOmService;
        this.sysBaseAPI = sysBaseAPI;
        this.supplyService = supplyService;
        this.dictService = dictService;
        this.busiWorkService = busiWorkService;
        this.wmsBusiboxUtil = wmsBusiboxUtil;
        this.redisUtil = redisUtil;
        this.workInfoService = workInfoService;
        this.redissonClient = redissonClient;
        this.iBusiWorkLogInfoService = iBusiWorkLogInfoService;
    }

    /**
     * 综合功能处理
     */
    public String zonghegongneng(ApiEntity apiEntity) {
        String listType = apiEntity.getListType(); // 功能类型
        String query01 = apiEntity.getQuery01(); // 功能类型
        String query02 = apiEntity.getQuery02(); // 总数量
        String query04 = apiEntity.getQuery04(); // 规格
        String query05 = apiEntity.getQuery05(); // 目标仓位
        String query06 = apiEntity.getQuery06(); // 特殊库存或新物料号
        String query27 = apiEntity.getQuery27(); // 箱码
        String query30 = apiEntity.getQuery30(); // 操作
        String isPrint = "";
        if (StringUtils.isNotBlank(query06)) {
            query06 = query06.trim();
        }
        String[] split = query27.split(",");
        List<String> list1 = new ArrayList<>();
        for (String s : split) {
            if (StringUtils.isNotBlank(s)) {
                list1.add(s);
            }
        }
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getStackNo, list1);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
        
        if (CommonConstant.TASK_TYPE_CHAIBAO.equals(listType) || CommonConstant.TASK_TYPE_ZMCHAIBAO.equals(listType)) {
            String stackNo = apiEntity.getUserNO() + "-LS-" + generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM_BOX, "10");
            busiStockService.stockYD(list, null, stackNo, "");
            List<BusiImBox> boxList = busiImBoxService.generateBoxBiao2(list, query04, "", query27);
            List<String> stackNos = boxList.stream().map(BusiImBox::getBoxNo).collect(java.util.stream.Collectors.toList());
            isPrint = String.join(",", stackNos);
            List<BusiTaskYiku> yikus = busiTaskYikuService.generateTaskYikuByUniqueNo(boxList, listType, stackNo, query05);
            for (BusiTaskYiku busiTaskYiku : yikus) {
                busiStockService.yikuUpdateStock(busiTaskYiku.getId(), "");
                busiStockService.fulfilYiku(busiTaskYiku.getId(), "");
            }
        } else if (CommonConstantLW.TASK_TYPE_YIKU.equals(listType)
                || CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI.equals(listType) ||
                CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU.equals(listType)) {
            long start = System.currentTimeMillis();
            busiTaskYikuService.addZTyikuLw(list, query05, listType);
            long end = System.currentTimeMillis();
            log.info("完成移库操作耗时:{}", end - start);
        } else if (CommonConstantLW.TASK_TYPE_JSZFXZ.equals(listType)
                || CommonConstantLW.TASK_TYPE_FXZZJS.equals(listType)) {
            for (BusiStockWv stockWv : list) {
                busiTaskYikuService.addZTyiku(stockWv.getStackNo(), query05, listType, query06);
            }
        } else if (CommonConstantLW.TASK_TYPE_XTZH.equals(listType)) {
            String[] strings = query27.split(",");
            List<String> stackNos = new ArrayList<>();
            for (String string : strings) {
                String newstack = string + "-XTZH";
                stackNos.add(newstack);
            }
            for (BusiStockWv stockWv : list) {
                busiTaskYikuService.addZTyiku(stockWv.getStackNo(), query05, listType, null, query06);
            }
            isPrint = String.join(",", stackNos);
        }
        return isPrint;
    }

    /**
     * 工单直退处理
     */
    public String zonghegongneng1(ApiEntity apiEntity) {
        String listType = apiEntity.getListType(); // 功能类型
        String query01 = apiEntity.getQuery01(); // 功能类型
        String query02 = apiEntity.getQuery02(); // 总数量
        String query04 = apiEntity.getQuery04(); // 规格
        String query05 = apiEntity.getQuery05(); // 目标仓位
        String query06 = apiEntity.getQuery06(); // 数量
        String query27 = apiEntity.getQuery27(); // 箱码
        String query30 = apiEntity.getQuery30(); // 操作
        String query28 = apiEntity.getQuery28(); // 唯一码

        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, query27);
        qwStockWv.eq(BusiStockWv::getUniqueNo, query28);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.isNotNull(BusiStockWv::getStackNo);
        BusiStockWv stockWv = busiStockWvService.getOne(qwStockWv);
        if (stockWv == null) {
            return null;
        }

        String factory411k = dictService.queryDictTextByKey("wmsykbwart", "factory411k");
        String lgort411k = dictService.queryDictTextByKey("wmsykbwart", "lgort411k");
        String factory = "test";
        String lgort = "test";
        String warehouseCode = "test";
        BaseBin bin = baseBinService.getByBinNoOrRfid(query05);
        if (bin != null) {
            warehouseCode = bin.getWarehouseCode();
        }
        ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, warehouseCode).one();
        if (one != null) {
            factory = one.getFactory();
            lgort = one.getAddrNo();
        }
        String usetype = stockWv.getUseType();

        if (StringUtil.isNotEmpty(factory411k)
                && factory411k.contains(factory)
                && StringUtil.isNotEmpty(lgort411k)
                && lgort411k.contains(lgort)
                && StringUtil.isNotEmpty(stockWv.getUseType()) &&
                (stockWv.getUseType().contains("K") || stockWv.getUseType().contains("k")
                        && CommonConstantLW.TASK_TYPE_YIKU.equals(listType))
        ) {
            usetype = "";
        }
        String linkno = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU, "yiku");
        String s = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM_BOX, "yiku");
        String newBoxNo = WmsUtil.getStrNum(s, 0, stockWv.getStackNo());
        BusiImBox tuiliaobox = new BusiImBox();
        tuiliaobox.setProcode(null);
        tuiliaobox.setLinkNo(linkno);
        tuiliaobox.setAssboxno(stockWv.getStackNo());
        tuiliaobox.setBoxNum(new BigDecimal(query06));
        tuiliaobox.setMaterialCode(stockWv.getMaterialCode());
        tuiliaobox.setMaterialName(stockWv.getMaterialName());
        tuiliaobox.setProcharg(stockWv.getImBatchNo());
        tuiliaobox.setCharg(stockWv.getProduceBatchNo());
        tuiliaobox.setUnit(stockWv.getUnit());
        tuiliaobox.setType(CommonConstantLW.TASK_TYPE_GDZT);
        tuiliaobox.setFactory(factory);
        tuiliaobox.setLgort(lgort);
        tuiliaobox.setRsnum(null);
        tuiliaobox.setRspos(null);
        tuiliaobox.setDrbs(generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM_BOX, CommonConstantLW.TASK_TYPE_GDZT));
        tuiliaobox.setSupplierCode(stockWv.getSupplierCode());
        tuiliaobox.setSupplierName(stockWv.getSupplierName());
        tuiliaobox.setPdNum(new BigDecimal(query06));
        tuiliaobox.setBinNo(query05);
        tuiliaobox.setBoxNo(newBoxNo);
        List<BusiImBox> list = new ArrayList<>();
        list.add(tuiliaobox);

        Result<?> result = wmsBusiboxUtil.importBox(list, "", "");
        if (200 != result.getCode()) {
            throw new JeecgBootException(result.getMessage());
        }

        busiTaskYikuService.addZTyiku2(stockWv.getStackNo(), query05, listType, usetype, query06, query28, newBoxNo, linkno);
        return newBoxNo;
    }

    /**
     * 检验完成处理
     */
    public void qmsave(ApiEntity apiEntity) {
        String query30 = apiEntity.getQuery30();
        String code = generateCodeUtil.generateCode(CommonConstantLW.TABLE_NAME_BUSI_CHECK_LOG, "10");
        BusiCheckLog busiCheckLog = new BusiCheckLog();
        busiCheckLog.setCheckNo(code);
        busiCheckLog.setMaterialCode(apiEntity.getQuery04());
        busiCheckLog.setMaterialName(apiEntity.getQuery05());
        busiCheckLog.setCheckResult(apiEntity.getQuery09());
        busiCheckLog.setCheckNum(new BigDecimal(apiEntity.getQuery07()));
        busiCheckLog.setNgNum(new BigDecimal(apiEntity.getQuery08()));
        busiCheckLog.setAllNum(new BigDecimal(apiEntity.getQuery07()));
        busiCheckLog.setBackNum(new BigDecimal("0"));
        busiCheckLog.setConfirmUser(apiEntity.getUserNO());
        busiCheckLog.setConfirmTime(new Date());
        busiCheckLog.setStatus(query30);
        busiCheckLog.setRemark(apiEntity.getQuery10());
        busiCheckLog.setProduceBatchNo("");
        busiCheckLog.setImBatchNo("");
        busiCheckLog.setPriority("");
        busiCheckLog.setLinkNo(apiEntity.getQuery01());
        busiCheckLog.setLinkLineItemNo(apiEntity.getQuery26());
        busiCheckLog.setSupplierCode(apiEntity.getQuery02());
        busiCheckLog.setSupplierName(apiEntity.getQuery03());
        busiCheckLog.setCheckCode("");
        busiCheckLog.setCheckItem(apiEntity.getQuery09());
        String linkNo = busiCheckLog.getLinkNo();
        String lineItemNo = busiCheckLog.getLinkLineItemNo();
        BusiIm im = busiImService.getByImNo(linkNo);
        BusiImInfo imInfo = busiImInfoService.getByImNoLineItemNo(linkNo, lineItemNo);
        busiCheckLog.setProduceBatchNo(imInfo.getProductionTime());
        busiCheckLog.setImBatchNo(imInfo.getBatchNo());
        busiCheckLog.setLinkType(im.getOrderType());
        busiCheckLog.setCheckType(imInfo.getMianjianType());

        ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(im.getWarehouseCode());
        if (CommonConstantLW.BUSI_STATUS_1.equals(whControl.getIsDsf())) {
            if (CommonConstantLW.TASK_JIANYAN_SHOUHUO.equals(query30)) {
                busiCheckLog.setImNum(new BigDecimal(apiEntity.getQuery07()));
                busiImService.generateImDsf(im, imInfo);
                busiImService.updateStatus(im, imInfo, CommonConstantLW.TASK_STATUS_YWC);
            } else {
                busiCheckLog.setImNum(new BigDecimal(0));
                busiImService.updateStatus(im, imInfo, CommonConstantLW.TASK_JIANYAN_JUSHOU);
            }
        } else {
            List<BusiImBox> boxList = busiImBoxService.listByLinkNoAndLinkLineItemNo(linkNo, lineItemNo);
            List<String> stackNoList = boxList.stream().map(BusiImBox::getBoxNo).collect(java.util.stream.Collectors.toList());
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            qwStockWv.in(BusiStockWv::getStackNo, stackNoList);
            List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
            if (CommonConstantLW.TASK_JIANYAN_SHOUHUO.equals(query30)) {
                busiCheckLog.setImNum(new BigDecimal(apiEntity.getQuery07()));
                busiStockService.changeStorageType(list, CommonConstantLW.BUSI_STOCK_TYPE_LP);
            } else {
                busiCheckLog.setImNum(new BigDecimal(0));
                busiStockService.changeStorageType(list, null);
                busiImService.updateStatus(im, imInfo, CommonConstantLW.TASK_JIANYAN_JUSHOU);
            }
        }

        busiCheckLogService.save(busiCheckLog);
        if (wmsCheckUtil.getProdLw()) {
            executor.execute(() -> {
                List<ReqSrmZhiJianBO> list2 = new ArrayList<>();
                ReqSrmZhiJianBO bo = new ReqSrmZhiJianBO();
                ReqSrmZhiJianListBO reqSrmZhiJianListBO = new ReqSrmZhiJianListBO();
                bo.setSupplierCode(busiCheckLog.getSupplierCode());
                bo.setSupplierName(busiCheckLog.getSupplierName());
                ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, im.getWarehouseCode()).one();
                if (one != null) {
                    bo.setFactory(one.getFactory());
                    bo.setStorageLocation(one.getAddrNo());
                }
                bo.setCheckNumber(busiCheckLog.getCheckNo());
                bo.setResponsible(busiCheckLog.getCreateBy());
                bo.setCheckStartDate(DateUtils.formatDate(busiCheckLog.getCreateTime(), "yyyy-MM-dd HH:mm"));
                bo.setCheckEndDate(DateUtils.formatDate(busiCheckLog.getCreateTime(), "yyyy-MM-dd HH:mm"));

                reqSrmZhiJianListBO.setCheckType(busiCheckLog.getCheckType());
                reqSrmZhiJianListBO.setBadReasons(busiCheckLog.getCheckResult());
                try {
                    reqSrmZhiJianListBO.setSourceNumber(im.getImNo());
                    reqSrmZhiJianListBO.setSourceItemNumber(imInfo.getLineItemNo());
                    reqSrmZhiJianListBO.setOrderNumber(imInfo.getAttr3());
                    reqSrmZhiJianListBO.setOrderItemNumber(imInfo.getAttr4());
                    reqSrmZhiJianListBO.setMaterialNumber(imInfo.getMaterialCode());
                    reqSrmZhiJianListBO.setMaterialName(imInfo.getMaterialName());
                    reqSrmZhiJianListBO.setTestResult(query30);
                    reqSrmZhiJianListBO.setCheckQuantity(apiEntity.getQuery07());
                    reqSrmZhiJianListBO.setNumberDefectiveProducts(apiEntity.getQuery08());
                } catch (Exception e) {
                    e.printStackTrace();
                }

                list2.add(bo);
                List<ReqSrmZhiJianListBO> itemList = new ArrayList<>();
                itemList.add(reqSrmZhiJianListBO);
                bo.setItemList(itemList);
                list2.add(bo);
                String s2 = lwPushItemService.callSrmArrivalZhiJian(list2);
            });
        }
    }

    /**
     * 到货审核完成处理
     */
    public void imAct(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01();
        String query30 = apiEntity.getQuery30();
        BusiIm im = busiImService.getByImNo(query01);
        if (CommonConstantLW.TASK_JIANYAN_QRSH.equals(query30)) {
            busiImService.genall(im.getImNo());
            im.setActTime(new Date());
            busiImService.updateById(im);
            LambdaUpdateWrapper<BusiTaskIm> upTask = new LambdaUpdateWrapper<>();
            upTask.eq(BusiTaskIm::getLinkNo, query01);
            upTask.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC);
            upTask.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_NARU);
            upTask.set(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_YRC);
            busiTaskImService.update(upTask);
        }

        if (wmsCheckUtil.getProdLw()) {
            executor.execute(() -> {
                List<ReqSrmHeadBO> list = new ArrayList<>();
                ReqSrmHeadBO bo = new ReqSrmHeadBO();
                bo.setDeliveryNumber(im.getImNo());
                bo.setArriveDate(DateUtils.getDate("yyyy-MM-dd"));
                list.add(bo);
                String s = lwPushItemService.callSrmArrival(list);
            });
        }
    }

    /**
     * 收货处理
     */
    public void im(ApiEntity apiEntity) throws Exception {
        String query01 = apiEntity.getQuery01(); // 单号
        String query06 = apiEntity.getQuery06(); // 箱号
        String query07 = apiEntity.getQuery07(); // 数量
        String query08 = apiEntity.getQuery08(); // 行项目
        String query11 = apiEntity.getQuery11(); // 规格
        String query12 = apiEntity.getQuery12(); // 规格
        String query30 = apiEntity.getQuery30();

        if (CommonConstantLW.TASK_JIANYAN_QR.equals(query30)) {
            if (new BigDecimal(query07).doubleValue() > 0) {
                com.base.modules.wms.busi.pdaapi.entity.ApiEntity apiEntity1 = new com.base.modules.wms.busi.pdaapi.entity.ApiEntity();

                BusiImInfo busiImInfo = busiImInfoService.getByImNoLineItemNo(query01, query08);
                if (busiImInfo.getBoxNum() == null || busiImInfo.getBoxNum().compareTo(BigDecimal.ZERO) == 0) {
                    busiImInfo.setBoxNum(new BigDecimal(query11));
                    busiImInfoService.updateById(busiImInfo);
                }

                apiEntity1.setListType(CommonConstantLW.TASK_TYPE_NARU);
                apiEntity1.setUserNO(apiEntity.getUserNO());
                apiEntity1.setQuery06(apiEntity.getUserNO()); // 用户
                apiEntity1.setQuery01(apiEntity.getQuery09()); // 任务单号
                apiEntity1.setQuery03(query07); // 收货数量
                apiEntity1.setQuery04(apiEntity.getQuery06()); // 托盘码
                if (StringUtils.isNotBlank(apiEntity.getQuery10())) {
                    apiEntity1.setQuery05(apiEntity.getQuery10()); // 生产日期
                } else {
                    apiEntity1.setQuery05(DateUtils.date2Str(new Date(), DateUtils.date_sdf.get())); // 生产日期
                }
                lwWmsPdaUtil.updaeTaskType01(apiEntity1);
                BusiImBox box = busiImBoxService.queryByBoxNo(query06);
                if (box != null) {
                    box.setAttr2(CommonConstantLW.TASK_STATUS_YWC_EN);
                    busiImBoxService.updateById(box);
                }
            }
        }
    }

    /**
     * 上架处理
     */
    public void shangjia(ApiEntity apiEntity) throws Exception {
        String query03 = apiEntity.getQuery03(); // 目标仓位
        String query27 = apiEntity.getQuery27(); // 箱号
        String query30 = apiEntity.getQuery30();
        if (CommonConstantLW.TASK_JIANYAN_QR.equals(query30)) {
            String[] split = query27.split(",");
            for (String s : split) {
                String key = "wms:shangjia:" + s;
                RLock lock = redissonClient.getLock(key);
                try {
                    boolean b = lock.tryLock(0, 60, TimeUnit.SECONDS);
                    if (b) {
                        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                        qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA);
                        qwTaskIm.eq(BusiTaskIm::getStackNo, s);
                        qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC);
                        BusiTaskIm taskIm = busiTaskImService.getOne(qwTaskIm, false);
                        if (taskIm == null) {
                            continue;
                        }
                        com.base.modules.wms.busi.pdaapi.entity.ApiEntity apiEntity1 = new com.base.modules.wms.busi.pdaapi.entity.ApiEntity();
                        apiEntity1.setListType(CommonConstantLW.TASK_TYPE_SHANGJIA);
                        apiEntity1.setUserNO(apiEntity.getUserNO());
                        apiEntity1.setQuery01(taskIm.getLinkNo()); // 收货单号
                        apiEntity1.setQuery02(query03); // 目标仓位
                        apiEntity1.setQuery03(taskIm.getTaskNo()); // 任务单号
                        apiEntity1.setQuery04(CommonConstantLW.BUSI_STATUS_1); // 是否覆盖
                        apiEntity1.setQuery06(s); // 箱码
                        apiEntity1.setQuery07(apiEntity.getQuery07()); // 仓库
                        if (StringUtil.isNotEmpty(s)) {
                            lwWmsPdaUtil.updaeTaskType01(apiEntity1);
                            String autofaliao = dictService.queryDictTextByKey("worker_order_rule", "autofaliao");
                            if (wmsCheckUtil.getProdLw() && "true".equals(autofaliao)) {
                                org.apache.shiro.subject.Subject subject = SecurityUtils.getSubject();
                                LoginUser login = (LoginUser) subject.getPrincipal();
                                executor.execute(() -> {
                                    try {
                                        org.apache.shiro.util.ThreadContext.bind(subject);
                                        LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
                                        String username = loginUser.getUsername();

                                        log.info("执行产成品上架后原材料扣料下架{}：{}", username, s);
                                        String autoxiajia = dictService.queryDictTextByKey("worker_order_rule", "autoxiajia");
                                        String[] split1 = s.split(",");
                                        for (String s1 : split1) {
                                            LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
                                            wrapper.like(BusiOm::getRemark, s1);
                                            List<BusiOm> omList = busiOmService.list(wrapper);
                                            if (CollectionUtil.isNotEmpty(omList)) {
                                                for (BusiOm om : omList) {
                                                    wmsGenerateTaskUtil.generateFaliaobyOm(om.getOmNo());
                                                    if ("true".equals(autoxiajia)) {
                                                        busiTaskImService.BatchOpTaskType(om.getOmNo(), username, CommonConstantLW.TASK_TYPE_FALIAO);
                                                    }
                                                }
                                            }
                                        }
                                    } catch (Exception e) {
                                        log.info("执行产成品上架后原材料扣料下架方法错误", e);
                                    }
                                });
                            }
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    if (lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            }
        }
    }

    /**
     * 集配处理
     */
    public void jipei(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01(); // 数量
        String query02 = apiEntity.getQuery02(); // 推荐仓位
        String query03 = apiEntity.getQuery03(); // 目标仓位
        String query26 = apiEntity.getQuery26(); // 类型
        String query27 = apiEntity.getQuery27(); // 箱号
        String query28 = apiEntity.getQuery28(); // 车号
        String query25 = apiEntity.getQuery25(); // 车辆拍照
        String query30 = apiEntity.getQuery30();

        if (CommonConstantLW.TASK_JIANYAN_QR.equals(query30)) {
            BaseBin bin = baseBinService.getByBinNoOrRfid(query03);
            List<String> stackNos = Arrays.asList(query27.split(","));
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            if (StringUtil.isNotEmpty(query26)) {
                qwTaskIm.eq(BusiTaskIm::getAttr2, query26);
            }

            qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
            qwTaskIm.in(BusiTaskIm::getStackNo, stackNos);
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC);
            List<BusiTaskIm> taskIms = busiTaskImService.list(qwTaskIm);
            for (BusiTaskIm taskIm : taskIms) {
                taskIm.setOperUser(apiEntity.getUserNO());
                taskIm.setOperTime(new Date());
                taskIm.setTarType(bin.getGoodsStorTypeNo());
                taskIm.setTarStorage(bin.getBinNo());
                taskIm.setCompleteNum(taskIm.getTaskNum());
                taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);
                if (StringUtil.isNotEmpty(query28)) {
                    taskIm.setAttr3(query28);
                }
                if (StringUtil.isNotEmpty(query25)) {
                    taskIm.setFileId(query25);
                }
                busiTaskImService.updateById(taskIm);
                busiTaskImHisService.saveTaskImHis(taskIm);
                String stackNo = taskIm.getStackNo();
                String supCode = "";
                String supName = "";
                if (ReqTypeConstant.REQ_TYPE_HQZY.equals(taskIm.getLinkType())) {
                    LambdaQueryWrapper<BusiOm> qw2 = new LambdaQueryWrapper<>();
                    qw2.eq(BusiOm::getOmNo, taskIm.getLinkNo());
                    BusiOm busiOm = busiOmService.getOne(qw2, false);
                    if (busiOm != null) {
                        supCode = busiOm.getNeedDept();
                        if (StringUtil.isNotEmpty(supCode)) {
                            LambdaQueryWrapper<BaseSupply> qwSup = new LambdaQueryWrapper<>();
                            qwSup.eq(BaseSupply::getSupplyNo, supCode);
                            BaseSupply supply = supplyService.getOne(qwSup, false);
                            if (supply != null) {
                                supName = supply.getSupplyZhName();
                            }
                        }
                    }
                }
                busiStockService.lwStockYD(stackNo, taskIm.getLinkNo(), bin.getBinNo(), taskIm.getLinkType(), supCode, supName, apiEntity.getQuery04());
            }
        }
    }

    /**
     * 松下集配处理
     */
    public void SXjipei(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01(); // 数量
        String query02 = apiEntity.getQuery02(); // 推荐仓位
        String query03 = apiEntity.getQuery03(); // 目标仓位
        String query26 = apiEntity.getQuery26(); // 类型
        String query27 = apiEntity.getQuery27(); // 箱号
        String query28 = apiEntity.getQuery28(); // 车号
        String query29 = apiEntity.getQuery29(); // 退货类型
        String query25 = apiEntity.getQuery25(); // 车辆拍照
        String query15 = apiEntity.getQuery15();  //仓库
        String query30 = apiEntity.getQuery30();

        if (CommonConstantLW.TASK_JIANYAN_QR.equals(query30)) {
            BaseBin bin = baseBinService.getByBinNoOrRfid(query03, query15);
            List<String> stackNos = Arrays.asList(query27.split(","));
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            if (StringUtil.isNotEmpty(query26)) {
                qwTaskIm.eq(BusiTaskIm::getAttr2, query26);
            }

            qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
            qwTaskIm.in(BusiTaskIm::getStackNo, stackNos);
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC);
            synchronized (this) {
                List<BusiTaskIm> taskIms = busiTaskImService.list(qwTaskIm);

                if (StringUtil.isNotEmpty(query29)) {
                    LambdaQueryWrapper<BusiTaskIm> qwTaskIm2 = new LambdaQueryWrapper<>();
                    qwTaskIm2.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);
                    qwTaskIm2.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_YWC);
                    qwTaskIm2.in(BusiTaskIm::getStackNo, stackNos);
                    List<BusiTaskIm> taskIms2 = busiTaskImService.list(qwTaskIm2);
                    if (CollectionUtil.isNotEmpty(taskIms2)) {
                        for (BusiTaskIm busiTaskIm : taskIms2) {
                            busiTaskIm.setDealStatus("TH");
                        }
                        busiTaskImService.updateBatchById(taskIms2);
                    }

                    LambdaQueryWrapper<BusiTaskImHis> qwTaskImHis = new LambdaQueryWrapper<>();
                    qwTaskImHis.eq(BusiTaskImHis::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);
                    qwTaskImHis.eq(BusiTaskImHis::getTaskStatus, CommonConstantLW.TASK_STATUS_YWC);
                    qwTaskImHis.in(BusiTaskImHis::getStackNo, stackNos);
                    List<BusiTaskImHis> taskImsHis = busiTaskImHisService.list(qwTaskImHis);
                    if (CollectionUtil.isNotEmpty(taskImsHis)) {
                        for (BusiTaskImHis taskimshis : taskImsHis) {
                            taskimshis.setDealStatus("TH");
                        }
                        busiTaskImHisService.updateBatchById(taskImsHis);
                    }
                }
                for (BusiTaskIm taskIm : taskIms) {
                    taskIm.setTarType(bin.getGoodsStorTypeNo());
                    taskIm.setTarStorage(bin.getBinNo());
                    taskIm.setCompleteNum(taskIm.getTaskNum());
                    taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);

                    if (StringUtil.isNotEmpty(query28)) {
                        taskIm.setAttr3(query28);
                    }
                    if (StringUtil.isNotEmpty(query25)) {
                        taskIm.setFileId(query25);
                    }
                    busiTaskImService.updateById(taskIm);
                    busiTaskImHisService.saveTaskImHis(taskIm);
                    String stackNo = taskIm.getStackNo();
                    String supCode = "";
                    String supName = "";
                    if (ReqTypeConstant.REQ_TYPE_HQZY.equals(taskIm.getLinkType())) {
                        LambdaQueryWrapper<BusiOm> qw2 = new LambdaQueryWrapper<>();
                        qw2.eq(BusiOm::getOmNo, taskIm.getLinkNo());
                        BusiOm busiOm = busiOmService.getOne(qw2, false);
                        if (busiOm != null) {
                            supCode = busiOm.getNeedDept();
                            if (StringUtil.isNotEmpty(supCode)) {
                                LambdaQueryWrapper<BaseSupply> qwSup = new LambdaQueryWrapper<>();
                                qwSup.eq(BaseSupply::getSupplyNo, supCode);
                                BaseSupply supply = supplyService.getOne(qwSup, false);
                                if (supply != null) {
                                    supName = supply.getSupplyZhName();
                                }
                            }
                        }
                    }
                    busiStockService.stockYD(stackNo, taskIm.getLinkNo(), bin.getBinNo(), query15);
                }
            }
        }
    }

    /**
     * 期初盘点处理
     */
    public void qcpd(ApiEntity apiEntity) {
        String id = apiEntity.getId(); // id
        String query10 = apiEntity.getQuery10(); // 数量
        String query11 = apiEntity.getQuery11(); // 储位
        BusiImBox box = busiImBoxService.getById(id);
        box.setBinNo(query11);
        box.setSource("PDA期初已盘点");
        box.setPdNum(new BigDecimal(query10));
        box.setBoxNum(new BigDecimal(query10));
        busiImBoxService.updateById(box);
    }

    /**
     * 退库处理
     */
    public String tuiku(ApiEntity apiEntity) {
        String procode = apiEntity.getQuery01(); // 工单
        String boxno = apiEntity.getQuery02(); // 箱号
        String rukunum = apiEntity.getQuery03(); // 入库数量
        String goodsno = apiEntity.getQuery04(); // 物料件号
        String goodsname = apiEntity.getQuery05(); // 物料名称
        String xslgort = apiEntity.getQuery06(); //库存地点
        String xsprocharg = apiEntity.getQuery07(); //生产批次
        String num = apiEntity.getQuery08(); //退库数量

        String unit = apiEntity.getQuery10(); //单位
        String type = apiEntity.getQuery11(); //类型：tuiku
        String factory = apiEntity.getQuery12(); //工厂
        String id = apiEntity.getQuery15(); //id
        String suplycode = apiEntity.getQuery16(); //供应商编码
        String suplyname = apiEntity.getQuery17(); //供应商名称
        String procharg = apiEntity.getQuery18(); //批次号
        String charg = apiEntity.getQuery19(); //生产批次号
        String lgort = apiEntity.getQuery20(); //库存地点

        BusiImBox tuikubox = new BusiImBox();
        tuikubox.setProcode(procode);
        tuikubox.setLinkNo(procode + "-" + System.currentTimeMillis());
        tuikubox.setAssboxno(boxno);
        tuikubox.setBoxNum(new BigDecimal(num));
        tuikubox.setMaterialCode(goodsno);
        tuikubox.setMaterialName(goodsname);
        tuikubox.setProcharg(procharg);
        tuikubox.setCharg(charg);
        tuikubox.setUnit(unit);
        tuikubox.setType(type);
        tuikubox.setFactory(factory);
        tuikubox.setLgort(lgort);

        tuikubox.setDrbs(id);
        tuikubox.setSupplierCode(suplycode);
        tuikubox.setSupplierName(suplyname);
        tuikubox.setPdNum(new BigDecimal(num));
        tuikubox.setBoxNo(boxno);
        List<BusiImBox> list = new ArrayList<>();
        list.add(tuikubox);

        Result<?> result = wmsBusiboxUtil.importBox(list, "", "");
        if (200 != result.getCode()) {
            throw new JeecgBootException(result.getMessage());
        }
        return boxno;
    }

    /**
     * 退料处理
     */
    public void tl(ApiEntity apiEntity) {
        String procode = apiEntity.getQuery01(); // 投料工单
        String boxno = apiEntity.getQuery02(); // 箱号
        String xiangshu = apiEntity.getQuery03(); // 箱数  显示不保存
        String goodsno = apiEntity.getQuery04(); // 物料件号
        String goodsname = apiEntity.getQuery05(); // 物料名称
        String num = apiEntity.getQuery06(); //退料数量
        String binno = apiEntity.getQuery09(); //储位

        String unit = apiEntity.getQuery10(); //单位
        String type = apiEntity.getQuery11(); //类型：tuiliao
        String rspos = apiEntity.getQuery13(); //预留
        String rsnum = apiEntity.getQuery14(); //预留行
        String id = System.currentTimeMillis() + boxno; //id
        String suplycode = apiEntity.getQuery16(); //供应商编码
        String suplyname = apiEntity.getQuery17(); //供应商名称
        String procharg = apiEntity.getQuery18(); //批次号
        String charg = apiEntity.getQuery19(); //生产批次号
        String imdate = apiEntity.getQuery19(); //生产批次号
        String factory = apiEntity.getQuery12(); //工厂
        String lgort = apiEntity.getQuery20(); //储位
        String attr3 = ""; //库存标识

        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, boxno);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        List<BusiStockWv> liststcok = busiStockWvService.list(qwStockWv);

        if (!CollectionUtils.isEmpty(liststcok)) {
            BusiStockWv busiStockWv = liststcok.get(0);
            binno = busiStockWv.getStorageCode();
            unit = busiStockWv.getUnit(); //单位
            suplycode = busiStockWv.getSupplierCode(); //供应商编码
            suplyname = busiStockWv.getSupplierName(); //供应商名称
            procharg = busiStockWv.getProduceBatchNo(); //批次号
            charg = busiStockWv.getImBatchNo(); //生产批次号
            imdate = busiStockWv.getImDate(); //生产批次号
            attr3 = busiStockWv.getUseType(); //库存标识
            String whno = busiStockWv.getWarehouseCode();
            ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, whno).one();
            if (one != null) {
                factory = one.getFactory(); //工厂
                lgort = one.getAddrNo(); //储位
            }
        }

        BusiImBox tuiliaobox = new BusiImBox();
        String linkno = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_TUILIAO, "tuiliao");
        tuiliaobox.setProcode(procode);
        tuiliaobox.setAttr3(attr3);
        tuiliaobox.setLinkNo(linkno);
        tuiliaobox.setAssboxno(boxno);
        tuiliaobox.setBoxNum(new BigDecimal(num));
        tuiliaobox.setMaterialCode(goodsno);
        tuiliaobox.setMaterialName(goodsname);
        tuiliaobox.setProcharg(procharg);
        tuiliaobox.setCharg(charg);
        tuiliaobox.setRkrq(imdate);
        tuiliaobox.setUnit(unit);
        tuiliaobox.setType(type);
        tuiliaobox.setFactory(factory);
        tuiliaobox.setLgort(lgort);
        tuiliaobox.setRsnum(rsnum);
        tuiliaobox.setRspos(rspos);
        tuiliaobox.setDrbs(id);
        tuiliaobox.setSupplierCode(suplycode);
        tuiliaobox.setSupplierName(suplyname);
        tuiliaobox.setPdNum(new BigDecimal(num));
        tuiliaobox.setBinNo(binno);
        tuiliaobox.setBoxNo(boxno);
        List<BusiImBox> list = new ArrayList<>();
        list.add(tuiliaobox);

        Result<?> result = wmsBusiboxUtil.importBox(list, "", "1");
        if (200 != result.getCode()) {
            throw new JeecgBootException(result.getMessage());
        }
    }

    /**
     * 投料处理
     */
    public void touliao(ApiEntity apiEntity) {
        String procode = apiEntity.getQuery01(); // 投料工单
        String boxno = apiEntity.getQuery02(); // 箱号
        String num = apiEntity.getQuery06(); //投料数量

        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, boxno);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        List<BusiStockWv> liststcok = busiStockWvService.list(qwStockWv);
        BusiStockWv busiStockWv = liststcok.get(0);
        String unit = busiStockWv.getUnit(); //单位
        String type = "touliao"; //类型：touliao
        String rspos = ""; //预留
        String rsnum = ""; //预留行
        String goodsno = busiStockWv.getMaterialCode(); //物料号
        String goodsname = busiStockWv.getMaterialName(); //物料描述

        String strMsg = null;
        try {
            LambdaQueryWrapper<BusiWorkInfo> qwWorkInfo = new LambdaQueryWrapper<>();
            qwWorkInfo.eq(BusiWorkInfo::getWorkNo, procode);
            qwWorkInfo.eq(BusiWorkInfo::getMaterialCode, goodsno);
            BusiWorkInfo workInfo = workInfoService.getOne(qwWorkInfo);
            if (workInfo != null) {
                BusiWork busiWorks = busiWorkService.lambdaQuery().eq(BusiWork::getWorkNo, procode).one();
                rsnum = busiWorks.getAttr4(); //预留
                rspos = workInfo.getAttr2(); //预留行
            } else {
                String isCheckGoodsNo = dictService.getTextByCode("isWorkGoodsNoCheck", "isCheckGoodsNo");
                if (!"true".equals(isCheckGoodsNo)) {
                    strMsg = "扫描箱码物料与工单不符！";
                    throw new JeecgBootException("T001(117):扫描箱码物料与工单不符！");
                } else {
                    type = "jhwtouliao"; //类型：jhwtouliao
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (StringUtils.isNotBlank(strMsg)) {
            throw new JeecgBootException("T001(118):扫描箱码物料与工单不符！");
        }
        String suplycode = busiStockWv.getSupplierCode(); //供应商编码
        String suplyname = busiStockWv.getSupplierName(); //供应商名称
        String procharg = busiStockWv.getProduceBatchNo(); //批次号
        String charg = busiStockWv.getImBatchNo(); //生产批次号
        String factory = ""; //工厂
        String lgort = ""; //储位
        String whno = busiStockWv.getWarehouseCode(); //储位
        ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, whno).one();
        if (one != null) {
            factory = one.getFactory(); //工厂
            lgort = one.getAddrNo(); //储位
        }
        BusiImBox touliaobox = new BusiImBox();
        String linkno = procode + System.currentTimeMillis();
        touliaobox.setProcode(procode);
        touliaobox.setLinkNo(linkno);
        touliaobox.setBoxNum(new BigDecimal(num));
        touliaobox.setMaterialCode(goodsno);
        touliaobox.setMaterialName(goodsname);
        touliaobox.setProcharg(procharg);
        touliaobox.setCharg(charg);
        touliaobox.setUnit(unit);
        touliaobox.setType(type);
        touliaobox.setFactory(factory);
        touliaobox.setLgort(lgort);
        touliaobox.setRsnum(rsnum);
        touliaobox.setRspos(rspos);
        touliaobox.setDrbs(System.currentTimeMillis() + boxno);
        touliaobox.setSupplierCode(suplycode);
        touliaobox.setSupplierName(suplyname);
        touliaobox.setPdNum(new BigDecimal(num));
        touliaobox.setBoxNo(boxno);
        List<BusiImBox> list = new ArrayList<>();
        list.add(touliaobox);
        Result<?> result = wmsBusiboxUtil.importBox(list, "", "");
        if (200 != result.getCode()) {
            throw new JeecgBootException(result.getMessage());
        }
    }

    /**
     * 托盘绑定处理
     */
    public void tpbd(ApiEntity apiEntity) {
        String id = apiEntity.getId(); // id
        String query11 = apiEntity.getQuery11(); // 托盘号
        BusiImBox box = busiImBoxService.getById(id);
        box.setStackNo(query11);
        busiImBoxService.updateById(box);
    }

    /**
     * 库存查询处理
     */
    public void kccx(ApiEntity apiEntity) {
        String id = apiEntity.getId(); // id
        String query11 = apiEntity.getQuery11(); // 托盘号
        BusiStock stock = busiStockService.getById(id);
        stock.setStorageCode(query11);
    }
}
