package com.base.modules.api.connector;

import com.base.modules.api.constant.MIMEType;
import com.base.modules.api.constant.Request;
import com.base.modules.api.constant.SystemConst;
import com.base.modules.api.util.CommonUtil;

import java.io.File;
import java.io.FileInputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;



public class HttpConnector {
    //TODO Long2023/7/2 update public static String JKS_PATH = "./jks/admin.jks", JKS_PWD = "11111111", ALIAS = "051@administrator@z01@1 (cfca test oca1)";
//    public static String JKS_PATH = "C:/CFCA/anxinsign.jks", JKS_PWD = "test123456", ALIAS = "anxinsign";
    public static String JKS_PATH = "C:/CFCA/jks/qjkj.jks", JKS_PWD = "qjkj8888", ALIAS = "anxinsign";
    public static String SCER_PATH = "./jks/LYX@anxinSignTest@Z123456@1.sm2";
    public static String SCER_PASS = "cfca1234";
    //TODO Long 2023/7/2 update public static String TRUST_JKS_PATH = "./jks/CFCA_TEST_SM2_OCA1.cer";
    public static String TRUST_JKS_PATH = "C:/CFCA/jks/qjkj.cer";

    public String url = "https://cs.anxinsign.com/FEP/", channel = "Pro";
//    public String url = "https://210.74.42.33:9443/FEP/", channel = "Test";

    public int connectTimeout = 3000, readTimeout = 10000;
    public boolean isSSL = true;
    public String keyStorePath = JKS_PATH, keyStorePassword = JKS_PWD;
    public String trustStorePath = JKS_PATH, trustStorePassword = JKS_PWD;
    public String scerPath = SCER_PATH, scerPass = SCER_PASS, trustStoreSm2Path = TRUST_JKS_PATH;

    private HttpClient httpClient;

    public void init() {
        httpClient = new HttpClient();
        httpClient.config.connectTimeout = connectTimeout;
        httpClient.config.readTimeout = readTimeout;
        httpClient.httpConfig.userAgent = "TrustSign FEP";
        httpClient.httpConfig.contentType = MIMEType.FORM;
        httpClient.httpConfig.accept = MIMEType.JSON;
        try {
            if (isSSL) {
                httpClient.initSSL(keyStorePath, keyStorePassword.toCharArray(), trustStorePath, trustStorePassword.toCharArray());
                // httpClient.initSM2SSL(scerPath, scerPass, scerPath, scerPass, trustStoreSm2Path);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!url.endsWith("/")) {
            url += "/";
        }
    }

    public String post(String uri, String data, String signature) {
        return deal(uri, "POST", prepare(data, signature, null));
    }

    public String post(String uri, String data, String signature, Map<String, String> map) {
        return deal(uri, "POST", prepare(data, signature, map));
    }

    public String post(String uri, String data, String signature, File file) {
        return dealFile(uri, "POST", data, file, signature);
    }

    public byte[] getFile(String uri) {
        HttpURLConnection connection = null;
        try {
            connection = httpClient.connect(url + uri, "GET");

            int responseCode = httpClient.send(connection, null);
            System.out.println("responseCode:" + responseCode);
            if (responseCode != 200) {
                System.out.println(CommonUtil.getString(httpClient.receive(connection)));
                return null;
            }
            return httpClient.receive(connection);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            httpClient.disconnect(connection);
        }
    }

    private String prepare(String data, String signature, Map<String, String> map) {
        try {
            StringBuilder request = new StringBuilder();
            request.append(Request.CHANNEL).append("=").append(URLEncoder.encode(channel, SystemConst.DEFAULT_CHARSET));
            if (CommonUtil.isNotEmpty(data)) {
                request.append("&").append(Request.DATA).append("=").append(URLEncoder.encode(data, SystemConst.DEFAULT_CHARSET));
            }
            if (CommonUtil.isNotEmpty(signature)) {
                request.append("&").append(Request.SIGNATURE).append("=").append(URLEncoder.encode(signature, SystemConst.DEFAULT_CHARSET));
            }
            // 如果要返回英文错误信息需要加上这个参数
            // request.append("&").append(Request.LOCALE).append("=").append(URLEncoder.encode(Locale.US.toString(), SystemConst.DEFAULT_CHARSET));
            if (CommonUtil.isNotEmpty(map)) {
                for (Entry<String, String> pair : map.entrySet()) {
                    request.append("&").append(pair.getKey()).append("=")
                            .append(pair.getValue() == null ? "" : URLEncoder.encode(pair.getValue(), SystemConst.DEFAULT_CHARSET));
                }
            }
            return request.toString();
        } catch (UnsupportedEncodingException e) {
            return null;
        }
    }

    private String deal(String uri, String method, String request) {
        HttpURLConnection connection = null;
        try {
            connection = httpClient.connect(url + uri, method);
            int responseCode = httpClient.send(connection, request == null ? null : CommonUtil.getBytes(request));
            System.out.println("responseCode:" + responseCode);
            return CommonUtil.getString(httpClient.receive(connection));
        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage();
        } finally {
            httpClient.disconnect(connection);
        }
    }

    private String dealFile(String uri, String method, String request, File file, String signature) {
        HttpURLConnection connection = null;
        try (FileInputStream is = new FileInputStream(file)) {
            connection = httpClient.connect(url + uri, method);
            Map<String, String> paramMap = new HashMap<>(4);
            paramMap.put(Request.DATA, request);
            paramMap.put(Request.SIGNATURE, signature);
            int responseCode = httpClient.sendFile(connection, paramMap, is, file.getName(), MIMEType.PDF);
            System.out.println("responseCode:" + responseCode);
            return CommonUtil.getString(httpClient.receive(connection));
        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage();
        } finally {
            httpClient.disconnect(connection);
        }
    }
}
