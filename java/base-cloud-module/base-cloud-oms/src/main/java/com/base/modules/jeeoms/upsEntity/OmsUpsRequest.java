package com.base.modules.jeeoms.upsEntity;

import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import com.base.common.util.StringUtil;
import com.base.modules.jeeoms.controller.OmsOrderDealController;
import com.base.modules.jeeoms.entity.OmsExpressplatformAccount;
import com.base.modules.jeeoms.entity.OmsOrderDeal;
import com.base.modules.jeeoms.entity.OmsOrderDeliverLog;
import com.base.modules.jeeoms.feign.WmsFeign;
import com.base.modules.jeeoms.service.IOmsExpressplatformAccountService;
import com.base.modules.jeeoms.service.IOmsOrderDealService;
import com.base.modules.jeeoms.service.IOmsOrderDeliverLogService;
import com.base.modules.jeeoms.util.orderPull.UpsUtil;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class OmsUpsRequest {


    @Autowired
    private WmsFeign wmsFeign;


    @Autowired
    private OmsOrderDealController omsorderdealcontroller;

    @Autowired
    private IOmsOrderDeliverLogService omsOrderDeliverLogService;

    @Autowired
    private IOmsOrderDealService omsOrderDealService;


    public Map upsCreatePickup( OmsExpressplatformAccount one,
                                OmsOrderDeal omsOrderDeals,
                                String DimensionsLong,
                                String DimensionsWide,
                                String DimensionsHigh,
                                String DimensionUnit) {
        String token = null;
        try {
            token = UpsUtil.getToken(one.getOmsTokenUrl(), one.getOmsGrantType()
                    , one.getOmsAppkey(), one.getOmsAppsecret());
        } catch (IOException e) {
            e.printStackTrace();
        }

        // TODO 写了注释的 全都可改
        HashMap<String,Object> Shipment = new HashMap<>();
        // 发货人信息-start

        // 查询仓库
        Result<?> result = wmsFeign.listConfWh(omsOrderDeals.getWarehouseCode());
        if(result.getCode() != 200){
            return null;
        }
        net.sf.json.JSONObject jsonObject = net.sf.json.JSONObject.fromObject(result.getResult());

        HashMap<String,Object> ShipFrom = new HashMap<>();
        ShipFrom.put("Name",jsonObject.getString("contacts")); // 发货人姓名 ShipFromName
        HashMap<String,Object> FHAddress = new HashMap<>();
        FHAddress.put("AddressLine",jsonObject.getString("address")); // 发货人详细地址 1234 Main Street
        FHAddress.put("City",jsonObject.getString("city"));// 发货人城市 Atlanta
        FHAddress.put("StateProvinceCode",jsonObject.getString("stateOrProvinceCode")); // 发货人州代码 GA
        FHAddress.put("PostalCode",jsonObject.getString("postalCode")); // 发货人邮政编码 30332
        FHAddress.put("CountryCode",jsonObject.getString("countryCode")); // 发货人国家 US
        ShipFrom.put("Address",FHAddress);
        ShipFrom.put("AttentionName",jsonObject.getString("contacts")); // 发货地的联系人姓名 AttentionName
        HashMap<String,Object> FHPhone = new HashMap<>();
        FHPhone.put("Number",jsonObject.getString("phoneNumber")); // 发货人手机号 5555555555
        ShipFrom.put("Phone",FHPhone);
        Shipment.put("ShipFrom",ShipFrom);
        // 发货人信息-end

        Shipment.put("ShipperNumber",one.getOmsExpressAccount()); // 发货人的六位数帐号7210A2


        // 收货人信息-start
        HashMap<String,Object> ShipTo = new HashMap<>();
        ShipTo.put("Name",omsOrderDeals.getOmsReceiverName()); // 收货人姓名或公司名称。 ShipToName

        HashMap<String,Object> SHAddress = new HashMap<>();
        SHAddress.put("AddressLine",omsOrderDeals.getOmsReceiverAddr()); // 收货人详细地址 123 MAin Street
        SHAddress.put("City",omsOrderDeals.getOmsReceiverCity()); // 收货人城市 Canton
        SHAddress.put("StateProvinceCode",omsOrderDeals.getOmsReceiverProvince()); // 收货人州代码 GA
        SHAddress.put("PostalCode",omsOrderDeals.getOmsShipToZipCode()); // 收货人邮政编码 30115
        SHAddress.put("CountryCode",omsOrderDeals.getOmsReceiverCountry()); // 收货人国家 US
        ShipTo.put("Address",SHAddress);
        ShipTo.put("AttentionName",omsOrderDeals.getOmsReceiverName()); // 收货地的联系人姓名 AttentionName
        HashMap<String,Object> SHPhone = new HashMap<>();
        SHPhone.put("Number",omsOrderDeals.getOmsReceiverPhone()); // 收货人手机号 5555555555
        ShipTo.put("Phone",SHPhone);
        Shipment.put("ShipTo",ShipTo);
        // 收货人信息-end

        // 支付信息-start
        HashMap<String,Object> PaymentInformation = new HashMap<>();
        HashMap<String,Object> Payer = new HashMap<>();
        Payer.put("Name",jsonObject.getString("contacts")); // 付款人姓名或公司名称

        HashMap<String,Object> FKAddress = new HashMap<>();
        FKAddress.put("AddressLine",jsonObject.getString("address")); // 付款人详细地址
        FKAddress.put("City",jsonObject.getString("city"));// 付款人城市
        FKAddress.put("StateProvinceCode",jsonObject.getString("stateOrProvinceCode")); // 付款人州代码
        FKAddress.put("PostalCode",jsonObject.getString("postalCode")); // 付款人邮政编码
        FKAddress.put("CountryCode",jsonObject.getString("countryCode")); // 付款人国家
        Payer.put("Address",FKAddress);
        Payer.put("ShipperNumber",one.getOmsExpressAccount()); // 付款人的帐号7210A2
        Payer.put("AccountType","1"); // 账户类型
        Payer.put("AttentionName",jsonObject.getString("contacts")); // 付款人联系姓名
        HashMap<String,Object> FKPhone = new HashMap<>();
        FKPhone.put("Number",jsonObject.getString("phoneNumber")); // 付款人手机号
        Payer.put("Phone",FKPhone);
        PaymentInformation.put("Payer",Payer);

        HashMap<String,Object> ShipmentBillingOption = new HashMap<>();
        ShipmentBillingOption.put("Code","10"); // 计费选项代码 有效值:  10 预付  30 向第三方付款  40 运费到付
        PaymentInformation.put("ShipmentBillingOption",ShipmentBillingOption);
        Shipment.put("PaymentInformation",PaymentInformation);
        // 支付信息-end

        // 服务-start
        HashMap<String,Object> Service = new HashMap<>();
        Service.put("Code","308"); //  与货物相关联的UPS服务代码。 不懂什么意思
        Shipment.put("Service",Service);
        // 服务-end

        // 装卸单位1--start
        HashMap<String,Object> HandlingUnitOne=new  HashMap<>();
        HandlingUnitOne.put("Quantity","2"); // 处理单元的数量 不懂什么意思
        HashMap<String,Object> type=new HashMap<>();
        type.put("Code","PLT"); // 代表表单类型的代码  不懂什么意思
        HandlingUnitOne.put("Type",type);
        Shipment.put("HandlingUnitOne",HandlingUnitOne);
        // 装卸单位1-end

        // 物料信息-start
        Result<?> weightofthisorder = omsorderdealcontroller.weightofthisorder(omsOrderDeals.getId());
        if(weightofthisorder.getCode() != 200){
            return null;
        }
        String weight = (String) weightofthisorder.getResult();

        HashMap<String,Object> Commodity = new  HashMap<>();
        Commodity.put("Description","Goods"); // 物料描述 可能有几个物料 不知道怎么填
        HashMap<String,Object> Weight = new  HashMap<>();
        HashMap<String,Object> UnitOfMeasurementW = new  HashMap<>();
        UnitOfMeasurementW.put("Code","LBS"); // 重量单位
        Weight.put("UnitOfMeasurement",UnitOfMeasurementW);
        Weight.put("Value",weight); // 重量
        Commodity.put("Weight",Weight);

        HashMap<String,Object> Dimensions = new  HashMap<>();
        Dimensions.put("Length",DimensionsLong); // 长
        Dimensions.put("Width",DimensionsWide);  // 宽
        Dimensions.put("Height",DimensionsHigh); // 高
        HashMap<String,Object> UnitOfMeasurementC = new  HashMap<>();
        UnitOfMeasurementC.put("Code",DimensionUnit); // 尺寸单位
        Dimensions.put("UnitOfMeasurement",UnitOfMeasurementC);
        Commodity.put("Dimensions",Dimensions);

        Commodity.put("NumberOfPieces","1"); // 物料数量

        HashMap<String,Object> PackagingType = new  HashMap<>();
        PackagingType.put("Code","PKG"); // 包装单位
        Commodity.put("PackagingType",PackagingType);

        Commodity.put("FreightClass","110"); // Class 货运等级 不懂什么意思

        Shipment.put("Commodity",Commodity);
        // 物料信息-end

        // 取货请求-start
        HashMap<String,Object> PickupRequest = new  HashMap<>();
        HashMap<String,Object> Requester = new  HashMap<>();
        Requester.put("AttentionName","AttentionName"); // 请求者的名字。
        Requester.put("EMailAddress","test@ups.com"); // 请求者邮箱地址。
        Requester.put("Name","DG"); // 请求者的公司名称。
        HashMap<String,Object> QQZPhone = new  HashMap<>();
        QQZPhone.put("Number","55555555"); // 请求者的手机号。
        Requester.put("Phone",QQZPhone);
        PickupRequest.put("Requester",Requester);
        PickupRequest.put("PickupDate","20230928");  // 取件日期 格式YYYYMMDD
        PickupRequest.put("EarliestTimeReady","0723"); // 货物准备好提取的最早时间。时间是24小时制的。格式:HHMM
        PickupRequest.put("LatestTimeReady","1700"); // 最迟提货时间 格式:HHMM
        Shipment.put("PickupRequest",PickupRequest);
        // 取货请求-end
        HashMap<String,Object> freightShipRequest=new HashMap<>();
        freightShipRequest.put("Shipment",Shipment);
        Map<String, Object> map1 = new LinkedHashMap<>();
        map1.put("FreightShipRequest",freightShipRequest);
        String bodys = JSONObject.toJSONString(map1);

        System.out.println(bodys);
        Map<String, Object> map2 = null;
        if (StringUtil.isNotEmpty(token)) {
            try {
                map2 = UpsUtil.createPickup(token,
                        one.getOmsTokenUrl(),
                        one.getOmsPickupUrl(),
                        one.getOmsGrantType(),
                        one.getOmsAppkey(),
                        one.getOmsAppsecret(),
                        bodys);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return map2;
    }



    public Boolean UPSOrderSuccess(JSONObject jsonroot,
                                     OmsOrderDeal omsOrderDeals,
                                     OmsExpressplatformAccount omsExpressplatformAccount,
                                     String homeDelivery
    ){

        Boolean boo = true;
        String trackingNumber =(String) jsonroot.get("ShipmentNumber"); // 快递单号
//        String hashmap = (String) jsonroot.get("filePath"); // 面单文件地址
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
//            omsOrderDeliverLog.setOmsAttr1(hashmap);
            omsOrderDeliverLogService.save(omsOrderDeliverLog);

            OmsOrderDeal omsOrderDeal=new OmsOrderDeal();
            omsOrderDeal.setId(omsOrderDeals.getId());
            omsOrderDeal.setOmsShipmentsTrackingNumber(trackingNumber);
            omsOrderDealService.updateById(omsOrderDeal);
        }
        return  boo;
    }
}
