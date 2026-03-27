package com.base.common.util.lwutil;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.util.SpringContextHolder;
import com.base.common.util.StringUtil;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.RequestEntity;
import org.apache.commons.httpclient.methods.StringRequestEntity;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.base.entity.DiItLog;
import org.jeecg.modules.base.service.BaseCommonService;
import org.jeecg.modules.base.service.impl.BaseCommonServiceImpl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import static cn.hutool.core.date.DateTime.now;

/**
 * 外部系统接口调用工具类
 * 功能：统一调用 SRM / SAP 外部接口
 * 包含：请求发送、参数封装、接口日志记录、响应解析
 *
 * @author base-boot
 */
public class CallOutUtils {

    /**
     * 调用 SRM 发货单接口（DH 类型）
     *
     * @param bo        请求头参数
     * @param jsonArray 发货单数据
     * @return RetSrmDataBO 接口返回对象
     */
    public static RetSrmDataBO callOutSrm(ReqSrmParamBO bo, JSONArray jsonArray) {
        DiItLog log = new DiItLog();
        log.setCreateTime(now());
        String type = bo.getType();

        ReqSrmBodyBO body = new ReqSrmBodyBO();
        ReqSrmDataBO data = new ReqSrmDataBO();
        String json = "";

        // 类型=DH：组装发货单数据
        if ("DH".equals(type)) {
            String s = JSON.toJSONString(jsonArray);
            List<ReqSrmHeadBO> headBOList = JSONArray.parseArray(s, ReqSrmHeadBO.class);
            data.setHeadList(headBOList);
            body.setData(data);
            bo.setBody(body);
            json = JSON.toJSONString(bo);
        }

        // 日志记录
        String interface_code = bo.getInterface_code();
        log.setDiSdata(json);
        log.setMethod(interface_code);
        String stime = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
        log.setStime(stime);

        // 发送请求
        String s = sendSrmPost(bo, json);

        // 结束时间
        String etime = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
        log.setEtime(etime);
        log.setDiBack(s);

        // 解析返回
        JSONObject jsonObject = JSONObject.parseObject(s);
        RetSrmDataBO retSrmDataBO = jsonObject.toJavaObject(RetSrmDataBO.class);

        // 日志状态
        log.setAttr1("SRM");
        log.setType("OUT");
        String res = "";
        try {
            res = retSrmDataBO.getCode();
            res = res + retSrmDataBO.getMessage();
        } catch (Exception ignored) {
        }
        log.setDiDrunstatus(res);

        // 保存日志
        BaseCommonService bean = SpringContextHolder.getBean(BaseCommonServiceImpl.class);
        bean.addDiLog(log);

        return retSrmDataBO;
    }

    /**
     * 调用 SRM 质检接口（ZJ 类型）
     *
     * @param bo        请求参数
     * @param jsonArray 单据数据
     * @return RetSrmDataBO
     */
    public static RetSrmDataBO callOutSrm2(ReqSrmParamBO bo, JSONArray jsonArray) {
        DiItLog log = new DiItLog();
        log.setCreateTime(now());
        String type = bo.getType();

        ReqSrmBodyBO body = new ReqSrmBodyBO();
        ReqSrmDataBO data = new ReqSrmDataBO();
        String json = "";

        // 类型=ZJ：组装质检单数据
        if ("ZJ".equals(type)) {
            String s = JSON.toJSONString(jsonArray);
            List<ReqSrmHeadBO> headBOList = JSONArray.parseArray(s, ReqSrmHeadBO.class);
            data.setHeadList(headBOList);
            body.setData(data);
            body.setBusAccount(bo.getBus_account());
            body.setSimpleFlag("1");
            body.setInterfaceCode("saveQualityCheck");
            bo.setBody(body);
            json = JSON.toJSONString(bo);
        }

        // 日志
        String interface_code = bo.getInterface_code();
        log.setDiSdata(json);
        log.setMethod(interface_code);
        String stime = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
        log.setStime(stime);

        // 发送
        String s = sendSrmPost(bo, json);

        // 结束时间
        String etime = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
        log.setEtime(etime);
        log.setDiBack(s);

        // 解析
        JSONObject jsonObject = JSONObject.parseObject(s);
        RetSrmDataBO retSrmDataBO = jsonObject.toJavaObject(RetSrmDataBO.class);

        // 日志状态
        log.setAttr1("SRMZJ");
        log.setType("OUTZJ");
        String res = "";
        try {
            res = retSrmDataBO.getCode();
            res = res + retSrmDataBO.getMessage();
        } catch (Exception ignored) {
        }
        log.setDiDrunstatus(res);

        BaseCommonService bean = SpringContextHolder.getBean(BaseCommonServiceImpl.class);
        bean.addDiLog(log);

        return retSrmDataBO;
    }

