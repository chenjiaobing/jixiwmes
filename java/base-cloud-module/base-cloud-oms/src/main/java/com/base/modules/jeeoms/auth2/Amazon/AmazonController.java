package com.base.modules.jeeoms.auth2.Amazon;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.util.DateUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.jeeoms.auth2.ebay.model.OAuthResponse;
import com.base.modules.jeeoms.entity.OmsEcommerceAccount;
import com.base.modules.jeeoms.entity.OmsOrderdownloadLog;
import com.base.modules.jeeoms.service.IOmsEcommerceAccountService;
import com.base.modules.jeeoms.service.IOmsOrderdownloadLogService;
import com.base.modules.jeeoms.util.ProductionOrTestUrl;
import com.base.modules.jeeoms.util.orderConvert.NeweegOrderConvert;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/jeeoms/amazon")
public class AmazonController {

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private IOmsEcommerceAccountService omsEcommerceAccountService;
    @Autowired
    private IOmsOrderdownloadLogService loadLogService;
    @Autowired
    private NeweegOrderConvert neweegOrderConvert;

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


        AmazonEnvironment amazonEnvironment = new AmazonEnvironment();
        amazonEnvironment.setAuthorizeUrl(omsEcommerceAccount.getAuthorizeUrl());
        amazonEnvironment.setClientId(omsEcommerceAccount.getClientId());
        amazonEnvironment.setRuName(omsEcommerceAccount.getRuname());
        amazonEnvironment.setAuthorizeUrl("https://www.amazon.com/ap/oa");
//        try{
//            String toekn = redisUtil.get("amazontoken:"+ account).toString();
//            if(StringUtil.isNotEmpty(toekn)){
//                //拉取订单
//                Result<?> orders = getOrders(account, toekn);
//                return Result.OK(orders);
//            }
//        }catch (Exception E){
//            E.printStackTrace();
//        }

        String authorization_url = oauth2Api.generateUserAuthorizationUrl(amazonEnvironment, Optional.empty());
        System.out.println("ssssssssssssss"+authorization_url);
        return Result.OK(authorization_url);
    }

    /**
     * 根据授权url地址响应的code，去eBay获取token
     *
     * @param
     * @return
     * @throws IOException
     */
    @RequestMapping("getToken")
    @ResponseBody
    public Result<?> getToken(@RequestBody AmazonEnvironment environment) throws IOException {
        String code = environment.getCode();
        OAuth2Api oauth2Api = new OAuth2Api();
        AmazonEnvironment amazonEnvironment = new AmazonEnvironment();
        QueryWrapper<OmsEcommerceAccount> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OmsEcommerceAccount::getAppid,environment.getAppId());
        List<OmsEcommerceAccount> list = omsEcommerceAccountService.list(queryWrapper);
        if(CollectionUtil.isEmpty(list)){
            return Result.error("未查询到账号信息，请确认");
        }
        //取出密钥信息
        OmsEcommerceAccount omsEcommerceAccount = list.get(0);
        amazonEnvironment.setClientId(omsEcommerceAccount.getClientId()); // App ID (Client ID)
        amazonEnvironment.setClientSecret(omsEcommerceAccount.getClientSecret()); // Cert ID (Client Secret)
        amazonEnvironment.setRuName(omsEcommerceAccount.getRuname());

        ///获取请求地址
        String Url = ProductionOrTestUrl.ProductionOrTest("Amazon", "AMAZON_TOKEN_URL");
        amazonEnvironment.setTokenUrl(Url);//token接口
        OAuthResponse oauth2Response = oauth2Api.exchangeCodeForAccessToken(amazonEnvironment, code);
        System.out.println("sssssss"+oauth2Response);



        String AccessToken = oauth2Response.getAccessToken().get().getToken(); // token
        Date AccessTokenexpires = oauth2Response.getAccessToken().get().getExpiresOn(); // token过期时间
        String s = DateUtils.date2Str(AccessTokenexpires, DateUtils.time_sdf.get());
        omsEcommerceAccount.setOmsQuery1(AccessToken);
        omsEcommerceAccount.setOmsQuery2(s);
