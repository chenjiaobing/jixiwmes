package com.base.modules.jeeoms.util.orderConvert;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.jeeoms.entity.OmsEcommerceAccount;
import com.base.modules.jeeoms.entity.OmsOrderdownloadLog;
import com.base.modules.jeeoms.entity.OmsSaleOrders;
import com.base.modules.jeeoms.entity.OmsSaleOrdersDetail;
import com.base.modules.jeeoms.service.IOmsEcommerceAccountService;
import com.base.modules.jeeoms.service.IOmsOrderdownloadLogService;
import com.base.modules.jeeoms.service.IOmsSaleOrdersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Component
public class NeweegOrderConvert {

    @Autowired
    private IOmsOrderdownloadLogService loadLogService;
    @Autowired
    private IOmsSaleOrdersService omsSaleOrdersService;
    @Autowired
    private IOmsEcommerceAccountService omsEcommerceAccountService;

    public void  neweggOrders(String omsPlatformCode,String confirmStatus,String state) {
        LambdaQueryWrapper<OmsOrderdownloadLog> orderdownloadLog = new LambdaQueryWrapper<>();
        orderdownloadLog.eq(OmsOrderdownloadLog::getOmsPlatformCode,omsPlatformCode);
        OmsOrderdownloadLog loadLog = loadLogService.getOne(orderdownloadLog);
        //OmsOrderdownloadLog orderdownloadLog = new OmsOrderdownloadLog();
        //String s="{\"ResponseDate\":\"01/05/2022 14:16:28\",\"Memo\":\"\",\"IsSuccess\":true,\"OperationType\":\"GetOrderInfoResponse\",\"SellerID\":\"A2EU\",\"ResponseBody\":{\"PageInfo\":{\"TotalCount\":1,\"TotalPageCount\":1,\"PageIndex\":1,\"PageSize\":100},\"OrderInfoList\":[{\"SellerID\":\"A2EU\",\"OrderNumber\":511952652,\"InvoiceNumber\":0,\"OrderDownloaded\":false,\"OrderDate\":\"11/10/2021 19:12:33\",\"OrderStatus\":4,\"OrderStatusDescription\":\"Voided\",\"CustomerName\":\"tesstordend testtordend\",\"CustomerPhoneNumber\":\"523-534-5234\",\"CustomerEmailAddress\":\"cusa.q7zw1u4erbgt9e@marketplace.newegg.com\",\"ShipToAddress1\":\"17708 Rowland St\",\"ShipToAddress2\":\"Test32\",\"ShipToCityName\":\"Rowland Heights\",\"ShipToStateCode\":\"CA\",\"ShipToZipCode\":\"91748-1119\",\"ShipToCountryCode\":\"UNITED STATES\",\"ShipService\":\"Standard Shipping (5-7 business days)\",\"ShipToFirstName\":\"tesstordend\",\"ShipToLastName\":\"testtordend\",\"ShipToCompany\":\"update 0012 test021\",\"OrderItemAmount\":0.02,\"ShippingAmount\":0,\"DiscountAmount\":0,\"RefundAmount\":0,\"OrderTotalAmount\":0.02,\"OrderQty\":2,\"IsAutoVoid\":false,\"SalesChannel\":0,\"FulfillmentOption\":0,\"ItemInfoList\":[{\"SellerPartNumber\":\"testYukiNew202110261526\",\"NeweggItemNumber\":\"9SIA2EUGAT9779\",\"MfrPartNumber\":\"202110261526\",\"UPCCode\":\"\",\"Description\":\"testYuki_new_Notebooks_2110261526\",\"OrderedQty\":1,\"ShippedQty\":0,\"UnitPrice\":0.01,\"ExtendUnitPrice\":0.01,\"ExtendShippingCharge\":0,\"Status\":3,\"StatusDescription\":\"Cancelled\",\"AutoRegWarranty\":false},{\"SellerPartNumber\":\"TT20-PU-Cloud9\",\"NeweggItemNumber\":\"9SIA2EUFJ97717\",\"MfrPartNumber\":\"27155422019684\",\"UPCCode\":\"\",\"Description\":\"Secretlab TITAN 2020\",\"OrderedQty\":1,\"ShippedQty\":0,\"UnitPrice\":0.01,\"ExtendUnitPrice\":0.01,\"ExtendShippingCharge\":0,\"Status\":3,\"StatusDescription\":\"Cancelled\",\"AutoRegWarranty\":false}],\"PackageInfoList\":[]}]}}";
        //orderdownloadLog.setOmsDownloadContent(s);

        JSONObject jsonres = JSON.parseObject(loadLog.getOmsDownloadContent());
        String data = jsonres.get("ResponseBody").toString();

        JSONObject jsonres2 = JSON.parseObject(data);
        String orderInfoList = jsonres2.get("OrderInfoList").toString();//主表订单信息
        JSONArray jsonArray = JSONArray.parseArray(orderInfoList);//转JSON数组
        HashMap ArrMap=null;
        OmsSaleOrders omsSaleOrders=new OmsSaleOrders();//主表
        List<OmsSaleOrdersDetail> omsSaleOrdersDetailList=new ArrayList<>();//子表
        for (int i = 0; i <jsonArray.size() ; i++) {//把数组全部转为Map
            ArrMap = JSON.parseObject(jsonArray.getString(i), HashMap.class);
            omsSaleOrders.setOmsShipToStateCode(ArrMap.get("ShipToStateCode").toString());//收货州编码
            omsSaleOrders.setOmsShipToZipCode(ArrMap.get("ShipToZipCode").toString());//收货州邮编
            omsSaleOrders.setOmsReceiverCity(ArrMap.get("ShipToCityName").toString());//城市
//          SimpleDateFormat simpleDateFormat=new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
//
//
//            Date parse = null;//  11/10/2021 19:12:33
//            try {
//                parse = simpleDateFormat.parse(ArrMap.get("OrderDate").toString());
//            } catch (ParseException e) {
//                e.printStackTrace();
//            }
//            omsSaleOrders.setCreateTime(parse);//订单创建时间
            omsSaleOrders.setOmsThirdpartyorderCode(ArrMap.get("OrderNumber").toString());//第三方订单编号
            omsSaleOrders.setOmsCommercePlatform("Newegg");//电商平台
            omsSaleOrders.setOmsCustomerName(ArrMap.get("CustomerName").toString());//客户名称
            omsSaleOrders.setOmsCustomerAccount(ArrMap.get("CustomerEmailAddress").toString());//客户账号
            omsSaleOrders.setOmsReceiverName(ArrMap.get("ShipToFirstName").toString());//收货人姓名
            omsSaleOrders.setOmsReceiverPhone(ArrMap.get("CustomerPhoneNumber").toString());//收货人手机号
            omsSaleOrders.setOmsReceiverAddr(ArrMap.get("ShipToAddress1").toString());//订单收货地址
            omsSaleOrders.setOmsReceiverCountry(ArrMap.get("ShipToCountryCode").toString());//收货地国家
            omsSaleOrders.setOmsReceiverCity(ArrMap.get("ShipToCityName").toString());//收货地所在城市
            omsSaleOrders.setOmsReceiverProvince(ArrMap.get("ShipToStateCode").toString());//收货地所在州
            omsSaleOrders.setOmsOrderAmount(ArrMap.get("OrderTotalAmount").toString());//订单总金额
            omsSaleOrders.setOmsOrderTotal(ArrMap.get("OrderQty").toString());//订单物料总数
            omsSaleOrders.setOmsOrderStatus(ArrMap.get("OrderStatus").toString());//订单状态
            omsSaleOrders.setOmsSettlementCurrency("USD");//结算货币
            omsSaleOrders.setOmsShipmentsStatus(ArrMap.get("OrderStatusDescription").toString());//订单发货状态
            omsSaleOrders.setOmsPlatformCode(omsPlatformCode);//电商账号
            omsSaleOrders.setOmsOrderType("01");
            omsSaleOrders.setOmsSuplyCode("BFH01");
            omsSaleOrders.setOmsShippingAmount(ArrMap.get("ShippingAmount").toString());

            String itemInfoList = ArrMap.get("ItemInfoList").toString();
            JSONArray jsonArray3 = JSONArray.parseArray(itemInfoList);//转JSON数组
            OmsSaleOrdersDetail omsSaleOrdersDetail =new  OmsSaleOrdersDetail();
            HashMap ArrMap2=null;
            for (int j = 0; j <jsonArray3.size(); j++) {//把数组全部转为Map
                ArrMap2 = JSON.parseObject(jsonArray3.getString(i), HashMap.class);
                omsSaleOrders.setOmsShipmentsStatus(ArrMap2.get("StatusDescription").toString());//订单发货状态
                omsSaleOrdersDetail.setOmsGoodsName(ArrMap2.get("Description").toString());//物料的网页标题描述
                omsSaleOrdersDetail.setOmsBuyorderNumber(ArrMap2.get("OrderedQty").toString());//物料的订购数量
                omsSaleOrdersDetail.setOmsGoodsCode(ArrMap2.get("NeweggItemNumber").toString());//新蛋分配的物料编号
                omsSaleOrdersDetail.setOmsShipmentsNumber(ArrMap2.get("ShippedQty").toString());//物料的运送数量
                omsSaleOrdersDetail.setOmsOrderCode(ArrMap.get("OrderNumber").toString());//新蛋订单编号
                omsSaleOrdersDetail.setOmsGoodsUnit("PCS");//
                omsSaleOrders.setOmsRightStatus("E");
                omsSaleOrdersDetailList.add(omsSaleOrdersDetail);
            }
        }
        if (confirmStatus.equals("Y")){//判断开启默认推送的账号

            LambdaQueryWrapper<OmsEcommerceAccount> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OmsEcommerceAccount::getOmsEcommerceCode,omsPlatformCode).eq(OmsEcommerceAccount::getConfirmStatus,"Y");
            try{
                OmsEcommerceAccount one = omsEcommerceAccountService.getOne(wrapper);
                if (one!=null){
                    omsSaleOrders.setOmsRightStatus("Y");
                }
            }catch (Exception e){

            }
        }
        if (state.equals("0")){
            omsSaleOrdersService.saveMain(omsSaleOrders,omsSaleOrdersDetailList);
        }else{
            LambdaQueryWrapper<OmsEcommerceAccount> wrapperAccount = new LambdaQueryWrapper<>();
            wrapperAccount.eq(OmsEcommerceAccount::getOmsEcommerceCode,omsPlatformCode);//查询账号
            OmsEcommerceAccount one = omsEcommerceAccountService.getOne(wrapperAccount);

            LambdaQueryWrapper<OmsSaleOrders> saleOrders = new LambdaQueryWrapper<>();
            saleOrders.eq(OmsSaleOrders::getOmsPlatformCode,one.getOmsEcommerceCode());//查询账号
            OmsSaleOrders one2 = omsSaleOrdersService.getOne(saleOrders);
            if (one.getConfirmStatus().equals("N")){
                omsSaleOrders.setOmsRightStatus("E");
                omsSaleOrders.setId(one2.getId());
            }else{
                omsSaleOrders.setOmsRightStatus("Y");
                omsSaleOrders.setId(one2.getId());
            }
            omsSaleOrdersService.updateMain(omsSaleOrders,omsSaleOrdersDetailList);
        }
    }

}
