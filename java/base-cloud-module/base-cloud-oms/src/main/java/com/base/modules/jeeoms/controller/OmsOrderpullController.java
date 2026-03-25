package com.base.modules.jeeoms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.constant.CommonConstant;
import com.base.common.util.StringUtil;
import com.base.modules.jeeoms.entity.OmsEcommerceAccount;
import com.base.modules.jeeoms.entity.OmsOrderdownloadLog;
import com.base.modules.jeeoms.service.IOmsEcommerceAccountService;
import com.base.modules.jeeoms.service.IOmsOrderdownloadLogService;
import com.base.modules.jeeoms.util.ApiContextDto;
import com.base.modules.jeeoms.util.orderConvert.NeweegOrderConvert;
import com.base.modules.jeeoms.util.orderPull.AmazonUtil;
import com.base.modules.jeeoms.util.orderPull.EbayUtil;
import com.base.modules.jeeoms.util.orderPull.WalmartUtil;
import com.base.modules.jeeoms.util.voutil.AmazonOrderVO;
import com.ebay.sdk.ApiAccount;
import com.ebay.sdk.ApiContext;
import com.ebay.soap.eBLBaseComponents.OrderType;
import com.ebay.soap.eBLBaseComponents.SiteCodeType;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Api(tags="电商平台订单拉取")
@RestController
@RequestMapping("/jeeoms/omsOrderPull")
@Slf4j
public class OmsOrderpullController {

    @Autowired
    private IOmsOrderdownloadLogService loadLogService;
    @Autowired
    private NeweegOrderConvert neweegOrderConvert;
    @Autowired
    private IOmsEcommerceAccountService omsEcommerceAccountService;
    @Autowired
    private IOmsOrderdownloadLogService omsOrderdownloadLogService;

