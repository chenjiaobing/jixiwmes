package com.base.modules.jeeoms.testDd;

import org.apache.commons.codec.binary.Base64;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.Test;

import java.io.IOException;
import java.util.UUID;

/**
 * @Description: TODO
 * @author: scott
 * @date: 2022年04月16日 15:37
 */

public class TestNewegg {

    //获取walmart token
    @Test
    public void test1()  {

        String clientSecret = "ALvGd1F6yofulAQe0wPjaENc6Gs_t4usbMiAcRbxtsoZw-sy6TWan9g3mAH8_Hu7Fa79hXr-RUv9IPTICyXw5ic";
        String clientId = "c9757ba6-268d-4815-8b4a-53dccf0db955";
        String accountname= " walmart_sandbox";
        String sellerID= "megaautopartsonline";
        String serviceURL= "https://sandbox.walmartapis.com";
        String svcName= "Walmart Marketplace";
        String tokenAPIURL= "https://sandbox.walmartapis.com/v3/token";
        String grantFeed= "grant_type=client_credentials&feedType=item";
        try {
            String token = sendPost(clientSecret,clientId,tokenAPIURL,svcName,grantFeed);
            System.out.println(token);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //获取token
    public String sendPost(String clientSecret,String clientId,String tokenAPIURL,String svcName,String grantFeed) throws IOException {
        String str = clientId+ ":" + clientSecret;
        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

        HttpPost httpPost = new HttpPost(tokenAPIURL);
        httpPost.addHeader("Authorization", "Basic " + Base64.encodeBase64String(str.getBytes()));
        httpPost.addHeader("Content-Type", "application/x-www-form-urlencoded");
        httpPost.addHeader("WM_SVC.NAME", svcName);
        httpPost.addHeader("WM_QOS.CORRELATION_ID", UUID.randomUUID().toString());

        StringEntity stringEntity = new StringEntity(grantFeed);
        stringEntity.setContentType("application/x-www-form-urlencoded");
        httpPost.setEntity(stringEntity);
        CloseableHttpResponse execute = client.execute(httpPost);
        int statusCode = execute.getStatusLine().getStatusCode();
        String token = "";
        if (statusCode == 200){
            HttpEntity entity = execute.getEntity();
            Document parse = Jsoup.parse(EntityUtils.toString(entity));
            String text = parse.getElementsByTag("accessToken").text();
            token = text;
        }
        if (execute != null) {
            execute.close();
        }
        if (client != null) {
            client.close();
        }
        return token;
    }

}
