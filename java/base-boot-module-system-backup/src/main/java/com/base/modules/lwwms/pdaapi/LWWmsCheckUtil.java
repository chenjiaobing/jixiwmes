package com.base.modules.lwwms.pdaapi;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import com.base.modules.SXMD.controller.mesController;
import com.base.modules.SXMD.controller.pdaPost;
import com.base.modules.lwwms.data.entity.LwCusWlData;
import com.base.modules.lwwms.data.service.ILwCusWlDataService;
import com.base.modules.lwwms.pda.entity.BusiLwPda01;
import com.base.modules.lwwms.pda.service.IBusiLwPda01Service;
import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysDictItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysLogService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.entity.BaseSupply;
import com.base.modules.wms.base.entity.BaseUserConf;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.base.service.IBaseGoodsService;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.base.service.IBaseUserConfService;
import com.base.modules.wms.busi.controller.BusiOmController;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWv;
import com.base.modules.wms.busi.webapi.entity.BusiScanLogWvHis;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvHisService;
import com.base.modules.wms.busi.webapi.service.IBusiScanLogWvService;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfStorTypeService;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.util.ThreadContext;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jetbrains.annotations.NotNull;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Slf4j
@Component
public class LWWmsCheckUtil {
    ExecutorService executor = Executors.newFixedThreadPool(100);

  
    private IBusiCheckLogService busiCheckLogService;
    private ISysLogService logService;
    private WmsGenerateCodeUtil generateCodeUtil;
    private IBusiImService busiImService;
    private IBusiImInfoService busiImInfoService;
    private WmsRedisUtil wmsRedisUtil;
    private IBusiLwPda01Service busiLwPda01Service;

    private IBusiStockFreezeService busiStockFreezeService;
    private IBusiTaskImService busiTaskImService;
    private IBusiTaskImHisService busiTaskImHisService;
    private IBusiImBoxService busiImBoxService;
    private IBusiStockWvService busiStockWvService;
    private pdaPost pdaPost;
    private IBusiStockService busiStockService;
    private IBaseBinService baseBinService;
    private IConfStorTypeService confStorTypeService;
    private IBusiStockFreezeService stockFreezeService;
    private ILwPushItemService lwPushItemService;
    private ISysDictService sysDictService;
    private ISysDictItemService sysDictItemService;
    private WmsGenerateTaskUtil wmsGenerateTaskUtil;
    private WmsCheckUtil wmsCheckUtil;

   
    private IBusiTaskYikuHisService busiTaskYikuHisService;
   
    private IBusiTaskYikuService busiTaskYikuService;
   
    private WmsGoodsUtil wmsGoodsUtil;
   
    private LwWmsPdaUtil lwWmsPdaUtil;
   
    private IConfWhPickService confWhPickService;

   
    private IBaseGoodsService baseGoodsService;
   
    private IBusiOmService busiOmService;
   
    private IBusiOmInfoService busiOmInfoService;
   
    private ISysBaseAPI sysBaseAPI;
   
    private IBaseSupplyService supplyService;
   
    private ISysDictService dictService;
   
    private IBusiWorkService busiWorkService;
   
    private WmsBusiboxUtil wmsBusiboxUtil;
   
    private RedisUtil redisUtil;
   
    private IBaseUserConfService baseUserConfService;
   
    private IBusiScanLogService busiScanLogService;

   
    private IBaseSupplyService baseSupplyService;

   
    private WmsPrintUtil wmsPrintUtil;

   
    private ILwCusWlDataService lwCusWlDataService;

   
    private IBusiScanLogWvService busiScanLogWvService;
   
    private IBusiScanLogWvHisService busiScanLogWvHisService;

   
    private mesController mesControllerl;


   
    private BusiOmController busiOmController;

   
    private IBusiWorkInfoService workInfoService;

   
    private IBusiOmInfoService omInfoService;
   
    private RedissonClient redissonClient;
   
    private IBusiWorkLogInfoService iBusiWorkLogInfoService;

    //保存前校验
    public void beforeSavecheck(ApiEntity apiEntity) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            login = new LoginUser();
            login.setUsername("admin");
        }
        String message = "";
        String query01 = apiEntity.getQuery01();
        String query02 = apiEntity.getQuery02();
        String query03 = apiEntity.getQuery03();
        String query04 = apiEntity.getQuery04();
        String query05 = apiEntity.getQuery05();
        String query06 = apiEntity.getQuery06();
        String query07 = apiEntity.getQuery07();
        String query08 = apiEntity.getQuery08();
        String query09 = apiEntity.getQuery09();
        String query10 = apiEntity.getQuery10();
        String query27 = apiEntity.getQuery27();
        String query29 = apiEntity.getListType();
        String query11 = apiEntity.getQuery11();
        String query12 = apiEntity.getQuery12();
        String query20 = apiEntity.getQuery20();
        String query26 = apiEntity.getQuery26();
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_CHAIBAO) || apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_ZMCHAIBAO)) {

            String whNO = "";
            String[] split = query27.split(",");
            if (StringUtils.isBlank(query27)) {
                message = "T001(01):请扫描箱号！";
            } else {
                if (StringUtils.isNotBlank(query04)) {
                    if (StringUtil.isFloatNumeric(query04)) {
                        BigDecimal decimal = new BigDecimal(query04);
                        if (decimal.compareTo(BigDecimal.ZERO) <= 0) {
                            message = "T001(02):数量必须大于0！";
                        }else {
                            try {
                                // 总数量 / 规格 = 拆码数量
                                BigDecimal decimalQuery03 = new BigDecimal(query03);
                                BigDecimal divide = decimalQuery03.divide(decimal, 0, RoundingMode.HALF_UP);
                                String chaiBaoBoxNum = dictService.getTextByCode("SYS_ZONG_HE_GONG_NENG_CONF", "chaiBaoBoxNum");
                                if(StringUtil.isNotEmpty(chaiBaoBoxNum)){
                                    if (StringUtil.isFloatNumeric(chaiBaoBoxNum)){
                                        BigDecimal BoxNum = new BigDecimal(chaiBaoBoxNum);
                                        if (divide.compareTo(BoxNum) > 0) {
//                                            message = "拆码数量不能大于配置数量：" +BoxNum+ "！";
                                            message = String.format("T001(03):拆码数量不能大于配置数量：%s！", BoxNum);
                                        }
                                    }
                                }
                            }catch (Exception e){
                                e.printStackTrace();
                                log.info("综合功能-拆包捕捉异常");
                            }
                        }
                    } else {
                        message = "T001(04):数量必须是数字！";
                    }
                } else {
                    message = "T001(05):数量不能为空！";
                }

                for (String s : split) {
                    boolean stockFlag = stockFreezeService.checkStockFreeze(s);
                    if (stockFlag) {
                        message = String.format("T001(06):%s库存冻结请解冻后操作", s);
                        break;
                    }
                }
                if (CommonConstantLW.TASK_TYPE_CHAIBAO_ZH.equals(query01)) {
                    LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                    qwStockWv.in(BusiStockWv::getStackNo, Arrays.asList(split));
                    qwStockWv.gt(BusiStockWv::getStockNum, 0);
                    qwStockWv.ne(BusiStockWv::getStackNo, "");
                    qwStockWv.isNotNull(BusiStockWv::getStackNo);
                    List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
                    Map<String, List<BusiStockWv>> collect = list.stream().collect(groupingBy(new java.util.function.Function<BusiStockWv, String>() {
                        @Override
                        public String apply(BusiStockWv item) {
                            return item.getMaterialCode() + item.getSupplierCode() + item.getImBatchNo() +
                                    item.getProduceBatchNo() + item.getBinv() + item.getUseType() +
                                    item.getStorageCode() + item.getWarehouseCode();
                        }
                    }));
                    if (collect.size() > 1) {
                        message = "T001(07):不同仓库，储位，物料，生产日期，生产批次，BIN值不能同时使用此功能，请重新扫描！";
                    } else if (!CollectionUtils.isEmpty(list)) {
                        whNO = list.get(0).getWarehouseCode();
                    }
                }
                if (StringUtils.isBlank(message)) {
                    List<String> stackNos = Arrays.asList(query27.split(","));
                    LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                    qwStockWv.in(BusiStockWv::getStackNo, stackNos);
                    qwStockWv.ne(BusiStockWv::getStackNo, "");
                    qwStockWv.gt(BusiStockWv::getStockNum, 0);
                    qwStockWv.eq(BusiStockWv::getStorageType, STOCK_STATUS_ZY);
                    List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
                    for (BusiStockWv stockWv : list) {
                        message = String.format("T001(08):%s:箱码被占用不允许操作！", stockWv.getStackNo());
                        break;
                    }
                }
            }
            if (StringUtils.isBlank(query05)) {
                message = "T001(09):请扫描仓位！";
            } else {
                BaseBin bin = baseBinService.getByBinNoOrRfid(query05);
                if (bin == null) {
                    message = String.format("T001(10):%s:仓位不存在！", query05);
                } else {
                    String goodsStorTypeNo = bin.getGoodsStorTypeNo();
                    ConfStorType storType = wmsRedisUtil.queryStorType(goodsStorTypeNo, bin.getWarehouseCode());
                    if (storType == null) {
                        message = String.format("T001(11):%s:仓库：%s：存储类型不存在！", bin.getWarehouseCode(),storType);
                    }
                    if (StringUtil.isNotEmpty(whNO) && !whNO.equals(bin.getWarehouseCode())) {
                        message = String.format("T001(12):%s:仓库：%s：扫描仓库必须一样！", whNO,bin.getWarehouseCode());
                    }
                    if (wmsCheckUtil.getProdLw()) {
                        if (StringUtils.isBlank(message)) {
                            message = checkwhNoauth(whNO, login, apiEntity.getListType());
                        }
                    }
                }
            }
        }
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKU)
                || apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_JSZFXZ)
                || apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_FXZZJS)
                || apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU)
                || apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI)) {
            //数据字典默认启用 报错
            String isCheckGoodsNo = dictService.getTextByCode("isWorkGoodsNoCheck", "isCheckGoodsNo");
            String gongdancangku = "9999";
            try {
                String gongdancangkutemp = dictService.getTextByCode("busiyikuconfig", "gongdancangku");
                if (StringUtil.isNotEmpty(gongdancangkutemp)) {
                    gongdancangku = gongdancangkutemp;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            String whNO = "";
            if (StringUtils.isBlank(query27)) {
                query27 = "";
                message = "T001(13):请扫描箱号！";
            }

            String[] split = query27.split(",");
            List<String> stackNos = new ArrayList<>();
            for (String s : split) {
                if (StringUtils.isNotBlank(s)) {
                    stackNos.add(s);
                }
            }
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.in(BusiStockWv::getStackNo, stackNos);
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            List<BusiStockWv> listtemp = busiStockWvService.list(qwStockWv);
            for (BusiStockWv stockWv : listtemp) {
                if (STOCK_STATUS_ZY.equals(stockWv.getStorageType())) {
                    if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKU) && gongdancangku.contains(stockWv.getWarehouseCode())) {
                        message = String.format("T001(14):如果对工单操作，请选择工单直投和工单直退功能,请重新扫描 %s;", gongdancangku);
                        break;
                    }
                    if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI) && !(gongdancangku.contains(stockWv.getWarehouseCode()))) {
                        message = String.format("T001(15):如果对工单直退，箱码所在仓库只能是 %s,请重新扫描", gongdancangku);
                        break;
                    }
                    if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU) && (gongdancangku.contains(stockWv.getWarehouseCode()))) {
                        message = String.format("T001(16):如果对工单直投，箱码所在仓库不能是 %s,请重新扫描", gongdancangku);
                        break;
                    }
                    message = String.format("T001(17):%s:箱码被占用不允许操作！", stockWv.getStackNo());
                    break;
                }
            }
            for (String s : stackNos) {
                boolean stockFlag = stockFreezeService.checkStockFreeze(s);
                if (stockFlag) {
                    message = String.format("T001(18):%s:库存冻结请解冻后操作", s);
                    break;
                }
            }
            if (StringUtils.isBlank(query05)) {
                message = "T001(19):请扫描仓位！";
            } else {
                BaseBin bin = baseBinService.getByBinNoOrRfid(query05);
                if (bin == null) {
                    message = String.format("T001(20):%s：仓位不存在！", query05);
                } else {
                    String goodsStorTypeNo = bin.getGoodsStorTypeNo();
                    ConfStorType storType = wmsRedisUtil.queryStorType(goodsStorTypeNo, bin.getWarehouseCode());
                    if (storType == null) {
                        message = String.format("T001(21):%s：仓库 %s:存储类型不存在！", bin.getWarehouseCode(),storType);
                    }
                    whNO = bin.getWarehouseCode();
                    if (wmsCheckUtil.getProdLw()) {
                        if (StringUtils.isBlank(message)) {
                            message = checkwhNoauth(bin.getWarehouseCode(), login, apiEntity.getListType());
                        }
                    }
                }
            }
            for (BusiStockWv busiStockWv : listtemp) {
                if (wmsCheckUtil.getProdLw()) {
                    if (StringUtils.isBlank(message)) {
                        message = checkwhNoauth(busiStockWv.getWarehouseCode(), login, apiEntity.getListType());
                        if (!StringUtils.isBlank(message)) {
                            break;
                        }
                    }
                    if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU) && !"true".equals(isCheckGoodsNo)) {
                        try {
                            LambdaQueryWrapper<BusiWorkInfo> qwWorkInfo = new LambdaQueryWrapper<>();
                            qwWorkInfo.eq(BusiWorkInfo::getWorkNo, query05);
                            qwWorkInfo.eq(BusiWorkInfo::getMaterialCode, busiStockWv.getMaterialCode());
                            BusiWorkInfo workInfo = workInfoService.getOne(qwWorkInfo);
                            if (workInfo == null) {
                                message = "T001(22):扫描箱码物料与工单不符！";
                                break;
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                }
            }
//检查权限 end
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKU) && gongdancangku.contains(whNO) && StringUtils.isBlank(message)) {
                message = "T001(23):如果对工单操作，请选择工单直投和工单直退功能,请重新扫描 ";
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU) && gongdancangku.contains(whNO) && StringUtils.isBlank(message)) {
                message = checkworkno(query05, login);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU) && !(gongdancangku.contains(whNO)) && StringUtils.isBlank(message)) {
                message = String.format("T001(24):您扫描的库位不在9999仓库,请重新扫描 %s", gongdancangku);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI) && (gongdancangku.contains(whNO)) && StringUtils.isBlank(message)) {
                message = String.format("T001(25):您扫描的库位在9999仓库,请重新扫描 %s", gongdancangku);
            }


        }

        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_XTZH)) {

            String goodsNo = apiEntity.getQuery06(); // 特殊库存或新物料号
            if (StringUtils.isNotBlank(goodsNo)) {
                goodsNo = goodsNo.trim();
                apiEntity.setQuery06(goodsNo);
            }
            BaseGoods goods = wmsGoodsUtil.getGoods(goodsNo);
            if (goods == null) {
                message = String.format("T001(26):%s：物料编号不存在！", goodsNo);
            }
            if (StringUtils.isBlank(query27)) {
                message = "T001(27):箱码不能为空";
            } else {
                if (StringUtils.isBlank(message)) {
                    List<String> stackNos = Arrays.asList(query27.split(","));
                    LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                    qwStockWv.in(BusiStockWv::getStackNo, stackNos);
                    qwStockWv.ne(BusiStockWv::getStackNo, "");
                    qwStockWv.gt(BusiStockWv::getStockNum, 0);
                    qwStockWv.eq(BusiStockWv::getStorageType, STOCK_STATUS_ZY);
                    List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
                    for (BusiStockWv stockWv : list) {
                        message = String.format("T001(28):%s：箱码被占用不允许操作！", stockWv.getStackNo());
                        break;
                    }
                }
            }
            if (StringUtils.isBlank(message)) {
                String[] split = query27.split(",");
                for (String s : split) {
                    boolean stockFlag = stockFreezeService.checkStockFreeze(s);
                    if (stockFlag) {
                        message = String.format("T001(29):%s：库存冻结请解冻后操作", s);
                        break;
                    }
                }
            }
        }

        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_TOULIAO)) {
            if (StringUtils.isNotBlank(query06)) {
                if (StringUtil.isFloatNumeric(query06)) {
                    BigDecimal decimal = new BigDecimal(query06);
                    if (decimal.compareTo(BigDecimal.ZERO) <= 0) {
                        message = "T001(30):数量必须大于0！";
                    }
                } else {
                    message = "T001(31):数量必须是数字！";
                }
            } else {
                message = "T001(32):数量不能为空！";
            }
            if (StringUtils.isBlank(query01)) {
                message = "T001(33):工单不能为空";
            } else {
                BusiWork busiWorks = busiWorkService.lambdaQuery().eq(BusiWork::getWorkNo, query01).one();
                if (busiWorks == null) {
                    message = String.format("T001(34):%s：工单不存在", query01);
                }
            }
            if (StringUtils.isBlank(query02)) {
                message = "T001(35):箱码不能为空";
            } else {
                if (StringUtils.isBlank(message)) {
                    List<String> stackNos = Arrays.asList(query02.split(","));
                    LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                    qwStockWv.in(BusiStockWv::getStackNo, stackNos);
                    qwStockWv.ne(BusiStockWv::getStackNo, "");
                    qwStockWv.gt(BusiStockWv::getStockNum, 0);
                    qwStockWv.eq(BusiStockWv::getStorageType, STOCK_STATUS_ZY);
                    List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
                    for (BusiStockWv stockWv : list) {
                        message = String.format("T001(36):%s:箱码被占用不允许操作！", stockWv.getStackNo());
                        break;
                    }
                }
            }
            if (StringUtils.isBlank(message)) {
                String[] split = query02.split(",");
                for (String s : split) {
                    boolean stockFlag = stockFreezeService.checkStockFreeze(s);
                    if (stockFlag) {
                        message = String.format("T001(37):%s:库存冻结请解冻后操作！", s);
                        break;
                    }
                }
            }
        }
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_JIPEI)) {
            if (StringUtils.isBlank(query27)) {
                message = "T001(38):请扫描箱号！";
            } else {
                String[] split = query27.split(",");
                for (String s : split) {
                    boolean stockFlag = stockFreezeService.checkStockFreeze(s);
                    if (stockFlag) {
                        message = String.format("T001(39):%s:库存冻结请解冻后操作！", s);
                        break;
                    }
                }
            }
            if (StringUtils.isBlank(query03)) {
                message = "T001(40):请扫描目标仓位！";
            } else {
                BaseBin bin = baseBinService.getByBinNoOrRfid(query03);
                if (bin == null) {
                    message = String.format("T001(41):%s：仓位不存在！", query03);
                } else {
                    if ("9999".equals(bin.getWarehouseCode())) {
                        message = String.format("T001(42):%s：仓库不能为9999！", bin.getWarehouseCode());
                    } else {
                        String goodsStorTypeNo = bin.getGoodsStorTypeNo();
                        ConfStorType storType = wmsRedisUtil.queryStorType(goodsStorTypeNo, bin.getWarehouseCode());
                        if (storType == null) {
                            message = String.format("T001(43):%s：仓库 %s：存储类型不存在！", bin.getWarehouseCode(),storType);
                        }
                        if (wmsCheckUtil.getProdLw()) {
                            if (StringUtils.isBlank(message)) {
                                message = checkwhNoauth(bin.getWarehouseCode(), login, apiEntity.getListType());
                            }
                        }
                    }
                }
            }
        }
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_XIAJIA)) {
            String whNo = "";
            if (StringUtils.isBlank(query11)) {
                message = "T001(44):请扫描箱号！";
            } else {
                String xiajiacheck = dictService.getTextByCode("BusiXijiaConfig", "xiajiacheck");
                String kucunTypeCheck = "0";
                String batchCheck = "1";
                String chuweiCheck = "1";
                String supCheck = "1";
                String binCheck = "0";
                String storageType = "zy";
                try {
                    String[] split = xiajiacheck.split(",");
                    kucunTypeCheck = split[0];
                    batchCheck = split[1];
                    chuweiCheck = split[2];
                    supCheck = split[3];
                    binCheck = split[4];
                    if (split.length >= 6) {
                        String storageTypeCheck = split[5];
                        if (BUSI_DEFAULT_STATUS_0.equals(storageTypeCheck)) {
                            storageType = "";
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                List<BusiStockWv> stacks = busiStockWvService.getByStackNoNotBlank(query11, storageType);
                if (stacks != null && stacks.size() > 0) {
                    BusiStockWv stockWv = stacks.get(0);
                    String storageCode = stockWv.getStorageCode();
                    whNo = stockWv.getWarehouseCode();
                    if (StringUtils.isNotBlank(storageCode)) {
                        // 检查供应商
                        if ("1".equals(supCheck)) {
                            if (StringUtils.isNotBlank(query02)) {
                                if (!query02.equals(stockWv.getSupplierCode())) {
                                    message = String.format("T001(45):%s：库存供应商 %s :供应商错误！", query02,stockWv.getSupplierCode());
                                }
                            } else {
                                if (StringUtils.isNotBlank(stockWv.getSupplierCode())) {
                                    message = String.format("T001(46):%s：库存供应商 %s :供应商错误！", query02,stockWv.getSupplierCode());
                                }
                            }
                        }
                        if (!query04.equals(stockWv.getMaterialCode())) {
                            message = String.format("T001(47):%s：库存 %s:物料错误！", query04,stockWv.getMaterialCode());
                        }
                        // 检查Bin
                        if ("1".equals(binCheck)) {
                            if (StringUtils.isNotBlank(query09)) {
                                if (!query09.equals(stockWv.getBinv())) {
                                    message = String.format("T001(48):%s：库存BIN %s:BIN值错误！", query09,stockWv.getBinv());
                                }
                            } else {
                                if (StringUtils.isNotBlank(stockWv.getBinv())) {
                                    message = String.format("T001(49):%s：库存BIN %s:BIN值错误！", query09,stockWv.getBinv());
                                }
                            }
                        }
                        // 检查储位
                        if ("1".equals(chuweiCheck)) {
                            if (!query06.equals(storageCode)) {
                                message = String.format("T001(50):%s：库存储位 %s:库位错误！", query06,storageCode);
                            }
                        }
                        if (!wmsCheckUtil.getProdHL()) {
                            // 检查批次
                            if ("1".equals(batchCheck)) {
                                if (StringUtils.isNotBlank(query10)) {
                                    if (!query10.equals(stockWv.getImBatchNo())) {
                                        message = String.format("T001(51):%s：库存批次 %s:批次错误！", query10,stockWv.getImBatchNo());
                                    }
                                } else {
                                    if (StringUtils.isNotBlank(stockWv.getImBatchNo())) {
                                        message = String.format("T001(52):%s：库存批次 %s:批次错误！", query10,stockWv.getImBatchNo());
                                    }
                                }
                            }
                        }
                        // 检查特殊库存
                        if ("1".equals(kucunTypeCheck)) {
                            String useType = stockWv.getUseType();
                            if (StringUtils.isNotBlank(useType)) {
                                useType = useType.toUpperCase();
                            }
                            if (StringUtils.isBlank(query12) || "Z".equalsIgnoreCase(query12)) {
                                if (StringUtils.isNotBlank(useType) && !"Z".equals(useType)) {
                                    message = String.format("T001(53):%s：特殊库存 %s:特殊库存错误！", query12,stockWv.getUseType());
                                }
                            } else {
                                query12 = query12.toUpperCase();
                                if (!query12.equalsIgnoreCase(useType)) {
                                    message = String.format("T001(54):%s：特殊库存 %s:特殊库存错误！", query12,stockWv.getUseType());
                                }
                            }
                        }
                        if (wmsCheckUtil.getProdLw()) {
                            if (StringUtils.isBlank(message)) {
                                message = checkwhNoauth(whNo, login, apiEntity.getListType());
                            }
                        }

                    } else {
                        message = "T001(55):此箱已下架！";
                    }
                } else {
                    message = String.format("T001(56):%s：箱号不存在！", query11);
                }
                boolean stockFlag = stockFreezeService.checkStockFreeze(query11);
                if (stockFlag) {
                    message = String.format("T001(57):%s：库存冻结请解冻后操作！", query11);
                }
            }
            if (StringUtils.isEmpty(message)) {
                LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
                qwTask.in(BusiTaskIm::getLinkNo, query01.split(","));
                qwTask.eq(BusiTaskIm::getMaterialCode, query04);
                if (StringUtils.isNotBlank(query02)) {
                    qwTask.eq(BusiTaskIm::getSupplierCode, query02);
                }
                if (StringUtils.isNotBlank(query09)) {
                    qwTask.eq(BusiTaskIm::getBinv, query09);
                }
                if (StringUtils.isNotBlank(query10)) {
                    qwTask.eq(BusiTaskIm::getImBatchNo, query10);
                }
                qwTask.eq(BusiTaskIm::getSourceStorage, query06);
                qwTask.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
                List<BusiTaskIm> list = busiTaskImService.list(qwTask);
                if (CollectionUtils.isEmpty(list)) {
                    message = "T001(58):未找到任务！";
                } else {
                    for (BusiTaskIm busiTaskIm : list) {
                        if (!busiTaskIm.getWarehouseCode().equals(whNo)) {
                            message = String.format("T001(59):箱码仓库:%s;任务仓库:%s,不一致！", whNo,busiTaskIm.getWarehouseCode());
                        }
                    }
                }
            }
        }
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_JIANYAN)) {

            ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(query10);
            if (whControl == null) {
                message = String.format("T001(60):%s：未找到仓库控制参数！", query10);
            }
            if (StringUtils.isBlank(query07)) {
                message = "T001(61):数量不能为空！";
            }
            if (StringUtils.isBlank(query01)) {
                message = "T001(62):关联单号不能为空！";
            }
            if (StringUtils.isBlank(query26)) {
                message = "T001(63):行项目号不能为空！";
            }
            if (StringUtils.isBlank(query08)) {
                apiEntity.setQuery08("0");
            }
            if (StringUtils.isBlank(message)) {
                LambdaQueryWrapper<BusiLwPda01> qwPda = new LambdaQueryWrapper<>();
                qwPda.eq(BusiLwPda01::getQuery01, query01);
                qwPda.eq(BusiLwPda01::getQuery09, query26);
                qwPda.eq(BusiLwPda01::getQuery29, query29);
                int count1 = busiLwPda01Service.count(qwPda);
                if (count1 > 0) {
                    message = String.format("T001(64):%s,%s,%s重复扫描！", query01,query09,query26);
                }

                LambdaQueryWrapper<BusiCheckLog> qwCheck = new LambdaQueryWrapper<>();
                qwCheck.eq(BusiCheckLog::getLinkNo, query01);
                qwCheck.eq(BusiCheckLog::getLinkLineItemNo, query26);
                int count = busiCheckLogService.count(qwCheck);
                if (count > 0) {
                    message = "T001(65):请勿重复检验！";
                }
            }
        }
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_ACTNARU)) {
            BusiIm im = busiImService.getByImNo(query01);
            if (im == null) {
                message = String.format("T001(66):%s：收货单不存在！", query01);
            } else {
                if (CommonConstantLW.BUSI_STATUS_1.equals(im.getIsGenerate())) {
                    message = String.format("T001(67):%s：已确认到货！", query01);
                }
            }
            if (StringUtils.isBlank(message)) {
                LambdaQueryWrapper<BusiLwPda01> qwPda = new LambdaQueryWrapper<>();
                qwPda.eq(BusiLwPda01::getQuery01, query01);
                qwPda.eq(BusiLwPda01::getQuery29, query29);
                int count = busiLwPda01Service.count(qwPda);
                if (count > 0) {
                    message = String.format("T001(68):%s,%s重复扫描！", query01,query29);
                }
            }
        }
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_NARU)) {
            BusiImInfo busiImInfo = busiImInfoService.getByImNoLineItemNo(query01, query08);
            if (busiImInfo == null) {
                message = String.format("T001(69):收货单据第%s行不存在！", query08);
            }
            if (StringUtils.isBlank(query06)) {
                message = "T001(70):容器编码不能为空！";
            }
            if (StringUtils.isNotBlank(query07)) {
                if (StringUtil.isFloatNumeric(query07)) {
                    BigDecimal decimal = new BigDecimal(query07);
                    if (decimal.compareTo(BigDecimal.ZERO) <= 0) {
                        message = "T001(71):收货数量必须大于0！";
                    }
                } else {
                    message = "T001(72):收货数量必须是数字！";
                }
            } else {
                message = "T001(73):收货数量不能为空！";
            }
            if (StringUtils.isBlank(message)) {
                BusiImBox box = busiImBoxService.queryByBoxNo(query06);
                if (box != null && CommonConstantLW.TASK_STATUS_YWC_EN.equals(box.getAttr2())) {
                    message = String.format("T001(74):%s,%s,%s重复扫描", query01,query06,query29);
                }
            }
        }
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_SHANGJIA)) {
            String whNo = "";
            if (StringUtils.isBlank(query03)) {
                message = "T001(75):请扫描目标仓位！";
            } else {
                BaseBin bin = baseBinService.getByBinNoOrRfid(query03);
                if (bin == null) {
                    message = String.format("T001(76):%s:仓位不存在！", query03);
                } else {
                    whNo = bin.getWarehouseCode();
                    String goodsStorTypeNo = bin.getGoodsStorTypeNo();
                    ConfStorType storType = wmsRedisUtil.queryStorType(goodsStorTypeNo, bin.getWarehouseCode());
                    if (storType == null) {
                        message = String.format("T001(77):%s:仓库%s:存储类型不存在！", bin.getWarehouseCode(),storType);
                    }
                    if (wmsCheckUtil.getProdLw()) {
                        if (StringUtils.isBlank(message)) {
                            message = checkwhNoauth(bin.getWarehouseCode(), login, apiEntity.getListType());
                        }
                    }
                }
            }
            if (StringUtils.isBlank(message)) {
                if (StringUtils.isBlank(query27)) {
                    message = "T001(78):请扫描箱号！";
                } else {
                    String[] split = query27.split(",");
                    for (String s : split) {
                        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                        qwTaskIm.eq(BusiTaskIm::getStackNo, s);
                        qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
                        BusiTaskIm taskIm = busiTaskImService.getOne(qwTaskIm, false);
                        if (taskIm != null) {
                            if (!whNo.equals(taskIm.getWarehouseCode())) {
                                message = String.format("T001(79):%s:此仓位不是%s:仓库下的！", query03, taskIm.getWarehouseCode());
                                break;
                            }
                        }
                        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                        qwStockWv.eq(BusiStockWv::getStackNo, s);
                        qwStockWv.gt(BusiStockWv::getStockNum, 0);
                        qwStockWv.eq(BusiStockWv::getStorageType, CommonConstantLW.BUSI_STOCK_TYPE_JY);
                        int count = busiStockWvService.count(qwStockWv);
                        if (count > 0) {
                            message = String.format("T001(80):%s:检验库存不允许上架", s);
                            break;
                        }
                    }
                }
            }
        }

        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_QICHUPANDIAN)) {
            if (StringUtils.isNotBlank(query10)) {
                if (StringUtil.isFloatNumeric(query10)) {
                    BigDecimal decimal = new BigDecimal(query10);
                    if (decimal.compareTo(BigDecimal.ZERO) <= 0) {
                        message = "T001(81):数量必须大于0！";
                    }
                } else {
                    message = "T001(82):数量必须是数字！";
                }
            } else {
                message = "T001(83):数量不能为空！";
            }
            String whNo = "test";
            BaseBin bin = baseBinService.getByBinNoOrRfid(query11);
            if (bin != null) {
                whNo = bin.getWarehouseCode();
            } else {
                message = "T001(84):储位不存在！";
            }

        }


        //工单直退
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_GDZT)) {
            if (StringUtils.isNotBlank(query06)) {
                if (StringUtil.isFloatNumeric(query06)) {
                    BigDecimal decimal = new BigDecimal(query06);
                    if (decimal.compareTo(BigDecimal.ZERO) <= 0) {
                        message = "T001(85):数量必须大于0！";
                    }
                } else {
                    message = "T001(86):数量必须是数字！";
                }
            } else {
                message = "T001(87):数量不能为空！";
            }
            BigDecimal tuiliao = new BigDecimal(query06);
            BigDecimal touliao = new BigDecimal(query03);
            if (tuiliao.compareTo(touliao) > 0) {
                message = "T001(88):退料数量不能超过投料数量！";
            }
            if (StringUtils.isBlank(query05)) {
                message = "T001(89):储位不能为空！";
            }
//            String werks = "test";
//            String lgort = "test";
//            String whNo = "test";
//            BaseBin bin = baseBinService.getByBinNoOrRfid(query09);
//            if (bin != null) {
//                whNo = bin.getWarehouseCode();
//            }else{
//                message = "储位不存在！";
//            }
//            ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, whNo).one();
//            if (one != null) {
//                werks = one.getFactory();
//                lgort = one.getAddrNo();
//            }else{
//                message = "仓库不存在！";
//            }
//            if(!werks.equals(query12)){
//                message = "根据储位得到的工厂与系统指定的工厂不符！";
//            }
//            if(!lgort.equals(query20)){
//                message = "根据储位得到的库存地点与系统指定的库存地点不符！";
//            }
        }


        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_TUILIAO)) {
            if (StringUtils.isNotBlank(query06)) {
                if (StringUtil.isFloatNumeric(query06)) {
                    BigDecimal decimal = new BigDecimal(query06);
                    if (decimal.compareTo(BigDecimal.ZERO) <= 0) {
                        message = "T001(90):数量必须大于0！";
                    }
                } else {
                    message = "T001(91):数量必须是数字！";
                }
            } else {
                message = "T001(92):数量不能为空！";
            }
            BigDecimal tuiliao = new BigDecimal(query06);
            BigDecimal touliao = new BigDecimal(query03);
            if (tuiliao.compareTo(touliao) > 0) {
                message = "T001(93):退料数量不能超过投料数量！";
            }
            if (StringUtils.isBlank(query09)) {
                message = "T001(94):储位不能为空！";
            }
            String werks = "test";
            String lgort = "test";
            String whNo = "test";
            BaseBin bin = baseBinService.getByBinNoOrRfid(query09);
            if (bin != null) {
                whNo = bin.getWarehouseCode();
            } else {
                message = "T001(95):储位不存在！";
            }
            ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, whNo).one();
            if (one != null) {
                werks = one.getFactory();
                lgort = one.getAddrNo();
            } else {
                message = "T001(96):仓库不存在！";
            }
            if (!werks.equals(query12)) {
                message = "T001(97):根据储位得到的工厂与系统指定的工厂不符！";
            }
