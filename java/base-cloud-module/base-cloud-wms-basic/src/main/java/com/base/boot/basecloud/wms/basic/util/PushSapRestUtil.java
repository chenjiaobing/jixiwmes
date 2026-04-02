package com.base.boot.basecloud.wms.basic.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import java.io.IOException;
import java.net.Authenticator;
import java.net.PasswordAuthentication;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;

@Slf4j
public class PushSapRestUtil {
    static final String kuser = "ZIFUSER"; //用户名 请注意用户 密码一定要正确，否则会报 401 unauthorized
    static final String kpass = "1234567";  //密码
    public static final String url = "http://111.47.161.134:3200/sap/bc/zesb_service?sap-client=800";  //密码


    static class MyAuthenticator extends Authenticator {
        @Override
        public PasswordAuthentication getPasswordAuthentication() {
            return (new PasswordAuthentication(kuser, kpass.toCharArray()));
        }
    }
    public static String httpClientWithBasicAuth(String username, String password, String uri, JSONObject param) {
        try {
            //创建HttpClientBuilder
            HttpClientBuilder httpClientBuilder = HttpClientBuilder.create();
            CloseableHttpClient closeableHttpClient = httpClientBuilder.build();
            RequestConfig requestConfig = RequestConfig.custom().setConnectTimeout(100000).setConnectionRequestTimeout(100000).build();
            HttpPost httpPost = new HttpPost(uri);
            httpPost.setConfig(requestConfig);
            httpPost.addHeader("Content-Type", "application/json; charset=UTF-8"); //UTF-8 防中文乱码
            //添加Http头信息
            httpPost.addHeader("Authorization",
                    "Basic " + Base64.getUrlEncoder().encodeToString((username + ":" + password).getBytes()));
            httpPost.setEntity(new StringEntity(param.toString(), StandardCharsets.UTF_8)); //UTF-8 防中文乱码
            String result = "{}";
            HttpResponse httpResponse = null;
            HttpEntity entity = null;
            try {
                httpResponse = closeableHttpClient.execute(httpPost);
                if (httpResponse != null) {
                    entity = httpResponse.getEntity();
                    if (entity != null) {
                        result = EntityUtils.toString(entity);
                        log.info("收发转接口调用结果62："+result);

                    }else{
                        log.info("收发转接口调用结果无响应体65");
                    }
                }else{
                    log.info("收发转接口响应体为空68");
                }
            } catch (Exception e) {
                log.info("收发转接口调用错误63"+e.getMessage());
                e.printStackTrace();
            }
            //关闭连接
            try {
                closeableHttpClient.close();
            } catch (IOException e) {
                log.info("收发转接口调用错误78"+e.getMessage());
            }
            return result;
        } catch (Exception e) {
            log.info("收发转接口调用错误信息82："+e.getMessage());
            return "Error.";
        }
    }

    public static String PushSapData(JSONArray array){
        String infoStr = DateUtils.getDate("yyyyMMddHHmmssSSS");
        String sdateStr = DateUtils.getDate("yyyyMMdd");
        String stimeStr = DateUtils.getDate("HHmmss");
        String a = "{\n" +
                "    \"CONTROL\": {\n" +
                "        \"SYSID\": \"RUIBO\",\n" +
                "        \"IFID\": \"ZEGT_GOODSMVT\",\n" +
                "        \"IFNO\": \""+infoStr+"\",\n" +
                "        \"SCENEID\": \"\",\n" +
                "        \"SUSER\": \"ZIFUSER\",\n" +
                "        \"SDATE\": \""+sdateStr+"\",\n" +
                "        \"STIME\": \""+stimeStr+"\",\n" +
                "        \"SDATATYPE\": \"\",\n" +
                "        \"TYPE\": \"\",\n" +
                "        \"MESSAGE\": \"\"\n" +
                "    },\n" +
                "}"; //实际要发送的JSON
        JSONObject json = JSONObject.parseObject(a);
        json.put("DATA",array);
        String ret = httpClientWithBasicAuth(kuser, kpass, url, json);
        return ret;
    }

    public static void main(String[] args) throws Exception {
        String infoStr = DateUtils.getDate("yyyyMMddHHmmssSSS");
        String sdateStr = DateUtils.getDate("yyyyMMdd");
        String stimeStr = DateUtils.getDate("HHmmss");
        String a = "{\n" +
                "    \"CONTROL\": {\n" +
                "        \"SYSID\": \"RUIBO\",\n" +
                "        \"IFID\": \"ZEGT_GOODSMVT\",\n" +
                "        \"IFNO\": \""+infoStr+"\",\n" +
                "        \"SCENEID\": \"\",\n" +
                "        \"SUSER\": \"ZIFUSER\",\n" +
                "        \"SDATE\": \""+sdateStr+"\",\n" +
                "        \"STIME\": \""+stimeStr+"\",\n" +
                "        \"SDATATYPE\": \"\",\n" +
                "        \"TYPE\": \"\",\n" +
                "        \"MESSAGE\": \"\"\n" +
                "    },\n" +
                "}"; //实际要发送的JSON
        JSONObject json = JSONObject.parseObject(a);
        JSONArray objects1 = JSONArray.parseArray("[\n" +
                "                {\n" +
                "                    \"DOCNR\": \"UU2DBG008NU070567T\",\n" +
                "                    \"GCODE\": \"05\",\n" +
                "                    \"factory\": \"1000\",\n" +
                "                    \"LGORT\": \"9120\",\n" +
                "                    \"MATNR\": \"11508-02A\",\n" +
                "                    \"BDMNG\": \"1\",\n" +
                "                    \"KOSTL\": \"1000500001\",\n" +
                "                    \"BUDAT\": \"20220801\"\n" +
                "                },\n" +
                "                {\n" +
                "                    \"DOCNR\": \"UU2DBG008NU070568T\",\n" +
                "                    \"GCODE\": \"05\",\n" +
                "                    \"factory\": \"1000\",\n" +
                "                    \"LGORT\": \"2041\",\n" +
                "                    \"MATNR\": \"801128948R\",\n" +
                "                    \"BDMNG\": \"2\",\n" +
                "                    \"KOSTL\": \"1000500001\",\n" +
                "                    \"BUDAT\": \"20220801\"\n" +
                "                }\n" +
                "    ]");
        JSONArray objects = new JSONArray();
        json.put("DATA",objects1);
        System.out.println("JSON string = " + json);
        System.out.println(httpClientWithBasicAuth(kuser, kpass, url, json));
    }
}
