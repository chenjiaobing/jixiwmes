package com.base.modules.wms.sap;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysLogService;
import com.base.modules.wms.base.entity.*;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.async.WmsPdaAsyncUtil;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.vo.LogBaseEpcInfoVo;
import com.base.modules.wms.config.entity.ConfWhControl;
import com.base.modules.wms.util.*;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.system.vo.DictModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static cn.hutool.core.date.DateTime.now;
import static com.base.common.constant.CommonConstant.*;

@Validated
@RequestMapping("/busi/sapCallBack")
@Controller
@Slf4j
public class SapCallBackController {

    @Autowired
    private IBusiDayPlanService dayPlanService;
    @Autowired
    private IBusiPoHService poHService;
    @Autowired
    private IBusiPoIService poIService;
    @Autowired
    private IBaseBomService bomService;
    @Autowired
    private IBaseBomChildrenService bomChildrenService;
    @Autowired
    private IBusiGdScanLogService gdScanLogService;
    @Autowired
    private IBusiPlanService planService;
    @Autowired
    private IBusiPlanInfoService planInfoService;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private IBaseGoodsService goodsService;

    @Autowired
    private WmsBuisUtil wmsBuisUtil;

    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IBusiXxScanLogService busiXxScanLogService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private ISysLogService logService;
    @Autowired
    private IBusiMesJoinEpcService mesJoinEpcService;
    @Autowired
    private IBusiRfidIniService busiRfidIniService;
    @Autowired
    private IBaseGoodsTransportStorService transportStorService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private WmsPdaAsyncUtil wmsPdaAsyncUtil;


    /**
     * vin接口
     * @return
     */
    @RequestMapping("/notifyVIN")
    @ResponseBody
    @AutoLog(value = "vin接口")
    public JSONObject notifyVIN(@RequestBody JSONArray notify) {
        log.info("vin接口{}", notify.toJSONString());
        JSONObject json = new JSONObject();
        List<BusiPlanInfo> adds = new ArrayList<>();
        List<BusiPlanInfo> checks = new ArrayList<>();
        List<BusiMesJoinEpc> epcs = new ArrayList<>();
        JSONObject result = new JSONObject();

        List<BusiMesJoinEpc> upJoinEpcs = new ArrayList<>();
        for(int i = 0; i < notify.size(); i++) {
            JSONObject jsonObject = notify.getJSONObject(i);
            String docnr = jsonObject.get("DOCNR") != null ? jsonObject.get("DOCNR").toString() : ""; // 外部UUID
            String dtype = jsonObject.get("DTYPE") != null ? jsonObject.get("DTYPE").toString() : ""; // 车间
            String aufnr = jsonObject.get("AUFNR") != null ? jsonObject.get("AUFNR").toString() : ""; // 订单号
            String seq = jsonObject.get("SEQ") != null ? jsonObject.get("SEQ").toString() : "0"; // 计划顺序号
            String matnr = jsonObject.get("MATNR") != null ? jsonObject.get("MATNR").toString() : ""; // 物料编码(整车物料号)
            String menge = jsonObject.get("MENGE") != null ? jsonObject.get("MENGE").toString() : "0"; // 数量（订单数量）
            String budat = jsonObject.get("BUDAT") != null ? jsonObject.get("BUDAT").toString() : ""; // 生产班次
            String sernr = jsonObject.get("SERNR") != null ? jsonObject.get("SERNR").toString() : ""; // 序列号（车架号）
            String zzpbatch = jsonObject.get("ZZPBATCH") != null ? jsonObject.get("ZZPBATCH").toString() : ""; // 批次号
            String hgzrq = jsonObject.get("HGZRQ") != null ? jsonObject.get("HGZRQ").toString() : ""; // 生产日期
            String ztsxq = jsonObject.get("ZTSXQ") != null ? jsonObject.get("ZTSXQ").toString() : ""; // 特殊需求
            String wtype = jsonObject.get("WTYPE") != null ? jsonObject.get("WTYPE").toString() : ""; // 操作

            BusiPlanInfo planInfo = new BusiPlanInfo();
            if (StringUtils.isBlank(docnr) || StringUtils.isBlank(wtype) || StringUtils.isBlank(sernr)) {
                continue;
            }
            planInfo.setPlanNo(aufnr);
            planInfo.setMaterialCode(matnr);
            // 车间
            planInfo.setMaterialName(dtype);
            try {
                planInfo.setPlanNum(new BigDecimal(menge));
                planInfo.setSeq(Integer.parseInt(seq));
            } catch (NumberFormatException ignored) {
            }
            planInfo.setIsXuni(0);
            planInfo.setIsWork(0);
            planInfo.setAttr1(budat);
            planInfo.setAttr2(hgzrq);
            planInfo.setAttr3(ztsxq);
            planInfo.setAttr4(wtype);
            planInfo.setAttr5(docnr);
            // 批次号
            planInfo.setStation(zzpbatch);
            planInfo.setUseNum(new BigDecimal("1"));
            planInfo.setLineItemNo("");
            planInfo.setVin(sernr);
            planInfo.setStatus(wtype);
            adds.add(planInfo);

            BusiMesJoinEpc epc = new BusiMesJoinEpc();
            epc.setAttr2(hgzrq);
            BaseBom bom = bomService.getBySeq(aufnr);
            if (bom != null) {
                String motherNo1 = bom.getMotherNo1();
                epc.setAttr1(motherNo1);
                epc.setAttr4(bom.getWholeZhName());
            }
            epc.setAttr5(BUSI_PLAN_STATUS_WSC);
            epc.setMesNo(aufnr);
            epc.setVin(sernr);
            epc.setSeq(Integer.parseInt(seq));
            if (CommonConstant.PLAN_VIN_TYPE_ADD.equals(wtype) || CommonConstant.PLAN_VIN_TYPE_CONFIRM.equals(wtype)) {
                if ("总装".equals(dtype)) {
                    BusiMesJoinEpc one = mesJoinEpcService.getByVin(epc.getVin());
                    if (one == null) {
                        epcs.add(epc);
                    }else{
                        try {
                            MyBeanUtils.copyBeanNotNull2Bean(epc,one);
                            upJoinEpcs.add(one);
                        } catch (Exception ignored) {
                        }
                    }
                }
            }else{
                checks.add(planInfo);
            }
        }
        try {
            planInfoService.saveBatch(adds);
            mesJoinEpcService.saveBatch(epcs);
            mesJoinEpcService.updateBatchById(upJoinEpcs);
            result.put("KEYDATA","");
            result.put("TYPE","S");
            result.put("MESSAGE","数据保存成功");
        } catch (Exception e) {
            logService.saveSFZData(new JSONArray(),"vin接口",e.getMessage(),0);
            result.put("KEYDATA","");
            result.put("TYPE","E");
            result.put("MESSAGE","保存失败");
        }
        try {
            planService.planCheck(checks);
        } catch (Exception e) {
            logService.saveSFZData(new JSONArray(),"vin接口1",e.getMessage(),0);
        }

        json.put("CONTROL", result);
        return json;
    }