//            if (!lgort.equals(query20)) {
//                message = "根据储位得到的库存地点与系统指定的库存地点不符！";
//            }
        }
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_TUIKU)) {
            if (StringUtils.isNotBlank(query08)) {
                if (StringUtil.isFloatNumeric(query08)) {
                    BigDecimal decimal = new BigDecimal(query08);
                    if (decimal.compareTo(BigDecimal.ZERO) <= 0) {
                        message = "T001(98):数量必须大于0！";
                    }
                } else {
                    message = "T001(99):数量必须是数字！";
                }
            } else {
                message = "T001(100):数量不能为空！";
            }
            BigDecimal tuiliao = new BigDecimal(query08);
            BigDecimal touliao = new BigDecimal(query03);
            if (tuiliao.compareTo(touliao) > 0) {
                message = "T001(101):退库数量不能超过入库数量！";
            }
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.in(BusiStockWv::getStackNo, query02);
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            qwStockWv.isNotNull(BusiStockWv::getStorageCode);
            qwStockWv.ne(BusiStockWv::getStorageCode, "");
            qwStockWv.eq(BusiStockWv::getStorageType, STOCK_STATUS_LP);
            List<BusiStockWv> listtemp = busiStockWvService.list(qwStockWv);
            if (CollectionUtils.isEmpty(listtemp)) {
                message = String.format("T001(102):%s:未上架的箱码不能操作工单退库！", query02);
            }
        }

        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_TUOPANBANGDIN)) {
            if (StringUtils.isBlank(query11)) {
                message = "T001(103):托盘号不能为空！";
            }

        }
        if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_KUCUNCHAXUN)) {
            if (StringUtils.isBlank(query11)) {
                message = "T001(104):仓位不能为空!";
            }
        }
        // SXMD校验逻辑
        if (apiEntity.getListType().equals(CommonConstantLW.SX_SAO_MIAO_SN)) {
            QueryWrapper<BusiLwPda01> querywrapper = new QueryWrapper<>();
            querywrapper.lambda().eq(BusiLwPda01::getQuery01, query01);
            querywrapper.lambda().eq(BusiLwPda01::getQuery02, query02);
            querywrapper.lambda().eq(BusiLwPda01::getQuery03, query03);
            querywrapper.lambda().eq(BusiLwPda01::getQuery04, query04);
            querywrapper.lambda().eq(BusiLwPda01::getQuery05, query05);
            List<BusiLwPda01> list = busiLwPda01Service.list(querywrapper);
            if (CollectionUtil.isNotEmpty(list)) {
                message = "T001(105):序列号已存在";
            }
        }

        if (StringUtils.isNotBlank(message)) {

            final String message1 = message;
            LoginUser finalLogin = login;
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    try {
//                        String json = JSONObject.toJSONString(apiEntity);
//                        sysBaseAPI.sendMessage("", login, login, "PDA扫描提交失败！",
//                                message1 + ":"+json, true);


                        String json = JSONObject.toJSONString(apiEntity);
                        JSONArray jsonArray = new JSONArray();
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("error", message1 + ":" + json);
                        jsonArray.add(jsonObject);
                        // 捕获异常并保存到日志表
                        logService.saveSFZData(jsonArray, "PDA扫描提交失败", finalLogin.getUsername(), 0);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
            throw new JeecgBootException(message);
        }
    }

    //保存后执行的方法
    public String afterSave(ApiEntity apiEntity) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            apiEntity.setUserNO(login.getWorkNo());
        } catch (Exception e) {
            login = new LoginUser();
            login.setUsername("admin");
            apiEntity.setUserNO("admin");
        }

        String isPrint = "";
        try {
            // 需要打印的不能走异步
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_CHAIBAO) ||
                    apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_XTZH) ||
                    apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_ZMCHAIBAO)) {
                long start = System.currentTimeMillis();
                isPrint = zonghegongneng(apiEntity);
                long end = System.currentTimeMillis();
                log.info("移库耗时:{}", end - start);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_XIAJIA)) {
                isPrint = om(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_JIPEI)) {
                jipei(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_JIANYAN)) {
                qmsave(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_ACTNARU)) {
                imAct(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_NARU)) {
                im(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_SHANGJIA)) {
                shangjia(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_QICHUPANDIAN)) {
                qcpd(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_TUILIAO)) {
                tl(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_TOULIAO)) {
                touliao(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_TUIKU)) {
                isPrint = tuiku(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_TUOPANBANGDIN)) {
                tpbd(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_KUCUNCHAXUN)) {
                kccx(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKU)
                    || apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU)
                    || apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI)) {
                zonghegongneng(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_JSZFXZ)) {
                zonghegongneng(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_GDZT)) {
                isPrint = zonghegongneng1(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.TASK_TYPE_FXZZJS)) {
                zonghegongneng(apiEntity);
            }
            if (apiEntity.getListType().equals(CommonConstantLW.ER_CI_FEN_JIAN)) {
                ercifenjian(apiEntity);
            }
            // SXMD保存代码
            if (apiEntity.getListType().equals(CommonConstantLW.SN_SAO_MIAO_BAO_CUN)) {
                saomiaobaocun(apiEntity); // SX收货保存
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_SHOU_HUO_FU_HE)) {
                sxshouhuofuhe(apiEntity); // SX入库保存
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SN_FA_SAO_MIAO_BAO_CUN)) {
                snfasaomiaobaocun(apiEntity); // SXFA收货入库保存
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_SHANG_JIA)) {
                sxshangjia(apiEntity);  // SX上架保存
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_LI_HUO_BAO_CUN)) {
                SXliHuoBaoCun(apiEntity); // SX理货保存
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_XIA_JIA_BAO_CUN)) {
                SXxiajiabaocun(apiEntity); // SX下架保存
            }

            if (apiEntity.getListType().equals(CommonConstantLW.SX_KUN_BAO_BAO_CUN)) {
                SXkunbaobaocun(apiEntity); // SX捆包保存
            }

            if (apiEntity.getListType().equals(CommonConstantLW.SX_RC_FANG_DAI)) {
                sxRCFangdai(apiEntity); // SX日产防呆
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_ZHUANG_CHE_BAO_CUN)) {
                SXzhuangchebaocun(apiEntity); // SX装车保存
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE)) {
                SXquxiaozhuangche(apiEntity); // SX取消装车
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_KUN_BAO_JIE_KUN)) {
                SXkunbaojiekun(apiEntity); // SX捆包解捆
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_XIA_JIA_TUI_HUI)) {
                SXxiajiatuihui(apiEntity); // SX下架退回-组托
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_CHONG_XIN_SHANG_JIA)) {
                SXchongxinshangjia(apiEntity); // SX下架退回-上架
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_KU_CUN_ZHUAN_YI)) {
                SXkucunzhuanyi(apiEntity); // SS库存转移
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_CHENG_ZHONG)) {
                SXchengzhong(apiEntity); // SX称重
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_BAO_CAI_RU_KU)) {
                SXbaocairuku(apiEntity); // SX包材入库
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_PBDY_MAI_TOU)) {
                SXPBDYmaitou(apiEntity); // SX打印唛头
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_PBDY_CHA_BAN_BIAOQ)) {
                SXPBDYchabanbiaoq(apiEntity); // SX打印叉板
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_RK_JIE_KUN)) {
                SXRKjiekun(apiEntity); // SX入库捆包解捆
            }
            if (apiEntity.getListType().equals(CommonConstantLW.SX_XU_LIE_HAO_FEN_XIANG)) {
                sxxuliehaofenxiang(apiEntity); // SX序列号分箱
            }

        } catch (Exception e) {
            String string = System.currentTimeMillis() + "";
            log.info("错误编码:{}", string, e);
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    JSONArray jsonArray = new JSONArray();
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("error", e.getMessage());
                    jsonArray.add(jsonObject);
                    // 捕获异常并保存到日志表
                    logService.saveSFZData(jsonArray, "保存后接口", e.getMessage() + string, 0);
                }
            });
            throw new JeecgBootException(String.format("T001(106):操作失败！错误:%s 错误编码:%s", e.getMessage(),string));
        }
        return isPrint;
    }

    private String zonghegongneng1(ApiEntity apiEntity) {
        String listType = apiEntity.getListType(); // 功能类型
        String query01 = apiEntity.getQuery01(); // 功能类型
        String query02 = apiEntity.getQuery02(); // 总数量
        String query04 = apiEntity.getQuery04(); // 规格
        String query05 = apiEntity.getQuery05(); // 目标仓位
        String query06 = apiEntity.getQuery06(); // 数量
        String query27 = apiEntity.getQuery27(); // 箱码
        String query30 = apiEntity.getQuery30(); // 操作
        String query28 = apiEntity.getQuery28(); // 唯一码

//        List<String> list1 = Arrays.asList(query27.split(","));

        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, query27);
        qwStockWv.eq(BusiStockWv::getUniqueNo, query28);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.isNotNull(BusiStockWv::getStackNo);
        BusiStockWv stockWv = busiStockWvService.getOne(qwStockWv);
        if (stockWv == null) {
            return null;
        }
        // 整托移库
        String werks411k = dictService.queryDictTextByKey("wmsykbwart", "werks411k");
        String lgort411k = dictService.queryDictTextByKey("wmsykbwart", "lgort411k");
        String werks = "test";
        String lgort = "test";
        String whNo = "test";
        BaseBin bin = baseBinService.getByBinNoOrRfid(query05);
        if (bin != null) {
            whNo = bin.getWarehouseCode();
        }
        ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, whNo).one();
        if (one != null) {
            werks = one.getFactory();
            lgort = one.getAddrNo();
        }
        String usetype = stockWv.getUseType();

        if (StringUtil.isNotEmpty(werks411k)
                && werks411k.contains(werks)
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
        tuiliaobox.setFactory(werks);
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


    private String zonghegongneng(ApiEntity apiEntity) {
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
        // 通过库存生成移库拆包任务
        // 根据不同功能类型操作
        if (CommonConstantLW.TASK_TYPE_CHAIBAO.equals(listType) || CommonConstantLW.TASK_TYPE_ZMCHAIBAO.equals(listType)) {
            // 先把库存统一转移到一个库位一个箱码，再用移库一个个拆出
            // 生成一个临时箱码
//            String imBatchNo = "1";
//            if (!CollectionUtils.isEmpty(list)) {
//                imBatchNo = list.get(0).getImBatchNo();
//            }
            String stackNo = apiEntity.getUserNO() + "-LS-" + generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM_BOX, "10");
            busiStockService.stockYD(list, null, stackNo, "");
            // 生成新的箱码
            List<BusiImBox> boxList = busiImBoxService.generateBoxBiao2(list, query04, "", query27);
            List<String> stackNos = boxList.stream().map(BusiImBox::getBoxNo).collect(Collectors.toList());
            isPrint = String.join(",", stackNos);
            // 通过库存移库
            List<BusiTaskYiku> yikus = busiTaskYikuService.generateTaskYikuByUniqueNo(boxList, listType, stackNo, query05);
            for (BusiTaskYiku busiTaskYiku : yikus) {
                // 循环完成移库任务
                busiStockService.yikuUpdateStock(busiTaskYiku.getId(), "");
                busiStockService.fulfilYiku(busiTaskYiku.getId(), "");
            }
        } else if (CommonConstantLW.TASK_TYPE_YIKU.equals(listType)
                || CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITUI.equals(listType) ||
                CommonConstantLW.TASK_TYPE_YIKUGONGDANZHITOU.equals(listType)) {

            // 整托移库
            long start = System.currentTimeMillis();
            busiTaskYikuService.addZTyikuLw(list, query05, listType);
            long end = System.currentTimeMillis();
            log.info("完成移库操作耗时:{}", end - start);
        } else if (CommonConstantLW.TASK_TYPE_JSZFXZ.equals(listType)
                || CommonConstantLW.TASK_TYPE_FXZZJS.equals(listType)) {
            // 寄售转非限制或非限制转寄售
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
            // 整托移库
            for (BusiStockWv stockWv : list) {
                busiTaskYikuService.addZTyiku(stockWv.getStackNo(), query05, listType, null, query06);
            }
            isPrint = String.join(",", stackNos);
            // 通过库存移库
        }
        return isPrint;
    }


    /**
     * 检验完成
     *
     * @param apiEntity
     */
    public void qmsave(ApiEntity apiEntity) {
        // 检验类型 收货或拒收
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
            // 第三方库
            if (CommonConstantLW.TASK_JIANYAN_SHOUHUO.equals(query30)) {
                busiCheckLog.setImNum(new BigDecimal(apiEntity.getQuery07()));
                busiImService.generateImDsf(im, imInfo);
                busiImService.updateStatus(im, imInfo, CommonConstantLW.TASK_STATUS_YWC);
            } else {
                busiCheckLog.setImNum(new BigDecimal(0));
                busiImService.updateStatus(im, imInfo, CommonConstantLW.TASK_JIANYAN_JUSHOU);
            }
        } else {
            // 自有库
            List<BusiImBox> boxList = busiImBoxService.listByLinkNoAndLinkLineItemNo(linkNo, lineItemNo);
            List<String> stackNoList = boxList.stream().map(BusiImBox::getBoxNo).collect(Collectors.toList());
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            qwStockWv.in(BusiStockWv::getStackNo, stackNoList);
            List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
            if (CommonConstantLW.TASK_JIANYAN_SHOUHUO.equals(query30)) {
                busiCheckLog.setImNum(new BigDecimal(apiEntity.getQuery07()));
                // 收货 将所有库存改为lp
                busiStockService.changeStorageType(list, CommonConstantLW.BUSI_STOCK_TYPE_LP);
            } else {
                busiCheckLog.setImNum(new BigDecimal(0));
                // 拒收 将所有库存扣减抵消
                busiStockService.changeStorageType(list, null);
                busiImService.updateStatus(im, imInfo, CommonConstantLW.TASK_JIANYAN_JUSHOU);
            }
        }

        //检验记录表-添加
        busiCheckLogService.save(busiCheckLog);
        if (wmsCheckUtil.getProdLw()) {

            executor.execute(new Runnable() {
                @Override
                public void run() {
                    List<ReqSrmZhiJianBO> list2 = new ArrayList<>();
                    ReqSrmZhiJianBO bo = new ReqSrmZhiJianBO();
                    ReqSrmZhiJianListBO reqSrmZhiJianListBO = new ReqSrmZhiJianListBO();
                    bo.setSupplierCode(busiCheckLog.getSupplierCode());//供应商编码
                    bo.setSupplierName(busiCheckLog.getSupplierName());//供应商名称
                    ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, im.getWarehouseCode()).one();
                    if (one != null) {
                        bo.setFactory(one.getFactory());//公司名称
                        bo.setStorageLocation(one.getAddrNo());//库存地点

                    }
                    bo.setCheckNumber(busiCheckLog.getCheckNo());
                    bo.setResponsible(busiCheckLog.getCreateBy());
                    bo.setCheckStartDate(DateUtils.formatDate(busiCheckLog.getCreateTime(), "yyyy-MM-dd HH:mm"));
                    bo.setCheckEndDate(DateUtils.formatDate(busiCheckLog.getCreateTime(), "yyyy-MM-dd HH:mm"));

                    reqSrmZhiJianListBO.setCheckType(busiCheckLog.getCheckType());//检验类型
                    reqSrmZhiJianListBO.setBadReasons(busiCheckLog.getCheckResult());//检验结果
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
                }
            });

        }


    }

    /**
     * 到货审核完成
     *
     * @param apiEntity
     */
    public void imAct(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01();
        String query30 = apiEntity.getQuery30();
        BusiIm im = busiImService.getByImNo(query01);
        // TODO: 2024/5/9  参考下架添加redis锁 放异步
        if (CommonConstantLW.TASK_JIANYAN_QRSH.equals(query30)) {
            busiImService.genall(im.getImNo());
            im.setActTime(new Date());
            busiImService.updateById(im);
            LambdaUpdateWrapper<BusiTaskIm> upTask = new LambdaUpdateWrapper<>();
            upTask.eq(BusiTaskIm::getLinkNo, query01);
            upTask.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            upTask.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_NARU);
            upTask.set(BusiTaskIm::getTaskStatus, TASK_STATUS_YRC);
            busiTaskImService.update(upTask);
        }

        if (wmsCheckUtil.getProdLw()) {

            executor.execute(new Runnable() {
                @Override
                public void run() {
                    List<ReqSrmHeadBO> list = new ArrayList<>();
                    ReqSrmHeadBO bo = new ReqSrmHeadBO();
                    bo.setDeliveryNumber(im.getImNo());
                    bo.setArriveDate(DateUtils.getDate("yyyy-MM-dd"));
                    list.add(bo);
                    String s = lwPushItemService.callSrmArrival(list);
                }
            });

        }
    }

    /**
     * 收货
     *
     * @param apiEntity
     */
    public void im(ApiEntity apiEntity) throws InvocationTargetException, IllegalAccessException {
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
     * 下架
     *
     * @param apiEntity
     */
    public String om(ApiEntity apiEntity) {
        String boxtype = dictService.getTextByCode("BusiImBoxConfig", "boxtype");

        String query01 = apiEntity.getQuery01(); // 单号
        String query02 = apiEntity.getQuery02(); // 供应商编码
        String query03 = apiEntity.getQuery03(); // 供应商名称
        String query04 = apiEntity.getQuery04(); // 物料件号
        String query05 = apiEntity.getQuery05(); // 物料名称
        String query06 = apiEntity.getQuery06(); // 原仓位
        String query09 = apiEntity.getQuery09(); // BIN值
        String query10 = apiEntity.getQuery10(); // 生产日期号
        String query11 = apiEntity.getQuery11(); // 箱号
        String query15 = apiEntity.getQuery15(); // 箱号
        String query16 = apiEntity.getQuery16(); // 交货单行项目号
        String query17 = apiEntity.getQuery17(); // 目标仓位
        String query30 = apiEntity.getQuery30();
        String isPrint = "";
        BigDecimal xj = BigDecimal.ZERO;
        if (CommonConstantLW.TASK_JIANYAN_QR.equals(query30)) {
            LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
            qwTask.in(BusiTaskIm::getLinkNo, query01.split(","));
            qwTask.eq(BusiTaskIm::getMaterialCode, query04);
            if (StringUtils.isNotEmpty(query02)) {
                qwTask.eq(BusiTaskIm::getSupplierCode, query02);
            }
            if (StringUtils.isNotBlank(query09)) {
                qwTask.eq(BusiTaskIm::getBinv, query09);
            }
            if (StringUtils.isNotBlank(query10)) {
                qwTask.eq(BusiTaskIm::getImBatchNo, query10);
            }
            if (StringUtils.isNotBlank(query15)) {
                qwTask.eq(BusiTaskIm::getStackNo, query15);
            }
            if (StringUtils.isNotBlank(query16)) {
                qwTask.eq(BusiTaskIm::getLinkLineItemNo, query16);
            }
            qwTask.eq(BusiTaskIm::getSourceStorage, query06);
            qwTask.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);
            qwTask.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
            long start = System.currentTimeMillis();
            List<BusiTaskIm> taskIms = busiTaskImService.list(qwTask);
            long end = System.currentTimeMillis();
            log.info("下架IO耗时:{} 单号:{}", end - start, query01);
            String whNo = "";
            if (!CollectionUtils.isEmpty(taskIms)) {
                whNo = taskIms.get(0).getWarehouseCode();
            } else {
                throw new JeecgBootException("T001(107):根据箱码查询不到下架任务");
            }

            long start1 = System.currentTimeMillis();
            BusiTaskIm taskIm1 = taskIms.get(0);
            String userType = null;
            String goodsNo = null;
            if (StringUtils.isNotBlank(query15)) {
                userType = taskIm1.getImMaterialType();
            }
            if (StringUtils.isNotBlank(query15)) {
                goodsNo = query04;
            }
            List<BusiStockWv> stacks = busiStockWvService.getByStackNo(whNo, query11, null, userType,goodsNo);
            long end1 = System.currentTimeMillis();
            log.info("下架IO耗时1:{} 单号:{}", end1 - start1, query01);
            if (CollectionUtils.isEmpty(stacks)) {
                throw new JeecgBootException(String.format("T001(108):%s：仓库%s：根据箱码查询不到库存任务", whNo,query11));
            }
            BigDecimal sum = taskIms.stream().map(new java.util.function.Function<BusiTaskIm, BigDecimal>() {
                @Override
                public BigDecimal apply(BusiTaskIm item) {
                    return item.getTaskNum().subtract(item.getCompleteNum());
                }
            }).reduce(BigDecimal.ZERO, new java.util.function.BinaryOperator<BigDecimal>() {
                @Override
                public BigDecimal apply(BigDecimal a, BigDecimal b) {
                    return a.add(b);
                }
            });
            BigDecimal sum1 = stacks.stream().map(BusiStockWv::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (StringUtils.isNotBlank(query15)) {
                List<BusiStockWv> stacks1 = busiStockWvService.getByStackNo(whNo, query11, null);
                sum1 = stacks1.stream().map(BusiStockWv::getStockNum).reduce(BigDecimal.ZERO, BigDecimal::add);
            }
            BusiImBox box = null;
            String boxNo = null;
            if (sum.compareTo(sum1) < 0) {
                // 这种情况才需要拆箱
                // 这里生成一个新的箱码
                boxNo = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM_BOX, "10");
                box = new BusiImBox();
                box.setBoxNo(boxNo);
                box.setBoxNum(BigDecimal.ZERO);
                box.setType("PDA下架拆箱");
                box.setLinkType("下架拆箱");
                box.setDrbs("下架拆箱-" + query01 + "-" + query11);
                box.setLinkNo(query01);
                box.setAttr2(CommonConstant.TASK_STATUS_YWC);
            }
            BusiStockWv stock = stacks.get(0);
            ListUtils.sort(stacks, false, "storageType");
            for (BusiStockWv stockWv : stacks) {
                BigDecimal stockNum = stockWv.getStockNum();
                for (BusiTaskIm taskIm : taskIms) {
                    if (CommonConstantLW.TASK_STATUS_YWC_EN.equals(taskIm.getTaskStatus())) {
                        continue;
                    }
                    taskIm.setOperUser(apiEntity.getUserNO());
                    taskIm.setOperTime(new Date());
                    BigDecimal big = taskIm.getTaskNum().subtract(taskIm.getCompleteNum());
                    if (wmsCheckUtil.getIsFaliaoNewBoxNo(taskIm1.getLinkType())) {
                        if (StringUtils.isNotBlank(boxNo)) {
                            taskIm.setStackNo(boxNo);
                            taskIm.setAttr10(stockWv.getStackNo());
                        }else{
                            taskIm.setStackNo(stockWv.getStackNo());
                        }
                    }else{
                        taskIm.setStackNo(stockWv.getStackNo());
                    }
                    if (stockNum.compareTo(big) >= 0) {
                        taskIm.setCompleteNum(taskIm.getTaskNum());
                        taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);
                        long start2 = System.currentTimeMillis();
                        busiTaskImHisService.saveTaskImHisLw(taskIm, big);
                        long end2 = System.currentTimeMillis();
                        log.info("下架IO耗时2:{} 单号:{}", end2 - start2, taskIm.getLinkNo());
                        wmsGenerateTaskUtil.completeOmInfo(taskIm, big);
                        long end3 = System.currentTimeMillis();
                        log.info("下架IO耗时3:{} 单号:{}", end3 - end2, taskIm.getLinkNo());
                        stockNum = stockNum.subtract(big);
                        if (StringUtils.isNotBlank(query17)) {
                            updateStockSx(stockWv, big, boxNo, taskIm.getLinkType(), taskIm.getTaskNo(), query17);
                        } else {
                            updateStock(stockWv, big, boxNo, taskIm.getLinkType(), taskIm.getTaskNo());
                        }
                        long end11 = System.currentTimeMillis();
                        log.info("下架IO耗时11:{} 单号:{}", end11 - end3, taskIm.getLinkNo());
                        xj = xj.add(big);
                    } else {
                        long start4 = System.currentTimeMillis();
                        busiTaskImHisService.saveTaskImHisLw(taskIm, stockNum);
                        long end4 = System.currentTimeMillis();
                        log.info("下架IO耗时4:{} 单号:{}", end4 - start4, taskIm.getLinkNo());
                        wmsGenerateTaskUtil.completeOmInfo(taskIm, stockNum);
                        long end5 = System.currentTimeMillis();
                        log.info("下架IO耗时5:{} 单号:{}", end5 - end4, taskIm.getLinkNo());
                        if (StringUtils.isNotBlank(query17)) {
                            updateStockSx(stockWv, stockNum, boxNo, taskIm.getLinkType(), taskIm.getTaskNo(), query17);
                        } else {
                            updateStock(stockWv, stockNum, boxNo, taskIm.getLinkType(), taskIm.getTaskNo());
                        }
                        long end12 = System.currentTimeMillis();
                        log.info("下架IO耗时12:{} 单号:{}", end12 - end5, taskIm.getLinkNo());
                        taskIm.setCompleteNum(taskIm.getCompleteNum().add(stockNum));
                        xj = xj.add(stockNum);
                        stockNum = BigDecimal.ZERO;
                    }
                    long start6 = System.currentTimeMillis();
                    busiTaskImService.updateById(taskIm);
                    long end6 = System.currentTimeMillis();
                    log.info("下架IO耗时6:{} 单号:{}", end6 - start6, taskIm.getLinkNo());
                    if (BASE_STORE_TYPE_300.equals(taskIm.getSourceType()) && wmsCheckUtil.getProdHL()) {
                        String storageCode = taskIm.getSourceStorage();
                        storageCode = storageCode.substring(0, storageCode.length() - 1);
                        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                        qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
                        qwTaskIm.in(BusiTaskIm::getTaskStatus, "zxz", "dzx", "wwc");
                        qwTaskIm.likeRight(BusiTaskIm::getSourceStorage, storageCode);
                        long start7 = System.currentTimeMillis();
                        int count1 = busiTaskImService.count(qwTaskIm);
                        if (count1 == 0) {
                            baseBinService.updateAttr2ByBinNo(taskIm.getSourceStorage(), BUSI_DEFAULT_STATUS_0);
                        }
                        long end7 = System.currentTimeMillis();
                        log.info("下架IO耗时7:{} 单号:{}", end7 - start7, taskIm.getLinkNo());
                    }
                    if (stockNum.compareTo(BigDecimal.ZERO) == 0) {
                        break;
                    }
                }
            }
            if (sum.compareTo(sum1) < 0) {
                box.setBoxNum(xj);
                // 保存新箱码
                box.setMaterialCode(stock.getMaterialCode());
                box.setMaterialName(stock.getMaterialName());
                box.setUnit(stock.getUnit());
                box.setSupplierCode(stock.getSupplierCode());
                box.setSupplierName(stock.getSupplierName());
                box.setProcharg(stock.getProduceBatchNo());
                box.setCharg(stock.getImBatchNo());
                box.setBinv(stock.getBinv());
                box.setAttr3(stock.getUseType());
                box.setAssboxno(stock.getStackNo());
                if ("1020".equals(boxtype)) {
                    boxNo = box.getMaterialCode() + "-" + xj + "-" + box.getCharg() + boxtype + "-" + generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_IM_BOX, "1020");
                    box.setBoxNo(boxNo);
                }
                busiImBoxService.save(box);
                if (wmsCheckUtil.getIsPrintChaiXiangBox(taskIm1.getLinkType())) {
                    isPrint = stock.getStackNo() + "," + box.getBoxNo();
                }
            }

            if (StringUtils.isBlank(boxNo)) {
                boxNo = stock.getStackNo();
            }
            // 部分类型不生成下一个任务
            if (wmsCheckUtil.getIsGenTaskByType(taskIm1.getLinkType())) {
                long start8 = System.currentTimeMillis();
                busiTaskImService.generateTaskXbShangjia(boxNo, taskIm1);
                long end6 = System.currentTimeMillis();
                log.info("下架IO耗时8:{} 单号:{}", end6 - start8, taskIm1.getId());
            }
        }
        return isPrint;
    }

    public void updateStock(BusiStockWv stockWv, BigDecimal big, String boxNo, String type, String taskNo) {
        // 插入负库存
        BusiStock fkc = new BusiStock();
        BeanUtils.copyProperties(stockWv, fkc);
        fkc.setStockNum(big.negate());
        fkc.setUseableNum(big.negate());
        busiStockService.save(fkc);
        if (CommonConstantLW.BUSI_STOCK_TYPE_LP.equals(stockWv.getStorageType())) {
            log.info("任务单号:{} 下架释放库存开始", taskNo);
            BigDecimal big1 = big;
            String useType = stockWv.getUseType();
            // 将对应占用库存转为良品
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.ne(BusiStockWv::getStackNo, stockWv.getStackNo());
            qwStockWv.eq(BusiStockWv::getMaterialCode, stockWv.getMaterialCode());

            String xiajiacheck = dictService.getTextByCode("BusiXijiaConfig", "xiajiacheck");
            String kucunTypeCheck = "0";
            String batchCheck = "1";
            String chuweiCheck = "1";
            String supCheck = "1";
            String binCheck = "0";
            try {
                String[] split = xiajiacheck.split(",");
                kucunTypeCheck = split[0];
                batchCheck = split[1];
                chuweiCheck = split[2];
                supCheck = split[3];
                binCheck = split[4];
            } catch (Exception e) {
            }
            if ("1".equals(supCheck)) {
                if (StringUtils.isNotBlank(stockWv.getSupplierCode())) {
                    qwStockWv.eq(BusiStockWv::getSupplierCode, stockWv.getSupplierCode());
                } else {
                    qwStockWv.and(new java.util.function.Consumer<LambdaQueryWrapper<BusiStockWv>>() {
                        @Override
                        public void accept(LambdaQueryWrapper<BusiStockWv> q) {
                            q.eq(BusiStockWv::getSupplierCode, "")
                                    .or().isNull(BusiStockWv::getSupplierCode);
                        }
                    });
                }
            }
            // 检查 Bin
            if ("1".equals(binCheck)) {
                if (StringUtils.isNotBlank(stockWv.getBinv())) {
                    qwStockWv.eq(BusiStockWv::getBinv, stockWv.getBinv());
                } else {
                    qwStockWv.and(new java.util.function.Consumer<LambdaQueryWrapper<BusiStockWv>>() {
                        @Override
                        public void accept(LambdaQueryWrapper<BusiStockWv> q) {
                            q.eq(BusiStockWv::getBinv, "")
                                    .or().isNull(BusiStockWv::getBinv);
                        }
                    });
                }
            }
            // 检查储位
            if ("1".equals(chuweiCheck)) {
                qwStockWv.eq(BusiStockWv::getStorageCode, stockWv.getStorageCode());
            }
            // 检查批次
            if ("1".equals(batchCheck)) {
                if (StringUtils.isNotBlank(stockWv.getImBatchNo())) {
                    qwStockWv.eq(BusiStockWv::getImBatchNo, stockWv.getImBatchNo());
                } else {
                    qwStockWv.and(new java.util.function.Consumer<LambdaQueryWrapper<BusiStockWv>>() {
                        @Override
                        public void accept(LambdaQueryWrapper<BusiStockWv> q) {
                            q.eq(BusiStockWv::getImBatchNo, "")
                                    .or().isNull(BusiStockWv::getImBatchNo);
                        }
                    });
                }
            }
            // 检查特殊库存
            if ("1".equals(kucunTypeCheck)) {
                String finalUseType = useType; // 创建 final 副本用于匿名内部类
                if (StringUtils.isNotBlank(finalUseType)) {
                    finalUseType = finalUseType.toUpperCase();
                }
                if (StringUtils.isBlank(finalUseType) || "Z".equalsIgnoreCase(finalUseType)) {
                    qwStockWv.and(new java.util.function.Consumer<LambdaQueryWrapper<BusiStockWv>>() {
                        @Override
                        public void accept(LambdaQueryWrapper<BusiStockWv> q) {
                            q.eq(BusiStockWv::getUseType, "")
                                    .or().isNull(BusiStockWv::getUseType)
                                    .or().eq(BusiStockWv::getUseType, "Z");
                        }
                    });
                } else {
                    qwStockWv.eq(BusiStockWv::getUseType, finalUseType);
                }
            }
            qwStockWv.eq(BusiStockWv::getStorageType, CommonConstantLW.BUSI_STOCK_TYPE_ZY);
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            qwStockWv.ne(BusiStockWv::getStorageCode, "");
            qwStockWv.isNotNull(BusiStockWv::getStorageCode);
            qwStockWv.eq(BusiStockWv::getWarehouseCode, stockWv.getWarehouseCode());
            long start10 = System.currentTimeMillis();
            List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
            long end10 = System.currentTimeMillis();
            log.info("下架IO耗时10:{} 任务id:{}", end10 - start10, taskNo);
            if (list != null && list.size() > 0) {
                for (BusiStockWv taskStock : list) {
                    BigDecimal stockNum = taskStock.getStockNum();
                    if (stockNum.compareTo(big1) >= 0) {
                        BusiStock taskFkc = new BusiStock();
                        BeanUtils.copyProperties(taskStock, taskFkc);
                        taskFkc.setStockNum(big1.negate());
                        taskFkc.setUseableNum(big1.negate());
                        taskFkc.setAttr1("任务单号:" + taskNo + " 下架释放库存:" + big1.negate());
                        busiStockService.save(taskFkc);
                        BusiStock taskZkc = new BusiStock();
                        BeanUtils.copyProperties(taskStock, taskZkc);
                        taskZkc.setStorageType(CommonConstantLW.BUSI_STOCK_TYPE_LP);
                        taskZkc.setStockNum(big1);
                        taskZkc.setUseableNum(big1);
                        taskZkc.setAttr1("任务单号:" + taskNo + " 下架释放库存:" + big1);
                        String stockNo = WmsStockUtil.getUniqueNo(taskZkc);
                        taskZkc.setUniqueNo(stockNo);
                        busiStockService.save(taskZkc);
                        big1 = BigDecimal.ZERO;
                    } else {
                        BusiStock taskFkc = new BusiStock();
                        BeanUtils.copyProperties(taskStock, taskFkc);
                        taskFkc.setStockNum(stockNum.negate());
                        taskFkc.setUseableNum(stockNum.negate());
                        taskFkc.setAttr1("任务单号:" + taskNo + " 下架释放库存:" + stockNum.negate());
                        busiStockService.save(taskFkc);
                        BusiStock taskZkc = new BusiStock();
                        BeanUtils.copyProperties(taskStock, taskZkc);
                        taskZkc.setStorageType(CommonConstantLW.BUSI_STOCK_TYPE_LP);
                        taskZkc.setStockNum(stockNum);
                        taskZkc.setUseableNum(stockNum);
                        taskZkc.setAttr1("任务单号:" + taskNo + " 下架释放库存:" + stockNum);
                        String stockNo = WmsStockUtil.getUniqueNo(taskZkc);
                        taskZkc.setUniqueNo(stockNo);
                        busiStockService.save(taskZkc);
                        big1 = big1.subtract(stockNum);
                    }
                    if (big1.compareTo(BigDecimal.ZERO) == 0) {
                        break;
                    }
                }
            } else {
                log.info("任务单号:{} 下架释放库存未找到可释放库存！", taskNo);
            }
            log.info("任务单号:{} 下架应释放库存:{} 下架实际释放库存:{}", taskNo, big, big.subtract(big1));
        }
        // 部分类型不插入下架库存
        if (wmsCheckUtil.getIsGenTaskByType(type)) {
            // 插入下架库存
            BusiStock xjkc = new BusiStock();
            BeanUtils.copyProperties(stockWv, xjkc);
            xjkc.setStorageCode("");
            xjkc.setStockNum(big);
            xjkc.setUseableNum(big);
            if (StringUtils.isNotBlank(boxNo)) {
                xjkc.setStackNo(boxNo);
            }
            xjkc.setStorageType(CommonConstantLW.BUSI_STOCK_TYPE_ZY);
            String stockNo = WmsStockUtil.getUniqueNo(xjkc);
            xjkc.setUniqueNo(stockNo);
            busiStockService.save(xjkc);
        }
    }

    public void updateStockSx(BusiStockWv stockWv, BigDecimal big, String boxNo, String type, String taskNo, String binNo) {
        // 插入负库存
        BusiStock fkc = new BusiStock();
        BeanUtils.copyProperties(stockWv, fkc);
        fkc.setStockNum(big.negate());
        fkc.setUseableNum(big.negate());
        busiStockService.save(fkc);
        if (CommonConstantLW.BUSI_STOCK_TYPE_LP.equals(stockWv.getStorageType())) {
            log.info("任务单号:{} 下架释放库存开始", taskNo);
            BigDecimal big1 = big;
            String useType = stockWv.getUseType();
            // 将对应占用库存转为良品
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.ne(BusiStockWv::getStackNo, stockWv.getStackNo());
            qwStockWv.eq(BusiStockWv::getMaterialCode, stockWv.getMaterialCode());

            String xiajiacheck = dictService.getTextByCode("BusiXijiaConfig", "xiajiacheck");
            String kucunTypeCheck = "0";
            String batchCheck = "1";
            String chuweiCheck = "1";
            String supCheck = "1";
            String binCheck = "0";
            try {
                String[] split = xiajiacheck.split(",");
                kucunTypeCheck = split[0];
                batchCheck = split[1];
                chuweiCheck = split[2];
                supCheck = split[3];
                binCheck = split[4];
            } catch (Exception e) {
            }
            if ("1".equals(supCheck)) {
                if (StringUtils.isNotBlank(stockWv.getSupplierCode())) {
                    qwStockWv.eq(BusiStockWv::getSupplierCode, stockWv.getSupplierCode());
                } else {
                    qwStockWv.and(new java.util.function.Consumer<LambdaQueryWrapper<BusiStockWv>>() {
                        @Override
                        public void accept(LambdaQueryWrapper<BusiStockWv> q) {
                            q.eq(BusiStockWv::getSupplierCode, "")
                                    .or().isNull(BusiStockWv::getSupplierCode);
                        }
                    });
                }
            }
            // 检查 Bin
            if ("1".equals(binCheck)) {
                if (StringUtils.isNotBlank(stockWv.getBinv())) {
                    qwStockWv.eq(BusiStockWv::getBinv, stockWv.getBinv());
                } else {
                    qwStockWv.and(new java.util.function.Consumer<LambdaQueryWrapper<BusiStockWv>>() {
                        @Override
                        public void accept(LambdaQueryWrapper<BusiStockWv> q) {
                            q.eq(BusiStockWv::getBinv, "")
                                    .or().isNull(BusiStockWv::getBinv);
                        }
                    });
                }
            }
            // 检查储位
            if ("1".equals(chuweiCheck)) {
                qwStockWv.eq(BusiStockWv::getStorageCode, stockWv.getStorageCode());
            }
            // 检查批次
            if ("1".equals(batchCheck)) {
                if (StringUtils.isNotBlank(stockWv.getImBatchNo())) {
                    qwStockWv.eq(BusiStockWv::getImBatchNo, stockWv.getImBatchNo());
                } else {
                    qwStockWv.and(new java.util.function.Consumer<LambdaQueryWrapper<BusiStockWv>>() {
                        @Override
                        public void accept(LambdaQueryWrapper<BusiStockWv> q) {
                            q.eq(BusiStockWv::getImBatchNo, "")
                                    .or().isNull(BusiStockWv::getImBatchNo);
                        }
                    });
                }
            }
            // 检查特殊库存
            if ("1".equals(kucunTypeCheck)) {
                String finalUseType = useType; // 创建 final 副本用于匿名内部类
                if (StringUtils.isNotBlank(finalUseType)) {
                    finalUseType = finalUseType.toUpperCase();
                }
                if (StringUtils.isBlank(finalUseType) || "Z".equalsIgnoreCase(finalUseType)) {
                    qwStockWv.and(new java.util.function.Consumer<LambdaQueryWrapper<BusiStockWv>>() {
                        @Override
                        public void accept(LambdaQueryWrapper<BusiStockWv> q) {
                            q.eq(BusiStockWv::getUseType, "")
                                    .or().isNull(BusiStockWv::getUseType)
                                    .or().eq(BusiStockWv::getUseType, "Z");
                        }
                    });
                } else {
                    qwStockWv.eq(BusiStockWv::getUseType, finalUseType);
                }
            }
            qwStockWv.eq(BusiStockWv::getStorageType, CommonConstantLW.BUSI_STOCK_TYPE_ZY);
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            qwStockWv.ne(BusiStockWv::getStorageCode, "");
            qwStockWv.isNotNull(BusiStockWv::getStorageCode);
            qwStockWv.eq(BusiStockWv::getWarehouseCode, stockWv.getWarehouseCode());
            long start10 = System.currentTimeMillis();
            List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
            long end10 = System.currentTimeMillis();
            log.info("下架IO耗时10:{} 任务id:{}", end10 - start10, taskNo);
            if (list != null && list.size() > 0) {
                for (BusiStockWv taskStock : list) {
                    BigDecimal stockNum = taskStock.getStockNum();
                    if (stockNum.compareTo(big1) >= 0) {
                        BusiStock taskFkc = new BusiStock();
                        BeanUtils.copyProperties(taskStock, taskFkc);
                        taskFkc.setStockNum(big1.negate());
                        taskFkc.setUseableNum(big1.negate());
                        taskFkc.setAttr1("任务单号:" + taskNo + " 下架释放库存:" + big1.negate());
                        busiStockService.save(taskFkc);
                        BusiStock taskZkc = new BusiStock();
                        BeanUtils.copyProperties(taskStock, taskZkc);
                        taskZkc.setStorageType(CommonConstantLW.BUSI_STOCK_TYPE_LP);
                        taskZkc.setStockNum(big1);
                        taskZkc.setUseableNum(big1);
                        taskZkc.setAttr1("任务单号:" + taskNo + " 下架释放库存:" + big1);
                        String stockNo = WmsStockUtil.getUniqueNo(taskZkc);
                        taskZkc.setUniqueNo(stockNo);
                        busiStockService.save(taskZkc);
                        big1 = BigDecimal.ZERO;
                    } else {
                        BusiStock taskFkc = new BusiStock();
                        BeanUtils.copyProperties(taskStock, taskFkc);
                        taskFkc.setStockNum(stockNum.negate());
                        taskFkc.setUseableNum(stockNum.negate());
                        taskFkc.setAttr1("任务单号:" + taskNo + " 下架释放库存:" + stockNum.negate());
                        busiStockService.save(taskFkc);
                        BusiStock taskZkc = new BusiStock();
                        BeanUtils.copyProperties(taskStock, taskZkc);
                        taskZkc.setStorageType(CommonConstantLW.BUSI_STOCK_TYPE_LP);
                        taskZkc.setStockNum(stockNum);
                        taskZkc.setUseableNum(stockNum);
                        taskZkc.setAttr1("任务单号:" + taskNo + " 下架释放库存:" + stockNum);
                        String stockNo = WmsStockUtil.getUniqueNo(taskZkc);
                        taskZkc.setUniqueNo(stockNo);
                        busiStockService.save(taskZkc);
                        big1 = big1.subtract(stockNum);
                    }
                    if (big1.compareTo(BigDecimal.ZERO) == 0) {
                        break;
                    }
                }
            } else {
                log.info("任务单号:{} 下架释放库存未找到可释放库存！", taskNo);
            }
            log.info("任务单号:{} 下架应释放库存:{} 下架实际释放库存:{}", taskNo, big, big.subtract(big1));
        }
        // 部分类型不插入下架库存
        if (wmsCheckUtil.getIsGenTaskByType(type)) {
            // 插入下架库存
            BusiStock xjkc = new BusiStock();
            BeanUtils.copyProperties(stockWv, xjkc);
            xjkc.setStorageCode("");
            xjkc.setStockNum(big);
            xjkc.setUseableNum(big);
            if (StringUtils.isNotBlank(boxNo)) {
                xjkc.setStackNo(boxNo);
            }

            BaseBin baseBin = baseBinService.getByBinNoOrRfid(binNo, stockWv.getWarehouseCode());
            if (baseBin != null) {
                xjkc.setStorageCode(baseBin.getBinNo());
            }
            LambdaQueryWrapper<ConfStorType> wrapper2 = new LambdaQueryWrapper<>();
            wrapper2.eq(ConfStorType::getStorTypeNo, baseBin.getGoodsStorTypeNo());
            ConfStorType confStorType = confStorTypeService.getOne(wrapper2, false);
            if (confStorType != null) {
                xjkc.setStorTypeNo(confStorType.getStorTypeNo());
                xjkc.setStorTypeName(confStorType.getStorTypeName());
            }
            xjkc.setStorageType(CommonConstantLW.BUSI_STOCK_TYPE_ZY);
            String stockNo = WmsStockUtil.getUniqueNo(xjkc);
            xjkc.setUniqueNo(stockNo);
            busiStockService.save(xjkc);
        }
    }


    /**
     * 上架
     *
     * @param apiEntity
     */
    public void shangjia(ApiEntity apiEntity) throws InvocationTargetException, IllegalAccessException {
        String query03 = apiEntity.getQuery03(); // 目标仓位
        String query27 = apiEntity.getQuery27(); // 箱号
        String query30 = apiEntity.getQuery30();
        if (CommonConstantLW.TASK_JIANYAN_QR.equals(query30)) {
            String[] split = query27.split(",");
            for (String s : split) {
                String key = "wms:shangjia:" + s;
                RLock lock = redissonClient.getLock(key);
                try {
                    // 获取锁
                    boolean b = lock.tryLock(0, 60, TimeUnit.SECONDS);
                    if (b) {
                        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                        qwTaskIm.eq(BusiTaskIm::getTaskType, TASK_TYPE_SHANGJIA);
                        qwTaskIm.eq(BusiTaskIm::getStackNo, s);
                        qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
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
                                //增加异步调用S
                                Subject subject = SecurityUtils.getSubject();
                                LoginUser login = (LoginUser) subject.getPrincipal();
                                executor.execute(new Runnable() {
                                    @Override
                                    public void run() {
                                        try {
                                            ThreadContext.bind(subject);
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
                                                            busiTaskImService.BatchOpTaskType(om.getOmNo(), username, TASK_TYPE_FALIAO);
                                                        }
                                                    }
                                                }
                                            }
                                        } catch (Exception e) {
                                            log.info("执行产成品上架后原材料扣料下架方法错误", e);
                                        }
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
     * 集配
     *
     * @param apiEntity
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
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            List<BusiTaskIm> taskIms = busiTaskImService.list(qwTaskIm);
            for (BusiTaskIm taskIm : taskIms) {
                // 完成集配任务转移库存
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
                // 更新库存信息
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
     * 松下集配
     *
     * @param apiEntity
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
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            synchronized (this) {
                List<BusiTaskIm> taskIms = busiTaskImService.list(qwTaskIm);

                if (StringUtil.isNotEmpty(query29)) {
                    LambdaQueryWrapper<BusiTaskIm> qwTaskIm2 = new LambdaQueryWrapper<>();
                    qwTaskIm2.eq(BusiTaskIm::getTaskType, TASK_TYPE_FALIAO);
                    qwTaskIm2.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
                    qwTaskIm2.in(BusiTaskIm::getStackNo, stackNos);
                    List<BusiTaskIm> taskIms2 = busiTaskImService.list(qwTaskIm2);
                    if (CollectionUtil.isNotEmpty(taskIms2)) {
                        for (BusiTaskIm busiTaskIm : taskIms2) {
                            busiTaskIm.setDealStatus("TH");
                        }
                        busiTaskImService.updateBatchById(taskIms2);
                    }

                    LambdaQueryWrapper<BusiTaskImHis> qwTaskImHis = new LambdaQueryWrapper<>();
                    qwTaskImHis.eq(BusiTaskImHis::getTaskType, TASK_TYPE_FALIAO);
                    qwTaskImHis.eq(BusiTaskImHis::getTaskStatus, TASK_STATUS_YWC);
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
                    // 完成集配任务转移库存1733771209900056577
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
                    // 更新库存信息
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
//                    if ()
                    busiStockService.stockYD(stackNo, taskIm.getLinkNo(), bin.getBinNo(), query15);
                }
            }
        }
    }


    public String checkworkno(String workNo, LoginUser login) {
        String message = "";
        String checkProduceStatus = dictService.getTextByCode("BusiImBoxConfig", "CheckProduceStatus");
        String checkProduceDate = dictService.getTextByCode("BusiImBoxConfig", "checkProduceDate");
        if ("1".equals(checkProduceStatus)) {
            BusiWork busiWorks = busiWorkService.lambdaQuery().eq(BusiWork::getWorkNo, workNo).one();
            if (busiWorks != null) {
                if (!"未完成".equals(busiWorks.getStatus())) {
                    message = String.format("T001(109):%s：生产订单状态不是未完成", workNo);
                }
                if ("1".equals(checkProduceDate)) {
                    String nowYYYYMM = DateUtils.getDate("yyyy-MM");
                    String orderYYYYMM = "";
                    try {
                        if (StringUtil.isNotEmpty(busiWorks.getPlanTime())) {
                            orderYYYYMM = DateUtils.date2Str(busiWorks.getPlanTime(), DateUtils.yyyyMM.get());
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    if (!nowYYYYMM.equals(orderYYYYMM)) {
                        message = String.format("T001(110):%s：生产订单开始月份和当前月份不等,或订单未同步%s,%s", workNo,nowYYYYMM,orderYYYYMM);
                    }

                }
            } else {
                message = String.format("T001(111):%s：生产订单不存在于wms，请在SAP中推送", workNo);

            }
        }
        return message;
    }

    public String checkwhNoauth(String whNo, LoginUser login, String opType) {
        String message = "";
        if (StringUtil.isEmpty(opType)) {
            if (StringUtil.isEmpty(login.getWarehouseCodes()) || !login.getWarehouseCodes().contains(whNo)) {
                message = "T001(112):该用户暂无操作权限,请检查人员主数据是否进行了仓库绑定 n";
                return message;
            }
        } else {
            // 供应商数据权限使用 start
            LambdaQueryWrapper<BaseUserConf> qwUser1 = new LambdaQueryWrapper<>();
            qwUser1.eq(BaseUserConf::getUserNo, login.getUsername());
            qwUser1.eq(BaseUserConf::getConfItemType, CommonConstant.USER_CONF_TYPE_DATA_AUTH); // dataAuth
            List<BaseUserConf> baseUserConfList = baseUserConfService.list(qwUser1);
            if (CollectionUtils.isEmpty(baseUserConfList)) {
                message = "T001(113):该用户暂无操作权限,请检查人员主数据是否进行了仓库绑定 0";
                return message;
            }
            Boolean authCHeck = false;
            for (BaseUserConf baseUserConf : baseUserConfList) {
                if (!StringUtil.isEmpty(baseUserConf.getConfItem()) && baseUserConf.getConfItem().contains(opType)) {
                    if (StringUtil.isEmpty(baseUserConf.getWarehouseCode()) || !baseUserConf.getWarehouseCode().contains(whNo)) {
                        message = String.format("T001(114):%s：该用户:对仓库：%s暂无:%s操作权限,请检查人员主数据是否进行了仓库绑定 1", login.getUsername(),whNo,opType);
                        authCHeck = true;
                    }
                    return message;
                }
            }
            if (!authCHeck) {
                for (BaseUserConf baseUserConf : baseUserConfList) {
                    if (StringUtil.isEmpty(baseUserConf.getConfItem())) {
                        if (StringUtil.isEmpty(baseUserConf.getWarehouseCode()) || !baseUserConf.getWarehouseCode().contains(whNo)) {
                            message = String.format("T001(115):%s：该用户:对仓库：%s暂无操作权限,请检查人员主数据是否进行了仓库绑定 2", login.getUsername(),whNo);
                            authCHeck = true;
                        }
                        return message;
                    }
                }
            }
            if (!authCHeck) {
                message = String.format("T001(116):%s：该用户:对仓库：%s暂无:%s操作权限,请检查人员主数据是否进行了仓库绑定 3", login.getUsername(),whNo,opType);
                return message;
            }
        }

        return message;
    }

    /**
     * 期初盘点
     *
     * @param apiEntity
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
        String werks = apiEntity.getQuery12(); //工厂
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
        tuikubox.setFactory(werks);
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

    public void tl(ApiEntity apiEntity) {
        String procode = apiEntity.getQuery01(); // 投料工单
        String boxno = apiEntity.getQuery02(); // 箱号
        String xiangshu = apiEntity.getQuery03(); // 箱数  显示不保存
        String goodsno = apiEntity.getQuery04(); // 物料件号
        String goodsname = apiEntity.getQuery05(); // 物料名称
//        String rknum = apiEntity.getQuery06(); //入库数量
//        String ygnum = apiEntity.getQuery07(); //预估退料数量
        String num = apiEntity.getQuery06(); //退料数量
        String binno = apiEntity.getQuery09(); //储位

        //后面不显示，只是读出来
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
        String werks = apiEntity.getQuery12(); //工厂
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
                werks = one.getFactory(); //工厂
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
        tuiliaobox.setFactory(werks);
        tuiliaobox.setLgort(lgort);
        tuiliaobox.setRsnum(rsnum);
        tuiliaobox.setRspos(rspos);
        tuiliaobox.setDrbs(id);
//        tuiliaobox.setDrbs("tuiliao" + StringUtil.currentTimeMillis());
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

    public void touliao(ApiEntity apiEntity) {

        String procode = apiEntity.getQuery01(); // 投料工单
        System.out.println("工单" + procode);
        String boxno = apiEntity.getQuery02(); // 箱号
        System.out.println("箱号" + boxno);
        String num = apiEntity.getQuery06(); //投料数量
        System.out.println("投料数量" + num);


        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, boxno);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        List<BusiStockWv> liststcok = busiStockWvService.list(qwStockWv);
        BusiStockWv busiStockWv = liststcok.get(0);
        //后面不显示，只是读出来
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
                //数据字典默认启用 报错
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
        String werks = ""; //工厂
        String lgort = ""; //储位
        String whno = busiStockWv.getWarehouseCode(); //储位
        ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, whno).one();
        if (one != null) {
            werks = one.getFactory(); //工厂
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
        touliaobox.setFactory(werks);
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
     * 托盘绑定
     *
     * @param apiEntity
     */
    public void tpbd(ApiEntity apiEntity) {
        String id = apiEntity.getId(); // id
        String query11 = apiEntity.getQuery11(); // 托盘号
        BusiImBox box = busiImBoxService.getById(id);
        box.setStackNo(query11);
        busiImBoxService.updateById(box);

    }


    /**
     * 库存查询
     *
     * @param apiEntity
     */
    public void kccx(ApiEntity apiEntity) {
        String id = apiEntity.getId(); // id
        String query11 = apiEntity.getQuery11(); // 托盘号
        BusiStock stock = busiStockService.getById(id);
        stock.setStorageCode(query11);
    }


    /**
     * 序列号移动
     *
     * @param busiScanLogList 需要移动位置的序列号
     * @param toWZ            移动到哪个位置
     * @param toXB            移动到哪个叉板
     * @return
     */
    private String sxxuliehaoyidong(List<BusiScanLogWv> busiScanLogList, String toWZ, String toXB) {
        // 添加负的序列号
        long l = System.currentTimeMillis();
        log.info("sxxuliehaoyidong移动开始数量:{} 开始标记:{}", busiScanLogList.size(), l);
        List<BusiScanLog> saveList = new ArrayList<>();
        for (BusiScanLogWv busiscanlogwv : busiScanLogList) {
            BusiScanLog busiScanLog = new BusiScanLog();
            BeanUtils.copyProperties(busiscanlogwv, busiScanLog);

            BusiScanLog negateLog = new BusiScanLog();
            BeanUtils.copyProperties(busiScanLog, negateLog);
            BigDecimal negate = new BigDecimal(1).negate();
            if (StringUtil.isNotEmpty(busiScanLog.getAttr5())) {
                negate = new BigDecimal(busiScanLog.getAttr5()).negate().setScale(3, RoundingMode.UP);
            }
            negateLog.setAttr5(negate.toString());
            negateLog.setId(null);
            negateLog.setCreateBy(null);
            negateLog.setCreateTime(null);
            negateLog.setUpdateBy(null);
            negateLog.setUpdateTime(null);
            saveList.add(negateLog);
        }
        // 添加正数序列号
        for (BusiScanLogWv busiscanlogwv : busiScanLogList) {
            BusiScanLog busiScanLog = new BusiScanLog();
            BeanUtils.copyProperties(busiscanlogwv, busiScanLog);

            BusiScanLog Log = new BusiScanLog();
            BeanUtils.copyProperties(busiScanLog, Log);
            Log.setId(null);
            Log.setCreateBy(null);
            Log.setCreateTime(null);
            Log.setUpdateBy(null);
            Log.setUpdateTime(null);
            if (StringUtil.isNotEmpty(toXB)) {
                Log.setLinkNo(toXB);
            }
            Log.setMarkType(toWZ);
            saveList.add(Log);
        }
        busiScanLogService.saveBatch(saveList);
        log.info("sxxuliehaoyidong移动结束保存条数:{} 结束标记:{}", saveList.size(), l);
        return "";
    }


    private String sxxuliehaoyidong3(List<BusiScanLogWv> busiScanLogList, String toWZ, String toXB) {
        // 添加负的序列号
        long l = System.currentTimeMillis();
        log.info("sxxuliehaoyidong移动开始数量:{} 开始标记:{}", busiScanLogList.size(), l);
        List<BusiScanLog> saveList = new ArrayList<>();
        for (BusiScanLogWv busiscanlogwv : busiScanLogList) {
            BusiScanLog busiScanLog = new BusiScanLog();
            BeanUtils.copyProperties(busiscanlogwv, busiScanLog);

            BusiScanLog negateLog = new BusiScanLog();
            BeanUtils.copyProperties(busiScanLog, negateLog);
            BigDecimal negate = new BigDecimal(1).negate();
            if (StringUtil.isNotEmpty(busiScanLog.getAttr5())) {
                negate = new BigDecimal(busiScanLog.getAttr5()).negate().setScale(3, RoundingMode.UP);
            }
            negateLog.setAttr5(negate.toString());
            negateLog.setId(null);
            negateLog.setCreateBy(null);
            negateLog.setCreateTime(null);
            negateLog.setUpdateBy(null);
            negateLog.setUpdateTime(null);
            saveList.add(negateLog);
        }
        busiScanLogService.saveBatch(saveList);
        log.info("sxxuliehaoyidong移动结束保存条数:{} 结束标记:{}", saveList.size(), l);
        return "";
    }

    /**
     * 序列号添加--不添加负数库存
     *
     * @param busiScanLogList 需要移动位置的序列号
     * @param toWZ            移动到哪个位置
     * @return
     */
    private String sxxuliehaoyidong2(List<BusiScanLogWv> busiScanLogList, String toWZ) {
        // 添加负的序列号
        long l = System.currentTimeMillis();
        log.info("sxxuliehaoyidong移动开始数量:{} 开始标记:{}", busiScanLogList.size(), l);
        List<BusiScanLog> saveList = new ArrayList<>();
        // 添加正数序列号
        for (BusiScanLogWv busiscanlogwv : busiScanLogList) {
            BusiScanLog busiScanLog = new BusiScanLog();
            BeanUtils.copyProperties(busiscanlogwv, busiScanLog);
            BusiScanLog Log = new BusiScanLog();
            BeanUtils.copyProperties(busiScanLog, Log);
            Log.setId(null);
            Log.setCreateBy(null);
            Log.setCreateTime(null);
            Log.setUpdateBy(null);
            Log.setUpdateTime(null);
            Log.setMarkType(toWZ);
            saveList.add(Log);
        }
        busiScanLogService.saveBatch(saveList);
        log.info("sxxuliehaoyidong移动结束保存条数:{} 结束标记:{}", saveList.size(), l);
        return "";
    }


    /**
     * FA仓库收货入库
     *
     * @param apiEntity
     * @return
     */
    private String snfasaomiaobaocun(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03();
        String query08 = apiEntity.getQuery08(); // 板号
        String query09 = apiEntity.getQuery09(); // 库位属性
        String query10 = apiEntity.getQuery10(); // 打印机IP
        String query11 = apiEntity.getQuery11(); // 单号


        if (StringUtil.isEmpty(query08)) {
            // 生成合板码
            ApiEntity banhaoapiEntity1 = new ApiEntity();
            banhaoapiEntity1.setQuery01(query02);
            String HBQr = sxLihuoshengchengbanhao(banhaoapiEntity1);
            // 打印
            ApiEntity Entity2 = new ApiEntity();
            Entity2.setQuery01(query02);
            Entity2.setListType("CHABANBIAOQIAN4");
            LocalDate printtoday = LocalDate.now();
            DateTimeFormatter printformatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
            String printdateStr = printtoday.format(printformatter);
            Entity2.setQuery04(printdateStr); //年月日
            Entity2.setQuery07(HBQr); // 叉板号
            Entity2.setQuery30(query10); // 打印机IP
            wmsPrintUtil.SXprintHttpOrTcp(Entity2);
            query08 = HBQr;
            System.out.println("板号：" + HBQr);
        }


        String[] split = query03.split(",");
        List<ApiEntity> data = new ArrayList<>();
        List<String> query04List = new ArrayList<>(); // 保存query04的值
        for (String s : split) {
            String[] split1 = s.split("-_");
            ApiEntity apiEntity1 = new ApiEntity();
            apiEntity1.setQuery02(query02); // 仓库
            apiEntity1.setQuery03(split1[0]); // SN
            apiEntity1.setQuery04(split1[1]); // SKU
            apiEntity1.setQuery05(split1[2]); // 物料名称
            apiEntity1.setQuery06(split1[3]); // 数量
            apiEntity1.setQuery07(split1[4]); // 单位
            apiEntity1.setQuery08(query08); // 板号
            apiEntity1.setQuery09(query08); // 传票
            if (StringUtils.isNotEmpty(query10)) {
                apiEntity1.setQuery10(split1[5]); // 批次
            }
            query04List.add(split1[1]);  //取出机种
            query04List.add(query08); //取出叉板号
            data.add(apiEntity1);
        }


        Map<String, List<ApiEntity>> collect = data.stream().collect(groupingBy(item -> item.getQuery04()));
        String strs = "";
        for (Map.Entry<String, List<ApiEntity>> mentry : collect.entrySet()) {
            if(StringUtils.isEmpty(strs)){
                strs = mentry. getKey();
            }else {
                strs = strs + "," + mentry.getKey();
            }
            List<String> qu01List = new ArrayList<>();
            for (ApiEntity datum : mentry.getValue()) {
                qu01List.add(datum.getQuery03() + "_-" + datum.getQuery04() + "_-" + datum.getQuery06() + "_-" + datum.getQuery10());
            }
            String join = String.join(",", qu01List);
            // 生成入库任务
            ApiEntity apiEntity1 = new ApiEntity();
            apiEntity1.setQuery01(CommonConstantLW.SN_SAO_MIAO_BAO_CUN);// 功能类型
            apiEntity1.setQuery02(query02); // 仓库
            apiEntity1.setQuery03(join);    // SN_-SKU_-数量
            apiEntity1.setQuery04(query08);    // 传票
            apiEntity1.setQuery05("");    // 包材
            apiEntity1.setQuery06("");    // 重量
            apiEntity1.setQuery07(query09);    // 库位属性
            apiEntity1.setQuery08(query10); // 打印机IP
            apiEntity1.setQuery09(""); // 板号
            apiEntity1.setQuery11("Y"); // 是否满板
            apiEntity1.setQuery12(query08); // 合板号
            saomiaobaocun(apiEntity1);
            // 完成入库任务
            ApiEntity apiEntity2 = new ApiEntity();
            apiEntity2.setQuery01(CommonConstantLW.SX_SHOU_HUO_FU_HE); // 功能类型
            apiEntity2.setQuery02(query02); // 仓库
            apiEntity2.setQuery03(mentry.getKey()); // SKU
            apiEntity2.setQuery04(query08); // 板号
            apiEntity2.setQuery05(query08); // 传票
            apiEntity2.setQuery06(query11); // 单号
            sxshouhuofuhe(apiEntity2);
            if (StringUtil.isNotEmpty(query11)) {
                LambdaQueryWrapper<BusiImInfo> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(BusiImInfo::getImNo, query11);
                queryWrapper.eq(BusiImInfo::getMaterialCode, mentry.getKey());
                List<BusiImInfo> one = busiImInfoService.list(queryWrapper);
                if (one != null) {
                    for (BusiImInfo busiImInfo : one) {
                        busiImInfo.setActNum(busiImInfo.getPlanNum());
                        busiImInfoService.updateById(busiImInfo);
                    }
                }
            } else {
                String firstValue = mentry.getValue().get(0).getQuery04();
                String banhao = query04List.get(1);
                try {
                    String str = query08.substring(0, 1);
                    String seqFlag = "";
                    seqFlag = sysDictService.queryDictTextByKey("MESFA", str);
                    if (seqFlag == "" || seqFlag == null) {
                        throw new JeecgBootException("T001(119):请配置数据字典");
                    }
                    Result<?> result = mesControllerl.cbewm(banhao, firstValue, seqFlag, null);
                } catch (Exception e) {
                    log.error("e: ", e);
                }
            }
            if (StringUtil.isNotEmpty(query11)) {
                LambdaQueryWrapper<BusiImInfo> queryWrapper2 = new LambdaQueryWrapper<>();
                queryWrapper2.eq(BusiImInfo::getImNo, query11);
                List<BusiImInfo> list = busiImInfoService.list(queryWrapper2);
                boolean io = true;
                for (BusiImInfo busiImInfo : list) {
                    if (busiImInfo.getActNum() != null) {
                        if (busiImInfo.getActNum().compareTo(busiImInfo.getPlanNum()) < 0) {
                            io = false;
                            break;
                        }
                    } else {
                        io = false;
                        break;
                    }
                }
                if (io) {
                    LambdaQueryWrapper<BusiIm> queryWrapper3 = new LambdaQueryWrapper<>();
                    queryWrapper3.eq(BusiIm::getImNo, query11);
                    BusiIm one1 = busiImService.getOne(queryWrapper3);
                    one1.setStatus("已完成");
                    busiImService.updateById(one1);
                }
            }

        }
        if(StringUtils.isNotEmpty(strs)){
            LambdaQueryWrapper<BusiImBox> busiImBoxLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiImBoxLambdaQueryWrapper.eq(BusiImBox::getCharg,query08);
            busiImBoxLambdaQueryWrapper.eq(BusiImBox::getAttr1,CommonConstantLW.SX_SHANG_JIA_QU);
            busiImBoxLambdaQueryWrapper.in(BusiImBox::getMaterialCode,Arrays.asList(strs.split(",")));
            List<BusiImBox> list = busiImBoxService.list(busiImBoxLambdaQueryWrapper);
            if(CollectionUtil.isNotEmpty(list)){
                try {
                    Result<?> result = lwPushItemService.postDataTosxSapFAshouhuo(query08, "CYshouhuo", null, null, null,list);
                } catch (Exception e) {
                    log.error("e: ", e);
                }
            }
        }
        return "";
    }

    /**
     * 序列号保存，箱码保存
     *
     * @param apiEntity
     * @return
     */
    private String saomiaobaocun(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01(); // 功能类型
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // SN_-SKU_-数量
        String query04 = apiEntity.getQuery04(); // 传票
        String query05 = apiEntity.getQuery05(); // 包材
        String query06 = apiEntity.getQuery06(); // 重量
        String query07 = apiEntity.getQuery07(); // 库位属性
        String query08 = apiEntity.getQuery08(); // 打印机IP
        String query09 = apiEntity.getQuery09(); // 板号
        String query10 = apiEntity.getQuery10(); // GM-A板信息
        String query11 = apiEntity.getQuery11(); // 是否满板
        String query12 = apiEntity.getQuery12(); // 合板号
        String query13 = apiEntity.getQuery13(); // 是否使用退回板号
        //传票不能超出七位
        if (!query02.equals("PMZ")) {
            if (query04.length() > 7) {
                throw new JeecgBootException(String.format("T001(120):传票不能超出七位:%s", query04));
            }
        }


        // 查询物料
        String[] split = query03.split(",");
        String[] split1 = split[0].split("_-");
        BaseGoods goods = wmsGoodsUtil.getGoods(split1[1]);

        // 获取当前时间
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        String dateStr = today.format(formatter);
        if (StringUtil.isEmpty(query09)) {
            query09 = sxshengchengchaban(query11, dateStr, goods.getMaterialCode(), query02);
        }
        if (StringUtil.isNotEmpty(query13)) {
            LambdaQueryWrapper<BusiImBox> busiimboxquerywrapper = new LambdaQueryWrapper<>();
            busiimboxquerywrapper.eq(BusiImBox::getAttr1, CommonConstantLW.SX_RK_JIE_KUN_BL);
            busiimboxquerywrapper.eq(BusiImBox::getAttr2, CommonConstantLW.TASK_STATUS_WWC_EN);
            busiimboxquerywrapper.eq(BusiImBox::getBoxNo, query13);
            BusiImBox one = busiImBoxService.getOne(busiimboxquerywrapper);
            if (one != null) {
                one.setAttr2(CommonConstantLW.TASK_STATUS_YWC_EN);
                busiImBoxService.updateById(one);
            } else {
                throw new JeecgBootException(String.format("T001(121):查询不到:%s", query13));
            }
            query09 = query13;
        }
        // 保存序列号
        BigDecimal totality = new BigDecimal(0);
        for (String s : split) {
            String[] split2 = s.split("_-");
            BusiScanLog busiScanLog = new BusiScanLog();
            busiScanLog.setMarkType(CommonConstantLW.SX_DAI_RU_KU_QU); // 位置
            busiScanLog.setLinkNo(query09); // 板号
            busiScanLog.setMarkNo(split2[0]); // SN
            busiScanLog.setAttr2(query06); // 重量
            busiScanLog.setAttr3(query02); // 仓库
            busiScanLog.setAttr4(split2[1]); // SKU
            busiScanLog.setAttr5(split2[2]); // 数量
            busiScanLog.setMacId(split2[3]); // 数量
            busiScanLog.setOperResult(query10); // GM-A板信息
            totality = totality.add(new BigDecimal(split2[2]));
            busiScanLogService.save(busiScanLog);
        }
        // 保存数据到箱码表
        BusiImBox tuiliaobox = new BusiImBox();
        tuiliaobox.setBoxNo(query09); // 板号
        if (StringUtil.isNotEmpty(query12)) {
            tuiliaobox.setCharg(query12); // 批次号
            tuiliaobox.setStackNo(query12); // 合板号
        } else {
            tuiliaobox.setCharg(query09); // 批次号
            tuiliaobox.setStackNo(query09);// 合板号
            // 开始打印叉板标签
            ApiEntity printApiEntity1 = new ApiEntity();
            // 查询机种关联物料
            LambdaQueryWrapper<LwCusWlData> lwcuswldatawrapper = new LambdaQueryWrapper<>();
            lwcuswldatawrapper.eq(LwCusWlData::getMatnr, goods.getMaterialCode());
            lwcuswldatawrapper.eq(LwCusWlData::getQuery10, "KHGLJZ");
            List<LwCusWlData> list = lwCusWlDataService.list(lwcuswldatawrapper);
            String kh = " ";
            String LC = " ";
            String mb = "CHABANBIAOQIAN";
            String query021 = "";
            if (CollectionUtil.isNotEmpty(list)) {
                LwCusWlData lwCusWlData = list.get(0);
                query021 = lwCusWlData.getQuery03();
                LC = lwCusWlData.getQuery02();
                kh = lwCusWlData.getKunnr();
            }
            String substring = query09.substring(10, 14);
            Integer integer = new Integer(substring);
            LocalDate printtoday = LocalDate.now();
            DateTimeFormatter printformatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
            String printdateStr = printtoday.format(printformatter);
            printApiEntity1.setListType(mb + query021);
            printApiEntity1.setQuery01(kh); // 客户
            printApiEntity1.setQuery02(goods.getMaterialCode()); // 物料名
            printApiEntity1.setQuery03(String.valueOf(totality)); // 数量
            printApiEntity1.setQuery04(printdateStr); //年月日
            printApiEntity1.setQuery05(String.valueOf(integer)); // 叉板号
            printApiEntity1.setQuery06(LC); // 略称
            printApiEntity1.setQuery07(query09); // 叉板号
            printApiEntity1.setQuery30(query08); // 打印机IP
            wmsPrintUtil.SXprintHttpOrTcp(printApiEntity1);
            // 打印结束
        }
        tuiliaobox.setWarehouseCode(query02); // 仓库
        // 获取当前时间
        LocalDate today2 = LocalDate.now();
        DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String dateStr2 = today2.format(formatter2);
        tuiliaobox.setRkrq(dateStr2); // 入库日期
        tuiliaobox.setAttr1(query01); // 当前任务类型
        tuiliaobox.setAttr2(CommonConstantLW.TASK_STATUS_WWC_EN); // 任务状态
        tuiliaobox.setAttr3(query07); // 库位属性
        tuiliaobox.setBoxNum(totality); // 数量
        tuiliaobox.setMaterialCode(split1[1]); // SKU
        tuiliaobox.setMaterialName(goods.getMaterialName()); // 物料名称
        tuiliaobox.setUnit(goods.getBasicUnit()); // 单位
        tuiliaobox.setType(CommonConstantLW.TASK_TYPE_NARU); // 任务类型
        tuiliaobox.setLinkNo(query04); // 传票号
        tuiliaobox.setRspos(query05); // 包材
        busiImBoxService.save(tuiliaobox);

        // 进行扣除包材
        if (StringUtil.isNotEmpty(query05)) {
            ApiEntity baocaikouchuapientity1 = new ApiEntity();
            baocaikouchuapientity1.setQuery02(query02); // 仓库
            if (StringUtil.isNotEmpty(query12)) {
                baocaikouchuapientity1.setQuery03(query12); // 叉板
            } else {
                baocaikouchuapientity1.setQuery03(query09); // 叉板
            }
            baocaikouchuapientity1.setQuery04(goods.getMaterialCode()); // 物料件号
            baocaikouchuapientity1.setQuery07(String.valueOf(totality)); //
            baocaikouchuapientity1.setQuery08(query05); // 包材
            SXBaocaikouchu(baocaikouchuapientity1);
        }

        return query09;
    }


    /**
     * SX入库保存
     *
     * @param apiEntity
     * @return
     */
    private String sxshouhuofuhe(ApiEntity apiEntity) {
        String query01 = apiEntity.getQuery01(); // 功能类型
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // SKU
        String query04 = apiEntity.getQuery04(); // 板号
        String query05 = apiEntity.getQuery05(); // 传票
        String query06 = apiEntity.getQuery06(); // 传票
        LambdaQueryWrapper<BusiImBox> busiimboxquerywrapper = new LambdaQueryWrapper<>();
        busiimboxquerywrapper.eq(BusiImBox::getAttr1, CommonConstantLW.SN_SAO_MIAO_BAO_CUN);
        busiimboxquerywrapper.eq(BusiImBox::getWarehouseCode, query02);
        busiimboxquerywrapper.eq(BusiImBox::getMaterialCode, query03);
        busiimboxquerywrapper.eq(BusiImBox::getCharg, query04);
        busiimboxquerywrapper.eq(BusiImBox::getLinkNo, query05);
        busiimboxquerywrapper.eq(BusiImBox::getAttr2, "wwc");
        BusiImBox one = busiImBoxService.getOne(busiimboxquerywrapper);

        if (one != null) {
            BusiImBox busiimbox = new BusiImBox();
            BeanUtils.copyProperties(one, busiimbox);
            busiimbox.setAttr1(CommonConstantLW.SX_SHANG_JIA_QU);
            // 查询空仓位
//                String BinNo = sxchaxunkeyongchangwei(query02);
//                busiimbox.setBinNo(BinNo);

            busiimbox.setId(null);
            if(StringUtils.isNotBlank(query06)){
                busiimbox.setLinkNo(query06);
            }
            busiImBoxService.save(busiimbox);
            one.setAttr2(CommonConstantLW.TASK_STATUS_YWC_EN);
            busiImBoxService.updateById(one);

            // 序列号移动
            LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02);
            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, query03);
            BusiScanquerywrapper.eq(BusiScanLogWv::getLinkNo, one.getBoxNo());
            BusiScanquerywrapper.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_DAI_RU_KU_QU);
            List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
            if (CollectionUtil.isNotEmpty(BusiScanList)) {
                sxxuliehaoyidong(BusiScanList, CommonConstantLW.SX_SHANG_JIA_QU, "");
            }
            if (!"PMZ".equals(query02)) {
                try {
                    CompletableFuture.runAsync(() -> {
                        Result<?> result = lwPushItemService.postDataTosxSap(busiimbox.getStackNo(), busiimbox.getAttr1(), busiimbox.getAttr2(), null, null);
                    });
                } catch (Exception e) {
                    log.error("e: ", e);
                }
            }


        }
        return "";
    }

    /**
     * SX上架保存
     *
     * @param apiEntity
     * @return
     */
    private String sxshangjia(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 传票
        String query03 = apiEntity.getQuery03(); // 箱码
        String query04 = apiEntity.getQuery04(); // 仓库
        String query05 = apiEntity.getQuery05(); // 工厂
        String query06 = apiEntity.getQuery06(); // 库存地点
        String query07 = apiEntity.getQuery07(); // 入库日期
        String query12 = apiEntity.getQuery12(); // 目标仓位
        String query13 = apiEntity.getQuery13(); // 是否合板

        LambdaQueryWrapper<BaseBin> basebinwrapper = new LambdaQueryWrapper<>();
        basebinwrapper.eq(BaseBin::getWarehouseCode, query04);
        basebinwrapper.eq(BaseBin::getBinNo, query12);
        basebinwrapper.eq(BaseBin::getGoodsStorTypeNo, "300");
        BaseBin BinOne = baseBinService.getOne(basebinwrapper, false);
        if (BinOne == null) {
            throw new JeecgBootException(String.format("T001(122):%s查询不到:%s", query04,query12));
        }

        LambdaQueryWrapper<BusiImBox> busiimboxquery = new LambdaQueryWrapper<>();
        busiimboxquery.eq(BusiImBox::getCharg, query03);
        busiimboxquery.eq(BusiImBox::getWarehouseCode, query04);
        busiimboxquery.eq(BusiImBox::getAttr1, CommonConstantLW.SX_SHANG_JIA_QU);
        busiimboxquery.eq(BusiImBox::getAttr2, CommonConstantLW.TASK_STATUS_WWC_EN);
        List<BusiImBox> list3 = busiImBoxService.list(busiimboxquery);
        if (CollectionUtil.isEmpty(list3)) {
            throw new JeecgBootException("T001(123):查询不到任务");
        }
        if (!query04.equals("PMZ")) {
            BusiImBox busiImBox1 = list3.get(0);
            LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper2 = new LambdaQueryWrapper<>();
            BusiScanquerywrapper2.eq(BusiScanLogWv::getAttr3, query04);
            BusiScanquerywrapper2.eq(BusiScanLogWv::getAttr4, busiImBox1.getMaterialCode());
            BusiScanquerywrapper2.eq(BusiScanLogWv::getLinkNo, busiImBox1.getBoxNo());
            BusiScanquerywrapper2.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_SHANG_JIA_QU);
            BusiScanLogWv one1 = busiScanLogWvService.getOne(BusiScanquerywrapper2, false);
            if (Objects.isNull(one1)) {
                throw new JeecgBootException("T001(124):未找到对应序列号");
            }
            String cwzl = BinOne.getMaxWeight();
            BigDecimal valueBigcwzl = new BigDecimal(cwzl);
            if (StringUtils.isEmpty(one1.getAttr2())) {
                throw new JeecgBootException("T001(125):重量为空不允许上架,请先称重!");
            }
            String wlzl = one1.getAttr2();
            BigDecimal valueBigwlzl = new BigDecimal(wlzl);
            int comparisonResult = valueBigcwzl.compareTo(valueBigwlzl);
            if (comparisonResult <= 0) {
                throw new JeecgBootException("T001(126):仓位类型不匹配");
            }
        }
        if (StringUtil.isNotEmpty(query13)) {
            for (BusiImBox busiImBox2 : list3) {
                busiImBox2.setCharg(query13);
            }
        }
        for (BusiImBox busiImBox2 : list3) {
            List<BusiImBox> list = new ArrayList<>();
            BusiImBox busiImBox = new BusiImBox();
            busiImBox.setLinkNo(busiImBox2.getLinkNo()); // 关联单号
            busiImBox.setProcode(busiImBox2.getLinkNo()); // 生产订单
            busiImBox.setDrbs(busiImBox2.getId()); // 导入标识
            busiImBox.setBoxNo(busiImBox2.getBoxNo()); // 箱码
            busiImBox.setStackNo(busiImBox2.getCharg()); // 箱码
            busiImBox.setWarehouseCode(query04); // 仓库
            busiImBox.setFactory(query05); // 工厂
            busiImBox.setLgort(query06); // 库存地点
            busiImBox.setCharg(busiImBox2.getCharg()); // 批次号
            busiImBox.setRkrq(query07); // 入库日期
            busiImBox.setProcharg(query07); // 生产批次号
            busiImBox.setPdNum(busiImBox2.getBoxNum()); // 盘点数量
            busiImBox.setBoxNum(busiImBox2.getBoxNum()); // 箱数量
            busiImBox.setMaterialCode(busiImBox2.getMaterialCode()); // 物料件号
            busiImBox.setMaterialName(busiImBox2.getMaterialName()); // 物料名称
            busiImBox.setUnit(busiImBox2.getUnit()); // 物料单位
            busiImBox.setAttr3(busiImBox2.getAttr3()); // 库位属性
            busiImBox.setType("ruku");
            List<BaseSupply> list1 = baseSupplyService.list();
            busiImBox.setSupplierName(list1.get(0).getSupplyNo()); // 供应商名称
            list.add(busiImBox);
            wmsBusiboxUtil.importBox(list, busiImBox2.getBoxNo(), "");


            LambdaQueryWrapper<BusiImBox> busiimboxquerywrapper = new LambdaQueryWrapper<>();
            busiimboxquerywrapper.eq(BusiImBox::getAttr1, CommonConstantLW.SX_SHANG_JIA_QU);
            busiimboxquerywrapper.eq(BusiImBox::getAttr2, CommonConstantLW.TASK_STATUS_WWC_EN);
            busiimboxquerywrapper.eq(BusiImBox::getWarehouseCode, query04);
            busiimboxquerywrapper.eq(BusiImBox::getMaterialCode, busiImBox2.getMaterialCode());
            busiimboxquerywrapper.eq(BusiImBox::getBoxNo, busiImBox2.getBoxNo());
            busiimboxquerywrapper.eq(BusiImBox::getLinkNo, busiImBox2.getLinkNo());
            BusiImBox one = busiImBoxService.getOne(busiimboxquerywrapper);
            if (one != null) {
                one.setAttr2(CommonConstantLW.TASK_STATUS_YWC_EN);
                busiImBoxService.updateById(one);
                // 序列号移动
                LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query04);
                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, busiImBox2.getMaterialCode());
                BusiScanquerywrapper.eq(BusiScanLogWv::getLinkNo, busiImBox2.getBoxNo());
                BusiScanquerywrapper.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_SHANG_JIA_QU);
                List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
                if (CollectionUtil.isNotEmpty(BusiScanList)) {
                    sxxuliehaoyidong(BusiScanList, CommonConstantLW.SX_GAO_JIA_QU, busiImBox2.getBoxNo());
                }
            }
            ApiEntity apiEntity1 = new ApiEntity();
            apiEntity1.setQuery03(query12); // 目标仓位
            apiEntity1.setQuery07(busiImBox2.getWarehouseCode()); // 仓库
            apiEntity1.setQuery27(busiImBox2.getBoxNo()); // 箱号
            apiEntity1.setQuery30(CommonConstantLW.TASK_JIANYAN_QR);
            try {
                shangjia(apiEntity1);
            } catch (InvocationTargetException | IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        if (query04.equals("PMZ")) {
            if(Integer.parseInt(BinOne.getMaxTray())  == 1){
                LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                qwStockWv.isNotNull(BusiStockWv::getStorageCode);
                qwStockWv.eq(BusiStockWv::getStorageCode, query12);
                qwStockWv.isNotNull(BusiStockWv::getStackNo);
                qwStockWv.ne(BusiStockWv::getStackNo,"");
                qwStockWv.eq(BusiStockWv::getStorageType,"lp");
                qwStockWv.gt(BusiStockWv::getStockNum, 0);
                List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
                if (CollectionUtil.isNotEmpty(list)){
                    Map<String, List<BusiStockWv>> collect = list.stream().collect(groupingBy(item -> item.getMaterialCode()));
                    for (Map.Entry<String, List<BusiStockWv>> mentry : collect.entrySet()) {
                        List<BusiStockWv> value = mentry.getValue();
                        String stackNo = value.get(0).getStackNo();
                        List<BusiScanLogWv> BusiScanLogWvLsit = new ArrayList<>();
                        for (BusiStockWv busiStockWv : value) {
                            LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
                            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query04);
                            BusiScanquerywrapper.eq(BusiScanLogWv::getLinkNo, busiStockWv.getStackNo());
                            BusiScanquerywrapper.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_GAO_JIA_QU);
                            List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
                            BusiScanLogWvLsit.addAll(BusiScanList);
                            BusiStockWv busiStockWv1 = new BusiStockWv();
                            BeanUtils.copyProperties(busiStockWv, busiStockWv1);
                            busiStockService.saveFkc(busiStockWv1, busiStockWv1.getStockNum(), null);

                            BusiStock stock = new BusiStock();
                            BeanUtils.copyProperties(busiStockWv1, stock);
                            stock.setStackNo(stackNo);
                            stock.setUniqueNo(WmsStockUtil.getUniqueNo(stock));
                            busiStockService.save(stock);
                        }
                        sxxuliehaoyidong(BusiScanLogWvLsit, CommonConstantLW.SX_GAO_JIA_QU, stackNo);
                    }
                }
            }
        }
        return "";
    }


    /**
     * sx查询仓库中空仓位
     *
     * @param query02 仓库
     * @return
     */
    private String sxchaxunkeyongchangwei(String query02) {
        // 库存
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getWarehouseCode, query02);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
        List<String> arr = new ArrayList<>();

        if (CollectionUtil.isNotEmpty(list)) {
            for (BusiStockWv busiStockWv : list) {
                if (StringUtil.isNotEmpty(busiStockWv.getStorageCode())) {
                    String storageCode = busiStockWv.getStorageCode();
                    arr.add(storageCode);
                }
            }
        }

        LambdaQueryWrapper<BusiImBox> BusiImBoxWv = new LambdaQueryWrapper<>();
        BusiImBoxWv.eq(BusiImBox::getWarehouseCode, query02);
        BusiImBoxWv.eq(BusiImBox::getAttr1, CommonConstantLW.SX_SHANG_JIA_QU);
        BusiImBoxWv.eq(BusiImBox::getAttr2, CommonConstantLW.TASK_STATUS_WWC_EN);
        List<BusiImBox> list2 = busiImBoxService.list(BusiImBoxWv);
        if (CollectionUtil.isNotEmpty(list2)) {
            for (BusiImBox busiStockWv : list2) {
                if (StringUtil.isNotEmpty(busiStockWv.getBinNo())) {
                    String storageCode = busiStockWv.getBinNo();
                    arr.add(storageCode);
                }
            }
        }

        LambdaQueryWrapper<BaseBin> basebinwrapper = new LambdaQueryWrapper<>();
        basebinwrapper.eq(BaseBin::getWarehouseCode, query02);
        if (CollectionUtil.isNotEmpty(arr)) {
            basebinwrapper.notIn(BaseBin::getBinNo, arr);
        }
        basebinwrapper.eq(BaseBin::getGoodsStorTypeNo, "300");
        BaseBin BinOne = baseBinService.getOne(basebinwrapper, false);
        return BinOne.getBinNo();
    }


    /**
     * sx生成唯一板号
     *
     * @param isFull  是否满板
     * @param imDate  入库日期
     * @param goodsid 物料号
     * @param whNo    仓库
     * @return
     */
    public String sxshengchengchaban(String isFull, String imDate, String goodsid, String whNo) {
        String str = "";
        if (isFull.equals("Y")) {
            str = "00";
        } else {
            str = "99";
        }
        if ("PMZ".equals(whNo)) {
            String xh = generateCodeUtil.generateGoodsNoSeq(str + goodsid, null, 4);
            str = str + xh + goodsid;
            return str;
        } else {
            LocalDate today = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
            String dateStr = today.format(formatter);
            str = str + dateStr;
            QueryWrapper<BusiImBox> querywrapper = new QueryWrapper<>();
            querywrapper.lambda().eq(BusiImBox::getWarehouseCode, whNo);

            LocalDate today2 = LocalDate.now();
            DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy-MM");
            String dateStr2 = today2.format(formatter2);
            querywrapper.lambda().like(BusiImBox::getRkrq, dateStr2);
            querywrapper.lambda().eq(BusiImBox::getMaterialCode, goodsid);
            String str2 = "";
            if (isFull.equals("Y")) {
                str2 = "00";
            } else {
                str2 = "99";
            }
            querywrapper.lambda().likeRight(BusiImBox::getBoxNo, str2);
            querywrapper.lambda().select(BusiImBox::getBoxNo).groupBy(BusiImBox::getBoxNo).orderByDesc(BusiImBox::getBoxNo);
            List<BusiImBox> list = busiImBoxService.list(querywrapper);
            if(CollectionUtil.isNotEmpty(list)){
                String boxNo = list.get(0).getBoxNo();
                String substring = boxNo.substring(10, 14);
                Integer integer = Integer.valueOf(substring);
                String formattedNum = String.format("%04d", (integer + 1));
                str = str + formattedNum + goodsid;
            }else {
                String formattedNum = String.format("%04d",1);
                str = str + formattedNum + goodsid;
            }
        }
        return str;
    }

    /**
     * 生成合板板号
     *
     * @param apiEntity
     * @return
     */
    public String sxLihuoshengchengbanhao(ApiEntity apiEntity) {
        String whNo = apiEntity.getQuery01(); // 仓库
        String xh = generateCodeUtil.generateCode(whNo, "LIUSHUI");
        String[] split = xh.split("-");
        String s = split[1];
        String result = s.substring(6, 12);
        String HBQr = "";
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String dateStr = today.format(formatter);
        HBQr = "88" + dateStr + result + whNo;
        return HBQr;
    }


    /**
     * 理货保存
     *
     * @param apiEntity
     * @return
     */
    private String SXliHuoBaoCun(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 源叉板
        String query03 = apiEntity.getQuery03(); // 新叉板
        String query04 = apiEntity.getQuery04(); // 物料-_SN
        String query06 = apiEntity.getQuery06(); // 仓库
        String query07 = apiEntity.getQuery07(); // 打印机

        // 查询源叉板
        LambdaQueryWrapper<BusiImBox> JBusiImBoxQuery = new LambdaQueryWrapper<>();
        JBusiImBoxQuery.eq(BusiImBox::getAttr1, CommonConstantLW.SX_SHANG_JIA_QU);
        JBusiImBoxQuery.eq(BusiImBox::getWarehouseCode, query06);
        JBusiImBoxQuery.eq(BusiImBox::getCharg, query02);
        List<BusiImBox> JBusiImBoxlist = busiImBoxService.list(JBusiImBoxQuery);
        if (CollectionUtil.isEmpty(JBusiImBoxlist)) {
            throw new JeecgBootException("T001(127):源叉板查询不出数据，请确认扫描是否正确");
        }

        List<BusiImBox> list = new ArrayList<>();
        // 查询目标叉板是否存在
        if (StringUtils.isNotEmpty(query03) && query03 != "" && query03 != null) {
            LambdaQueryWrapper<BusiImBox> XBusiImBoxQuery = new LambdaQueryWrapper<>();
            XBusiImBoxQuery.eq(BusiImBox::getAttr1, CommonConstantLW.SX_SHANG_JIA_QU);
            XBusiImBoxQuery.eq(BusiImBox::getAttr2, CommonConstantLW.TASK_STATUS_YWC_EN);
            XBusiImBoxQuery.eq(BusiImBox::getWarehouseCode, query06);
            XBusiImBoxQuery.eq(BusiImBox::getCharg, query03);
            list = busiImBoxService.list(XBusiImBoxQuery);
            LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
            wrapper.isNotNull(BusiStockWv::getStorageCode);
            wrapper.ne(BusiStockWv::getStorageCode, "");
            wrapper.gt(BusiStockWv::getStockNum, 0);
            wrapper.eq(BusiStockWv::getImBatchNo, query03);
            int count = busiStockWvService.count(wrapper);
            if (count > 0) {
                throw new JeecgBootException("T001(128):目标叉板已上架");
            }
        }


        // 判断合板标签使用哪个
        String HBQr = "";
        if (CollectionUtil.isEmpty(list)) {
            // 目标叉板不存在判断叉板标签规则是否符合要求
            if (StringUtils.isEmpty(query03) || query03 == "" && query03 == null) {
                ApiEntity banhaoapiEntity1 = new ApiEntity();
                banhaoapiEntity1.setQuery01(query06);
                HBQr = sxLihuoshengchengbanhao(banhaoapiEntity1);
            } else {
                if (query03.startsWith("88")) {
                    HBQr = query03;
                } else {
                    throw new JeecgBootException("T001(129):板号格式错误");
                }
            }
        } else {
            // 目标叉板存在判断目标插板标签是否是合过板的,合过板的就用原本合板的标签，否则就重新生成
            if (list.get(0).getCharg().startsWith("88")) {
                HBQr = list.get(0).getCharg();
            } else {
                // 生成合板码
                ApiEntity banhaoapiEntity1 = new ApiEntity();
                banhaoapiEntity1.setQuery01(query06);
                HBQr = sxLihuoshengchengbanhao(banhaoapiEntity1);
            }
        }
        List<String> arr = new ArrayList<>();
        if (StringUtil.isNotEmpty(query04)) {
            String[] split = query04.split(",");
            Collections.addAll(arr, split);
        }
        for (BusiImBox busiImBox : JBusiImBoxlist) {
            // 查询源叉板物料序列号
            QueryWrapper<BusiScanLogWv> Logquery = new QueryWrapper<>();
            if (busiImBox.getBoxNum().compareTo(new BigDecimal(0)) == 0) {
                continue;
            }
            if (StringUtil.isNotEmpty(query04)) {
                if (arr.size() <= 0) {
                    break;
                }
                String str = "";
                Iterator<String> iterator = arr.iterator();
                while (iterator.hasNext()) {
                    String s = iterator.next();
                    String[] split1 = s.split("-_");
                    if (split1[0].equals(busiImBox.getMaterialCode())) {
                        if (str.equals("")) {
                            str = split1[1];
                        } else {
                            str = str + "," + split1[1];
                        }
                        // 删除当前元素
                        iterator.remove();
                    }
                }
                Logquery.lambda().in(BusiScanLogWv::getMarkNo, Arrays.asList(str.split(","))); // SN
            }
            Logquery.lambda().eq(BusiScanLogWv::getLinkNo, busiImBox.getBoxNo()); // 板号
            Logquery.lambda().eq(BusiScanLogWv::getAttr4, busiImBox.getMaterialCode());
            Logquery.lambda().eq(BusiScanLogWv::getAttr3, query06); // 仓库
            Logquery.lambda().eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_SHANG_JIA_QU); // 序列号所处位置类型
            List<BusiScanLogWv> BusiScanLogList = busiScanLogWvService.list(Logquery);
            if (CollectionUtil.isNotEmpty(BusiScanLogList)) {
                // 当前物料需要转移的数量
                BigDecimal bigDecimal = new BigDecimal(0);
                for (BusiScanLogWv busiScanLog : BusiScanLogList) {
                    bigDecimal = bigDecimal.add(new BigDecimal(busiScanLog.getAttr5()));
                }
                // 修改旧的
                BigDecimal subtract = busiImBox.getBoxNum().subtract(bigDecimal);
                busiImBox.setBoxNum(subtract);
                if (subtract.compareTo(new BigDecimal(0)) == 0) {
                    busiImBox.setAttr2(CommonConstantLW.TASK_STATUS_YWC_EN);
                }
                busiImBoxService.updateById(busiImBox);
                // 插入新的
                BusiImBox busiImBox1 = new BusiImBox();
                BeanUtils.copyProperties(busiImBox, busiImBox1);
                busiImBox1.setBoxNum(bigDecimal);
                busiImBox1.setAttr2(CommonConstantLW.TASK_STATUS_WWC_EN);
                busiImBox1.setCharg(HBQr);
                // 产业修改唯一插板标签
                if (query06.equals("PMZ")) {
                    String y = sxshengchengchaban("Y", null, busiImBox1.getMaterialCode(), query06);
                    sxxuliehaoyidong(BusiScanLogList, CommonConstantLW.SX_SHANG_JIA_QU, y);
                    busiImBox1.setBoxNo(y);
                    busiImBox1.setStackNo(y);
                }
                busiImBox1.setId("");
                busiImBoxService.save(busiImBox1);
            }
        }
        // 目标叉板存在的话则修改目标叉板的板号为合板号
        if (CollectionUtil.isNotEmpty(list)) {
            for (BusiImBox busiImBox : list) {
                busiImBox.setCharg(HBQr);
            }
            busiImBoxService.updateBatchById(list);
        }

        if (!query06.equals("PMZ")) {
            // 查询目标叉板是否存在
            QueryWrapper<BusiImBox> qwImBox = new QueryWrapper<>();
            qwImBox.eq("attr1", CommonConstantLW.SX_SHANG_JIA_QU);
            qwImBox.eq("wh_no", query06);
            qwImBox.eq("charg", HBQr);
            qwImBox.select("box_no", "sum(box_num) as box_num", "max(goods_no) as goods_no");
            qwImBox.groupBy("box_no");
            List<BusiImBox> list2 = busiImBoxService.list(qwImBox);
            // 打印合板标签
            ApiEntity Entity2 = new ApiEntity();
            Entity2.setQuery01(query02);
            Entity2.setListType("CHABANBIAOQIAN4");
            LocalDate printtoday = LocalDate.now();
            DateTimeFormatter printformatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
            String printdateStr = printtoday.format(printformatter);
            Entity2.setQuery04(printdateStr); //年月日
            Entity2.setQuery07(HBQr); // 叉板号
            Entity2.setQuery30(query07); // 打印机IP
            wmsPrintUtil.SXprintHttpOrTcp(Entity2);
            System.out.println("板号：" + HBQr);

            // 循环打印合板单标签
            for (BusiImBox busiImBox : list2) {
                String query09 = busiImBox.getBoxNo();
                // 开始打印叉板标签
                ApiEntity printApiEntity1 = new ApiEntity();
                // 查询机种关联物料
                LambdaQueryWrapper<LwCusWlData> lwcuswldatawrapper = new LambdaQueryWrapper<>();
                lwcuswldatawrapper.eq(LwCusWlData::getMatnr, busiImBox.getMaterialCode());
                lwcuswldatawrapper.eq(LwCusWlData::getQuery10, "KHGLJZ");
                List<LwCusWlData> list3 = lwCusWlDataService.list(lwcuswldatawrapper);
                String kh = " ";
                String LC = " ";
                String mb = "CHABANBIAOQIAN";
                String query021 = "";
                if (CollectionUtil.isNotEmpty(list3)) {
                    LwCusWlData lwCusWlData = list3.get(0);
                    query021 = lwCusWlData.getQuery03();
                    LC = lwCusWlData.getQuery02();
                    kh = lwCusWlData.getKunnr();
                }
                String substring = query09.substring(10, 14);
                Integer integer = new Integer(substring);
                LocalDate printtoday2 = LocalDate.now();
                DateTimeFormatter printformatter2 = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
                String printdateStr2 = printtoday2.format(printformatter2);
                printApiEntity1.setListType(mb + query021);
                printApiEntity1.setQuery01(kh); // 客户
                printApiEntity1.setQuery02(busiImBox.getMaterialCode()); // 物料名
                printApiEntity1.setQuery03(String.valueOf(busiImBox.getBoxNum())); // 数量
                printApiEntity1.setQuery04(printdateStr2); //年月日
                printApiEntity1.setQuery05(String.valueOf(integer)); // 叉板号
                printApiEntity1.setQuery06(LC); // 略称
                printApiEntity1.setQuery07(query09); // 叉板号
                printApiEntity1.setQuery30(query07); // 打印机IP
                wmsPrintUtil.SXprintHttpOrTcp(printApiEntity1);
                // 打印结束
            }
        } else {
            if (CollectionUtil.isEmpty(list)) {
                // 打印合板标签
                ApiEntity Entity2 = new ApiEntity();
                Entity2.setQuery01(query02);
                Entity2.setListType("CHABANBIAOQIAN4");
                LocalDate printtoday = LocalDate.now();
                DateTimeFormatter printformatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
                String printdateStr = printtoday.format(printformatter);
                Entity2.setQuery04(printdateStr); //年月日
                Entity2.setQuery07(HBQr); // 叉板号
                Entity2.setQuery30(query07); // 打印机IP
                wmsPrintUtil.SXprintHttpOrTcp(Entity2);
                System.out.println("板号：" + HBQr);
            }
        }

        return "";
    }

    /**
     * SX下架保存
     *
     * @param apiEntity
     * @return
     */
    private String SXxiajiabaocun(ApiEntity apiEntity) {
        String query03 = apiEntity.getQuery03(); // 箱码
        String query04 = apiEntity.getQuery04(); // 序列号 物料-_序列号,物料-_序列号
        String query05 = apiEntity.getQuery05(); // 仓库
        String query06 = apiEntity.getQuery06(); // 柜号
        String query07 = apiEntity.getQuery07(); // 下架数量

        String[] split = query03.split(",");

        if (!"PMZ".equals(query05)) {
            List<String> xlh = Arrays.asList(split);
            LambdaQueryWrapper<BusiTaskIm> busitaskimquerywrapper = new LambdaQueryWrapper<>();
            busitaskimquerywrapper.in(BusiTaskIm::getStackNo, xlh);
            busitaskimquerywrapper.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
            busitaskimquerywrapper.eq(BusiTaskIm::getWarehouseCode, query05);
            busitaskimquerywrapper.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);
            List<BusiTaskIm> list1 = busiTaskImService.list(busitaskimquerywrapper);
            if (CollectionUtil.isNotEmpty(list1)) {
                BusiTaskIm busiTaskIm = list1.get(0);
                LambdaQueryWrapper<BusiOm> busiomQW = new LambdaQueryWrapper<>();
                busiomQW.eq(BusiOm::getOmNo, busiTaskIm.getLinkNo());
                BusiOm busiOm = busiOmService.getOne(busiomQW, false);
                int itu = 0;
                if (busiOm != null) {
                    if (StringUtil.isNotEmpty(busiOm.getNumberOfPrepackages())) {
                        String integerPattern = "\\d+";
                        Pattern pattern = Pattern.compile(integerPattern);
                        Matcher matcher = pattern.matcher(busiOm.getNumberOfPrepackages());
                        if (!matcher.matches()) {
                            throw new JeecgBootException("T001(130):交货单板数需要维护为整数");
                        }
                        itu = Integer.parseInt(busiOm.getNumberOfPrepackages());
                    }


                    LambdaQueryWrapper<BusiTaskIm> taskimquerywrapper = new LambdaQueryWrapper<>();
                    taskimquerywrapper.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);
                    taskimquerywrapper.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YQX);
                    taskimquerywrapper.isNull(BusiTaskIm::getDealStatus);
                    taskimquerywrapper.eq(BusiTaskIm::getLinkNo, busiOm.getOmNo());
                    taskimquerywrapper.orderByAsc(BusiTaskIm::getImBatchNo);
                    List<BusiTaskIm> TaskImlist1 = busiTaskImService.list(taskimquerywrapper);
                    List<BusiTaskIm> collectNULL = TaskImlist1.stream().filter(item -> StringUtil.isEmpty(item.getSackCode())).collect(Collectors.toList());
                    List<BusiTaskIm> collect = TaskImlist1.stream().filter(item -> StringUtil.isNotEmpty(item.getSackCode())).collect(Collectors.toList());
                    if (CollectionUtil.isNotEmpty(collectNULL)) {
                        if (CollectionUtil.isNotEmpty(collect)) {
                            Optional<Integer> maxSackCode = TaskImlist1.stream()
                                    .map(BusiTaskIm::getSackCode)
                                    .filter(Objects::nonNull)
                                    .map(Integer::parseInt)
                                    .max(Comparator.naturalOrder());
                            itu = maxSackCode.get();
                        }
                        Map<String, List<BusiTaskIm>> listMap = collectNULL.stream().collect(Collectors.groupingBy(item -> item.getMaterialCode()));
                        for (Map.Entry<String, List<BusiTaskIm>> entry : listMap.entrySet()) {
                            List<BusiTaskIm> BusiTaskImValue = entry.getValue();
                            List<BusiTaskIm> TaskImLIST2 = new ArrayList<>();
                            List<BusiTaskIm> collect1 = BusiTaskImValue.stream().filter(item -> item.getImBatchNo().startsWith("00")).collect(Collectors.toList());
                            List<BusiTaskIm> collect2 = BusiTaskImValue.stream().filter(item -> item.getImBatchNo().startsWith("99")).collect(Collectors.toList());
                            List<BusiTaskIm> collect3 = BusiTaskImValue.stream().filter(item -> item.getImBatchNo().startsWith("88")).collect(Collectors.toList());
                            TaskImLIST2.addAll(collect1);
                            TaskImLIST2.addAll(collect2);
                            for (BusiTaskIm taskIm : TaskImLIST2) {
                                itu += 1;
                                taskIm.setSackCode(String.valueOf(itu));
                            }
                            Map<String, List<BusiTaskIm>> collectBy = collect3.stream().collect(groupingBy(item -> item.getImBatchNo()));
                            for (Map.Entry<String, List<BusiTaskIm>> mentry : collectBy.entrySet()) {
                                itu += 1;
                                List<BusiTaskIm> value = mentry.getValue();
                                for (BusiTaskIm taskIm : value) {
                                    taskIm.setSackCode(String.valueOf(itu));
                                    TaskImLIST2.add(taskIm);
                                }
                            }
                            log.info("TaskImLIST2:{}", JSON.toJSONString(TaskImLIST2));
                            busiTaskImService.updateBatchById(TaskImLIST2);
                        }

                    }
                } else {
                    throw new JeecgBootException("T001(131):交货单查询不到");
                }

            } else {
                throw new JeecgBootException("T001(132):任务查询不到");
            }
        } else {
            if (StringUtil.isEmpty(query04)) {
                throw new JeecgBootException("T001(133):序列号为空");
            }
        }
        List<BusiTaskIm> arr = new ArrayList<>();
        LambdaQueryWrapper<BusiTaskIm> busitaskimwrapper = new LambdaQueryWrapper<>();
        busitaskimwrapper.in(BusiTaskIm::getStackNo, Arrays.asList(split));
        busitaskimwrapper.eq(BusiTaskIm::getExpressNo, query06);
        busitaskimwrapper.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        busitaskimwrapper.eq(BusiTaskIm::getWarehouseCode, query05);
        busitaskimwrapper.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_FALIAO);
        List<BusiTaskIm> list = busiTaskImService.list(busitaskimwrapper);
        log.info("查询出来的下架任务{}", JSON.toJSONString(list));
        if (CollectionUtil.isEmpty(list)) {
            throw new JeecgBootException("T001(134):查询不到任务信息");
        }
        String isDongJie = sysDictService.queryDictTextByKey(SX_IS_DONGJIE,list.get(0).getApproUser() );
        if(StringUtil.isEmpty(isDongJie)){
            for (BusiTaskIm busiTaskIm : list) {
                //用冻结的方法
                boolean stockFlag = stockFreezeService.checkStockFreeze(busiTaskIm.getStackNo());
                if (stockFlag) {
                    throw new JeecgBootException(busiTaskIm.getStackNo() + "该叉板已冻不允许捆包!");
                }
            }
        }
        // 查询下一任务储位
        LambdaQueryWrapper<BaseBin> basebinwrapper = new LambdaQueryWrapper<>();
        basebinwrapper.eq(BaseBin::getWarehouseCode, query05);
        if (query05.equals("PMZ")) {
            basebinwrapper.eq(BaseBin::getGoodsStorTypeNo, "700");
        } else {
            basebinwrapper.eq(BaseBin::getGoodsStorTypeNo, "800");
        }
        BaseBin BaseBinOne1 = baseBinService.getOne(basebinwrapper, false);
        ArrayList<BusiScanLogWv> objects = new ArrayList<>();
        if (StringUtil.isNotEmpty(query04)) {
            String[] split1 = query04.split(",");
            for (String s : split1) {
                String[] split2 = s.split("-_");
                BusiScanLogWv busiScanLogWv = new BusiScanLogWv();
                busiScanLogWv.setAttr4(split2[0]);
                busiScanLogWv.setMarkNo(split2[1]);
                objects.add(busiScanLogWv);
            }
        }
        Map<String, BusiTaskIm> mergedMap = new HashMap<>();

        for (BusiTaskIm busiOmInfo : list) {
            String key = busiOmInfo.getLinkNo() + "-" + busiOmInfo.getMaterialCode() + "-" + busiOmInfo.getImBatchNo() + "-" + busiOmInfo.getStackNo() + "-" + busiOmInfo.getLinkLineItemNo();
            mergedMap.merge(key, busiOmInfo, (existingPlan, newPlan) -> {
                BusiTaskIm busiTaskIm = new BusiTaskIm();
                BeanUtils.copyProperties(existingPlan,busiTaskIm);
                busiTaskIm.setTaskNum(existingPlan.getTaskNum().add(newPlan.getTaskNum()));
                return busiTaskIm;
            });
        }
        List<BusiTaskIm> busiTaskIms = new ArrayList<>(mergedMap.values());


        for (BusiTaskIm one : busiTaskIms) {
            String s = one.getStackNo();
            // 执行下架
            ApiEntity apiEntity1 = new ApiEntity();
            apiEntity1.setQuery01(one.getLinkNo()); // 柜号
            apiEntity1.setQuery02(one.getSupplierCode()); // 供应商编码
            apiEntity1.setQuery03(one.getSupplierName()); // 供应商名称
            apiEntity1.setQuery04(one.getMaterialCode()); // 物料件号
            apiEntity1.setQuery05(one.getMaterialName()); // 物料名称
            apiEntity1.setQuery06(one.getSourceStorage()); // 原仓位
            apiEntity1.setQuery10(one.getImBatchNo()); // 生产日期号
            apiEntity1.setQuery11(one.getStackNo()); // 箱号
            apiEntity1.setQuery15(one.getStackNo()); // 箱号
            apiEntity1.setQuery16(one.getLinkLineItemNo()); // 交货单行项目号
            apiEntity1.setQuery30(CommonConstantLW.TASK_JIANYAN_QR);
            // 领料出库/退回制造
            if (one.getApproUser().equals("DBCK") || one.getApproUser().equals("THZZ")) {
                String om = om(apiEntity1);
                if(one.getApproUser().equals("THZZ")){
                    com.base.modules.wms.busi.pdaapi.entity.ApiEntity apiEntity2=new com.base.modules.wms.busi.pdaapi.entity.ApiEntity();
                    apiEntity2.setQuery01(s);
                    apiEntity2.setQuery02(one.getMaterialCode());
                    apiEntity2.setQuery03(one.getTaskNum().toString());
                    pdaPost.DjThzz(apiEntity2);
                }
                String s1 = s;
                if (StringUtil.isNotEmpty(om)) {
                    s1 = om.split(",")[1];
                }
                // 序列号移动
                LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
                if (StringUtil.isNotEmpty(query04)) {
                    List<BusiScanLogWv> jieguo = new ArrayList<>();
                    Iterator<BusiScanLogWv> iterator = objects.iterator();
                    int count = 0;
                    int n = one.getTaskNum().intValue();
                    while (iterator.hasNext() && count < n) {
                        BusiScanLogWv item = iterator.next();
                        if (item.getAttr4().equals(one.getMaterialCode())) {
                            jieguo.add(item);
                            iterator.remove();
                            count++;
                        }
                    }
                    objects.removeAll(jieguo);
                    String str = "";
                    for (BusiScanLogWv busiScanLogWv : jieguo) {
                        if (StringUtils.isBlank(str)) {
                            str = busiScanLogWv.getMarkNo();
                        } else {
                            str = str + "," + busiScanLogWv.getMarkNo();
                        }
                    }
                    List<String> strings = Arrays.asList(str.split(","));
                    BusiScanquerywrapper.in(BusiScanLogWv::getMarkNo, strings);
                    log.info("SXxiajiabaocun查询序列号条件1:{}", strings);
                }
                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query05);
                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, one.getMaterialCode());