    @AutoLog(value = "newegg单据拉取")
    @ApiOperation(value = "newegg单据拉取", notes = "newegg单据拉取")
    @Scheduled(cron = "0 0 12 * * ?")
    @GetMapping(value = "/neweggOrdersPull")
    public Result<?> neweggOrdersPull(){
        //获取电商平台账号所配置的多个账号，根据账号进行批量拉单
        LambdaQueryWrapper<OmsEcommerceAccount> wrapperAccount = new LambdaQueryWrapper<>();
        wrapperAccount.eq(OmsEcommerceAccount::getOmsPlatformType,"Newegg").eq(OmsEcommerceAccount::getOmsSuplyCode,"BFH01");
        List<OmsEcommerceAccount> list = omsEcommerceAccountService.list(wrapperAccount);
        for (OmsEcommerceAccount omsEcommerceAccount : list) {
            //Authorization SecretKey不为null
            if(!StringUtil.isEmpty(omsEcommerceAccount.getOmsAppsecret())||!StringUtil.isEmpty(omsEcommerceAccount.getOmsAppkey())){
                String hosturl= "https://api.newegg.com/marketplace";
                //String Authorization= "a919ceb86af74bb8b39bada1ac26a97c";//暂时写死，应从OmsEcommerceAccount里面那用户KEY和密钥
                //String SecretKey= "6785156c-c5ee-4181-b489-99914cb2a7bf";
                String contentType= "application/json";
                String accept= "application/json";
                String operationType="GetOrderInfoRequest";
                String sellerid="";//您在新蛋商城的商家編號
                String version="304";//可用版本號：304、305、306、307、309、310
                String placedOrders = "{\"ResponseDate\":\"01/05/2022 14:16:28\",\"Memo\":\"\",\"IsSuccess\":true,\"OperationType\":\"GetOrderInfoResponse\",\"SellerID\":\"A2EU\",\"ResponseBody\":{\"PageInfo\":{\"TotalCount\":1,\"TotalPageCount\":1,\"PageIndex\":1,\"PageSize\":100},\"OrderInfoList\":[{\"SellerID\":\"A2EU\",\"OrderNumber\":511952652,\"InvoiceNumber\":0,\"OrderDownloaded\":false,\"OrderDate\":\"11/10/2021 19:12:33\",\"OrderStatus\":4,\"OrderStatusDescription\":\"Voided\",\"CustomerName\":\"tesstordend testtordend\",\"CustomerPhoneNumber\":\"523-534-5234\",\"CustomerEmailAddress\":\"cusa.q7zw1u4erbgt9e@marketplace.newegg.com\",\"ShipToAddress1\":\"17708 Rowland St\",\"ShipToAddress2\":\"Test32\",\"ShipToCityName\":\"Rowland Heights\",\"ShipToStateCode\":\"CA\",\"ShipToZipCode\":\"91748-1119\",\"ShipToCountryCode\":\"UNITED STATES\",\"ShipService\":\"Standard Shipping (5-7 business days)\",\"ShipToFirstName\":\"tesstordend\",\"ShipToLastName\":\"testtordend\",\"ShipToCompany\":\"update 0012 test021\",\"OrderItemAmount\":0.02,\"ShippingAmount\":0,\"DiscountAmount\":0,\"RefundAmount\":0,\"OrderTotalAmount\":0.02,\"OrderQty\":2,\"IsAutoVoid\":false,\"SalesChannel\":0,\"FulfillmentOption\":0,\"ItemInfoList\":[{\"SellerPartNumber\":\"TT20-PU-Cloud9\",\"NeweggItemNumber\":\"BL001\",\"MfrPartNumber\":\"27155422019684\",\"UPCCode\":\"\",\"Description\":\"Bath Towel\",\"OrderedQty\":1,\"ShippedQty\":0,\"UnitPrice\":0.01,\"ExtendUnitPrice\":0.01,\"ExtendShippingCharge\":0,\"Status\":3,\"StatusDescription\":\"Cancelled\",\"AutoRegWarranty\":false}],\"PackageInfoList\":[]}]}}";
//                try {
//                    placedOrders = MagentoUtil.getPlacedOrders(hosturl, omsEcommerceAccount.getOmsAppsecret(), omsEcommerceAccount.getOmsAppkey(), contentType, accept,operationType,sellerid,version);
//                } catch (IOException e) {
//                    e.printStackTrace();
//                }
                if (placedOrders!=null||!placedOrders.equals("")){//判断当前账号是否存在订单
                    OmsOrderdownloadLog orderdownloadLog = new OmsOrderdownloadLog();
                    orderdownloadLog.setOmsPlatformType("Newegg");
                    orderdownloadLog.setOmsPlatformCode(omsEcommerceAccount.getOmsEcommerceCode());
                    orderdownloadLog.setOmsDownloadContent(placedOrders);
                    orderdownloadLog.setOmsSuplyCode("BFH01");
                    orderdownloadLog.setOmsCovertStatus("Yes");

                    LambdaQueryWrapper<OmsOrderdownloadLog> orderdownload = new LambdaQueryWrapper<>();
                    orderdownload.eq(OmsOrderdownloadLog::getOmsPlatformCode,omsEcommerceAccount.getOmsEcommerceCode());
                    OmsOrderdownloadLog loadLog = loadLogService.getOne(orderdownload);
                    //
                    if(loadLog==null){
                        loadLogService.save(orderdownloadLog);
                        neweegOrderConvert.neweggOrders(orderdownloadLog.getOmsPlatformCode(),omsEcommerceAccount.getConfirmStatus(), CommonConstant.ORDER_COVERAGE);//传入账号
                    }else {
                        //覆盖
                        orderdownloadLog.setId(loadLog.getId());
                        loadLogService.saveOrUpdate(orderdownloadLog);
                        neweegOrderConvert.neweggOrders(orderdownloadLog.getOmsPlatformCode(),omsEcommerceAccount.getConfirmStatus(),"");//传入账号
                    }

                }
            }
        }
        return Result.OK("拉取成功");
    }
    @AutoLog(value = "ebay地址确认")
    @ApiOperation(value = "ebay地址确认", notes = "ebay地址确认")
    @GetMapping(value = "/ebayAddrConfirm")
    public Result<?> ebayAddrConfirm(@RequestParam(name = "appid")String appid1,@RequestParam(name = "devid")String devid2,@RequestParam(name = "certid") String certid3,@RequestParam(name = "runame")String runame4) {
//        String appid1="Trademax-MegaAuto-SBX-42eb84eea-568b8e80";
//        String devid2="a0564d26-6fb4-44b9-a034-dcbc2fb5006c";
//        String certid3="SBX-2eb84eea01c0-0b06-499b-9ac9-2550";
//        String runame4="Trademax_Intern-Trademax-MegaAu-blfzbxdg";
        String environmenturl5="https://api.sandbox.ebay.com/wsapi";
        String prefixUrl6="https://signin.sandbox.ebay.com/ws/eBayISAPI.dll?SignIn&runame=";
        String middleUrl7 = "&SessID=";
        String serverUrl8="https://api.sandbox.ebay.com/wsapi";

        //获取登陆地址，确认地址
        ApiContext localContext = new ApiContext();
        ApiAccount apiAccount = new ApiAccount();
        apiAccount.setApplication(appid1);
        apiAccount.setDeveloper(devid2);
        apiAccount.setCertificate(certid3);
        localContext.setRuName(runame4);
        localContext.getApiCredential().setApiAccount(apiAccount);
        localContext.setApiServerUrl(serverUrl8);
        localContext.setTimeout(50000);
        localContext.setSite(SiteCodeType.US);
        Map<String, Object> httpiddr = EbayUtil.httpiddr(localContext);
        String returnUrl = (String) httpiddr.get("returnUrl");
        String sessionId = (String) httpiddr.get("sessionId");
        return Result.OK(httpiddr);//
    }

