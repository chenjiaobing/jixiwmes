package com.base.modules.jeeoms.auth2.Walmart;


import com.base.modules.jeeoms.auth2.Walmart.model.OAuthResponse;
import com.base.modules.jeeoms.util.JsonUtil;
import okhttp3.*;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;
import org.json.XML;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * @program: eBey-demo
 * @description
 * @author: HuGoldWater
 * @create: 2019-08-01 16:44
 **/

public class OAuth2Api {

    private static final Logger logger = LoggerFactory.getLogger(OAuth2Api.class);


    /**
     * 根据授权url地址响应的code，去eBay获取token
     *
     * @param environment
     * @param code
     * @return
     * @throws IOException
     */
    public OAuthResponse exchangeCodeForAccessToken(WalmartEnvironment environment, String code) throws IOException {
        OkHttpClient client = new OkHttpClient();

        StringBuilder requestData = new StringBuilder();
        requestData.append("grant_type=authorization_code").append("&");
        requestData.append(String.format("code=%s",code)).append("&");
        requestData.append(String.format("client_id",environment.getClientId()));
        requestData.append(String.format("client_secret",environment.getClientsecret()));
        requestData.append(String.format("redirect_uri",environment.getRuName()));
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/x-www-form-urlencoded"), requestData.toString());
        Request request = new Request.Builder().url(environment.getTokenUrl())
                .header("Authorization", buildAuthorization(environment))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .post(requestBody)
                .build();
        System.out.println("重定向地址"+request);

        Response response = client.newCall(request).execute();
        System.out.println("重定向地址"+response);
        if (response.isSuccessful()) {
            return OAuth2Util.parseUserToken(response.body().string());
        } else {
            return OAuth2Util.handleError(response);
        }
    }

    /**
     * 刷新token
     *
     * @param environment
     * @param scopes
     * @return
     * @throws IOException
     */
    public OAuthResponse refreshToken(WalmartEnvironment environment, List<String> scopes, final String token) throws IOException {
        OkHttpClient client = new OkHttpClient();
        String scope = buildScopeForRequest(scopes).orElse("");
        StringBuilder requestData = new StringBuilder();
        requestData.append("grant_type=refresh_token").append("&");
        requestData.append("refresh_token=").append(token).append("&");
        requestData.append("scope=").append(scope);

        RequestBody requestBody = RequestBody.create(MediaType.parse("application/x-www-form-urlencoded"), requestData.toString());
        Request request = new Request.Builder().url(environment.getTokenUrl())
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Authorization", buildAuthorization(environment))
                .post(requestBody)
                .build();
        Response response = client.newCall(request).execute();
        if (response.isSuccessful()) {
            return OAuth2Util.parseUserToken(response.body().string());
        } else {
            return OAuth2Util.handleError(response);
        }
    }

    /**
     * 获取授权url
     *
     * @param environment 环境
     * @param
     * @param state
     * @return
     */
    public String generateUserAuthorizationUrl(WalmartEnvironment environment, Optional<String> state) {
        StringBuilder sb = new StringBuilder();
        sb.append(environment.getAuthorizeUrl()).append("?");
        sb.append("walmartCallbackUri=").append("https://login.account.wal-mart.com/authorize");
//        sb.append("client_id=").append(environment.getClientId()).append("&");
//        sb.append("").append(environment.get)
//        sb.append("redirect_uri=").append(environment.getRuName()).append("&");
        if (state.isPresent()) {
            sb.append("state=").append(state.get());
        }
        logger.debug("authorize_url=" + sb.toString());
        return sb.toString();
    }

    static Optional<String> buildScopeForRequest(List<String> scopes) {
        String scopeList = null;
        if (null != scopes && !scopes.isEmpty()) {
            scopeList = String.join("+", scopes);
        }
        return Optional.of(scopeList);
    }

    private String buildAuthorization(WalmartEnvironment environment) {
        StringBuilder sb = new StringBuilder();
//        sb.append("-SBX-d6caa7970-c681a6ab").append(":").append("SBX-fc08a6c8b780-aed4-4e8a-a37d-5e38");
        sb.append(environment.getClientId()).append(":").append(environment.getClientsecret());
        byte[] encodeBytes = Base64.getEncoder().encode(sb.toString().getBytes());
        return "Basic " + new String(encodeBytes);
    }


    //获取token
    public static String getToken(String clientSecret,String clientId,String tokenAPIURL,String svcName,String grantFeed) throws IOException {
        String str = clientId+ ":" + clientSecret;
        RequestConfig clientConfig = RequestConfig.custom().setConnectionRequestTimeout(30000).setSocketTimeout(30000).setConnectTimeout(30000).build();
        CloseableHttpClient client = HttpClients.custom().setDefaultRequestConfig(clientConfig).build();

        HttpPost httpPost = new HttpPost(tokenAPIURL);
        httpPost.addHeader("Authorization", "Basic " + org.apache.commons.codec.binary.Base64.encodeBase64String(str.getBytes()));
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
        httpGet.addHeader("Authorization", "Basic " + org.apache.commons.codec.binary.Base64.encodeBase64String(str.getBytes()));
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
































}
