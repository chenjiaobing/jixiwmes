package com.base.modules.api.controller;


import cfca.sadk.algorithm.common.PKIException;
import cfca.sadk.util.Base64;
import cfca.trustsign.common.constant.SealColor;
import cfca.trustsign.common.util.CommonUtil;
import cfca.trustsign.common.vo.cs.*;
import cfca.trustsign.common.vo.request.tx3.*;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoApiLog;
import com.base.modules.api.connector.HttpConnector;
import com.base.modules.api.constant.Request;
import com.base.modules.api.converter.JsonObjectMapper;
import com.base.modules.api.util.PdfUtil;
import com.base.modules.api.util.SecurityUtil;
import com.base.modules.api.util.TimeUtil;
import com.base.modules.feign.SysRemoteApi;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/wms/api")
@Slf4j
public class WmsApiController {


    @Autowired
    private SysRemoteApi sysRemoteApi;

    @Value(value = "${base.path.upload}")
    private String uploadpath;


    @GetMapping("/cfca3001")
    @AutoApiLog(value = "cfca3001")
    @ApiOperation(value = "cfca3001", notes = "cfca3001")
    public Result cfca3001(@RequestParam(name = "personName", required = false) String personName,
                           @RequestParam(name = "identTypeCode", required = false) String identTypeCode,
                           @RequestParam(name = "identNo", required = false) String identNo,
                           @RequestParam(name = "mobilePhone", required = false) String mobilePhone,
                           @RequestParam(name = "email", required = false) String email,
                           @RequestParam(name = "authenticationMode", required = false) String authenticationMode) throws PKIException {
        HttpConnector httpConnector = new HttpConnector();
        httpConnector.init();
//        if (Objects.isNull(personVO)) return R.fail("请求参数不能为空");
//        PersonVO person = PersonVO.builder().personName("刘三十jiu").identTypeCode("1").identNo("110102200001071156").mobilePhone("95010117774")
//                .email("liu@cfca.com.cn").authenticationMode("公安部").build();


        if (StringUtils.isNotBlank(personName) && StringUtils.isNotEmpty(email) && StringUtils.isNotEmpty(identTypeCode) &&
                StringUtils.isNotEmpty(identNo) && StringUtils.isNotEmpty(authenticationMode) && StringUtils.isNotEmpty(mobilePhone)) {
            PersonVO person = PersonVO.builder().personName(personName).identTypeCode(identTypeCode).identNo(identNo).mobilePhone(mobilePhone)
                    .email(email).authenticationMode(authenticationMode).build();
            // 监管平台注意：用户首次开户时会签发五年有效期证书，五年后如果证书过期会导致用户签名时交易失败，所以平台要注意证书的有效期。
            // 若五年到期后交易失败，平台可再次对用户进行实名认证并调用此接口完成证书更新操作。
            // 平台亦可自行记录开户时间，五年到期前90天内（安心签默认到期前90天内可更新证书），平台可再次对用户进行实名认证并调用此接口提前完成证书的展期操作，避免用户签章操作的不连续。
            person.setAuthenticationTime(TimeUtil.getCurrentTime(TimeUtil.FORMAT_14));

            Tx3001ReqVO tx3001ReqVO = new Tx3001ReqVO();
            tx3001ReqVO.setHead(HeadVO.builder().txTime(TimeUtil.getCurrentTime(TimeUtil.FORMAT_14)).build());
            tx3001ReqVO.setPerson(person);

            String req = new JsonObjectMapper().writeValueAsString(tx3001ReqVO);
            System.out.println("req:" + req);

            String txCode = "3001", signature = SecurityUtil.p7SignMessageDetach(HttpConnector.JKS_PATH, HttpConnector.JKS_PWD, HttpConnector.ALIAS, req);
            // String txCode = "3001", signature = SecurityUtil.p7SignMessageDetachSm2(HttpConnector.SCER_PATH, HttpConnector.SCER_PASS, HttpConnector.ALIAS, req);
            String res = httpConnector.post("platId/" + Request.PLAT_ID + "/txCode/" + txCode + "/transaction", req, signature);
            System.out.println("res:" + res);
            return Result.OK(res);
        } else {
            return Result.error("C207(01):请求参数不能为空");
        }
    }


