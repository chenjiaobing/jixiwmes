package com.base.modules.jeeoms.upsEntity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.modules.jeeoms.controller.OmsOrderDealController;
import com.base.modules.jeeoms.entity.OmsExpressplatformAccount;
import com.base.modules.jeeoms.entity.OmsOrderDeal;
import com.base.modules.jeeoms.entity.OmsOrderDeliverLog;
import com.base.modules.jeeoms.fedexEntity.PlaceAnOrder;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.IOmsOrderDealService;
import com.base.modules.jeeoms.service.IOmsOrderDeliverLogService;
import com.base.modules.jeeoms.util.ProductionOrTestUrl;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;

@Component
public class Fedexpickup {


    @Autowired
    private IOmsOrderDealService omsOrderDealService;

    @Autowired
    private WmsFeign wmsFeign;

    @Autowired
    private OmsOrderDealController omsorderdealcontroller;

    @Value("${jeecg.path.upload}")
    private String upLoadPath;


    @Autowired
    private IOmsOrderDeliverLogService omsOrderDeliverLogService;

    /**
     * 下单
     * @param pickupUrl
     * @param jsonroot
     * @return
     */
    public JSONObject transfer(String pickupUrl,JSONObject jsonroot){
        Result pickupMessage = fedexUtil(pickupUrl, jsonroot);
        String result1 = (String) pickupMessage.getResult();
        JSONObject parse = (JSONObject) JSONObject.parse(result1);
        return parse;
    }

    /**
     * 报价预估
     * @param Url  报价预估 接口
     * @param jsonroot 数据
     * @return
     */
    public JSONObject RateWebService(String Url,JSONObject jsonroot){
        Result pickupMessage = fedexUtil(Url, jsonroot);
        String result1 = (String) pickupMessage.getResult();
        JSONObject parse = (JSONObject) JSONObject.parse(result1);
        return parse;
    }

    /**
     *
     * @param omsReceiverAddr 街道地址
     * @param City 城市
     * @param omsShipToStateCode 州代码
     * @param omsShipToZipCode 邮箱
     * @param CountryCode // 国家代码
     * @param addressUrl // 远程接口地址
     * @param one // 快递账号信息
     * @return
     */
///fedex地址验证
    public JSONArray addressFedex(String omsReceiverAddr, String City, String omsShipToStateCode, String omsShipToZipCode, String CountryCode, String addressUrl, OmsExpressplatformAccount one){
        JSONObject jsonrootAdd = new JSONObject();
        jsonrootAdd.put("key1",omsReceiverAddr);
        jsonrootAdd.put("key2",City);
        jsonrootAdd.put("key3",omsShipToStateCode);
        jsonrootAdd.put("key4",omsShipToZipCode);
        jsonrootAdd.put("key5",CountryCode);
        jsonrootAdd.put("accountNumber",one.getOmsExpressAccount());
        jsonrootAdd.put("meterNumber",one.getOmsMeterNumber());
        jsonrootAdd.put("key",one.getOmsKey());
        jsonrootAdd.put("password",one.getOmsPassword());
        jsonrootAdd.put("parentKey",one.getOmsParentKey());
        jsonrootAdd.put("parentPassword",one.getOmsParentPassword());
        String Url = ProductionOrTestUrl.ProductionOrTest("Fedex", "FEDEX_ADDRESS_VALIDATION"); // 获取地址验证接口
        jsonrootAdd.put("url",Url);
        Result addressMessage = fedexUtil(addressUrl, jsonrootAdd);
        String result1 = (String) addressMessage.getResult();
        JSONObject parse = (JSONObject) JSONObject.parse(result1);
        JSONArray key2 = (JSONArray) parse.get("key2");
        return key2;
    }

    public Result fedexUtil(String url,JSONObject jsonObject){
        String body="";
        try {
            //创建httpclient对象
            CloseableHttpClient client = HttpClients.createDefault();
            HttpPost httpPost = new HttpPost(url);
            //装填参数
            //StringEntity s = new StringEntity(jsonObject.toString(), "utf-8");
            httpPost.setEntity(new StringEntity(jsonObject.toString(), ContentType.create("application/json", "utf-8")));
            //httpPost.setEntity(s);
            client = HttpClients.custom().disableAutomaticRetries().build();
            // parse response
            CloseableHttpResponse execute = client.execute(httpPost);
            int statusCode = execute.getStatusLine().getStatusCode();
            //获取结果实体
            HttpEntity entity = execute.getEntity();
            if (entity != null) {
                //按指定编码转换结果实体为String类型
                body = EntityUtils.toString(entity, "utf-8");
            }
            EntityUtils.consume(entity);
            //释放链接
            execute.close();
            Object parse = JSONObject.parse(body);
            if (statusCode == 200){
                return Result.OK(body);
            }
            return Result.error("信息错误");
        }catch (Exception e){

        }
        return Result.error("信息错误错误");
    }

