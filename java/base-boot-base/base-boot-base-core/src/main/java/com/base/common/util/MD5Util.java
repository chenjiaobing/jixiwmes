package com.base.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * MD5 加密工具类
 * 支持指定编码格式的 MD5 加密
 *
 * @author base-boot
 */
public class MD5Util {

	private static final String[] HEX_DIGITS = {
			"0", "1", "2", "3", "4", "5", "6", "7",
			"8", "9", "a", "b", "c", "d", "e", "f"
	};

	/**
	 * 字节数组转十六进制字符串
	 */
	public static String byteArrayToHexString(byte[] b) {
		StringBuilder resultSb = new StringBuilder();
		for (byte value : b) {
			resultSb.append(byteToHexString(value));
		}
		return resultSb.toString();
	}

	/**
	 * 单个字节转十六进制
	 */
	private static String byteToHexString(byte b) {
		int n = b;
		if (n < 0) {
			n += 256;
		}
		int d1 = n / 16;
		int d2 = n % 16;
		return HEX_DIGITS[d1] + HEX_DIGITS[d2];
	}

	/**
	 * MD5 加密
	 * @param origin 原始字符串
	 * @param charset 编码格式（传 null 则使用 UTF-8）
	 * @return MD5 密文
	 */
	public static String MD5Encode(String origin, String charset) {
		if (origin == null) {
			return null;
		}

		try {
			MessageDigest md = MessageDigest.getInstance("MD5");
			if (charset == null || charset.isEmpty()) {
				return byteArrayToHexString(md.digest(origin.getBytes(StandardCharsets.UTF_8)));
			} else {
				return byteArrayToHexString(md.digest(origin.getBytes(charset)));
			}
		} catch (Exception e) {
			return null;
		}
	}
}