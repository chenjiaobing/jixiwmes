package com.base.common.util.superSearch;

import com.base.common.util.oConvertUtils;

/**
 * 查询规则枚举
 * 支持：大于、小于、等于、模糊查询、IN、自定义SQL等
 *
 * @author base-boot
 * @date 2019-02-14
 */
public enum QueryRuleEnum {

    /**
     * 大于 >
     */
    GT(">", "大于"),

    /**
     * 大于等于 >=
     */
    GE(">=", "大于等于"),

    /**
     * 小于 <
     */
    LT("<", "小于"),

    /**
     * 小于等于 <=
     */
    LE("<=", "小于等于"),

    /**
     * 等于 =
     */
    EQ("=", "等于"),

    /**
     * 不等于 !=
     */
    NE("!=", "不等于"),

    /**
     * IN 查询
     */
    IN("IN", "包含"),

    /**
     * 全模糊 %value%
     */
    LIKE("LIKE", "全模糊"),

    /**
     * 左模糊 %value
     */
    LEFT_LIKE("LEFT_LIKE", "左模糊"),

    /**
     * 右模糊 value%
     */
    RIGHT_LIKE("RIGHT_LIKE", "右模糊"),

    /**
     * 自定义SQL片段
     */
    SQL_RULES("EXTEND_SQL", "自定义SQL片段");

    private final String value;
    private final String msg;

    QueryRuleEnum(String value, String msg) {
        this.value = value;
        this.msg = msg;
    }

    public String getValue() {
        return value;
    }

    public String getMsg() {
        return msg;
    }

    /**
     * 根据值获取查询规则
     */
    public static QueryRuleEnum getByValue(String value) {
        if (oConvertUtils.isEmpty(value)) {
            return null;
        }
        for (QueryRuleEnum val : values()) {
            if (val.getValue().equals(value)) {
                return val;
            }
        }
        return null;
    }
}