    /**
     *
     * @param omsOrderDeals  订单信息
     * @param homeDelivery  空运or陆运
     * @param omsExpressplatformAccount  快递账号信息
     * @param DimensionsLong  包裹尺寸长
     * @param DimensionsWide  包裹尺寸宽
     * @param DimensionsHigh  包裹尺寸高
     * @param DimensionUnit  包裹尺寸单位
     * @param omsExpressWeight  重量
     * @param weightUnit  重量单位
     * @return
     */
    public PlaceAnOrder FedexOrderFields(OmsOrderDeal omsOrderDeals,
                                         String homeDelivery,
                                         OmsExpressplatformAccount omsExpressplatformAccount,
                                         String DimensionsLong,
                                         String DimensionsWide,
                                         String DimensionsHigh,
                                         String DimensionUnit,
                                         String omsExpressWeight,
                                         String weightUnit
    ){
        PlaceAnOrder placeAnOrder = new PlaceAnOrder();
        // 客户信息
        placeAnOrder.setClientAccountNumber(omsExpressplatformAccount.getOmsExpressAccount()); // 客户发货账号 510087100
        placeAnOrder.setClientMeterNumber(omsExpressplatformAccount.getOmsMeterNumber()); // 客户Meter账号 100647364
        placeAnOrder.setClientKey(omsExpressplatformAccount.getOmsKey()); // 客户 keyA7oOxkCYweu6aKWc
        placeAnOrder.setClientPassword(omsExpressplatformAccount.getOmsPassword()); // 客户密码 C7jkcu7SjbuStTECSez68KF3F

        // 类型
        placeAnOrder.setDropoffType("REGULAR_PICKUP"); // DropoffType 可选值 BUSINESS_SERVICE_CENTER DROP_BOX REGULAR_PICKUP REQUEST_COURIER STATION
        if(homeDelivery.equals("Fedex Express")){
            placeAnOrder.setServiceType("PRIORITY_OVERNIGHT"); // 服务类型 可选值 STANDARD_OVERNIGHT, PRIORITY_OVERNIGHT, FEDEX_GROUND
        }else {
            placeAnOrder.setServiceType("FEDEX_GROUND"); // 服务类型 可选值 STANDARD_OVERNIGHT, PRIORITY_OVERNIGHT, FEDEX_GROUND
        }
        placeAnOrder.setPackagingType("YOUR_PACKAGING"); // 包装类型 可选值 FEDEX_BOX, FEDEX_PAK, FEDEX_TUBE, YOUR_PACKAGING
        // 查询仓库
        Result<?> result = wmsFeign.listConfWh(omsOrderDeals.getWarehouseCode());
        if(result.getCode() != 200){
            return null;
        }
        net.sf.json.JSONObject jsonObject = net.sf.json.JSONObject.fromObject(result.getResult());
        // 发货人信息
        placeAnOrder.setFHPersonName(jsonObject.getString("contacts")); // 发货姓名  Sender Name
        placeAnOrder.setFHCompanyName("Shippono"); // 发货公司名称 Sender Company Name
        placeAnOrder.setFHPhoneNumber(jsonObject.getString("phoneNumber")); // 发货手机号 0805522713
        placeAnOrder.setFHStreetLines(jsonObject.getString("address")); // 发货详细地址 Address Line 1
        placeAnOrder.setFHCity(jsonObject.getString("city")); // 发货城市 Austin
        placeAnOrder.setFHStateOrProvinceCode(jsonObject.getString("stateOrProvinceCode")); // 发货洲代码 TX
        placeAnOrder.setFHPostalCode(jsonObject.getString("postalCode")); // 发货邮政编码 73301
        placeAnOrder.setFHCountryCode(jsonObject.getString("countryCode")); // 发货国家代码 US
        // 收货人信息
        placeAnOrder.setSHPersonName(omsOrderDeals.getOmsReceiverName()); // 收货姓名 SHPersonName
        placeAnOrder.setSHCompanyName("Name of receiving company"); // 收货公司名称 SH Company Name
        placeAnOrder.setSHPhoneNumber(omsOrderDeals.getOmsReceiverPhone()); // 收货手机号 0805225222
        placeAnOrder.setSHStreetLines(omsOrderDeals.getOmsReceiverAddr()); // 收货详细地址 5385 SMITH ST
        placeAnOrder.setSHCity(omsOrderDeals.getOmsReceiverCity()); // 收货城市 GRACEVILLE
        placeAnOrder.setSHStateOrProvinceCode(omsOrderDeals.getOmsReceiverProvince()); // 收货洲代码 FL
        placeAnOrder.setSHPostalCode(omsOrderDeals.getOmsShipToZipCode()); // 收货邮政编码 32440
        placeAnOrder.setSHCountryCode(omsOrderDeals.getOmsReceiverCountry()); // 收货国家代码 US

        // 付款信息
        placeAnOrder.setPayorAccountNumber(omsExpressplatformAccount.getOmsExpressAccount()); // 付款账户

        // 包裹信息
        placeAnOrder.setSequenceNumber("1"); // 序列号 1
        placeAnOrder.setGroupPackageCount("1"); // 包裹数量 1
        placeAnOrder.setWeight(omsExpressWeight); // 重量 50
        placeAnOrder.setWeightUnit(weightUnit); // 重量单位 LB KG
        placeAnOrder.setDimensionsLong(DimensionsLong); // 尺寸长 108
        placeAnOrder.setDimensionsWide(DimensionsWide); // 尺寸宽 5
        placeAnOrder.setDimensionsHigh(DimensionsHigh); // 尺寸高 5
        placeAnOrder.setDimensionUnit(DimensionUnit); // 尺寸单位 CM IN
        placeAnOrder.setREF("CR1234"); // REF CR1234
        placeAnOrder.setINV("IV1234"); // INV IV1234
        placeAnOrder.setPO(omsOrderDeals.getOmsOrderCode()); // PO


        // 配置信息
        placeAnOrder.setUpLoadPath(upLoadPath + "//"); // 面单保存地址
        String Url = ProductionOrTestUrl.ProductionOrTest("Fedex", "FEDEX_FREIGHT_SHIPMENTS");
        placeAnOrder.setUrl(Url); // 面单保存地址


        return placeAnOrder;
    }

