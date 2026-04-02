package com.base.modules.quartz.job;
import java.util.*;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysLogService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.util.PushSapRestUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

import static com.base.common.constant.CommonConstant.*;

/**
 * sap收发转接口定时器,提交数据到SAP
 */
@Slf4j
@Component
public class SapSFZDataJob implements Job {

    @Autowired
    private IBusiImService imService;
    @Autowired
    private IBusiImInfoService imInfoService;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IBusiOmService omService;
    @Autowired
    private IBusiOmInfoService omInfoService;
    @Autowired
    private IBusiTaskYikuService taskYikuService;
    @Autowired
    private IBusiTaskYikuHisService taskYikuHisService;
    @Autowired
    private ISysLogService logService;
    @Autowired
    private IBusiDayPlanService dayPlanService;

    private String parameter;

    public void setParameter(String parameter) {
        this.parameter = parameter;
    }

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        synchronized (SapSFZDataJob.class) {
            int pageSize = 100;
            if (StringUtil.isNotEmpty(parameter)){
                String[] s = parameter.split("_");
                if (s.length >= 2){
                    pageSize = Integer.parseInt(s[1]);
                }
                parameter = s[0];
            }

            if (StringUtil.isEmpty(parameter) || parameter.contains("1")){
                // 零部件入库 查询所有已完成入库 开始
                List<BusiImInfo> imInfos = imService.getImInfoList(pageSize,null,"1",null);
                List<BusiImInfo> imInfos1 = new ArrayList<>();
                JSONArray jsonArray = new JSONArray();
                if (imInfos == null) {
                    imInfos = new ArrayList<>();
                }
                for (BusiImInfo imInfo : imInfos) {
                    JSONObject object = new JSONObject();
                    object.put("DOCNR", imInfo.getId());
                    object.put("GCODE","01");
                    object.put("factory",BASE_DEFAULT_factory_1000);
                    String orderTypeText = "";
                    String key = "";
                    try {
                        String attr2 = imInfo.getAttr2();
                        key = imInfo.getAttr1()+imInfo.getImGoodsType();
                        if (StringUtils.isNotBlank(attr2)){
                            key = key + attr2;
                        }
                        orderTypeText = sysDictService.queryDictTextByKey("KCDD_LGORT", key);

                    }catch (Exception e){
                        e.printStackTrace();
                    }
                    if(StringUtil.isEmpty(orderTypeText)){
                        log.info(String.format("line ==>>%s  收发转接口零部件入库获取库存地点失败:" + key,"75"));
                        imInfo.setCreateTime(null);
                        imInfo.setAttr1(null);
                        imInfo.setAttr2(null);
                        imInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                        imInfo.setIsSync("3");
                        imInfoService.updateById(imInfo);
                        continue;
                    }
                    object.put("LGORT",orderTypeText);
                    object.put("MATNR",imInfo.getMaterialCode());
                    BigDecimal actNum = imInfo.getActNum() != null ? imInfo.getActNum() : BigDecimal.ZERO;
                    if (actNum.compareTo(BigDecimal.ZERO) == 0){
                        object.put("BDMNG",imInfo.getYsNum()); // 已收货数量
                    }else{
                        object.put("BDMNG",imInfo.getActNum());  // 审批通过时填写的实际收货数量
                    }
                    object.put("LIFNR",imInfo.getSupplierCode());
                    object.put("BUDAT",DateUtils.date2Str(imInfo.getCreateTime(),DateUtils.yyyyMMdd.get()));
                    jsonArray.add(object);
                    imInfos1.add(imInfo);
                }
                try {
                    int size = jsonArray.size();
                    if (size > 0) {
                        System.out.println(jsonArray);
                        String data = PushSapRestUtil.PushSapData(jsonArray);
                        log.info("收发转接口调用结果："+data);
                        JSONObject result = JSON.parseObject(data);
                        JSONObject control = result.getJSONObject("CONTROL");
                        if (control != null && "S".equalsIgnoreCase(control.getString("TYPE"))) {
                            for (BusiImInfo imInfo : imInfos1) {
                                imInfo.setCreateTime(null);
                                imInfo.setAttr1(null);
                                imInfo.setAttr2(null);
                                imInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                                imInfo.setIsSync("1");
                                imInfoService.updateById(imInfo);
                            }
                            log.info(String.format(" Base-Boot 收发转接口零部件入库同步数据成功 ====>> " + data));
                        }else if (control != null && "E".equalsIgnoreCase(control.getString("TYPE"))) {
                            for (BusiImInfo imInfo : imInfos1) {
                                imInfo.setCreateTime(null);
                                imInfo.setAttr1(null);
                                imInfo.setAttr2(null);
                                imInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                                imInfo.setIsSync("2");
                                imInfoService.updateById(imInfo);
                            }
                            log.info(String.format(" Base-Boot 收发转接口零部件入库同步数据失败 ====>> " + data));
                        }else{
                            log.info(String.format(" Base-Boot 收发转接口零部件入库同步数据失败 ====>> " + data));
                        }
                        logService.saveSFZData(jsonArray,"零部件入库",result.toJSONString(),size);
                    }else{
                        log.info(String.format(" Base-Boot 收发转接口零部件入库无可同步数据 !  时间:" + DateUtils.getTimestamp()));
                    }
                } catch (Exception e) {
                    logService.saveSFZData(jsonArray,"零部件入库",e.getMessage(),0);
                    log.info(String.format(" Base-Boot 收发转接口零部件入库同步数据失败 ! 错误：%s  时间:" + DateUtils.getTimestamp(),e.getMessage()));
                    e.printStackTrace();
                }
                // 零部件入库 查询所有已完成入库 结束
            }


            if (StringUtil.isEmpty(parameter) || parameter.contains("2")){
                // 零部件入库 查询所有已完成入库 开始
                // 退货 传的是负数
                JSONArray jsonArray = new JSONArray();
                List<BusiOmInfo> omInfos = omService.getOmInfoList(pageSize,"9,blpthck","1",null);
                List<BusiOmInfo> omInfos1 = new ArrayList<>();
                if (omInfos == null) {
                    omInfos = new ArrayList<>();
                }
                for (BusiOmInfo omInfo : omInfos) {
                    JSONObject object = new JSONObject();
                    object.put("DOCNR",omInfo.getId());
                    object.put("GCODE","01");
                    object.put("factory",BASE_DEFAULT_factory_1000);
                    String orderTypeText = "";
                    String key = "";
                    try{
                        key = omInfo.getAttr2()+omInfo.getAttr3();
                        if (StringUtils.isNotBlank(omInfo.getImGoodsType())){
                            key = key + omInfo.getImGoodsType();
                        }
                        orderTypeText = sysDictService.queryDictTextByKey("KCDD_LGORT", key);
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                    if(StringUtil.isEmpty(orderTypeText)){
                        log.info(String.format("line ==>>%s  收发转接口退货获取库存地点失败:"+key,"110"  ));
                        omInfo.setAttr2(null);
                        omInfo.setAttr3(null);
                        omInfo.setAttr4(null);
                        omInfo.setCreateTime(null);
                        omInfo.setIsSync("3");
                        omInfoService.updateById(omInfo);
                        continue;
                    }
                    object.put("LGORT",orderTypeText);
                    object.put("MATNR",omInfo.getMaterialCode());
                    object.put("BDMNG",omInfo.getPlanNum().subtract(omInfo.getClearNum() != null ? omInfo.getClearNum() : BigDecimal.ZERO).negate().intValue());
                    object.put("LIFNR",omInfo.getSupplierCode());
                    object.put("BUDAT",DateUtils.date2Str(omInfo.getCreateTime(),DateUtils.yyyyMMdd.get()));
                    jsonArray.add(object);
                    omInfos1.add(omInfo);
                }
                try {
                    int size = jsonArray.size();
                    if (size > 0) {
                        System.out.println(jsonArray);
                        String data = PushSapRestUtil.PushSapData(jsonArray);
                        log.info("收发转接口调用结果："+data);
                        JSONObject result = JSON.parseObject(data);
                        JSONObject control = result.getJSONObject("CONTROL");
                        if (control != null && "S".equalsIgnoreCase(control.getString("TYPE"))) {
                            for (BusiOmInfo omInfo : omInfos1) {
                                omInfo.setAttr2(null);
                                omInfo.setAttr3(null);
                                omInfo.setAttr4(null);
                                omInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                                omInfo.setIsSync(BUSI_DEFAULT_STATUS_1);
                                omInfoService.updateById(omInfo);
                            }
                            log.info(String.format(" Base-Boot 收发转接口退货同步数据成功 ====>> " + data));
                        }else if (control != null && "E".equalsIgnoreCase(control.getString("TYPE"))) {
                            for (BusiOmInfo omInfo : omInfos1) {
                                omInfo.setAttr2(null);
                                omInfo.setAttr3(null);
                                omInfo.setAttr4(null);
                                omInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                                omInfo.setIsSync(BUSI_DEFAULT_STATUS_2);
                                omInfoService.updateById(omInfo);
                            }
                            log.info(String.format(" Base-Boot 收发转接口退货同步数据失败 ====>> " + data));
                        }else{
                            log.info(String.format(" Base-Boot 收发转接口退货同步数据失败 ====>> " + data));
                        }
                        logService.saveSFZData(jsonArray,"退货",result.toJSONString(),size);
                    }else{
                        log.info(String.format(" Base-Boot 收发转接口退货无可同步数据 !  时间:" + DateUtils.getTimestamp()));
                    }
                } catch (Exception e) {
                    logService.saveSFZData(jsonArray,"退货",e.getMessage(),0);
                    log.info(String.format(" Base-Boot 收发转接口退货步数据失败 ! 错误：%s ",e.getMessage()));
                    e.printStackTrace();
                }
                // 零部件入库 查询所有已完成入库 结束
            }

            if (StringUtil.isEmpty(parameter) || parameter.contains("3")){
                JSONArray jsonArray1 = new JSONArray();
                // 天鹰转移  开始
                List<BusiImInfo> imInfos1 = new ArrayList<>();
                List<BusiImInfo> imInfos = imService.getImInfoList(pageSize,null,null,"1");
                if (imInfos == null) {
                    imInfos = new ArrayList<>();
                }
                for (BusiImInfo imInfo : imInfos) {
                    JSONObject object = new JSONObject();
                    object.put("DOCNR",imInfo.getId());
                    object.put("GCODE","02");
                    object.put("factory",BASE_DEFAULT_factory_1000);

                    String orderTypeText = "";
                    String key1 = "";
                    try {
                        key1 = BUSI_IM_ORDER_TYPE_DSFRK + imInfo.getImGoodsType();
                        orderTypeText = sysDictService.queryDictTextByKey("KCDD_LGORT",  key1);
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                    if(StringUtil.isEmpty(orderTypeText)){
                        log.info(String.format("  收发转接口天鹰转移获取源库存地点失败:" + key1));
                        imInfo.setAttr1(null);
                        imInfo.setAttr2(null);
                        imInfo.setCreateTime(null);
                        imInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                        imInfo.setIsSync("3");
                        imInfoService.updateById(imInfo);
                        continue;
                    }
                    object.put("LGORT",orderTypeText);
                    object.put("MATNR",imInfo.getMaterialCode());

                    BigDecimal actNum = imInfo.getActNum() != null ? imInfo.getActNum() : BigDecimal.ZERO;
                    if (actNum.compareTo(BigDecimal.ZERO) == 0){
                        object.put("BDMNG",imInfo.getYsNum()); // 已收货数量
                    }else{
                        object.put("BDMNG",imInfo.getActNum());  // 审批通过时填写的实际收货数量
                    }
                    String orderTypeText1 =  "";
                    String key = "";
                    try {
                        key = "rbwl" + imInfo.getImGoodsType();
                        orderTypeText1 = sysDictService.queryDictTextByKey("KCDD_LGORT", key);
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                    if(StringUtil.isEmpty(orderTypeText1)){
                        log.info(String.format("line ==>>%s  收发转接口天鹰转移获取目标库存地点失败:"+key,"297"  ));
                        imInfo.setAttr1(null);
                        imInfo.setAttr2(null);
                        imInfo.setCreateTime(null);
                        imInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                        imInfo.setIsSync("3");
                        imInfoService.updateById(imInfo);
                        continue;
                    }
                    object.put("UMLGO",orderTypeText1); // 目标位置
                    object.put("LIFNR",imInfo.getSupplierCode());
                    object.put("BUDAT",DateUtils.date2Str(imInfo.getCreateTime(),DateUtils.yyyyMMdd.get()));
                    jsonArray1.add(object);
                    imInfos1.add(imInfo);
                }
                int size1 = jsonArray1.size();
                int pageSize1 = pageSize - size1;
                // 物料库存转移  开始
                String omType = "1,2,3,4,5,8,lsdh,gfll,lfll,szck,yhjh";
                List<BusiOmInfo> omInfos1 = new ArrayList<>();
                List<BusiOmInfo> omInfos = new ArrayList<>();
                if (pageSize1 > 0) {
                    omInfos = omService.getOmInfoList(pageSize1,omType,"1",null);
                }
                if (omInfos == null) {
                    omInfos = new ArrayList<>();
                }
                for (BusiOmInfo omInfo : omInfos) {
                    JSONObject object = new JSONObject();
                    object.put("DOCNR",omInfo.getId());
                    object.put("GCODE","02");
                    object.put("factory",BASE_DEFAULT_factory_1000);

                    String orderTypeText = "";
                    String key = "";
                    try {
                        key = "rbwl";
                        if (StringUtils.isNotBlank(omInfo.getImGoodsType())){
                            key = key+omInfo.getImGoodsType();
                        }
                        orderTypeText = sysDictService.queryDictTextByKey("KCDD_LGORT", key);
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                    if(StringUtil.isEmpty(orderTypeText)){
                        log.info(String.format("  收发转接口库存转移获取源库存地点失败:" + key));
                        omInfo.setAttr2(null);
                        omInfo.setAttr3(null);
                        omInfo.setAttr4(null);
                        omInfo.setCreateTime(null);
                        omInfo.setIsSync("3");
                        omInfoService.updateById(omInfo);
                        continue;
                    }
                    object.put("LGORT",orderTypeText);
                    object.put("MATNR",omInfo.getMaterialCode());
                    object.put("BDMNG",omInfo.getPlanNum().subtract(omInfo.getClearNum() != null ? omInfo.getClearNum() : BigDecimal.ZERO).intValue());  // 出库数量
                    String orderTypeText1 =  "";
                    try {
                        orderTypeText1 = sysDictService.queryDictTextByKey("KCDD_LGORT", omInfo.getAttr2()+omInfo.getAttr3());
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                    if(StringUtil.isEmpty(orderTypeText1)){
                        log.info(String.format("line ==>>%s  收发转接口库存转移获取目标库存地点失败:"+omInfo.getAttr2()+omInfo.getAttr3(),"190"  ));
                        omInfo.setAttr2(null);
                        omInfo.setAttr3(null);
                        omInfo.setAttr4(null);
                        omInfo.setCreateTime(null);
                        omInfo.setIsSync("3");
                        omInfoService.updateById(omInfo);
                        continue;
                    }
                    object.put("UMLGO",orderTypeText1); // 目标位置
                    object.put("LIFNR",omInfo.getSupplierCode());
                    object.put("BUDAT",DateUtils.date2Str(omInfo.getCreateTime(),DateUtils.yyyyMMdd.get()));
                    jsonArray1.add(object);
                    omInfos1.add(omInfo);
                }
                try {
                    int size = jsonArray1.size();
                    if (size > 0) {
                        String data = PushSapRestUtil.PushSapData(jsonArray1);
                        log.info("收发转接口库存转移调用结果："+data);
                        JSONObject result = JSON.parseObject(data);
                        JSONObject control = result.getJSONObject("CONTROL");
                        if (control != null && ("s".equalsIgnoreCase(control.getString("TYPE")))) {
                            for (BusiOmInfo omInfo : omInfos1) {
                                omInfo.setAttr2(null);
                                omInfo.setAttr3(null);
                                omInfo.setAttr4(null);
                                omInfo.setCreateTime(null);
                                omInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                                omInfo.setIsSync(BUSI_DEFAULT_STATUS_1);
                                omInfoService.updateById(omInfo);
                            }
                            for (BusiImInfo info : imInfos1) {
                                info.setAttr1(null);
                                info.setAttr2(null);
                                info.setCreateTime(null);
                                info.setStatus(TASK_DAYPLAN_STATUS_YWC);
                                info.setIsSync(BUSI_DEFAULT_STATUS_1);
                                imInfoService.updateById(info);
                            }
                            log.info(String.format(" Base-Boot 收发转接口库存转移同步数据成功 !  时间:" + DateUtils.getTimestamp()));
                        }else if (control != null && "E".equalsIgnoreCase(control.getString("TYPE"))) {
                            for (BusiOmInfo omInfo : omInfos1) {
                                omInfo.setAttr2(null);
                                omInfo.setAttr3(null);
                                omInfo.setAttr4(null);
                                omInfo.setCreateTime(null);
                                omInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                                omInfo.setIsSync(BUSI_DEFAULT_STATUS_2);
                                omInfoService.updateById(omInfo);
                            }
                            for (BusiImInfo info : imInfos1) {
                                info.setAttr1(null);
                                info.setAttr2(null);
                                info.setCreateTime(null);
                                info.setStatus(TASK_DAYPLAN_STATUS_YWC);
                                info.setIsSync(BUSI_DEFAULT_STATUS_2);
                                imInfoService.updateById(info);
                            }
                            log.info(String.format(" Base-Boot 收发转接口库存转移同步数据失败 ====>> " + data));
                        }else{
                            log.info(String.format(" Base-Boot 收发转接口库存转移同步数据失败 ====>> " + data));
                        }
                        logService.saveSFZData(jsonArray1,"库存转移",result.toJSONString(),size);
                    }else{
                        log.info(String.format(" Base-Boot 收发转接口物料库存转移无可同步数据 !  时间:" + DateUtils.getTimestamp()));
                    }
                } catch (Exception e) {
                    logService.saveSFZData(jsonArray1,"库存转移",e.getMessage(),0);
                    log.info(String.format(" Base-Boot 收发转接口物料库存转移同步数据失败 !错误：%s  时间:" + DateUtils.getTimestamp(),e.getMessage()));
                    e.printStackTrace();
                }

            }
            if (StringUtil.isEmpty(parameter) || parameter.contains("4")){
                // 库存转移 线边退库  开始
                Page<BusiTaskYiku> page = new Page<>(1,pageSize);
                LambdaQueryWrapper<BusiTaskYiku> qwYk = new LambdaQueryWrapper<>();
                qwYk.eq(BusiTaskYiku::getTaskStatus,TASK_STATUS_YWC);
                qwYk.eq(BusiTaskYiku::getSourceType,BASE_DEFAULT_factory_1000);
                qwYk.eq(BusiTaskYiku::getTaskType, TASK_TYPE_STYIKU);
                qwYk.eq(BusiTaskYiku::getLinkType, "不良品退库");
                qwYk.eq(BusiTaskYiku::getIsSync,BUSI_DEFAULT_STATUS_0);
                List<BusiTaskYiku> yks = taskYikuService.page(page,qwYk).getRecords();
                List<BusiTaskYiku> yks1 = new ArrayList<>();
                JSONArray jsonArray6 = new JSONArray();
                for (BusiTaskYiku yk : yks) {
                    JSONObject object = new JSONObject();
                    object.put("DOCNR",yk.getId());
                    object.put("GCODE","02");
                    object.put("factory",BASE_DEFAULT_factory_1000);


                    String orderTypeText = "";
                    try {
                        orderTypeText = sysDictService.queryDictTextByKey("KCDD_LGORT", "zzcj");
                    }catch (Exception e){
                        e.printStackTrace();
                    }

                    if(StringUtil.isEmpty(orderTypeText)){
                        log.info("  收发转接口线边退库获取库存地点失败:" + "zzcj");
                        yk.setIsSync("3");
                        taskYikuService.updateById(yk);
                        continue;
                    }
                    object.put("LGORT",orderTypeText);
                    object.put("MATNR",yk.getMaterialCode());
                    object.put("BDMNG",yk.getTaskNum());  // 出库数量
                    String orderTypeText1 =  "";
                    String key =  "";
                    try {
                        key = yk.getLinkType()+yk.getUseType();
                        orderTypeText1 = sysDictService.queryDictTextByKey("KCDD_LGORT", key);
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                    if(StringUtil.isEmpty(orderTypeText1)){
                        log.info(String.format("  收发转接口线边退库获取库存地点失败:" + key));
                        yk.setIsSync("3");
                        taskYikuService.updateById(yk);
                        continue;
                    }
                    object.put("UMLGO",orderTypeText1); // 目标位置
                    object.put("LIFNR",yk.getSupplierCode());
                    object.put("BUDAT",DateUtils.date2Str(yk.getCreateTime(),DateUtils.yyyyMMdd.get()));
                    jsonArray6.add(object);
                    yks1.add(yk);
                }
                try {
                    int size = jsonArray6.size();
                    if (size > 0) {
                        String data = PushSapRestUtil.PushSapData(jsonArray6);
                        log.info("收发转接口调用结果："+data);
                        JSONObject result = JSON.parseObject(data);
                        JSONObject control = result.getJSONObject("CONTROL");
                        if (control != null && ("s".equalsIgnoreCase(control.getString("TYPE")))) {
                            for (BusiTaskYiku yk : yks1) {
                                yk.setIsSync(BUSI_DEFAULT_STATUS_1);
                                taskYikuService.updateById(yk);
                            }
                            log.info(String.format(" Base-Boot 收发转接口线边退库同步数据成功 !  时间:" + DateUtils.getTimestamp()));
                        }else if (control != null && "E".equalsIgnoreCase(control.getString("TYPE"))) {
                            for (BusiTaskYiku yk : yks1) {
                                yk.setIsSync(BUSI_DEFAULT_STATUS_2);
                                taskYikuService.updateById(yk);
                            }
                            log.info(String.format(" Base-Boot 收发转接口线边退库同步数据失败 ====>> " + data));
                        }else{
                            log.info(String.format(" Base-Boot 收发转接口线边退库同步数据失败 ====>> " + data));
                        }
                        logService.saveSFZData(jsonArray6,"线边退库",result.toJSONString(),size);
                    }else{
                        for (BusiTaskYiku yk : yks1) {
                            yk.setIsSync(BUSI_DEFAULT_STATUS_1);
                            taskYikuService.updateById(yk);
                        }
                        log.info(String.format(" Base-Boot 收发转接口线边退库无可同步数据 !  时间:" + DateUtils.getTimestamp()));
                    }
                } catch (Exception e) {
                    logService.saveSFZData(jsonArray6,"线边退库",e.getMessage(),0);
                    log.info(String.format(" Base-Boot 收发转接口线边退库同步数据失败 ! 错误：%s  时间:" + DateUtils.getTimestamp(),e.getMessage()));
                    e.printStackTrace();
                }

                // 线边退库  结束
            }

            if (StringUtil.isEmpty(parameter) || parameter.contains("5")){

                // 成本中心  开始 1   成本中心 5
                Page<BusiOm> page = new Page<>(1,pageSize);
                LambdaQueryWrapper<BusiOm> qwOm2 = new LambdaQueryWrapper<>();
                qwOm2.eq(BusiOm::getStatus,TASK_DAYPLAN_STATUS_YWC);
                qwOm2.in(BusiOm::getIsSync1,BUSI_DEFAULT_STATUS_0);
                qwOm2.eq(BusiOm::getOmType,"5");
                List<BusiOmInfo> omInfos1 = new ArrayList<>();
                List<BusiOmInfo> omInfos = omService.getOmInfoList(pageSize,"5",null,"1");
                JSONArray jsonArray3 = new JSONArray();
                for (BusiOmInfo omInfo : omInfos) {
                    JSONObject object = new JSONObject();
                    object.put("DOCNR",omInfo.getId());
                    object.put("GCODE","05");
                    object.put("factory",BASE_DEFAULT_factory_1000);
                    String orderTypeText = "";
                    String key = "";
                    try {
                        key = "rbwl";
                        if (StringUtils.isNotBlank(omInfo.getImGoodsType())){
                            key = key + omInfo.getImGoodsType();
                        }
                        orderTypeText = sysDictService.queryDictTextByKey("KCDD_LGORT", key);
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                    if(StringUtil.isEmpty(orderTypeText)){
                        log.info(String.format("  收发转接口成本中心获取库存地点失败:"+key  ));
                        omInfo.setAttr2(null);
                        omInfo.setAttr3(null);
                        omInfo.setAttr4(null);
                        omInfo.setCreateTime(null);
                        omInfo.setIsSync1("3");
                        omInfoService.updateById(omInfo);
                        continue;
                    }
                    object.put("LGORT",orderTypeText);
                    object.put("MATNR",omInfo.getMaterialCode());
                    object.put("LIFNR",omInfo.getSupplierCode());
                    BigDecimal clearNum = BigDecimal.ZERO;
                    if (omInfo.getClearNum() != null) {
                        clearNum = omInfo.getClearNum();
                    }
                    object.put("BDMNG",omInfo.getPlanNum().subtract(clearNum).intValue());  // 出库数量
                    String orderTypeText1 = "";
                    try {
                        orderTypeText1 = sysDictService.queryDictTextByKey("CBZX_KOSTL", omInfo.getAttr2()+omInfo.getAttr4()+omInfo.getAttr3());
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                    if(StringUtil.isEmpty(orderTypeText1)){
                        log.info(String.format("  收发转接口成本中心获取成本中心失败:" + omInfo.getAttr2()+omInfo.getAttr4()+omInfo.getAttr3()));
                        omInfo.setAttr2(null);
                        omInfo.setAttr3(null);
                        omInfo.setAttr4(null);
                        omInfo.setCreateTime(null);
                        omInfo.setIsSync1("3");
                        omInfoService.updateById(omInfo);
                        continue;
                    }
                    object.put("CBZX_KOSTL",orderTypeText1); // 成本中心
                    object.put("BUDAT",DateUtils.date2Str(omInfo.getCreateTime(),DateUtils.yyyyMMdd.get()));
                    jsonArray3.add(object);
                    omInfos1.add(omInfo);
                }
                try {
                    int size = jsonArray3.size();
                    if (size > 0) {
                        String data = PushSapRestUtil.PushSapData(jsonArray3);
                        log.info("收发转接口调用结果："+data);
                        JSONObject result = JSON.parseObject(data);
                        JSONObject control = result.getJSONObject("CONTROL");
                        if (control != null && ("s".equalsIgnoreCase(control.getString("TYPE")) )) {
                            for (BusiOmInfo omInfo : omInfos1) {
                                omInfo.setAttr2(null);
                                omInfo.setAttr3(null);
                                omInfo.setAttr4(null);
                                omInfo.setCreateTime(null);
                                omInfo.setIsSync1(BUSI_DEFAULT_STATUS_1);
                                omInfoService.updateById(omInfo);
                            }
                            log.info(String.format(" Base-Boot 收发转接口成本中心同步数据成功 !  时间:" + DateUtils.getTimestamp()));
                        }else if (control != null && "E".equalsIgnoreCase(control.getString("TYPE"))) {
                            for (BusiOmInfo omInfo : omInfos1) {
                                omInfo.setAttr2(null);
                                omInfo.setAttr3(null);
                                omInfo.setAttr4(null);
                                omInfo.setCreateTime(null);
                                omInfo.setIsSync1(BUSI_DEFAULT_STATUS_1);
                                omInfoService.updateById(omInfo);
                            }
                            log.info(String.format(" Base-Boot 收发转接口成本中心同步数据失败 ! ====>> " + data));
                        }else{
                            log.info(String.format(" Base-Boot 收发转接口成本中心同步数据失败 ====>> " + data));
                        }
                        logService.saveSFZData(jsonArray3,"成本中心",result.toJSONString(),size);
                    }else{
                        log.info(String.format(" Base-Boot 收发转接口成本中心无可同步数据 !  时间:" + DateUtils.getTimestamp()));
                    }
                } catch (Exception e) {
                    logService.saveSFZData(jsonArray3,"成本中心",e.getMessage(),0);
                    log.info(String.format(" Base-Boot 收发转接口成本中心同步数据失败 !错误：%s  时间:" + DateUtils.getTimestamp(),e.getMessage()));
                    e.printStackTrace();
                }

            }

            if (StringUtil.isEmpty(parameter) || parameter.contains("6")){
                //  终端退库
                List<BusiOmInfo> omInfos1 = new ArrayList<>();
                List<BusiOmInfo> omInfos = omService.getOmInfoList(pageSize,"zdtklp,zdtkblp","1",null);
                if (omInfos == null) {
                    omInfos = new ArrayList<>();
                }
                JSONArray jsonArray5 = new JSONArray();
                for (BusiOmInfo omInfo : omInfos) {
                    JSONObject object = new JSONObject();
                    object.put("DOCNR",omInfo.getId());
                    object.put("GCODE","02");
                    object.put("factory",BASE_DEFAULT_factory_1000);
                    String orderTypeText = "";
                    try {
                        orderTypeText = sysDictService.queryDictTextByKey("KCDD_LGORT", omInfo.getAttr2());
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                    if(StringUtil.isEmpty(orderTypeText)){
                        log.info(String.format("  收发转接口终端退库获取源库存地点失败:"+omInfo.getAttr2() ));
                        omInfo.setAttr2(null);
                        omInfo.setAttr3(null);
                        omInfo.setAttr4(null);
                        omInfo.setCreateTime(null);
                        omInfo.setIsSync("3");
                        omInfoService.updateById(omInfo);
                        continue;
                    }
                    object.put("MATNR",omInfo.getMaterialCode());
                    BigDecimal clearNum = BigDecimal.ZERO;
                    if (omInfo.getClearNum() != null) {
                        clearNum = omInfo.getClearNum();
                    }
                    object.put("BDMNG",omInfo.getPlanNum().subtract(clearNum).intValue());  // 出库数量
                    String orderTypeText1 = "";
                    try {
                        orderTypeText1 = sysDictService.queryDictTextByKey("KCDD_LGORT", omInfo.getAttr2()+omInfo.getAttr3());
                    }catch (Exception e){
                        e.printStackTrace();
                    }
                    if(StringUtil.isEmpty(orderTypeText1)){
                        log.info(String.format("line ==>>%s  收发转接口终端退库获取目标库存地点失败:"+omInfo.getAttr2()+omInfo.getAttr3(),"398"  ));

                        omInfo.setAttr2(null);
                        omInfo.setAttr3(null);
                        omInfo.setAttr4(null);
                        omInfo.setCreateTime(null);
                        omInfo.setIsSync("3");
                        omInfoService.updateById(omInfo);
                        continue;
                    }
                    object.put("LGORT",orderTypeText1);
                    object.put("UMLGO",orderTypeText); // 目标位置
                    object.put("LIFNR",omInfo.getSupplierCode());
                    object.put("BUDAT",DateUtils.date2Str(omInfo.getCreateTime(),DateUtils.yyyyMMdd.get()));
                    jsonArray5.add(object);
                    omInfos1.add(omInfo);
                }
                try {
                    int size = jsonArray5.size();
                    if (size > 0) {
                        String data = PushSapRestUtil.PushSapData(jsonArray5);
                        log.info("收发转接口调用结果："+data);
                        JSONObject result = JSON.parseObject(data);
                        JSONObject control = result.getJSONObject("CONTROL");
                        if (control != null &&"S".equalsIgnoreCase(control.getString("TYPE"))) {
                            for (BusiOmInfo omInfo : omInfos1) {
                                omInfo.setAttr2(null);
                                omInfo.setAttr3(null);
                                omInfo.setAttr4(null);
                                omInfo.setCreateTime(null);
                                omInfo.setIsSync(BUSI_DEFAULT_STATUS_1);
                                omInfoService.updateById(omInfo);
                            }
                            log.info(String.format(" Base-Boot 收发转接口终端退库同步数据成功 !  时间:" + DateUtils.getTimestamp()));
                        }else if (control != null && ("E".equalsIgnoreCase(control.getString("TYPE")))) {
                            for (BusiOmInfo omInfo : omInfos1) {
                                omInfo.setAttr2(null);
                                omInfo.setAttr3(null);
                                omInfo.setAttr4(null);
                                omInfo.setCreateTime(null);
                                omInfo.setIsSync(BUSI_DEFAULT_STATUS_1);
                                omInfoService.updateById(omInfo);
                            }
                            log.info(String.format(" Base-Boot 收发转接口终端退库同步数据失败 !  时间 ====>> " + data));
                        }else{
                            log.info(String.format(" Base-Boot 收发转接口终端退库同步数据失败 ====>> " + data));
                        }
                        logService.saveSFZData(jsonArray5,"终端退库",result.toJSONString(),size);
                    }else{
                        log.info(String.format(" Base-Boot 收发转接口终端退库无可同步数据 !  时间:" + DateUtils.getTimestamp()));
                    }
                } catch (Exception e) {
                    logService.saveSFZData(jsonArray5,"终端退库",e.getMessage(),0);
                    log.info(String.format(" Base-Boot 收发转接口终端退库同步数据失败 ! 错误：%s  时间:" + DateUtils.getTimestamp(),e.getMessage()));
                    e.printStackTrace();
                }

            }
        }

        // 订单投料 查询所有已完成入库 结束
        log.info(String.format(" Base-Boot 收发转接口定时任务 SampleJob !  时间:" + DateUtils.getTimestamp()));
    }
}
