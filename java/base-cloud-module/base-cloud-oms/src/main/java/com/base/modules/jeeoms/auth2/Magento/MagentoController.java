package com.base.modules.jeeoms.auth2.Magento;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.jeeoms.auth2.Walmart.model.OAuthResponse;
import com.base.modules.jeeoms.entity.OmsEcommerceAccount;
import com.base.modules.jeeoms.entity.OmsOrderdownloadLog;
import com.base.modules.jeeoms.service.IOmsEcommerceAccountService;
import com.base.modules.jeeoms.service.IOmsOrderdownloadLogService;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;


@EnableScheduling
@Component
@RestController
@RequestMapping("/jeeoms/magento")
public class MagentoController {

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private IOmsEcommerceAccountService omsEcommerceAccountService;

    @Autowired
    private IOmsOrderdownloadLogService omsOrderdownloadLogService;


    /**
     * 获取授权url地址
     *
     * @return
     */
    @GetMapping("getAuthUrl")
    public Result<?> queryPageList(
            @RequestParam(name="account", required = true) String account,
                                   HttpServletRequest req) {
        OAuth2Api oauth2Api = new OAuth2Api();
        QueryWrapper<OmsEcommerceAccount> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OmsEcommerceAccount::getOmsEcommerceCode,account);
        List<OmsEcommerceAccount> list = omsEcommerceAccountService.list(queryWrapper);
        OmsEcommerceAccount omsEcommerceAccount;
        if (CollectionUtil.isNotEmpty(list)){
            omsEcommerceAccount = list.get(0);
        }else {
            return Result.error(account+"暂不存在系统");
        }
        MagentoEnvironment magentoEnvironment = new MagentoEnvironment();
        magentoEnvironment.setAuthorizeUrl(omsEcommerceAccount.getAuthorizeUrl());
        magentoEnvironment.setRuName(omsEcommerceAccount.getRuname());


        String authorization_url = oauth2Api.generateUserAuthorizationUrl(magentoEnvironment, Optional.empty());

        System.out.println("地址拼接获取code"+authorization_url);
        return Result.OK(authorization_url);
    }



    /**
     * 根据授权url地址响应的code，去eBay获取token
     *
     * @param
     * @return
     * @throws IOException
     */
//    @RequestMapping("getToken/{appid}")
//    @RequestMapping("getToken/{appid}")
//    @ResponseBody
//    public JSONObject getToken(("appid") final String appid,@RequestBody HttpServletRequest request) throws IOException {



        @RequestMapping("getToken")
        @ResponseBody
        public Result<?> getToken(@RequestBody MagentoEnvironment environment) throws IOException {
        String code = environment.getCode();
        System.out.println("---code---:"+code);
        OAuth2Api oauth2Api = new OAuth2Api();
        MagentoEnvironment magentoEnvironment = new MagentoEnvironment();
        QueryWrapper<OmsEcommerceAccount> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OmsEcommerceAccount::getAppid,environment.getAppId());
        List<OmsEcommerceAccount> list = omsEcommerceAccountService.list(queryWrapper);
        if(CollectionUtil.isEmpty(list)){
            return Result.error("未查询到账号信息，请确认");
        }
        OmsEcommerceAccount omsEcommerceAccount = list.get(0);
            magentoEnvironment.setAppId(environment.getAppId());
            magentoEnvironment.setCertId(environment.getCertId());
            magentoEnvironment.setRuName(environment.getRuName());//"https://baidu.com"
            magentoEnvironment.setAuthorizeUrl(omsEcommerceAccount.getAuthorizeUrl());//沙箱地址重定向url "https://auth.sandbox.ebay.com/oauth2/authorize"
            magentoEnvironment.setTokenUrl(omsEcommerceAccount.getTokenUrl());//沙箱重定向url  "https://api.sandbox.ebay.com/identity/v1/oauth2/token"
        OAuthResponse oauth2Response = oauth2Api.exchangeCodeForAccessToken(magentoEnvironment, code);
