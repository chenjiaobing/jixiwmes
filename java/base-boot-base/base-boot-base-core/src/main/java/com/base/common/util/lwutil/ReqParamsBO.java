package com.base.common.util.lwutil;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * SAP 接口调用请求参数 BO
 * 用于封装调用外部接口所需的基础参数
 *
 * @author base-boot
 */
@Data
public class ReqParamsBO {

    /**
     * 接口请求地址 URL
     */
    private String url;

    /**
     * 接口编号/事务码（如：MMI002、MMI013）
     */
    private String znumb;

    /**
     * 接口认证密码
     */
    private String password;

    /**
     * 接口认证用户名
     */
    private String username;

    /**
     * 业务请求参数（动态JSON）
     */
    private JSONObject reqparams;

}