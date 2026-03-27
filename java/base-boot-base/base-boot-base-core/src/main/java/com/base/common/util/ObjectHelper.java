package com.base.common.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 通用工具类
 *
 * @author base-boot
 */
public class ObjectHelper {
    private static final Logger logger = LoggerFactory.getLogger(ObjectHelper.class);

    /**
     * 比较两个对象是否相等（空安全）
     */
    public static boolean isEquals(Object object1, Object object2) {
        if (object1 == object2) {
            return true;
        }
        return object1 != null && object1.equals(object2);
    }

    /**
     * 比较字符串（忽略大小写）
     */
    public static boolean equalsIgnorecase(String s1, String s2) {
        if (s1 == s2) {
            return true;
        }
        return s1 != null && s1.equalsIgnoreCase(s2);
    }

    /**
     * 判断对象是否为空（空安全）
     */
    public static boolean isEmpty(Object obj) {
        if (obj == null) {
            return true;
        }

        if (obj instanceof Map) {
            return ((Map<?, ?>) obj).isEmpty();
        }

        if (obj instanceof Collection) {
            return ((Collection<?>) obj).isEmpty();
        }

        if (obj instanceof CharSequence) {
            String str = obj.toString();
            return "null".equalsIgnoreCase(str) || str.trim().isEmpty();
        }

        if (obj.getClass().isArray()) {
            Object[] array = (Object[]) obj;
            for (Object o : array) {
                if (isNotEmpty(o)) {
                    return false;
                }
            }
            return true;
        }

        return false;
    }

    public static boolean isNotEmpty(Object obj) {
        return !isEmpty(obj);
    }

    /**
     * 邮箱格式校验
     */
    public static boolean isEmailFormat(String email) {
        if (isEmpty(email)) {
            return false;
        }
        String regex = "^([a-z0-9A-Z]+[-|.]?)+[a-z0-9A-Z]@([a-z0-9A-Z]+(-[a-z0-9A-Z]+)?\\.)+[a-zA-Z]{2,}$";
        return Pattern.matches(regex, email);
    }

    /**
     * 简单邮箱校验
     */
    public static boolean isEmailAdressFormat(String email) {
        if (isEmpty(email)) {
            return false;
        }
        String regex = "\\w+@(\\w+\\.)+[a-z]{2,3}";
        return Pattern.matches(regex, email);
    }

    /**
     * JSONP 包装
     */
    public static String objectToJson(String str, String jsonCallBack) {
        return jsonCallBack + "('" + str + "')";
    }

    public static String objectToJson(Boolean flag, String jsonCallBack) {
        return jsonCallBack + "(" + flag + ")";
    }

    /**
     * 判断对象是否实现指定接口
     */
    public static boolean isImplement(Object obj, Class<?> type) {
        if (obj == null || type == null || !type.isInterface()) {
            return false;
        }
        Class<?>[] interfaces = obj.getClass().getInterfaces();
        for (Class<?> clz : interfaces) {
            if (clz.equals(type)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 编码转换 UTF-8 → target
     */
    public static String decodeFromUtfToCode(String source, String code) {
        if (isEmpty(source)) {
            return null;
        }
        try {
            return new String(source.getBytes(StandardCharsets.UTF_8), code);
        } catch (Exception e) {
            logger.error("编码转换失败", e);
            return source;
        }
    }

    public static String decodeFromUtfToCode(String source) {
        return decodeFromUtfToCode(source, "iso-8859-1");
    }

    /**
     * 获取小数位数
     */
    public static int fractionsByString(String judgeStr) {
        if (isEmpty(judgeStr) || !judgeStr.matches("([0-9]+.[0-9]+|[0-9]+)")) {
            return -1;
        }
        String[] parts = judgeStr.split("\\.");
        return parts.length == 2 ? parts[1].length() : 0;
    }

    /**
     * 车牌校验
     */
    public static boolean match(String str) {
        if (isEmpty(str)) {
            return false;
        }
        String regex = "^[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼][A-Z][A-Z0-9]{4}[A-Z0-9挂港澳]$";
        return Pattern.matches(regex, str);
    }

    /**
     * 身份证校验
     */
    public static boolean idCar(String str) {
        if (isEmpty(str)) {
            return false;
        }
        String regex = "^[1-9][0-9]{5}(19|20)[0-9]{2}((01|03|05|07|08|10|12)(0[1-9]|[1-2][0-9]|31)|(04|06|09|11)(0[1-9]|[1-2][0-9]|30)|02(0[1-9]|[1-2][0-9]))[0-9]{3}([0-9]|x|X)$";
        return Pattern.matches(regex, str);
    }

    /**
     * 手机号校验
     */
    public static boolean tel(String str) {
        if (isEmpty(str)) {
            return false;
        }
        String regex = "^(13[0-9]|14[01456879]|15[0-35-9]|16[2567]|17[0-8]|18[0-9]|19[0-35-9])\\d{8}$";
        return Pattern.matches(regex, str);
    }
}