    @AutoLog(value = "ebay订单拉取")
    @ApiOperation(value = "ebay订单拉取", notes = "ebay订单拉取")
    @GetMapping(value = "/ebayOrderPull")
    public Result<?> ebayOrderPull(@RequestParam(name="sessionId",required=true) String sessionId) {
//        String appid1="tonglee-sha-SBX-6e7c1b254-7b73335f";
//        String devid2="25719d2a-5f04-4b3e-9f84-afccbf0d040c";
//        String certid3="SBX-e7c1b254f32a-c3f0-4781-96d3-76ac";
//        String runame4="tong_lee-tonglee-sha-SBX-izutxs";
//        String environmenturl5="https://api.sandbox.ebay.com/wsapi";
//        String prefixUrl6="https://signin.sandbox.ebay.com/ws/eBayISAPI.dll?SignIn&runame=";
//        String middleUrl7 = "&SessID=";
        String serverUrl8="https://api.sandbox.ebay.com/wsapi";
        //获取电商平台账号所配置的多个账号，根据账号进行批量拉单
        LambdaQueryWrapper<OmsEcommerceAccount> wrapperAccount = new LambdaQueryWrapper<>();
        wrapperAccount.eq(OmsEcommerceAccount::getOmsPlatformType,"ebay").eq(OmsEcommerceAccount::getOmsSuplyCode,"BFH01");
        List<OmsEcommerceAccount> list = omsEcommerceAccountService.list(wrapperAccount);
        for (OmsEcommerceAccount omsEcommerceAccount : list) {
            ApiContextDto localContext = new ApiContextDto();
            ApiAccount apiAccount = new ApiAccount();
            apiAccount.setApplication(omsEcommerceAccount.getAppid());
            apiAccount.setDeveloper(omsEcommerceAccount.getDevid());
            apiAccount.setCertificate(omsEcommerceAccount.getCertid());
            localContext.getApiCredential().setApiAccount(apiAccount);
            localContext.setApiServerUrl(serverUrl8);
            localContext.setSessionId(sessionId);
            localContext.setTimeout(50000);
            localContext.setSite(SiteCodeType.US);
            String token = EbayUtil.GetUserTokenBySessionId(localContext);
            if (StringUtil.isNotEmpty(token)){
                localContext.getApiCredential().seteBayToken(token);
                localContext.getApiLogging().setLogSOAPMessages(true);
                OrderType[] orderTypes = EbayUtil.GetOrders(localContext);
                String  ebayorders= com.alibaba.fastjson.JSONObject.toJSONString(orderTypes);
                OmsOrderdownloadLog orderdownloadLog = new OmsOrderdownloadLog();
                orderdownloadLog.setOmsPlatformType("ebay");
                orderdownloadLog.setOmsPlatformCode("ebay");
                orderdownloadLog.setOmsSuplyCode("BH001");
                orderdownloadLog.setOmsDownloadContent(ebayorders);
                orderdownloadLog.setOmsCovertStatus("NO");
                return Result.OK(omsOrderdownloadLogService.save(orderdownloadLog));
            }
        }
        return Result.error("查无订单");
    }


