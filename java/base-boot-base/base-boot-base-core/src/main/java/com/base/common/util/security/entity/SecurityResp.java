package com.base.common.util.security.entity;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

/**
 * 安全加密接口响应实体
 * 用于加密接口返回：状态 + 加密数据
 *
 * @author base-boot
 */
@Data
public class SecurityResp {

    /**
     * 接口处理成功标识
     * true：成功 / false：失败
     */
    private Boolean success;

    /**
     * 接口返回的业务数据（加密/明文）
     */
    private JSONObject data;
}