package com.base.common.util;

import com.alibaba.fastjson.JSONObject;
import com.base.common.api.vo.Result;
import org.jeecg.common.util.SpringContextUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/**
 * 动态表单 RESTful 接口调用工具类
 * 通过 REST 风格接口操纵 desform（动态表单）数据
 * 支持：查询单条、新增、编辑、删除
 *
 * @author sunjianlei
 */
public class RestDesformUtil {

    /**
     * 服务域名（从 SpringContext 中获取）
     */
    private static String domain = null;

    /**
     * 项目上下文路径 context-path
     */
    private static String path = null;

    /**
     * 静态代码块：初始化域名、上下文路径
     */
    static {
        domain = SpringContextUtils.getDomain();
        path = oConvertUtils.getString(SpringContextUtils.getApplicationContext().getEnvironment().getProperty("server.servlet.context-path"));
    }

    /**
     * 查询单条动态表单数据
     *
     * @param desformCode 动态表单编码
     * @param dataId      数据ID
     * @param token       登录令牌
     * @return Result 统一返回结果
     */
    public static Result queryOne(String desformCode, String dataId, String token) {
        String url = getBaseUrl(desformCode, dataId).toString();
        HttpHeaders headers = getHeaders(token);
        ResponseEntity<JSONObject> result = RestUtil.request(url, HttpMethod.GET, headers, null, null, JSONObject.class);
        return packageReturn(result);
    }

    /**
     * 新增一条动态表单数据
     *
     * @param desformCode 动态表单编码
     * @param formData    表单数据JSON
     * @param token       登录令牌
     * @return Result
     */
    public static Result addOne(String desformCode, JSONObject formData, String token) {
        return addOrEditOne(desformCode, formData, token, HttpMethod.POST);
    }

    /**
     * 修改一条动态表单数据
     *
     * @param desformCode 动态表单编码
     * @param formData    表单数据JSON
     * @param token       登录令牌
     * @return Result
     */
    public static Result editOne(String desformCode, JSONObject formData, String token) {
        return addOrEditOne(desformCode, formData, token, HttpMethod.PUT);
    }

    /**
     * 新增 / 修改 共用方法
     *
     * @param desformCode 表单编码
     * @param formData    表单数据
     * @param token       token
     * @param method      请求方式 POST / PUT
     * @return Result
     */
    private static Result addOrEditOne(String desformCode, JSONObject formData, String token, HttpMethod method) {
        String url = getBaseUrl(desformCode).toString();
        HttpHeaders headers = getHeaders(token);
        ResponseEntity<JSONObject> result = RestUtil.request(url, method, headers, null, formData, JSONObject.class);
        return packageReturn(result);
    }

    /**
     * 删除一条动态表单数据
     *
     * @param desformCode 动态表单编码
     * @param dataId      数据ID
     * @param token       登录令牌
     * @return Result
     */
    public static Result removeOne(String desformCode, String dataId, String token) {
        String url = getBaseUrl(desformCode, dataId).toString();
        HttpHeaders headers = getHeaders(token);
        ResponseEntity<JSONObject> result = RestUtil.request(url, HttpMethod.DELETE, headers, null, null, JSONObject.class);
        return packageReturn(result);
    }

    /**
     * 封装返回结果：将 ResponseEntity 转为系统统一 Result
     */
    private static Result packageReturn(ResponseEntity<JSONObject> result) {
        if (result.getBody() != null) {
            return result.getBody().toJavaObject(Result.class);
        }
        return Result.error("操作失败，接口未返回数据");
    }

    /**
     * 获取动态表单接口基础URL：/desform/api
     */
    private static StringBuilder getBaseUrl() {
        StringBuilder builder = new StringBuilder(domain).append(path);
        builder.append("/desform/api");
        return builder;
    }

    /**
     * 获取带表单编码和数据ID的URL
     */
    private static StringBuilder getBaseUrl(String desformCode, String dataId) {
        StringBuilder builder = getBaseUrl();
        builder.append("/").append(desformCode);
        if (dataId != null) {
            builder.append("/").append(dataId);
        }
        return builder;
    }

    /**
     * 获取只带表单编码的URL
     */
    private static StringBuilder getBaseUrl(String desformCode) {
        return getBaseUrl(desformCode, null);
    }

    /**
     * 获取请求头信息（JSON格式、Token）
     */
    private static HttpHeaders getHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        String mediaType = MediaType.APPLICATION_JSON_UTF8_VALUE;
        headers.setContentType(MediaType.parseMediaType(mediaType));
        headers.set("Accept", mediaType);
        headers.set("X-Access-Token", token);
        return headers;
    }

}