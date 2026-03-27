package com.base.common.es;

/**
 * 用于构建 ElasticSearch 的 queryString 查询条件
 */
public class QueryStringBuilder {

    private final StringBuilder builder;

    public QueryStringBuilder(String field, String str, boolean not, boolean addQuot) {
        builder = createBuilder(field, str, not, addQuot);
    }

    public QueryStringBuilder(String field, String str, boolean not) {
        this(field, str, not, true);
    }

    /**
     * 创建查询条件构建器
     */
    private StringBuilder createBuilder(String field, String str, boolean not, boolean addQuot) {
        StringBuilder sb = new StringBuilder(field).append(":(");
        if (not) {
            sb.append(" NOT ");
        }
        addQuotEffect(sb, str, addQuot);
        return sb;
    }

    public QueryStringBuilder and(String str) {
        return and(str, true);
    }

    public QueryStringBuilder and(String str, boolean addQuot) {
        builder.append(" AND ");
        addQuot(str, addQuot);
        return this;
    }

    public QueryStringBuilder or(String str) {
        return or(str, true);
    }

    public QueryStringBuilder or(String str, boolean addQuot) {
        builder.append(" OR ");
        addQuot(str, addQuot);
        return this;
    }

    public QueryStringBuilder not(String str) {
        return not(str, true);
    }

    public QueryStringBuilder not(String str, boolean addQuot) {
        builder.append(" NOT ");
        addQuot(str, addQuot);
        return this;
    }

    /**
     * 添加引号（精确查询加引号，模糊查询不加）
     */
    private QueryStringBuilder addQuot(String str, boolean addQuot) {
        return addQuotEffect(builder, str, addQuot);
    }

    /**
     * 控制是否给值添加双引号
     */
    private QueryStringBuilder addQuotEffect(StringBuilder builder, String str, boolean addQuot) {
        if (addQuot) {
            builder.append('"');
        }
        builder.append(str);
        if (addQuot) {
            builder.append('"');
        }
        return this;
    }

    @Override
    public String toString() {
        return builder.append(")").toString();
    }
}