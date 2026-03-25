package com.base.modules.wms.busi.controller;

import cn.hutool.core.codec.Base64;

import cn.hutool.http.HttpUtil;
import com.base.common.aspect.annotation.AutoLog;
import com.alibaba.fastjson.JSONObject;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

import static com.base.common.constant.CommonConstantBDT.*;

/**
 * @Description: 获取bdt接口codetoken
 * @Author: base-boot
 * @Date:   2022-06-27
 * @Version: V1.0
 */
@Api(tags="获取bdttoken接口")
@RestController
@RequestMapping("/busi/getCodeController")
@Slf4j
public class getCodeController {
    //第三方验证账号
    public static  String CLIENT_ID="service-wms-prod#10001";
    //第三方验证密码
    public static  String CLIENT_SECRET="prod-secret";
    public static  String token;

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ISysDictService sysDictService;
    private static  String getBasicAuthHeader(){
        String auth = CLIENT_ID + ":" + CLIENT_SECRET;
        byte[] encodedAuth = Base64.encode(auth).getBytes();
        String authHeader = "Basic " + new String(encodedAuth);
        System.out.println("authHeader: " + authHeader);
        return authHeader;
    }
    @GetMapping("/code")
    @AutoLog(value = "code")
    @ApiOperation(value="code", notes="code")
    @Transactional
    public JSONObject code(String code, String state){
        String textByCode = sysDictService.getTextByCode(BDT_API_IP, IP);
        String url2  = sysDictService.getTextByCode(BDT_API_IP, URL2);
        String url=textByCode+"/api/uaa/oauth/token";
        //回调地址
        if(StringUtil.isEmpty(url2)){
            url2="http://110.41.168.57:9999/busi/getCodeController/code";
        }
        Map paramMap=new HashMap<>();
        String Authorization=getBasicAuthHeader();
        paramMap.put("state", state);
        paramMap.put("code", code);
        paramMap.put("scope", "server");
        paramMap.put("redirect_uri",url2);
        paramMap.put("grant_type", "authorization_code");
        String result= HttpUtil.createPost(url).form(paramMap).header("Authorization",Authorization).execute().body();
        JSONObject jsonObject = JSONObject.parseObject(result);
        //拿到toekn
        String accessToken = jsonObject.getString("access_token");
        //将token存入
        redisUtil.set("accessToken","Bearere"+accessToken);
        return jsonObject;
    }

}
