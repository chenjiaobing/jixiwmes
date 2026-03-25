package com.base.modules.jeeoms.util;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.jeeoms.entity.*;
import com.base.modules.jeeoms.service.*;
import com.base.modules.jeeoms.util.orderConvert.NeweegOrderConvert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.base.common.constant.CommonConstant.TASK_DAYPLAN_STATUS_YWC;


@Service
public class SmsSendImpl {

    @Autowired
    private IOmsOrderdownloadLogService loadLogService;

    @Autowired
    private IOmsSaleOrdersService omsSaleOrdersService;

    @Autowired
    private IOmsOrderdownloadConfigService loadConfigService;

    @Autowired
    private IOmsOrderdownloadConfigDetailService configDetailService;

    @Autowired
    private IOmsSaleOrdersDetailService omsSaleOrdersDetailService;
    @Autowired
    private IOmsOrderDealService omsOrderDealService;
    @Autowired
    private IOmsGoodsService omsGoodsService;
    @Autowired
    private IOmsGoodsConfigService omsGoodsConfigService;

    /**
     * 转json
     *
     * @param id
     */
    @Transactional
    public void rundowntask(String id) {

        long startTime = System.currentTimeMillis();
        //拉下来的表
        OmsOrderdownloadLog orderdownloadLog = loadLogService.getById(id);
        //json串
        JSONObject jsonres = JSON.parseObject(orderdownloadLog.getOmsDownloadContent());

        String data = jsonres.get("data").toString();
        //子表数据
        JSONArray jsonObject1 = JSONArray.parseArray(data);

        //json串loadConfigs
        OmsOrderdownloadConfig loadConfigs = loadConfigService.lambdaQuery()
                //类型，编号
                .eq(OmsOrderdownloadConfig::getOmsOrderplatformType, orderdownloadLog.getOmsPlatformType())
                .eq(OmsOrderdownloadConfig::getOmsOrderplatformCode, orderdownloadLog.getOmsPlatformCode()).one();
        if (loadConfigs != null) {

            //覆盖是1 否0
            String omsKeyOverwrites = loadConfigs.getOmsKeyOverwrites();
            //主键字段
            String omsOrderId = loadConfigs.getOmsOrderId();

            //主表
            List<OmsOrderdownloadConfigDetail> configDetails1 = configDetailService.lambdaQuery()
                    .eq(OmsOrderdownloadConfigDetail::getOmsConfigId, loadConfigs.getId())
                    .eq(OmsOrderdownloadConfigDetail::getOmsOrderType, "1").list();

            //子表
            List<OmsOrderdownloadConfigDetail> configDetails2 = configDetailService.lambdaQuery()
                    .eq(OmsOrderdownloadConfigDetail::getOmsConfigId, loadConfigs.getId())
                    .eq(OmsOrderdownloadConfigDetail::getOmsOrderType, "2").list();

            Object obj = "";
            try {
                Class cl = OmsSaleOrders.class;
                obj = cl.newInstance();//新建一个实例
            } catch (Exception e) {
                e.printStackTrace();
            }

            OmsSaleOrders saleOrders = new OmsSaleOrders();

            OmsSaleOrdersDetail omsSaleOrdersDetail = new OmsSaleOrdersDetail();
            List<OmsSaleOrdersDetail> details = new ArrayList<>();
            for (OmsOrderdownloadConfigDetail configDetail : configDetails1) {
                //平台字段
                String form = configDetail.getOmsPlatform();
                //系统字段
                String system = configDetail.getOmsSystem();
                //主表
                if (configDetail.getOmsOrderType().equals("1")) {
                    for (Map.Entry entry : jsonres.entrySet()) {
                        if (entry.getKey().equals("data")) {
                            continue;
                        }
                        String sKey = entry.getKey().toString();
                        String sValue = entry.getValue().toString();
                        if (form.equals(sKey)) {
                            try {
                                Field[] fields = obj.getClass().getDeclaredFields();
                                for (Field field : fields) {
                                    field.setAccessible(true);
                                    String name = field.getName();
                                    if (name.equalsIgnoreCase(system)) {
                                        field.set(obj, sValue);
                                    }
                                    saleOrders = (OmsSaleOrders) obj;
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
            for (int i = 0; i < jsonObject1.size(); i++) {
                Object obj1 = "";
                try {
                    Class cl1 = OmsSaleOrdersDetail.class;
                    obj1 = cl1.newInstance();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                for (OmsOrderdownloadConfigDetail configDetail : configDetails2) {
                    //平台字段
                    String form = configDetail.getOmsPlatform();
                    //系统字段
                    String system = configDetail.getOmsSystem();
                    JSONObject jsonObject = JSONObject.parseObject(jsonObject1.getJSONObject(i).toString());
                    for (Map.Entry entry : jsonObject.entrySet()) {
                        String sKey = entry.getKey().toString();
                        String sValue = entry.getValue().toString();
                        if (form.equals(sKey)) {
                            try {
                                Field[] fields1 = obj1.getClass().getDeclaredFields();
                                for (Field field : fields1) {
                                    field.setAccessible(true);
                                    String name = field.getName();
                                    if (name.equalsIgnoreCase(system)) {
                                        field.set(obj1, sValue);
                                    }
                                    omsSaleOrdersDetail = (OmsSaleOrdersDetail) obj1;
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
                details.add(omsSaleOrdersDetail);
            }
            for (OmsSaleOrdersDetail detail : details) {
                detail.setOmsOrderCode(saleOrders.getOmsOrderCode());
            }

            long endTime = System.currentTimeMillis();
            long usedTime = endTime - startTime;

            saleOrders.setOmsKeyOverwrites(omsKeyOverwrites);
            saleOrders.setOmsDownloadTime(DateUtils.date2Str(orderdownloadLog.getCreateTime(), new SimpleDateFormat("yyyy-MM-dd")));
            saleOrders.setOrderprimarykey(omsOrderId);
            omsSaleOrdersService.saveMain(saleOrders, details);
            orderdownloadLog.setOmsCovertStatus("YES");
            orderdownloadLog.setOmsDownloadTime(String.valueOf(usedTime) + " ms");
            orderdownloadLog.setOmsCovertTime(String.valueOf(usedTime) + " ms");
            loadLogService.updateById(orderdownloadLog);
        }
    }


    @Transactional
    public void rundowntask1(String id) {
        OmsOrderdownloadLog orderdownloadLog = loadLogService.getById(id);
        OmsOrderdownloadConfig loadConfigs = loadConfigService.lambdaQuery()
                //类型，编号
                .eq(OmsOrderdownloadConfig::getOmsOrderplatformType, orderdownloadLog.getOmsPlatformType())
                .eq(OmsOrderdownloadConfig::getOmsOrderplatformCode, orderdownloadLog.getOmsPlatformCode()).one();

        if (StringUtil.isNotEmpty(loadConfigs.getOmsConvertWay())){
            Class<NeweegOrderConvert> amazonOrderClass = NeweegOrderConvert.class;
            NeweegOrderConvert amazonOrderConvert = null;
            try {
                amazonOrderConvert = amazonOrderClass.newInstance();
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                Method[] declaredMethods = amazonOrderClass.getDeclaredMethods();
                for (Method declaredMethod : declaredMethods) {
                    String name = declaredMethod.getName();
                    if (StringUtil.isNotEmpty(name) && name.equals(loadConfigs.getOmsConvertWay())){
                        //amazonOrderConvert.amazonOrder(id);
                    }
                    System.out.println(name);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    @Transactional
    public void autosplitOrders() {
        List<OmsSaleOrders> omsSaleOrders = omsSaleOrdersService.lambdaQuery().eq(OmsSaleOrders::getOmsRightStatus, "Y").list();
        if (CollectionUtil.isNotEmpty(omsSaleOrders)) {
            for (OmsSaleOrders omsSaleOrder : omsSaleOrders) {
                List<OmsSaleOrdersDetail> ordersDetails = omsSaleOrdersDetailService.selectByMainId(omsSaleOrder.getOmsOrderCode());
                if (CollectionUtil.isNotEmpty(ordersDetails)) {
                    //一单全部的
                    List<String> ordersDetails1 = new ArrayList<>();
                    List<OmsSaleOrdersDetail> ordersDetails3 = new ArrayList<>();
                    for (OmsSaleOrdersDetail ordersDetail : ordersDetails) {
                        //单个包裹的
                        List<OmsSaleOrdersDetail> ordersDetails2 = new ArrayList<>();
                        List<OmsGoodsConfig> omsGoodsConfigs = omsGoodsConfigService.selectByMainId(ordersDetail.getOmsGoodsCode());
                        if (CollectionUtil.isEmpty(omsGoodsConfigs)) {
                            //拆单不管数量
                            ordersDetails3.add(ordersDetail);
                        }
                        if (CollectionUtil.isNotEmpty(omsGoodsConfigs) && omsGoodsConfigs.size() == 1) {
                            //单个拆单管数量
                            ordersDetail.setBusi(omsGoodsConfigs.get(0).getOmsGoodsNum());
                            ordersDetails2.add(ordersDetail);
                        }
                        if (CollectionUtil.isNotEmpty(omsGoodsConfigs) && omsGoodsConfigs.size() > 1) {
                            for (OmsSaleOrdersDetail detail : ordersDetails) {
                                for (OmsGoodsConfig omsGoodsConfig : omsGoodsConfigs) {
                                    if (detail.getOmsGoodsCode().equals(omsGoodsConfig.getOmsGoodsConfigCode())) {
                                        detail.setBusi(omsGoodsConfig.getOmsGoodsNum());
                                        ordersDetails2.add(detail);
                                    }
                                }
                            }
                        }
                        if (CollectionUtil.isNotEmpty(ordersDetails2)) {
                            Integer index = -1;
                            for (String s : ordersDetails1) {
                                String s1 = JSON.toJSONString(ordersDetails2);
                                if (s.equals(s1)) {
                                    index++;
                                }
                            }
                            if (index == -1) {
                                String s1 = JSON.toJSONString(ordersDetails2);
                                ordersDetails1.add(s1);
                            }
                        }
                    }
                    List<List<OmsSaleOrdersDetail>> omsSaleOrdersDetails = new ArrayList<>();
                    for (String s : ordersDetails1) {
                        List<OmsSaleOrdersDetail> details = new ArrayList<>();
                        List<OmsSaleOrdersDetail> omsSaleOrdersDetails1 = JSONObject.parseArray(s, OmsSaleOrdersDetail.class);
                        for (OmsSaleOrdersDetail omsSaleOrdersDetail : omsSaleOrdersDetails1) {
                            details.add(omsSaleOrdersDetail);
                        }
                        omsSaleOrdersDetails.add(details);
                    }
                    if (CollectionUtil.isNotEmpty(ordersDetails3)) {
                        omsSaleOrdersDetails.add(ordersDetails3);
                    }
                    for (List<OmsSaleOrdersDetail> omsSaleOrdersDetail : omsSaleOrdersDetails) {
                        if (omsSaleOrdersDetail.size() > 1) {
                            //单个按照数量包装
                            Map<String, Integer> map1 = new HashMap<>();
                            List<Integer> list1 = new ArrayList<>();
                            for (OmsSaleOrdersDetail ordersDetail : omsSaleOrdersDetail) {
                                BigDecimal omsBuyorderNumber1 = new BigDecimal(ordersDetail.getOmsBuyorderNumber());
                                BigDecimal omsGoodsNum1 = new BigDecimal(ordersDetail.getBusi());
                                //向下取整（下单数量/拆合数量）
                                BigDecimal[] res = omsBuyorderNumber1.divideAndRemainder(omsGoodsNum1);
                                //商
                                BigDecimal re1 = res[0];
                                //余数
                                BigDecimal re2 = res[1];
                                map1.put(ordersDetail.getOmsGoodsCode(), Convert.toInt(re2));
                                list1.add(Convert.toInt(re1));
                            }

                            Integer min = Collections.min(list1);
                            for (int i = 0; i < min; i++) {
                                OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
                                BeanUtil.copyProperties(omsSaleOrder, omsOrderDeal);
                                omsOrderDeal.setId("");
                                omsOrderDeal.setOmsOrderCode("");
                                List<OmsOrderDealDetail> dealDetails = new ArrayList<>();
                                for (OmsSaleOrdersDetail ordersDetail : omsSaleOrdersDetail) {
                                    OmsOrderDealDetail omsOrderDealDetail = new OmsOrderDealDetail();
                                    BeanUtil.copyProperties(ordersDetail, omsOrderDealDetail);
                                    omsOrderDealDetail.setId("");
                                    omsOrderDealDetail.setOmsBuyorderNumber(ordersDetail.getBusi());
                                    omsOrderDealDetail.setOmsOrderCode("");
                                    dealDetails.add(omsOrderDealDetail);
                                }
                                omsOrderDealService.saveMain(omsOrderDeal, dealDetails);

                                omsSaleOrder.setOmsRightStatus("I");
                                omsSaleOrder.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
                                omsSaleOrdersService.updateById(omsSaleOrder);
                            }
                            for (OmsSaleOrdersDetail ordersDetail : omsSaleOrdersDetail) {
                                Integer integer = map1.get(ordersDetail.getOmsGoodsCode());
                                String omsBuyorderNumber = ordersDetail.getOmsBuyorderNumber();
                                String busi = ordersDetail.getBusi();
                                BigDecimal mul = NumberUtil.mul(min.toString(), busi);
                                BigDecimal sub = NumberUtil.sub(omsBuyorderNumber, Convert.toStr(mul));
                                if (sub.compareTo(new BigDecimal(0)) == 1) {
                                    OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
                                    BeanUtil.copyProperties(omsSaleOrder, omsOrderDeal);
                                    omsOrderDeal.setId("");
                                    omsOrderDeal.setOmsOrderCode("");
                                    List<OmsOrderDealDetail> dealDetails = new ArrayList<>();
                                    OmsOrderDealDetail omsOrderDealDetail = new OmsOrderDealDetail();
                                    BeanUtil.copyProperties(ordersDetail, omsOrderDealDetail);
                                    omsOrderDealDetail.setId("");
                                    omsOrderDealDetail.setOmsBuyorderNumber(sub.toString());
                                    omsOrderDealDetail.setOmsOrderCode("");
                                    dealDetails.add(omsOrderDealDetail);
                                    omsOrderDealService.saveMain(omsOrderDeal, dealDetails);

                                    omsSaleOrder.setOmsRightStatus("I");
                                    omsSaleOrder.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
                                    omsSaleOrdersService.updateById(omsSaleOrder);
                                }
                            }
                        }

                        if (omsSaleOrdersDetail.size() == 1 && StringUtil.isNotEmpty(omsSaleOrdersDetail.get(0).getBusi())) {
                            //单个按照数量包装
                            Map<String, Integer> map1 = new HashMap<>();
                            List<Integer> list1 = new ArrayList<>();
                            for (OmsSaleOrdersDetail ordersDetail : omsSaleOrdersDetail) {
                                BigDecimal omsBuyorderNumber1 = new BigDecimal(ordersDetail.getOmsBuyorderNumber());
                                BigDecimal omsGoodsNum1 = new BigDecimal(ordersDetail.getBusi());
                                //向下取整（下单数量/拆合数量）
                                BigDecimal[] res = omsBuyorderNumber1.divideAndRemainder(omsGoodsNum1);
                                //商
                                BigDecimal re1 = res[0];
                                //余数
                                BigDecimal re2 = res[1];
                                map1.put(ordersDetail.getOmsGoodsCode(), Convert.toInt(re2));
                                list1.add(Convert.toInt(re1));
                            }

                            Integer min = Collections.min(list1);
                            for (int i = 0; i < min; i++) {
                                OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
                                BeanUtil.copyProperties(omsSaleOrder, omsOrderDeal);
                                omsOrderDeal.setId("");
                                omsOrderDeal.setOmsOrderCode("");
                                List<OmsOrderDealDetail> dealDetails = new ArrayList<>();
                                for (OmsSaleOrdersDetail ordersDetail : omsSaleOrdersDetail) {
                                    OmsOrderDealDetail omsOrderDealDetail = new OmsOrderDealDetail();
                                    BeanUtil.copyProperties(ordersDetail, omsOrderDealDetail);
                                    omsOrderDealDetail.setId("");
                                    omsOrderDealDetail.setOmsBuyorderNumber(ordersDetail.getBusi());
                                    omsOrderDealDetail.setOmsOrderCode("");
                                    dealDetails.add(omsOrderDealDetail);
                                }
                                omsOrderDealService.saveMain(omsOrderDeal, dealDetails);

                                omsSaleOrder.setOmsRightStatus("I");
                                omsSaleOrder.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
                                omsSaleOrdersService.updateById(omsSaleOrder);
                            }
                            for (OmsSaleOrdersDetail ordersDetail : omsSaleOrdersDetail) {
                                Integer integer = map1.get(ordersDetail.getOmsGoodsCode());
                                if (integer > 0) {
                                    String omsBuyorderNumber = ordersDetail.getOmsBuyorderNumber();
                                    String busi = ordersDetail.getBusi();
                                    BigDecimal mul = NumberUtil.mul(min.toString(), busi);
                                    BigDecimal sub = NumberUtil.sub(omsBuyorderNumber, Convert.toStr(mul));
                                    OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
                                    BeanUtil.copyProperties(omsSaleOrder, omsOrderDeal);
                                    omsOrderDeal.setId("");
                                    omsOrderDeal.setOmsOrderCode("");
                                    List<OmsOrderDealDetail> dealDetails = new ArrayList<>();
                                    OmsOrderDealDetail omsOrderDealDetail = new OmsOrderDealDetail();
                                    BeanUtil.copyProperties(ordersDetail, omsOrderDealDetail);
                                    omsOrderDealDetail.setId("");
                                    omsOrderDealDetail.setOmsBuyorderNumber(sub.toString());
                                    omsOrderDealDetail.setOmsOrderCode("");
                                    dealDetails.add(omsOrderDealDetail);
                                    omsOrderDealService.saveMain(omsOrderDeal, dealDetails);

                                    omsSaleOrder.setOmsRightStatus("I");
                                    omsSaleOrder.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
                                    omsSaleOrdersService.updateById(omsSaleOrder);
                                }
                            }
                        }
                        if (omsSaleOrdersDetail.size() == 1 && StringUtil.isEmpty(omsSaleOrdersDetail.get(0).getBusi())) {
                            //单个包装
                            OmsOrderDeal omsOrderDeal = new OmsOrderDeal();
                            BeanUtil.copyProperties(omsSaleOrder, omsOrderDeal);
                            omsOrderDeal.setId("");
                            omsOrderDeal.setOmsOrderCode("");
                            List<OmsOrderDealDetail> dealDetails = new ArrayList<>();
                            for (OmsSaleOrdersDetail omsSaleOrdersDetailss : omsSaleOrdersDetail) {
                                OmsOrderDealDetail omsOrderDealDetail = new OmsOrderDealDetail();
                                BeanUtil.copyProperties(omsSaleOrdersDetailss, omsOrderDealDetail);
                                omsOrderDealDetail.setId("");
                                omsOrderDealDetail.setOmsOrderCode("");
                                dealDetails.add(omsOrderDealDetail);
                            }
                            omsOrderDealService.saveMain(omsOrderDeal, dealDetails);

                            omsSaleOrder.setOmsRightStatus("I");
                            omsSaleOrder.setOmsOrderStatus(TASK_DAYPLAN_STATUS_YWC);
                            omsSaleOrdersService.updateById(omsSaleOrder);
                        }
                    }
                }
            }
        }
    }
}