    @AutoApiLog(value = "cfca3002")
    @ApiOperation(value = "cfca3002", notes = "cfca3002")
    @GetMapping(value = "/cfca3002")
    public Result<?> cfca3002(@RequestParam(name = "enterpriseName", required = false) String enterpriseName,
                              @RequestParam(name = "identTypeCode", required = false) String identTypeCode,
                              @RequestParam(name = "identNo", required = false) String identNo,
                              @RequestParam(name = "email", required = false) String email,
                              @RequestParam(name = "mobilePhone", required = false) String landlinePhone,
                              @RequestParam(name = "landlinePhone", required = false) String mobilePhone,
                              @RequestParam(name = "authenticationMode", required = false) String authenticationMode,
                              @RequestParam(name = "transactorName", required = false) String transactorName) throws PKIException {
        HttpConnector httpConnector = new HttpConnector();
        httpConnector.init();
        EnterpriseVO enterprise = EnterpriseVO.builder()
                .enterpriseName(enterpriseName)
                .identTypeCode(identTypeCode)
                .identNo(identNo)
                .landlinePhone(landlinePhone)
                .mobilePhone(mobilePhone)
                .authenticationMode(authenticationMode).build();
        // 监管平台注意：用户首次开户时会签发五年有效期证书，五年后如果证书过期会导致用户签名时交易失败，所以平台要注意证书的有效期。
        // 若五年到期后交易失败，平台可再次对用户进行实名认证并调用此接口完成证书更新操作。
        // 平台亦可自行记录开户时间，五年到期前90天内（安心签默认到期前90天内可更新证书），平台可再次对用户进行实名认证并调用此接口提前完成证书的展期操作，避免用户签章操作的不连续。
        enterprise.setAuthenticationTime(TimeUtil.getCurrentTime(TimeUtil.FORMAT_14));
        EnterpriseTransactorVO enterpriseTransactor = EnterpriseTransactorVO.builder().transactorName(transactorName).
                identTypeCode(identTypeCode).identNo(identNo)
                .build();
        Tx3002ReqVO tx3002ReqVO = new Tx3002ReqVO();
        tx3002ReqVO.setHead(HeadVO.builder().txTime(TimeUtil.getCurrentTime(TimeUtil.FORMAT_14)).build());
        tx3002ReqVO.setEnterprise(enterprise);
        tx3002ReqVO.setEnterpriseTransactor(enterpriseTransactor);
        String req = new JsonObjectMapper().writeValueAsString(tx3002ReqVO);
        System.out.println("req:" + req);
        String txCode = "3002";
        String signature = SecurityUtil.p7SignMessageDetach(HttpConnector.JKS_PATH, HttpConnector.JKS_PWD, HttpConnector.ALIAS, req);
        String res = httpConnector.post("platId/" + Request.PLAT_ID + "/txCode/" + txCode + "/transaction", req, signature);
        System.out.println("res:" + res);
        return Result.OK(res);
    }

