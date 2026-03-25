package com.base.modules.jeeoms.auth2.Magento;


import com.base.modules.jeeoms.auth2.Walmart.model.OAuthResponse;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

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
    public OAuthResponse exchangeCodeForAccessToken(MagentoEnvironment environment, String code) throws IOException {
        OkHttpClient client = new OkHttpClient();

        StringBuilder requestData = new StringBuilder();
        requestData.append("grant_type=authorization_code").append("&");
        requestData.append(String.format("client_id=%s",environment.getCertId()));
        requestData.append(String.format("redirect_uri=%s", environment.getRuName())).append("&");
//        requestData.append(String.format("response_type=code",environment.getCertId()));
//        requestData.append(String.format("code=%s", code)).append("&");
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
    public OAuthResponse refreshToken(MagentoEnvironment environment, List<String> scopes, final String token) throws IOException {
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
    public String generateUserAuthorizationUrl(MagentoEnvironment environment, Optional<String> state) {
        StringBuilder sb = new StringBuilder();
        sb.append(environment.getAuthorizeUrl()).append("?");
        sb.append("client_id=").append(environment.getClientId()).append("&");
        sb.append("redirect_uri=").append(environment.getRuName());
        sb.append("scope=").append("openid").append("&");
        sb.append("response_type=").append("code").append("&");
        if (state.isPresent()) {
            sb.append("&").append("state=").append("state.get");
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

    private String buildAuthorization(MagentoEnvironment environment) {
        StringBuilder sb = new StringBuilder();
//        sb.append("-SBX-d6caa7970-c681a6ab").append(":").append("SBX-fc08a6c8b780-aed4-4e8a-a37d-5e38");
        sb.append("-SBX-d6caa7970-c681a6ab").append(":").append("SBX-0f0400688d9a-1394-4379-89ee-5426");
        byte[] encodeBytes = Base64.getEncoder().encode(sb.toString().getBytes());
        return "Basic " + new String(encodeBytes);
    }
}
