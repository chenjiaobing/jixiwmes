package com.base.modules.jeeoms.util.orderPull;


import com.base.modules.jeeoms.util.JsonUtil;
import org.apache.commons.codec.binary.Base64;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.io.IOException;
import java.util.Iterator;
import java.util.UUID;

/**
 * @Description: TODO
 * @author: lee
 * @date: 2022年07月14日 16:49
 */
public class WalmartUtil {

    String clientSecret = "ALvGd1F6yofulAQe0wPjaENc6Gs_t4usbMiAcRbxtsoZw-sy6TWan9g3mAH8_Hu7Fa79hXr-RUv9IPTICyXw5ic";
    String clientId = "c9757ba6-268d-4815-8b4a-53dccf0db955";
    String accountname= " walmart_sandbox";
    String sellerID= "megaautopartsonline";
    String serviceURL= "https://sandbox.walmartapis.com";
    String svcName= "Walmart Marketplace";
    String tokenAPIURL= "https://sandbox.walmartapis.com/v3/token";
    String grantFeed= "grant_type=client_credentials&feedType=item";
    String orderAPIURL= "https://sandbox.walmartapis.com/v3/orders/released";

    //获取token
    public static String getToken(String clientSecret,String clientId,String tokenAPIURL,String svcName,String grantFeed) throws IOException {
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

    //获取已下达订单
    public static String getPlacedOrders(String clientSecret,String clientId,String orderAPIURL,String svcName,String token) throws IOException {
        String str = clientId+ ":" + clientSecret;
        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();
        HttpGet httpGet = new HttpGet(orderAPIURL);
        httpGet.addHeader("Authorization", "Basic " + Base64.encodeBase64String(str.getBytes()));
        httpGet.addHeader("Content-Type", "application/x-www-form-urlencoded");
        httpGet.addHeader("WM_SVC.NAME", svcName);
        httpGet.addHeader("WM_QOS.CORRELATION_ID", UUID.randomUUID().toString());
        httpGet.addHeader("WM_SEC.ACCESS_TOKEN", token);

        CloseableHttpResponse execute = client.execute(httpGet);
        JSONObject jsonObject = null;
        int statusCode = execute.getStatusLine().getStatusCode();
        if (statusCode == 200){
            HttpEntity entity = execute.getEntity();
            String s = EntityUtils.toString(entity);
            jsonObject = JsonUtil.transObject(XML.toJSONObject(s));
            System.out.println(jsonObject);
        }
        if (execute != null) {
            execute.close();
        }
        if (client != null) {
            client.close();
        }
        return jsonObject.toString();
    }



    /**
     * json大写转小写
     * @param jSONArray1 jSONArray1
     * @return JSONObject
     */

    public static JSONObject transToLowerObject(JSONObject jSONArray1) {

        JSONObject jSONArray2 = new JSONObject();

        Iterator it = jSONArray1.keys();

        while (it.hasNext()) {

            String key = (String) it.next();

            Object object = jSONArray1.get(key);

            if (object.getClass().toString().endsWith("String")) {

                jSONArray2.accumulate(key.substring(key.indexOf(":")+1), object);

            } else if (object.getClass().toString().endsWith("JSONObject")) {

                jSONArray2.accumulate(key.substring(key.indexOf(":")+1), transToLowerObject((JSONObject) object));

            } else if (object.getClass().toString().endsWith("JSONArray")) {

                jSONArray2.accumulate(key.substring(key.indexOf(":")+1), transToArray(jSONArray1.getJSONArray(key)));
            }
        }

        return jSONArray2;

    }


    //jsonArray转jsonArray
    public static JSONArray transToArray(JSONArray jSONArray1) {

        JSONArray jSONArray2 = new JSONArray();

        for (int i = 0; i < jSONArray1.length(); i++) {

            Object jArray = jSONArray1.getJSONObject(i);

            if (jArray.getClass().toString().endsWith("JSONObject")) {

                jSONArray2.put(transToLowerObject((JSONObject) jArray));

            } else if (jArray.getClass().toString().endsWith("JSONArray")) {

                jSONArray2.put(transToArray((JSONArray) jArray));
            }
        }
        return jSONArray2;
    }
}
