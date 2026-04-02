package com.base.modules.lwwms.push.service.impl;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.CommonConstantLW;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.common.util.UUIDGenerator;
import com.base.common.util.lwutil.*;
import com.base.common.util.lwutil.constant.ReqTypeConstant;
import com.base.modules.Hl.controller.VBusiStockController;
import com.base.modules.Hl.entity.VHlKwkc;
import com.base.modules.lwwms.data.entity.LwCusWlData;
import com.base.modules.lwwms.data.service.ILwCusWlDataService;
import com.base.modules.lwwms.push.entity.LwPushItem;
import com.base.modules.quartz.entity.SvgmStockEntity;
import com.base.modules.lwwms.push.entity.docEntity;
import com.base.modules.lwwms.push.mapper.LwPushItemMapper;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysDictItemService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.controller.BusiStockController;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.service.IConfWhPickService;
import com.base.modules.wms.di.entity.DiItMethod;
import com.base.modules.wms.di.service.IDiItDsService;
import com.base.modules.wms.di.service.IDiItMethodService;
import com.google.gson.Gson;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.online.cgreport.service.a.b;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Description: 数据推送表
 * @Author: base-boot
 * @Date: 2023-05-24
 * @Version: V1.0
 */
@Service
public class LwPushItemServiceImpl extends ServiceImpl<LwPushItemMapper, LwPushItem> implements ILwPushItemService {
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private b cgreportAPIService;
    @Autowired
    private IDiItDsService diItDsService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private ISysDictItemService sysDictItemService;
    @Autowired
    private IConfWhPickService confWhPickService;
    @Autowired
    private IBusiTaskYikuService busiTaskYikuService;
    @Autowired
    private IBusiTaskYikuHisService busiTaskYikuHisService;
    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;

    @Autowired
    private ILwCusWlDataService iLwCusWlDataService;
    @Autowired
    private IBusiStockFreezeService busiStockFreezeService;
    @Autowired
    private IDiItMethodService diItMethodService;
    @Autowired
    private ILwPushItemService lwPushItemService;
    @Autowired
    private IBusiWorkService busiWorkService;
    @Autowired
    private IBusiWorkInfoService busiWorkInfoService;
    @Autowired
    private IBaseBinService baseBinService;

    @Autowired
    private IBusiTaskLogService busiTaskLogService;
    @Autowired
    private RedissonClient redissonClient;

    //物料凭证取消
    @Override
    public RetDataBO callSapMIGO(JSONObject jsonObject, String uuid, String userName) {
        ReqParamsBO paramsBO = diItDsService.selectBydiDsType("SAP");
        paramsBO.setZnumb("MMI041");
        paramsBO.setReqparams(jsonObject);
        RetDataBO retDataBO = CallOutUtils.callOutSap(paramsBO, uuid, userName);
        return retDataBO;
    }

    //销售发货过账或者取消
    @Override
    public RetDataBO callSapStandard(MMI015Req body, String uuid, String userName) {
        ReqParamsBO paramsBO = diItDsService.selectBydiDsType("SAP");
        paramsBO.setZnumb("MMI015");
        String s = JSON.toJSONString(body);
        JSONObject jsonObject = JSONObject.parseObject(s);
        paramsBO.setReqparams(jsonObject);
        RetDataBO retDataBO = CallOutUtils.callOutSap(paramsBO, uuid, userName);
        return retDataBO;
    }

