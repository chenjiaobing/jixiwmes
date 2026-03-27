package com.base.common.util.filter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * 字符串攻击过滤器
 * 功能：过滤文件上传/参数传入中的特殊字符，防止路径穿越、XSS、SQL注入等攻击
 * 用途：文件名称校验、参数清洗、上传安全过滤
 *
 * @author base-boot
 */
public class StrAttackFilter {

    /**
     * 过滤字符串中的特殊字符（清空敏感符号）
     * 可过滤：`_~!@#$%^&*() 等中英文特殊符号
     *
     * @param str 原始字符串
     * @return 过滤后的干净字符串
     * @throws PatternSyntaxException 正则异常
     */
    public static String filter(String str) throws PatternSyntaxException {
        // 正则表达式：匹配所有需要过滤的特殊字符（中英文符号）
        String regEx = "[`_《》~!@#$%^&*()+=|{}':;,\\[\\].<>?！￥…（）—【】‘；：”“’。，、？]";
        Pattern p = Pattern.compile(regEx);
        Matcher m = p.matcher(str);
        // 替换所有特殊字符为空，并去除首尾空格
        return m.replaceAll("").trim();
    }

}