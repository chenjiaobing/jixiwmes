package com.base.common.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.util.HtmlUtils;

/**
 * HTML 处理工具类
 * 用于提取 HTML 纯文本、过滤标签、反转义 HTML 实体
 *
 * @author base-boot
 */
public class HTMLUtils {

    /**
     * 获取 HTML 中的纯文本（去除所有标签）
     *
     * @param html HTML 代码
     * @return 纯文本内容
     */
    public static String getInnerText(String html) {
        if (StringUtils.isBlank(html)) {
            return "";
        }

        // 去掉所有 HTML 标签
        String content = html.replaceAll("</?[^>]+>", "");
        // 将多个 &nbsp; 合并为一个
        content = content.replaceAll("(&nbsp;)+", "&nbsp;");
        // HTML 实体反转义
        content = HtmlUtils.htmlUnescape(content);

        return content.trim();
    }
}