    @AutoApiLog(value = "cfca3101")
    @ApiOperation(value = "cfca3101", notes = "cfca3101")
    @GetMapping("/cfca3101")
    public Result cfca3101(@RequestParam(name = "userId", required = false) String userId,
                           @RequestParam(name = "projectCode", required = false) String projectCode,
                           @RequestParam(name = "isSendVoice", required = false) Integer isSendVoice,
                           @RequestParam(name = "smsTemplateId", required = false) String smsTemplateId,
                           @RequestParam(name = "smsRemark", required = false) String smsRemark,
                           @RequestParam(name = "emailTemplateId", required = false) String emailTemplateId,
                           @RequestParam(name = "emailRemark", required = false) String emailRemark) throws PKIException {
        HttpConnector httpConnector = new HttpConnector();
        httpConnector.init();
        System.out.println("userId = " + userId + ", projectCode = " + projectCode + ", isSendVoice = " + isSendVoice + ", smsTemplateId = " + smsTemplateId + ", smsRemark = " + smsRemark + ", emailTemplateId = " + emailTemplateId + ", emailRemark = " + emailRemark);

        Tx3101ReqVO tx3101ReqVO = new Tx3101ReqVO();
        HeadVO head = new HeadVO();
        head.setTxTime(TimeUtil.getCurrentTime(TimeUtil.FORMAT_14));

        ProxySignVO proxySignVO = new ProxySignVO();
//        proxySignVO.setUserId("67BBC2B9929C6DAAE055000000000001");
//        proxySignVO.setProjectCode("003");

        if (StringUtils.isNotEmpty(userId) && StringUtils.isNotBlank(projectCode)) {
            proxySignVO.setUserId(userId);
            proxySignVO.setProjectCode(projectCode);

//            proxySignVO.setIsSendVoice(isSendVoice);
//            proxySignVO.setSmsTemplateId(smsTemplateId);
//            proxySignVO.setSmsRemark(smsRemark);
//            proxySignVO.setEmailTemplateId(emailTemplateId);
//            proxySignVO.setEmailRemark(emailRemark);

//            proxySignVO.setIsSendVoice(1);
//            proxySignVO.setSmsTemplateId("SMS-1");
//            proxySignVO.setSmsRemark("2333333");
//            proxySignVO.setEmailTemplateId("1");
//            proxySignVO.setEmailRemark("312313");

            tx3101ReqVO.setHead(head);
            tx3101ReqVO.setProxySign(proxySignVO);
            System.out.println(JSON.toJSONString(tx3101ReqVO));
            JsonObjectMapper jsonObjectMapper = new JsonObjectMapper();
            String req = jsonObjectMapper.writeValueAsString(tx3101ReqVO);
            System.out.println("req:" + req);

            String txCode = "3101";
            String signature = SecurityUtil.p7SignMessageDetach(HttpConnector.JKS_PATH, HttpConnector.JKS_PWD, HttpConnector.ALIAS, req);
            String res = httpConnector.post("platId/" + Request.PLAT_ID + "/txCode/" + txCode + "/transaction", req, signature);
            System.out.println("res:" + res);
            return Result.ok(res);
        } else {
            return Result.error("C207(02):请求参数不能为空");
        }

    }


    @AutoApiLog(value = "cfca3102")
    @ApiOperation(value = "cfca3102", notes = "cfca3102")
    @GetMapping("/cfca3102")
    public Result cfca3102(@RequestParam(name = "userId", required = false) String userId,
                           @RequestParam(name = "projectCode", required = false) String projectCode,
                           @RequestParam(name = "checkCode", required = false) String checkCode) throws PKIException {
        HttpConnector httpConnector = new HttpConnector();
        httpConnector.init();


        if (StringUtils.isNotBlank(userId)) {
            Tx3102ReqVO tx3102ReqVO = new Tx3102ReqVO();
            HeadVO head = new HeadVO();
            head.setTxTime(TimeUtil.getCurrentTime(TimeUtil.FORMAT_14));

            ProxySignVO proxySignVO = new ProxySignVO();

            proxySignVO.setUserId(userId);
            proxySignVO.setProjectCode(projectCode);
            proxySignVO.setCheckCode(checkCode);


            tx3102ReqVO.setHead(head);
            tx3102ReqVO.setProxySign(proxySignVO);

            JsonObjectMapper jsonObjectMapper = new JsonObjectMapper();
            String req = jsonObjectMapper.writeValueAsString(tx3102ReqVO);
            System.out.println("req:" + req);

            String txCode = "3102";
            String signature = SecurityUtil.p7SignMessageDetach(HttpConnector.JKS_PATH, HttpConnector.JKS_PWD, HttpConnector.ALIAS, req);
            String res = httpConnector.post("platId/" + Request.PLAT_ID + "/txCode/" + txCode + "/transaction", req, signature);
            System.out.println("res:" + res);
            return Result.ok(res);
        } else {
            return Result.error("C207(03):参数不能为空");
        }


    }


