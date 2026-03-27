package com.base.common.util.security.entity;

import lombok.Data;

/**
 * 数据签名请求参数实体
 * 用于生成数据签名（RSA签名）
 *
 * @author base-boot
 */
@Data
public class SecuritySignReq {

    /**
     * 待签名的原始数据
     */
    private String data;

    /**
     * 私钥（用于签名）
     */
    private String prikey;
}