//                BusiScanquerywrapper.eq(BusiScanLogWv::getLinkNo, s);
                BusiScanquerywrapper.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_GAO_JIA_QU);
                List<BusiScanLogWv> BusiScanList2 = busiScanLogWvService.list(BusiScanquerywrapper);
                log.info("SXxiajiabaocun查询序列号条件:{};{};{};" + CommonConstantLW.SX_GAO_JIA_QU, query05, one.getMaterialCode(), s);
                log.info("SXxiajiabaocun查询结果条数:{}", BusiScanList2.size());
                if(one.getApproUser().equals("THZZ")){
                    if (query05.equals("PMZ")) {
                        for (BusiScanLogWv busiScanLogWv : BusiScanList2) {
                            busiScanLogWv.setAttr1(query06);
                        }
                        if (!s.equals(s1)) {
                            sxxuliehaoyidong3(BusiScanList2, CommonConstantLW.SX_YI_ZHUANG_CHE_QU, s1); // 出库区
                        } else {
                            sxxuliehaoyidong3(BusiScanList2, CommonConstantLW.SX_YI_ZHUANG_CHE_QU, ""); // 出库区
                        }
                    } else {
                        sxxuliehaoyidong3(BusiScanList2, CommonConstantLW.SX_YI_ZHUANG_CHE_QU, ""); // 出库区
                    }
                }else {
                    if (query05.equals("PMZ")) {
                        for (BusiScanLogWv busiScanLogWv : BusiScanList2) {
                            busiScanLogWv.setAttr1(query06);
                        }
                        if (!s.equals(s1)) {
                            sxxuliehaoyidong(BusiScanList2, CommonConstantLW.SX_YI_ZHUANG_CHE_QU, s1); // 出库区
                        } else {
                            sxxuliehaoyidong(BusiScanList2, CommonConstantLW.SX_YI_ZHUANG_CHE_QU, ""); // 出库区
                        }
                    } else {
                        sxxuliehaoyidong(BusiScanList2, CommonConstantLW.SX_YI_ZHUANG_CHE_QU, ""); // 出库区
                    }
                }

            } else {
                apiEntity1.setQuery17(BaseBinOne1.getBinNo()); // 下架目标仓位
                String om = om(apiEntity1);
                String s1 = s;
                if (StringUtil.isNotEmpty(om)) {
                    s1 = om.split(",")[1];
                }
                if (!"PMZ".equals(query05)) {
                    try {
                        CompletableFuture.runAsync(() -> {
                            Result<?> result = lwPushItemService.postDataTosxSap(one.getImBatchNo(), one.getTaskType(), one.getAttr2(), null, one.getSackCode());
                        });
                    } catch (Exception e) {
                        log.error("e: ", e);
                    }
                }


                // 编辑捆包区/装车区的集配任务
                LambdaQueryWrapper<BusiTaskIm> busitaskimquerywrapper2 = new LambdaQueryWrapper<>();
                busitaskimquerywrapper2.eq(BusiTaskIm::getStackNo, s1);
                busitaskimquerywrapper2.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
                busitaskimquerywrapper2.eq(BusiTaskIm::getWarehouseCode, query05);
                busitaskimquerywrapper2.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
                BusiTaskIm one2 = busiTaskImService.getOne(busitaskimquerywrapper2, false);
                if (query05.equals("PMZ")) {
                    one2.setAttr2(CommonConstantLW.SX_DAI_KUN_BAO_QU); // 产业移动到待捆包区
                    one2.setSourceType("700");
                    one2.setTarType("700");
                } else {
                    one2.setAttr2(CommonConstantLW.SX_DAI_ZHUANG_CHE_QU); // 车载/PWD移动到装车区
                    one2.setSourceType("800");
                    one2.setTarType("800");
                }
                one2.setSourceStorage(BaseBinOne1.getBinNo());
                one2.setTarStorage(BaseBinOne1.getBinNo());
                busiTaskImService.updateById(one2);

                // 序列号移动
                LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
                if (StringUtil.isNotEmpty(query04)) {
                    List<BusiScanLogWv> jieguo = new ArrayList<>();
                    Iterator<BusiScanLogWv> iterator = objects.iterator();
                    int count = 0;
                    int n = one.getTaskNum().intValue();
                    while (iterator.hasNext() && count < n) {
                        BusiScanLogWv item = iterator.next();
                        if (item.getAttr4().equals(one.getMaterialCode())) {
                            jieguo.add(item);
                            iterator.remove();
                            count++;
                        }
                    }
                    objects.removeAll(jieguo);
                    String str = "";
                    for (BusiScanLogWv busiScanLogWv : jieguo) {
                        if (StringUtils.isBlank(str)) {
                            str = busiScanLogWv.getMarkNo();
                        } else {
                            str = str + "," + busiScanLogWv.getMarkNo();
                        }
                    }
                    List<String> strings = Arrays.asList(str.split(","));
                    BusiScanquerywrapper.in(BusiScanLogWv::getMarkNo, strings);
                    log.info("SXxiajiabaocun查询序列号条件1:{}", strings);
                }
                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query05);
                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, one.getMaterialCode());
