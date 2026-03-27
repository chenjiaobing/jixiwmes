package com.base.common.util.dynamic.db;

import freemarker.cache.StringTemplateLoader;
import freemarker.core.ParseException;
import freemarker.template.Configuration;
import freemarker.template.Template;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecgframework.codegenerate.generate.util.SimpleFormat;

import java.io.StringWriter;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Freemarker 解析工厂类
 * 功能：专门用于解析 MiniDao 动态 SQL 模板，支持：
 * 1. 解析 .ftl 模板文件
 * 2. 解析字符串形式的 SQL 模板
 * 3. 自动清理 SQL 注释、空格、语法问题
 * 4. 缓存模板提高性能
 *
 * @author 赵俊夫
 * @version V1.0
 * @date 2013-07-05 14:58:29
 */
@Slf4j
public class FreemarkerParseFactory {

    /**
     * 编码格式
     */
    private static final String ENCODE = "utf-8";

    /**
     * MiniDao 内置参数格式化工具类（保留关键字，不允许业务使用）
     */
    private static final String MINI_DAO_FORMAT = "DaoFormat";

    /**
     * Freemarker 配置（用于加载文件模板 *.ftl）
     */
    private static final Configuration _tplConfig = new Configuration();

    /**
     * Freemarker 配置（用于解析字符串 SQL 模板）
     */
    private static final Configuration _sqlConfig = new Configuration();

    /**
     * 字符串模板加载器（缓存字符串 SQL）
     */
    private static final StringTemplateLoader stringTemplateLoader = new StringTemplateLoader();

    /**
     * 正则：匹配并清除 SQL 中的注释（/* ... * / 与 -- 注释）
     */
    private final static Pattern p = Pattern.compile("(?ms)/\\*.*?\\*/|^\\s*//.*?$");

    static {
        // 初始化文件模板加载路径（classpath）
        _tplConfig.setClassForTemplateLoading(new FreemarkerParseFactory().getClass(), "/");
        _tplConfig.setNumberFormat("0.#####################");

        // 初始化字符串模板配置
        _sqlConfig.setTemplateLoader(stringTemplateLoader);
        _sqlConfig.setNumberFormat("0.#####################");
        // 兼容空值，避免空指针异常
        _sqlConfig.setClassicCompatible(true);
    }

    /**
     * 判断模板文件是否存在
     *
     * @param tplName 模板文件名（如：/sql/test.ftl）
     * @return 存在返回 true，不存在返回 false
     * @throws Exception 解析异常直接抛出
     */
    public static boolean isExistTemplate(String tplName) throws Exception {
        try {
            Template mytpl = _tplConfig.getTemplate(tplName, "UTF-8");
            return mytpl != null;
        } catch (Exception e) {
            // 如果是 Freemarker 语法错误，直接抛出
            if (e instanceof ParseException) {
                log.error(e.getMessage(), e.fillInStackTrace());
                throw new Exception(e);
            }
            log.debug("----isExistTemplate----{}", String.valueOf(e));
            return false;
        }
    }

    /**
     * 解析 FTL 模板文件（*.ftl）生成 SQL
     *
     * @param tplName 模板文件路径
     * @param paras   模板参数
     * @return 解析后的干净 SQL
     */
    public static String parseTemplate(String tplName, Map<String, Object> paras) {
        try {
            log.debug(" minidao sql templdate : {}", tplName);
            StringWriter swriter = new StringWriter();
            Template mytpl = _tplConfig.getTemplate(tplName, ENCODE);

            // 检查是否占用保留字
            if (paras.containsKey(MINI_DAO_FORMAT)) {
                throw new RuntimeException("DaoFormat 是 minidao 保留关键字，不允许使用 ，请更改参数定义！");
            }
            // 放入内置格式化工具
            paras.put(MINI_DAO_FORMAT, new SimpleFormat());

            // 执行模板渲染
            mytpl.process(paras, swriter);

            // 清理 SQL 格式
            String sql = getSqlText(swriter.toString());

            // 移除内置参数
            paras.remove(MINI_DAO_FORMAT);
            return sql;
        } catch (Exception e) {
            log.error(e.getMessage(), e.fillInStackTrace());
            log.error("发送一次的模板key:{ {} }", tplName);
            throw new RuntimeException("解析SQL模板异常");
        }
    }

    /**
     * 直接解析字符串形式的 SQL 模板
     *
     * @param tplContent SQL 模板字符串（支持 MiniDao 语法）
     * @param paras      参数
     * @return 最终可执行的 SQL
     */
    public static String parseTemplateContent(String tplContent, Map<String, Object> paras) {
        try {
            StringWriter swriter = new StringWriter();
            // 模板缓存：以内容 hash 作为 key
            String cacheKey = "sql_" + tplContent.hashCode();
            if (stringTemplateLoader.findTemplateSource(cacheKey) == null) {
                stringTemplateLoader.putTemplate(cacheKey, tplContent);
            }

            Template mytpl = _sqlConfig.getTemplate(cacheKey, ENCODE);

            // 检查保留关键字
            if (paras.containsKey(MINI_DAO_FORMAT)) {
                throw new RuntimeException("DaoFormat 是 minidao 保留关键字，不允许使用 ，请更改参数定义！");
            }
            paras.put(MINI_DAO_FORMAT, new SimpleFormat());

            // 渲染模板
            mytpl.process(paras, swriter);

            // 清理 SQL
            String sql = getSqlText(swriter.toString());
            paras.remove(MINI_DAO_FORMAT);
            return sql;
        } catch (Exception e) {
            log.error(e.getMessage(), e.fillInStackTrace());
            log.error("发送一次的模板key:{ {} }", tplContent);
            throw new RuntimeException("解析SQL模板异常");
        }
    }

    /**
     * 清理解析后的 SQL，去除：
     * 1. 注释 /* --
     * 2. 多余空格、换行、制表符
     * 3. 无效语法：where and / , where / 结尾逗号 等
     *
     * @param sql 原始解析 SQL
     * @return 规范干净的 SQL
     */
    private static String getSqlText(String sql) {
        // 清除注释
        sql = p.matcher(sql).replaceAll("");
        // 替换换行、制表符为空格，压缩多空格
        sql = sql.replaceAll("\\n", " ")
                .replaceAll("\\t", " ")
                .replaceAll("\\s{1,}", " ")
                .trim();

        // 移除结尾多余的 where
        if (sql.endsWith("where") || sql.endsWith("where ")) {
            sql = sql.substring(0, sql.lastIndexOf("where"));
        }

        // 修复 where and 错误
        int index = 0;
        while ((index = StringUtils.indexOfIgnoreCase(sql, "where and", index)) != -1) {
            sql = sql.substring(0, index + 5) + sql.substring(index + 9);
        }

        // 修复 , where 错误
        index = 0;
        while ((index = StringUtils.indexOfIgnoreCase(sql, ", where", index)) != -1) {
            sql = sql.substring(0, index) + sql.substring(index + 1);
        }

        // 移除结尾逗号
        if (sql.endsWith(",") || sql.endsWith(", ")) {
            sql = sql.substring(0, sql.lastIndexOf(","));
        }

        return sql;
    }
}