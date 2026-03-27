package com.base.common.util.encryption;

import org.apache.shiro.codec.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * AES 加密解密工具类
 * 采用：AES-128-CBC 模式 + NoPadding 填充
 * 要求：密钥 KEY 和 偏移量 IV 必须为 **16 位字符**
 *
 * @author base-boot
 */
public class AesEncryptUtil {

    /**
     * 加密密钥（16位字符）
     * 从 EncryptedString 中读取，用于 AES-128
     */
    private static final String KEY = EncryptedString.key;

    /**
     * 加密偏移量（16位字符，CBC 模式必需）
     */
    private static final String IV = EncryptedString.iv;

    // -------------------------------------------------------------------------
    // 对外核心方法：使用默认 KEY/IV 加密/解密
    // -------------------------------------------------------------------------

    /**
     * AES 加密（使用默认密钥和偏移量）
     *
     * @param data 明文
     * @return 加密后的 Base64 字符串
     * @throws Exception 加密异常
     */
    public static String encrypt(String data) throws Exception {
        return encrypt(data, KEY, IV);
    }

    /**
     * AES 解密（使用默认密钥和偏移量）
     *
     * @param data 加密后的 Base64 字符串
     * @return 明文
     * @throws Exception 解密异常
     */
    public static String desEncrypt(String data) throws Exception {
        return desEncrypt(data, KEY, IV);
    }

    // -------------------------------------------------------------------------
    // 底层实现：自定义 KEY/IV
    // -------------------------------------------------------------------------

    /**
     * AES 加密方法（CBC 模式 / NoPadding 填充）
     * 会自动补齐数据长度为 16 字节的倍数
     *
     * @param data 明文字符串
     * @param key  密钥（16位）
     * @param iv   偏移量（16位）
     * @return Base64 编码的密文
     * @throws Exception 加密异常
     */
    public static String encrypt(String data, String key, String iv) throws Exception {
        try {
            // 加密实例：AES/CBC/NoPadding
            Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
            int blockSize = cipher.getBlockSize();

            byte[] dataBytes = data.getBytes();
            int plaintextLength = dataBytes.length;

            // NoPadding 模式下，数据长度必须是块大小的倍数，不足则补 0
            if (plaintextLength % blockSize != 0) {
                plaintextLength = plaintextLength + (blockSize - (plaintextLength % blockSize));
            }

            byte[] plaintext = new byte[plaintextLength];
            // 拷贝原数据到新数组（不足部分自动补 0）
            System.arraycopy(dataBytes, 0, plaintext, 0, dataBytes.length);

            // 构建密钥、偏移量
            SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes());

            // 初始化加密模式
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            byte[] encrypted = cipher.doFinal(plaintext);

            // 返回 Base64 字符串
            return Base64.encodeToString(encrypted);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * AES 解密方法
     *
     * @param data 加密后的 Base64 字符串
     * @param key  密钥（16位）
     * @param iv   偏移量（16位）
     * @return 解密后的明文字符串
     * @throws Exception 解密异常
     */
    public static String desEncrypt(String data, String key, String iv) throws Exception {
        try {
            // Base64 解码
            byte[] encrypted1 = Base64.decode(data);

            Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
            SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes());

            // 初始化解密模式
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

            byte[] original = cipher.doFinal(encrypted1);
            return new String(original);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}