//                BusiScanquerywrapper.eq(BusiScanLogWv::getLinkNo, s);
                BusiScanquerywrapper.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_GAO_JIA_QU);
                List<BusiScanLogWv> BusiScanList2 = busiScanLogWvService.list(BusiScanquerywrapper);
                log.info("SXxiajiabaocun查询序列号条件:{};{};{};" + CommonConstantLW.SX_GAO_JIA_QU, query05, one.getMaterialCode(), s);
                log.info("SXxiajiabaocun查询结果条数:{}", BusiScanList2.size());

                if (query05.equals("PMZ")) {
                    for (BusiScanLogWv busiScanLogWv : BusiScanList2) {
                        busiScanLogWv.setAttr1(query06);
                    }
                    if (!s.equals(s1)) {
                        sxxuliehaoyidong(BusiScanList2, CommonConstantLW.SX_DAI_KUN_BAO_QU, s1); // 待捆包区
                    } else {
                        sxxuliehaoyidong(BusiScanList2, CommonConstantLW.SX_DAI_KUN_BAO_QU, ""); // 待捆包区
                    }
                } else {
                    sxxuliehaoyidong(BusiScanList2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU, ""); // 装车区
                }

//                // 解锁推送
                if (!query05.equals("PMZ")) {
                    LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getExpressNo, one.getExpressNo());
                    busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, "wwc");
                    busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, "faliao");
                    List<BusiTaskIm> busiTaskIm = busiTaskImService.list(busiTaskImLambdaQueryWrapper);
                    log.info("打印日志{}", busiTaskIm);
                    if (CollectionUtil.isEmpty(busiTaskIm)) {
                        CompletableFuture.runAsync(() -> {
                            try {
                                log.info("解锁推送{}", query06);
                                Thread.sleep(30000);
                                Result<?> result = lwPushItemService.postDataTosxSap(one.getExpressNo(), "jiesuo", null, null, null);
                                log.info("解锁推送相应结果{}", JSON.toJSONString(result));
                            } catch (Exception e) {
                                log.error("e: ", e);
                            }
                        });
                    }
                }
            }
        }
        BusiTaskIm busiTaskIm1 = list.get(0);
        if (query05.equals("PMZ") && busiTaskIm1.getLinkType().equals("DBCK2B")) {
            BusiTaskIm task2 = list.get(0);
            log.info("查询出来的下架任务{}", JSON.toJSONString(list));
            try {
                CompletableFuture.runAsync(() -> {
                    Result<?> result = lwPushItemService.postfaliaoSxSap(task2.getImBatchNo(), "PMZjianpei", null, task2.getLinkLineItemNo(), task2.getLinkNo(), list);
                });
            } catch (Exception e) {
                log.error("e: ", e);
            }


            // 解锁推送
            LambdaQueryWrapper<BusiTaskIm> busiTaskImLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getExpressNo, task2.getExpressNo());
            busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskStatus, "wwc");
            busiTaskImLambdaQueryWrapper.eq(BusiTaskIm::getTaskType, "faliao");
            List<BusiTaskIm> busiTaskIm = busiTaskImService.list(busiTaskImLambdaQueryWrapper);
            log.info("打印日志{}", busiTaskIm);
            if (CollectionUtil.isEmpty(busiTaskIm)) {
                CompletableFuture.runAsync(() -> {
                    try {
                        log.info("解锁推送{}", query06);
                        Thread.sleep(30000);
                        Result<?> result = lwPushItemService.postDataTosxSap(task2.getExpressNo(), "jiesuo", null, null, null);
                        log.info("解锁推送相应结果{}", JSON.toJSONString(result));
                    } catch (Exception e) {
                        log.error("e: ", e);
                    }
                });
            }
        }


        if (busiTaskIm1.getLinkType().equals("DBCK") || busiTaskIm1.getLinkType().equals("THZZ")) {
            if(busiTaskIm1.getLinkType().equals("THZZ")){
                String useType = "";
                if("PMC".equals(query05)){
                    useType =  "DS01";
                }else if("PMZ".equals(query05)){
                    useType =  "FA01";
                }else if("PMP".equals(query05)){
                    useType =  "PW01";
                }
                for (BusiTaskIm busiTaskIm : list) {
                    busiTaskIm.setUseType(useType);
                    busiTaskIm.setAttr3("X");
                }
            }
            try {
                CompletableFuture.runAsync(() -> {
                    Result<?> result = lwPushItemService.postlingyongSxSap(null, "LYD", null, null, null, list);
                });
            } catch (Exception e) {
                log.error("e: ", e);
            }
        }
        return "";
    }


    /**
     * SX捆包保存
     *
     * @param apiEntity
     * @return
     */
    private String SXkunbaobaocun(ApiEntity apiEntity) {
        String query03 = apiEntity.getQuery03(); // 物料-_SN
        String query04 = apiEntity.getQuery04(); // 新叉板
        String query06 = apiEntity.getQuery06(); // 交货单
        String query07 = apiEntity.getQuery07(); // 包材
        String query08 = apiEntity.getQuery08(); // 仓库
        String query10 = apiEntity.getQuery10(); // 打印机IP
        String query11 = apiEntity.getQuery11(); // 唛头流水

//        String[] split = query03.split(",");
//        String[] split1 = query09.split(",");

        if ("PMZ".equals(query08)) {
            LambdaQueryWrapper<BusiTaskIm> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiTaskIm::getImBatchNo, query04);
            wrapper.eq(BusiTaskIm::getTaskType, TASK_TYPE_JIPEI);
            wrapper.eq(BusiTaskIm::getAttr2, "SXDaiZhuangCheQu");
            wrapper.ne(BusiTaskIm::getLinkNo, query06);
            int count = busiTaskImService.count(wrapper);
            if (count > 0) {
                throw new JeecgBootException("T001(135):捆包板号重复扫描!");
            }
        }


        LambdaQueryWrapper<BusiTaskIm> busitaskimquerywrapper2 = new LambdaQueryWrapper<>();
        busitaskimquerywrapper2.eq(BusiTaskIm::getLinkNo, query06);
        busitaskimquerywrapper2.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        busitaskimquerywrapper2.eq(BusiTaskIm::getWarehouseCode, query08);
        busitaskimquerywrapper2.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
        busitaskimquerywrapper2.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_KUN_BAO_QU);