    @AutoLog(value = "walmart单据拉取")
    @ApiOperation(value = "walmart单据拉取", notes = "walmart单据拉取")
    @GetMapping(value = "/walmartOrdersPull")
    public Result<?> walmartOrdersPull() {
//        String clientSecret1 = "ALvGd1F6yofulAQe0wPjaENc6Gs_t4usbMiAcRbxtsoZw-sy6TWan9g3mAH8_Hu7Fa79hXr-RUv9IPTICyXw5ic";
//        String clientId2 = "c9757ba6-268d-4815-8b4a-53dccf0db955";
        String svcName6= "Walmart Marketplace";
        String tokenAPIURL7= "https://sandbox.walmartapis.com/v3/token";
        String grantFeed8= "grant_type=client_credentials&feedType=item";
        String orderAPIURL9= "https://sandbox.walmartapis.com/v3/orders/released";
        LambdaQueryWrapper<OmsEcommerceAccount> wrapperAccount = new LambdaQueryWrapper<>();
        wrapperAccount.eq(OmsEcommerceAccount::getOmsPlatformType,"Walmart").eq(OmsEcommerceAccount::getOmsSuplyCode,"BFH01");
        List<OmsEcommerceAccount> list = omsEcommerceAccountService.list(wrapperAccount);
        for (OmsEcommerceAccount omsEcommerceAccount : list) {
            String token = null;
            try {
                token = WalmartUtil.getToken(omsEcommerceAccount.getClientSecret(), omsEcommerceAccount.getClientId(), tokenAPIURL7, svcName6, grantFeed8);
            } catch (IOException e) {
                e.printStackTrace();
            }
            System.out.println(token);
            String placedOrders = null;
            try {
                placedOrders = WalmartUtil.getPlacedOrders(omsEcommerceAccount.getClientSecret(), omsEcommerceAccount.getClientId(), orderAPIURL9, svcName6, token);
            } catch (IOException e) {
                e.printStackTrace();
            }
//        JSONObject jsonObject = XML.toJSONObject(placedOrders);
//        JSONObject jsonObject1 = WalmartUtil.transToLowerObject(jsonObject);

            OmsOrderdownloadLog orderdownloadLog = new OmsOrderdownloadLog();
            orderdownloadLog.setOmsPlatformType("Walmart");
            orderdownloadLog.setOmsPlatformCode("Walmart123");
            orderdownloadLog.setOmsDownloadContent(placedOrders);
            orderdownloadLog.setOmsCovertStatus("NO");
            orderdownloadLog.setOmsSuplyCode("BH001");//
            omsOrderdownloadLogService.save(orderdownloadLog);
        }
        return Result.OK();
    }

    @AutoLog(value = "amazon单据拉取")
    @ApiOperation(value = "amazon单据拉取", notes = "amazon单据拉取")
    @GetMapping(value = "/amazonOrdersPull")
    public Result<?> amazonOrdersPull() {
        String ROLE_ARN1 = "arn:aws:iam::830009216969:role/SellerPartnerApiRole";
        String APP_CLIENT_ID2 = "amzn1.application-oa2-client.e6b11edd028c46acxxxxxxxxx";
        String APP_CLIENT_SECRET3 = "1da61e15dff9a0775d903ec62ae58a360c1dbc7f1ca0xxxxxxx";
        String REFRESH_TOKEN4="Atzr|IwEBIBmcR1mFuQa1Wrsmwhwe420CQ-KCRuzMQnQHG0MDS1E-SpSwrYwKEWeneYPTRDpo-k6emzGRPxLtZeimyuQ6RnvGuQSyKsvzsZcTsDM-jZJPe9_3ihPWxON15oAoXzva-PYMbXN-CEd4YROn_dhP9u36y5jhzmpO2ovV5w0AYFU9A7-8IyOAh61cdNPX0ULLT8S9r8YD1LmZPATc-WwgkVkDiDnwjfAL_ldmOjvUfS8Y76E1vm0wmMFH9Au5rchcLDG0mhluJghmx6a4FIeNomiFf-fcLtxxxxx";
        String USER_ACCESS_KEY_ID5 = "AKIAWNIMHQKxxxx";
        String USER_SECRET_ACCESS_KEY6 = "TFvcpdabWcDELCvDHUWZuXFAVZfiFpp8nQfxxxx";

        HashMap<String, Object> auth = AmazonUtil.getAuth(ROLE_ARN1, APP_CLIENT_ID2, APP_CLIENT_SECRET3, REFRESH_TOKEN4, USER_ACCESS_KEY_ID5, USER_SECRET_ACCESS_KEY6);
        List<AmazonOrderVO> orders = null;
        try {
            orders = AmazonUtil.getOrders(auth);
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println(orders);
        String  amazonorders= com.alibaba.fastjson.JSONObject.toJSONString(orders);
        OmsOrderdownloadLog orderdownloadLog = new OmsOrderdownloadLog();
        orderdownloadLog.setOmsPlatformType("amazon");
        orderdownloadLog.setOmsPlatformCode("amazon");
        orderdownloadLog.setOmsDownloadContent(amazonorders);
        orderdownloadLog.setOmsCovertStatus("NO");
        orderdownloadLog.setOmsSuplyCode("CS002");
        omsOrderdownloadLogService.save(orderdownloadLog);
        return Result.OK(orders);
    }
    @AutoLog(value = "magento单据拉取")
    @ApiOperation(value = "magento单据拉取", notes = "magento单据拉取")
    @GetMapping(value = "/magentoOrdersPull")
    public Result<?> MagentoOrdersPull() {
        String accessTokenRequestUrl = "http://api.magento.com/oauth/token"; //获取令牌
        String apiUrl = "http://www.magento.com/api/rest"; // magento 接口访问所有URL 都基于 此URL
        String consumerKey = "181e45cab4994828beac851a8ae8d15c";
        String consumerSecret = "p8e-ffsQ76r8pGBqRzt88Gsgyq1ByI3ju_C6";
        //login();
        return Result.OK(null);
    }
}