    /**
     * po订单 日配送计划和入库预约
     * @param result
     * @return
     */
    @RequestMapping("/notifyPo")
    @ResponseBody
    @AutoLog(value = "po订单 日配送计划和入库预约")
    public JSONObject notifyPO(@RequestBody JSONObject result) {
        log.info("sapPo订单日配送回调通知:{}", result.toJSONString());
        JSONObject json = new JSONObject();

        JSONArray array = new JSONArray();
        try {
            ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(BUSI_DEFAULT_WHNO_100);
            array = result.getJSONArray("DATA");

            String MaterialTypes = sysDictService.queryDictTextByKey(CommonConstant.DICT_CODE_PC_FALIAO_GOODS_TYPE,CommonConstant.DICT_PC_TEXT_DEFAULT);
            String MaterialTypesFz = sysDictService.queryDictTextByKey(CommonConstant.DICT_CODE_PC_FALIAO_GOODS_TYPE, DICT_PC_TEXT_FZ);

            if (StringUtils.isBlank(MaterialTypes)){
                MaterialTypes = "";
            }
            if (StringUtils.isBlank(MaterialTypesFz)){
                MaterialTypesFz = "";
            }

            LambdaQueryWrapper<BaseGoods> qwGoods = new LambdaQueryWrapper<>();
            qwGoods.isNotNull(BaseGoods::getMaterialCode);
            qwGoods.isNotNull(BaseGoods::getMaterialType);
            List<BaseGoods> goodsList = goodsService.list();

            Map<String, List<BaseGoods>> goodsNoMap = goodsList.stream().collect(Collectors.groupingBy(BaseGoods::getMaterialCode, Collectors.toList()));

            List<BusiDayPlan> dayPlans = new ArrayList<>();
            List<BusiPoH> poHS = new ArrayList<>();
            List<BusiPoI> poIS = new ArrayList<>();
            for (int i = 0; i < array.size(); i++){
                JSONObject jsonObject = array.getJSONObject(i);
                String entlu = jsonObject.getString("ENTLU"); // 期间标识
                String ebeln = jsonObject.getString("EBELN"); //采购计划号
                String ebelp = jsonObject.getString("EBELP"); //采购计划项目编号
                String werks = jsonObject.getString("WERKS"); //工厂
                String lgort = jsonObject.getString("LGORT"); //库存地点
                String lifnr = jsonObject.getString("LIFNR"); //供应商
                String name1 = jsonObject.getString("NAME1"); //供应商描述
                String ekorg = jsonObject.getString("EKORG"); //采购组织
                String ekgrp = jsonObject.getString("EKGRP"); //采购组
                String dispo = jsonObject.getString("DISPO"); //MRP 控制者
                String matnr = jsonObject.getString("MATNR"); //物料件号
                String txz01 = jsonObject.getString("TXZ01"); //短文本
                String menge = jsonObject.getString("MENGE"); //采购计划数量
                String meins = jsonObject.getString("MEINS"); //采购计划计量单位
                String eindt = jsonObject.getString("EINDT"); //交货日期
                String lifn2 = jsonObject.getString("LIFN2"); //货运代理
                String aedat = jsonObject.getString("AEDAT"); //创建日期
                String bsart = jsonObject.getString("BSART"); //订单类型
                String ernam = jsonObject.getString("ERNAM"); //创建人
                String ddate = jsonObject.getString("DDATE"); //到货日期
                String dtime = jsonObject.getString("DTIME"); //到货时间
                String abtkz = jsonObject.getString("ABTKZ"); //到货地点
                String weekn = jsonObject.getString("WEEKN"); //计划周
                String spmon = jsonObject.getString("SPMON"); //计划月
                String sgtxt = jsonObject.getString("SGTXT"); //备注
                String zby1 = jsonObject.getString("ZBY1"); //预留字段1
                String zby2 = jsonObject.getString("ZBY2"); //预留字段2
                String zby3 = jsonObject.getString("ZBY3"); // 预留字段3
                String zby4 = jsonObject.getString("ZBY4"); //预留字段4
                String zby5 = jsonObject.getString("ZBY5"); //新车件
                String aufnr = jsonObject.getString("AUFNR"); //生产订单号
                String zby6 = "";
                String platFormCode = "";//平台编号，工位对应工段
                try{
                    zby6 = jsonObject.getString("ZBY3"); //工位 SAP传到这个字段  gongweigongduan  数据字段配置这个，数据值为工位，描述为工段
                    List<DictModel> dictItems = sysDictService.getDictItems(CommonConstant.DICT_CODE_GONGWEI);
                    for (DictModel dictItem : dictItems) {
                        String dictkey = dictItem.getValue();
                        String dicttext = dictItem.getText();
                        if(StringUtil.isNotEmpty(dictkey)&&StringUtil.isNotEmpty(zby6) &&dictkey.contains(zby6)){
                            platFormCode = dicttext;
                            break;
                        }
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }


                String loekz = null; //计划是否删除
                try {
                    loekz = jsonObject.getString("LOEKZ");
                } catch (Exception ignored) {
                }
                if (loekz == null) {
                    loekz = "";
                }

                if (!BUSI_HYPROXY_C016.equals(lifn2)){
                    continue;
                }

                String dhTime = "";
                Date arriDate = null;
                if (StringUtils.isNotBlank(ddate) && StringUtils.isNotBlank(dtime)){
                    dhTime =  ddate+" "+dtime ;
                    arriDate = DateUtils.str2Date(dhTime, new SimpleDateFormat("yyyyMMdd HHmmss"));
                }

                if (BUSI_SAP_PLANTYPE_D.equalsIgnoreCase(entlu)){
                    if ("X".equalsIgnoreCase(loekz)){
                        LambdaQueryWrapper<BusiDayPlan> qwDay = new LambdaQueryWrapper<>();
                        qwDay.eq(BusiDayPlan::getPlanId,ebeln);
                        qwDay.eq(BusiDayPlan::getXuHao,ebelp);
                        qwDay.eq(BusiDayPlan::getPartCode,matnr);
                        List<BusiDayPlan> list = dayPlanService.list(qwDay);
                        for (BusiDayPlan busiDayPlan : list) {
                            busiDayPlan.setVimPostt(loekz);
                            if (!BUSI_DEFAULT_STATUS_1.equals(busiDayPlan.getIsGenerate())){
                                busiDayPlan.setIsInvalid(BUSI_DEFAULT_STATUS_1);
                                busiDayPlan.setStatus(TASK_DAYPLAN_STATUS_YQX);
                            }
                        }
                        dayPlanService.updateBatchById(list);
                    }else{
                        // 日计划
                        BusiDayPlan dayPlan = new BusiDayPlan();
                        dayPlan.setWhCusCode(BUSI_DEFAULT_WHNO_100);
                        dayPlan.setWarehouseCode(BUSI_DEFAULT_WHNO_100);
                        dayPlan.setFacName(werks);
                        dayPlan.setPlanId(ebeln);
                        dayPlan.setSupCusCode(lifnr);
                        dayPlan.setXkGoodsNo(zby2);
                        dayPlan.setNum(new BigDecimal(menge).intValue());
                        dayPlan.setSupCusName(name1);
                        dayPlan.setPartName(txz01);
                        dayPlan.setPartCode(matnr);

                        dayPlan.setNeedTime(arriDate);
                        dayPlan.setHyProxy(lifn2);
                        dayPlan.setHyProxyName(zby1);

                        dayPlan.setArriTime(eindt);
                        dayPlan.setDatee(DateUtils.str2Date(aedat,new SimpleDateFormat("yyyyMMdd")));
                        dayPlan.setPlanMen(ernam);

                        dayPlan.setDhTime(dtime);


                        dayPlan.setFacAddr(abtkz);
                        dayPlan.setArriDate(arriDate);
                        dayPlan.setTqzbDate("24");
                        Date faliaoDate = DateUtil.addHours(arriDate, new BigDecimal(dayPlan.getTqzbDate()).negate().intValue());
                        dayPlan.setFaliaoDate(faliaoDate);
                        dayPlan.setNoo("");
                        dayPlan.setProDate(DateUtils.str2Date(eindt,new SimpleDateFormat("yyyyMMdd")));
                        dayPlan.setOtherId(zby5);
                        dayPlan.setIsShenhe("");
                        dayPlan.setPlanType("1");
                        dayPlan.setIsPrint("");
                        dayPlan.setIsRefuse("0");
                        dayPlan.setXuHao(ebelp);
                        dayPlan.setVimPostt(loekz);
                        dayPlan.setBarCode("");
                        dayPlan.setMeaUnit(meins);

                        dayPlan.setStaCode(zby3);

                        dayPlan.setPallStadNum("");
                        dayPlan.setBoxs("");
                        dayPlan.setStartBoxs("");
                        dayPlan.setEndBoxs("");
                        dayPlan.setUnpackNum("");
                        dayPlan.setDeliLine("");
                        dayPlan.setPallModel("");
                        dayPlan.setPlanXu("");




                        dayPlan.setBranLocaCode("");
                        dayPlan.setRemark(sgtxt);
                        dayPlan.setIsEndPlan(BUSI_DEFAULT_STATUS_0);
                        dayPlan.setIsInvalid(BUSI_DEFAULT_STATUS_0);
                        dayPlan.setPrintTime(null);
                        dayPlan.setImAddr(lgort);
                        dayPlan.setRdcPostt(aufnr);


                        dayPlan.setProLineSect("");
                        dayPlan.setPlatFormCode(platFormCode);
                        dayPlan.setAbnorNum("");
                        dayPlan.setTenantId("");
                        dayPlan.setIsDel(0);
                        List<BaseGoods> baseGoods = goodsNoMap.get(matnr);
                        String type = null;
                        String goodsProperty = null;
                        if (baseGoods != null && baseGoods.size() > 0) {
                            BaseGoods goods = baseGoods.get(0);
                            type = goods.getMaterialType();
                            String goodsGroup = goods.getGoodsGroup();
                            dayPlan.setImMaterialType(goodsGroup);
                            goodsProperty = goods.getGoodsProperty();
                        }
                        dayPlan.setRefuReas(type);
                        dayPlan.setExplainDes(goodsProperty);

                        if ((StringUtils.isNotBlank(type) && MaterialTypesFz.contains(type))) {
                            dayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                            dayPlan.setIsInvalid(BUSI_DEFAULT_STATUS_1);
                            dayPlan.setStatus(TASK_DAYPLAN_STATUS_YWC);
                        }else if (StringUtils.isNotBlank(type) && MaterialTypes.contains(type)) {
                            dayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                            dayPlan.setIsInvalid(BUSI_DEFAULT_STATUS_1);
                            dayPlan.setStatus(TASK_DAYPLAN_STATUS_WSC);
                        }else{
                            dayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                            dayPlan.setStatus(TASK_DAYPLAN_STATUS_WSC);
                        }

                        if(StringUtils.isNotBlank(zby4)){
                            dayPlan.setImMaterialType(zby4);
                            dayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                            dayPlan.setStatus(TASK_DAYPLAN_STATUS_WSC);
                        }

                        if("新车".equals(zby5)){
                            dayPlan.setImMaterialType("szj");
                            dayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                            dayPlan.setStatus(TASK_DAYPLAN_STATUS_WSC);
                        }

                        if ("1".equals(whControl.getIsActSps())){
                            if(GOODS_SPS_PROP.equalsIgnoreCase(goodsProperty)){
                                dayPlan.setPlanType(PLAN_TYPE_SPSCK);
                                dayPlan.setTypeoforder(PLAN_TYPE_SPSCK);

                                LambdaQueryWrapper<BaseGoodsTransportStor> qwTran = new LambdaQueryWrapper<>();
                                qwTran.eq(BaseGoodsTransportStor::getMaterialCode,matnr);
                                qwTran.eq(BaseGoodsTransportStor::getStorTypeNo,BASE_STORETYPE_SPSFJQ);
                                int count = transportStorService.count(qwTran);
                                dayPlan.setOrderStatus(TASK_DAYPLAN_STATUS_WWC);
                                if (count > 1){
                                    // sps物料如果有两个供应商的话就用日计划生成sps补货任务
                                    dayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                                    dayPlan.setIsInvalid(BUSI_DEFAULT_STATUS_0);
                                    dayPlan.setStatus(TASK_DAYPLAN_STATUS_WWC);
                                }else{
                                    dayPlan.setIsGenerate(BUSI_DEFAULT_STATUS_0);
                                    dayPlan.setIsInvalid(BUSI_DEFAULT_STATUS_1);
                                    dayPlan.setStatus(TASK_DAYPLAN_STATUS_YWC);
                                }
                            }
                        }

                        dayPlan.setPriority(BUSI_DEFAULT_STATUS_0);
                        dayPlan.setBcNo("");
                        dayPlan.setClearNum(0);
                        dayPlan.setIsXuni("");

                        dayPlans.add(dayPlan);
                    }
                }else if (BUSI_SAP_PLANTYPE_W.equalsIgnoreCase(entlu) || BUSI_SAP_PLANTYPE_M.equalsIgnoreCase(entlu)){
                    // 采购订单
                    BusiPoH poH = new BusiPoH();
                    poH.setPoNo(ebeln);
                    poH.setSupplyNo(lifnr);
                    poH.setSupplyName(name1);
                    poH.setContacts(ernam);
                    poH.setPhoneNum("");
                    poH.setAddr(abtkz);
                    poH.setRemark(sgtxt);
                    poH.setPlanTime(arriDate);
                    poH.setPoFileId("");
                    poH.setPoOrg(ekorg);
                    poH.setPoGroup(ekgrp);
                    poH.setPoCgy("");
                    poH.setStatus(TASK_DAYPLAN_STATUS_WWC);
                    poH.setWarehouseCode(BUSI_DEFAULT_WHNO_100);
                    poH.setFactory(werks);

                    BusiPoI poI = new BusiPoI();
                    poI.setPoNo(ebeln);
                    poI.setPoItem(ebelp);
                    poI.setMaterialCode(matnr);
                    poI.setMaterialName(txz01);
                    poI.setPoNum(new BigDecimal(menge));
                    poI.setYqNum(new BigDecimal("0"));
                    poI.setUnit(meins);
                    poI.setBatchNo("");
                    poI.setIsReturn(BUSI_DEFAULT_STATUS_0);
                    poI.setStatus(TASK_DAYPLAN_STATUS_WWC);
                    poI.setRemark(sgtxt);
                    poI.setLinkNo("");
                    poI.setImMaterialType("lcj");
                    poHS.add(poH);
                    poIS.add(poI);
                }
            }

            dayPlanService.saveBatch(dayPlans);
            poHService.saveBatch(poHS);
            poIService.saveBatch(poIS);

        }catch (Exception e){

            logService.saveSFZData(array,"Po订单","数据保存错误"+e.getMessage(),0);
            e.printStackTrace();
            JSONObject CONTROL = new JSONObject();
            CONTROL.put("KEYDATA","");
            CONTROL.put("TYPE","E");
            CONTROL.put("MESSAGE","数据保存错误");
            json.put("CONTROL", CONTROL);
            return json;
        }
        logService.saveSFZData(array,"Po订单","数据保存成功",array.size());
        JSONObject CONTROL = new JSONObject();
        CONTROL.put("KEYDATA","");
        CONTROL.put("TYPE","S");
        CONTROL.put("MESSAGE","数据保存成功");
        json.put("CONTROL", CONTROL);
        return json;
    }

    /**
     * 异步通知 生产订单组件    BOM主表和上线计划
     * @param result
     * @return
     */
    @RequestMapping("/notifyProdBom")
    @ResponseBody
    @AutoLog(value = "生产订单组件    BOM主表和上线计划")
    public JSONObject notifyProdBom(@RequestBody JSONObject result) {
        log.info("sap生产订单组件回调通知:{}", result.toJSONString());
        JSONArray array = result.getJSONArray("DATA");
        long start = System.currentTimeMillis();
        TreeMap<String,JSONArray> map = new TreeMap<>();
        try {
            for (int i = 0; i < array.size(); i++) {
                JSONObject jsonObject = array.getJSONObject(i);
                String aufnr = jsonObject.getString("AUFNR"); //生产订单号
                String matnr = jsonObject.getString("MATNR"); //订单物料件号
                String key = aufnr+matnr;
                JSONArray jsonArray = map.get(key);
                if (jsonArray != null) {
                    jsonArray.add(jsonObject);
                }else{
                    JSONArray jsonArray1 = new JSONArray();
                    jsonArray1.add(jsonObject);
                    map.put(key,jsonArray1);
                }
            }


            String MaterialTypes = sysDictService.queryDictTextByKey(CommonConstant.DICT_CODE_PC_FALIAO_GOODS_TYPE,CommonConstant.DICT_PC_TEXT_DEFAULT);
            String MaterialTypesFz = sysDictService.queryDictTextByKey(CommonConstant.DICT_CODE_PC_FALIAO_GOODS_TYPE, DICT_PC_TEXT_FZ);

            if (StringUtils.isBlank(MaterialTypes)){
                MaterialTypes = "";
            }
            if (StringUtils.isBlank(MaterialTypesFz)){
                MaterialTypesFz = "";
            }

            LambdaQueryWrapper<BaseGoods> qwGoods = new LambdaQueryWrapper<>();
            qwGoods.isNotNull(BaseGoods::getMaterialCode);
            qwGoods.isNotNull(BaseGoods::getMaterialType);
            List<BaseGoods> goodsList = goodsService.list();

            Map<String, List<BaseGoods>> goodsNoMap = goodsList.stream().collect(Collectors.groupingBy(BaseGoods::getMaterialCode, Collectors.toList()));


            List<BaseBom> boms = new ArrayList<>();
            List<BusiPlan> plans = new ArrayList<>();
            List<BaseBomChildren> bomChildrens = new ArrayList<>();
            long end = System.currentTimeMillis();
            log.info("sap生产订单组件回调通知1:{}", end - start);
            for (Map.Entry<String, JSONArray> entry : map.entrySet()) {
                String carType = "";
                JSONArray array1 = entry.getValue();
                JSONObject jsonObject1 = array1.getJSONObject(0);
                String aufnr1 = jsonObject1.getString("AUFNR"); //生产订单号
                String matnr1 = jsonObject1.getString("MATNR"); //订单物料件号
                String maktx1 = jsonObject1.getString("MAKTX"); //订单物料描述
                String gamng1 = jsonObject1.getString("GAMNG"); //订单数量
                String idnrk1 = jsonObject1.getString("IDNRK"); //组件物料件号
                String maktx21 = jsonObject1.getString("MAKTX2");//组件物料描述
                String bdmng1 = jsonObject1.getString("BDMNG"); //组件数量
                String vspvb1 = jsonObject1.getString("VSPVB"); //工位
                String gstrp1 = jsonObject1.getString("GSTRP"); // 订单开始日期
                String bdter1 = jsonObject1.getString("BDTER"); //组件需求日期
                if (!matnr1.startsWith("RD")){
                    continue;
                }
                BaseBom one = wmsGoodsUtil.getBOM(aufnr1,"");
                if (one != null) {
                    continue;
                }
                // 作为上线排序计划插入上线排序表
                BusiPlan plan = new BusiPlan();
                plan.setMesNo(aufnr1);
                plan.setPlanNo(aufnr1);
                plan.setPlanId(aufnr1);
                plan.setSeq(aufnr1);
                plan.setPlanType("");
                plan.setPlanDire("");
                plan.setVsnCode(matnr1);
                plan.setFulfilProd(maktx1);
                plan.setPlanNum(new BigDecimal(gamng1));
                plan.setStatus("未上线");
                plan.setWarehouseCode(BUSI_DEFAULT_WHNO_100);
                plan.setActualNum(new BigDecimal("0"));
                plan.setIsXuni(0);
                plan.setWorkSeat("");
                plan.setBeforePlanDate("");
                plan.setIsReverse(0);
                plan.setCxxhNum(new BigDecimal("0"));
                plan.setSupplierCode("");
                plan.setSupplierName("");
                plan.setRemark("");
                plan.setMiddleId(gstrp1);
                plan.setNeedDate(bdter1);
                plans.add(plan);
                BaseBom bom = new BaseBom();
                bom.setSeq(aufnr1);
                bom.setVersion("1");
                bom.setMotherNo1(matnr1);
                bom.setWholeZhName(maktx1);
                bom.setUnit("个");
                bom.setAssemblyType("VSNbom");
                bom.setActStartDate(new Date());
                bom.setActEndDate(null);
                bom.setAufnr(aufnr1);
                bom.setAttr1(gamng1);
                boms.add(bom);
                for (int i = 0; i < array1.size(); i++) {
                    JSONObject jsonObject = array1.getJSONObject(i);
                    String aufnr = jsonObject.getString("AUFNR"); //生产订单号
                    String matnr = jsonObject.getString("MATNR"); //订单物料件号
                    String maktx = jsonObject.getString("MAKTX"); //订单物料描述
                    String gamng = jsonObject.getString("GAMNG"); //订单数量
                    String idnrk = jsonObject.getString("IDNRK"); //组件物料件号
                    String maktx2 = jsonObject.getString("MAKTX2");//组件物料描述
                    String bdmng = jsonObject.getString("BDMNG"); //组件数量
                    String vspvb = jsonObject.getString("VSPVB"); //工位

                    String regex=".*[a-zA-Z]+.*";
                    Matcher m = Pattern.compile(regex).matcher(idnrk);
                    if (!m.matches()){
                        idnrk = idnrk.substring(8);
                    }

                    BigDecimal num = new BigDecimal(bdmng).divide(new BigDecimal(gamng), 0, RoundingMode.DOWN);

                    BaseBomChildren children = new BaseBomChildren();
                    children.setSeq(aufnr1);
                    children.setMotherNo1(matnr);
                    children.setSonNo1(idnrk);
                    children.setGoodsZhName(maktx2);
                    children.setBomNum(num.intValue()+"");
                    children.setVersion("1");
                    children.setUnit("个");
                    children.setAttr1("0");

                    List<BaseGoods> goods = goodsNoMap.get(matnr);
                    if (goods != null && goods.size() > 0) {
                        BaseGoods baseGoods = goods.get(0);
                        String MaterialType = baseGoods.getMaterialType();
                        if (MaterialTypes.contains(MaterialType) || MaterialTypesFz.contains(MaterialType)){
                            children.setAttr1("1");
                        }
                    }

                    vspvb = StringUtil.replaceLR(vspvb);

                    children.setVspvb(vspvb);
                    children.setAufnr(aufnr1);
                    bomChildrens.add(children);
                }
            }
            long end1 = System.currentTimeMillis();
            log.info("sap生产订单组件回调通知2:{}", end1 - end);
            bomChildrenService.saveBatch(bomChildrens);
            long end2 = System.currentTimeMillis();
            log.info("sap生产订单组件回调通知3:{}", end2 - end1);
            bomService.saveBatch(boms);
            long end3 = System.currentTimeMillis();
            log.info("sap生产订单组件回调通知4:{}", end3 - end2);
            planService.saveBatch(plans);
            long end4 = System.currentTimeMillis();
            log.info("sap生产订单组件回调通知5:{}", end4 - end3);
            wmsPdaAsyncUtil.changeBaseGoodsCarType(bomChildrens);
            long end5 = System.currentTimeMillis();
            log.info("sap生产订单组件回调通知6:{}", end5 - end4);
        } catch (Exception e) {
            e.printStackTrace();

            logService.saveSFZData(new JSONArray(),"生产订单组件","数据保存失败"+e.getMessage(),array.size());
            JSONObject json = new JSONObject();
            JSONObject CONTROL = new JSONObject();
            CONTROL.put("KEYDATA","");
            CONTROL.put("TYPE","E");
            CONTROL.put("MESSAGE","数据保存失败");

            json.put("CONTROL", CONTROL);
            return json;
        }

        logService.saveSFZData(new JSONArray(),"生产订单组件","数据保存成功",array.size());
        JSONObject json = new JSONObject();
        JSONObject CONTROL = new JSONObject();
        CONTROL.put("KEYDATA","");
        CONTROL.put("TYPE","S");
        CONTROL.put("MESSAGE","数据保存成功");

        json.put("CONTROL", CONTROL);
        return json;
    }


    /**
     * 异步通知 mes过点信息
     * @param result
     * @return
     */
    @RequestMapping("/notifyMes")
    @ResponseBody
    @AutoLog(value = "mes过点信息")
    public JSONObject notifyMes(@RequestBody JSONObject result) {
        log.info("mes过点信息回调通知:{}", result.toJSONString());

        JSONArray array = result.getJSONArray("DATA");
        try {

            List<BusiGdScanLog> list = JSONObject.parseArray(array.toJSONString(),BusiGdScanLog.class);

            List<BusiGdScanLog> list1 = new ArrayList<>();
            for (BusiGdScanLog nextScanLog : list) {
                LambdaQueryWrapper<BusiGdScanLog> qwGd = new LambdaQueryWrapper<>();
                qwGd.eq(BusiGdScanLog::getDocnr,nextScanLog.getDocnr());
                BusiGdScanLog gdScanLog = gdScanLogService.getOne(qwGd, false);
                if (gdScanLog != null) {
                    continue;
                }

                if (BUSI_XIAXIAN_GONGWEI_D01.equals(nextScanLog.getDtype())) {
//                    bangding(nextScanLog);
                }
                list1.add(nextScanLog);
            }
            gdScanLogService.saveBatch(list1); // 保存过点信息
        } catch (Exception e) {
            logService.saveSFZData(array,"过点信息","数据保存失败"+e.getMessage(),array.size());
            log.info("mes过点信息回调 ==》》错误：{}",e.getMessage());
            e.printStackTrace();
            JSONObject json = new JSONObject();
            JSONObject CONTROL = new JSONObject();
            CONTROL.put("KEYDATA","");
            CONTROL.put("TYPE","E");
            CONTROL.put("MESSAGE","数据保存失败");
            json.put("CONTROL", CONTROL);
            return json;
        }
        logService.saveSFZData(array,"过点信息","数据保存成功",array.size());
        JSONObject json = new JSONObject();
        JSONObject CONTROL = new JSONObject();
        CONTROL.put("KEYDATA","");
        CONTROL.put("TYPE","S");
        CONTROL.put("MESSAGE","数据保存成功");
        json.put("CONTROL", CONTROL);
        return json;
    }

    /**
     * rb过点
     * @param req
     * @return
     */
    @AutoLog(value = "扫描通知-扫描通知")
    @ApiOperation(value="扫描通知-扫描通知", notes="扫描通知-扫描通知")
    @PostMapping(value = "/notifyRbGd")
    @ResponseBody
    public Result<?> scanNotify(@RequestBody LogBaseEpcInfoVo logBaseEpcInfoVo,
                                HttpServletRequest req){

        try {
            String rfid = logBaseEpcInfoVo.getEpc();
            String attr2 = logBaseEpcInfoVo.getReaderSerialNumber();  // 设备
            String attr3 = logBaseEpcInfoVo.getAntId();  // 天线
            String deviceNo = attr2+attr3;

            BusiMesJoinEpc printLog = mesJoinEpcService.getByEpc(rfid);

            if (printLog != null) {
                LambdaQueryWrapper<BusiXxScanLog> qwxx = new LambdaQueryWrapper<>();
                qwxx.eq(BusiXxScanLog::getVin,rfid);
                qwxx.eq(BusiXxScanLog::getBinNo,deviceNo);
                qwxx.eq(BusiXxScanLog::getStackNo,printLog.getVin());
                int count = busiXxScanLogService.count(qwxx);
                if (count == 0) {
                    BusiXxScanLog busiScanLog  = new BusiXxScanLog();
                    busiScanLog.setScanType(BUSI_SCAN_TYPE_RBGD);
                    busiScanLog.setAttr2(attr2);
                    busiScanLog.setAttr3(attr3);
                    busiScanLog.setVin(rfid);
                    busiScanLog.setBinNo(deviceNo);
                    busiScanLog.setCreateTime(now());

                    busiScanLog.setAttr1(BUSI_DEFAULT_STATUS_0);
                    busiScanLog.setAttr4(printLog.getMesNo());
                    busiScanLog.setAttr5("001");

                    busiScanLog.setStackNo(printLog.getVin());
                    BaseBin bin = binService.getByMacNo(deviceNo);
                    if (bin != null) {
                        String binNo = StringUtil.replaceLR(bin.getBinNo());
                        String str = StringUtils.isNotBlank(bin.getAttr1()) ? bin.getAttr1() : "001";
                        int seq = Integer.parseInt(str);
                        busiScanLog.setAttr5(str);

                        String oneBinNo = sysDictService.queryDictTextByKey(DICT_XIANBIAN_BIN,BUSI_XIANBIAN_FIRST_BIN);
                        if (StringUtils.isBlank(oneBinNo)){
                            oneBinNo = BUSI_XIANBIAN_BIN_ONE;
                        }
                        if (oneBinNo.equalsIgnoreCase(binNo)){
                            BusiPlan plan = planService.getByMesNo(printLog.getMesNo());
                            if (plan != null) {
                                BigDecimal actualNum = plan.getActualNum() != null ? plan.getActualNum() : BigDecimal.ZERO;
                                plan.setActualNum(actualNum.add(BigDecimal.ONE));
                                planService.updateById(plan);
                            }
                        }else{

                            String lsFlag = sysDictService.queryDictTextByKey(DICT_XIANBIAN_BIN,BUSI_LSBC_FLAG);
                            if (StringUtils.isBlank(lsFlag)){
                                lsFlag = BUSI_DEFAULT_LSBC_FLAG;
                            }

                            if (!lsFlag.equals(BUSI_DEFAULT_LSBC_FLAG)){
                                LambdaQueryWrapper<BusiXxScanLog> qwxx1 = new LambdaQueryWrapper<>();
                                qwxx1.eq(BusiXxScanLog::getVin,rfid);
                                qwxx1.eq(BusiXxScanLog::getStackNo,printLog.getVin());
                                qwxx1.isNotNull(BusiXxScanLog::getAttr5);
                                List<BusiXxScanLog> scanLogs = busiXxScanLogService.list(qwxx1);
                                Map<Integer, List<BusiXxScanLog>> listMap = scanLogs.stream().collect(Collectors.groupingBy(item -> Integer.parseInt(item.getAttr5()), Collectors.toList()));

                                LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
                                qwBin.eq(BaseBin::getGoodsStorTypeNo,BASE_STORETYPE_XIANBIAN);
                                List<BaseBin> bins = binService.list(qwBin);
                                Map<Integer, List<BaseBin>> binMap = bins.stream().collect(Collectors.groupingBy(item -> Integer.parseInt(item.getAttr1()), Collectors.toList()));

                                List<BusiXxScanLog> list = new ArrayList<>();

                                for (int i = 1; i < seq; i ++){
                                    if (!listMap.containsKey(i)){
                                        BaseBin bins1 = binMap.get(i).get(0);
                                        BusiXxScanLog bbusiScanLog  = new BusiXxScanLog();
                                        bbusiScanLog.setScanType(BUSI_SCAN_TYPE_RBGD);
                                        bbusiScanLog.setVin(rfid);
                                        bbusiScanLog.setAttr2(bins1.getAttr5().substring(0,bins1.getAttr5().length()-1));
                                        bbusiScanLog.setAttr3(bins1.getAttr5().substring(bins1.getAttr5().length()-1));
                                        bbusiScanLog.setBinNo(bins1.getAttr5());
                                        bbusiScanLog.setCreateTime(now());
                                        bbusiScanLog.setAttr1(BUSI_DEFAULT_STATUS_0);
                                        bbusiScanLog.setAttr4(printLog.getMesNo());
                                        bbusiScanLog.setStackNo(printLog.getVin());
                                        bbusiScanLog.setAttr5(StringUtils.isNotBlank(bins1.getAttr1()) ? bins1.getAttr1() : "001");
                                        bbusiScanLog.setRemark("漏扫补充");
                                        list.add(bbusiScanLog);
                                    }
                                }

                                busiXxScanLogService.saveBatch(list);

                            }
                        }
                    }
                    busiXxScanLogService.save(busiScanLog);
                }
            }
        } catch (Exception e) {
            log.info("RB过点信息：{}", logBaseEpcInfoVo);
            log.info("过点信息保存错误：{}", e.getMessage());
            Result.error(e.getMessage());
        }

        return Result.OK();
    }
    /**
     * rfid发卡
     * @param req
     * @return
     */
    @AutoLog(value = "rfid发卡-rfid发卡")
    @ApiOperation(value="rfid发卡-rfid发卡", notes="rfid发卡-rfid发卡")
    @GetMapping(value = "/getrfid")
    @ResponseBody
    public String scanNotify(@RequestParam("parain") String parain,
                                HttpServletRequest req){
        Page<BusiRfidIni> page = new Page<BusiRfidIni>(1, 1);
        LambdaQueryWrapper<BusiRfidIni> qwxx = new LambdaQueryWrapper<>();
        qwxx.eq(BusiRfidIni::getRfidQuery,parain);
        qwxx.and(q -> {
            q.isNull(BusiRfidIni::getRfidStatus).or()
                    .ne(BusiRfidIni::getRfidStatus,"已写入");
        });
        qwxx.orderByAsc(BusiRfidIni::getRfidSort);
        Page<BusiRfidIni> page1 = busiRfidIniService.page(page, qwxx);
        List<BusiRfidIni> records = page1.getRecords();
        if(!CollectionUtils.isEmpty(records)){
            BusiRfidIni one = records.get(0);
            one.setRfidStatus("已写入");
            busiRfidIniService.updateById(one);
            return one.getRfidEpc();
        }else{
            return "error";
        }
    }
}
