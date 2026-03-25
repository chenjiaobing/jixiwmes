package com.base.modules.jeeoms.util.orderPull;


import com.base.modules.jeeoms.util.ApiContextDto;
import com.ebay.sdk.ApiAccount;
import com.ebay.sdk.ApiContext;
import com.ebay.sdk.call.FetchTokenCall;
import com.ebay.sdk.call.GetOrdersCall;
import com.ebay.sdk.call.GetSessionIDCall;
import com.ebay.soap.eBLBaseComponents.OrderStatusCodeType;
import com.ebay.soap.eBLBaseComponents.OrderType;
import com.ebay.soap.eBLBaseComponents.SiteCodeType;
import com.ebay.soap.eBLBaseComponents.TradingRoleCodeType;

import java.util.HashMap;
import java.util.Map;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年07月14日 16:49
 */
public class EbayUtil {

    String appid="tonglee-sha-SBX-6e7c1b254-7b73335f";
    String devid="25719d2a-5f04-4b3e-9f84-afccbf0d040c";
    String certid="SBX-e7c1b254f32a-c3f0-4781-96d3-76ac";
    String runame="tong_lee-tonglee-sha-SBX-izutxs";
    String environmenturl="https://api.sandbox.ebay.com/wsapi";
    String prefixUrl="https://signin.sandbox.ebay.com/ws/eBayISAPI.dll?SignIn&runame=";
    String middleUrl = "&SessID=";

    //返回审核地址,返回的地址需要在页面手工审核
    public static Map<String, Object> httpiddr(ApiContext localContext) {

        GetSessionIDCall apiCall = new GetSessionIDCall(localContext);
        //在getuserToken中查询
        apiCall.setRuName(localContext.getRuName());
        String sessionId = null;
        try {
            sessionId = apiCall.getSessionID();
        } catch (Exception e) {
            e.printStackTrace();
        }
        String aaa= "https://signin.sandbox.ebay.com/ws/eBayISAPI.dll?SignIn&runame="+localContext.getRuName()+"&SessID=" + sessionId;
        Map<String, Object> map = new HashMap<>();
        map.put("returnUrl",aaa);
        map.put("sessionId",sessionId);
        return map;
    }


    //获取token之后调取接口用
    public static String GetUserTokenBySessionId(ApiContextDto apiContext) {
        FetchTokenCall apiCall = new FetchTokenCall(apiContext);
        apiCall.setSessionID(apiContext.getSessionId());
        try {
            String token = apiCall.fetchToken();
            return token;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    //获取token之后调取接口用
    public static OrderType[] GetOrders(ApiContextDto localContext) {

        GetOrdersCall getOrders = new GetOrdersCall(localContext);
        getOrders.setOrderRole(TradingRoleCodeType.SELLER);
        getOrders.setOrderStatus(OrderStatusCodeType.ALL);
        java.util.Calendar calTo = java.util.Calendar.getInstance();
        java.util.Calendar calFrom = (java.util.Calendar) calTo.clone();
        calFrom.add(java.util.Calendar.DATE, -1);//设置你要获取订单的时间，这个具体的可以参考api信息
        getOrders.setCreateTimeFrom(calFrom);
        getOrders.setCreateTimeTo(calTo);
        OrderType[] orders = null;
        try {
            orders = getOrders.getOrders();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orders;
    }


    public static ApiContextDto apiContext(String sessionId, String appid, String devid, String certid,
                                           String runame, String environmenturl, String prefixUrl, String middle) {
        ApiContextDto localContext = new ApiContextDto();
        localContext.setApiServerUrl(environmenturl);
        localContext.setTimeout(50000);
        localContext.setRuName(runame);
        localContext.setSite(SiteCodeType.US);
        localContext.setSessionId(sessionId);
        localContext.setPrefixUrl(prefixUrl);
        localContext.setMiddleUrl(middle);
        ApiAccount apiAccount = new ApiAccount();
        apiAccount.setApplication(appid);
        apiAccount.setDeveloper(devid);
        apiAccount.setCertificate(certid);
        localContext.getApiCredential().setApiAccount(apiAccount);
        return localContext;
    }
}
