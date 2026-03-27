package com.base.common.util.security.entity;

import lombok.Data;

/**
 * 密钥对实体类
 * 用于存储非对称加密（RSA）的公钥和私钥
 *
 * @author base-boot
 */
@Data
public class MyKeyPair {

    /**
     * 私钥（用于解密、签名）
     */
    private String priKey;

    /**
     * 公钥（用于加密、验签）
     */
    private String pubKey;
}