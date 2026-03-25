package com.base.modules.jeeoms.auth2.Walmart;

import lombok.Data;

/**
 * @program: eBey-demo
 * @description eBay 信息
 * @author: HuGoldWater
 * @create: 2019-08-01 16:44
 **/
@Data
public class WalmartEnvironment {

    //PRODUCTION("-SBX-d6caa7970-c681a6ab", "SBX-6caa797012c9-4153-439e-9066-a369", "e8e6dcb0-d6b9-483b-ae3a-75b654150c29", "-SBX-d6caa7970-c681a6ab", "https://auth.ebay.com/oauth2/authorize", "https://api.ebay.com/identity/v1/oauth2/token"),
    //SANDBOX("-SBX-d6caa7970-c681a6ab", "SBX-6caa797012c9-4153-439e-9066-a369", "e8e6dcb0-d6b9-483b-ae3a-75b654150c29", "https://baidu.com", "https://auth.sandbox.ebay.com/oauth2/authorize", "https://api.sandbox.ebay.com/identity/v1/oauth2/token");
    private  String appId;
    private  String certId;
    private  String devId;
    private  String ruName;
    private  String authorizeUrl;
    private  String tokenUrl;
    private String clientsecret;
    private String code;
    private  String clientId;

    private String accountname;

    private  String sellerID;

    private String svcName;


    /*EBayEnvironment(String appId, String certId, String devId, String ruName, String authorizeUrl, String tokenUrl) {
        this.appId = appId;
        this.certId = certId;
        this.devId = devId;
        this.ruName = ruName;
        this.authorizeUrl = authorizeUrl;
        this.tokenUrl = tokenUrl;
    }*/
}