    //物料凭证生成
    @Override
    public RetDataBO callTransfer(ReqMMI013Body body, String uuid, String userName) {
        ReqParamsBO paramsBO = diItDsService.selectBydiDsType("SAP");
        paramsBO.setZnumb("MMI013");
        List<ReqMMI013Item> item = body.getItem();
        RetDataBO retDataBO = new RetDataBO();
        for (ReqMMI013Item reqMMI013Item : item) {
            if (ReqTypeConstant.REQ_TYPE_WBCG_MATNR.equals(reqMMI013Item.getMatnr())) {
                reqMMI013Item.setMatnr("");
            }
        }
        if (CollectionUtils.isEmpty(item)) {
            retDataBO.setMsgty("E");
            retDataBO.setMsgtx("原始单据删除");
            return retDataBO;
        }
        String s = JSON.toJSONString(body);
        JSONObject jsonObject = JSONObject.parseObject(s);
        paramsBO.setReqparams(jsonObject);
        retDataBO.setMsgty("E");
        retDataBO.setMsgtx("SAP未执行或网络不通或原始单据删除");
        try {
            retDataBO = CallOutUtils.callOutSap(paramsBO, uuid, userName);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return retDataBO;
    }

    //同步到SRM
    @Override
    public String callSrmArrival(List<ReqSrmHeadBO> srmHeadBOList) {
        ReqSrmParamBO srm = diItDsService.selectSrmBydiDsType("SRM");
        srm.setType("DH");
        String s = JSON.toJSONString(srmHeadBOList);
        JSONArray objects = JSONArray.parseArray(s);
        RetSrmDataBO retSrmDataBO = CallOutUtils.callOutSrm(srm, objects);
        return JSON.toJSONString(retSrmDataBO);
    }

    //质检结果数据同步SRM
    @Override
    public String callSrmArrivalZhiJian(List<ReqSrmZhiJianBO> srmZhiJianBOList) {
        ReqSrmParamBO srm = diItDsService.selectSrmBydiDsType("SRMZJ");
        srm.setType("ZJ");
        String s = JSON.toJSONString(srmZhiJianBOList);
        JSONArray objects = JSONArray.parseArray(s);
        RetSrmDataBO retSrmDataBO = CallOutUtils.callOutSrm2(srm, objects);
        return JSON.toJSONString(retSrmDataBO);
    }

    /**
     * 推送移库信息到SAP(所有未成功推送的记录)
     */
    @Override
    public void postDataYKByAll(String userName) {

        List<DictModel> taskTypeByruleNO = sysDictService.getDictItems("linkTypetosap");
        List<String> tasktype = new ArrayList<>();
        for (DictModel dictModel : taskTypeByruleNO) {
            tasktype.add(dictModel.getText());
        }
        String createTime_begin = null;
        try {
            createTime_begin = sysDictService.queryDictTextByKey("post_data_rule", "begindate");//begintime
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (StringUtil.isEmpty(createTime_begin)) {
            createTime_begin = DateUtils.getFirstDate();
        }
        String gongdancangku = "9999";
        try {
            String gongdancangkutemp = sysDictService.getTextByCode("busiyikuconfig", "gongdancangku");
            if (StringUtil.isNotEmpty(gongdancangkutemp)) {
                gongdancangku = gongdancangkutemp;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        LambdaQueryWrapper<BusiTaskYikuHis> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(BusiTaskYikuHis::getCreateTime, createTime_begin)
                .in(BusiTaskYikuHis::getLinkType, tasktype)
                .and(item -> {
                    item.eq(BusiTaskYikuHis::getServiceCode, "").or().isNull(BusiTaskYikuHis::getServiceCode);
                })
                .orderByAsc(BusiTaskYikuHis::getCreateTime);
        //是否启用推送SAP数据只包含当月数据
        LocalDate now = LocalDate.now();
        String isCheckPushCurrentDate = sysDictService.queryDictTextByKey("isCheckPushCurrentDate", "checkDateSap");
        if ("true".equals(isCheckPushCurrentDate)) {
//            wrapper.ge(BusiTaskYikuHis::getCreateTime,now.withDayOfMonth(1));
            wrapper.le(BusiTaskYikuHis::getCreateTime, now.withDayOfMonth(now.lengthOfMonth()));
        }
        List<BusiTaskYikuHis> hisList = busiTaskYikuHisService.list(wrapper);
        if (CollectionUtils.isEmpty(hisList)) {
            return;
        }
        for (BusiTaskYikuHis his : hisList) {
            try {
                if (gongdancangku.contains(his.getWarehouseCode()) ||
                        (StringUtil.isNotEmpty(his.getAttr1()) && gongdancangku.contains(his.getAttr1()))) {
                    lwPushItemService.postData261or262ByOne(his, "admin");
                } else {
                    lwPushItemService.postDataYKByOne(his, "admin");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void postData261or262ByOne(BusiTaskYikuHis his, String userName) {
        String gongdancangku = "9999";
        try {
            String gongdancangkutemp = sysDictService.getTextByCode("busiyikuconfig", "gongdancangku");
            if (StringUtil.isNotEmpty(gongdancangkutemp)) {
                gongdancangku = gongdancangkutemp;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        BusiTaskYikuHis histemp = busiTaskYikuHisService.getById(his.getId());
        if (StringUtil.isNotEmpty(histemp.getServiceCode())) {
            return;
        }
        String redisKey = "postData261262:" + his.getId();
        if (redisUtil.hasKey(redisKey)) {
            throw new JeecgBootException("当前任务正在进行中，请稍后再试：" + his.getTaskNo());
        }
        redisUtil.set(redisKey, redisKey, 3);
        String listType = his.getLinkType();
        String factory = "";
        String lgort = "";
        BusiTaskYiku taskYiku = null;
        List<BusiTaskYiku> taskIms = busiTaskYikuService.lambdaQuery().eq(BusiTaskYiku::getTaskNo, his.getTaskNo()).list();
        if (!CollectionUtils.isEmpty(taskIms)) {
            if (taskIms.size() != 1) {
                return;
            }
            taskYiku = taskIms.get(0);

        }
        if (taskYiku != null) {
            ConfWhPick onefrom = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, taskYiku.getWarehouseCode()).one();
            if (onefrom != null) {
                factory = onefrom.getFactory();
                lgort = onefrom.getAddrNo();
            }
        }
        String umfactory = "";
        String umlgort = "";
        String bldat = DateUtils.getDate("yyyyMMdd");
        ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, his.getWarehouseCode()).one();
        if (one != null) {
            umfactory = one.getFactory();
            umlgort = one.getAddrNo();
        }
        if (CommonConstantLW.TASK_TYPE_YIKU.equals(listType)) {
            // 整托移库
            if (factory.equals(umfactory) && umlgort.equals(lgort)) {
                his.setServiceCode("相同工厂相同地址无需推送");
                busiTaskYikuHisService.updateById(his);
                return;
            }
        }
        ReqMMI013Body body = new ReqMMI013Body();
        List<ReqMMI013Item> list = new ArrayList<>();

        int k = 1;
        String bwart = "";
        String aufnr = "";
        String rsnum = "";
        String rspos = "";
        if (gongdancangku.contains(his.getWarehouseCode())) {
            bwart = "261";
            aufnr = his.getTarStorage();
            if (StringUtil.isNotEmpty(aufnr)) {
                List<BusiWork> works = busiWorkService.lambdaQuery().eq(BusiWork::getWorkNo, aufnr).list();
                if (!CollectionUtils.isEmpty(works)) {
                    List<BusiWorkInfo> list1 = busiWorkInfoService.lambdaQuery().eq(BusiWorkInfo::getWorkNo, aufnr).eq(BusiWorkInfo::getMaterialCode, his.getMaterialCode()).list();
                    if (!CollectionUtils.isEmpty(list1)) {
                        rsnum = works.get(0).getAttr4();
                        rspos = list1.get(0).getAttr2();
                    }
                }
            }
        } else {
            bwart = "262";
            aufnr = taskYiku.getSourceStorage();
            factory = umfactory;
            lgort = umlgort;
            {
                List<BusiWork> works = busiWorkService.lambdaQuery().eq(BusiWork::getWorkNo, aufnr).list();
                if (!CollectionUtils.isEmpty(works)) {
                    List<BusiWorkInfo> list1 = busiWorkInfoService.lambdaQuery().eq(BusiWorkInfo::getWorkNo, aufnr).eq(BusiWorkInfo::getMaterialCode, his.getMaterialCode()).list();
                    if (!CollectionUtils.isEmpty(list1)) {
                        rsnum = works.get(0).getAttr4();
                        rspos = list1.get(0).getAttr2();
                    }
                }
            }
        }
        ReqMMI013Item reqMMI013Item = new ReqMMI013Item();
        reqMMI013Item.setZeile(Integer.toString(k));
        reqMMI013Item.setGuid(his.getId());
        reqMMI013Item.setMatnr(his.getMaterialCode());
        reqMMI013Item.setSgtxt(his.getStackNo());//箱号传入行项目文本
        reqMMI013Item.setMenge(his.getCompleteNum().toString());
        reqMMI013Item.setMeins(his.getTaskUnit());
        if (StringUtil.isNotEmpty(taskYiku.getUseType())) {
            if (taskYiku.getUseType().contains("C")
                    || taskYiku.getUseType().contains("c")) {
                reqMMI013Item.setKunnr(taskYiku.getUseType().substring(1));
                reqMMI013Item.setSobkz("B");
            }
        }
        reqMMI013Item.setBwart(bwart);
        reqMMI013Item.setFactory(factory);
        reqMMI013Item.setLgort(lgort);
        reqMMI013Item.setAufnr(aufnr);
        reqMMI013Item.setRsnum(rsnum);
        reqMMI013Item.setRspos(rspos);
        list.add(reqMMI013Item);
        body.setItem(list);
        ReqMMI013Head reqMMI013Head = new ReqMMI013Head();
        reqMMI013Head.setBldat(bldat);
        String budat = getsapzhangqi("yiku261");
        reqMMI013Head.setBudat(budat);
        reqMMI013Head.setBktxt(his.getTaskNo());
        body.setHead(reqMMI013Head);
        RetDataBO retDataBO = lwPushItemService.callTransfer(body, UUIDGenerator.generate(), userName);
        if ("S".equals(retDataBO.getMsgty())) {
            his.setDealStatus(retDataBO.getMsgtx());
            his.setServiceCode(retDataBO.getSapnum());
            busiTaskYikuHisService.updateById(his);
        } else {
            his.setDealStatus(retDataBO.getMsgtx());
            busiTaskYikuHisService.updateById(his);
        }


    }

    /**
     * 推送移库信息到SAP
     *
     * @param his
     */
    @Override
    public void postDataYKByOne(BusiTaskYikuHis his, String userName) {
        BusiTaskYikuHis histemp = busiTaskYikuHisService.getById(his.getId());
        if (StringUtil.isNotEmpty(histemp.getServiceCode())) {
            return;
        }
        String redisKey = "postDataYK:" + his.getId();
        if (redisUtil.hasKey(redisKey)) {
            throw new JeecgBootException(String.format("S002(002):当前任务正在进行中，请稍后再试：%s",his.getTaskNo()));
        }
        redisUtil.set(redisKey, redisKey, 3);
        String listType = his.getLinkType();
        String factory = "";
        String lgort = "";
        String matnr = "";
        String ummat = "";
        String bwart = "";
        String sobkz = "";
        String lifnr = "";
        BusiTaskYiku taskYiku = null;
        List<BusiTaskYiku> taskIms = busiTaskYikuService.lambdaQuery().eq(BusiTaskYiku::getTaskNo, his.getTaskNo()).list();
        if (!CollectionUtils.isEmpty(taskIms)) {
            taskYiku = taskIms.get(0);
//            if(taskIms.size() != 1){
//                return;
//            }
        }
        if (taskYiku != null) {
            ConfWhPick onefrom = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, taskYiku.getWarehouseCode()).one();
            if (onefrom != null) {
                factory = onefrom.getFactory();
                lgort = onefrom.getAddrNo();
            }
        }
        String umfactory = "";
        String umlgort = "";
        String bldat = DateUtils.getDate("yyyyMMdd");
        ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, his.getWarehouseCode()).one();
        if (one != null) {
            umfactory = one.getFactory();
            umlgort = one.getAddrNo();
        }
        if (CommonConstantLW.TASK_TYPE_YIKU.equals(listType)) {
            // 整托移库
            if (factory.equals(umfactory) && umlgort.equals(lgort)) {
                his.setServiceCode("相同工厂相同地址无需移库");
                busiTaskYikuHisService.updateById(his);
                return;
            }
            bwart = "311";
            matnr = his.getMaterialCode();
            if (StringUtil.isNotEmpty(taskYiku.getUseType()) &&
                    (taskYiku.getUseType().contains("K") || taskYiku.getUseType().contains("k"))) {
                sobkz = "K";
                lifnr = his.getSupplierCode();
            }


        } else if (CommonConstantLW.TASK_TYPE_JSZFXZ.equals(listType)) {
            // 寄售转非限制
            bwart = "411";
            sobkz = "K";
            matnr = his.getMaterialCode();
            lifnr = his.getSupplierCode();
        } else if (CommonConstantLW.TASK_TYPE_FXZZJS.equals(listType)) {
            // 非限制转寄售
            bwart = "412";
            sobkz = "K";
            matnr = his.getMaterialCode();
            lifnr = his.getSupplierCode();
        } else if (CommonConstantLW.TASK_TYPE_XTZH.equals(listType)) {

            matnr = taskYiku.getMaterialCode();
            bwart = "309";
            ummat = his.getMaterialCode();
            if (StringUtil.isNotEmpty(taskYiku.getUseType())) {
                if (taskYiku.getUseType().contains("K") || taskYiku.getUseType().contains("k")) {
                    sobkz = "K";
                    lifnr = taskYiku.getSupplierCode();
                }
            }
        }
        String factory411k = sysDictService.queryDictTextByKey("wmsykbwart", "factory411k");
        String lgort411k = sysDictService.queryDictTextByKey("wmsykbwart", "lgort411k");
        if (StringUtil.isNotEmpty(factory411k)
                && factory411k.contains(umfactory)
                && StringUtil.isNotEmpty(lgort411k)
                && lgort411k.contains(umlgort)
                && bwart.equals("311")
                && StringUtil.isNotEmpty(taskYiku.getUseType()) &&
                (taskYiku.getUseType().contains("K") || taskYiku.getUseType().contains("k"))
        ) {
            bwart = "411";
            sobkz = "K";
            lifnr = his.getSupplierCode();

        }


        ReqMMI013Body body = new ReqMMI013Body();
        List<ReqMMI013Item> list = new ArrayList<>();
        ReqMMI013Item reqMMI013Item = new ReqMMI013Item();
        reqMMI013Item.setZeile("1");
        reqMMI013Item.setBwart(bwart);
        reqMMI013Item.setMatnr(matnr);
        reqMMI013Item.setMenge(his.getCompleteNum().toString());
        reqMMI013Item.setMeins(his.getTaskUnit());
        reqMMI013Item.setSgtxt(his.getStackNo());//箱号传入行项目文本
        reqMMI013Item.setFactory(factory);
        reqMMI013Item.setLgort(lgort);
        reqMMI013Item.setUmwrk(umfactory);
        reqMMI013Item.setUmlgo(umlgort);
        reqMMI013Item.setUmmat(ummat);
        reqMMI013Item.setLifnr(lifnr);
        reqMMI013Item.setSobkz(sobkz);
        reqMMI013Item.setGuid(his.getId());
        if (StringUtil.isNotEmpty(taskYiku.getUseType())) {
            if (taskYiku.getUseType().contains("C")
                    || taskYiku.getUseType().contains("c")) {
                reqMMI013Item.setKunnr(taskYiku.getUseType().substring(1));
                reqMMI013Item.setSobkz("B");
            }
        }

        list.add(reqMMI013Item);
        body.setItem(list);
        ReqMMI013Head reqMMI013Head = new ReqMMI013Head();
        reqMMI013Head.setBldat(bldat);
        String budat = getsapzhangqi(his.getLinkType());
        reqMMI013Head.setBudat(budat);
        reqMMI013Head.setBktxt(his.getTaskNo());
        body.setHead(reqMMI013Head);
        RetDataBO retDataBO = lwPushItemService.callTransfer(body, UUIDGenerator.generate(), userName);
        if ("S".equals(retDataBO.getMsgty())) {
            his.setDealStatus(retDataBO.getMsgtx());
            his.setServiceCode(retDataBO.getSapnum());
            busiTaskYikuHisService.updateById(his);
        } else {
            his.setDealStatus(retDataBO.getMsgtx());
            busiTaskYikuHisService.updateById(his);
        }
    }

    /**
     * 推送冻结解冻信息到SAP(所有未成功推送的记录)
     */
    @Override
    public void postDataDJJDByAll(String userName) {
        try {
            // 推送冻结信息到SAP
            postDataDJByAll(userName);
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            // 推送解冻信息到SAP
            postDataJDByAll(userName);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 推送冻结信息到SAP(所有未成功推送的记录)
     */
    private void postDataDJByAll(String userName) {
        String createTime_begin = null;
        try {
            createTime_begin = sysDictService.queryDictTextByKey("post_data_rule", "begindate");//begintime
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (StringUtil.isEmpty(createTime_begin)) {
            createTime_begin = DateUtils.getFirstDate();
        }


        List<BusiStockFreeze> list = busiStockFreezeService.lambdaQuery()
                .eq(BusiStockFreeze::getActStatus, CommonConstant.ACT_STATUS_SPTG)
                .eq(BusiStockFreeze::getFreezeStatus, "0")
                .ge(BusiStockFreeze::getCreateTime, createTime_begin)
                .and(item -> {
                    item.eq(BusiStockFreeze::getAttr5, "").or().isNull(BusiStockFreeze::getAttr5);
                })
                .orderByAsc(BusiStockFreeze::getCreateTime)
                .list();
        if (list == null || list.size() == 0) {
            return;
        }
        this.postDataDJJD(list, "170", "admin");
    }

    /**
     * 推送解冻信息到SAP(所有未成功推送的记录)
     */
    private void postDataJDByAll(String userName) {
        String createTime_begin = null;
        try {
            createTime_begin = sysDictService.queryDictTextByKey("post_data_rule", "begindate");//begintime
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (StringUtil.isEmpty(createTime_begin)) {
            createTime_begin = DateUtils.getFirstDate();
        }
        List<BusiStockFreeze> list = busiStockFreezeService.lambdaQuery()
                .eq(BusiStockFreeze::getActStatus, CommonConstant.ACT_STATUS_SPTG)
                .ge(BusiStockFreeze::getCreateTime, createTime_begin)
                .eq(BusiStockFreeze::getFreezeStatus, "1")
                .isNotNull(BusiStockFreeze::getJdUser)
                .ne(BusiStockFreeze::getJdUser, "")
                .isNotNull(BusiStockFreeze::getAttr5)
                .ne(BusiStockFreeze::getAttr5, "")
                .and(item -> {
                    item.eq(BusiStockFreeze::getAttr6, "").or().isNull(BusiStockFreeze::getAttr6);
                })
                .list();
        if (list == null || list.size() == 0) {
            return;
        }
        this.postDataDJJD(list, "180", "admin");
    }

    public void postDataDJJD(List<BusiStockFreeze> sflist, String ruleNo, String userName) {
        String bwart = sysDictService.queryDictTextByKey("taskTypeBwart", ruleNo);
        String redisKey = "postDataDJJD:" + ruleNo;
        if (redisUtil.hasKey(redisKey)) {
            throw new JeecgBootException(String.format("S002(003):当前任务正在进行中，请稍后再试：%s",bwart));
        }
        redisUtil.set(redisKey, redisKey, 3);
        String budat = getsapzhangqi(ruleNo);
        String bldat = DateUtils.getDate("yyyyMMdd");
        Map<String, ConfWhPick> warehouseCodeMap = new HashMap<>();
        Map<String, List<BusiStockFreeze>> groupMap = new HashMap<>();
        if ("170".equals(ruleNo)) {
            groupMap = sflist.stream().collect(Collectors.groupingBy(item -> item.getAttr1()));
        } else {
            groupMap = sflist.stream().collect(Collectors.groupingBy(item -> item.getAttr3()));
        }
        for (Map.Entry<String, List<BusiStockFreeze>> entry : groupMap.entrySet()) {
            String linkNo = entry.getKey();
            List<BusiStockFreeze> alllist = entry.getValue(); // 所有的待传输
            ReqMMI013Body body = new ReqMMI013Body();
            int k = 0;
            List<ReqMMI013Item> list = new ArrayList<>();
            for (BusiStockFreeze taskImHis : alllist) {
                try {
                    bldat = com.base.common.util.DateUtils.date2Str(taskImHis.getCreateTime(), com.base.common.util.DateUtils.yyyyMMdd.get());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                k++;
                String warehouseCode = taskImHis.getWarehouseCode();
                String factory = "";
                String lgort = "";
                ConfWhPick whOne = warehouseCodeMap.get(warehouseCode);
                if (whOne == null) {
                    whOne = confWhPickService.lambdaQuery().eq(ConfWhPick::getWarehouseCode, warehouseCode).one();
                    if (whOne == null) {
                        whOne = new ConfWhPick();
                    }
                    warehouseCodeMap.put(warehouseCode, whOne);
                }
                factory = whOne.getFactory();
                lgort = whOne.getAddrNo();
                ReqMMI013Item reqMMI013Item = new ReqMMI013Item();
                reqMMI013Item.setZeile(Integer.toString(k));
                reqMMI013Item.setBwart(bwart);
                reqMMI013Item.setSgtxt(taskImHis.getStackNo());//箱号传入行项目文本
                reqMMI013Item.setGuid(taskImHis.getId() + ruleNo);

                reqMMI013Item.setMatnr(taskImHis.getMaterialCode());
                reqMMI013Item.setMenge(taskImHis.getStockNum().toString());
                reqMMI013Item.setMeins(taskImHis.getUnit());
                if ("170".equals(ruleNo)) {
                    reqMMI013Item.setFactory(factory);
                    reqMMI013Item.setLgort(lgort);
                } else {
                    reqMMI013Item.setFactory(factory);
                    reqMMI013Item.setLgort(lgort);
                    reqMMI013Item.setUmwrk(factory);
                    reqMMI013Item.setUmlgo(lgort);
                }
//                if ("K".equals(taskImHis.getUseType()) || "k".equals(taskImHis.getUseType())) {
                if (StringUtil.isNotEmpty(taskImHis.getUseType()) && (taskImHis.getUseType().contains("K") || taskImHis.getUseType().contains("k"))) {
                    reqMMI013Item.setLifnr(taskImHis.getSupplierCode());
                    reqMMI013Item.setSobkz("K");
                }
                if (StringUtil.isNotEmpty(taskImHis.getUseType())) {
                    if (taskImHis.getUseType().contains("C")
                            || taskImHis.getUseType().contains("c")) {
                        reqMMI013Item.setKunnr(taskImHis.getUseType().substring(1));
                        reqMMI013Item.setSobkz("B");
                    }
                }
                list.add(reqMMI013Item);
            }
            body.setItem(list);
            ReqMMI013Head reqMMI013Head = new ReqMMI013Head();
            reqMMI013Head.setBldat(bldat);
            reqMMI013Head.setBudat(budat);
            reqMMI013Head.setBktxt(linkNo);
            body.setHead(reqMMI013Head);
            RetDataBO retDataBO = lwPushItemService.callTransfer(body, UUIDGenerator.generate(), userName);
            String msgtx = retDataBO.getMsgtx();
            if (StringUtil.isNotEmpty(msgtx) && msgtx.length() > 100) {
                msgtx = msgtx.substring(0, 100);
            }
            if ("S".equals(retDataBO.getMsgty())) {
                for (BusiStockFreeze taskImHis : alllist) {
                    if ("170".equals(ruleNo)) {
                        taskImHis.setAttr5(retDataBO.getSapnum());
                    } else {
                        taskImHis.setAttr6(retDataBO.getSapnum());
                    }
                    taskImHis.setAttr7(msgtx);
                }
            } else {
                for (BusiStockFreeze taskImHis : alllist) {
                    taskImHis.setAttr7(msgtx);
                }
            }
            busiStockFreezeService.updateBatchById(alllist);
        }
    }

    /**
     * 推送历史任务信息到SAP
     */
    public void postDataTaskImHisByAll(String userName) {
        String singlepost = sysDictService.queryDictTextByKey("post_data_rule", "allorsingle");//single
        String createBy = sysDictService.queryDictTextByKey("post_data_rule", "createby");//创建人
        String createTime_begin = null;
        try {
            createTime_begin = sysDictService.queryDictTextByKey("post_data_rule", "begindate");//begintime
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (StringUtil.isEmpty(createTime_begin)) {
            createTime_begin = DateUtils.getFirstDate();
        }

        String createTime_end = null;
        try {
            createTime_end = sysDictService.queryDictTextByKey("post_data_rule", "enddate");//enddate
        } catch (Exception e) {
            e.printStackTrace();
        }
        LambdaQueryWrapper<BusiTaskImHis> busiTaskImHisLambdaQueryWrapper = new LambdaQueryWrapper<>();
        busiTaskImHisLambdaQueryWrapper.ge(BusiTaskImHis::getCreateTime, createTime_begin);
        if (StringUtil.isNotEmpty(createTime_end)) {
            busiTaskImHisLambdaQueryWrapper.le(BusiTaskImHis::getCreateTime, createTime_end);
        }

        busiTaskImHisLambdaQueryWrapper.ne(BusiTaskImHis::getTaskType, CommonConstant.TASK_TYPE_NARU);
        if (!"no".equals(createBy) && StringUtil.isNotEmpty(createBy)) {
            busiTaskImHisLambdaQueryWrapper.in(BusiTaskImHis::getCreateBy, createBy.split(","));
        }
        busiTaskImHisLambdaQueryWrapper.and(q -> {
            q.eq(BusiTaskImHis::getDealStatus, "").or().isNull(BusiTaskImHis::getDealStatus);
        }).orderByAsc(BusiTaskImHis::getCreateTime);
        List<BusiTaskImHis> busiTaskImHis = busiTaskImHisService.list(busiTaskImHisLambdaQueryWrapper);
        if ("single".equals(singlepost)) {
            for (BusiTaskImHis busiTaskImHi : busiTaskImHis) {
                String id = busiTaskImHi.getId();
                String linkNo = busiTaskImHi.getLinkNo();
                String ruleNokey = busiTaskImHi.getTaskType() + busiTaskImHi.getLinkType();
                String ruleNo = sysDictService.queryDictTextByKey("ruleNoBytask_typelink_type", ruleNokey);
                if (StringUtil.isNotEmpty(ruleNo)) {
                    try {
                        postDataToSap(linkNo, ruleNo, id, userName);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    busiTaskImHi.setDealStatus("未配置推送");
                    busiTaskImHisService.updateById(busiTaskImHi);
                }
            }
        } else {
            if (!org.springframework.util.CollectionUtils.isEmpty(busiTaskImHis)) {
                Map<String, List<BusiTaskImHis>> hisMap = busiTaskImHis.stream().collect(Collectors.groupingBy(item -> item.getLinkNo() + item.getTaskType() + item.getLinkType()));
                for (Map.Entry<String, List<BusiTaskImHis>> mentry : hisMap.entrySet()) {
                    List<BusiTaskImHis> tmpList = mentry.getValue();
                    BusiTaskImHis task = tmpList.get(0);
                    String linkNo = task.getLinkNo();
                    String ruleNokey = task.getTaskType() + task.getLinkType();
                    String ruleNo = sysDictService.queryDictTextByKey("ruleNoBytask_typelink_type", ruleNokey);
                    if (StringUtil.isNotEmpty(ruleNo)) {
                        try {
                            postDataToSap(linkNo, ruleNo, "", userName);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        for (BusiTaskImHis his : tmpList) {
                            his.setDealStatus("未配置推送");
                            busiTaskImHisService.updateById(his);
                        }
                    }
                }
            }
        }

    }

    public void zk(String linkno, String ruleno, String id, String userName) {
        String uuid = UUIDGenerator.generate();
        String orderType = sysDictService.queryDictTextByKey("orderTypeByruleNO", ruleno);
        String taskType = sysDictService.queryDictTextByKey("taskTypeByruleNO", ruleno);
        String bldat = com.base.common.util.DateUtils.getDate("yyyyMMdd");
        ReqMMI013Body body = new ReqMMI013Body();
        //获取历史任务
        LambdaQueryWrapper<BusiTaskImHis> busiTaskImHisLambdaQueryWrapper = new LambdaQueryWrapper<>();
        busiTaskImHisLambdaQueryWrapper.eq(BusiTaskImHis::getLinkNo, linkno);
        busiTaskImHisLambdaQueryWrapper.eq(BusiTaskImHis::getLinkType, orderType);
        busiTaskImHisLambdaQueryWrapper.and(q -> {
            q.eq(BusiTaskImHis::getLinkName, "").or().isNull(BusiTaskImHis::getLinkName);
        });
        if (StringUtil.isNotEmpty(id)) {
            busiTaskImHisLambdaQueryWrapper.eq(BusiTaskImHis::getId, id);
        }
        busiTaskImHisLambdaQueryWrapper.eq(BusiTaskImHis::getTaskType, taskType);
        busiTaskImHisLambdaQueryWrapper.in(BusiTaskImHis::getImGoodsType, Arrays.asList("K,k".split(",")));
        List<BusiTaskImHis> busiTaskImHis = busiTaskImHisService.list(busiTaskImHisLambdaQueryWrapper);
        if (org.springframework.util.CollectionUtils.isEmpty(busiTaskImHis)) {
            return;
        }
        String bwart = sysDictService.queryDictTextByKey("taskTypeBwart", ruleno + "zk");
        int k = 0;
        List<ReqMMI013Item> list = new ArrayList<>();
        for (BusiTaskImHis taskImHis : busiTaskImHis) {
            try {
                bldat = com.base.common.util.DateUtils.date2Str(taskImHis.getCreateTime(), com.base.common.util.DateUtils.yyyyMMdd.get());
            } catch (Exception e) {
                e.printStackTrace();
            }
            k++;
            ReqMMI013Item reqMMI013Item = new ReqMMI013Item();
            reqMMI013Item.setGuid(taskImHis.getId() + "Zk");
            reqMMI013Item.setZeile(Integer.toString(k));
            reqMMI013Item.setBwart(bwart);
            reqMMI013Item.setSgtxt(taskImHis.getStackNo());//箱号传入行项目文本

            reqMMI013Item.setMatnr(taskImHis.getMaterialCode());
            reqMMI013Item.setMenge(taskImHis.getCompleteNum().toString());
            reqMMI013Item.setMeins(taskImHis.getTaskUnit());
            String factory = "";
            String lgort = "";
            LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
            confWhPickLambdaQueryWrapper.eq(ConfWhPick::getWarehouseCode, taskImHis.getWarehouseCode());
            ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
            if (one != null) {
                factory = one.getFactory();
                lgort = one.getAddrNo();
            }
            reqMMI013Item.setFactory(factory);
            reqMMI013Item.setLgort(lgort);
            reqMMI013Item.setUmwrk(factory);
            reqMMI013Item.setUmlgo(lgort);
            reqMMI013Item.setSobkz("K");
            reqMMI013Item.setLifnr(taskImHis.getSupplierCode());
            list.add(reqMMI013Item);
        }
        body.setItem(list);
        ReqMMI013Head reqMMI013Head = new ReqMMI013Head();
        reqMMI013Head.setBldat(bldat);
        String budat = getsapzhangqi(ruleno);
        reqMMI013Head.setBudat(budat);
        reqMMI013Head.setBktxt(linkno + "zk");
        body.setHead(reqMMI013Head);
        RetDataBO retDataBO = lwPushItemService.callTransfer(body, uuid, userName);
        if ("S".equals(retDataBO.getMsgty())) {
            for (BusiTaskImHis taskImHis : busiTaskImHis) {
                taskImHis.setOmsOrderid(retDataBO.getSapnum());
                taskImHis.setLinkName(retDataBO.getMsgtx());
                busiTaskImHisService.updateById(taskImHis);
            }
        } else {
            String message = "";
            for (BusiTaskImHis taskImHis : busiTaskImHis) {
                message = retDataBO.getMsgtx();
                taskImHis.setOmsOrderid(retDataBO.getMsgtx());
                busiTaskImHisService.updateById(taskImHis);
            }
            throw new JeecgBootException(message);
        }
    }


    @Override
    public void vl02n(String linkno, String ruleno, String chongxiao, String userName) {

        //获取历史任务
        String bldat = com.base.common.util.DateUtils.getDate("yyyyMMdd");
        String uuid = UUIDGenerator.generate();
        LambdaQueryWrapper<BusiTaskImHis> busiTaskImHisLambdaQueryWrapper = new LambdaQueryWrapper<>();
        busiTaskImHisLambdaQueryWrapper.eq(BusiTaskImHis::getLinkNo, linkno);
        busiTaskImHisLambdaQueryWrapper.in(BusiTaskImHis::getTaskType, Arrays.asList("shangjia,faliao".split(",")));
        List<BusiTaskImHis> busiTaskImHis = busiTaskImHisService.list(busiTaskImHisLambdaQueryWrapper);
        if (org.springframework.util.CollectionUtils.isEmpty(busiTaskImHis)) {
        } else {
            Map<String, List<BusiTaskImHis>> groupbusiTaskImHis = busiTaskImHis.stream().collect(Collectors.groupingBy(item -> item.getLineItemNo() + item.getProduceBatchNo()));
            MMI015Req body = new MMI015Req();
            body.setVbeln(linkno);
            if (StringUtil.isNotEmpty(chongxiao)) {
                body.setZflag("D");
            }
            String budat = getsapzhangqi(ruleno);
            body.setBudat(budat);
            List<MMI015ItemReq> list = new ArrayList<>();
            for (Map.Entry<String, List<BusiTaskImHis>> mentry : groupbusiTaskImHis.entrySet()) {
                MMI015ItemReq mmi015ItemReq = new MMI015ItemReq();
                List<BusiTaskImHis> value1 = mentry.getValue();
                BusiTaskImHis info = value1.get(0);
                try {
                    bldat = com.base.common.util.DateUtils.date2Str(info.getCreateTime(), com.base.common.util.DateUtils.yyyyMMdd.get());
                } catch (Exception e) {
                    e.printStackTrace();
                }
                BigDecimal menge = new BigDecimal("0");
                for (BusiTaskImHis taskImHis : value1) {
                    menge = menge.add(taskImHis.getCompleteNum());
                }
                mmi015ItemReq.setPosnr(info.getLinkLineItemNo());
                mmi015ItemReq.setLfimg(menge.toString());
                try {
                    mmi015ItemReq.setLgort(info.getWarehouseCode().substring(info.getWarehouseCode().length() - 4));
                    mmi015ItemReq.setZwmspc(info.getProduceBatchNo());
                } catch (Exception e) {
                }
                list.add(mmi015ItemReq);
            }
            body.setItem(list);
            body.setBldat(bldat);
            RetDataBO retDataBO = lwPushItemService.callSapStandard(body, uuid, userName);
            if ("S".equals(retDataBO.getMsgty())) {
                for (BusiTaskImHis taskImHis : busiTaskImHis) {
                    if (StringUtil.isNotEmpty(chongxiao)) {
                        taskImHis.setExpressNo(retDataBO.getSapnum());
                    } else {
                        taskImHis.setOmsOrderid(retDataBO.getSapnum());
                    }
                    taskImHis.setDealStatus(retDataBO.getMsgtx());
                    busiTaskImHisService.updateById(taskImHis);
                }
            } else {
                for (BusiTaskImHis taskImHis : busiTaskImHis) {
                    taskImHis.setOmsOrderid(retDataBO.getMsgtx());
                    busiTaskImHisService.updateById(taskImHis);
                }
            }
        }

    }


    public Result<?> postDataToSap(String linkno, String ruleno, String id, String userName) {
        String uuid = UUIDGenerator.generate();
        String bldat = com.base.common.util.DateUtils.getDate("yyyyMMdd");
        String rediskey = linkno + id + ruleno;
        RLock lock = redissonClient.getLock(rediskey);
        try {
            boolean b = lock.tryLock(0, 30, TimeUnit.SECONDS);
            if (!b) {
                return Result.error("S002(004):请勿重复提交推送！%s" , rediskey);
            }

            String iszhuan = sysDictService.queryDictTextByKey("zkByruleNO", ruleno);
            String rsnumpos = sysDictService.queryDictTextByKey("rsnumrsposzhuan", "rsnumrsposzhuan");
            if (StringUtil.isNotEmpty(iszhuan)) {
                zk(linkno, ruleno, id, userName);
            }
            if ("40".equals(ruleno)) {//销售过账
                vl02n(linkno, ruleno, "", userName);
                return Result.error("S002(005):销售过账！");
            }


            String orderType = sysDictService.queryDictTextByKey("orderTypeByruleNO", ruleno);
            String taskType = sysDictService.queryDictTextByKey("taskTypeByruleNO", ruleno);
            ReqMMI013Body body = new ReqMMI013Body();
            //获取历史任务
            LambdaQueryWrapper<BusiTaskImHis> busiTaskImHisLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiTaskImHisLambdaQueryWrapper.eq(BusiTaskImHis::getLinkNo, linkno);
            busiTaskImHisLambdaQueryWrapper.eq(BusiTaskImHis::getLinkType, orderType);
            busiTaskImHisLambdaQueryWrapper.and(q -> {
                q.eq(BusiTaskImHis::getDealStatus, "").or().isNull(BusiTaskImHis::getDealStatus);
            });
            if (StringUtil.isNotEmpty(id)) {
                busiTaskImHisLambdaQueryWrapper.eq(BusiTaskImHis::getId, id);
            }
            busiTaskImHisLambdaQueryWrapper.eq(BusiTaskImHis::getTaskType, taskType);
            //是否启用推送SAP数据只包含当月数据
            LocalDate now = LocalDate.now();
            String isCheckPushCurrentDate = sysDictService.queryDictTextByKey("isCheckPushCurrentDate", "checkDateSap");
            if ("true".equals(isCheckPushCurrentDate)) {
                //本月第一天
                busiTaskImHisLambdaQueryWrapper.ge(BusiTaskImHis::getCreateTime, now.withDayOfMonth(1));
                //本月最后一天
                busiTaskImHisLambdaQueryWrapper.le(BusiTaskImHis::getCreateTime, now.withDayOfMonth(now.lengthOfMonth()));
            }
            List<BusiTaskImHis> busiTaskImHis = busiTaskImHisService.list(busiTaskImHisLambdaQueryWrapper);
            Map<String, List<BusiTaskImHis>> groupbusiTaskImHis = busiTaskImHis.stream().collect(Collectors.groupingBy(BusiTaskImHis::getLinkNo, Collectors.toList()));
            for (Map.Entry<String, List<BusiTaskImHis>> entry : groupbusiTaskImHis.entrySet()) {
                String linkNo = entry.getKey();
                HashMap<String, String> map = new HashMap<>();
                map.put("query1", linkNo);
                map.put("query2", orderType);
                List<BusiTaskImHis> alllist = new ArrayList<>(); // 所有的待传输
                alllist = entry.getValue();
                String query2 = "";
                LambdaQueryWrapper<DiItMethod> queryWrapper = new LambdaQueryWrapper();
                queryWrapper.eq(DiItMethod::getDiItRuleNo, ruleno);
                List<DiItMethod> listDiItMethod = diItMethodService.list(queryWrapper);
                List<docEntity> listdoctemp = new ArrayList<>();
                for (DiItMethod t : listDiItMethod) {
                    String code = t.getDiDatasource();//如果是在线开发的数据源则用此种方法
                    try {
                        if (StringUtil.isNotEmpty(code)) {
                            Map maps = new HashMap();
                            //map替换sql中数据
                            if (map != null) {
                                for (String key : map.keySet()) {
                                    maps.put(key, map.get(key));
                                }
                                maps.put("getAll", null);
                                maps.put("pageNo", 1);
                                maps.put("pageSize", 99999);
                                maps.put("_t", "");
                            } else {
                                maps.put("getAll", "true");
                            }
                            Object result = this.cgreportAPIService.getDataById(code, maps).get("records");
                            List<Map<String, Object>> listres = (List<Map<String, Object>>) result;
                            for (Map<String, Object> stringObjectMap : listres) {
                                docEntity docEntity = new docEntity();
                                for (int i = 1; i <= stringObjectMap.size(); i++) {
                                    String dataelement = "query" + i;
                                    String querytemp = "";
                                    try {
                                        Object o = stringObjectMap.get(dataelement);
                                        if (o != null) {
                                            querytemp = o.toString();
                                            if (i == 1) {
                                                docEntity.setQuery1(querytemp);
                                            }
                                            if (i == 2) {
                                                query2 = querytemp;
                                                docEntity.setQuery2(querytemp);
                                            }
                                            if (i == 3) {
                                                docEntity.setQuery3(querytemp);
                                            }
                                            if (i == 4) {
                                                docEntity.setQuery4(querytemp);
                                            }
                                            if (i == 5) {
                                                docEntity.setQuery5(querytemp);
                                            }
                                            if (i == 6) {
                                                docEntity.setQuery6(querytemp);
                                            }
                                            if (i == 7) {
                                                docEntity.setQuery7(querytemp);
                                            }
                                            if (i == 8) {
                                                docEntity.setQuery8(querytemp);
                                            }
                                            if (i == 9) {
                                                docEntity.setQuery9(querytemp);
                                            }
                                            if (i == 10) {
                                                docEntity.setQuery10(querytemp);
                                            }
                                            if (i == 11) {
                                                docEntity.setQuery11(querytemp);
                                            }
                                            if (i == 12) {
                                                docEntity.setQuery12(querytemp);
                                            }
                                            if (i == 13) {
                                                docEntity.setQuery13(querytemp);
                                            }
                                            if (i == 14) {
                                                docEntity.setQuery14(querytemp);
                                            }
                                            if (i == 15) {
                                                docEntity.setQuery15(querytemp);
                                            }
                                            if (i == 16) {
                                                docEntity.setQuery16(querytemp);
                                            }
                                            if (i == 17) {
                                                docEntity.setQuery17(querytemp);
                                            }
                                            if (i == 18) {
                                                docEntity.setQuery18(querytemp);
                                            }
                                        }
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                                listdoctemp.add(docEntity);
                            }
                        }
                    } catch (Exception e) {
                    }
                }
                orderType = query2;
                System.out.println("ordertype" + orderType);
                String bwart = sysDictService.queryDictTextByKey("taskTypeBwart", ruleno);
                int k = 0;
                List<ReqMMI013Item> list = new ArrayList<>();
                for (BusiTaskImHis taskImHis : alllist) {
                    try {
                        bldat = com.base.common.util.DateUtils.date2Str(taskImHis.getCreateTime(), com.base.common.util.DateUtils.yyyyMMdd.get());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    k++;
                    ReqMMI013Item reqMMI013Item = new ReqMMI013Item();
                    reqMMI013Item.setZeile(Integer.toString(k));
                    if (orderType.contains("FHD") || orderType.equals("CGFH") || orderType.equals("CGTH") || orderType.equals("XSTH-STO")) {
                        reqMMI013Item.setKzbew("B");
                    }
                    if (orderType.equals("ruku") || orderType.equals("tuiku") || orderType.equals("cjruku")) {
                        reqMMI013Item.setKzbew("F");
                    }
                    reqMMI013Item.setGuid(taskImHis.getId());
                    reqMMI013Item.setMatnr(taskImHis.getMaterialCode());
                    reqMMI013Item.setSgtxt(taskImHis.getStackNo());//箱号传入行项目文本
                    reqMMI013Item.setMenge(taskImHis.getCompleteNum().toString());
                    reqMMI013Item.setMeins(taskImHis.getTaskUnit());
                    if (StringUtil.isNotEmpty(taskImHis.getImGoodsType())) {
                        if (taskImHis.getImGoodsType().contains("K")
                                || taskImHis.getImGoodsType().contains("k")) {
                            if (bwart.equals("311")
                                    || bwart.equals("411")
                            ) {
                                reqMMI013Item.setLifnr(taskImHis.getSupplierCode());
                                reqMMI013Item.setSobkz("K");
                            }
                        }
                    }
                    if (StringUtil.isNotEmpty(taskImHis.getImGoodsType())) {
                        if (taskImHis.getImGoodsType().contains("C")
                                || taskImHis.getImGoodsType().contains("c")) {
                            reqMMI013Item.setKunnr(taskImHis.getImGoodsType().substring(1));
                            reqMMI013Item.setSobkz("B");
                        }
                    }
                    boolean ishave = false;
                    String hisstr = "";
                    if (orderType.equals("FHD")) {
                        hisstr = linkNo + "-" + taskImHis.getLinkLineItemNo();
                    } else if (orderType.contains("CGTH")) {

                        hisstr = linkNo + "-" + taskImHis.getLinkLineItemNo();

                    } else if (orderType.contains("touliao") || orderType.contains("tuiliao")) {
                        hisstr = linkNo + "-" + taskImHis.getMaterialCode() + "-" + taskImHis.getStackNo();
                        if (!StringUtil.isEmpty(taskImHis.getLinkLineItemNo())) {
                            hisstr = hisstr + "-" + taskImHis.getLinkLineItemNo();
                        }

                    } else {
                        hisstr = taskImHis.getMaterialCode();
                    }
                    for (docEntity docEntity : listdoctemp) {
                        String docstr = "";
                        if (orderType.equals("FHD")) {
                            docstr = docEntity.getQuery1() + "-" + docEntity.getQuery16();
                        } else if (orderType.contains("CGTH")) {

                            docstr = docEntity.getQuery11() + "-" + docEntity.getQuery12();

                        } else if (orderType.contains("touliao") || orderType.contains("tuiliao")) {
                            docstr = docEntity.getQuery1() + "-" + docEntity.getQuery7() + "-" + docEntity.getQuery16();
                            if (!StringUtil.isEmpty(docEntity.getQuery14())) {
                                docstr = docstr + "-" + docEntity.getQuery14() + docEntity.getQuery15();
                            }
                        } else {
                            docstr = docEntity.getQuery7();
                        }
                        if (docstr.equals(hisstr)) {
                            reqMMI013Item.setFactory(docEntity.getQuery3());
                            reqMMI013Item.setLgort(docEntity.getQuery4());
                            if (bwart.equals("101") || bwart.equals("261") || bwart.equals("531")) {
                                String factory = "";
                                String lgort = "";
                                LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                confWhPickLambdaQueryWrapper.eq(ConfWhPick::getWarehouseCode, taskImHis.getWarehouseCode());
                                ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
                                if (one != null) {
                                    factory = one.getFactory();
                                    lgort = one.getAddrNo();
                                }
                                reqMMI013Item.setFactory(factory);
                                reqMMI013Item.setLgort(lgort);
                            }
                            if (bwart.equals("313")
                                    || bwart.equals("315")
                                    || bwart.equals("411")
                                    || bwart.equals("311")) {

                                reqMMI013Item.setUmwrk(docEntity.getQuery5());
                                reqMMI013Item.setUmlgo(docEntity.getQuery6());
                                if ("jipei".equals(taskImHis.getTaskType()) || "dbruku".equals(taskImHis.getLinkType())) {
                                    String factory = "";
                                    String lgort = "";
                                    String binNo = taskImHis.getTarStorage();
                                    BaseBin bin = baseBinService.getByBinNoOrRfid(binNo);
                                    LambdaQueryWrapper<ConfWhPick> confWhPickLambdaQueryWrapper = new LambdaQueryWrapper<>();
                                    confWhPickLambdaQueryWrapper.eq(ConfWhPick::getWarehouseCode, bin.getWarehouseCode());
                                    ConfWhPick one = confWhPickService.getOne(confWhPickLambdaQueryWrapper);
                                    if (one != null) {
                                        factory = one.getFactory();
                                        lgort = one.getAddrNo();
                                    }
                                    reqMMI013Item.setUmwrk(factory);
                                    reqMMI013Item.setUmlgo(lgort);
                                }


                            }
                            //                        reqMMI013Item.setKunnr(docEntity.getQuery9());
                            reqMMI013Item.setKostl(docEntity.getQuery10());
                            if (orderType.contains("XSTH-STO") || orderType.contains("FHD") || orderType.equals("CGFH") || orderType.equals("CGTH")) {
                                reqMMI013Item.setEbeln(docEntity.getQuery11());
                                reqMMI013Item.setEbelp(docEntity.getQuery12());
                            }
                            if (bwart.equals("313") || bwart.equals("315")) {
                                reqMMI013Item.setAufnr("");
                                reqMMI013Item.setRsnum("");
                                reqMMI013Item.setRspos("");
                            } else if (bwart.equals("101")
                                    || orderType.equals("ruku")
                                    || orderType.equals("tuiku")
                                    || bwart.equals("201")
                                    || bwart.equals("202")
                                    || bwart.equals("Y01")
                                    || bwart.equals("Y02")) {
                                if (StringUtil.isNotEmpty(docEntity.getQuery13())) {
                                    reqMMI013Item.setAufnr(docEntity.getQuery13());
                                    if (bwart.equals("201")) {
                                        bwart = "Y01";
                                    }
                                    if (bwart.equals("202")) {
                                        bwart = "Y02";
                                    }
                                }
                            } else if (bwart.equals("261") || bwart.equals("262")) {
                                reqMMI013Item.setAufnr(docEntity.getQuery13());
                                String rsnum = "";
                                String rspos = "";
                                rsnum = docEntity.getQuery14();
                                rspos = docEntity.getQuery15();
                                if (StringUtil.isNotEmpty(rsnum) && StringUtil.isNotEmpty(rspos) && "true".equals(rsnumpos)) {
                                    rsnum = docEntity.getQuery15();
                                    rspos = docEntity.getQuery14();
                                    int stringLenrsnum = StringUtil.getStringLen(rsnum);
                                    int stringLenrspos = StringUtil.getStringLen(rspos);
                                    if (stringLenrspos > stringLenrsnum) {
                                        rsnum = docEntity.getQuery14();
                                        rspos = docEntity.getQuery15();
                                    }
                                }
                                reqMMI013Item.setRsnum(rsnum);
                                reqMMI013Item.setRspos(rspos);
                            }
                            if (StringUtil.isNotEmpty(docEntity.getQuery9())) {
                                reqMMI013Item.setSobkz("B");
                            }
                            if (orderType.contains("FHD")) {
                                reqMMI013Item.setSrms(linkNo);
                                reqMMI013Item.setSrmshh(docEntity.getQuery16());
                            }
                            if (orderType.contains("STO")) {
                                reqMMI013Item.setVbeln_im(docEntity.getQuery17());
                                reqMMI013Item.setVbelp_im(docEntity.getQuery18());
                            }
                            ishave = true;
                            break;
                        }
                    }
                    taskImHis.setOmsOrderid(null);
                    if (!ishave) {
                        taskImHis.setOmsOrderid("查不到原始单据");
                        busiTaskImHisService.updateById(taskImHis);
                        continue;
                    }
                    reqMMI013Item.setBwart(bwart);
                    if ("411".equals(bwart) && !"K".equals(reqMMI013Item.getSobkz())) {
                        reqMMI013Item.setBwart("311");
                        reqMMI013Item.setLifnr("");
                    }
                    list.add(reqMMI013Item);
                }
                body.setItem(list);
                ReqMMI013Head reqMMI013Head = new ReqMMI013Head();
                reqMMI013Head.setBldat(bldat);
                String budat = getsapzhangqi(ruleno);
                reqMMI013Head.setBudat(budat);
                reqMMI013Head.setBktxt(linkNo);
                if (orderType.contains("STO")) {
                    reqMMI013Head.setXblnr(linkNo);
                }
                body.setHead(reqMMI013Head);
                if (CollectionUtils.isEmpty(list)) {
                    return Result.error("S002(006):无数据提交到SAP");
                }
                RetDataBO retDataBO = lwPushItemService.callTransfer(body, uuid, userName);
                if ("S".equals(retDataBO.getMsgty())) {
                    for (BusiTaskImHis taskImHis : alllist) {
                        if ("查不到原始单据".equals(taskImHis.getOmsOrderid())) {
                            taskImHis.setOmsOrderid("查不到原始单据");
                            busiTaskImHisService.updateById(taskImHis);
                            continue;
                        }
                        taskImHis.setOmsOrderid(retDataBO.getSapnum());
                        taskImHis.setDealStatus(retDataBO.getMsgtx());
                        busiTaskImHisService.updateById(taskImHis);
                    }
                } else {
                    for (BusiTaskImHis taskImHis : alllist) {
                        taskImHis.setOmsOrderid(retDataBO.getMsgtx());
                        busiTaskImHisService.updateById(taskImHis);
                    }
                }
                return Result.OK(retDataBO);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
        return Result.error("S002(007):无数据");
    }

    /***
     * 推送SGNVM收发流水
     * @param appid
     */
    public void sgmvStocksf(String appid) {
        TokenService tokenService = new TokenService();
        String timestamp = Long.toString(System.currentTimeMillis());
        String token = tokenService.generateToken(timestamp); // 使用当前时间戳生成 Token
        //需修改改为读在线报表
        JSONArray jsonArray = new JSONArray();
        LambdaQueryWrapper<DiItMethod> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(DiItMethod::getDiItRuleNo, appid);
        List<DiItMethod> listDiItMethod = diItMethodService.list(queryWrapper);
        List<Map<String, Object>> listres = new ArrayList<>();
        for (DiItMethod t : listDiItMethod) {
            String code = t.getDiDatasource();//如果是在线开发的数据源则用此种方法
            try {
                if (StringUtil.isNotEmpty(code)) {
                    Map maps = new HashMap();
                    maps.put("pageNo", 1);
                    maps.put("pageSize", 999999);
                    //map替换sql中数据
                    Object result = this.cgreportAPIService.getDataById(code, maps).get("records");
                    listres = (List<Map<String, Object>>) result;
                }
            } catch (Exception e) {
            }
        }
        try {

//            String urlinv = "https://scmapi-test.sgmw.com.cn/api/dump/ext_invlog";
            ReqParamsBO paramsBO = diItDsService.selectBydiDsType("scmapiinvlog");
            if (paramsBO == null) {
                throw new JeecgBootException("S002(008):请配置scmapiinvlog数据源");
            }
            URL url = new URL(paramsBO.getUrl());

            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");

            connection.setRequestProperty("Appid", paramsBO.getUsername());
            connection.setRequestProperty("Timestamp", timestamp);
            connection.setRequestProperty("token", token);

            connection.setDoInput(true);
            connection.setDoOutput(true);

            List<SvgmStockEntity> dataList = new ArrayList<>();
            for (Map<String, Object> listre : listres) {
                SvgmStockEntity entity = new SvgmStockEntity();
                LambdaQueryWrapper<LwCusWlData> busiImBoxLambdaQueryWrapper = new LambdaQueryWrapper<>();
                busiImBoxLambdaQueryWrapper.eq(LwCusWlData::getMatnr, listre.get("query01"));
                List<LwCusWlData> lwCusWlDataList = iLwCusWlDataService.list(busiImBoxLambdaQueryWrapper);
                if (lwCusWlDataList == null || lwCusWlDataList.isEmpty()) {
                    // 未找到对应的主机图号
                    System.out.println("未找到对应的主机图号");
                    continue;
                }

                LwCusWlData lwCusWlData3 = lwCusWlDataList.get(0);
                if (lwCusWlData3 == null || lwCusWlData3.getKdmat() == null) {
                    System.out.println("当前数据为空，跳过该条数据继续查询下一条数据");
                    continue;
                }
                System.out.println(lwCusWlData3.getMatnr());
                String generatedNumber = String.valueOf(System.currentTimeMillis() / 1000);
                String dh = listre.get("query02") == null || "".equals(listre.get("query02")) ? generatedNumber : (String) listre.get("query02");
                entity.setSheetNo(dh);
                String zj = lwCusWlData3.getKdmat();
                String id = dh + zj;
                entity.setId(id);
                entity.setType((String) listre.get("query05"));//需修改取在线报表中固定值
                entity.setSupplierId((String) listre.get("query06"));//需修改取在线报表中固定值
                entity.setSupplierName((String) listre.get("query07"));//需修改取在线报表中固定值
                entity.setPartId(lwCusWlData3.getKdmat());
                entity.setPartName((String) listre.get("query04"));
                entity.setIsIn((String) listre.get("query15"));
                Timestamp timestampFromDB = (java.sql.Timestamp) listre.get("query16");
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
                String dateStr = dateFormat.format(timestampFromDB);
                entity.setDate(dateStr);
                entity.setCarrierId((String) listre.get("query06"));//需修改取在线报表中固定值
                entity.setCarrierName((String) listre.get("query07"));//需修改取在线报表中固定值
//
                Object stockNumObj = listre.get("task_num");
                BigDecimal stockNum = (BigDecimal) stockNumObj;
                int stockNumInt = stockNum.intValue();
                entity.setParts(stockNumInt);
                entity.setTotalParts(stockNumInt);
                entity.setUnit((String) listre.get("query08"));//需修改取在线报表值
                entity.setSheetType((String) listre.get("query11"));//需修改取在线报表值
                entity.setWarehouseName((String) listre.get("query07"));//需修改取在线报表值

                //单独处理物料不一样的传递对应的仓库
                String materialName = (String) listre.get("query01");
                if (materialName.startsWith("P91")) {
                    entity.setZoneId("1701");//需修改取在线报表中固定值
                    entity.setWarehouseId("1701");//需修改取在线报表中固定值
                } else if (materialName.startsWith("A91")) {
                    entity.setZoneId("HX01");//需修改取在线报表中固定值
                    entity.setWarehouseId("HX01-PJ");//需修改取在线报表中固定值
                }
                dataList.add(entity);
            }
            // 将List转换为JSON字符串
            Gson gson = new Gson();
            String requestBody = gson.toJson(dataList);

            OutputStream outputStream = connection.getOutputStream();
            outputStream.write(requestBody.getBytes(StandardCharsets.UTF_8));
            outputStream.close();

            int responseCode = connection.getResponseCode();

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            System.out.println("Response Code: " + responseCode);
            System.out.println("Response Body: " + response);

            connection.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /***
     * 向SGVM定时推送库存
     * @param appid
     */
    public void sgmvStock(String appid) {
        TokenService tokenService = new TokenService();
        String timestamp = Long.toString(System.currentTimeMillis());
        String token = tokenService.generateToken(timestamp); // 使用当前时间戳生成 Token
        //需修改改为读在线报表
        JSONArray jsonArray = new JSONArray();
        LambdaQueryWrapper<DiItMethod> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(DiItMethod::getDiItRuleNo, appid);
        List<DiItMethod> listDiItMethod = diItMethodService.list(queryWrapper);
        List<Map<String, Object>> listres = new ArrayList<>();
        for (DiItMethod t : listDiItMethod) {
            String code = t.getDiDatasource();//如果是在线开发的数据源则用此种方法
            try {
                if (StringUtil.isNotEmpty(code)) {
                    Map maps = new HashMap();
                    //map替换sql中数据
                    maps.put("pageNo", 1);
                    maps.put("pageSize", 999999);
                    Object result = this.cgreportAPIService.getDataById(code, maps).get("records");
                    listres = (List<Map<String, Object>>) result;
                }
            } catch (Exception e) {
            }
        }
        try {
//            String urlinv = "https://scmapi-test.sgmw.com.cn/api/dump/ext_inv";
            ReqParamsBO paramsBO = diItDsService.selectBydiDsType("scmapiinv");
            if (paramsBO == null) {
                throw new JeecgBootException("S002(009):请配置scmapiinv数据源");
            }
            URL url = new URL(paramsBO.getUrl());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");

            connection.setRequestProperty("Appid", paramsBO.getUsername());
            connection.setRequestProperty("Timestamp", timestamp);
            connection.setRequestProperty("token", token);

            connection.setDoInput(true);
            connection.setDoOutput(true);
            List<SvgmStockEntity> dataList = new ArrayList<>();
            for (Map<String, Object> listre : listres) {
                LambdaQueryWrapper<LwCusWlData> busiImBoxLambdaQueryWrapper = new LambdaQueryWrapper<>();
                busiImBoxLambdaQueryWrapper.eq(LwCusWlData::getMatnr, listre.get("query01"));
                List<LwCusWlData> lwCusWlDataList = iLwCusWlDataService.list(busiImBoxLambdaQueryWrapper);
                if (lwCusWlDataList == null || lwCusWlDataList.isEmpty()) {
                    System.out.println("未找到对应的主机图号");
                    continue;
                }
                LwCusWlData lwCusWlData3 = lwCusWlDataList.get(0);
                if (lwCusWlData3 == null || lwCusWlData3.getKdmat() == null) {
                    System.out.println("当前数据为空，跳过该条数据继续查询下一条数据");
                    continue;
                }
                SvgmStockEntity entity = new SvgmStockEntity();
                LocalDate date = LocalDate.now();
                String warehouseCode = (String) listre.get("query03");//需修改取在线报表
                String goods = lwCusWlData3.getMatnr();
                String formattedDate = date.toString().replace("-", "");
                String id = formattedDate + warehouseCode + goods;
                entity.setId(id);
                entity.setType((String) listre.get("query04"));//需修改取在线报表
                String formattedCurrentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                entity.setDate(formattedCurrentTime);
                entity.setCarrierId((String) listre.get("query05"));//需修改取在线报表
                entity.setCarrierName((String) listre.get("query06"));//需修改取在线报表


                entity.setSupplierId((String) listre.get("query05"));//需修改取在线报表
                entity.setPartId(lwCusWlData3.getKdmat());
//                entity.setPartId((String) listre.get("query06"));
                entity.setPartName((String) listre.get("query02"));
                entity.setSupplierName((String) listre.get("query06"));
                // 获取库存数量对象
                Object stockNumObj = listre.get("stock_num");
                BigDecimal stockNum = (BigDecimal) stockNumObj;
                int stockNumInt = stockNum.intValue();
                entity.setTotalParts(stockNumInt);
                entity.setAvailableParts(stockNumInt);
                entity.setFrozenParts((String) listre.get("query08"));//需修改取在线报表
                entity.setUnit((String) listre.get("query09"));//需修改取在线报表

                //单独处理物料不一样的传递对应的仓库
                String materialName = (String) listre.get("query01");
                System.out.println("显示的物料" + materialName);
                if (materialName.startsWith("P91")) {
                    entity.setZoneId((String) listre.get("query13"));//需修改取在线报表
                    entity.setWarehouseId((String) listre.get("query14"));//需修改取在线报表
                    entity.setWarehouseName((String) listre.get("query15"));//需修改取在线报表
                } else if (materialName.startsWith("A91")) {
                    entity.setZoneId((String) listre.get("query13"));//需修改取在线报表
                    entity.setWarehouseId((String) listre.get("query14"));//需修改取在线报表
                    entity.setWarehouseName((String) listre.get("query15"));//需修改取在线报表
                } else if (materialName.startsWith("S91")) {
                    entity.setZoneId((String) listre.get("query13"));//需修改取在线报表
                    entity.setWarehouseId((String) listre.get("query14"));//需修改取在线报表
                    entity.setWarehouseName((String) listre.get("query15"));//需修改取在线报表
                } else if (materialName.startsWith("C91")) {
                    entity.setZoneId((String) listre.get("query13"));//需修改取在线报表
                    entity.setWarehouseId((String) listre.get("query14"));//需修改取在线报表
                    entity.setWarehouseName((String) listre.get("query15"));//需修改取在线报表
                }
                dataList.add(entity);
            }
            // 将List转换为JSON字符串
            Gson gson = new Gson();
            String requestBody = gson.toJson(dataList);
            System.out.println("库存数据响应结果" + requestBody);

            OutputStream outputStream = connection.getOutputStream();
            outputStream.write(requestBody.getBytes(StandardCharsets.UTF_8));
            outputStream.close();

            int responseCode = connection.getResponseCode();

            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            System.out.println("Response Code: " + responseCode);
            System.out.println("Response Body: " + response);

            connection.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public class TokenService {
        //        private static final String APP_ID = "guige";
//        private static final String SECRET = "900C5C8077BF4DADB5B9-2DB5778C041F";
        public String generateToken(String timestamp) {
            ReqParamsBO paramsBO = diItDsService.selectBydiDsType("scmapiinv");
            if (paramsBO == null) {
                throw new JeecgBootException("S002(010):请配置scmapiinv数据源");
            }
//            String content = APP_ID + SECRET + timestamp;
            String content = paramsBO.getUsername() + paramsBO.getPassword() + timestamp;
            try {
                MessageDigest md = MessageDigest.getInstance("MD5");
                md.update(content.getBytes());
                byte[] digest = md.digest();
                BigInteger no = new BigInteger(1, digest);
                String token = no.toString(16);
                while (token.length() < 32) {
                    token = "0" + token; // 使用 32 位十六进制表示
                }
                return token.toUpperCase();
            } catch (NoSuchAlgorithmException e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    private String getsapzhangqi(String ruleno) {
        String userName = "";
        String budat = "";
        try {
            LoginUser loginUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            if (loginUser != null) {
                userName = loginUser.getUsername();
                budat = sysDictService.queryDictTextByKey("sapzhangqi", userName);
            }
        } catch (Exception e) {

        }

        if (StringUtil.isEmpty(budat)) {
            budat = sysDictService.queryDictTextByKey("sapzhangqi", ruleno);
        }
        if (StringUtil.isEmpty(budat)) {
            budat = sysDictService.queryDictTextByKey("sapzhangqi", "default");
        }
        if (StringUtil.isEmpty(budat)) {
            budat = com.base.common.util.DateUtils.getDate("yyyyMMdd");
        }
        return budat;
    }


    public Result<?> postDataTosxSap(String linkno, String opType, String attr2, String userName, String stockNo) {
        BusiTaskLog busiTaskLog = new BusiTaskLog();
        busiTaskLog.setOperType(opType);
        busiTaskLog.setLinkNo(linkno);
        busiTaskLog.setAttr2(attr2);
        busiTaskLog.setOperUser(userName);
        busiTaskLog.setMacNo(stockNo);
        System.out.println("数据：busiTaskLog" + JSON.toJSONString(busiTaskLog));


        ReqParamsBO paramsBO = diItDsService.selectBydiDsType("SXSAP");
        if (paramsBO == null) {
            return Result.error("S002(011):请配置SXSAP数据源");
        }
        String rediskey = linkno + attr2 + opType;
        if (redisUtil.hasKey(rediskey)) {
            return Result.error("S002(012):请勿重复提交推送！%s" , rediskey);
        } else {
            redisUtil.set(rediskey, rediskey, 10);
        }

        JSONObject jsonroot = new JSONObject();//提交的根数据
        JSONObject jsoninTable = new JSONObject();//输入表
        JSONObject jsonoutTable = new JSONObject(); // 修改为jsonoutTable，以匹配目标格式

        HashMap<String, String> map = new HashMap<>();
        map.put("query1", linkno);
        map.put("query2", opType);
        map.put("query3", attr2);
        map.put("query4", stockNo);
        map.put("query5", userName);
        String zidcode = null;
        System.out.println("打印单号" + linkno);
        System.out.println("打印类型" + opType);
        System.out.println("attr2默认为空的话" + attr2);
        if (StringUtil.isNotEmpty(attr2)) {
            zidcode = "sxsapdata" + opType + attr2;
        } else if (StringUtil.isEmpty(opType)) {
            zidcode = "sxsapdata";
        } else {
            zidcode = "sxsapdata" + opType;
        }

        LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
        query.eq(SysDict::getDictCode, zidcode);
        SysDict sysDict = sysDictService.getOne(query, false);
        if (sysDict != null) {
            LambdaQueryWrapper<SysDictItem> query2 = new LambdaQueryWrapper<>();
            query2.eq(SysDictItem::getDictId, sysDict.getId());
            List<SysDictItem> list = sysDictItemService.list(query2);

            String rfcName = "";
            String itOutName = "";
            String itOutElent = "";
            String uuid = UUID.randomUUID().toString();
            for (SysDictItem dictItem : list) {
                String keyValue = dictItem.getItemValue();
                String keyText = dictItem.getItemText();
                String keyTitle = dictItem.getDescription();

                if (keyValue.contains("ITIN")) {
                    // TODO: 2023/12/24 形成数据
                    String itInName = keyText;
                    String ruleNo = keyTitle;
                    JSONArray objects = getrfcIntable(map, itInName, ruleNo);
                    JSONArray objects1 = new JSONArray();
                    for (Object object : objects) {
                        JSONObject object2 = (JSONObject) object;
                        object2.put("MSGID", uuid.toUpperCase());
                        if ("TB_GMPLAT".equals(itInName)) {
                            String ip = userName.substring(0, 4);
                            object2.put("PRINTER", ip);
                        }
                        if ("I".equals(userName) || "U".equals(userName)) {
                            object2.put("CHGID", userName);
                        }
                        objects1.add(object2);
                    }
                    jsoninTable.put(itInName, objects1);
                }
                if (keyValue.contains("ITOUT")) {
                    itOutName = keyText;
                    itOutElent = keyTitle;
                    jsonoutTable.put(itOutName, itOutElent.split(",")); // 将itOutElent分割为数组
                }
                if (keyValue.contains("rfcName")) {
                    rfcName = keyText;
                }
            }
            System.out.println("数据：jsoninTable" + JSON.toJSONString(jsoninTable));

            jsonroot.put("rfcInTable", jsoninTable);
            jsonroot.put("rfcName", rfcName);//
            jsonroot.put("rfcOutTable", jsonoutTable); // 修改为jsonoutTable
            String url = paramsBO.getUrl();

            busiTaskLog.setAttr3(url);
            busiTaskLog.setAttr4(jsonroot.toJSONString());
            System.out.println("数据：jsonroot" + jsonroot.toJSONString());
            String post = HttpUtil.post(url, jsonroot.toJSONString());
            busiTaskLog.setAttr5(post);
            LambdaQueryWrapper<BusiTaskLog> busiTaskLogLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiTaskLogLambdaQueryWrapper.eq(BusiTaskLog::getLinkNo, linkno);
            busiTaskLogLambdaQueryWrapper.eq(BusiTaskLog::getOperType, opType);
            BusiTaskLog busiTaskLog1 = busiTaskLogService.getOne(busiTaskLogLambdaQueryWrapper, false);
            System.out.println("数据：busiTaskLog2" + JSON.toJSONString(busiTaskLog));

            if (Objects.nonNull(busiTaskLog1)) {
                busiTaskLog.setId(busiTaskLog1.getId());
                System.out.println("数据：busiTaskLog3" + JSON.toJSONString(busiTaskLog));
                busiTaskLogService.updateById(busiTaskLog);
            } else {
                System.out.println("数据：busiTaskLog4" + JSON.toJSONString(busiTaskLog));
                busiTaskLogService.save(busiTaskLog);
            }
            log.error(post);
            // TODO  SAP返回错误把错误抛出来
            return Result.OK(post);
        } else {
            return Result.error("S002(013):失败");
        }
    }


    public Result<?> postfaliaoSxSap(String linkno,
                                     String opType,
                                     String attr2,
                                     String userName,
                                     String stockNo,
                                     List<BusiTaskIm> busiTaskIm) {
        BusiTaskLog busiTaskLog = new BusiTaskLog();
        busiTaskLog.setOperType(opType);
        busiTaskLog.setLinkNo(busiTaskIm.get(0).getLinkNo());
        busiTaskLog.setAttr2("CY_JIAN_PEI_SHU_JU");
        busiTaskLog.setOperUser(userName);
        busiTaskLog.setMacNo(busiTaskIm.get(0).getImBatchNo());
        System.out.println("数据：busiTaskLog" + JSON.toJSONString(busiTaskLog));
        System.out.println("数据：busiTaskIm" + JSON.toJSONString(busiTaskIm));
        ReqParamsBO paramsBO = diItDsService.selectBydiDsType("SXSAP");
        if (paramsBO == null) {
            return Result.error("S002(014):请配置SXSAP数据源");
        }

        String zidcode = null;
        System.out.println("打印单号" + linkno);
        System.out.println("打印类型" + opType);
        System.out.println("attr2默认为空的话" + attr2);
        if (StringUtil.isNotEmpty(attr2)) {
            zidcode = "sxsapdata" + opType + attr2;
        } else if (StringUtil.isEmpty(opType)) {
            zidcode = "sxsapdata";
        } else {
            zidcode = "sxsapdata" + opType;
        }
        LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
        query.eq(SysDict::getDictCode, zidcode);
        SysDict sysDict = sysDictService.getOne(query, false);
        if (sysDict != null) {
            LambdaQueryWrapper<SysDictItem> query2 = new LambdaQueryWrapper<>();
            query2.eq(SysDictItem::getDictId, sysDict.getId());
            List<SysDictItem> list = sysDictItemService.list(query2);
            String rfcName = "";
            String itOutName = "";
            String itOutElent = "";

            JSONObject jsonroot = new JSONObject();//提交的根数据
            JSONObject jsoninTable = new JSONObject();//输入表
            JSONObject jsonoutTable = new JSONObject(); // 修改为jsonoutTable，以匹配目标格式


            for (SysDictItem dictItem : list) {
                String keyValue = dictItem.getItemValue();
                String keyText = dictItem.getItemText();
                String keyTitle = dictItem.getDescription();

                if (keyValue.contains("ITIN")) {
                    String itInName = keyText;
                    String ruleNo = keyTitle;
                    JSONArray jsonArray = new JSONArray(); // 输入表
                    int inhy = 0;
                    for (BusiTaskIm taskIm : busiTaskIm) {
                        inhy++;
                        String uuid = UUID.randomUUID().toString();
                        JSONObject object2 = new JSONObject();
                        object2.put("INTFID", "WMS_0008");
                        object2.put("VBELN", taskIm.getLinkNo());
                        object2.put("POSNR", taskIm.getLinkLineItemNo());
                        object2.put("PIKMG", taskIm.getTaskNum());
                        object2.put("ZDEPT", "1");
                        object2.put("ITEM", inhy);
                        object2.put("MSGID", uuid.toUpperCase());
                        jsonArray.add(object2);
                    }
                    jsoninTable.put(itInName, jsonArray);
                }

                if (keyValue.contains("ITOUT")) {
                    itOutName = keyText;
                    itOutElent = keyTitle;
                    jsonoutTable.put(itOutName, itOutElent.split(",")); // 将itOutElent分割为数组
                }
                if (keyValue.contains("rfcName")) {
                    rfcName = keyText;
                }
            }
            jsonroot.put("rfcInTable", jsoninTable);
            jsonroot.put("rfcName", rfcName);//
            jsonroot.put("rfcOutTable", jsonoutTable); // 修改为jsonoutTable
            String url = paramsBO.getUrl();

            busiTaskLog.setAttr3(url);
            busiTaskLog.setAttr4(jsonroot.toJSONString());
            System.out.println("数据：jsonroot" + jsonroot.toJSONString());


            System.out.println("数据：jsonroot" + jsonroot.toJSONString());
            String post = HttpUtil.post(url, jsonroot.toJSONString());
            busiTaskLog.setAttr5(post);

            LambdaQueryWrapper<BusiTaskLog> busiTaskLogLambdaQueryWrapper = new LambdaQueryWrapper<>();
            busiTaskLogLambdaQueryWrapper.eq(BusiTaskLog::getLinkNo, busiTaskIm.get(0).getLinkNo());
            busiTaskLogLambdaQueryWrapper.eq(BusiTaskLog::getOperType, opType);
            busiTaskLogLambdaQueryWrapper.eq(BusiTaskLog::getAttr2, "CY_JIAN_PEI_SHU_JU");
            busiTaskLogLambdaQueryWrapper.eq(BusiTaskLog::getMacNo, busiTaskIm.get(0).getImBatchNo());
            BusiTaskLog busiTaskLog1 = busiTaskLogService.getOne(busiTaskLogLambdaQueryWrapper, false);
            System.out.println("数据：busiTaskLog2" + JSON.toJSONString(busiTaskLog));

            if (Objects.nonNull(busiTaskLog1)) {
                busiTaskLog.setId(busiTaskLog1.getId());
                System.out.println("数据：busiTaskLog3" + JSON.toJSONString(busiTaskLog));
                busiTaskLogService.updateById(busiTaskLog);
            } else {
                System.out.println("数据：busiTaskLog4" + JSON.toJSONString(busiTaskLog));
                busiTaskLogService.save(busiTaskLog);
            }
            return Result.OK(post);
        }else {
            return Result.error("S002(015):失败");
        }
    }


    public Result<?> postlingyongSxSap(String linkno,
                                       String opType,
                                       String attr2,
                                       String userName,
                                       String stockNo,
                                       List<BusiTaskIm> busiTaskIm) {
        System.out.println("数据：busiTaskIm" + JSON.toJSONString(busiTaskIm));
        ReqParamsBO paramsBO = diItDsService.selectBydiDsType("SXSAP");
        if (paramsBO == null) {
            return Result.error("S002(016):请配置SXSAP数据源");
        }

        String zidcode = null;
        System.out.println("打印单号" + linkno);
        System.out.println("打印类型" + opType);
        System.out.println("attr2默认为空的话" + attr2);
        if (StringUtil.isNotEmpty(attr2)) {
            zidcode = "sxsapdata" + opType + attr2;
        } else if (StringUtil.isEmpty(opType)) {
            zidcode = "sxsapdata";
        } else {
            zidcode = "sxsapdata" + opType;
        }
        LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
        query.eq(SysDict::getDictCode, zidcode);
        SysDict sysDict = sysDictService.getOne(query, false);
        if (sysDict != null) {
            LambdaQueryWrapper<SysDictItem> query2 = new LambdaQueryWrapper<>();
            query2.eq(SysDictItem::getDictId, sysDict.getId());
            List<SysDictItem> list = sysDictItemService.list(query2);
            String rfcName = "";
            String itOutName = "";
            String itOutElent = "";

            JSONObject jsonroot = new JSONObject();//提交的根数据
            JSONObject jsoninTable = new JSONObject();//输入表
            JSONObject jsonoutTable = new JSONObject(); // 修改为jsonoutTable，以匹配目标格式

            String uuid = UUID.randomUUID().toString(); // 生成 UUID
            for (SysDictItem dictItem : list) {
                String keyValue = dictItem.getItemValue();
                String keyText = dictItem.getItemText();
                String keyTitle = dictItem.getDescription();

                if (keyValue.contains("ITIN")) {
                    String itInName = keyText;
                    JSONArray jsonArray = new JSONArray();
                    int inhy = 0;
                    for (BusiTaskIm taskIm : busiTaskIm) {
                        inhy++;

                        JSONObject object2 = new JSONObject();
                        if ("TB_HEADER".equals(keyText)) { // 处理 TB_HEADER
                            String WhNo = "";
                            if ("PMZ".equals(taskIm.getWarehouseCode())) {
                                WhNo = "1";
                            } else if ("PMC".equals(taskIm.getWarehouseCode())) {
                                WhNo = "2";
                            } else if ("PMP".equals(taskIm.getWarehouseCode())) {
                                WhNo = "3";
                            }
                            object2.put("INTFID", "WMS_0005");
                            object2.put("HEADERTXT", taskIm.getLinkNo());
                            taskIm.setWarehouseCode(WhNo);
                            object2.put("ZDEPT", taskIm.getWarehouseCode());
                            object2.put("MSGID", uuid.toUpperCase());
                            object2.put("ZLYLNR", taskIm.getLinkNo());
                            jsonArray.add(object2); // 添加到 JSONArray
                        } else if ("TB_ITEM".equals(keyText)) { // 处理 TB_ITEM
                            object2.put("INTFID", "WMS_0005");
                            object2.put("MATNR", taskIm.getMaterialCode());
                            object2.put("STGE_LOC", taskIm.getImGoodsType());
                            object2.put("MOVE_STLOG", taskIm.getUseType());
                            object2.put("MENGE", taskIm.getTaskNum());
                            object2.put("ITEM", inhy);
                            object2.put("MSGID", uuid.toUpperCase());
                            object2.put("FEFLAG", "");
                            object2.put("RTFLAG", taskIm.getAttr3());
                            jsonArray.add(object2); // 添加到 JSONArray
                        }
                    }
                    jsoninTable.put(itInName, jsonArray);
                }

                if (keyValue.contains("ITOUT")) {
                    itOutName = keyText;
                    itOutElent = keyTitle;
                    jsonoutTable.put(itOutName, itOutElent.split(",")); // 将itOutElent分割为数组
                }
                if (keyValue.contains("rfcName")) {
                    rfcName = keyText;
                }
            }
            jsonroot.put("rfcInTable", jsoninTable);
            jsonroot.put("rfcName", rfcName);//
            jsonroot.put("rfcOutTable", jsonoutTable); // 修改为jsonoutTable
            String url = paramsBO.getUrl();
            System.out.println("数据：jsonroot" + jsonroot.toJSONString());
            String post = HttpUtil.post(url, jsonroot.toJSONString());
            return Result.OK(post);
        }else {
            return Result.error("S002(017):失败");
        }
    }


    private JSONArray getrfcIntable(HashMap<String, String> map, String tableName, String ruleNo) {
        JSONArray jsonArray = new JSONArray();//输入表
        LambdaQueryWrapper<DiItMethod> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(DiItMethod::getDiItRuleNo, ruleNo);
        List<DiItMethod> listDiItMethod = diItMethodService.list(queryWrapper);
        for (DiItMethod t : listDiItMethod) {
            String code = t.getDiDatasource();//如果是在线开发的数据源则用此种方法
            try {
                if (StringUtil.isNotEmpty(code)) {
                    Map maps = new HashMap();
                    //map替换sql中数据
                    if (map != null) {
                        for (String key : map.keySet()) {
                            maps.put(key, map.get(key));
                        }
                        maps.put("getAll", null);
                        maps.put("pageNo", 1);
                        maps.put("pageSize", 9999);
                        maps.put("_t", "");
                    } else {
                        maps.put("getAll", "true");
                    }
                    Object result = this.cgreportAPIService.getDataById(code, maps).get("records");
                    List<Map<String, Object>> listres = (List<Map<String, Object>>) result;
                    for (Map<String, Object> stringObjectMap : listres) {
                        JSONObject jsonObject = new JSONObject();
                        stringObjectMap.forEach((key, value) -> {
                            if (!key.equals("__row_number__") && !key.equals("query1") && !key.equals("query2") && !key.equals("query3") && !key.equals("query4") && !key.equals("query5")) {
                                jsonObject.put(key.toUpperCase(), value);
                            } else if (key.equals("__row_number__")) {
                                if (!tableName.equals("TB_HEADER")) {
                                    jsonObject.put("ITEM", value);
                                }
                            }
                        });
                        jsonArray.add(jsonObject);
                    }
                }
            } catch (Exception e) {
            }
        }
        return jsonArray;
    }


    public Result<?> postDataTosxSapFAshouhuo(String linkno, String opType, String attr2, String userName, String stockNo, List<BusiImBox> busiimbox) {
        System.out.println("数据：busiTaskIm" + JSON.toJSONString(busiimbox));
        ReqParamsBO paramsBO = diItDsService.selectBydiDsType("SXSAP");
        if (paramsBO == null) {
            return Result.error("S002(018):请配置SXSAP数据源");
        }

        String zidcode = null;
        System.out.println("打印单号" + linkno);
        System.out.println("打印类型" + opType);
        System.out.println("attr2默认为空的话" + attr2);
        if (StringUtil.isNotEmpty(attr2)) {
            zidcode = "sxsapdata" + opType + attr2;
        } else if (StringUtil.isEmpty(opType)) {
            zidcode = "sxsapdata";
        } else {
            zidcode = "sxsapdata" + opType;
        }
        LambdaQueryWrapper<SysDict> query = new LambdaQueryWrapper<>();
        query.eq(SysDict::getDictCode, zidcode);
        SysDict sysDict = sysDictService.getOne(query, false);
        if (sysDict != null) {
            LambdaQueryWrapper<SysDictItem> query2 = new LambdaQueryWrapper<>();
            query2.eq(SysDictItem::getDictId, sysDict.getId());
            List<SysDictItem> list = sysDictItemService.list(query2);
            String rfcName = "";
            String itOutName = "";
            String itOutElent = "";

            JSONObject jsonroot = new JSONObject();//提交的根数据
            JSONObject jsoninTable = new JSONObject();//输入表
            JSONObject jsonoutTable = new JSONObject(); // 修改为jsonoutTable，以匹配目标格式

            String uuid = UUID.randomUUID().toString(); // 生成 UUID
            for (SysDictItem dictItem : list) {
                String keyValue = dictItem.getItemValue();
                String keyText = dictItem.getItemText();
                String keyTitle = dictItem.getDescription();
                if (keyValue.contains("ITIN")) {
                    String itInName = keyText;
                    JSONArray jsonArray = new JSONArray();
                    JSONObject object22 = new JSONObject();
                    int inhy = 0;
                    BusiImBox busiImBox = busiimbox.get(0);
                    if ("TB_HEADER".equals(keyText)) {
                        String WhNo = "";
                        if ("PMZ".equals(busiImBox.getWarehouseCode())) {
                            WhNo = "1";
                        } else if ("PMC".equals(busiImBox.getWarehouseCode())) {
                            WhNo = "2";
                        } else if ("PMP".equals(busiImBox.getWarehouseCode())) {
                            WhNo = "3";
                        }
                        object22.put("INTFID", "WMS_0005");
                        object22.put("HEADERTXT", busiImBox.getLinkNo());
                        object22.put("ZDEPT", WhNo);
                        object22.put("MSGID", uuid.toUpperCase());
                        object22.put("ZLYLNR", busiImBox.getLinkNo());
                        jsonArray.add(object22); // 添加到 JSONArray
                    }
                    for (BusiImBox taskIm : busiimbox) {
                        inhy++;

                        JSONObject object2 = new JSONObject();
                        if ("TB_ITEM".equals(keyText)) { // 处理 TB_ITEM
                            String zckw = "";
                            if ("PMZ".equals(taskIm.getWarehouseCode()) && !taskIm.getAttr3().equals("L900")) {
                                zckw = "FA01";
                            } else if ("PMC".equals(taskIm.getWarehouseCode())) {
                                zckw = "DS01";
                            } else if ("PMP".equals(taskIm.getWarehouseCode())) {
                                zckw = "PW01";
                            } else if ("PMZ".equals(taskIm.getWarehouseCode()) && taskIm.getAttr3().equals("L900")) {
                                zckw = "G900";
                            }
                            object2.put("INTFID", "WMS_0005");
                            object2.put("MATNR", taskIm.getMaterialCode());
                            object2.put("STGE_LOC", zckw);
                            object2.put("MOVE_STLOG", taskIm.getAttr3());
                            object2.put("MENGE", taskIm.getBoxNum());
                            object2.put("ITEM", inhy);
                            object2.put("MSGID", uuid.toUpperCase());
                            object2.put("FEFLAG", "");
                            object2.put("RTFLAG", "");
                            jsonArray.add(object2); // 添加到 JSONArray
                        }
                    }
                    jsoninTable.put(itInName, jsonArray);
                }

                if (keyValue.contains("ITOUT")) {
                    itOutName = keyText;
                    itOutElent = keyTitle;
                    jsonoutTable.put(itOutName, itOutElent.split(",")); // 将itOutElent分割为数组
                }
                if (keyValue.contains("rfcName")) {
                    rfcName = keyText;
                }
            }
            jsonroot.put("rfcInTable", jsoninTable);
            jsonroot.put("rfcName", rfcName);//
            jsonroot.put("rfcOutTable", jsonoutTable); // 修改为jsonoutTable
            String url = paramsBO.getUrl();
            System.out.println("数据：jsonroot" + jsonroot.toJSONString());
            String post = HttpUtil.post(url, jsonroot.toJSONString());
            return Result.OK(post);
        }else {
            return Result.error("S002(019):失败");
        }
    }


}
