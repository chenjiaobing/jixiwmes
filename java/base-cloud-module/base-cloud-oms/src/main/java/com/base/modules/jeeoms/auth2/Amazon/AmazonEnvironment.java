package com.base.modules.jeeoms.auth2.Amazon;

import lombok.Data;

/**
 * @program: eBey-demo
 * @description eBay 信息
 * @author: HuGoldWater
 * @create: 2019-08-01 16:44
 **/
@Data
public class AmazonEnvironment {
    // ebay
    private  String appId;
    private  String certId;
    private  String devId;
    private  String ruName;
    private  String tokenUrl;
    // Amazon
    private  String state;        //应用程序生成的状态值。应用程序使用此值来维护此请求和响应之间的状态
    private  String redirect_uri;  //OAuth 重定向 URI
    private  String applicationId;    // 应用程序标识
    private  String authorizeUrl; // 获取token接口
    private  String grantType;
    private  String clientId;
    private  String clientSecret;
    private  String code;

}