//        omsEcommerceAccount.setOmsQuery1(oauth2Response.getAccessToken().get().getToken());
//        omsEcommerceAccount.setOmsQuery2(DateUtils.date2Str(oauth2Response.getAccessToken().get().getExpiresOn(),DateUtils.time_sdf.get()) );
//        omsEcommerceAccountService.updateById(omsEcommerceAccount);
//        redisUtil.set("ebaytoken:"+omsEcommerceAccount.getAppid(),oauth2Response.getAccessToken().get().getToken());
//        //拉取订单
//        System.out.println("---AppID"+eBayEnvironment.getAppId()+"1111"+oauth2Response.getAccessToken().toString());
//        getOrders(eBayEnvironment.getAppId(),oauth2Response.getAccessToken().toString());
        return Result.OK(oauth2Response);
    }

    /**
     * 根据刷新令牌中的token去获取新的token  定时任务中刷新
     * @param token
     * @return
     * @throws IOException
     */
    @PostMapping(value = "refreshToken", produces = {"application/json"})
//    @Scheduled(cron = "* * 0/2 * * ? ")
    public Mono<OAuthResponse> refreshToken(@RequestParam(name="appid", required = false) String appid ,
                                            @RequestParam(name="token", required =false) String token    ) throws IOException {
        OAuth2Api oauth2Api = new OAuth2Api();
        List<String> scopeList = new ArrayList<>();
        scopeList.add("https://api.ebay.com/oauth/api_scope");
        scopeList.add("https://api.ebay.com/oauth/api_scope/sell.finances");
        scopeList.add("https://api.ebay.com/oauth/api_scope/sell.fulfillment");
        scopeList.add("https://api.ebay.com/oauth/api_scope/sell.fulfillment.readonly");
        MagentoEnvironment eBayEnvironment = new MagentoEnvironment();
        QueryWrapper<OmsEcommerceAccount> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OmsEcommerceAccount::getAppid,appid);
        List<OmsEcommerceAccount> list = omsEcommerceAccountService.list(queryWrapper);
        OmsEcommerceAccount omsEcommerceAccount = list.get(0);
        eBayEnvironment.setAppId(omsEcommerceAccount.getAppid());
        eBayEnvironment.setCertId(omsEcommerceAccount.getCertid());
        eBayEnvironment.setDevId(omsEcommerceAccount.getDevid());
        eBayEnvironment.setRuName(omsEcommerceAccount.getRuname());
        eBayEnvironment.setAuthorizeUrl(omsEcommerceAccount.getAuthorizeUrl());//https://auth.sandbox.ebay.com/oauth2/authorize"
        eBayEnvironment.setTokenUrl(omsEcommerceAccount.getTokenUrl());//"https://api.sandbox.ebay.com/identity/v1/oauth2/token"
        OAuthResponse oAuthResponse = oauth2Api.refreshToken(eBayEnvironment, scopeList, token);
        omsEcommerceAccount.setOmsQuery1(oAuthResponse.getAccessToken().get().getToken());
        omsEcommerceAccount.setOmsQuery2(DateUtils.date2Str(oAuthResponse.getAccessToken().get().getExpiresOn(),DateUtils.time_sdf.get()) );
        omsEcommerceAccountService.updateById(omsEcommerceAccount);
        redisUtil.set("ebaytoken:"+omsEcommerceAccount.getAppid(),oAuthResponse.getAccessToken().get().getToken());
       return Mono.just(oauth2Api.refreshToken(eBayEnvironment, scopeList, token));
    }

    /**
     * 根据token获取订单数据
     *
     * @param //token
     * @return
     * @throws IOException
     */
    @PostMapping(value = "getOrders", produces = {"application/json"})
    public Mono<String> getOrders( @RequestParam(name="appid", required = true) String appid ,
                                   @RequestParam(name="token", required = true) String token) throws IOException {
        String orders = "";
        String next = "";
        String OmsPlatformType ="";
        String OmsPlatformCode ="";
        String OmsSuplyCode = "";
        String entity = "";

        QueryWrapper<OmsEcommerceAccount> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OmsEcommerceAccount::getAppid,appid);
        List<OmsEcommerceAccount> list = omsEcommerceAccountService.list(queryWrapper);
        if(CollectionUtil.isEmpty(list)){
            return Mono.empty();
        }

        OmsEcommerceAccount omsEcommerceAccount = list.get(0);
        OmsPlatformType =omsEcommerceAccount.getOmsPlatformType();
        OmsPlatformCode =omsEcommerceAccount.getOmsEcommerceCode();
        OmsSuplyCode =omsEcommerceAccount.getOmsSuplyCode();
        String url =  omsEcommerceAccount.getUrlTermp();
        entity = getdata("v^1.1#i^1#I^3#p^3#f^0#r^1#t^Ul4xMF8wOkY5NDhDMzc5NEJDMzQyRUQ5NjNBNkZGRUU0RDRGMjJBXzNfMSNFXjEyODQ=","https://api.ebay.com/sell/fulfillment/v1/order");
        System.out.println("------>"+entity);
        System.out.println("------>"+JSON.toJSONString(entity));
        JSONObject jsonObject = JSONObject.parseObject(entity);


        orders=jsonObject.get("orders").toString();//获取response
        next = jsonObject.get("next").toString();//获取response
        OmsOrderdownloadLog orderdownloadLog = new OmsOrderdownloadLog();
        orderdownloadLog.setOmsPlatformType(OmsPlatformType );
        orderdownloadLog.setOmsPlatformCode( OmsPlatformCode );
        orderdownloadLog.setOmsSuplyCode( OmsSuplyCode );
        orderdownloadLog.setOmsDownloadContent(orders);
        orderdownloadLog.setOmsCovertStatus("NO");
        omsOrderdownloadLogService.save(orderdownloadLog);

        for (int i = 0; i < 9999; i++) {
            if(StringUtil.isNotEmpty(next)){
                String s =  getdata(token, next);
                jsonObject = JSONObject.parseObject(s);
                orders=jsonObject.get("orders").toString();//获取response
                next = jsonObject.get("next").toString();//获取response
                orderdownloadLog = new OmsOrderdownloadLog();
                orderdownloadLog.setOmsPlatformType(OmsPlatformType );
                orderdownloadLog.setOmsPlatformCode( OmsPlatformCode );
                orderdownloadLog.setOmsSuplyCode( OmsSuplyCode );
                orderdownloadLog.setOmsDownloadContent(orders);
                orderdownloadLog.setOmsCovertStatus("NO");
                omsOrderdownloadLogService.save(orderdownloadLog);
            }else{
                break;
            }

        }
        return Mono.just("成功");
    }
 private String getdata(String token,String url) throws IOException {
        String res = "";

     OkHttpClient okHttpClient = new OkHttpClient();
     String[] split = token.split("~");

     SimpleDateFormat sdFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
     Date nowTime = new Date();
     String now = sdFormatter.format(nowTime);

     Integer limit=10;
     Integer offset=0;
//     String  fieter="FilterField";
//     String orderIds="325";
//     String fieldGroups="1";
     String  urltermp=url;
     System.out.println("ebay地址"+urltermp);
     StringBuilder requestData = new StringBuilder();
     requestData.append(String.format("total=%s",256)).append("&"); //总条数
     requestData.append(String.format("next=%s",1)).append("&"); //下一页
     requestData.append(String.format("prev=%s",2)).append("&"); //上一页

//     RequestBody requestBody = RequestBody.create(MediaType.parse("application/x-www-form-urlencoded"), requestData.toString());

     Request request = new Request.Builder().url(urltermp)
             .header("Content-Type","application/json")
             .header("Authorization", "Bearer " + token)
//             .header("orderIds","orderIds"+orderIds)
             .header("limit",String.valueOf(limit))
             .header("offset",String.valueOf(offset))
//             .header("fieter",fieter)
             .get()
             .build();
     System.out.println("----->"+request);
     Response response = okHttpClient.newCall(request).execute();
     System.out.println("resp"+response);
     String entity = response.toString();

        return  entity;
 }


    @PostMapping(value = "getPayouts", produces = {"application/json"})
    public Mono<String> getPayouts( @RequestParam(name="appid", required = true) String appid ,
                                    @RequestParam(name="token", required = true) String token ) throws IOException {
        final OkHttpClient okHttpClient = new OkHttpClient();
        final Request request = new Request.Builder()
                .url("https://api.ebay.com/sell/fulfillment/v1/order")
                .get()
                .addHeader("Authorization", "Bearer " +JSONObject.parseObject(token).getString("token"))
                .build();
        final Response response = okHttpClient.newCall(request).execute();
        return Mono.just(response.body().string());
    }
}
