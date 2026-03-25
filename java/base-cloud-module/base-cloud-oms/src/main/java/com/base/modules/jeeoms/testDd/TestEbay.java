package com.base.modules.jeeoms.testDd;

import com.ebay.sdk.ApiAccount;
import com.ebay.sdk.ApiContext;
import com.ebay.sdk.call.FetchTokenCall;
import com.ebay.sdk.call.GetOrdersCall;
import com.ebay.sdk.call.GetSessionIDCall;
import com.ebay.soap.eBLBaseComponents.OrderStatusCodeType;
import com.ebay.soap.eBLBaseComponents.OrderType;
import com.ebay.soap.eBLBaseComponents.SiteCodeType;
import com.ebay.soap.eBLBaseComponents.TradingRoleCodeType;
import org.junit.Test;

/**
 * @Description: TODO
 * @author: scott
 * @date: 2022年04月16日 15:37
 */

public class TestEbay {

    //1.返回审核地址
    @Test
    public void test1()  {
        String httpiddr = httpiddr();
        System.out.println("地址是："+httpiddr);


        //mvn install:install-file -DgroupId=com.ebaycalls    -DartifactId=ebaycalls  -Dversion=1.0  -Dpackaging=jar  -Dfile=D:\zhaodui\workplace\ruibo-wl\java\base-cloud-module\base-cloud-oms\src\main\resources\ebaycalls.jar
        //https://signin.sandbox.ebay.com/ws/eBayISAPI.dll?SignIn&runame=tong_lee-tonglee-sha-SBX-izutxs&SessID=RPUFAA**fbb22cf41810a121cad5b066ffff4479
        //https://signin.sandbox.ebay.com/ws/eBayISAPI.dll?SignIn&runame=tong_lee-tonglee-sha-SBX-izutxs&SessID=RPUFAA**fbb22cf41810a121cad5b066ffff4479
    }

    //2.获取token
    @Test
    public void test2()  {
        String appid="tonglee-sha-SBX-6e7c1b254-7b73335f";
        String devid="25719d2a-5f04-4b3e-9f84-afccbf0d040c";
        String certid="SBX-e7c1b254f32a-c3f0-4781-96d3-76ac";
        String runame="tong_lee-tonglee-sha-SBX-izutxs";
        String sessionId = "RPUFAA**142f64cc1820ac70ffe482d6ffffa9d7";
        String token = GetUserTokenBySessionId(sessionId, appid, devid, certid);
        //AgAAAA**AQAAAA**aAAAAA**98zQYg**nY+sHZ2PrBmdj6wVnY+sEZ2PrA2dj6wFk4aiD5aCowudj6x9nY+seQ**RPUFAA**AAMAAA**p8cfuKS8X9gu9RaR5/AQXYcQe/dMWkP1Q4nN694Vp9ElJhe288kUXIcYvLUEYmlpjBGQxsDZZ4kWx+AFBqB1IX4qWV6GgyuI2GnISNJcN5S2X34ycIwXbJQoyXut/zugCOIqsi6EB3d7NOseChhRhFQrQc5Q+hSCC3HLe5JEs+YWtr8Ywzq+gtBUdjvDSl44f/CcYmg02UnULl5yKlb9HgQlaT6r1cB+qmLLSQZ2039p+boPItN9MtBrXMyust9TVNVsJUriyDKAY7/HKIDeTm5UsdYkf+RwqESPEJ52fX91m3gd51vWSG1rnZ1GmT5ZY+61qoCqCs2h773sjmrxN35zdV+pcRo/PSt9sfRXjehRBdy5bZiljfO0kt1P1xsmEAJBFDALOb0qChPPFpL9K0V2NInn4ITZDLF/S8NC+YhPmiW4Q7YOOoNVBjA941FtgqGZFbjiwGgA/rZrcZSpViY6wj8sWUfivH1aMJEJcAHnU6I6ct7SiIEONJKrD7fp8lOjpW13VVEgKxhC267qdmEUpFtZbCPs6hceEJIBE76bKkC68Sc9LRr/2Jlpn7ps6zn1dXixkctg9F0M4tcBKKGoq5yLqdIuh2H9LS4pvTP2nVNUC9UtO/fDVzywis6H0oWDXzHtO7uJl1NXnzvBzMji1xfkQ1Aggp2aolSq7WgaKvblwzqapXB/uA5d4SNWFYGFIMixFiEfu+fsoNNYXdLHdPaOBxxIXmiGrc9yvubCuD6nAQGqxF1WCvZVOwwz
        System.out.println(token);
    }

