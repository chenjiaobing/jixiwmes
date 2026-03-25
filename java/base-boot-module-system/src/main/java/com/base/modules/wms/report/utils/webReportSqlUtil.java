package com.base.modules.wms.report.utils;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.pagination.DialectFactory;
import com.baomidou.mybatisplus.extension.plugins.pagination.DialectModel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.plugins.pagination.dialects.IDialect;
import com.baomidou.mybatisplus.extension.toolkit.JdbcUtils;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.servlet.http.HttpServletRequest;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.DynamicDataSourceModel;
import com.base.common.util.ReflectHelper;
import com.base.common.util.dynamic.db.DataSourceCachePool;
import com.base.common.util.dynamic.db.DynamicDBUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class webReportSqlUtil {
    private static final Logger d = LoggerFactory.getLogger(webReportSqlUtil.class);
    public static final String a = " where ";
    public static final String b = " and ";
    public static final String c = " or ";

    public webReportSqlUtil() {
    }

    public static String a(String var0) {
        var0 = var0.replaceAll("(?i) where ", " where ");
        var0 = var0.replaceAll("(?i) and ", " and ");
        var0 = var0.replaceAll("(?i) or ", " or ");
        String var1 = "(,\\s*|\\s*(\\w|\\.)+\\s*[^, ]+ *\\S*)\\$\\{\\w+\\}\\S*";
        Pattern var2 = Pattern.compile(var1);

        for(Matcher var3 = var2.matcher(var0); var3.find(); d.debug("${}替换后结果 ==>" + var0)) {
            String var4 = var3.group();
            d.debug("${}匹配带参SQL片段 ==>" + var4);
            if (var4.indexOf(" where ") != -1) {
                String var5 = var4.substring(0, var4.indexOf(" where "));
                var0 = var0.replace(var4, var5 + " where 1=1");
            } else if (var4.indexOf(" and ") != -1) {
                var4 = var4.substring(var4.indexOf("and"));
                if (var4.indexOf("(") > 0) {
                    var4 = var4.substring(var4.indexOf("(") + 1);
                    var0 = var0.replace(var4, " 1=1 ");
                } else {
                    var0 = var0.replace(var4, "and 1=1");
                }
            } else if (var4.indexOf(" or ") != -1) {
                var4 = var4.substring(var4.indexOf("or"));
                if (var4.indexOf("(") > 0) {
                    var4 = var4.substring(var4.indexOf("(") + 1);
                    var0 = var0.replace(var4, " 1=1 ");
                } else {
                    var0 = var0.replace(var4, "or 1=1");
                }
            } else if (var4.startsWith(",")) {
                var0 = var0.replace(var4, " ,1 ");
            } else {
                var0 = var0.replace(var4, " 1=1 ");
            }
        }

        var0 = var0.replaceAll("(?i)\\(\\s*1=1\\s*(AND|OR)", "(");
        var0 = var0.replaceAll("(?i)(AND|OR)\\s*1=1", "");
        return var0;
    }

    public static void main(String[] args) {
        String var1 = "select * from sys_user where id   ='${id}' and del_flag=  ${flag}";
        System.out.println(a(var1));
    }

    public static Map<String, Object> a(HttpServletRequest var0) {
        Map var1 = var0.getParameterMap();
        HashMap var2 = new HashMap();
        Iterator var3 = var1.entrySet().iterator();
        String var5 = "";
        String var6 = "";

        for(Object var7 = null; var3.hasNext(); var2.put(var5, var6)) {
            Map.Entry var4 = (Map.Entry)var3.next();
            var5 = (String)var4.getKey();
            var7 = var4.getValue();
            if (!"_t".equals(var5) && null != var7) {
                if (!(var7 instanceof String[])) {
                    var6 = var7.toString();
                } else {
                    String[] var8 = (String[]) var7;

                    for(int var9 = 0; var9 < var8.length; ++var9) {
                        var6 = var8[var9] + ",";
                    }

                    var6 = var6.substring(0, var6.length() - 1);
                }
            } else {
                var6 = "";
            }
        }

        return var2;
    }

    public static String b(String var0) {
        String var1 = QueryGenerator.convertSystemVariables(var0);
        String var2 = QueryGenerator.getAllConfigAuth();
        return var0.toLowerCase().indexOf("where") > 0 ? var1 + var2 : var1 + " where 1=1  " + var2;
    }

    public static boolean c(String var0) {
        String var1 = var0.toLowerCase();
        return var1.indexOf("select") == 0;
    }

    public static String d(String var0) {
        return String.format("SELECT COUNT(1) \"total\" FROM ( %s ) temp_count", var0);
    }

    public static Map<String, Object> a(String var0, String var1) {
        Map var2 = null;
        DynamicDataSourceModel var3 = DataSourceCachePool.getCacheDynamicDataSourceModel(var0);
        DbType var4 = JdbcUtils.getDbType(var3.getDbUrl());
        IDialect var5 = DialectFactory.getDialect(var4);
        Page var6 = new Page(1L, 1L);
        DialectModel var7 = var5.buildPaginationSql(var1, var6.offset(), var6.getSize());
        String var8 = var7.getDialectSql();
        d.info("parse sql with page : " + var8);
        if (var8.contains("?")) {
            long var9 = (Long)ReflectHelper.getFieldVal("firstParam", var7);
            long var11 = (Long)ReflectHelper.getFieldVal("secondParam", var7);
            int var13 = var8.length() - var8.replaceAll("\\?", "").length();
            if (var13 == 1) {
                var2 = (Map)DynamicDBUtil.findOne(var0, var8, new Object[]{var9});
            } else {
                var2 = (Map)DynamicDBUtil.findOne(var0, var8, new Object[]{var9, var11});
            }
        } else {
            var2 = (Map)DynamicDBUtil.findOne(var0, var8, new Object[0]);
        }

        return var2;
    }

    public static List<Map<String, Object>> a(String var0, String var1, String var2, int var3, int var4) {
        DynamicDataSourceModel var5 = DataSourceCachePool.getCacheDynamicDataSourceModel(var1);
        String var6 = var2;
        DialectModel var7 = null;
        List var8 = null;
        if (!Boolean.valueOf(var0)) {
            DbType var9 = JdbcUtils.getDbType(var5.getDbUrl());
            IDialect var10 = DialectFactory.getDialect(var9);
            Page var11 = new Page(var3, var4);
            var7 = var10.buildPaginationSql(var2, var11.offset(), var11.getSize());
            var6 = var7.getDialectSql();
        }

        d.info("多数据源 报表查询sql=>pageSQL: " + var6);
        if (var6.contains("?")) {
            long var15 = (Long)ReflectHelper.getFieldVal("firstParam", var7);
            long var14 = (Long)ReflectHelper.getFieldVal("secondParam", var7);
            d.info("多数据源 报表查询sql=>pageSQL 分页参数：firstParam=" + var15 + " ,secondParam=" + var14);
            int var13 = var6.length() - var6.replaceAll("\\?", "").length();
            if (var13 == 1) {
                var8 = DynamicDBUtil.findList(var1, var6, var15);
            } else {
                var8 = DynamicDBUtil.findList(var1, var6, var15, var14);
            }
        } else {
            var8 = DynamicDBUtil.findList(var1, var6);
        }

        return var8;
    }
}