    @AutoApiLog(value = "cfca3201")
    @ApiOperation(value = "cfca3201", notes = "cfca3201")
    @PostMapping("/cfca3201")
    public Result cfca3201(@RequestBody CreateContractVO createContractVO) throws PKIException {
        HttpConnector httpConnector = new HttpConnector();
        httpConnector.init();

        Tx3201ReqVO tx3201ReqVO = new Tx3201ReqVO();
        HeadVO head = new HeadVO();
        head.setTxTime(TimeUtil.getCurrentTime(TimeUtil.FORMAT_14));

        CreateContractVO createContract = new CreateContractVO();
        BeanUtil.copyProperties(createContractVO, createContract);

        createContract.setSealColor(SealColor.RED);

        // 使用附件时用到
        AttachmentVO attachment = new AttachmentVO();
        attachment.setAttachmentName("123.txt");
        attachment.setAttachmentContent("11111王五");
        createContract.setAttachment(attachment);

        tx3201ReqVO.setHead(head);
        tx3201ReqVO.setCreateContract(createContract);

        JsonObjectMapper jsonObjectMapper = new JsonObjectMapper();
        String req = jsonObjectMapper.writeValueAsString(tx3201ReqVO);
        System.out.println("req:" + req);

        String txCode = "3201";
        String signature = SecurityUtil.p7SignMessageDetach(HttpConnector.JKS_PATH, HttpConnector.JKS_PWD, HttpConnector.ALIAS, req);
        String res = httpConnector.post("platId/" + Request.PLAT_ID + "/txCode/" + txCode + "/transaction", req, signature);
        System.out.println("res:" + res);

        return Result.ok(res);
    }

    @AutoApiLog(value = "cfca3203")
    @ApiOperation(value = "cfca3203", notes = "cfca3203")
    @PostMapping("/cfca3203")
    public Result<?> cfca3203(@RequestParam("path") String path,@RequestParam("userId") String userId,@RequestParam("projectCode") String projectCode,@RequestParam("type") String type) throws PKIException {
        HttpConnector httpConnector = new HttpConnector();
        httpConnector.init();

        Tx3203ReqVO tx3203ReqVO = new Tx3203ReqVO();
        HeadVO head = new HeadVO();
        head.setTxTime(TimeUtil.getCurrentTime(TimeUtil.FORMAT_14));

        UploadContractVO uploadContract = new UploadContractVO();
        //0：抄送；1：签署；2：暂不签署；默认为0
        uploadContract.setIsSign(0);
        //印章ID:添加印章返回的印章ID，不传时为默认印章
//        uploadContract.setSealId("");
        uploadContract.setContractTypeCode("MM");
        uploadContract.setContractName("货权合同");

        UploadSignInfoVO[] signInfos = new UploadSignInfoVO[1];
        UploadSignInfoVO signInfoVO0 = new UploadSignInfoVO();
        signInfoVO0.setUserId(userId);
        signInfoVO0.setAuthorizationTime("20160214171200");
        signInfoVO0.setLocation("210.74.41.0");
        signInfoVO0.setProjectCode(projectCode);
        signInfoVO0.setIsProxySign(1);

        SignKeywordVO signKeyword = new SignKeywordVO();
        if (type.equals("CD")){
            signKeyword.setKeyword("仓储方签章:");
        }else if (type.equals("HQZY")){
            signKeyword.setKeyword("出让方签章");
        }
        //X轴偏移坐标
        signKeyword.setOffsetCoordX("12");
        //Y轴偏移坐标
        signKeyword.setOffsetCoordY("18");
        //签章图片宽度
        signKeyword.setImageWidth("100");
        //签章图片高度
        signKeyword.setImageHeight("100");
        uploadContract.setSignKeyword(signKeyword);

//        SignLocationVO[] signLocations0 = new SignLocationVO[1];
//        SignLocationVO signLocation0 = new SignLocationVO();
//        signLocation0.setSignOnPage("1");
//        //盖章坐标
//        signLocation0.setSignLocationLBX("860");
//        signLocation0.setSignLocationLBY("575");
//        signLocation0.setSignLocationRUX("5");
//        signLocation0.setSignLocationRUY("550");
//
//        signLocations0[0] = signLocation0;
//        signInfoVO0.setSignLocations(signLocations0);
        signInfoVO0.setSignKeyword(signKeyword);
        signInfos[0] = signInfoVO0;

        uploadContract.setSignInfos(signInfos);

        tx3203ReqVO.setHead(head);
        tx3203ReqVO.setUploadContract(uploadContract);

        JsonObjectMapper jsonObjectMapper = new JsonObjectMapper();
        String req = jsonObjectMapper.writeValueAsString(tx3203ReqVO);
        System.out.println("req:" + req);
        String txCode = "3203";
        String signature = SecurityUtil.p7SignMessageDetach(HttpConnector.JKS_PATH, HttpConnector.JKS_PWD, HttpConnector.ALIAS, req);
        String res = httpConnector.post("platId/" + Request.PLAT_ID + "/txCode/" + txCode + "/transaction", req, signature, new File(path));
        System.out.println("res:" + res);
        return Result.OK(res);
    }