    /**
     * 快递下单成功后保存数据
     * @param jsonroot  快递返回的数据
     * @param omsOrderDeals 订单数据
     * @param omsExpressplatformAccount  快递账号数据
     * @param homeDelivery 快递类型
     * @return
     */
    public Boolean FedexOrderSuccess(JSONObject jsonroot, OmsOrderDeal omsOrderDeals, OmsExpressplatformAccount omsExpressplatformAccount, String homeDelivery){
        Boolean boo = true;
        String trackingNumber =(String) jsonroot.get("trackingNumber"); // 快递单号
        String hashmap = (String) jsonroot.get("filePath"); // 面单文件地址
        if(trackingNumber.isEmpty()){
            boo = false;
        }else {
            OmsOrderDeliverLog omsOrderDeliverLog = new OmsOrderDeliverLog();
            omsOrderDeliverLog.setOmsOrderCode(omsOrderDeals.getOmsOrderCode()); // 订单编码
            omsOrderDeliverLog.setOmsDeliverType(homeDelivery); // 发货类型
            LocalDateTime currentDate1 = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String formattedDate = currentDate1.format(formatter);
            omsOrderDeliverLog.setOmsDeliverTime(formattedDate); // 下单时间
            Result<?> result = wmsFeign.listConfWh(omsOrderDeals.getWarehouseCode());
            if(result.getCode() != 200){
                boo = false;
            }
            net.sf.json.JSONObject jsonObject = net.sf.json.JSONObject.fromObject(result.getResult());
            omsOrderDeliverLog.setOmsDeliverBy(jsonObject.getString("contacts")); //  发货人
            omsOrderDeliverLog.setOmsShipmentsTrackingNumber(trackingNumber); // 发货快递单号
            omsOrderDeliverLog.setOmsShipmentsTrackingName(omsExpressplatformAccount.getOmsExpressCode()); // 发货快递商
            omsOrderDeliverLog.setOmsSuplyCode(omsExpressplatformAccount.getOmsSuplyCode()); // 所属供应商
            omsOrderDeliverLog.setOmsAttr1(hashmap);
            omsOrderDeliverLogService.save(omsOrderDeliverLog);

            // 更新订单信息
            OmsOrderDeal omsOrderDeal=new OmsOrderDeal();
            omsOrderDeal.setId(omsOrderDeals.getId());
            omsOrderDeal.setOmsShipmentsTrackingNumber(trackingNumber);
            omsOrderDealService.updateById(omsOrderDeal);
        }
        return  boo;
    }

}