//        omsEcommerceAccount.setOmsQuery3(Ref);

        omsEcommerceAccount.setOmsQuery1(oauth2Response.getAccessToken().get().getToken());
        omsEcommerceAccount.setOmsQuery2(DateUtils.date2Str(oauth2Response.getAccessToken().get().getExpiresOn(),DateUtils.time_sdf.get()) );
        omsEcommerceAccountService.updateById(omsEcommerceAccount);

        //保存token到redis
        redisUtil.set("AmazonToken:"+omsEcommerceAccount.getAppid(),AccessToken);
        System.out.println("---AppID"+amazonEnvironment.getAppId()+"1111"+oauth2Response.getAccessToken().toString());

        // 拉取订单
        getOrders(amazonEnvironment.getAppId(),AccessToken);
        return Result.OK(oauth2Response);
    }

    /**
     * @param token 根据刷新令牌中的token去获取新的token  定时任务中刷新
     * @return
     * @throws IOException
     */
    @PostMapping(value = "refreshToken", produces = {"application/json"})
    public  Result<?> refreshToken(@RequestParam(name="account", required = true) String account ,
                                            @RequestParam(name="token", required = true) String token    ) throws IOException {
        OAuth2Api oauth2Api = new OAuth2Api();
        // 获取账号信息
        QueryWrapper<OmsEcommerceAccount> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OmsEcommerceAccount::getOmsEcommerceCode,account);
        List<OmsEcommerceAccount> list = omsEcommerceAccountService.list(queryWrapper);
        if(CollectionUtil.isEmpty(list)){
            return Result.error("未查询到账号信息，请确认");
        }
        OmsEcommerceAccount omsEcommerceAccount = list.get(0);
        // 拼接平台所需参数
        AmazonEnvironment amazonEnvironment = new AmazonEnvironment();
        amazonEnvironment.setGrantType(omsEcommerceAccount.getRefreshToken());///"refresh_token"
        amazonEnvironment.setClientId(omsEcommerceAccount.getClientId());// "amzn1.application-oa2-client.cb346fe321b64cec994b3e803aca8029"
        amazonEnvironment.setClientSecret(omsEcommerceAccount.getClientSecret());//"33ec2f5f385e4f03b1af4f6a813fe5ffceb155bbd46613b194f5e94d9b61ab42"
        // 平台接口地址
        amazonEnvironment.setTokenUrl(omsEcommerceAccount.getTokenUrl());//"https://api.amazon.com/auth/o2/token"
        // 调用接口方法
        OAuthResponse oAuthResponse = oauth2Api.refreshToken(amazonEnvironment, token);
        // 更新账号token信息
        omsEcommerceAccount.setOmsQuery1(oAuthResponse.getAccessToken().get().getToken());
        omsEcommerceAccount.setOmsQuery2(DateUtils.date2Str(oAuthResponse.getAccessToken().get().getExpiresOn(),DateUtils.time_sdf.get()) );
        omsEcommerceAccountService.updateById(omsEcommerceAccount);
        // token存进redis
        redisUtil.set("amazontoken:"+account,oAuthResponse.getAccessToken().get().getToken());
        return Result.ok(oAuthResponse);
    }



    /** 拉取单据
     * @param
     * @return
     * @throws IOException
     */
    @PostMapping(value = "getOrders", produces = {"application/json"})
    public Result<?> getOrders( @RequestParam(name="appid", required = true) String appid ,
                                @RequestParam(name="token", required = true) String token) throws IOException {
        // 获取电商账号信息
        QueryWrapper<OmsEcommerceAccount> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OmsEcommerceAccount::getAppid,appid);
        OmsEcommerceAccount omsEcommerceAccount = omsEcommerceAccountService.getOne(queryWrapper, false);
        if(omsEcommerceAccount == null){
            return Result.error("查询不到账号信息");
        }

        String Url = ProductionOrTestUrl.ProductionOrTest("Ebay", "AMAZON_APULL_ORDER");// 获取接口地址
        //  拼接拉单参数到url
        StringBuilder sb = new StringBuilder();
        sb.append(Url).append("?");
        sb.append("offset=").append("0").append("&"); // 从第多少单开始
        sb.append("limit=").append("50").append("&"); // 每次获取多少单
        sb.append("fieldGroups=").append("TAX_BREAKDOWN"); // 返回税费明细

        Map map = getdata(token, sb.toString()); // 调用拉单

        Integer code =(Integer) map.get("code"); // 判断拉单是否成功
        String message =(String) map.get("message");
        if(code != 200){
            return Result.error(message);
        }

        String getdata =(String) map.get("responseBody"); // 获取拉单成功数据

        JSONObject jsonObject = JSONObject.parseObject(getdata);
        List<Object> arrayObjects = new ArrayList<>();
        String next = null;
        JSONArray orders = (JSONArray) jsonObject.get("orders"); // 获取订单数组
        arrayObjects.addAll(orders);

        try {
            next = jsonObject.get("next").toString();//获取是否还有下一页订单
        }catch (Exception e){}

        if(StringUtil.isNotEmpty(next)){ // 判断是否还有下一页
            String next2 = next;
            for (int i = 0; i < 9999; i++) { // 循环多次获取订单
                if(StringUtil.isNotEmpty(next2)){ //  // 判断是否还有下一页
                    Map map2 = getdata(token, sb.toString());
                    Integer code2 =(Integer) map2.get("code");
                    String message2 =(String) map2.get("message");
                    if(code2 != 200){
                        return Result.error(message2);
                    }
                    String getdata2 =(String) map.get("responseBody");

                    JSONObject jsonObject2 = JSONObject.parseObject(getdata2);
                    JSONArray orders2 = (JSONArray) jsonObject2.get("orders");
                    arrayObjects.addAll(orders2);
                    try {
                        next2 = jsonObject.get("next").toString();//获取是否还有下一页订单
                    }catch (Exception e){
                        next2 = null;
                    }
                }else {
                    break;
                }
            }
        }
        if(arrayObjects.size() == 0){
            return Result.error("暂无订单可拉取");
        }else {
            // 把获取到的订单每个都保存到数据库
            ArrayList<OmsOrderdownloadLog> omsorderdownloadloglist = new ArrayList<>();
            for (Object arrayObject : arrayObjects) {
                OmsOrderdownloadLog orderdownloadLog = new OmsOrderdownloadLog();
                String s = JSON.toJSONString(arrayObject);
                JSONObject jsonObject1 = JSON.parseObject(s);
                orderdownloadLog.setOmsOrderId(jsonObject1.getString("orderId")); // 订单单号
                orderdownloadLog.setOmsPlatformType(omsEcommerceAccount.getOmsPlatformType()); // 平台类型
                orderdownloadLog.setOmsPlatformCode( omsEcommerceAccount.getOmsEcommerceCode()); // 平台账号
                orderdownloadLog.setOmsSuplyCode(omsEcommerceAccount.getOmsSuplyCode());// 所属供应商
                orderdownloadLog.setOmsDownloadContent(arrayObject.toString()); // 平台订单信息
                orderdownloadLog.setOmsCovertStatus("NO"); // 是否已经转换为系统订单
                QueryWrapper<OmsOrderdownloadLog> omsOrderdownloadLogQueryWrapper = new QueryWrapper<>();
                omsOrderdownloadLogQueryWrapper.lambda().eq(OmsOrderdownloadLog::getOmsOrderId,jsonObject1.getString("orderId"));
                List<OmsOrderdownloadLog> list = omsOrderdownloadLogService.list(omsOrderdownloadLogQueryWrapper);
                if(CollectionUtil.isEmpty(list)){
                    omsorderdownloadloglist.add(orderdownloadLog);
                }
            }
            omsOrderdownloadLogService.saveOrUpdateBatch(omsorderdownloadloglist);
            return Result.OK("拉单成功,单量为：" + arrayObjects.size());
        }
    }


    public Map getdata(String token, String url)  throws IOException {
        Request request = new Request.Builder().url(url)
                .header("Content-Type","application/json")
                .header("Authorization", "Bearer " + token)
                .get()
                .build();
        OkHttpClient okHttpClient = new OkHttpClient();
        Response response = okHttpClient.newCall(request).execute();
        Map<String,Object> map = new HashMap<>();
        map.put("code",response.code());
        if(response.code() == 200){
            String responseBody = response.body().string();  // 将响应体保存到变量中
            map.put("responseBody",responseBody);
        }else {
            map.put("message",response.message());
        }
        return map;
    }

}
