package com.base.common.util;

public class QueryUtil {
    public static String getQueryParam(String param) {
        if (StringUtil.isNotEmpty(param) && param.startsWith("*")) {
            param = param.split("\\*")[1];
        }
        if (StringUtil.isNotEmpty(param) && param.endsWith("*")) {
            param = param.split("\\*")[0];
        }
        return param;
    }
}