//        busitaskimquerywrapper2.ne(BusiTaskIm::getImBatchNo, query04);
//        busitaskimquerywrapper2.select(BusiTaskIm::getStackNo)
//                .groupBy(BusiTaskIm::getStackNo);
        List<BusiTaskIm> TaskImlist = busiTaskImService.list(busitaskimquerywrapper2);
        for (BusiTaskIm busiTaskIm : TaskImlist) {
            //用冻结的方法
            boolean stockFlag = stockFreezeService.checkStockFreeze(busiTaskIm.getStackNo());
            if (stockFlag) {
                throw new JeecgBootException(String.format("T001(136):%s该叉板已冻不允许捆包!", busiTaskIm.getStackNo()));
            }
        }
        LambdaQueryWrapper<BusiOm> busiOmLambdaQueryWrapper = new LambdaQueryWrapper<>();
        busiOmLambdaQueryWrapper.eq(BusiOm::getOmNo, query06);
        BusiOm busiOm = busiOmService.getOne(busiOmLambdaQueryWrapper, false);
        if (busiOm != null) {
            if (StringUtil.isNotEmpty(busiOm.getNumberOfPrepackages())) {

                String integerPattern = "\\d+";
                Pattern pattern = Pattern.compile(integerPattern);
                Matcher matcher = pattern.matcher(busiOm.getNumberOfPrepackages());
                if (!matcher.matches()) {
                    throw new JeecgBootException(String.format("T001(137):交货单板数需要维护为整数 %s", busiOm.getNumberOfPrepackages()));
                }
            }
            LambdaQueryWrapper<LwCusWlData> lwCusWlDataLambdaQueryWrapper = new LambdaQueryWrapper<>();
            lwCusWlDataLambdaQueryWrapper.eq(LwCusWlData::getKunnr, busiOm.getSupplierCode());
            lwCusWlDataLambdaQueryWrapper.eq(LwCusWlData::getQuery10, "KHGLJZGM-MAITOU");
            List<LwCusWlData> list = lwCusWlDataService.list(lwCusWlDataLambdaQueryWrapper);
            if (CollectionUtil.isEmpty(list)) {
                throw new JeecgBootException("T001(138):请先维护客户唛头类型");
            }
            if (list.size() > 1) {
                throw new JeecgBootException("T001(139):唛头类型太多，请只维护一条数据");
            }

        } else {
            throw new JeecgBootException(String.format("T001(140):查询不到交货单 %s", query06));
        }
        LambdaQueryWrapper<BaseBin> basebinwrapper = new LambdaQueryWrapper<>();
        basebinwrapper.eq(BaseBin::getWarehouseCode, query08);
        basebinwrapper.eq(BaseBin::getGoodsStorTypeNo, "800");
        BaseBin BinOne = baseBinService.getOne(basebinwrapper, false);
        if (BinOne == null) {
            throw new JeecgBootException("T001(141):800类型仓位不存在");
        }
        //todo  第一次捆包的
        LambdaQueryWrapper<BusiTaskIm> busitaskimquerywrapper4 = new LambdaQueryWrapper<>();
        busitaskimquerywrapper4.eq(BusiTaskIm::getLinkNo, query06);
        busitaskimquerywrapper4.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        busitaskimquerywrapper4.eq(BusiTaskIm::getWarehouseCode, query08);
        busitaskimquerywrapper4.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
        busitaskimquerywrapper4.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
        busitaskimquerywrapper4.eq(BusiTaskIm::getImBatchNo, query04);
        List<BusiTaskIm> TaskImlist3 = busiTaskImService.list(busitaskimquerywrapper4);

        String sackCode = "1";
        if (CollectionUtil.isNotEmpty(TaskImlist3)) {
            sackCode = TaskImlist3.get(0).getSackCode();
        } else {
            LambdaQueryWrapper<BusiTaskIm> busitaskimquerywrapper3 = new LambdaQueryWrapper<>();
            busitaskimquerywrapper3.eq(BusiTaskIm::getLinkNo, query06);
            busitaskimquerywrapper3.eq(BusiTaskIm::getWarehouseCode, query08);
            busitaskimquerywrapper3.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
            busitaskimquerywrapper3.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
            busitaskimquerywrapper3.ne(BusiTaskIm::getImBatchNo, query04);
            busitaskimquerywrapper3.select(BusiTaskIm::getImBatchNo)
                    .groupBy(BusiTaskIm::getImBatchNo);
            List<BusiTaskIm> TaskImlist2 = busiTaskImService.list(busitaskimquerywrapper3);

            if (StringUtil.isNotEmpty(query11)) {
                sackCode = query11;
            } else {
                if (CollectionUtil.isNotEmpty(TaskImlist2)) {
                    sackCode = String.valueOf(TaskImlist2.size() + 1);
                }
                int itu = 0;
                if (busiOm != null) {
                    if (StringUtil.isNotEmpty(busiOm.getNumberOfPrepackages())) {
                        itu = Integer.parseInt(busiOm.getNumberOfPrepackages());
                        itu = itu - 1;
                        System.out.println("getNumberOfPrepackages:" + busiOm.getNumberOfPrepackages() + "itu:" + itu);
                    }
                }
                int i = itu + Integer.parseInt(sackCode);
                sackCode = String.valueOf(i);
            }
        }

        ArrayList<BusiScanLogWv> objectssaomiaoxueliehao = new ArrayList<>();
        log.info("SX捆包保存-One-截取：query03 -:{}", query03);
        if (StringUtil.isNotEmpty(query03)) {
            String[] split1 = query03.split(",");
            for (String s : split1) {
                BusiScanLogWv busiScanLogWv = getBusiScanLogWv(s, "T001(142):扫描序列号中物料为空!", "T001(143):扫描序列号中序列号为空!");
                objectssaomiaoxueliehao.add(busiScanLogWv);
            }
        } else {
            throw new JeecgBootException("T001(144):扫描序列号为空!");
        }
        List<BusiScanLogWv> scanLogWvsall = new ArrayList<>();
        List<BusiTaskIm> taskImsall = new ArrayList<>();
        Map<String, List<BusiScanLogWv>> collect = objectssaomiaoxueliehao.stream().collect(groupingBy(item -> item.getAttr4()));
        BigDecimal TJ = new BigDecimal(0);
        BigDecimal ZL = new BigDecimal(0);
        for (Map.Entry<String, List<BusiScanLogWv>> mentry : collect.entrySet()) {
            String goodsNo = mentry.getKey();
            List<BusiScanLogWv> value = mentry.getValue();
            String str = "";
            for (BusiScanLogWv busiScanLogWv : value) {
                if (StringUtil.isEmpty(str)) {
                    str = busiScanLogWv.getMarkNo();
                } else {
                    str = str + "," + busiScanLogWv.getMarkNo();
                }
            }
            LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
            BusiScanquerywrapper.in(BusiScanLogWv::getMarkNo, Arrays.asList(str.split(","))); // SN
            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, goodsNo); // 物料
            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query08); // 仓库
            List<BusiScanLogWv> list1 = busiScanLogWvService.list(BusiScanquerywrapper);
            if (CollectionUtils.isEmpty(list1)) {
                throw new JeecgBootException("T001(145):查询到了序列号库存为空");
            } else {
                if (list1.size() != str.split(",").length) {
                    throw new JeecgBootException(String.format("T001(146):%s:序列号库存数与扫描序列号数不相等 %s", list1.size(),str.split(",").length));
                }
            }
            // 校验物流是否捆包
            LambdaQueryWrapper<BusiWorkLogInfo> objectLambdaQueryWrapper = new LambdaQueryWrapper<>();
            objectLambdaQueryWrapper.eq(BusiWorkLogInfo::getWorkNo, query06);
            objectLambdaQueryWrapper.eq(BusiWorkLogInfo::getMaterialName, goodsNo);
            objectLambdaQueryWrapper.like(BusiWorkLogInfo::getWorkSeq, sackCode);
            BusiWorkLogInfo one = iBusiWorkLogInfoService.getOne(objectLambdaQueryWrapper, false);
            if (one != null) {
                // 查询任务
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm3 = new LambdaQueryWrapper<>();
                qwTaskIm3.eq(BusiTaskIm::getLinkNo, query06);
                qwTaskIm3.ne(BusiTaskIm::getSackCode, sackCode);
                qwTaskIm3.eq(BusiTaskIm::getImBatchNo, query04);
                qwTaskIm3.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
                qwTaskIm3.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
                qwTaskIm3.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
                BusiTaskIm one2 = busiTaskImService.getOne(qwTaskIm3, false);
                if (one2 != null) {
                    throw new JeecgBootException(String.format("T001(147):当前叉板已捆到: %s",  one2.getSackCode()));
                }
            }


            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getMaterialCode, goodsNo);
            qwTaskIm.eq(BusiTaskIm::getLinkNo, query06);
            // TODO 4-14 修改逆向流程发现解捆之后再捆包没有查询到任务才修改
            qwTaskIm.in(BusiTaskIm::getAttr2,
                    CommonConstantLW.SX_DAI_KUN_BAO_QU,
                    CommonConstantLW.SX_KUN_BAO_JIE_KUN);
//            qwTaskIm.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_KUN_BAO_QU);
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
            qwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
            List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
            if (CollectionUtil.isEmpty(list)) {
                throw new JeecgBootException(String.format("T001(148):%s,%s:1根据物料和关联单号查询不到任务！",  query06,goodsNo));
            }


            // 查询任务
            // todo 序列号数量是小数可能出现问题
            BigDecimal snNum = list1.stream().map(BusiScanLogWv::getAttr5)
                    .map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add);
//            int snNum = list1.stream().mapToInt(item -> Integer.parseInt(item.getAttr5())).sum();

            BigDecimal taskNum = list.stream().map(item -> item.getTaskNum().subtract(item.getCompleteNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
//            if (taskNum.intValue() < snNum) {
//                throw new JeecgBootException(goodsNo + "物料" + taskNum + "：3未完成任务数量与序列数量不一致！序列号数量：" + snNum);
//            }
            if (taskNum.compareTo(snNum) < 0) {
                throw new JeecgBootException(String.format("T001(149):%s:物料,%s:3未完成任务数量与序列数量不一致！序列号数量：%s",  goodsNo,taskNum,snNum));
            }

            scanLogWvsall.addAll(list1);
            taskImsall.addAll(list);


            BaseGoods goods = wmsGoodsUtil.getGoods(goodsNo);
            BigDecimal bigDecimal = new BigDecimal(String.valueOf(snNum));
            if(StringUtils.isNotBlank(goods.getVolum())){
                BigDecimal multiply = new BigDecimal(goods.getVolum().trim()).multiply(bigDecimal);
                TJ =  TJ.add(multiply);
            }else {
                throw new JeecgBootException(String.format("T001(150):%s:容积需要维护", goods.getMaterialCode()));
            }
            if(StringUtils.isNotBlank(goods.getKhgw())){
                BigDecimal multiply2 = new BigDecimal(goods.getKhgw().trim()).multiply(bigDecimal);
                ZL =  ZL.add(multiply2);
            }else {
                throw new JeecgBootException(String.format("T001(151):%s:容积需要维护", goods.getMaterialCode()));
            }


        }
        // 查询包材箱子体积
        String[] split4 = query07.split("\\+");
        BaseGoods goods = wmsGoodsUtil.getGoods(split4[0]);
        if(goods == null){
            throw new JeecgBootException(String.format("T001(152):包材不存在：%s", split4[0]));
        }
        if(StringUtils.isEmpty(goods.getVolum())){
            throw new JeecgBootException(String.format("T001(153):请维护包材容积：%s", split4[0]));
        }
        BigDecimal bigDecimal = new BigDecimal(goods.getVolum());
        if(bigDecimal.compareTo(TJ) < 0){
            throw new JeecgBootException(String.format("T001(154):包材容积%s,%s物料容积", bigDecimal,TJ));
        }
        if(split4.length == 1){
            if(StringUtils.isEmpty(goods.getMtrrateqty())){
                throw new JeecgBootException(String.format("T001(155):请维护包材承重：%s", split4[0]));
            }
            BigDecimal bigDecimal2 = new BigDecimal(goods.getMtrrateqty());
            if(bigDecimal2.compareTo(ZL) < 0){
                throw new JeecgBootException(String.format("T001(156):包材承重%s,%物料重量", bigDecimal2,ZL));
            }
        }else {
            BaseGoods goods2 = wmsGoodsUtil.getGoods(split4[0]);
            if(goods2 == null){
                throw new JeecgBootException(String.format("T001(157):包材不存在：%s", split4[0]));
            }
            if(StringUtils.isEmpty(goods2.getMtrrateqty())){

                throw new JeecgBootException(String.format("T001(158):请维护包材承重：%s ", split4[0]));
            }
            BigDecimal bigDecimal2 = new BigDecimal(goods2.getMtrrateqty());
            if(bigDecimal2.compareTo(ZL) < 0){
                throw new JeecgBootException(String.format("T001(159):包材承重：%s,物料重量：%s", bigDecimal2,ZL));
            }
        }



        Map<String, List<BusiScanLogWv>> listMap = scanLogWvsall.stream().collect(groupingBy(BusiScanLogWv::getAttr4, toList()));

        Map<String, List<BusiTaskIm>> taskMap = taskImsall.stream().collect(groupingBy(BusiTaskIm::getMaterialCode, toList()));

        for (Map.Entry<String, List<BusiScanLogWv>> entry : listMap.entrySet()) {
            String key = entry.getKey();
            List<BusiScanLogWv> value = entry.getValue();
            // todo 序列号数量是小数可能出现问题
//            int snNum = value.stream().mapToInt(item -> Integer.parseInt(item.getAttr5())).sum();
            BigDecimal snNum = value.stream().map(BusiScanLogWv::getAttr5)
                    .map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add);
            List<BusiTaskIm> taskIms = taskMap.get(key);
            log.info("捆包保存for：任务List：机种：{}-：{}", key, JSON.toJSONString(taskIms));
            SXkunbaorenwuwancheng(taskIms,
                    BinOne,
                    snNum,
                    query04,
                    sackCode,
                    CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                    null,
                    null);
        }
        sxxuliehaoyidong(scanLogWvsall, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU, query04);


        // todo 因为上面查询条件变了  所以现在需要重新
        // 进行扣除包材

        if (CollectionUtil.isEmpty(TaskImlist3) && StringUtil.isNotEmpty(query07)) {
            LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
            query.eq(SysDict::getDictCode, "FABAOCAI");
            SysDict sysDict = sysDictService.getOne(query, false);
            if (sysDict != null) {
                LambdaQueryWrapper<SysDictItem> query2 = new LambdaQueryWrapper<>();
                query2.eq(SysDictItem::getDictId, sysDict.getId());
                query2.eq(SysDictItem::getItemValue, query07);
                SysDictItem one = sysDictItemService.getOne(query2);
                if (one != null) {
                    String[] split2 = query07.split("\\+");
                    String[] split3 = one.getDescription().split("\\+");

                    String whno = "";
                    // 先写死在这边  后面再想办法做成活的
                    if (query08.equals("PMZ")) {
                        whno = "A001";
                    } else if (query08.equals("PMP")) {
                        whno = "A003";
                    } else if (query08.equals("PMC")) {
                        whno = "A002";
                    }
                    int breed = 0;
                    for (String s : split2) {
                        BusiImBox busiImBox = new BusiImBox();
                        busiImBox.setWarehouseCode(whno); // 仓库
                        busiImBox.setBoxNo(query04); // 叉板
                        busiImBox.setStackNo(query04); // 叉板
                        busiImBox.setCharg(query04); // 叉板
                        BaseGoods goods2 = wmsGoodsUtil.getGoods(s);
                        busiImBox.setMaterialCode(s); // 物料件号
                        if (goods2 != null) {
                            busiImBox.setMaterialName(goods2.getMaterialName()); // 物料名称
                            busiImBox.setUnit(goods2.getBasicUnit()); // 单位
                        }
                        busiImBox.setDrbs(split3[breed]);
                        breed++;
                        busiImBox.setBreed(String.valueOf(breed)); //
                        busiImBox.setPdNum(new BigDecimal(1)); // 数量
                        busiImBox.setBoxNum(new BigDecimal(1)); // 数量
                        busiImBox.setAttr1(CommonConstantLW.SX_BAO_CAI_KOU_CHU); // 任务类型
                        busiImBox.setAttr2(CommonConstantLW.TASK_STATUS_YWC_EN); // 是否完成
                        busiImBox.setRspos(query08); // 包材
                        busiImBoxService.save(busiImBox);
                    }
                }
            }
        }
        //查询物流是否提前捆包
        LambdaQueryWrapper<BusiWorkLogInfo> objectLambdaQueryWrapper = new LambdaQueryWrapper<>();
        objectLambdaQueryWrapper.eq(BusiWorkLogInfo::getWorkNo, query06);
        List<BusiWorkLogInfo> busiWorkList = iBusiWorkLogInfoService.list(objectLambdaQueryWrapper);
        // 打印唛头参数
        ApiEntity apiEntity1 = new ApiEntity();
        apiEntity1.setQuery02(query08); // 仓库
        apiEntity1.setQuery03(query04); // 板号
        apiEntity1.setQuery05("SXDaiZhuangCheQu"); // 类型
        apiEntity1.setQuery06(query10); // 打印机IP
        apiEntity1.setQuery08(query06); // 交货单
        if (CollectionUtil.isEmpty(busiWorkList)) {
            try {
                CompletableFuture.runAsync(() -> {
                    String uti = "I";
                    if (CollectionUtil.isNotEmpty(TaskImlist3)) {
                        uti = "U";
                    }
                    Result<?> result = lwPushItemService.postDataTosxSap(query04, "CYkunbao", null, uti, null);
                });
            } catch (Exception e) {
                log.error("e: ", e);
            }
        } else {
            String finalSackCode = sackCode;
            List<BusiWorkLogInfo> collect1 = busiWorkList.stream()
                    .filter(item -> item.getWorkSeq().trim().equals(finalSackCode)).collect(toList());
            BigDecimal reduce = collect1.stream().map(BusiWorkLogInfo::getQuery19)
                    .map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add);

            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getLinkNo, query06);
            qwTaskIm.eq(BusiTaskIm::getSackCode, finalSackCode);
            qwTaskIm.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
            qwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
            List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
            if (CollectionUtil.isNotEmpty(list)) {
                BigDecimal reduce2 = list.stream().map(BusiTaskIm::getTaskNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                if (reduce.compareTo(reduce2) == 0) {
                    if (query10 != null && query10 != "") {
                        SXPBDYmaitou(apiEntity1);
                    }
                    return "";
                }
            }
        }
        if (query10 != null && query10 != "") {
            SXPBDYmaitou(apiEntity1);
        }
        return "";
    }

    @NotNull
    private static BusiScanLogWv getBusiScanLogWv(String s, String message, String message1) {
        String[] split2 = s.split("-_");
        BusiScanLogWv busiScanLogWv = new BusiScanLogWv();
        if (StringUtil.isEmpty(split2[0])) {
            throw new JeecgBootException(message);
        }
        if (StringUtil.isEmpty(split2[1])) {
            throw new JeecgBootException(message1);
        }
        busiScanLogWv.setAttr4(split2[0]);//物料号
        busiScanLogWv.setMarkNo(split2[1]);//序列号
        return busiScanLogWv;
    }

    /**
     * SX捆包任务完成
     *
     * @return
     */
    private String SXkunbaorenwuwancheng(List<BusiTaskIm> taskIms,
                                         BaseBin BinOne,
                                         BigDecimal logSize,
                                         String imBatchNo,
                                         String sackCode,
                                         String Attr2,
                                         String MBStackNo,
                                         String StorageType
    ) {
        // 添加捆包人
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            login = new LoginUser();
            login.setUsername("admin");
        }
        int i = 0;
        for (BusiTaskIm busiTaskIm : taskIms) {
            // 更新旧任务
            BigDecimal wcNum = BigDecimal.ZERO;
            BigDecimal wqNum = busiTaskIm.getTaskNum().subtract(busiTaskIm.getCompleteNum());
            if (logSize.compareTo(wqNum) >= 0) {
                busiTaskIm.setCompleteNum(busiTaskIm.getTaskNum());
                busiTaskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);
                busiTaskIm.setOperUser(login.getUsername()); // 添加捆包人
                wcNum = wqNum;
                logSize = logSize.subtract(wqNum);
            } else {
                busiTaskIm.setCompleteNum(busiTaskIm.getCompleteNum().add(logSize));
                wcNum = logSize;
                logSize = BigDecimal.ZERO;
            }
            busiTaskImService.updateById(busiTaskIm);
            busiTaskImHisService.saveTaskImHisLw(busiTaskIm, wcNum);
            // 库存
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getStackNo, busiTaskIm.getStackNo());
            qwStockWv.eq(BusiStockWv::getMaterialCode, busiTaskIm.getMaterialCode());
            qwStockWv.eq(BusiStockWv::getStorTypeNo, busiTaskIm.getSourceType());
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            List<BusiStockWv> stockWvs = busiStockWvService.list(qwStockWv);
            log.info("tuihuishangjia1:{}", JSON.toJSONString(stockWvs));
            log.info("tuihuishangjia2:{}", JSON.toJSONString(busiTaskIm));
            BigDecimal temp = wcNum;
            if (stockWvs != null && !stockWvs.isEmpty()) {
                BusiStockWv wv = stockWvs.get(0);
                for (BusiStockWv stockWv : stockWvs) {
                    BigDecimal stockNum = stockWv.getStockNum();
                    if (temp.compareTo(stockNum) >= 0) {
                        busiStockService.saveFkc(stockWv, stockNum, busiTaskIm.getLinkNo());
                        temp = temp.subtract(stockNum);
                    } else {
                        busiStockService.saveFkc(stockWv, temp, busiTaskIm.getLinkNo());
                        temp = BigDecimal.ZERO;
                    }
                    if (temp.compareTo(BigDecimal.ZERO) == 0) {
                        break;
                    }
                }
                // 添加新库存
                BusiStock ydkc = new BusiStock();
                BeanUtils.copyProperties(wv, ydkc);
                ydkc.setStockNum(wcNum);
                ydkc.setUseableNum(wcNum);
                if (StringUtils.isNotBlank(MBStackNo)) {
                    ydkc.setStackNo(MBStackNo);
                } else {
                    ydkc.setStackNo(imBatchNo);
                }
                if (StringUtils.isNotBlank(StorageType)) {
                    ydkc.setStorageType(StorageType);
                }
                ydkc.setStorageCode(BinOne.getBinNo());
                ConfStorType storType = wmsRedisUtil.queryStorType(BinOne.getGoodsStorTypeNo(), BinOne.getWarehouseCode());
                ydkc.setStorTypeNo(BinOne.getGoodsStorTypeNo());
                ydkc.setStorTypeName(storType.getStorTypeName());
                ydkc.setImBatchNo(imBatchNo);
                ydkc.setUniqueNo(WmsStockUtil.getUniqueNo(ydkc));
                log.info("第{}次循环，物料：{}:新库存：{}", i++, busiTaskIm.getMaterialCode(), JSON.toJSONString(ydkc));
                busiStockService.save(ydkc);
            }
            if (StringUtils.isNotBlank(Attr2)){
                if (!CommonConstantLW.SX_GAO_JIA_QU.equals(Attr2)){
                    // 添加新任务
                    BusiTaskIm one1 = new BusiTaskIm();
                    BeanUtils.copyProperties(busiTaskIm, one1);
                    one1.setAttr2(null);
                    if (StringUtils.isNotBlank(MBStackNo)) {
                        one1.setStackNo(MBStackNo);
                    } else {
                        one1.setStackNo(imBatchNo);
                    }
                    one1.setImBatchNo(imBatchNo);
                    one1.setSourceStackNo(busiTaskIm.getStackNo());
                    one1.setCompleteNum(new BigDecimal(0));
                    one1.setTaskNum(wcNum);
                    one1.setBoxNum(wcNum.intValue());
                    one1.setTaskStatus(CommonConstantLW.TASK_STATUS_WWC_EN);
                    one1.setTarType(BinOne.getGoodsStorTypeNo());
                    one1.setTarStorage(BinOne.getBinNo());
                    one1.setSourceType(BinOne.getGoodsStorTypeNo());
                    one1.setSourceStorage(BinOne.getBinNo());
                    one1.setAttr2(Attr2);
                    one1.setId("");
                    one1.setCreateTime(null);
                    one1.setCreateBy("");
                    one1.setSackCode(sackCode);
                    busiTaskImService.save(one1);
                }
            }
            if (logSize.compareTo(BigDecimal.ZERO) == 0) {
                break;
            }
        }
        return "";
    }

    /**
     * SX装车保存
     *
     * @param apiEntity
     * @return
     */
    private String sxRCFangdai(ApiEntity apiEntity) {
        String query03 = apiEntity.getQuery03(); // 叉板
        String query04 = apiEntity.getQuery04(); // 仓库
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getStackNo, query03);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        qwTaskIm.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
        qwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
        List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
        if (CollectionUtil.isEmpty(list)) {
            throw new JeecgBootException("T001(160):查询不到任务信息");
        }
        BusiTaskIm busiTaskIm = list.get(0);
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm2 = new LambdaQueryWrapper<>();
        qwTaskIm2.eq(BusiTaskIm::getImBatchNo, busiTaskIm.getImBatchNo());
        qwTaskIm2.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        qwTaskIm2.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
        qwTaskIm2.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
        List<BusiTaskIm> list2 = busiTaskImService.list(qwTaskIm);
        for (BusiTaskIm taskIm : list2) {
            taskIm.setAttr7("1");
        }
        busiTaskImService.updateBatchById(list2);
        return "";
    }

    /**
     * SX装车保存
     *
     * @param apiEntity
     * @return
     */
    private String SXzhuangchebaocun(ApiEntity apiEntity) {
        // 添加装车人
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            login = new LoginUser();
            login.setUsername("admin");
        }
        String query05 = apiEntity.getQuery05(); // 目标仓位
        String query06 = apiEntity.getQuery06(); // 箱号
        String query07 = apiEntity.getQuery07(); // 仓库
        String query08 = apiEntity.getQuery08(); // 车牌号
        String query03 = apiEntity.getQuery03(); // 车辆照片

        if (query07.equals("PMZ")) {
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm3 = new LambdaQueryWrapper<>();
            qwTaskIm3.eq(BusiTaskIm::getImBatchNo, query06);
            qwTaskIm3.in(BusiTaskIm::getAttr2,
                    CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                    CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                    CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);
            qwTaskIm3.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
            qwTaskIm3.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
            List<BusiTaskIm> list1 = busiTaskImService.list(qwTaskIm3);
            if (CollectionUtil.isEmpty(list1)) {
                throw new JeecgBootException("T001(161):查询不到任务信息");
            }
            LambdaQueryWrapper<BusiWorkLogInfo> objectLambdaQueryWrapper = new LambdaQueryWrapper<>();
            objectLambdaQueryWrapper.eq(BusiWorkLogInfo::getWorkNo, query06);
            objectLambdaQueryWrapper.like(BusiWorkLogInfo::getWorkSeq, list1.get(0).getSackCode());
            List<BusiWorkLogInfo> list = iBusiWorkLogInfoService.list(objectLambdaQueryWrapper);
            if (CollectionUtil.isNotEmpty(list)) {
                // 查询任务
                BigDecimal sl1 = new BigDecimal(0);
                for (BusiWorkLogInfo busiWorkLogInfo : list) {
                    sl1 = sl1.add(new BigDecimal(busiWorkLogInfo.getQuery19()));
                }
                BigDecimal sl2 = new BigDecimal(0);
                for (BusiTaskIm busitaskim : list1) {
                    sl2 = sl2.add(busitaskim.getTaskNum());
                }
                if (sl1.compareTo(sl2) != 0) {
                    throw new JeecgBootException("T001(162):捆包数量不等于物流捆包计划数");
                }
            }
        }


        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getImBatchNo, query06);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
