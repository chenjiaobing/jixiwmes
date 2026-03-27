package com.base.common.system.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 变量名字符串工具类
 * 提供 驼峰 ↔ 下划线 格式转换功能
 *
 * @author Yiang37
 * @date 2020-11-03 15:23
 * @version 1.0
 */
public class VariableNameStringUtils {

    /**
     * 匹配大写字母的正则表达式
     */
    private static final Pattern humpPattern = Pattern.compile("[A-Z]");

    /**
     * 下划线格式字符串 转换为 驼峰格式（首字母小写）
     * 示例：NAME_AND_ADDRESS → nameAndAddress
     * 示例：user_name → userName
     *
     * @param lowerLineAndUppercaseStr 下划线格式字符串
     * @return 驼峰格式字符串
     */
    public static String lowerLineToHump(String lowerLineAndUppercaseStr) {
        // 按下划线拆分成数组
        String[] eachStr = lowerLineAndUppercaseStr.split("_");
        StringBuilder resStr = new StringBuilder();
        String firstStr;
        String tempStr;

        for (int i = 0; i < eachStr.length; i++) {
            // 第一个单词全部小写
            if (i == 0) {
                firstStr = eachStr[0].toLowerCase();
                resStr.append(firstStr);
            } else {
                // 后续单词首字母大写，其余小写
                tempStr = capitalizeTheFirstLetter(eachStr[i]);
                resStr.append(tempStr);
            }
        }

        return resStr.toString();
    }

    /**
     * 将字符串首字母大写，其余字母小写
     * 示例：NAME → Name
     * 示例：name → Name
     * 示例：NaMe → Name
     *
     * @param str 原始字符串
     * @return 首字母大写后的字符串
     */
    public static String capitalizeTheFirstLetter(String str) {
        char firstChar = str.toUpperCase().charAt(0);
        String nextStr = str.toLowerCase().substring(1);
        return firstChar + nextStr;
    }

    /**
     * 驼峰格式字符串 转换为 下划线格式
     * 默认输出小写，传入 true 则输出大写
     * 示例：userName → user_name
     * 示例：userName, true → USER_NAME
     *
     * @param humpStr                      驼峰格式字符串
     * @param defaultUppercaseAndTrueLowercase 可选参数：true=全大写下划线，false/不传=全小写下划线
     * @return 下划线格式字符串
     */
    public static String humpToLowerLine(String humpStr, boolean... defaultUppercaseAndTrueLowercase) {
        Matcher matcher = humpPattern.matcher(humpStr);
        StringBuffer sb = new StringBuffer();

        // 大写字母前加下划线并转小写
        while (matcher.find()) {
            matcher.appendReplacement(sb, "_" + matcher.group(0).toLowerCase());
        }
        matcher.appendTail(sb);

        // 如果传入 true，返回全大写
        if (defaultUppercaseAndTrueLowercase.length >= 1 && defaultUppercaseAndTrueLowercase[0]) {
            return sb.toString().toUpperCase();
        }
        return sb.toString();
    }

}