    /**
     * 调用 SAP 接口（统一出口）
     *
     * @param bo      请求参数
     * @param uuid    日志ID
     * @param userName 操作人
     * @return RetDataBO
     */
    public static RetDataBO callOutSap(ReqParamsBO bo, String uuid, String userName) {
        DiItLog log = new DiItLog();

        // 生成UUID
        if (StringUtil.isEmpty(uuid)) {
            uuid = genSapUuid();
        }
        log.setId(uuid);
        log.setCreateTime(now());
        log.setCreateBy(userName);

        // 组装SAP固定参数
        String znumb = bo.getZnumb();
        JSONObject reqparams = bo.getReqparams();
        JSONObject params = new JSONObject();
        params.put("uuid", uuid);
        params.put("fsysid", "WMS");
        params.put("znumb", znumb);
        params.put("req", reqparams);
        String toJSONString = params.toJSONString();

        // 日志
        log.setDiSdata(toJSONString);
        log.setMethod(znumb);
        String stime = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
        log.setStime(stime);

        // 发送请求
        String s = sendPost(bo, toJSONString);

        // 解析
        JSONObject jsonObject = JSONObject.parseObject(s);
        RetDataBO retDataBO = jsonObject.toJavaObject(RetDataBO.class);

        // 结束时间
        String etime = DateUtils.getDate("yyyy-MM-dd HH:mm:ss");
        log.setEtime(etime);
        log.setDiBack(s);

        // 日志状态
        log.setAttr1("SAP");
        log.setType("OUT");
        String res = "";
        try {
            res = retDataBO.getMsgty();
            res = res + retDataBO.getSapnum();
        } catch (Exception ignored) {
        }
        log.setDiDrunstatus(res);

        BaseCommonService bean = SpringContextHolder.getBean(BaseCommonServiceImpl.class);
        bean.addDiLog(log);

        return retDataBO;
    }

    /**
     * 发送 POST 请求到 SRM（key+secret 认证）
     *
     * @param bo     请求配置
     * @param params 请求JSON
     * @return 接口返回字符串
     */
    public static String sendSrmPost(ReqSrmParamBO bo, String params) {
        InputStream inputStream = null;
        String requestUrl = bo.getUrl();
        String secret = bo.getSecret();
        String key = bo.getKey();

        try {
            HttpClient httpClient = new HttpClient();
            httpClient.getHttpConnectionManager().getParams().setConnectionTimeout(120000);
            httpClient.getHttpConnectionManager().getParams().setSoTimeout(120000);

            PostMethod postMethod = new PostMethod(requestUrl);
            postMethod.setRequestHeader("Content-Type", "application/json");
            postMethod.setRequestHeader("key", key);
            postMethod.setRequestHeader("secret", secret);

            RequestEntity requestEntity = new StringRequestEntity(params, "application/json", "UTF-8");
            postMethod.setRequestEntity(requestEntity);

            httpClient.executeMethod(postMethod);
            inputStream = postMethod.getResponseBodyAsStream();

            // 读取返回
            BufferedReader br = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            StringBuilder buffer = new StringBuilder();
            String temp;
            while ((temp = br.readLine()) != null) {
                buffer.append(temp);
            }
            return buffer.toString();

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 发送 POST 请求到 SAP（Basic Auth 认证）
     *
     * @param bo     请求配置
     * @param params 请求参数
     * @return 返回字符串
     */
    public static String sendPost(ReqParamsBO bo, String params) {
        InputStream inputStream = null;
        String requestUrl = bo.getUrl();
        String password = bo.getPassword();
        String username = bo.getUsername();

        try {
            HttpClient httpClient = new HttpClient();
            httpClient.getHttpConnectionManager().getParams().setConnectionTimeout(120000);
            httpClient.getHttpConnectionManager().getParams().setSoTimeout(120000);

            PostMethod postMethod = new PostMethod(requestUrl);
            postMethod.setRequestHeader("Content-Type", "application/json");

            // Basic Auth 认证
            String auth = username + ":" + password;
            String encode = Base64.getUrlEncoder().encodeToString(auth.getBytes());
            postMethod.setRequestHeader("Authorization", "Basic " + encode);

            RequestEntity requestEntity = new StringRequestEntity(params, "application/json", "UTF-8");
            postMethod.setRequestEntity(requestEntity);

            httpClient.executeMethod(postMethod);
            inputStream = postMethod.getResponseBodyAsStream();

            // 读取返回
            BufferedReader br = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            StringBuilder buffer = new StringBuilder();
            String temp;
            while ((temp = br.readLine()) != null) {
                buffer.append(temp);
            }
            return buffer.toString();

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 生成 SAP 接口 UUID（时间戳格式：yyyyMMddHHmmss）
     */
    private static String genSapUuid() {
        Date date = new Date();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        return simpleDateFormat.format(date);
    }

    /**
     * 测试方法（已注释）
     */
    public static void main(String[] args) {
    }

}