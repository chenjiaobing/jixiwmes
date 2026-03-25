package com.base.modules.jeeoms.util.orderPull;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.codec.binary.Base64;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年07月14日 16:49
 */
@Service
public class UpsUtil {

    /***
     *
     * @param tokenUrl 获取token的请求地址 https://wwwcie.ups.com/security/v1/oauth/token
     * @param granttype 请求类型 client_credentials
     * @param clientId  客户ID  YkdG2aDmUCbRb3HM9AXLa54wAsQHCvMYH44U2mSASETn4GTS
     * @param clientSecret  客户秘钥  pCHPgQ4oXLJhuYODTAB7GAN7iKwmn4fAdGXRQp3f04rqxVoKMZPRFjMbSM3qTp4q
     * @return
     * @throws IOException
     */
    //获取token
    public static String getToken(String tokenUrl,String granttype,String clientId,String clientSecret) throws IOException {
        String body = "grant_type=" + granttype;
        String str = clientId+ ":" + clientSecret;
        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

        HttpPost httpPost = new HttpPost(tokenUrl);

        httpPost.addHeader("Authorization", "Basic " + Base64.encodeBase64String(str.getBytes()));
        httpPost.addHeader("Content-Type", "application/x-www-form-urlencoded");

        StringEntity stringEntity = new StringEntity(body);
        stringEntity.setContentType("application/x-www-form-urlencoded");
        httpPost.setEntity(stringEntity);

        CloseableHttpResponse execute = client.execute(httpPost);
        int statusCode = execute.getStatusLine().getStatusCode();
        System.out.println(statusCode+"-----------------");
        String token = "";
        if (statusCode == 200){
            HttpEntity entity = execute.getEntity();
            JSONObject jsonObject = JSON.parseObject(EntityUtils.toString(entity));
            System.out.println(jsonObject);
            token = jsonObject.getString("access_token");
        }
        if (execute != null) {
            execute.close();
        }
        if (client != null) {
            client.close();
        }
        return token;
    }


    public static Map<String, Object> addrAuth(String token,String tokenUrl, String addrUrl, String granttype, String clientId, String clientSecret,String bodys) throws IOException {
        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

        HttpPost httpPost = new HttpPost(addrUrl);
        httpPost.addHeader("Authorization", "Bearer " + token);

        StringEntity stringEntity = new StringEntity(bodys);
        httpPost.setEntity(stringEntity);
        CloseableHttpResponse execute = client.execute(httpPost);
        System.out.println("响应数据"+execute);

        Map<String, Object> xavResponse = new HashMap<>();
        int statusCode = execute.getStatusLine().getStatusCode();
        if (statusCode == 200){
            HttpEntity entity = execute.getEntity();
            Map<String, Object> map = JSON.parseObject(EntityUtils.toString(entity));
            xavResponse = (Map<String, Object>) map.get("XAVResponse");
            System.out.println("-----12---"+xavResponse);
            return xavResponse;
        }
        return xavResponse;
    }


    //创建运单
    public static Map<String, Object> createPickup(String token, String tokenUrl,String pickupUrl,String granttype,String clientId,String clientSecret,String bodys) throws IOException {
        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();
        HttpPost httpPost = new HttpPost(pickupUrl);
        httpPost.addHeader("Authorization", "Bearer " + token);
        StringEntity stringEntity = new StringEntity(bodys);
        httpPost.setEntity(stringEntity);
        CloseableHttpResponse execute = client.execute(httpPost);
        HttpEntity entity = execute.getEntity();
        Map<String, Object> map = JSON.parseObject(EntityUtils.toString(entity));
        System.out.println("-----12---"+map);
        return map;
    }


    /**
     *
     * @param token
     * @param LandedCostUrl 获取报价地址
     * @param bodys
     * @return
     * @throws IOException
     */
    public static Map<String, Object> LandedCost(String token, String LandedCostUrl,String bodys,String transID, String transactionSrc) throws IOException {
        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();
        HttpPost httpPost = new HttpPost(LandedCostUrl);
        httpPost.addHeader("Authorization", "Bearer " + token);
        httpPost.addHeader("Content-Type", "application/json");
        httpPost.addHeader("transId", transID);
        httpPost.addHeader("transactionSrc", transactionSrc);
        StringEntity stringEntity = new StringEntity(bodys);
        httpPost.setEntity(stringEntity);
        CloseableHttpResponse execute = client.execute(httpPost);
        HttpEntity entity = execute.getEntity();
        Map<String, Object> map = JSON.parseObject(EntityUtils.toString(entity));
        System.out.println("-----12---"+map);
        return map;
    }

}
