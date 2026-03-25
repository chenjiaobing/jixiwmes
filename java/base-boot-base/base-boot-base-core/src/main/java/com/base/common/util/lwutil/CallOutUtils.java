package com.base.common.util.lwutil;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.util.SpringContextHolder;
import com.base.common.util.StringUtil;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.RequestEntity;
import org.apache.commons.httpclient.methods.StringRequestEntity;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.base.entity.DiItLog;
import org.jeecg.modules.base.service.BaseCommonService;
import org.jeecg.modules.base.service.impl.BaseCommonServiceImpl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import static cn.hutool.core.date.DateTime.now;


public class CallOutUtils {

    public static RetSrmDataBO callOutSrm(ReqSrmParamBO bo, JSONArray jsonArray){
        DiItLog log = new DiItLog();
        log.setCreateTime(now());
        String type = bo.getType();
        ReqSrmBodyBO body = new ReqSrmBodyBO();
        ReqSrmDataBO data = new ReqSrmDataBO();
        String json="";
        if ("DH".equals(type)){
            String s = JSON.toJSONString(jsonArray);
            List<ReqSrmHeadBO> headBOList = JSONArray.parseArray(s, ReqSrmHeadBO.class);
            data.setHeadList(headBOList);
            body.setData(data);
            bo.setBody(body);
            json = JSON.toJSONString(bo);
        }
        String interface_code = bo.getInterface_code();
        log.setDiSdata(json);
        log.setMethod(interface_code);
        String stime = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
        log.setStime(stime);
        String s = sendSrmPost(bo, json);
        String etime = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
        log.setEtime(etime);
        log.setDiBack(s);
        JSONObject jsonObject = JSONObject.parseObject(s);
        RetSrmDataBO retSrmDataBO = jsonObject.toJavaObject(RetSrmDataBO.class);

        log.setAttr1("SRM");
        log.setType("OUT");
        String res = "";
        try{
            res = retSrmDataBO.getCode();
            res = res +retSrmDataBO.getMessage();
        }catch (Exception e){
        }
        log.setDiDrunstatus(res);
        BaseCommonService bean = SpringContextHolder.getBean(BaseCommonServiceImpl.class);
        bean.addDiLog(log);
         return retSrmDataBO;
    }
    public static RetSrmDataBO callOutSrm2(ReqSrmParamBO bo, JSONArray jsonArray){
        DiItLog log = new DiItLog();
        log.setCreateTime(now());
        String type = bo.getType();
        ReqSrmBodyBO body = new ReqSrmBodyBO();
        ReqSrmDataBO data = new ReqSrmDataBO();
        String json="";
        if ("ZJ".equals(type)){
            String s = JSON.toJSONString(jsonArray);
            List<ReqSrmHeadBO> headBOList = JSONArray.parseArray(s, ReqSrmHeadBO.class);
            data.setHeadList(headBOList);
            body.setData(data);
            body.setBusAccount(bo.getBus_account());
            body.setSimpleFlag("1");
            body.setInterfaceCode("saveQualityCheck");
            bo.setBody(body);
            json = JSON.toJSONString(bo);
        }
        String interface_code = bo.getInterface_code();
        log.setDiSdata(json);
        log.setMethod(interface_code);
        String stime = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
        log.setStime(stime);
        String s = sendSrmPost(bo, json);
        String etime = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
        log.setEtime(etime);
        log.setDiBack(s);
        JSONObject jsonObject = JSONObject.parseObject(s);
        RetSrmDataBO retSrmDataBO = jsonObject.toJavaObject(RetSrmDataBO.class);

        log.setAttr1("SRMZJ");
        log.setType("OUTZJ");
        String res = "";
        try{
            res = retSrmDataBO.getCode();
            res = res +retSrmDataBO.getMessage();
        }catch (Exception e){
        }
        log.setDiDrunstatus(res);
        BaseCommonService bean = SpringContextHolder.getBean(BaseCommonServiceImpl.class);
        bean.addDiLog(log);
        return retSrmDataBO;
    }




    public static RetDataBO callOutSap(ReqParamsBO bo,String uuid,String userName){
        DiItLog log = new DiItLog();
        if(StringUtil.isEmpty(uuid)){
             uuid =genSapUuid();
        }
        log.setId(uuid);
        log.setCreateTime(now());
        log.setCreateBy(userName);
        String znumb = bo.getZnumb();
        JSONObject reqparams = bo.getReqparams();
        JSONObject params= new JSONObject();
        params.put("uuid",uuid);
        params.put("fsysid","WMS");
        params.put("znumb",znumb);
        params.put("req",reqparams);
        String toJSONString = params.toJSONString();
        log.setDiSdata(toJSONString);
        log.setMethod(znumb);
        String stime = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
        log.setStime(stime);
        String s = sendPost(bo,toJSONString);
        JSONObject jsonObject = JSONObject.parseObject(s);
        RetDataBO retDataBO = jsonObject.toJavaObject(RetDataBO.class);
        String etime = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
        log.setEtime(etime);
        log.setDiBack(s);
        log.setAttr1("SAP");
        log.setType("OUT");
        String res = "";
        try{
            res = retDataBO.getMsgty();
            res = res +retDataBO.getSapnum();
        }catch (Exception e){
        }
        log.setDiDrunstatus(res);
        BaseCommonService bean = SpringContextHolder.getBean(BaseCommonServiceImpl.class);
        bean.addDiLog(log);

        return retDataBO;
    }


