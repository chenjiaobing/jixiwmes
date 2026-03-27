package com.base.common.util;

import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import com.base.config.StaticConfig;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.SpringContextUtils;

/**
 * 阿里云短信发送工具类
 * 支持登录、注册、找回密码、会议通知、计划通知等短信模板
 *
 * @author base-boot
 */
@Slf4j
public class DySmsHelper {

    // 产品名称（阿里云固定）
    private static final String PRODUCT = "Dysmsapi";
    // 产品域名（阿里云固定）
    private static final String DOMAIN = "dysmsapi.aliyuncs.com";
    // 区域
    private static final String REGION = "cn-hangzhou";

    /**
     * 发送短信
     *
     * @param phone            手机号
     * @param templateParamJson 模板参数
     * @param dySmsEnum        短信模板枚举
     * @return 是否发送成功
     * @throws ClientException 阿里云SDK异常
     */
    public static boolean sendSms(String phone, JSONObject templateParamJson, DySmsEnum dySmsEnum) throws ClientException {
        // 设置超时时间
        System.setProperty("sun.net.client.defaultConnectTimeout", "10000");
        System.setProperty("sun.net.client.defaultReadTimeout", "10000");

        // 从配置类获取密钥
        StaticConfig staticConfig = SpringContextUtils.getBean(StaticConfig.class);
        String accessKeyId = staticConfig.getAccessKeyId();
        String accessKeySecret = staticConfig.getAccessKeySecret();

        // 初始化客户端
        IClientProfile profile = DefaultProfile.getProfile(REGION, accessKeyId, accessKeySecret);
        DefaultProfile.addEndpoint(REGION, REGION, PRODUCT, DOMAIN);
        IAcsClient acsClient = new DefaultAcsClient(profile);

        // 校验参数
        validateParam(templateParamJson, dySmsEnum);

        // 组装请求
        SendSmsRequest request = new SendSmsRequest();
        request.setPhoneNumbers(phone);
        request.setSignName(dySmsEnum.getSignName());
        request.setTemplateCode(dySmsEnum.getTemplateCode());
        request.setTemplateParam(templateParamJson.toJSONString());

        // 发送短信
        SendSmsResponse response = acsClient.getAcsResponse(request);
        log.info("短信发送结果：code={}, message={}, requestId={}, bizId={}",
                response.getCode(),
                response.getMessage(),
                response.getRequestId(),
                response.getBizId());

        // 返回结果
        return "OK".equals(response.getCode());
    }

    /**
     * 校验短信模板参数是否完整
     */
    private static void validateParam(JSONObject templateParamJson, DySmsEnum dySmsEnum) {
        String[] requiredKeys = dySmsEnum.getKeys().split(",");
        for (String key : requiredKeys) {
            if (!templateParamJson.containsKey(key)) {
                throw new RuntimeException("短信模板缺少必需参数：" + key);
            }
        }
    }
}