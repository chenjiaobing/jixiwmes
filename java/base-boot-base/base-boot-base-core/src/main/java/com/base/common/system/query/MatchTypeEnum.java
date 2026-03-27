package com.base.common.system.query;

import com.base.common.util.oConvertUtils;

/**
 * 查询链接规则枚举（AND / OR）
 *
 * @author Sunjianlei
 */
public enum MatchTypeEnum {

    /**
     * AND 拼接
     */
    AND("AND"),

    /**
     * OR 拼接
     */
    OR("OR");

    private final String value;

    MatchTypeEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * 根据值获取枚举（Object）
     */
    public static MatchTypeEnum getByValue(Object value) {
        if (oConvertUtils.isEmpty(value)) {
            return null;
        }
        return getByValue(value.toString());
    }

    /**
     * 根据值获取枚举（String）
     */
    public static MatchTypeEnum getByValue(String value) {
        if (oConvertUtils.isEmpty(value)) {
            return null;
        }
        for (MatchTypeEnum type : values()) {
            if (type.getValue().equalsIgnoreCase(value)) {
                return type;
            }
        }
        return null;
    }
}