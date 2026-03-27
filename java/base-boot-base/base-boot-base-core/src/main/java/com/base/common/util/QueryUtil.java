package com.base.common.util;

/**
 * 查询参数处理工具
 */
public final class QueryUtil {

    /**
     * 私有化构造，禁止实例化
     */
    private QueryUtil() {
    }

    /**
     * 处理查询通配符 *，去除前后 *
     */
    public static String getQueryParam(String param) {
        if (StringUtil.isEmpty(param)) {
            return param;
        }
        // 去除开头 *
        if (param.startsWith("*")) {
            param = param.substring(1);
        }
        // 去除结尾 *
        if (param.endsWith("*")) {
            param = param.substring(0, param.length() - 1);
        }
        return param;
    }
}