    //3.测试拉单
    @Test
    public void test3()  {
        String appid="tonglee-sha-SBX-6e7c1b254-7b73335f";
        String devid="25719d2a-5f04-4b3e-9f84-afccbf0d040c";
        String certid="SBX-e7c1b254f32a-c3f0-4781-96d3-76ac";
        String token = "AgAAAA**AQAAAA**aAAAAA**98zQYg**nY+sHZ2PrBmdj6wVnY+sEZ2PrA2dj6wFk4aiD5aCowudj6x9nY+seQ**RPUFAA**AAMAAA**p8cfuKS8X9gu9RaR5/AQXYcQe/dMWkP1Q4nN694Vp9ElJhe288kUXIcYvLUEYmlpjBGQxsDZZ4kWx+AFBqB1IX4qWV6GgyuI2GnISNJcN5S2X34ycIwXbJQoyXut/zugCOIqsi6EB3d7NOseChhRhFQrQc5Q+hSCC3HLe5JEs+YWtr8Ywzq+gtBUdjvDSl44f/CcYmg02UnULl5yKlb9HgQlaT6r1cB+qmLLSQZ2039p+boPItN9MtBrXMyust9TVNVsJUriyDKAY7/HKIDeTm5UsdYkf+RwqESPEJ52fX91m3gd51vWSG1rnZ1GmT5ZY+61qoCqCs2h773sjmrxN35zdV+pcRo/PSt9sfRXjehRBdy5bZiljfO0kt1P1xsmEAJBFDALOb0qChPPFpL9K0V2NInn4ITZDLF/S8NC+YhPmiW4Q7YOOoNVBjA941FtgqGZFbjiwGgA/rZrcZSpViY6wj8sWUfivH1aMJEJcAHnU6I6ct7SiIEONJKrD7fp8lOjpW13VVEgKxhC267qdmEUpFtZbCPs6hceEJIBE76bKkC68Sc9LRr/2Jlpn7ps6zn1dXixkctg9F0M4tcBKKGoq5yLqdIuh2H9LS4pvTP2nVNUC9UtO/fDVzywis6H0oWDXzHtO7uJl1NXnzvBzMji1xfkQ1Aggp2aolSq7WgaKvblwzqapXB/uA5d4SNWFYGFIMixFiEfu+fsoNNYXdLHdPaOBxxIXmiGrc9yvubCuD6nAQGqxF1WCvZVOwwz";
//        String runame="tong_lee-tonglee-sha-SBX-izutxs";

        ApiContext localContext = new ApiContext();
        ApiAccount apiAccount = new ApiAccount();
        apiAccount.setApplication(appid);
        apiAccount.setDeveloper(devid);
        apiAccount.setCertificate(certid);


        localContext.getApiCredential().setApiAccount(apiAccount);
        localContext.setApiServerUrl("https://api.sandbox.ebay.com/wsapi");
        localContext.setTimeout(50000);
        localContext.setSite(SiteCodeType.US);

        //AgAAAA**AQAAAA**aAAAAA**ftLPYg**nY+sHZ2PrBmdj6wVnY+sEZ2PrA2dj6wFk4aiD5aCowudj6x9nY+seQ**RPUFAA**AAMAAA**Qi2xpm5hk4DYFuO09WQtwcUJaFeAHV+AU9eiZxq8uH4ArTCTCIKH8a8LMgL6K9cRRzs20sSsP/CThs8qcOCFQTDBuHFrFIP29lJE3BjMhABfGx0gTzYBbiPP/p39DxcZTJUTIbqcHo4hZuZcy2VDuJvXQCJIwfqn12bg4sJSwOiyBDu8j56klKfEVt9Vk96q85qkA8UnjjS/OV+21pinyJmkC/1uutIbFc6qwHV+uU0RsXVpnMwWsYXJ+r7zP1DxrGHLKL9PheiC5otRmV1BAQRFD1Jmap5n6OLFFQ5+F6IbAcLjaDDMLN48iHSGOV8p6sta8QEuBfw0XbCDXCWmwt1qvABJaKKJGzNHYkZRjVOBvT+sBfNFv7qLS1+Lmtz+RkKcuYcwD2ROoKjvnjmLcNh1ocngEHtAN0hl7TNzfEP2x/B8txqGPawYZFTX88y/HrWNqd94Z7fgtf4p7jJAKbx2jhrfpHvwQknAZHVOLdVgkrXkVZo31SuwLBDLdFxSIWVvIQPLAIfkLZTNVP/QL5HentATp+clGKAd4WzMkUzJPXCK6uD3Rcs++s2Zalf3eQPkb+HQbOjoyHK572qbhXfzGiZ3q26ma71sCp9WGegGwIzkmLW6HT+42G+PahJw0ukCfj0w8zjyyJhigALnI14GaSvJ/Jze5WgWl2A+s2hIEeYYc2h1Kchb/4cZr33O1E8XVtmIjOmQLcBphQr08Lx0DxpspjRxH0ypnBnZnRq8P9TzYkG1Kv5kqfgeQ85r
        localContext.getApiCredential().seteBayToken(token);
        localContext.getApiLogging().setLogSOAPMessages(true);

        GetOrdersCall getOrders = new GetOrdersCall(localContext);
        getOrders.setOrderRole(TradingRoleCodeType.SELLER);
        getOrders.setOrderStatus(OrderStatusCodeType.ALL);
        java.util.Calendar calTo = java.util.Calendar.getInstance();
        java.util.Calendar calFrom = (java.util.Calendar) calTo.clone();
        calFrom.add(java.util.Calendar.DATE, -1);//设置你要获取订单的时间，这个具体的可以参考api信息
        getOrders.setCreateTimeFrom(calFrom);
        getOrders.setCreateTimeTo(calTo);
        OrderType[] orders = new OrderType[10];
        try {
            orders = getOrders.getOrders();
        } catch (Exception e) {
            e.printStackTrace();
        }
        for (OrderType order : orders) {
            System.out.println(order+"--------------------");
        }
    }