    @AutoApiLog(value = "cfcaDownload")
    @ApiOperation(value = "cfcaDownload", notes = "cfcaDownload")
    @GetMapping("/cfcaDownload")
    public Result<?> cfcaDownload(@RequestParam("contractNo") String contractNo) throws IOException {
        HttpConnector httpConnector = new HttpConnector();
        httpConnector.init();
        System.out.println(contractNo);
        byte[] fileBtye = httpConnector.getFile("platId/" + Request.PLAT_ID + "/contractNo/" + contractNo + "/downloading");
        if (CommonUtil.isEmpty(fileBtye)) {
            return Result.error("C207(04):错误");
        }

        String filePath = uploadpath;
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            Files.createDirectory(path);
        }
        String suffix = PdfUtil.isPdf(fileBtye) ? ".pdf" : ".ofd";
        Files.write(Paths.get(filePath + File.separator + contractNo + suffix), fileBtye);
        String url = filePath + File.separator + contractNo + suffix;
        return Result.OK(url);
    }


    @AutoApiLog(value = "cfca3011")
    @ApiOperation(value = "cfca3011", notes = "cfca3011")
    @GetMapping("/cfca3011")
    public Result<?> cfca3011(@RequestParam("contractNo") String contractNo) throws IOException, PKIException {
        HttpConnector httpConnector = new HttpConnector();
        httpConnector.init();

        Tx3011ReqVO tx3011ReqVO = new Tx3011ReqVO();
        HeadVO head = new HeadVO();
        head.setTxTime(TimeUtil.getCurrentTime(TimeUtil.FORMAT_14));

        SealAddVO sealAddVO = new SealAddVO();
        sealAddVO.setUserId("F95ED2BF390B4DCF8AE175A97112EDDD");

        SealVO sealVO = new SealVO();

        sealVO.setImageData(Base64.toBase64String(Files.readAllBytes(Paths.get("./image/王五.png"))));
        sealAddVO.setSeal(sealVO);

        tx3011ReqVO.setHead(head);
        tx3011ReqVO.setSealAdd(sealAddVO);

        JsonObjectMapper jsonObjectMapper = new JsonObjectMapper();
        String req = jsonObjectMapper.writeValueAsString(tx3011ReqVO);
        System.out.println("req:" + req);

        String txCode = "3011";
        String signature = SecurityUtil.p7SignMessageDetach(HttpConnector.JKS_PATH, HttpConnector.JKS_PWD, HttpConnector.ALIAS, req);
        String res = httpConnector.post("platId/" + Request.PLAT_ID + "/txCode/" + txCode + "/transaction", req, signature);
        System.out.println("res:" + res);
        return Result.OK(res);
    }
}