    public static String sendSrmPost(ReqSrmParamBO bo, String params ) {
        InputStream inputStream = null;
        String requestUrl = bo.getUrl();
        String secret= bo.getSecret();
        String key= bo.getKey();
        try {
            HttpClient httpClient = new HttpClient();
            httpClient.getHttpConnectionManager().getParams().setConnectionTimeout(120000);
            httpClient.getHttpConnectionManager().getParams().setSoTimeout(120000);
            PostMethod postMethod = new PostMethod(requestUrl);
            // 设置请求头  Content-Type
            postMethod.setRequestHeader("Content-Type", "application/json");
            //Base64加密方式认证方式下的basic auth HAIN460000：用户名    topicis123：密码
//            postMethod.setRequestHeader("Authorization", "Basic " + Base64.getUrlEncoder().encodeToString((username + ":" + password).getBytes()));
            postMethod.setRequestHeader("key",key);
            postMethod.setRequestHeader("secret",secret);
            RequestEntity requestEntity = new StringRequestEntity(params,"application/json","UTF-8");
            postMethod.setRequestEntity(requestEntity);
            httpClient.executeMethod(postMethod);// 执行请求
            inputStream =  postMethod.getResponseBodyAsStream();// 获取返回的流
            BufferedReader br = null;
            StringBuffer buffer = new StringBuffer();
            // 将返回的输入流转换成字符串
            br = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            String temp;
            while ((temp = br.readLine()) != null) {
                buffer.append(temp);
            }
//            log.info("接口返回内容为:" + buffer);
            return buffer.toString();
        } catch (Exception e){
//            log.info("请求异常" +e.getMessage());
            throw new RuntimeException(e.getMessage());
        } finally {
            if(inputStream != null) {
                try{
                    inputStream.close();
                } catch (IOException e){
                    e.printStackTrace();
                }
            }
        }
    }

    public static String sendPost(ReqParamsBO bo, String params ) {
        InputStream inputStream = null;
        String requestUrl = bo.getUrl();
        String password= bo.getPassword();
        String username= bo.getUsername();
        try {
            HttpClient httpClient = new HttpClient();
            httpClient.getHttpConnectionManager().getParams().setConnectionTimeout(120000);
            httpClient.getHttpConnectionManager().getParams().setSoTimeout(120000);
            PostMethod postMethod = new PostMethod(requestUrl);
            // 设置请求头  Content-Type
            postMethod.setRequestHeader("Content-Type", "application/json");
            //Base64加密方式认证方式下的basic auth HAIN460000：用户名    topicis123：密码
            postMethod.setRequestHeader("Authorization", "Basic " + Base64.getUrlEncoder().encodeToString((username + ":" + password).getBytes()));
            RequestEntity requestEntity = new StringRequestEntity(params,"application/json","UTF-8");
            postMethod.setRequestEntity(requestEntity);
            httpClient.executeMethod(postMethod);// 执行请求
            inputStream =  postMethod.getResponseBodyAsStream();// 获取返回的流
            BufferedReader br = null;
            StringBuffer buffer = new StringBuffer();
            // 将返回的输入流转换成字符串
            br = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            String temp;
            while ((temp = br.readLine()) != null) {
                buffer.append(temp);
            }
//            log.info("接口返回内容为:" + buffer);
            return buffer.toString();
        } catch (Exception e){
//            log.info("请求异常" +e.getMessage());
            throw new RuntimeException(e.getMessage());
        } finally {
            if(inputStream != null) {
                try{
                    inputStream.close();
                } catch (IOException e){
                    e.printStackTrace();
                }
            }
        }
    }

    private static String genSapUuid(){
        Date date = new Date();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        String format = simpleDateFormat.format(date);
        return format;
    }

    public static void main(String[] args) {
//        ReqParamsBO  paramsBO = new ReqParamsBO();
//        JSONObject reqparams= new JSONObject();
//        reqparams.put("beginMatnr","");
//        reqparams.put("endMatnr","");
//        reqparams.put("beginDate","20230421");
//        reqparams.put("beginTime","120000");
//        reqparams.put("endDate","20230522");
//        reqparams.put("endTime","120000");
//        paramsBO.setUrl("http://113.13.185.197:8001/sap/bc/rest/api?sap-client=300");
//        paramsBO.setUsername("TESTRUN");
//        paramsBO.setPassword("Test123456");
//        paramsBO.setZnumb("MMI002");
//        paramsBO.setReqparams(reqparams);
//        RetDataBO retDataBO = callOutSap(paramsBO);
//        System.out.println(s);

//        bo.setKey("59a0f250");
//        bo.setSecret("e12592f26d654ad388dc403ad13ed434");
//        bo.setUrl("https://api-sit.51qqt.com/els/openApi/invoke");
//        bo.setBus_account("1403632");
//        bo.setInterface_code("JK20230529000003");
//        head.setArriveDate("2023-05-23");
//        head.setDeliveryNumber("DN202305230010");
//        RetSrmDataBO retSrmDataBO = callOutSrm(new ReqSrmParamBO(),new JSONObject());
    }

}