        //返回审核地址
    public String httpiddr(){
        //自己测试
        /*String appid="tonglee-sha-SBX-6e7c1b254-7b73335f";
        String devid="25719d2a-5f04-4b3e-9f84-afccbf0d040c";
        String certid="SBX-e7c1b254f32a-c3f0-4781-96d3-76ac";
        String runame="tong_lee-tonglee-sha-SBX-izutxs";*/

        //客户提供
        String appid="Trademax-MegaAuto-SBX-42eb84eea-568b8e80";
        String devid="a0564d26-6fb4-44b9-a034-dcbc2fb5006c";
        String certid="SBX-2eb84eea01c0-0b06-499b-9ac9-2550";
        String runame="Trademax_Intern-Trademax-MegaAu-blfzbxdg";

        ApiContext localContext = new ApiContext();
        ApiAccount apiAccount = new ApiAccount();
        apiAccount.setApplication(appid);
        apiAccount.setDeveloper(devid);
        apiAccount.setCertificate(certid);

        localContext.getApiCredential().setApiAccount(apiAccount);
        localContext.setApiServerUrl("https://api.sandbox.ebay.com/wsapi");
        localContext.setTimeout(50000);
        localContext.setSite(SiteCodeType.US);
        GetSessionIDCall apiCall = new GetSessionIDCall(localContext);
        //在getuserToken中查询
        apiCall.setRuName(runame);
        String sessionId = null;
        try {
            sessionId = apiCall.getSessionID();
        } catch (Exception e) {
            e.printStackTrace();
        }
        String aaa= "https://signin.sandbox.ebay.com/ws/eBayISAPI.dll?SignIn&runame="+runame+"&SessID=" + sessionId;
        return aaa;
    }



    //获取token
    public static String GetUserTokenBySessionId (String sessionId,String appid,String devid,String certid) {
        ApiContext localContext = new ApiContext();

        ApiAccount apiAccount = new ApiAccount();
        apiAccount.setApplication(appid);
        apiAccount.setDeveloper(devid);
        apiAccount.setCertificate(certid);
        localContext.getApiCredential().setApiAccount(apiAccount);
        localContext.setApiServerUrl("https://api.sandbox.ebay.com/wsapi");

        localContext.setTimeout(50000);
        localContext.setSite(SiteCodeType.US);
        FetchTokenCall apiCall = new FetchTokenCall(localContext);
        apiCall.setSessionID(sessionId);
        try {
            String token = apiCall.fetchToken();
            return token;
        }catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
