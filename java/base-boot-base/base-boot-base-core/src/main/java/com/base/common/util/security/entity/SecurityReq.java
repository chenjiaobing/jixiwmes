package com.base.common.util.security.entity;

import lombok.Data;

/**
 * 安全加密请求参数实体
 * 用于接口加密传输：封装密文、公钥、签名、临时密钥
 *
 * @author base-boot
 */
@Data
public class SecurityReq {

    /**
     * 加密后的业务数据（通常是AES加密后的结果）
     */
    private String data;

    /**
     * 公钥（用于验签/加密）
     */
    private String pubKey;

    /**
     * 签名数据（防篡改）
     */
    private String signData;

    /**
     * 加密后的AES临时密钥
     */
    private String aesKey;
}