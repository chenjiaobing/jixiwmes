package com.base.common.util.encryption;

import lombok.Data;

/**
 * AES 加密 固定密钥/偏移量 配置类
 * 说明：存储 AES-CBC 模式使用的 key 和 iv
 * 要求：必须为 16 位字符串（AES-128）
 *
 * @author base-boot
 */
@Data
public class EncryptedString {

    /**
     * AES 加密密钥
     * 长度：必须 16 个字符（AES-128）
     */
    public static final String key = "1234567890adbcde";

    /**
     * AES 加密偏移量（CBC 模式必需）
     * 长度：必须 16 个字符
     */
    public static final String iv = "1234567890hjlkew";
}