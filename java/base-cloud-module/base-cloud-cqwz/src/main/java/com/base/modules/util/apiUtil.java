package com.base.modules.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import com.base.common.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Slf4j
public class apiUtil {

    public static final String MSG = "CODE";

    public static final String AK = "ba4f8600bdc84dc29f488ba54aea6ecd";

    public static final String SK = "NDc2YmFlODY5MzhiNzNiNw";

    //Post参数路径
    public static String sendPostRequest2(String baseUrl) throws Exception {
        URL url = new URL(baseUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST"); // 设置请求方法为POST

        int responseCode = connection.getResponseCode();
        System.out.println("Response Code: " + responseCode);
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String response = reader.readLine();
            log.info("响应报文：" + response);
            return response;
        } else {
            return "POST request failed with response code: " + responseCode;
        }
    }

    //Post参数路径
    public static String sendPostRequest(String url, String requestBody) throws Exception {
        URL obj = new URL(url);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        con.setRequestMethod("POST");
        con.setDoOutput(true);

        try (OutputStream os = con.getOutputStream()) {
            byte[] input = requestBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int responseCode = con.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            try (InputStream is = con.getInputStream()) {
                return convertStreamToString(is);
            }
        } else {
            return "POST request failed with response code: " + responseCode;
        }
    }

    // 将输入流转换为字符串
    private static String convertStreamToString(InputStream is) throws Exception {
        StringBuilder sb = new StringBuilder();
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = is.read(buffer)) != -1) {
            sb.append(new String(buffer, 0, bytesRead, StandardCharsets.UTF_8));
        }
        return sb.toString();
    }

    public static CQWZResult PostApi(String url, JSONObject jsonObject){
        String body="";
        try {
            //创建httpclient对象
            CloseableHttpClient client = HttpClients.createDefault();
            HttpPost httpPost = new HttpPost(url);

//            //请求头
//            try {
//                //时间戳
//                String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
//                String concatenatedStr = AK + SK + timestamp;
//                String md5Hash = generateMD5(concatenatedStr);
//                httpPost.setHeader("ak",AK);
//                if (StringUtil.isEmpty(md5Hash)){
//                    return CQWZResult.error("MD5加密失败");
//                }
//                httpPost.setHeader("signature",md5Hash);
//                httpPost.setHeader("reqtime",timestamp);
//
//                System.out.println(md5Hash);
//            } catch (NoSuchAlgorithmException e) {
//                e.printStackTrace();
//            }

            //装填参数
            httpPost.setEntity(new StringEntity(jsonObject.toString(), ContentType.create("application/json", "utf-8")));
            client = HttpClients.custom().disableAutomaticRetries().build();
            CloseableHttpResponse execute = client.execute(httpPost);
            int statusCode = execute.getStatusLine().getStatusCode();
            //获取结果实体
            HttpEntity entity = execute.getEntity();
            if (entity != null) {
                //按指定编码转换结果实体为String类型
                body = EntityUtils.toString(entity, "utf-8");
            }
            EntityUtils.consume(entity);
            //释放链接
            execute.close();
            if(statusCode == 200){
                JSONObject parse = JSONObject.parseObject(body);
                String code = parse.getString("CODE");
                String MSG = parse.getString("MSG");
                if (code.equals("000")){
                    JSONArray dataset = parse.getJSONArray("DATASET");
                    return CQWZResult.OK(dataset);
                }else {
                    return CQWZResult.error(code,MSG);
                }
            }else {
                return CQWZResult.error(String.valueOf(statusCode),body);
            }

        }catch (Exception e){
            return CQWZResult.error("请求出错");
        }
    }

    public static Result GetApi(String url, JSONObject jsonObject){
        String body="";
        try {
            //创建httpclient对象
            CloseableHttpClient client = HttpClients.createDefault();
            HttpPost httpPost = new HttpPost(url);
            //装填参数
            //StringEntity s = new StringEntity(jsonObject.toString(), "utf-8");
            httpPost.setEntity(new StringEntity(jsonObject.toString(), ContentType.create("application/json", "utf-8")));
            //httpPost.setEntity(s);
            client = HttpClients.custom().disableAutomaticRetries().build();
            // parse response
            CloseableHttpResponse execute = client.execute(httpPost);
            int statusCode = execute.getStatusLine().getStatusCode();
            //获取结果实体
            HttpEntity entity = execute.getEntity();
            if (entity != null) {
                //按指定编码转换结果实体为String类型
                body = EntityUtils.toString(entity, "utf-8");
            }
            EntityUtils.consume(entity);
            //释放链接
            execute.close();
            Object parse = JSONObject.parse(body);
            if (statusCode == 200){
                return Result.OK(body);
            }
            return Result.error("信息错误");
        }catch (Exception e){

        }
        return Result.error("信息错误错误");
    }



    public static String generateMD5(String str) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(str.getBytes());
        byte[] digest = md.digest();

        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b & 0xff));
        }

        return sb.toString();
    }
}
