package com.base.modules.jeeoms.auth2.Amazon;


import com.base.modules.jeeoms.auth2.ebay.model.OAuthResponse;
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
    public OAuthResponse exchangeCodeForAccessToken(AmazonEnvironment environment, String code) throws IOException {
        OkHttpClient client = new OkHttpClient();

        StringBuilder requestData = new StringBuilder();
        requestData.append(String.format("grant_type=authorization_code")).append("&");
        requestData.append(String.format("code=%s", code)).append("&");
        requestData.append(String.format("redirect_uri=%s",environment.getRuName())).append("&");
        requestData.append(String.format("client_id=%s", environment.getClientId())).append("&");
        requestData.append(String.format("client_secret=%s",environment.getClientSecret()));
        System.out.println("url--"+requestData);
        RequestBody requestBody = RequestBody.create(MediaType.parse("application/x-www-form-urlencoded;charset=UTF-8"), requestData.toString());
        Request request = new Request.Builder().url(environment.getTokenUrl())
                .header("Authorization", buildAuthorization(environment))
                .header("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8")
                .post(requestBody)
                .build();

        Response response = client.newCall(request).execute();
        // 获取的Token
        System.out.println(response);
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
     * @param
     * @return
     * @throws IOException
     */


    public OAuthResponse refreshToken(AmazonEnvironment environment,  final String token) throws IOException {
        OkHttpClient client = new OkHttpClient();
        StringBuilder requestData = new StringBuilder();
        requestData.append(String.format("grant_type=%s", environment.getGrantType())).append("&");
        requestData.append(String.format("client_id=%s", environment.getClientId())).append("&");
        requestData.append(String.format("client_secret=%s", environment.getClientSecret()));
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
     * @param state
     * @return
     */
    public String generateUserAuthorizationUrl(AmazonEnvironment environment, Optional<String> state) {
        StringBuilder sb = new StringBuilder();
        sb.append(environment.getAuthorizeUrl()).append("?");
        sb.append("scope=").append("profile:user_id").append("&");
        sb.append("response_type=").append("code").append("&");
        sb.append("client_id=").append(environment.getClientId()).append("&");
        sb.append("redirect_uri=").append(environment.getRuName());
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

    private String buildAuthorization(AmazonEnvironment environment) {
        StringBuilder sb = new StringBuilder();
        sb.append("amzn1.application-oa2-client.439936e7dbb54fcd8af8a8bc5d20a0b6").append(":").append("amzn1.oa2-cs.v1.1f9eed040ea7bee0d2c7ba1fbf3d5e194808b7e6848511266529a3b29c75e6b9");
        byte[] encodeBytes = Base64.getEncoder().encode(sb.toString().getBytes());
        return "Basic " + new String(encodeBytes);
    }
}
