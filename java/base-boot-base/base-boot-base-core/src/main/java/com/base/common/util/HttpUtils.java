package com.base.common.util;

import lombok.var;
import org.apache.commons.io.IOUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * HTTP 请求工具类（支持 HTTP/HTTPS、GET/POST、文件下载）
 * 使用连接池，线程安全，适合生产环境
 *
 * @author base-boot
 * @date 2021/11/2 4:35 下午
 */
public class HttpUtils {
    private static final Logger logger = LoggerFactory.getLogger(HttpUtils.class);

    // 连接池配置
    private static final PoolingHttpClientConnectionManager CONNECTION_MANAGER;
    private static final RequestConfig DEFAULT_REQUEST_CONFIG;
    private static final int MAX_TIMEOUT = 50000;

    static {
        // 初始化连接池
        CONNECTION_MANAGER = new PoolingHttpClientConnectionManager();
        CONNECTION_MANAGER.setMaxTotal(100);
        CONNECTION_MANAGER.setDefaultMaxPerRoute(100);
        CONNECTION_MANAGER.setValidateAfterInactivity(5000);

        // 默认请求配置
        DEFAULT_REQUEST_CONFIG = RequestConfig.custom()
                .setConnectTimeout(MAX_TIMEOUT)
                .setSocketTimeout(MAX_TIMEOUT)
                .setConnectionRequestTimeout(MAX_TIMEOUT)
                .build();
    }

    // ===================== GET 请求 =====================
    public static String doGet(String url) {
        return doGet(url, new HashMap<>());
    }

    /**
     * 发送 GET 请求（HTTP），不带输入数据
     *
     * @param url
     * @return
     */
    public static String doGet(String url,int timeOut) throws IOException {

        return doGet(url, new HashMap<>(),timeOut);
    }

    public static String doGet(String url, Map<String, Object> params) {
        try {
            return doGet(url, params, MAX_TIMEOUT);
        } catch (IOException e) {
            logger.error("GET 请求异常", e);
            return null;
        }
    }

    public static String doGet(String url, Map<String, Object> params, int timeout) throws IOException {
        String apiUrl = buildGetUrl(url, params);
        CloseableHttpClient client = getHttpClient(apiUrl);

        HttpGet httpGet = new HttpGet(apiUrl);
        httpGet.setConfig(buildRequestConfig(timeout));
        HttpResponse response = client.execute(httpGet);
        HttpEntity entity = response.getEntity();

        if (entity != null) {
            try (InputStream is = entity.getContent()) {
                return IOUtils.toString(is, StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    // ===================== 文件下载 =====================
    public static ByteArrayResource downfile(String url, Map<String, Object> params, String token) {
        String apiUrl = buildGetUrl(url, params);
        CloseableHttpClient client = getHttpClient(apiUrl);

        try {
            HttpGet httpGet = new HttpGet(apiUrl);
            httpGet.addHeader("X-Access-Token", token);
            httpGet.addHeader("USER-AGENT", "Chrome");

            try (CloseableHttpResponse response = client.execute(httpGet)) {
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    try (InputStream is = entity.getContent()) {
                        return new ByteArrayResource(IOUtils.toByteArray(is));
                    }
                }
            }
        } catch (IOException e) {
            logger.error("文件下载失败", e);
        }
        return null;
    }

    // ===================== POST 请求 =====================
    public static String doPost(String apiUrl) {
        return doPost(apiUrl, new HashMap<>());
    }

    public static String doPost(String apiUrl, Map<String, Object> params) {
        CloseableHttpClient client = getHttpClient(apiUrl);
        HttpPost httpPost = new HttpPost(apiUrl);
        httpPost.setConfig(DEFAULT_REQUEST_CONFIG);

        try {
            // form 表单参数
            var pairList = new ArrayList<NameValuePair>();
            params.forEach((k, v) ->
                    pairList.add(new BasicNameValuePair(k, v == null ? "" : v.toString()))
            );
            httpPost.setEntity(new UrlEncodedFormEntity(pairList, StandardCharsets.UTF_8));
            httpPost.setHeader("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");

            try (CloseableHttpResponse response = client.execute(httpPost)) {
                return EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            logger.error("POST 请求异常", e);
            return null;
        }
    }

    public static String doPost(String apiUrl, String json) {
        CloseableHttpClient client = getHttpClient(apiUrl);
        HttpPost httpPost = new HttpPost(apiUrl);
        httpPost.setConfig(DEFAULT_REQUEST_CONFIG);

        try {
            StringEntity entity = new StringEntity(json, StandardCharsets.UTF_8);
            entity.setContentType("application/json;charset=utf-8");
            httpPost.setEntity(entity);

            try (CloseableHttpResponse response = client.execute(httpPost)) {
                String result = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                logger.info("POST JSON 返回: {}", result);
                return result;
            }
        } catch (IOException e) {
            logger.error("POST JSON 请求异常", e);
            return null;
        }
    }

    // ===================== 工具方法 =====================
    private static String buildGetUrl(String url, Map<String, Object> params) {
        if (params == null || params.isEmpty()) {
            return url;
        }

        StringBuilder sb = new StringBuilder(url);
        sb.append("?");
        params.forEach((k, v) -> sb.append(k).append("=").append(v).append("&"));
        return sb.deleteCharAt(sb.length() - 1).toString();
    }

    private static CloseableHttpClient getHttpClient(String url) {
        if (url.startsWith("https")) {
            return HttpClients.custom()
                    .setSSLSocketFactory(createSSLFactory())
                    .setConnectionManager(CONNECTION_MANAGER)
                    .setDefaultRequestConfig(DEFAULT_REQUEST_CONFIG)
                    .build();
        } else {
            return HttpClients.createDefault();
        }
    }

    private static RequestConfig buildRequestConfig(int timeout) {
        return RequestConfig.custom()
                .setConnectTimeout(timeout)
                .setSocketTimeout(timeout)
                .setConnectionRequestTimeout(timeout)
                .build();
    }

    /**
     * 创建忽略证书的 SSL 工厂
     */
    private static SSLConnectionSocketFactory createSSLFactory() {
        try {
            SSLContext sslContext = new SSLContextBuilder()
                    .loadTrustMaterial(null, (chain, authType) -> true)
                    .build();

            return new SSLConnectionSocketFactory(sslContext, (host, session) -> true);
        } catch (GeneralSecurityException e) {
            logger.error("SSL 初始化失败", e);
            return null;
        }
    }
}