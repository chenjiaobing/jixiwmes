package com.base.modules.jeeoms.util.orderPull;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年07月14日 16:49
 */
public class FedexUtil {

    String granttype = "client_credentials";
    String clientid = "l7623c97abde0c42b6a938c98245fc0dc1";
    String clientsecret = "146852cd78cc40248c0d408de63cd594";
    String tokenUrl= "https://apis-sandbox.fedex.com/oauth/token";
    String AddrUrl= "https://apis-sandbox.fedex.com/address/v1/addresses/resolve";



    //获取token
    public static String getToken(String tokenUrl,String granttype,String clientid,String clientsecret) throws IOException {
        String body = "grant_type="+granttype+"&"+"client_id="+clientid+"&"+"client_secret="+clientsecret;
        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

        HttpPost httpPost = new HttpPost(tokenUrl);
        StringEntity stringEntity = new StringEntity(body);
        stringEntity.setContentType("application/x-www-form-urlencoded");
        httpPost.setEntity(stringEntity);

        CloseableHttpResponse execute = client.execute(httpPost);
        int statusCode = execute.getStatusLine().getStatusCode();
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


    //地址验证
    public static Map<String, Object> addrAuth(String tokenUrl, String addrUrl, String granttype, String clientId, String clientSecret, String bodys) throws IOException {
        String token = null;
        try {
            token = getToken(tokenUrl,granttype,clientId,clientSecret);
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println(token);

        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

        HttpPost httpPost = new HttpPost(addrUrl);
        httpPost.addHeader("Authorization", "Bearer " + token);
        httpPost.addHeader("Content-type", "application/json");

        StringEntity stringEntity = new StringEntity(bodys);
        httpPost.setEntity(stringEntity);
        CloseableHttpResponse execute = client.execute(httpPost);
        HttpEntity entity = execute.getEntity();
        Map<String, Object> map2 = JSON.parseObject(EntityUtils.toString(entity));
        System.out.println("-----打印---"+map2);
        return map2;
    }

    //取件
    public static Map<String, Object> createPickup(String tokenUrl,String pickupUrl,String granttype,String clientId,String clientSecret,String bodys) throws IOException {

        String token = null;
        try {
            token = getToken(tokenUrl,granttype,clientId,clientSecret);
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println(token);

        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

        HttpPost httpPost = new HttpPost(pickupUrl);
        httpPost.addHeader("Authorization", "Bearer " + token);
        httpPost.addHeader("Content-type", "application/json");


        StringEntity stringEntity = new StringEntity(bodys);
        httpPost.setEntity(stringEntity);
        CloseableHttpResponse execute = client.execute(httpPost);
        Map<String, Object> maps = new HashMap<>();
        int statusCode = execute.getStatusLine().getStatusCode();
        HttpEntity entity = execute.getEntity();
        maps = JSON.parseObject(EntityUtils.toString(entity));
        System.out.println("-----打印---"+maps);
        return maps;
    }


}