//        qwTaskIm.eq(BusiTaskIm::getAttr2,CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
        qwTaskIm.in(BusiTaskIm::getAttr2,
                CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);
        qwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
        List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);



        if (CollectionUtil.isEmpty(list)) {
            throw new JeecgBootException("T001(163):查询不到任务信息");
        }

        for (BusiTaskIm busiTaskIm : list) {
            //用冻结的方法
            boolean stockFlag = stockFreezeService.checkStockFreeze(busiTaskIm.getStackNo());
            if (stockFlag) {
                throw new JeecgBootException(busiTaskIm.getStackNo() + "该叉板已冻不允许捆包!");
            }
        }


        BusiTaskIm busiTaskIm2 = list.get(0);
        LambdaQueryWrapper<BaseGoods> baseGoodsLambdaQueryWrapper = new LambdaQueryWrapper<>();
        baseGoodsLambdaQueryWrapper.eq(BaseGoods::getMaterialCode, busiTaskIm2.getMaterialCode());
        BaseGoods gos = baseGoodsService.getOne(baseGoodsLambdaQueryWrapper);
        if (StringUtil.isNotEmpty(gos.getGoodsGroup())) {
            if (gos.getGoodsGroup().equals("日产")) {
                if (StringUtil.isEmpty(busiTaskIm2.getAttr7())) {
                    throw new JeecgBootException("T001(164):日产物料需要先进行防呆校验");
                }
            }
        }

        LambdaQueryWrapper<BaseBin> basebinwrapper = new LambdaQueryWrapper<>();
        basebinwrapper.eq(BaseBin::getWarehouseCode, query07);
        basebinwrapper.eq(BaseBin::getGoodsStorTypeNo, "900");
        BaseBin BinOne = baseBinService.getOne(basebinwrapper, false);
        List<BusiScanLogWv> BusiScanListsave = new ArrayList<>();
        String attr2 = "";
        String stacknos = "";


        Map<String, List<BusiTaskIm>> collect = list.stream().collect(groupingBy(item -> item.getMaterialCode()));
        List<DictModel> sx_chaxun_chengzhong = dictService.getDictItems("SX_CHAXUN_CHENGZHONG");
        String[] stringArray = new String[sx_chaxun_chengzhong.size()];
        for (int i = 0; i < sx_chaxun_chengzhong.size(); i++) {
            DictModel dictModel = sx_chaxun_chengzhong.get(i);
            stringArray[i] = dictModel.getValue();
        }
        for (Map.Entry<String, List<BusiTaskIm>> mentry : collect.entrySet()) {
            List<BusiTaskIm> value = mentry.getValue();
            LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query07);
            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, mentry.getKey());
            BusiScanquerywrapper.eq(BusiScanLogWv::getLinkNo, value.get(0).getStackNo());
            BusiScanquerywrapper.in(BusiScanLogWv::getMarkType,
                    CommonConstantLW.SX_DAI_ZHUANG_CHE_QU,
                    CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                    CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);
            List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
            if (CollectionUtil.isNotEmpty(BusiScanList)) {
                BusiScanLogWv busiScanLogWv = BusiScanList.get(0);
                if (StringUtils.isEmpty(busiScanLogWv.getAttr2())) {
                    String[] split = stringArray;
                    if ("PMZ".equals(query07) && Arrays.asList(split).contains(list.get(0).getImMaterialType())) {
                        throw new JeecgBootException("T001(165):需要先称重");
                    }
                }
                BusiScanListsave.addAll(BusiScanList);
            }
        }

        for (BusiTaskIm busiTaskIm : list) {
            attr2 = busiTaskIm.getAttr2();
            if (StringUtils.isEmpty(stacknos)) {
                stacknos = busiTaskIm.getStackNo();
            } else {
                stacknos = stacknos + "," + busiTaskIm.getStackNo();
            }

        }
        if (CollectionUtil.isNotEmpty(BusiScanListsave)) {
            sxxuliehaoyidong(BusiScanListsave, CommonConstantLW.SX_YI_ZHUANG_CHE_QU, "");
            ApiEntity apiEntity1 = new ApiEntity();
            apiEntity1.setUserNO(login.getUsername()); // 目标仓位
            apiEntity1.setQuery03(BinOne.getBinNo()); // 目标仓位
            apiEntity1.setQuery27(stacknos); // 箱号
            apiEntity1.setQuery26(attr2); // 类型query09
            apiEntity1.setQuery28(query08); // 车牌号
            apiEntity1.setQuery25(query03); // 类型
            apiEntity1.setQuery30(CommonConstantLW.TASK_JIANYAN_QR);
            jipei(apiEntity1);
        }
        List<BusiTaskIm> listsave = new ArrayList<>();
        for (BusiTaskIm busiTaskIm : list) {
            BusiTaskIm busiTaskIm1 = new BusiTaskIm();
            BeanUtils.copyProperties(busiTaskIm, busiTaskIm1);
            busiTaskIm1.setAttr2(CommonConstantLW.SX_YI_ZHUANG_CHE_QU);
            busiTaskIm1.setAttr3(query08);
            busiTaskIm1.setSourceType(BinOne.getGoodsStorTypeNo());
            busiTaskIm1.setSourceStorage(BinOne.getBinNo());
            busiTaskIm1.setTarType(BinOne.getGoodsStorTypeNo());
            busiTaskIm1.setTarStorage(BinOne.getBinNo());
            busiTaskIm1.setTaskStatus(CommonConstantLW.TASK_STATUS_WWC_EN);
            busiTaskIm1.setId(null);
            listsave.add(busiTaskIm1);
        }
        if (CollectionUtil.isNotEmpty(listsave)) {
            busiTaskImService.saveBatch(listsave);
        }
        return "";
    }


    /**
     * SX取消装车
     *
     * @param apiEntity
     * @return
     */
    private String SXquxiaozhuangche(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 柜号
        String query04 = apiEntity.getQuery04(); // 叉板号
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.eq(BusiTaskIm::getImBatchNo, query04);
        qwTaskIm.eq(BusiTaskIm::getWarehouseCode, query02);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        qwTaskIm.eq(BusiTaskIm::getSourceType, "900");
        qwTaskIm.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_YI_ZHUANG_CHE_QU);
        List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
        if (CollectionUtil.isEmpty(list)) {
            throw new JeecgBootException("T001(166):任务查询失败");
        }
        // 序列号移动
        List<String> collect = list.stream().map(BusiTaskIm::getStackNo).collect(Collectors.toList());
        String join = String.join(",", collect);
        List<BusiScanLogWv> BusiScanList2 = new ArrayList<>();
        LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
        BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02);
        BusiScanquerywrapper.in(BusiScanLogWv::getLinkNo, Arrays.asList(join.split(",")));
        BusiScanquerywrapper.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_YI_ZHUANG_CHE_QU);
        List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
        if (CollectionUtil.isEmpty(BusiScanList)) {
            LambdaQueryWrapper<BusiScanLogWvHis> ScanHisquerywrapper = new LambdaQueryWrapper<>();
            ScanHisquerywrapper.eq(BusiScanLogWvHis::getAttr3, query02);
            ScanHisquerywrapper.in(BusiScanLogWvHis::getLinkNo, Arrays.asList(join.split(",")));
            List<BusiScanLogWvHis> list1 = busiScanLogWvHisService.list(ScanHisquerywrapper);
            if (CollectionUtil.isNotEmpty(list1)) {
                for (BusiScanLogWvHis busiScanLogWvHis : list1) {
                    BusiScanLogWv busiScanLogWv = new BusiScanLogWv();
                    BeanUtils.copyProperties(busiScanLogWvHis, busiScanLogWv);
                    BusiScanList2.add(busiScanLogWv);
                }
            }
        } else {
            BusiScanList2.addAll(BusiScanList);
        }
        if (CollectionUtil.isNotEmpty(BusiScanList2)) {
            String wz = CommonConstantLW.SX_XIA_JIA_TUI_HUI;
            if (query02.equals("PMZ")) {
                wz = CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE;
            }
            if (CollectionUtil.isNotEmpty(BusiScanList)) {
                sxxuliehaoyidong(BusiScanList2, wz, "");
            } else {
                sxxuliehaoyidong2(BusiScanList2, wz);
            }
        } else {
            throw new JeecgBootException("T001(167):序列号找回失败");
        }

        LambdaQueryWrapper<BaseBin> basebinwrapper = new LambdaQueryWrapper<>();
        basebinwrapper.eq(BaseBin::getWarehouseCode, query02);
        basebinwrapper.eq(BaseBin::getGoodsStorTypeNo, "800");
        BaseBin BinOne = baseBinService.getOne(basebinwrapper, false);
        ConfStorType storType = wmsRedisUtil.queryStorType(BinOne.getGoodsStorTypeNo(), BinOne.getWarehouseCode());

        // 开始回退已装车任务
        log.info("开始回退已装车任务: {}", JSON.toJSONString(list));
        int i = 0;
        for (BusiTaskIm busiTaskIm : list) {
            String boxNo = busiTaskIm.getStackNo();
            ApiEntity apiEntity1 = new ApiEntity();
            apiEntity1.setQuery03(BinOne.getBinNo()); // 目标仓位
            apiEntity1.setQuery27(boxNo); // 箱号
            apiEntity1.setQuery28(null); // 车牌号
            apiEntity1.setQuery26(CommonConstantLW.SX_YI_ZHUANG_CHE_QU); // 类型
            apiEntity1.setQuery30(CommonConstantLW.TASK_JIANYAN_QR);
            jipei(apiEntity1);

            // 添加新任务
            BusiTaskIm one1 = new BusiTaskIm();
            BeanUtils.copyProperties(busiTaskIm, one1);
            one1.setSourceStackNo(busiTaskIm.getStackNo());
            one1.setCompleteNum(new BigDecimal(0));
            if (query02.equals("PMZ")) {
                one1.setAttr2(CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE);
            } else {
                one1.setAttr2(CommonConstantLW.SX_XIA_JIA_TUI_HUI);
            }
            one1.setTarType(BinOne.getGoodsStorTypeNo());
            one1.setTarStorage(BinOne.getBinNo());
            one1.setSourceType(BinOne.getGoodsStorTypeNo());
            one1.setSourceStorage(BinOne.getBinNo());
            one1.setId("");
            one1.setCreateTime(null);
            one1.setCreateBy("");
            busiTaskImService.save(one1);
            // 库存
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getStackNo, busiTaskIm.getStackNo());
            qwStockWv.eq(BusiStockWv::getMaterialCode, busiTaskIm.getMaterialCode());
            qwStockWv.eq(BusiStockWv::getStorTypeNo, "900");
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            qwStockWv.eq(BusiStockWv::getStorageType, STOCK_STATUS_ZY);
            List<BusiStockWv> stockWvs = busiStockWvService.list(qwStockWv);
            log.info("取消装车：库存条数：{}-第{}次循环-{}", stockWvs.size(), i++, JSON.toJSONString(stockWvs));
            if (stockWvs != null && !stockWvs.isEmpty()) {
                for (BusiStockWv stockWv : stockWvs) {
                    busiStockService.saveFkc(stockWv, stockWv.getStockNum(), busiTaskIm.getLinkNo());
                    // 添加新库存
                    BusiStock ydkc = new BusiStock();
                    BeanUtils.copyProperties(stockWv, ydkc);
                    ydkc.setStorageCode(BinOne.getBinNo());
                    ydkc.setStorTypeNo(BinOne.getGoodsStorTypeNo());
                    ydkc.setStorTypeName(storType.getStorTypeName());
                    ydkc.setUniqueNo(WmsStockUtil.getUniqueNo(ydkc));
                    busiStockService.save(ydkc);
                }
            }
        }
        return "";
    }

    /**
     * SX捆包解捆
     *
     * @param apiEntity
     * @return
     */
    private String SXkunbaojiekun(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 物料-_序列号
        String query04 = apiEntity.getQuery04(); // 叉板号

        LambdaQueryWrapper<BaseBin> basebinwrapper = new LambdaQueryWrapper<>();
        basebinwrapper.eq(BaseBin::getWarehouseCode, query02);
        basebinwrapper.eq(BaseBin::getGoodsStorTypeNo, "700");
        BaseBin BinOne = baseBinService.getOne(basebinwrapper, false);
        if (BinOne == null) {
            throw new JeecgBootException("T001(168):700类型仓位不存在");
        }

        ArrayList<BusiScanLogWv> objectssaomiaoxueliehao = new ArrayList<>();
        log.info("SX捆包解捆-Two-截取：query03 -:{}", query03);
        if (StringUtil.isNotEmpty(query03)) {
            String[] split1 = query03.split(",");
            for (String s : split1) {
                BusiScanLogWv busiScanLogWv = getBusiScanLogWv(s, "T001(169):扫描序列号中物料为空!", "T001(170):扫描序列号中序列号为空!");
                objectssaomiaoxueliehao.add(busiScanLogWv);
            }
        } else {
            throw new JeecgBootException("T001(171):扫描序列号为空!");
        }

        List<BusiScanLogWv> scanLogWvsall = new ArrayList<>();
        List<BusiTaskIm> taskImsall = new ArrayList<>();
        Map<String, List<BusiScanLogWv>> collect = objectssaomiaoxueliehao.stream().collect(groupingBy(item -> item.getAttr4()));
        for (Map.Entry<String, List<BusiScanLogWv>> mentry : collect.entrySet()) {
            String goodsNo = mentry.getKey();
            List<BusiScanLogWv> value = mentry.getValue();
            String str = "";
            for (BusiScanLogWv busiScanLogWv : value) {
                if (StringUtil.isEmpty(str)) {
                    str = busiScanLogWv.getMarkNo();
                } else {
                    str = str + "," + busiScanLogWv.getMarkNo();
                }
            }
            LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
            BusiScanquerywrapper.in(BusiScanLogWv::getMarkNo, Arrays.asList(str.split(","))); // SN
            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, goodsNo); // 物料
            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02); // 仓库
            List<BusiScanLogWv> list1 = busiScanLogWvService.list(BusiScanquerywrapper);
            if (CollectionUtils.isEmpty(list1)) {
                throw new JeecgBootException("T001(172):查询到了序列号库存为空");
            } else {
                if (list1.size() != str.split(",").length) {
                    throw new JeecgBootException(String.format("T001(173):%s：序列号库存数与扫描序列号数不相等%s", list1.size(),str.split(",").length));
                }
            }

            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getMaterialCode, goodsNo);
            qwTaskIm.eq(BusiTaskIm::getImBatchNo, query04);
            qwTaskIm.in(BusiTaskIm::getAttr2, CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
            qwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
            List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
            if (CollectionUtil.isEmpty(list)) {
                throw new JeecgBootException(String.format("T001(174):%s,%s:1根据物料和关联单号查询不到任务！", query04,goodsNo));
            }
            // 获取本次解捆总数量
            // todo 序列号数量是小数可能出现问题
//            int snNum = list1.stream().mapToInt(item -> Integer.parseInt(item.getAttr5())).sum();
            BigDecimal snNum = list1.stream().map(BusiScanLogWv::getAttr5)
                    .map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add);
            // 获取本次解捆总任务数量
            BigDecimal taskNum = list.stream().map(item -> item.getTaskNum().subtract(item.getCompleteNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
//            if (taskNum.intValue() < snNum) {
//                throw new JeecgBootException(goodsNo + "物料" + taskNum + "：3未完成任务数量与序列数量不一致！序列号数量：" + snNum);
//            }
            if (taskNum.compareTo(snNum) < 0) {
                throw new JeecgBootException(String.format("T001(175):%s物料,%s：3未完成任务数量与序列数量不一致！序列号数量：%s", goodsNo,taskNum,snNum));
            }

            scanLogWvsall.addAll(list1);
            taskImsall.addAll(list);
        }

        Map<String, List<BusiScanLogWv>> listMap = scanLogWvsall.stream().collect(groupingBy(BusiScanLogWv::getAttr4, toList()));

        Map<String, List<BusiTaskIm>> taskMap = taskImsall.stream().collect(groupingBy(BusiTaskIm::getMaterialCode, toList()));

        for (Map.Entry<String, List<BusiScanLogWv>> entry : listMap.entrySet()) {
            String key = entry.getKey();
            List<BusiScanLogWv> value = entry.getValue();
            // todo 序列号数量是小数可能出现问题
//            int snNum = value.stream().mapToInt(item -> Integer.parseInt(item.getAttr5())).sum();
            BigDecimal snNum = value.stream().map(BusiScanLogWv::getAttr5)
                    .map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add);
            List<BusiTaskIm> taskIms = taskMap.get(key);
            String busi_task_im = generateCodeUtil.generateCode("busi_task_im", CommonConstantLW.SX_DAI_KUN_BAO_QU);
            System.out.println(taskIms);
            System.out.println(BinOne);
            System.out.println(snNum);
            System.out.println(busi_task_im);
            System.out.println(scanLogWvsall);
            SXkunbaorenwuwancheng(taskIms, BinOne,
                    snNum,
                    busi_task_im, null,
                    CommonConstantLW.SX_KUN_BAO_JIE_KUN,
                    null,
                    null);
            sxxuliehaoyidong(value, CommonConstantLW.SX_KUN_BAO_JIE_KUN, busi_task_im);
        }
        // 进行回退包材
        if (StringUtil.isNotEmpty(query04)) {
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.eq(BusiTaskIm::getImBatchNo, query04);
            qwTaskIm.in(BusiTaskIm::getAttr2, CommonConstantLW.SX_QU_XIAO_ZHUANG_CHE, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
            qwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
            List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
            if (list.size() == 0) {
                LambdaQueryWrapper<BusiImBox> objectLambdaQueryWrapper = new LambdaQueryWrapper<>();
                objectLambdaQueryWrapper.eq(BusiImBox::getAttr1, CommonConstantLW.SX_BAO_CAI_KOU_CHU);
                objectLambdaQueryWrapper.eq(BusiImBox::getCharg, query04);
                List<BusiImBox> list1 = busiImBoxService.list(objectLambdaQueryWrapper);
                if (CollectionUtil.isNotEmpty(list1)) {
                    for (BusiImBox busiImBox : list1) {
                        BusiImBox busiImBox1 = new BusiImBox();
                        BeanUtils.copyProperties(busiImBox, busiImBox1);
                        busiImBox1.setPdNum(new BigDecimal(1).negate()); // 数量
                        busiImBox1.setBoxNum(new BigDecimal(1).negate()); // 数量
                        busiImBox1.setId("");
                        busiImBoxService.save(busiImBox1);
                    }
                }
            }
        }
        try {
            log.info("解捆推送Sap：{}", query04);
            Result<?> result = lwPushItemService.postDataTosxSap(query04, "kunbaojiekun", null, null, null);
            log.info("解捆推送Sap响应response：{}", JSON.toJSONString(result));
        } catch (Exception e) {
            log.error("e: ", e);
        }
        return "";
    }

    public List<BusiScanLogWv> mergeSupplyPlans(List<BusiScanLogWv> busiscanlogwv) {
        Map<String, BusiScanLogWv> mergedMap = new HashMap<>();

        for (BusiScanLogWv busiOmInfo : busiscanlogwv) {
            String key = busiOmInfo.getAttr4();
            mergedMap.merge(key, busiOmInfo, (existingPlan, newPlan) -> {
                existingPlan.setMarkNo(existingPlan.getMarkNo() + "," + newPlan.getMarkNo());
                return existingPlan;
            });
        }
        return new ArrayList<>(mergedMap.values());
    }

    /**
     * SX产业下架退回组托
     *
     * @param apiEntity
     * @return
     */
    private String SXxiajiatuihui(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // SKU_-序列号,SKU_-序列号
        String query05 = apiEntity.getQuery05(); // 叉板
        String query06 = apiEntity.getQuery06(); // 库位属性
        String query07 = apiEntity.getQuery07(); // 打印机IP
        String query08 = apiEntity.getQuery08(); // 柜号

        // 生成合板码
        ApiEntity banhaoapiEntity1 = new ApiEntity();
        banhaoapiEntity1.setQuery01(query02);
        String HBQr = sxLihuoshengchengbanhao(banhaoapiEntity1);
        // 查询任务
        String[] StackNo = query05.split(",");
        String[] split1 = query03.split(",");
        String[] aus = new String[split1.length];
        int index = 0;
        for (String s : split1) {
            String[] split = s.split("_-");
            aus[index] = split[0];
            index ++ ;
        }
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.in(BusiTaskIm::getMaterialCode, Arrays.asList(aus));
        qwTaskIm.eq(BusiTaskIm::getLinkNo, query08);
        qwTaskIm.eq(BusiTaskIm::getWarehouseCode, query02);
        qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        qwTaskIm.eq(BusiTaskIm::getSourceType, "700");
        qwTaskIm.and(q -> {
            q.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_KUN_BAO_JIE_KUN)
                    .or().eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_KUN_BAO_QU);
        });
        List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
        if (CollectionUtil.isEmpty(list)) {
            throw new JeecgBootException("T001(176):查询不到任务信息");
        }


        LambdaQueryWrapper<BaseBin> basebinwrapper = new LambdaQueryWrapper<>();
        basebinwrapper.eq(BaseBin::getWarehouseCode, query02);
        basebinwrapper.eq(BaseBin::getGoodsStorTypeNo, "700");
        BaseBin BinOne = baseBinService.getOne(basebinwrapper, false);
        List<BusiScanLogWv> BusiScanList = getBusiScanLogWvs(BinOne, query03);

        List<BusiScanLogWv> scanLogWvsall = new ArrayList<>();
        List<BusiTaskIm> taskImsall = new ArrayList<>();
        Map<String, List<BusiScanLogWv>> collect = BusiScanList.stream().collect(groupingBy(item -> item.getAttr4()));
        for (Map.Entry<String, List<BusiScanLogWv>> mentry : collect.entrySet()) {
            String goodsNo = mentry.getKey();
            List<BusiScanLogWv> value = mentry.getValue();
            String str = "";
            for (BusiScanLogWv busiScanLogWv : value) {
                if (StringUtil.isEmpty(str)) {
                    str = busiScanLogWv.getMarkNo();
                } else {
                    str = str + "," + busiScanLogWv.getMarkNo();
                }
            }
            LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
            BusiScanquerywrapper.in(BusiScanLogWv::getMarkNo, Arrays.asList(str.split(","))); // SN
            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, goodsNo); // 物料
            BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02); // 仓库
            List<BusiScanLogWv> list1 = busiScanLogWvService.list(BusiScanquerywrapper);
            if (CollectionUtils.isEmpty(list1)) {
                throw new JeecgBootException("T001(178):查询到了序列号库存为空");
            } else {
                if (list1.size() != str.split(",").length) {
                    throw new JeecgBootException(String.format("T001(179):%s：序列号库存数与扫描序列号数不相等%s", list1.size(),str.split(",").length));
                }
            }


            LambdaQueryWrapper<BusiTaskIm> qwTaskIm2 = new LambdaQueryWrapper<>();
            qwTaskIm2.eq(BusiTaskIm::getMaterialCode, goodsNo);
            qwTaskIm2.eq(BusiTaskIm::getLinkNo, query08);
            // TODO 4-14 修改逆向流程发现解捆之后再捆包没有查询到任务才修改
            qwTaskIm2.in(BusiTaskIm::getAttr2,
                    CommonConstantLW.SX_KUN_BAO_JIE_KUN,
                    CommonConstantLW.SX_DAI_KUN_BAO_QU);
//            qwTaskIm.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_KUN_BAO_QU);
            qwTaskIm2.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
            qwTaskIm2.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
            List<BusiTaskIm> list2 = busiTaskImService.list(qwTaskIm);
            if (CollectionUtil.isEmpty(list2)) {
                throw new JeecgBootException(String.format("T001(180):%s：%s:1根据物料和关联单号查询不到任务！", query06,goodsNo));
            }


            // 查询任务
            // todo 序列号数量是小数可能出现问题
//            int snNum = list1.stream().mapToInt(item -> Integer.parseInt(item.getAttr5())).sum();

            BigDecimal snNum = list1.stream().map(BusiScanLogWv::getAttr5)
                    .map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal taskNum = list2.stream().map(item -> item.getTaskNum().subtract(item.getCompleteNum())).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (taskNum.compareTo(snNum) < 0) {
                throw new JeecgBootException(String.format("T001(181):%s:物料,%s：3未完成任务数量与序列数量不一致！序列号数量：%s", goodsNo,taskNum,snNum));
            }

            scanLogWvsall.addAll(list1);
            taskImsall.addAll(list2);
        }
        Map<String, List<BusiScanLogWv>> listMap = scanLogWvsall.stream().collect(groupingBy(BusiScanLogWv::getAttr4, toList()));

        Map<String, List<BusiTaskIm>> taskMap = taskImsall.stream().collect(groupingBy(BusiTaskIm::getMaterialCode, toList()));

        for (Map.Entry<String, List<BusiScanLogWv>> entry : listMap.entrySet()) {
            String key = entry.getKey();
            List<BusiScanLogWv> value = entry.getValue();
            // todo 序列号数量是小数可能出现问题
            BigDecimal snNum = value.stream().map(BusiScanLogWv::getAttr5)
                    .map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add);
//            int snNum = value.stream().mapToInt(item -> Integer.parseInt(item.getAttr5())).sum();
            List<BusiTaskIm> taskIms = taskMap.get(key);
            String BH = sxshengchengchaban("Y", null, key, "PMZ");
            log.info("退回组托保存任务完成：任务： {}-snNum数量：{}-和半码：{}-箱码：{}-序列号：{}", JSON.toJSONString(taskIms), snNum, HBQr, BH, JSON.toJSONString(value));
            SXkunbaorenwuwancheng(taskIms,
                    BinOne,
                    snNum,
                    HBQr,
                    null,
                    CommonConstantLW.SX_XIA_JIA_TUI_HUI,
                    BH,
                    null);
            sxxuliehaoyidong(value, CommonConstantLW.SX_XIA_JIA_TUI_HUI, BH);
        }

        // 打印
        ApiEntity banhaoapiEntity2 = new ApiEntity();
        banhaoapiEntity2.setQuery01(query05);
        banhaoapiEntity2.setListType("CHABANBIAOQIAN4");
        LocalDate printtoday = LocalDate.now();
        DateTimeFormatter printformatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
        String printdateStr = printtoday.format(printformatter);
        banhaoapiEntity2.setQuery04(printdateStr); //年月日
        banhaoapiEntity2.setQuery07(HBQr); // 叉板号
        banhaoapiEntity2.setQuery30(query07); // 打印机IP
        wmsPrintUtil.SXprintHttpOrTcp(banhaoapiEntity2);
        return "";
    }

    @NotNull
    private static List<BusiScanLogWv> getBusiScanLogWvs(BaseBin BinOne, String query03) {
        if (BinOne == null) {
            throw new JeecgBootException("T001(177):查询不到存储类型为700的仓位");
        }
        // 查询序列号
        String[] XLH = query03.split(",");
        List<BusiScanLogWv> BusiScanList = new ArrayList<>();
        for (String s : XLH) {
            BusiScanLogWv busiScanLogWv = new BusiScanLogWv();
            String[] split = s.split("_-");
            busiScanLogWv.setAttr4(split[0]);
            busiScanLogWv.setMarkNo(split[1]);
            BusiScanList.add(busiScanLogWv);
        }
        return BusiScanList;
    }


    /**
     * SX下架退回上架
     *
     * @param apiEntity
     * @return
     */
    private String SXchongxinshangjia(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 板号
        String query04 = apiEntity.getQuery04(); // 仓位
//        String query05 = apiEntity.getQuery05(); // 合板板号
        if(!"PMZ".equals(query02)){
            String[] split = query03.split(",");
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.in(BusiTaskIm::getStackNo, Arrays.asList(split));
            qwTaskIm.eq(BusiTaskIm::getWarehouseCode, query02);
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
            qwTaskIm.and(new java.util.function.Consumer<LambdaQueryWrapper<BusiTaskIm>>() {
                @Override
                public void accept(LambdaQueryWrapper<BusiTaskIm> q) {
                    q.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_XIA_JIA_TUI_HUI)
                            .or().eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_KUN_BAO_QU)
                            .or().eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
                }
            });
            List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);

            //根据叉板查询最后一条叉板
            LambdaQueryWrapper<BusiTaskImHis> busiTaskImHisLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiTaskImHisLambdaQueryWrapper.eq(BusiTaskImHis::getImBatchNo, query03);
            busiTaskImHisLambdaQueryWrapper.eq(BusiTaskImHis::getTaskType, "faliao");
            busiTaskImHisLambdaQueryWrapper.orderByDesc(BusiTaskImHis::getCreateTime);
            BusiTaskImHis tuihui = busiTaskImHisService.getOne(busiTaskImHisLambdaQueryWrapper, false);


            for (BusiTaskIm busiTaskIm : list) {
                String boxNo = busiTaskIm.getStackNo();
                ApiEntity apiEntity1 = new ApiEntity();
                apiEntity1.setQuery03(query04); // 目标仓位
                apiEntity1.setQuery29("TH"); // 退回标识
                apiEntity1.setQuery27(boxNo); // 箱号
                apiEntity1.setQuery15(query02); //仓库
                apiEntity1.setQuery30(CommonConstantLW.TASK_JIANYAN_QR);
                SXjipei(apiEntity1);
                try {
                    CompletableFuture.runAsync(() -> {
                        Result<?> result = lwPushItemService.postDataTosxSap(query03, "xaijiatuihuifaliao", null, null, tuihui.getSackCode());
                    });
                } catch (Exception e) {
                    log.error("e: ", e);
                }
                // 序列号移动
                LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02);
                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, busiTaskIm.getMaterialCode());
                BusiScanquerywrapper.in(BusiScanLogWv::getLinkNo, busiTaskIm.getStackNo());
                BusiScanquerywrapper.and(new java.util.function.Consumer<LambdaQueryWrapper<BusiScanLogWv>>() {
                    @Override
                    public void accept(LambdaQueryWrapper<BusiScanLogWv> q) {
                        q.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_XIA_JIA_TUI_HUI)
                                .or().eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_DAI_KUN_BAO_QU)
                                .or().eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
                    }
                });
                List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
                if (CollectionUtil.isNotEmpty(BusiScanList)) {
                    sxxuliehaoyidong(BusiScanList, CommonConstantLW.SX_GAO_JIA_QU, "");
                }

                // 退回计划单生成发料数量
                LambdaQueryWrapper<BusiOmInfo> BusiOmInfoQueryWrapper = new LambdaQueryWrapper<>();
                BusiOmInfoQueryWrapper.eq(BusiOmInfo::getOmNo, busiTaskIm.getLinkNo());
                BusiOmInfoQueryWrapper.eq(BusiOmInfo::getMaterialCode, busiTaskIm.getMaterialCode());
                BusiOmInfoQueryWrapper.eq(BusiOmInfo::getLineItemNo, busiTaskIm.getLinkLineItemNo());
                BusiOmInfo one = omInfoService.getOne(BusiOmInfoQueryWrapper, false);
                System.out.println("one:" + JSON.toJSONString(one));
                if (one != null) {
                    BigDecimal subtract = one.getGenNum().subtract(busiTaskIm.getTaskNum());
                    one.setCompleteNum(subtract);
                    one.setGenNum(subtract);
                    one.setStatus("未完成");
                    System.out.println("one2:" + JSON.toJSONString(one));
                    omInfoService.updateById(one);
                    LambdaQueryWrapper<BusiOm> objectLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    objectLambdaQueryWrapper.eq(BusiOm::getOmNo, busiTaskIm.getLinkNo());
                    List<BusiOm> list1 = busiOmService.list(objectLambdaQueryWrapper);
                    System.out.println("list1:" + JSON.toJSONString(list1));
                    if (CollectionUtil.isNotEmpty(list1)) {
                        BusiOm busiOm = list1.get(0);
                        busiOm.setStatus("未完成");
                        System.out.println("busiOm:" + JSON.toJSONString(busiOm));
                        busiOmService.updateById(busiOm);
                    }
                }
            }
        }else {

            LambdaQueryWrapper<BaseBin> basebinwrapper = new LambdaQueryWrapper<>();
            basebinwrapper.eq(BaseBin::getWarehouseCode, query02);
            basebinwrapper.eq(BaseBin::getBinNo, query04);
            BaseBin BinOne = baseBinService.getOne(basebinwrapper, false);
            if(BinOne == null){
                throw new JeecgBootException(String.format("T001(182):查询不到%s的仓位", query04));
            }

            String[] split = query03.split(",");
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
            qwTaskIm.in(BusiTaskIm::getStackNo, Arrays.asList(split));
            qwTaskIm.eq(BusiTaskIm::getWarehouseCode, query02);
            qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
            qwTaskIm.and(new java.util.function.Consumer<LambdaQueryWrapper<BusiTaskIm>>() {
                @Override
                public void accept(LambdaQueryWrapper<BusiTaskIm> q) {
                    q.eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_XIA_JIA_TUI_HUI)
                            .or().eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_KUN_BAO_QU)
                            .or().eq(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
                }
            });
            List<BusiTaskIm> list = busiTaskImService.list(qwTaskIm);
            if(CollectionUtil.isNotEmpty(list)){
                Map<String, List<BusiTaskIm>> collect = list.stream().collect(groupingBy(BusiTaskIm::getStackNo, toList()));

                List<BusiScanLogWv> BusiScanLogWvList = new ArrayList<>();
                for (Map.Entry<String, List<BusiTaskIm>> entry : collect.entrySet()) {
                    LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
                    BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02);
                    BusiScanquerywrapper.in(BusiScanLogWv::getLinkNo, entry.getKey());
                    BusiScanquerywrapper.and(q -> {
                        q.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_XIA_JIA_TUI_HUI)
                                .or().eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_DAI_KUN_BAO_QU)
                                .or().eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
                    });
                    List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
                    if(CollectionUtil.isEmpty(BusiScanList)){
                        throw new JeecgBootException(String.format("T001(183):%s查询不到序列号", entry.getKey()));
                    }
                    BusiScanLogWvList.addAll(BusiScanList);
                }
                Map<String, List<BusiTaskIm>> taskMap = list.stream().collect(groupingBy(BusiTaskIm::getMaterialCode, toList()));

                Map<String, List<BusiScanLogWv>> listMap = BusiScanLogWvList.stream().collect(groupingBy(BusiScanLogWv::getAttr4, toList()));

                for (Map.Entry<String, List<BusiScanLogWv>> entry : listMap.entrySet()) {
                    String key = entry.getKey();
                    List<BusiScanLogWv> value = entry.getValue();
                    // todo 序列号数量是小数可能出现问题
//                    int snNum = value.stream().mapToInt(item -> Integer.parseInt(item.getAttr5())).sum();
                    BigDecimal snNum = value.stream().map(BusiScanLogWv::getAttr5)
                            .map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add);
                    List<BusiTaskIm> taskIms = taskMap.get(key);
//                    String BH = sxshengchengchaban("Y",null,key,"PMZ");
                    BusiTaskIm busiTaskIm = taskIms.get(0);
                    log.info("退回上架任务完成：任务： {}-snNum数量：{}-和半码：{}-箱码：{}-序列号：{}", JSON.toJSONString(taskIms), snNum, busiTaskIm.getImBatchNo(), busiTaskIm.getStackNo(), JSON.toJSONString(value));
                    SXkunbaorenwuwancheng(
                            taskIms,
                            BinOne,
                            snNum,
                            busiTaskIm.getImBatchNo(),
                            null,
                            CommonConstantLW.SX_GAO_JIA_QU,
                            busiTaskIm.getStackNo(),
                            CommonConstantLW.BUSI_STOCK_TYPE_LP
                    );
                    sxxuliehaoyidong(value, CommonConstantLW.SX_GAO_JIA_QU, busiTaskIm.getStackNo());
                }
                try {
                    BusiTaskIm busiTaskIm = list.get(0);
                    CompletableFuture.runAsync(() -> {
                        Result<?> result = lwPushItemService.postDataTosxSap(busiTaskIm.getImBatchNo(), "xjth", null, null, null);
                    });
                } catch (Exception e) {
                    log.error("e: ", e);
                }

                for (BusiTaskIm busiTaskIm : list) {
                    // 退回计划单生成发料数量
                    LambdaQueryWrapper<BusiOmInfo> BusiOmInfoQueryWrapper = new LambdaQueryWrapper<>();
                    BusiOmInfoQueryWrapper.eq(BusiOmInfo::getOmNo, busiTaskIm.getLinkNo());
                    BusiOmInfoQueryWrapper.eq(BusiOmInfo::getMaterialCode, busiTaskIm.getMaterialCode());
                    BusiOmInfoQueryWrapper.eq(BusiOmInfo::getLineItemNo, busiTaskIm.getLinkLineItemNo());
                    BusiOmInfo one = omInfoService.getOne(BusiOmInfoQueryWrapper, false);
                    if (one != null) {
                        BigDecimal subtract = one.getGenNum().subtract(busiTaskIm.getTaskNum());
                        one.setCompleteNum(subtract);
                        one.setGenNum(subtract);
                        one.setStatus("未完成");
                        System.out.println("one2:" + JSON.toJSONString(one));
                        omInfoService.updateById(one);
                        LambdaQueryWrapper<BusiOm> objectLambdaQueryWrapper = new LambdaQueryWrapper<>();
                        objectLambdaQueryWrapper.eq(BusiOm::getOmNo, busiTaskIm.getLinkNo());
                        List<BusiOm> list1 = busiOmService.list(objectLambdaQueryWrapper);
                        System.out.println("list1:" + JSON.toJSONString(list1));
                        if (CollectionUtil.isNotEmpty(list1)) {
                            BusiOm busiOm = list1.get(0);
                            busiOm.setStatus("未完成");
                            System.out.println("busiOm:" + JSON.toJSONString(busiOm));
                            busiOmService.updateById(busiOm);
                        }
                    }

                }
            }
        }
        return "";
    }


    /**
     * 库存转移
     *
     * @param apiEntity
     * @return
     */
    private String SXkucunzhuanyi(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // SKU_-序列号,SKU_-序列号
        String query04 = apiEntity.getQuery04(); // 原仓位
        String query05 = apiEntity.getQuery05(); // 叉板
        String query06 = apiEntity.getQuery06(); // 目标仓位
        String query07 = apiEntity.getQuery07(); // 库位属性
        String query08 = apiEntity.getQuery08(); // 目标叉板
        String query09 = apiEntity.getQuery09(); // 转移类型

        String query10 = apiEntity.getQuery10(); // 库位转移数量
        String query11 = apiEntity.getQuery11(); // 库位转移物料
        String query12 = apiEntity.getQuery12(); // 目标库位

        BaseBin baseBin = baseBinService.getByBinNoOrRfid(query06, query02);
        if (Objects.isNull(baseBin)) {
            throw new JeecgBootException("T001(184):仓位错误!");
        }

        // 查询序列号库存
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        List<String> CB = Arrays.asList(query05.split(","));
        qwStockWv.in(BusiStockWv::getImBatchNo, CB);
        qwStockWv.in(BusiStockWv::getWarehouseCode, query02);
        qwStockWv.eq(BusiStockWv::getStorageCode, query04);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.isNotNull(BusiStockWv::getStorageCode);
        qwStockWv.ne(BusiStockWv::getStorageCode, "");
        List<BusiStockWv> list1 = busiStockWvService.list(qwStockWv);
        if (CollectionUtil.isEmpty(list1)) {
            throw new JeecgBootException("T001(185):查询不到库存信息");
        }
        Map<String, List<BusiStockWv>> listMap = list1.stream().collect(groupingBy(BusiStockWv::getStorageType, toList()));
        if (listMap.containsKey(STOCK_STATUS_ZY)) {
            throw new JeecgBootException("T001(186):占用库存不允许转移");
        }
        BusiStockWv busiStockWv1 = list1.get(0);
        if (query09.equals("XLHSWZY")) {
            LambdaQueryWrapper<BusiStockWv> qwStockWv2 = new LambdaQueryWrapper<>();
            qwStockWv2.eq(BusiStockWv::getStorageCode, query04);
            String[] split = query11.split(",");
            qwStockWv2.in(BusiStockWv::getMaterialCode, Arrays.asList(split));
            qwStockWv2.gt(BusiStockWv::getStockNum, 0);
            List<BusiStockWv> list2 = busiStockWvService.list(qwStockWv2);
            for (BusiStockWv busiStockWv : list2) {
                //用冻结的方法
                boolean stockFlag = stockFreezeService.checkStockFreeze(busiStockWv.getStackNo());
                if (stockFlag) {
                    throw new JeecgBootException(String.format("T001(187):%s所扫序列号叉板被冻结",busiStockWv.getStackNo()));
                }
            }
        } else {
            for (BusiStockWv busiStockWv : list1) {
                boolean stockFlag = stockFreezeService.checkStockFreeze(busiStockWv.getStackNo());
                if (stockFlag) {
                    throw new JeecgBootException(String.format("T001(188):%s该叉板已被冻结想要进行转库或者转仓请先进行解冻!",busiStockWv.getStackNo()));
                }
            }
        }
        //判断序列号库存和整版库存是否一致
        // 调用库存转移和序列号方法
        if (query09.equals("SWZY")) {
            Map<String, List<BusiStockWv>> zyMap = list1.stream().collect(groupingBy(BusiStockWv::getMaterialCode, toList()));
            // 查询目标仓位货物
            LambdaQueryWrapper<BusiStockWv> qwStockWv3 = new LambdaQueryWrapper<>();
            qwStockWv3.eq(BusiStockWv::getStorageCode, query06);
            qwStockWv3.in(BusiStockWv::getWarehouseCode, query02);
            qwStockWv3.gt(BusiStockWv::getStockNum, 0);
            qwStockWv3.isNotNull(BusiStockWv::getStorageCode);
            qwStockWv3.ne(BusiStockWv::getStorageCode, "");
            List<BusiStockWv> list3 = busiStockWvService.list(qwStockWv3);
            if ("PMZ".equals(query02)) {
                if (CollectionUtil.isNotEmpty(list3)) {
                    Map<String, List<BusiStockWv>> tarMap = list3.stream().collect(groupingBy(BusiStockWv::getMaterialCode, toList()));
                    for (Map.Entry<String, List<BusiStockWv>> entry : zyMap.entrySet()) {
                        String goodsNo = entry.getKey();
                        List<BusiStockWv> tarStockWv = tarMap.get(goodsNo);
                        if (tarStockWv != null && !tarStockWv.isEmpty()) {
                            List<BusiStockWv> stockWvs = entry.getValue();
                            for (BusiStockWv stockWv : stockWvs) {
                                for (BusiStockWv busiStockWv : tarStockWv) {
                                    if (!StringUtils.equals(stockWv.getImDate(), busiStockWv.getImDate())) {
                                        throw new JeecgBootException(String.format("T001(213):PMZ入库日期不一致:%s;%s",stockWv.getImDate(),busiStockWv.getImDate()));
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (CollectionUtil.isNotEmpty(list3)) {
                    Integer maxTray = new Integer(StringUtils.isNotBlank(baseBin.getMaxTray()) ? baseBin.getMaxTray() : "1");
                    if (maxTray <= 1) {
                        throw new JeecgBootException(String.format("T001(189):仓库:%s转入仓位:%s最大存放托盘数:%s",query02,query06,maxTray));
                    }
                }
            }
            for (BusiStockWv busiStockWv : list1) {
                BusiStock busiStock = new BusiStock();
                BeanUtils.copyProperties(busiStockWv, busiStock);
                busiStock.setStockNum(busiStockWv.getStockNum().negate());
                busiStock.setUseableNum(busiStockWv.getStockNum().negate());
                busiStockService.save(busiStock);
                // 添加新库存
                BusiStock ydkc = new BusiStock();
                BeanUtils.copyProperties(busiStockWv, ydkc);
                ydkc.setStorageCode(query06);
                if ("PMZ".equals(query02)) {
                    if (CollectionUtil.isNotEmpty(list3)) {
                        BusiStockWv stockWv = list3.get(0);
                        ydkc.setImBatchNo(stockWv.getImBatchNo());
                        Map<String, List<BusiStockWv>> tarMap = list3.stream().collect(groupingBy(BusiStockWv::getMaterialCode, toList()));
                        String goodsNo = busiStockWv.getMaterialCode();
                        List<BusiStockWv> tarStockWv = tarMap.get(goodsNo);
                        if (tarStockWv != null && !tarStockWv.isEmpty()) {
                            BusiStockWv stockWv1 = tarStockWv.get(0);
                            ydkc.setStackNo(stockWv1.getStackNo());
                            List<BusiScanLogWv> list = busiScanLogWvService.lambdaQuery().eq(BusiScanLogWv::getLinkNo, busiStockWv.getStackNo()).list();
                            sxxuliehaoyidong(list, CommonConstantLW.SX_GAO_JIA_QU, stockWv1.getStackNo());
                        }
                    }
                }
                BusiTaskYikuHis busiTaskYikuHis = new BusiTaskYikuHis();
                busiTaskYikuHis.setSourceStorage(query04);
                busiTaskYikuHis.setTarStorage(query06);
                busiTaskYikuHis.setMaterialCode(ydkc.getMaterialCode());
                busiTaskYikuHis.setMaterialName(ydkc.getMaterialName());
                busiTaskYikuHis.setStackNo(ydkc.getStackNo());
                busiTaskYikuHis.setSupplierName(busiStockWv.getUseType()); //转入库位
                busiTaskYikuHis.setUseType(busiStockWv.getUseType()); //转出库位
                busiTaskYikuHis.setTaskNum(ydkc.getStockNum());
                busiTaskYikuHis.setCompleteNum(ydkc.getStockNum());
                busiTaskYikuHis.setImBatchNo(ydkc.getImBatchNo());
                busiTaskYikuHis.setProduceBatchNo(ydkc.getProduceBatchNo());
                busiTaskYikuHis.setTaskStatus("已完成");
                String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU, "yiku");
                busiTaskYikuHis.setTaskNo(no);
                busiTaskYikuHis.setTaskType("JZZK");
                busiTaskYikuHis.setAttr1(ydkc.getWarehouseCode());
                busiTaskYikuHis.setWarehouseCode(ydkc.getWarehouseCode());
                busiTaskYikuHisService.save(busiTaskYikuHis);
                ydkc.setUniqueNo(WmsStockUtil.getUniqueNo(ydkc));
                busiStockService.save(ydkc);
//
//                if (!query07.equals(busiStockWv.getUseType())) {
//                    busiTaskYikuHis.setSupplierName(query07); //转入库位
//                    busiTaskYikuHis.setUseType(busiStockWv.getUseType()); //转出库位
//                    try {
//                        CompletableFuture.runAsync(() -> {
//                            Result<?> result = lwPushItemService.postDataTosxSap(no, "JZZK", null, null, null);
//                        });
//                    } catch (Exception e) {
//                        System.out.println(e);
//                    }
//                }
            }
        } else {
            if (StringUtil.isEmpty(query03)) {
                // 部分转库
                if (StringUtil.isNotEmpty(query10)) {
                    LambdaQueryWrapper<BusiStockWv> qwStockWv2 = new LambdaQueryWrapper<>();
                    qwStockWv2.eq(BusiStockWv::getImBatchNo, query05);
                    qwStockWv2.eq(BusiStockWv::getStorageCode, query04);
                    qwStockWv2.eq(BusiStockWv::getMaterialCode, query11);
                    qwStockWv2.eq(BusiStockWv::getUseType, query12);
                    qwStockWv2.eq(BusiStockWv::getStorageType, "lp");
                    qwStockWv2.gt(BusiStockWv::getStockNum, 0);
                    List<BusiStockWv> list2 = busiStockWvService.list(qwStockWv2);
                    if (CollectionUtil.isEmpty(list2)) {
                        throw new JeecgBootException("T001(190):查询不到库存!");
                    }
                    BigDecimal planNUm = new BigDecimal(query10);
                    BigDecimal bigDecimal = new BigDecimal(0);
                    for (BusiStockWv busiStockWv : list2) {
                        bigDecimal = bigDecimal.add(busiStockWv.getStockNum());
                    }
                    if (planNUm.compareTo(bigDecimal) > 0) {
                        throw new JeecgBootException("T001(191):库存数量不足!");
                    }
                    List<BusiStock> addUpStock = new ArrayList<>();
                    for (BusiStockWv stockWv : list2) {
                        BusiStock busiStock = new BusiStock(); // 负库存
                        BusiStock busiStock2 = new BusiStock(); // 新库存
                        if (planNUm.compareTo(stockWv.getStockNum()) >= 0) {
                            // 转库数量大于当前库存数量
                            BeanUtils.copyProperties(stockWv, busiStock2); // 旧
                            busiStock2.setId("");
                            busiStock2.setStockNum(stockWv.getStockNum().negate());
                            busiStock2.setCompleteNum(stockWv.getStockNum().negate());
                            addUpStock.add(busiStock2);

                            BeanUtils.copyProperties(stockWv, busiStock); // 新
                            busiStock.setId("");
                            busiStock.setStockNum(stockWv.getStockNum());
                            busiStock.setCompleteNum(stockWv.getStockNum());
                            busiStock.setUseType(query09);

                            String stockNo = WmsStockUtil.getUniqueNo(busiStock);
                            busiStock.setUniqueNo(stockNo);
                            addUpStock.add(busiStock);
                            planNUm = planNUm.subtract(stockWv.getStockNum());
                            continue;
                        } else if (planNUm.compareTo(stockWv.getStockNum()) < 0) {
                            // 转库数量小于当前库存数量
                            BeanUtils.copyProperties(stockWv, busiStock2); // 旧
                            busiStock2.setId("");
                            busiStock2.setStockNum(planNUm.negate());
                            busiStock2.setCompleteNum(planNUm.negate());
                            addUpStock.add(busiStock2);

                            BeanUtils.copyProperties(stockWv, busiStock); // 新
                            busiStock.setId("");
                            busiStock.setStockNum(planNUm);
                            busiStock.setCompleteNum(planNUm);
                            busiStock.setUseType(query07);

                            String stockNo = WmsStockUtil.getUniqueNo(busiStock);
                            busiStock.setUniqueNo(stockNo);
                            addUpStock.add(busiStock);
                            planNUm = planNUm.subtract(planNUm);
                            break;
                        }
                    }
//                    busiStockService.saveBatch(addUpStock);
                }
            } else {
                // 部分转仓
                LambdaQueryWrapper<BusiStockWv> qwStockWv2 = new LambdaQueryWrapper<>();
                qwStockWv2.eq(BusiStockWv::getStorageCode, query04);
                String[] split = query11.split(",");
                qwStockWv2.in(BusiStockWv::getMaterialCode, Arrays.asList(split));
                qwStockWv2.gt(BusiStockWv::getStockNum, 0);
                List<BusiStockWv> list2 = busiStockWvService.list(qwStockWv2);
                if (CollectionUtil.isEmpty(list2)) {
                    throw new JeecgBootException("T001(192):查询不到库存!");
                }
                // 查询目标仓位货物
                LambdaQueryWrapper<BusiStockWv> qwStockWv3 = new LambdaQueryWrapper<>();
                qwStockWv3.eq(BusiStockWv::getStorageCode, query06);
                qwStockWv2.in(BusiStockWv::getMaterialCode, Arrays.asList(split));
                qwStockWv3.in(BusiStockWv::getWarehouseCode, query02);
                qwStockWv3.gt(BusiStockWv::getStockNum, 0);
                qwStockWv3.isNotNull(BusiStockWv::getStorageCode);
                qwStockWv3.ne(BusiStockWv::getStorageCode, "");
                List<BusiStockWv> list3 = busiStockWvService.list(qwStockWv3);
                // todo 需测试-s
                if (CollectionUtil.isNotEmpty(list3)) {
                    for (BusiStockWv busiStockWv : list3) {
                        for (BusiStockWv stockWv : list2) {
                            if (busiStockWv.getMaterialCode().equals(stockWv.getMaterialCode())
                                    && !busiStockWv.getImDate().equals(stockWv.getImDate())) {
                                throw new JeecgBootException(String.format("T001(193):%s物料日期冲突",busiStockWv.getMaterialCode()));
                            }
                        }
                    }
                }
                // todo 需测试-n
                for (BusiStockWv busiStockWv : list2) {
                    // 序列号移动
                    LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
                    BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02);
                    BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, busiStockWv.getMaterialCode());
                    BusiScanquerywrapper.eq(BusiScanLogWv::getLinkNo, busiStockWv.getStackNo());
                    List<String> xlh = Arrays.asList(query03.split(","));
                    BusiScanquerywrapper.in(BusiScanLogWv::getMarkNo, xlh);
                    List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
                    if (CollectionUtil.isNotEmpty(BusiScanList)) {
                        BigDecimal bigDecimal = BusiScanList.stream().map(BusiScanLogWv::getAttr5)
                                .map(BigDecimal::new).reduce(BigDecimal.ZERO, BigDecimal::add);
                        BusiStock busiStock = new BusiStock();
                        BeanUtils.copyProperties(busiStockWv, busiStock);
                        busiStock.setStockNum(bigDecimal.negate());
                        busiStock.setUseableNum(bigDecimal.negate());
                        busiStockService.save(busiStock);
                        // 添加新库存
                        BusiStock ydkc = new BusiStock();
                        BeanUtils.copyProperties(busiStockWv, ydkc);
                        ydkc.setStockNum(bigDecimal);
                        ydkc.setUseableNum(bigDecimal);
                        ydkc.setStorageCode(query06);
                        ydkc.setImBatchNo(query08);
                        String y = sxshengchengchaban("Y", null, busiStockWv.getMaterialCode(), query02);
                        ydkc.setStackNo(y);
//                        if (StringUtil.isNotEmpty(query07)) {
//                            ydkc.setUseType(query07);
//                        }
                        String stockNo2 = WmsStockUtil.getUniqueNo(ydkc);
                        ydkc.setUniqueNo(stockNo2);
                        busiStockService.save(ydkc);
                        if (CollectionUtil.isNotEmpty(BusiScanList)) {
                            sxxuliehaoyidong(BusiScanList, CommonConstantLW.SX_GAO_JIA_QU, y);
                        }
                        BusiTaskYikuHis busiTaskYikuHis = new BusiTaskYikuHis();
                        busiTaskYikuHis.setSourceStorage(query04);
                        busiTaskYikuHis.setTarStorage(query06);
                        busiTaskYikuHis.setMaterialCode(ydkc.getMaterialCode());
                        busiTaskYikuHis.setMaterialName(ydkc.getMaterialName());
                        busiTaskYikuHis.setStackNo(ydkc.getStackNo());
                        busiTaskYikuHis.setSupplierName(query07); //转入库位
                        busiTaskYikuHis.setUseType(busiStockWv.getUseType()); //转出库位
                        busiTaskYikuHis.setTaskNum(ydkc.getStockNum());
                        busiTaskYikuHis.setCompleteNum(ydkc.getStockNum());
                        busiTaskYikuHis.setImBatchNo(ydkc.getImBatchNo());
                        busiTaskYikuHis.setProduceBatchNo(ydkc.getProduceBatchNo());
                        busiTaskYikuHis.setTaskStatus("已完成");
                        String no = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_BUSI_TASK_YIKU, "yiku");
                        busiTaskYikuHis.setTaskNo(no);
                        busiTaskYikuHis.setTaskType("XLHZK");
                        busiTaskYikuHis.setAttr1(ydkc.getWarehouseCode());
                        busiTaskYikuHis.setWarehouseCode(ydkc.getWarehouseCode());
                        busiTaskYikuHisService.save(busiTaskYikuHis);
                    }
                }
                if (query02.equals("PMZ")) {
                    if(Integer.parseInt(baseBin.getMaxTray())  == 1){
                        LambdaQueryWrapper<BusiStockWv> qwStockWv5 = new LambdaQueryWrapper<>();
                        qwStockWv5.isNotNull(BusiStockWv::getStorageCode);
                        qwStockWv5.eq(BusiStockWv::getStorageCode, query06);
                        qwStockWv5.isNotNull(BusiStockWv::getStackNo);
                        qwStockWv5.ne(BusiStockWv::getStackNo,"");
                        qwStockWv5.eq(BusiStockWv::getStorageType,"lp");
                        qwStockWv5.gt(BusiStockWv::getStockNum, 0);
                        List<BusiStockWv> list = busiStockWvService.list(qwStockWv5);
                        if (CollectionUtil.isNotEmpty(list)){
                            Map<String, List<BusiStockWv>> collect = list.stream().collect(groupingBy(item -> item.getMaterialCode()));
                            for (Map.Entry<String, List<BusiStockWv>> mentry : collect.entrySet()) {
                                List<BusiStockWv> value = mentry.getValue();
                                String stackNo = value.get(0).getStackNo();
                                List<BusiScanLogWv> BusiScanLogWvLsit = new ArrayList<>();
                                for (BusiStockWv busiStockWv : value) {
                                    LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
                                    BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02);
                                    BusiScanquerywrapper.eq(BusiScanLogWv::getLinkNo, busiStockWv.getStackNo());
                                    BusiScanquerywrapper.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_GAO_JIA_QU);
                                    List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
                                    BusiScanLogWvLsit.addAll(BusiScanList);
                                    BusiStockWv busiStockWv2 = new BusiStockWv();
                                    BeanUtils.copyProperties(busiStockWv, busiStockWv2);
                                    busiStockService.saveFkc(busiStockWv2, busiStockWv2.getStockNum(), null);

                                    BusiStock stock = new BusiStock();
                                    BeanUtils.copyProperties(busiStockWv2, stock);
                                    stock.setStackNo(stackNo);
                                    stock.setUniqueNo(WmsStockUtil.getUniqueNo(stock));
                                    busiStockService.save(stock);
                                }
                                sxxuliehaoyidong(BusiScanLogWvLsit, CommonConstantLW.SX_GAO_JIA_QU, stackNo);
                            }
                        }
                    }
                }
            }
        }
        return "";
    }


    /**
     * 叉板称重
     *
     * @param apiEntity
     * @return
     */
    private String SXchengzhong(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 叉板
        String query04 = apiEntity.getQuery04(); // 重量
        sxshengchengchaban("Y", "2024-04-09", "MDDLN45BD0P1", query02);
        LambdaQueryWrapper<BusiImBox> busiimboxquery = new LambdaQueryWrapper<>();
        busiimboxquery.eq(BusiImBox::getCharg, query03);
        busiimboxquery.eq(BusiImBox::getWarehouseCode, query02);
        busiimboxquery.eq(BusiImBox::getAttr2, CommonConstantLW.TASK_STATUS_WWC_EN);
        List<BusiImBox> list3 = busiImBoxService.list(busiimboxquery);

        if (CollectionUtil.isNotEmpty(list3)) {
            for (BusiImBox busiimbox : list3) {
                LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02);
                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, busiimbox.getMaterialCode());
                BusiScanquerywrapper.in(BusiScanLogWv::getLinkNo, busiimbox.getBoxNo());
                List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
                for (BusiScanLogWv busiScanLogWv : BusiScanList) {
                    LambdaQueryWrapper<BusiScanLog> BusiScanquery = new LambdaQueryWrapper<>();
                    BusiScanquery.eq(BusiScanLog::getId, busiScanLogWv.getId());
                    BusiScanLog one = busiScanLogService.getOne(BusiScanquery);
                    one.setAttr2(query04);
                    busiScanLogService.updateById(one);
                }
            }
        } else {
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getImBatchNo, query03);
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            List<BusiStockWv> list1 = busiStockWvService.list(qwStockWv);

            if (CollectionUtil.isNotEmpty(list1)) {
                for (BusiStockWv busiStockWv : list1) {
                    LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
                    BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02);
                    BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, busiStockWv.getMaterialCode());
                    BusiScanquerywrapper.in(BusiScanLogWv::getLinkNo, busiStockWv.getStackNo());
                    List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
                    for (BusiScanLogWv busiScanLogWv : BusiScanList) {
                        LambdaQueryWrapper<BusiScanLog> BusiScanquery = new LambdaQueryWrapper<>();
                        BusiScanquery.eq(BusiScanLog::getId, busiScanLogWv.getId());
                        BusiScanLog one = busiScanLogService.getOne(BusiScanquery);
                        one.setAttr2(query04);
                        busiScanLogService.updateById(one);
                    }
                }
            } else {
                throw new JeecgBootException("T001(194):查询不到库存信息");
            }
        }
        return "";
    }


    /**
     * 扣除对应仓库的包材
     *
     * @param apiEntity
     * @return
     */
    private String SXBaocaikouchu(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 叉板
        String query04 = apiEntity.getQuery04(); // 物料件号
        String query07 = apiEntity.getQuery07(); // 机种数量
        String query08 = apiEntity.getQuery08(); // 包材
        BigDecimal bigDecimal = new BigDecimal(query07); // 机种数量

        LambdaQueryWrapper<LwCusWlData> LwCusWlDataQuery = new LambdaQueryWrapper<>();
        LwCusWlDataQuery.eq(LwCusWlData::getMatnr, query04);
        LwCusWlDataQuery.eq(LwCusWlData::getQuery03, query08);
        List<LwCusWlData> list = lwCusWlDataService.list(LwCusWlDataQuery);
        for (LwCusWlData lwCusWlData : list) {
            String query051 = lwCusWlData.getQuery05(); // 是否板包装
            BigDecimal bigDecimal1 = new BigDecimal(lwCusWlData.getQuery01()); // 每箱数量
            BigDecimal bigDecimal2 = new BigDecimal(lwCusWlData.getQuery02()); // 每板数量
            BigDecimal bigDecimal3 = new BigDecimal(0);
            if (StringUtil.isEmpty(query051)) {
                BigDecimal divide = bigDecimal.divide(bigDecimal1, 6, RoundingMode.UP);
                bigDecimal3 = divide.setScale(0, RoundingMode.UP);
            } else {
                BigDecimal divide = bigDecimal.divide(bigDecimal2, 6, RoundingMode.UP);
                bigDecimal3 = divide.setScale(0, RoundingMode.UP);
            }
            BaseGoods goods2 = wmsGoodsUtil.getGoods(lwCusWlData.getKdmat());
            // 扣除包材
            BusiImBox busiImBox = new BusiImBox();
            String whno = "";
            // 先写死在这边  后面再想办法做成活的
            if (query02.equals("PMZ")) {
                whno = "A001";
            } else if (query02.equals("PMP")) {
                whno = "A003";
            } else if (query02.equals("PMC")) {
                whno = "A002";
            }
            busiImBox.setWarehouseCode(whno); // 仓库
            busiImBox.setBreed(lwCusWlData.getQuery05()); // 仓库
            busiImBox.setBoxNo(query03); // 叉板
            busiImBox.setStackNo(query03); // 叉板
            busiImBox.setCharg(query03); // 叉板
            busiImBox.setMaterialCode(lwCusWlData.getKdmat()); // 物料件号
            if (goods2 != null) {
                busiImBox.setMaterialName(goods2.getMaterialName()); // 物料名称
                busiImBox.setUnit(goods2.getBasicUnit()); // 单位
            }
            busiImBox.setPdNum(bigDecimal3); // 数量
            busiImBox.setBoxNum(bigDecimal3); // 数量
            busiImBox.setAttr1(CommonConstantLW.SX_BAO_CAI_KOU_CHU); // 任务类型
            busiImBox.setAttr2(CommonConstantLW.TASK_STATUS_YWC_EN); // 是否完成
            busiImBox.setRspos(query08); // 包材
            busiImBoxService.save(busiImBox);
        }
        return "";
    }


    /**
     * 包材入库
     *
     * @param apiEntity
     * @return
     */
    private String SXbaocairuku(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 计划单号
        String query04 = apiEntity.getQuery04(); // 包材编码
        String query05 = apiEntity.getQuery05(); // 实际数量
        String query06 = apiEntity.getQuery06(); // 备注
        String query07 = apiEntity.getQuery07(); // 行项目号

        BusiImInfo busiImInfo = busiImInfoService.getByImNoLineItemNo(query03, query07);
        if (busiImInfo != null) {
            if (StringUtil.isNotEmpty(busiImInfo.getImSta()) && busiImInfo.getImSta().equals(CommonConstantLW.TASK_STATUS_YWC_EN)) {
                throw new JeecgBootException("T001(195):任务已完成");
            } else {
                busiImInfo.setImSta(CommonConstantLW.TASK_STATUS_YWC_EN);
                busiImInfo.setActNum(new BigDecimal(query05));
                busiImInfo.setAttr10(query06);
                busiImInfoService.updateById(busiImInfo);
            }
        } else {
            throw new JeecgBootException("T001(196):查询不到任务信息");
        }
        return "";
    }

    /**
     * 打印唛头
     *
     * @param apiEntity
     * @return
     */
    private String SXPBDYmaitou(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 板号
        String query04 = apiEntity.getQuery04(); // 物料
        String query05 = apiEntity.getQuery05(); // 类型
        String query06 = apiEntity.getQuery06(); // 打印机IP
        String query07 = apiEntity.getQuery07(); // 类型
        String query08 = apiEntity.getQuery08(); // 交货单
        String query09 = apiEntity.getQuery09(); // 是否平板打印
        String query10 = apiEntity.getQuery10(); // 出口B版ip


        LambdaQueryWrapper<BusiTaskIm> RCqwTaskIm = new LambdaQueryWrapper<>();
        RCqwTaskIm.eq(BusiTaskIm::getImBatchNo, query03);
        RCqwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
//        RCqwTaskIm.eq(BusiTaskIm::getAttr2,CommonConstantLW.SX_DAI_ZHUANG_CHE_QU);
        RCqwTaskIm.in(BusiTaskIm::getAttr2, CommonConstantLW.SX_DAI_ZHUANG_CHE_QU, CommonConstantLW.SX_XIA_JIA_TUI_HUI);
        RCqwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
        List<BusiTaskIm> RClist = busiTaskImService.list(RCqwTaskIm);

        if (CollectionUtil.isEmpty(RClist)) {
            throw new JeecgBootException("T001(197):查询不到任务信息");
        }
        BusiTaskIm RCbusiTaskIm2 = RClist.get(0);
        if (!"PMZ".equals(query02)) {
            LambdaQueryWrapper<BaseGoods> RCbaseGoodsLambdaQueryWrapper = new LambdaQueryWrapper<>();
            RCbaseGoodsLambdaQueryWrapper.eq(BaseGoods::getMaterialCode, RCbusiTaskIm2.getMaterialCode());
            BaseGoods RCgos = baseGoodsService.getOne(RCbaseGoodsLambdaQueryWrapper);
            if (StringUtil.isNotEmpty(RCgos.getGoodsGroup())) {
                if (RCgos.getGoodsGroup().equals("日产")) {
                    if (StringUtil.isEmpty(RCbusiTaskIm2.getAttr7())) {
                        throw new JeecgBootException("T001(198):日产物料需要先进行防呆校验");
                    }
                }
            }
        }

        //根据叉板查询对应唛头类型
//        LambdaQueryWrapper<BusiTaskIm> qwTaskImmt = new LambdaQueryWrapper<>();
//        qwTaskImmt.eq(BusiTaskIm::getImBatchNo, query03);
//        if ("PMZ".equals(query02)){
//            qwTaskImmt.eq(BusiTaskIm::getTaskType, "jipei");
//        }else {
//            qwTaskImmt.eq(BusiTaskIm::getTaskType, "faliao");
//        }
//        BusiTaskIm busiTaskIm = busiTaskImService.getOne(qwTaskImmt, false);
        LambdaQueryWrapper<BusiOm> busiOmLambdaQueryWrapper = new LambdaQueryWrapper<>();
        busiOmLambdaQueryWrapper.eq(BusiOm::getOmNo, RCbusiTaskIm2.getLinkNo());
        BusiOm busiOm = busiOmService.getOne(busiOmLambdaQueryWrapper);
        if (busiOm != null) {
            LambdaQueryWrapper<LwCusWlData> lwCusWlDataLambdaQueryWrapper = new LambdaQueryWrapper<>();
            lwCusWlDataLambdaQueryWrapper.eq(LwCusWlData::getKunnr, busiOm.getSupplierCode());
            lwCusWlDataLambdaQueryWrapper.eq(LwCusWlData::getQuery10, "KHGLJZGM-MAITOU");
            List<LwCusWlData> list = lwCusWlDataService.list(lwCusWlDataLambdaQueryWrapper);
            if (CollectionUtil.isEmpty(list)) {
                throw new JeecgBootException("T001(199):唛头类型为空");
            }
            if (list.size() > 1) {
                throw new JeecgBootException("T001(200):唛头类型太多，请只维护一条数据");
            }
            LwCusWlData lwCusWlData = list.get(0);
            if (lwCusWlData != null) {
                System.out.println("查询出来的唛头类型" + lwCusWlData);
                if (lwCusWlData.getMatnr().equals("ZC00")) {
                    query07 = "ZC03";
                } else if (lwCusWlData.getMatnr().equals("ZC02")) {
                    query07 = "ZC01";
                } else if (lwCusWlData.getMatnr().equals("ZC03")) {
                    query07 = "ZC02";
                } else {
                    throw new JeecgBootException("T001(201):唛头类型维护错误");
                }
            } else {
                if (StringUtils.isNotEmpty(query07)) {
                    if (query07.equals("ZC01")) {
                        query07 = "ZC03";
                    } else if (query07.equals("ZC02")) {
                        query07 = "ZC01";
                    } else if (query07.equals("ZC03")) {
                        query07 = "ZC02";
                    }
                } else {
                    throw new JeecgBootException("T001(202):唛头类型为空");
                }
            }
        }
        if (!query02.equals("PMZ")) {
//            车载PWD 全都是正唛头
            query07 = "ZC01";
        }
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
        qwTaskIm.in(BusiTaskIm::getImBatchNo, query03);
        qwTaskIm.eq(BusiTaskIm::getWarehouseCode, query02);
        if (StringUtil.isNotEmpty(query04)) {
            qwTaskIm.eq(BusiTaskIm::getMaterialCode, query04);
        }
        qwTaskIm.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        qwTaskIm.eq(BusiTaskIm::getAttr2, query05);
        BusiTaskIm one = busiTaskImService.getOne(qwTaskIm, false);

        if (StringUtil.isNotEmpty(query09)) {
            LambdaQueryWrapper<BusiTaskIm> qwTaskIm2 = new LambdaQueryWrapper<>();
            qwTaskIm2.eq(BusiTaskIm::getSackCode, String.valueOf(Integer.parseInt(one.getSackCode()) - 1));
            qwTaskIm2.eq(BusiTaskIm::getWarehouseCode, query02);
            qwTaskIm2.eq(BusiTaskIm::getLinkNo, query08);
            qwTaskIm2.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
            qwTaskIm2.eq(BusiTaskIm::getAttr2, query05);
            BusiTaskIm one2 = busiTaskImService.getOne(qwTaskIm2, false);
            if (one2 != null) {
                if (StringUtil.isEmpty(one2.getAttr6())) {
                    throw new JeecgBootException("T001(203):请先打印上一叉板");
                }
            }
        }
        if (one == null) {
            throw new JeecgBootException("T001(204):查询不到任务信息");
        }
        if ("PMP".equals(query02)) {
            LambdaQueryWrapper<BaseGoods> baseGoodsLambdaQueryWrapper = new LambdaQueryWrapper<>();
            baseGoodsLambdaQueryWrapper.eq(BaseGoods::getMaterialCode, one.getMaterialCode());
            BaseGoods gos = baseGoodsService.getOne(baseGoodsLambdaQueryWrapper);
            if ("出口GM".equals(gos.getGoodsGroup())) {
                try {
                    CompletableFuture.runAsync(() -> {
                        Result<?> result = lwPushItemService.postDataTosxSap(query03, "maitou", null, query10, query08);
                    });
                } catch (Exception e) {
                    log.error("e: ", e);
                }
            }
        }

        BusiOm one1 = busiOm;
        if (one1 == null) {
            throw new JeecgBootException("T001(205):查询不到交货单");
        }
        // 开始打印唛头标签
        ApiEntity printApiEntity1 = new ApiEntity();
        printApiEntity1.setQuery30(query06); // 打印机IP
        // 处理正唛头
        String PO = query08;
        String bur = "^XA^CI28^CFJ,50^CW1,E:HANS.FNT^FT70,62^A0N,34,43^FH^CI28^FD" + PO + "^FS^CI27^FT70,573^A0N,34,43^FH^CI28^FD" + PO + "^FS^CI27";
        if (StringUtil.isEmpty(one1.getCaseMark())) {
            throw new JeecgBootException("T001(206):SAP推送唛头模板为空,请排查原因");
        }
        String A = one1.getCaseMark();
        String[] split = A.split("@");
        String str = "";
        int nu = 109;
        int nu1 = 651;
        // 替换
        for (String s : split) {
            nu = nu + 40;
            String a1 = "";
            String taskNumAsString = String.valueOf(one.getTaskNum().intValue());
            a1 = s.replaceAll("<\\(>&<\\)>CASE<\\(>&<\\)>", one.getSackCode()); //
            a1 = a1.replaceAll("<\\(>&<\\)>MATERIAL<\\(>&<\\)>", String.valueOf(one.getMaterialCode()));
            a1 = a1.replaceAll("<\\(>&<\\)>QTY<\\(>&<\\)>", taskNumAsString);
            str = str + "^FT152," + nu + "^A0N,34,41^FH^CI28^FD" + a1 + "^FS^CI27";
            nu1 = nu1 + 40;
            String a12 = "";
            a12 = s.replaceAll("<\\(>&<\\)>CASE<\\(>&<\\)>", one.getSackCode());
            a12 = a12.replaceAll("<\\(>&<\\)>MATERIAL<\\(>&<\\)>", String.valueOf(one.getMaterialCode()));

            a12 = a12.replaceAll("<\\(>&<\\)>QTY<\\(>&<\\)>", taskNumAsString);
            str = str + "^FT152," + nu1 + "^A0N,34,41^FH^CI28^FD" + a12 + "^FS^CI27";
        }
        str = bur + str + "^FT93,485^BQN,2,10^FT750,95^BQN,2,3^FH^FDLA," + query08 + ' ' + one.getSackCode() + "^FS^FT93,485^BQN,2,10^FT750,620^BQN,2,3^FH^FDLA," + query08 + ' ' + one.getSackCode() + "^FS^XZ";
        if (query07.equals("ZC01") || query07.equals("ZC03")) {
            printApiEntity1.setListType("MAITOU01");
            System.out.println("AAAAA:  " + str);
            printApiEntity1.setQuery29(str);
            wmsPrintUtil.SXprintHttpOrTcp(printApiEntity1);
        }
        // 正唛头结束

        // 副唛头开始
        // 查询交货 单总板数
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm2 = new LambdaQueryWrapper<>();
        qwTaskIm2.eq(BusiTaskIm::getWarehouseCode, query02);
        qwTaskIm2.eq(BusiTaskIm::getLinkNo, query08);
        qwTaskIm2.eq(BusiTaskIm::getAttr2, query05);
        qwTaskIm2.select(BusiTaskIm::getImBatchNo).groupBy(BusiTaskIm::getImBatchNo);
        List<BusiTaskIm> list1 = busiTaskImService.list(qwTaskIm2);
        if (CollectionUtil.isEmpty(list1)) {
            throw new JeecgBootException("T001(207):查询不到交货单任务信息");
        }
        // 查询物料
        QueryWrapper<BusiTaskIm> qwTaskIm3 = new QueryWrapper<>();
        qwTaskIm3.eq("wh_no", query02);
        qwTaskIm3.eq("link_no", query08);
        qwTaskIm3.eq("im_batch_no", query03);
        qwTaskIm3.eq("attr2", query05);
        qwTaskIm3.select("goods_no", "sum(task_num) as task_num","sum(complete_num) as complete_num");
        qwTaskIm3.groupBy("goods_no");
//        qwTaskIm3.groupBy(BusiTaskIm::getMaterialCode);
//        qwTaskIm3.select(BusiTaskIm::getMaterialCode,sum(BusiTaskIm::getTaskNum)).groupBy(BusiTaskIm::getMaterialCode);
        List<BusiTaskIm> list2 = busiTaskImService.list(qwTaskIm3);
        if (CollectionUtil.isEmpty(list2)) {
            throw new JeecgBootException("T001(208):查询不到交货单任务信息");
        }

        List<List<BusiTaskIm>> result = new ArrayList<List<BusiTaskIm>>();
        int splitItemNum = 12;
        if (list2.size() <= splitItemNum) {
            result.add(list2);
        } else {
            int splitNum = (list2.size() % splitItemNum == 0) ? (list2.size() / splitItemNum) : (list2.size() / splitItemNum + 1);
            List<BusiTaskIm> value = null;
            for (int i = 0; i < splitNum; i++) {
                if (i < splitNum - 1) {
                    value = list2.subList(i * splitItemNum, (i + 1) * splitItemNum);
                } else {
                    // 最后一组
                    value = list2.subList(i * splitItemNum, list2.size());
                }
                result.add(value);
            }
        }

        for (List<BusiTaskIm> busiOmInfos : result) {
            String str2 = "^XA" +
                    "^CI28" +
                    "^CFJ,50" +
                    "^CW1,E:HANS.FNT" +
                    "^FT37,61^A0N,35,32^FH^CI28^FD" + query08 + "^FS^CI27" +
                    "^FT284,61^A0N,35,32^FH^CI28^FDC/NO." + one.getSackCode() + "^FS^CI27" +
                    "^FT464,61^A0N,35,32^FH^CI28^FDPage " + one.getSackCode() + "/" + list1.size() + "^FS^CI27" +
                    "^FT37,589^A0N,35,32^FH^CI28^FD" + query08 + "^FS^CI27" +
                    "^FT284,589^A0N,35,32^FH^CI28^FDC/NO." + one.getSackCode() + "^FS^CI27" +
                    "^FT464,589^A0N,35,32^FH^CI28^FDPage " + one.getSackCode() + "/" + list1.size() + "^FS^CI27";
            String str3 =
                    "^FT93,465^BQN,2,10" +
                            "^FT750,125^BQN,2,3" +
                            "^FH^FDLA," + query08 + ' ' + one.getSackCode() + "^FS" +
                            "^FT93,465^BQN,2,10" +
                            "^FT750,650^BQN,2,3" +
                            "^FH^FDLA," + query08 + ' ' + one.getSackCode() + "^FS" +
                            "^XZ";
            int ui = 117;
            int ui1 = 625;
                for (BusiTaskIm busitaskim : busiOmInfos) {
                BigDecimal subtract =  busitaskim.getTaskNum();
                if(busitaskim.getCompleteNum() != null){
                    subtract = busitaskim.getTaskNum().subtract(busitaskim.getCompleteNum());
                }
                if(subtract.compareTo(new BigDecimal(0)) <= 0){
                    continue;
                }
                subtract = subtract.setScale(0, RoundingMode.DOWN);
                String taskNumAsString = subtract.toPlainString();
                str2 = str2 + "^FT44," + ui + "^A0N,28,28^FH^CI28^FD" + busitaskim.getMaterialCode() + "^FS^CI27" +
                        "^FT310," + ui + "^A0N,28,28^FH^CI28^FD" + taskNumAsString + "^FS^CI27";
                str2 = str2 + "^FT44," + ui1 + "^A0N,28,28^FH^CI28^FD" + busitaskim.getMaterialCode() + "^FS^CI27" +
                        "^FT310," + ui1 + "^A0N,28,28^FH^CI28^FD" + taskNumAsString + "^FS^CI27";

                LambdaQueryWrapper<LwCusWlData> lwCusWlDataLambdaQueryWrapper = new LambdaQueryWrapper<>();
                lwCusWlDataLambdaQueryWrapper.eq(LwCusWlData::getMatnr, busitaskim.getMaterialCode());
                lwCusWlDataLambdaQueryWrapper.eq(LwCusWlData::getQuery10, "KHGLJZGMMT");
                List<LwCusWlData> list = lwCusWlDataService.list(lwCusWlDataLambdaQueryWrapper);

                if (list.size() > 1) {
                    throw new JeecgBootException("T001(209):客户关联机种类型太多，请只维护一条数据");
                }
                if (!CollectionUtils.isEmpty(list)) {
                    LwCusWlData one2 = list.get(0);
                    str2 = str2 + "^FT401," + ui + "^A0N,28,28^FH^CI28^FD" + one2.getKunnr() + "^FS^CI27" +
                            "^FT401," + ui1 + "^A0N,28,28^FH^CI28^FD" + one2.getKunnr() + "^FS^CI27";
                }

                ui = ui + 36;
                ui1 = ui1 + 36;
            }
            str2 = str2 + str3;
            if (query07.equals("ZC02") || query07.equals("ZC03")) {
                printApiEntity1.setListType("MAITOU02");
                printApiEntity1.setQuery29(str2);
                System.out.println(str2);
                wmsPrintUtil.SXprintHttpOrTcp(printApiEntity1);
            }
        }

        // 打印结束 修改打印标识
        LambdaQueryWrapper<BusiTaskIm> qwTaskIm4 = new LambdaQueryWrapper<>();
        qwTaskIm4.eq(BusiTaskIm::getWarehouseCode, query02);
        qwTaskIm4.eq(BusiTaskIm::getLinkNo, query08);
        qwTaskIm4.eq(BusiTaskIm::getAttr2, query05);
        qwTaskIm4.eq(BusiTaskIm::getImBatchNo, query03);
        List<BusiTaskIm> list4 = busiTaskImService.list(qwTaskIm4);
        for (BusiTaskIm busiTaskIm : list4) {
            busiTaskIm.setAttr6("1");
        }
        busiTaskImService.updateBatchById(list4);
        return "";
    }


    /**
     * 打印叉板标签
     *
     * @param apiEntity
     * @return
     */
    private String SXPBDYchabanbiaoq(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02(); // 仓库
        String query03 = apiEntity.getQuery03(); // 板号
        String query05 = apiEntity.getQuery05(); // 打印机IP
        String query06 = apiEntity.getQuery06(); // 打印类型 lihuo,qita

        if (query06.equals("lihuo")) {
            ApiEntity banhaoapiEntity1 = new ApiEntity();
            banhaoapiEntity1.setQuery01(query02);
            String HBQr = sxLihuoshengchengbanhao(banhaoapiEntity1);
            ApiEntity printApiEntity1 = new ApiEntity();
            printApiEntity1.setListType("CHABANBIAOQIAN4");
            LocalDate printtoday = LocalDate.now();
            DateTimeFormatter printformatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
            String printdateStr = printtoday.format(printformatter);
            printApiEntity1.setQuery04(printdateStr); //年月日
            printApiEntity1.setQuery07(HBQr); // 叉板号
            printApiEntity1.setQuery30(query05); // 打印机IP
            wmsPrintUtil.SXprintHttpOrTcp(printApiEntity1);
        } else {
            // 查询上架之前叉板
            LambdaQueryWrapper<BusiImBox> busiimboxquery = new LambdaQueryWrapper<>();
            busiimboxquery.eq(BusiImBox::getCharg, query03);
            busiimboxquery.eq(BusiImBox::getWarehouseCode, query02);
            busiimboxquery.eq(BusiImBox::getAttr2, CommonConstantLW.TASK_STATUS_WWC_EN);
            List<BusiImBox> list3 = busiImBoxService.list(busiimboxquery);
            if (CollectionUtil.isNotEmpty(list3)) {
                if (!query02.equals("PMZ")) {
                    for (BusiImBox busiImBox : list3) {
                        ApiEntity printApiEntity1 = new ApiEntity();
                        // 查询机种关联物料
                        LambdaQueryWrapper<LwCusWlData> lwcuswldatawrapper = new LambdaQueryWrapper<>();
                        lwcuswldatawrapper.eq(LwCusWlData::getMatnr, busiImBox.getMaterialCode());
                        lwcuswldatawrapper.eq(LwCusWlData::getQuery10, "KHGLJZ");
                        List<LwCusWlData> list = lwCusWlDataService.list(lwcuswldatawrapper);
                        String kh = " ";
                        String LC = " ";
                        String mb = "CHABANBIAOQIAN";
                        String query021 = "";
                        if (CollectionUtil.isNotEmpty(list)) {
                            LwCusWlData lwCusWlData = list.get(0);
                            query021 = lwCusWlData.getQuery03();
                            LC = lwCusWlData.getQuery02();
                            kh = lwCusWlData.getKunnr();
                        }
                        String substring = busiImBox.getBoxNo().substring(10, 14);
                        Integer integer = new Integer(substring);
                        LocalDate printtoday = LocalDate.parse(busiImBox.getRkrq());
                        DateTimeFormatter printformatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
                        String printdateStr = printtoday.format(printformatter);
                        printApiEntity1.setListType(mb + query021);
                        printApiEntity1.setQuery01(kh); // 客户
                        printApiEntity1.setQuery02(busiImBox.getMaterialCode()); // 物料名
                        printApiEntity1.setQuery03(String.valueOf(busiImBox.getBoxNum())); // 数量
                        printApiEntity1.setQuery04(printdateStr); //年月日
                        printApiEntity1.setQuery05(String.valueOf(integer)); // 叉板号
                        printApiEntity1.setQuery06(LC); // 略称
                        printApiEntity1.setQuery07(busiImBox.getBoxNo()); // 叉板号
                        printApiEntity1.setQuery30(query05); // 打印机IP
                        wmsPrintUtil.SXprintHttpOrTcp(printApiEntity1);
                    }
                }
                if (list3.size() > 1 || query02.equals("PMZ")) {
                    ApiEntity printApiEntity1 = new ApiEntity();
                    printApiEntity1.setListType("CHABANBIAOQIAN4");
                    LocalDate printtoday = LocalDate.parse(list3.get(0).getRkrq());
                    DateTimeFormatter printformatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
                    String printdateStr = printtoday.format(printformatter);
                    printApiEntity1.setQuery04(printdateStr); //年月日
                    printApiEntity1.setQuery07(query03); // 叉板号
                    printApiEntity1.setQuery30(query05); // 打印机IP
                    wmsPrintUtil.SXprintHttpOrTcp(printApiEntity1);
                }
            } else {
                // 查询库存叉板
                LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
                qwStockWv.eq(BusiStockWv::getImBatchNo, query03);
                qwStockWv.gt(BusiStockWv::getStockNum, 0);
                List<BusiStockWv> list1 = busiStockWvService.list(qwStockWv);
                if (CollectionUtil.isNotEmpty(list1)) {
                    if (!query02.equals("PMZ")) {
                        for (BusiStockWv busiStockWv : list1) {
                            ApiEntity printApiEntity1 = new ApiEntity();
                            // 查询机种关联物料
                            LambdaQueryWrapper<LwCusWlData> lwcuswldatawrapper = new LambdaQueryWrapper<>();
                            lwcuswldatawrapper.eq(LwCusWlData::getMatnr, busiStockWv.getMaterialCode());
                            lwcuswldatawrapper.eq(LwCusWlData::getQuery10, "KHGLJZ");
                            List<LwCusWlData> list = lwCusWlDataService.list(lwcuswldatawrapper);
                            String kh = " ";
                            String LC = " ";
                            String mb = "CHABANBIAOQIAN";
                            String query021 = "";
                            if (CollectionUtil.isNotEmpty(list)) {
                                LwCusWlData lwCusWlData = list.get(0);
                                query021 = lwCusWlData.getQuery03();
                                LC = lwCusWlData.getQuery02();
                                kh = lwCusWlData.getKunnr();
                            }
                            String substring = busiStockWv.getStackNo().substring(10, 14);
                            Integer integer = new Integer(substring);
                            LocalDate printtoday = LocalDate.parse(busiStockWv.getImDate());
                            DateTimeFormatter printformatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
                            String printdateStr = printtoday.format(printformatter);
                            printApiEntity1.setListType(mb + query021);
                            printApiEntity1.setQuery01(kh); // 客户
                            printApiEntity1.setQuery02(busiStockWv.getMaterialCode()); // 物料名
                            printApiEntity1.setQuery03(String.valueOf(busiStockWv.getStockNum())); // 数量
                            printApiEntity1.setQuery04(printdateStr); //年月日
                            printApiEntity1.setQuery05(String.valueOf(integer)); // 叉板号
                            printApiEntity1.setQuery06(LC); // 略称
                            printApiEntity1.setQuery07(busiStockWv.getStackNo()); // 叉板号
                            printApiEntity1.setQuery30(query05); // 打印机IP
                            wmsPrintUtil.SXprintHttpOrTcp(printApiEntity1);
                        }
                    }
                    if (list1.size() > 1 || query02.equals("PMZ")) {
                        ApiEntity printApiEntity1 = new ApiEntity();
                        printApiEntity1.setListType("CHABANBIAOQIAN4");
                        LocalDate printtoday = LocalDate.parse(list1.get(0).getImDate());
                        DateTimeFormatter printformatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
                        String printdateStr = printtoday.format(printformatter);
                        printApiEntity1.setQuery04(printdateStr); //年月日
                        printApiEntity1.setQuery07(query03); // 叉板号
                        printApiEntity1.setQuery30(query05); // 打印机IP
                        wmsPrintUtil.SXprintHttpOrTcp(printApiEntity1);
                    }
                } else {
                    throw new JeecgBootException("T001(210):查询不到库存信息");
                }
            }
        }
        return "";
    }


    /**
     * SX入库捆包解捆
     *
     * @param apiEntity
     * @return
     */
    private String SXRKjiekun(ApiEntity apiEntity) {
        String query02 = apiEntity.getQuery02();// 仓库
        String query03 = apiEntity.getQuery03();// 叉板号
        String query04 = apiEntity.getQuery04();// 是否保留板号
        String query10 = apiEntity.getQuery10(); //抬头文本
        // 查询箱码表
        LambdaQueryWrapper<BusiImBox> busiimboxquery = new LambdaQueryWrapper<>();
        busiimboxquery.eq(BusiImBox::getCharg, query03);
        busiimboxquery.eq(BusiImBox::getWarehouseCode, query02);
        busiimboxquery.eq(BusiImBox::getAttr2, CommonConstantLW.TASK_STATUS_WWC_EN);
        List<BusiImBox> list3 = busiImBoxService.list(busiimboxquery);
        if (CollectionUtil.isNotEmpty(list3)) {
            for (BusiImBox busiimbox : list3) {
                LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02);
                BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, busiimbox.getMaterialCode());
                BusiScanquerywrapper.in(BusiScanLogWv::getLinkNo, busiimbox.getBoxNo());
                List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
                for (BusiScanLogWv busiScanLogWv : BusiScanList) {
                    BusiScanLog busiScanLog = new BusiScanLog();
                    BeanUtils.copyProperties(busiScanLogWv, busiScanLog);
                    BigDecimal negate = new BigDecimal(busiScanLogWv.getAttr5()).negate();
                    busiScanLog.setAttr5(String.valueOf(negate)); // 数量
                    busiScanLog.setId("");
                    busiScanLogService.save(busiScanLog);
                }
                busiimbox.setAttr2(CommonConstantLW.TASK_STATUS_YWC_EN);
                busiimbox.setBinv(query10);
                busiImBoxService.updateById(busiimbox);
            }
            BusiImBox busiImBox = list3.get(0);
            // 是否保留板号
            if (query04.equals("BL")) {
                BusiImBox busiimbox = getBusiImBox(busiImBox.getMaterialCode(), busiImBox.getBoxNo(), busiImBox.getStackNo(), busiImBox.getCharg(), query10);
                busiImBoxService.save(busiimbox);
                try {
                    CompletableFuture.runAsync(() -> {
                        Result<?> result = lwPushItemService.postDataTosxSap(busiImBox.getStackNo(), "rukujiekun", null, null, null);
                    });
                } catch (Exception e) {
                    log.error("e: ", e);
                }
            } else {
                if (busiImBox.getAttr1().equals(CommonConstantLW.SX_SHANG_JIA_QU)) {
                    //TODO 在此调用解捆退回制造接口
                    try {
                        CompletableFuture.runAsync(() -> {
                            Result<?> result = lwPushItemService.postDataTosxSap(busiImBox.getStackNo(), "rukujiekun", null, null, null);
                        });
                    } catch (Exception e) {
                        log.error("e: ", e);
                    }
                }
//                List<String> collect = list3.stream().map(BusiImBox::getId).collect(Collectors.toList());
//                busiImBoxService.removeByIds(collect);
            }
        } else {
            LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
            qwStockWv.eq(BusiStockWv::getImBatchNo, query03);
            qwStockWv.gt(BusiStockWv::getStockNum, 0);
            List<BusiStockWv> list1 = busiStockWvService.list(qwStockWv);
            if (CollectionUtil.isNotEmpty(list1)) {
                for (BusiStockWv busiStockWv : list1) {
                    LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
                    BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02);
                    BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, busiStockWv.getMaterialCode());
                    BusiScanquerywrapper.in(BusiScanLogWv::getLinkNo, busiStockWv.getStackNo());
                    List<BusiScanLogWv> BusiScanList = busiScanLogWvService.list(BusiScanquerywrapper);
                    for (BusiScanLogWv busiScanLogWv : BusiScanList) {
                        BusiScanLog busiScanLog = new BusiScanLog();
                        BeanUtils.copyProperties(busiScanLogWv, busiScanLog);
                        BigDecimal negate = new BigDecimal(busiScanLogWv.getAttr5()).negate();
                        busiScanLog.setAttr5(String.valueOf(negate)); // 数量
                        busiScanLog.setId("");
                        busiScanLogService.save(busiScanLog);
                    }
                    // 添加负库存
                    BusiStock fkc = new BusiStock();
                    BeanUtils.copyProperties(busiStockWv, fkc);
                    fkc.setStockNum(busiStockWv.getStockNum().negate());
                    fkc.setUseableNum(busiStockWv.getUseableNum().negate());
//                    fkc.setBinv(query10);
                    busiStockService.save(fkc);
                    LambdaQueryWrapper<BusiStock> objectLambdaQueryWrapper = new LambdaQueryWrapper<>();
                    objectLambdaQueryWrapper.eq(BusiStock::getImBatchNo, fkc.getImBatchNo());
                    List<BusiStock> list = busiStockService.list(objectLambdaQueryWrapper);
                    if (CollectionUtil.isNotEmpty(list)) {
                        for (BusiStock busiStock : list) {
                            busiStock.setBinv(query10);
                        }
                        busiStockService.updateBatchById(list);
                    }
                }
                // 是否保留板号
                BusiStockWv busiStockWv = list1.get(0);
                if (query04.equals("BL")) {
                    BusiImBox busiimbox = getBusiImBox(busiStockWv.getMaterialCode(), busiStockWv.getStackNo(), busiStockWv.getImBatchNo(), busiStockWv.getImBatchNo(), query10);
                    busiImBoxService.save(busiimbox);
                    try {
                        CompletableFuture.runAsync(() -> {
                            Result<?> result = lwPushItemService.postDataTosxSap(busiStockWv.getImBatchNo(), "rukujiekun", null, null, null);
                        });
                    } catch (Exception e) {
                        log.error("e: ", e);
                    }
                } else {
//                    List<String> collect = list3.stream().map(BusiImBox::getId).collect(Collectors.toList());
//                    busiImBoxService.removeByIds(collect);
                    //TODO 在此调用解捆退回制造过账接口
                    try {
                        CompletableFuture.runAsync(() -> {
                            Result<?> result = lwPushItemService.postDataTosxSap(busiStockWv.getImBatchNo(), "rukujiekun2", null, null, null);
                        });
                    } catch (Exception e) {
                        log.error("e: ", e);
                    }
                }
            } else {
                throw new JeecgBootException("T001(211):查询不到库存信息");
            }
        }
        return "";
    }

    @NotNull
    private static BusiImBox getBusiImBox(String busiImBox, String busiImBox1, String busiImBox2, String busiImBox3, String query10) {
        BusiImBox busiimbox = new BusiImBox();
        busiimbox.setAttr1(CommonConstantLW.SX_RK_JIE_KUN_BL);
        busiimbox.setAttr2(CommonConstantLW.TASK_STATUS_WWC_EN);
        busiimbox.setMaterialCode(busiImBox);
        busiimbox.setBoxNo(busiImBox1);
        busiimbox.setStackNo(busiImBox2);
        busiimbox.setCharg(busiImBox3);
        busiimbox.setId("");
        busiimbox.setBinv(query10);
        return busiimbox;
    }

    /**
     * SX序列号分箱
     *
     * @param apiEntity
     * @return
     */
    private String sxxuliehaofenxiang(ApiEntity apiEntity) throws Exception {
        String query02 = apiEntity.getQuery02();// 仓库
        String query03 = apiEntity.getQuery03();// 物料
        String query04 = apiEntity.getQuery04();// 源序列号
        String query05 = apiEntity.getQuery05();// 新序列号1
        String query06 = apiEntity.getQuery06();// 新数量1
        String query07 = apiEntity.getQuery07();// 新序列号2
        String query08 = apiEntity.getQuery08();// 新数量2

        LambdaQueryWrapper<BusiScanLogWv> BusiScanquerywrapper = new LambdaQueryWrapper<>();
        BusiScanquerywrapper.eq(BusiScanLogWv::getAttr3, query02);
        BusiScanquerywrapper.eq(BusiScanLogWv::getAttr4, query03);
        BusiScanquerywrapper.eq(BusiScanLogWv::getMarkNo, query04);
        BusiScanquerywrapper.eq(BusiScanLogWv::getMarkType, CommonConstantLW.SX_GAO_JIA_QU);
        BusiScanLogWv one = busiScanLogWvService.getOne(BusiScanquerywrapper, false);
        if (one == null) {
            throw new JeecgBootException("T001(212):查询不到序列号库存信息");
        }
        // 添加负库存
        BusiScanLog busiScanLog = new BusiScanLog();
        BeanUtils.copyProperties(one, busiScanLog);
        BusiScanLog negateLog = new BusiScanLog();
        BeanUtils.copyProperties(busiScanLog, negateLog);
        BigDecimal negate = new BigDecimal(1).negate();
        if (StringUtil.isNotEmpty(busiScanLog.getAttr5())) {
            negate = new BigDecimal(busiScanLog.getAttr5()).negate();
        }
        negateLog.setAttr5(negate.toString());
        negateLog.setId(null);
        negateLog.setCreateBy(null);
        negateLog.setCreateTime(null);
        negateLog.setUpdateBy(null);
        negateLog.setUpdateTime(null);
        busiScanLogService.save(negateLog);


        // 添加正数序列号1
        BusiScanLog Log = new BusiScanLog();
        BeanUtils.copyProperties(one, Log);
        Log.setMarkNo(query05);
        Log.setAttr5(query06);
        Log.setId(null);
        Log.setCreateBy(null);
        Log.setCreateTime(null);
        Log.setUpdateBy(null);
        Log.setUpdateTime(null);
        busiScanLogService.save(Log);

        BusiScanLog Log2 = new BusiScanLog();
        BeanUtils.copyProperties(one, Log2);
        Log2.setMarkNo(query07);
        Log2.setAttr5(query08);
        Log2.setId(null);
        Log2.setCreateBy(null);
        Log2.setCreateTime(null);
        Log2.setUpdateBy(null);
        Log2.setUpdateTime(null);
        busiScanLogService.save(Log2);


        return "";
    }


    /**
     * 二次分拣
     *
     * @param apiEntity
     * @return
     */
    private String ercifenjian(ApiEntity apiEntity) throws Exception {
        String query02 = apiEntity.getQuery02();// bc_no,拣货单号
        String query03 = apiEntity.getQuery03();// 物料
        LambdaQueryWrapper<BusiTaskIm> omqueryW = new LambdaQueryWrapper<>();
        omqueryW.in(BusiTaskIm::getExpressNo, Arrays.asList(query02.split(",")));
        omqueryW.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
        omqueryW.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        omqueryW.eq(BusiTaskIm::getMaterialCode, query03);
        List<BusiTaskIm> list = busiTaskImService.list(omqueryW);
        for (BusiTaskIm busiTaskIm : list) {
            ApiEntity apiEntity1 = new ApiEntity();
            apiEntity1.setQuery03(busiTaskIm.getExpressNo());
            apiEntity1.setQuery27(busiTaskIm.getStackNo());
            apiEntity1.setQuery30("确认");
            jipei(apiEntity1);
        }

        LambdaQueryWrapper<BusiTaskIm> omqueryW2 = new LambdaQueryWrapper<>();
        omqueryW2.in(BusiTaskIm::getExpressNo, Arrays.asList(query02.split(",")));
        omqueryW2.eq(BusiTaskIm::getTaskType, CommonConstantLW.TASK_TYPE_JIPEI);
        omqueryW2.eq(BusiTaskIm::getTaskStatus, CommonConstantLW.TASK_STATUS_WWC_EN);
        List<BusiTaskIm> list2 = busiTaskImService.list(omqueryW2);
        if (CollectionUtil.isEmpty(list2)) {
            // 打印
            BusiOm busiOm = new BusiOm();
            LambdaQueryWrapper<BusiOm> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BusiOm::getBcNo, query02);
            List<BusiOm> omList = busiOmService.list(wrapper);
            for (BusiOm om : omList) {
                busiOm.setOmNo(om.getId());
                String downPdfI = busiOmController.downPdfI(busiOm);
                log.info(JSON.toJSONString(downPdfI));
                if (downPdfI.equals("成功")) {
                    Result<?> downPdf = busiOmController.downPdf(busiOm);
                    log.info(JSON.toJSONString(downPdf));
                }
            }

//            List<String> stringList = omList.stream().map(BusiOm::getId).collect(Collectors.toList());
//            String joinedString = String.join(",", stringList);
//            busiOm.setOmNo(joinedString);
//            Result<?> downPdf = busiOmController.downPdf(busiOm);
//            log.info(JSON.toJSONString(downPdf));
        }
        return "";
    }

}
