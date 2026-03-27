package com.base.common.util.dynamic.db;

import com.alibaba.druid.pool.DruidDataSource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import com.base.common.exception.BaseBootException;
import com.base.common.util.ReflectHelper;
import com.base.common.util.oConvertUtils;
import org.jeecg.common.system.vo.DynamicDataSourceModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 动态数据源 JDBC 工具类
 * 功能：基于 Spring JdbcTemplate 实现多数据源动态操作
 * 支持：
 * 1. 动态创建/获取/关闭 Druid 连接池
 * 2. 增删改查（update / findOne / findList）
 * 3. 支持 MiniDao 语法（Freemarker 模板 SQL）
 * 4. 支持 Map / 实体类 自动转换
 *
 * @author chenguobin
 * @version 1.0
 * @date 2014-09-05
 */
@Slf4j
public class DynamicDBUtil {

    // ========================== 核心：数据源创建/获取/关闭 ==========================

    /**
     * 创建 DruidDataSource 数据源（底层方法）
     * 【禁止外部直接调用】
     *
     * @param dbSource 动态数据源配置模型
     * @return DruidDataSource
     */
    private static DruidDataSource getJdbcDataSource(final DynamicDataSourceModel dbSource) {
        DruidDataSource dataSource = new DruidDataSource();

        String driverClassName = dbSource.getDbDriver();
        String url = dbSource.getDbUrl();
        String dbUser = dbSource.getDbUsername();
        String dbPassword = dbSource.getDbPassword();

        dataSource.setDriverClassName(driverClassName);
        dataSource.setUrl(url);
        dataSource.setUsername(dbUser);
        dataSource.setPassword(dbPassword);

        // 连接池基础配置
        dataSource.setTestWhileIdle(true);
        dataSource.setTestOnBorrow(false);
        dataSource.setTestOnReturn(false);
        dataSource.setBreakAfterAcquireFailure(true);
        dataSource.setConnectionErrorRetryAttempts(0);
        dataSource.setMaxWait(30000);

        log.info("******************************************");
        log.info("*                                        *");
        log.info("*====【{}】=====Druid连接池已启用 ====*", dbSource.getCode());
        log.info("*                                        *");
        log.info("******************************************");
        return dataSource;
    }

    /**
     * 根据 dbKey 获取数据源（优先取缓存）
     * 缓存不存在 → 创建新连接 → 存入缓存
     *
     * @param dbKey 数据源编码
     * @return DruidDataSource
     */
    public static DruidDataSource getDbSourceByDbKey(final String dbKey) {
        // 1. 获取数据源配置
        DynamicDataSourceModel dbSource = DataSourceCachePool.getCacheDynamicDataSourceModel(dbKey);
        // 2. 先从本地缓存获取连接池
        DruidDataSource cacheDbSource = DataSourceCachePool.getCacheBasicDataSource(dbKey);

        if (cacheDbSource != null && !cacheDbSource.isClosed()) {
            log.debug("--------getDbSourceBydbKey------------------从缓存中获取DB连接-------------------");
            return cacheDbSource;
        } else {
            // 3. 无缓存 → 创建新数据源
            DruidDataSource dataSource = getJdbcDataSource(dbSource);
            if (dataSource != null && dataSource.isEnable()) {
                // 4. 存入本地缓存
                DataSourceCachePool.putCacheBasicDataSource(dbKey, dataSource);
            } else {
                throw new BaseBootException("动态数据源连接失败，dbKey：" + dbKey);
            }
            log.info("--------getDbSourceBydbKey------------------创建DB数据库连接-------------------");
            return dataSource;
        }
    }

    /**
     * 关闭指定 dbKey 的数据源连接池
     *
     * @param dbKey 数据源编码
     */
    public static void closeDbKey(final String dbKey) {
        DruidDataSource dataSource = getDbSourceByDbKey(dbKey);
        try {
            if (dataSource != null && !dataSource.isClosed()) {
                // 提交事务并关闭连接
                dataSource.getConnection().commit();
                dataSource.getConnection().close();
                // 关闭连接池
                dataSource.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ========================== 获取 JdbcTemplate ==========================

    /**
     * 获取 JdbcTemplate（自动获取数据源）
     */
    private static JdbcTemplate getJdbcTemplate(String dbKey) {
        DruidDataSource dataSource = getDbSourceByDbKey(dbKey);
        return new JdbcTemplate(dataSource);
    }

    // ========================== 增删改操作 ==========================

    /**
     * 执行增删改 SQL（普通占位符方式 ?）
     *
     * @param dbKey 数据源
     * @param sql   执行SQL
     * @param param 参数
     * @return 影响行数
     */
    public static int update(final String dbKey, String sql, Object... param) {
        int effectCount;
        JdbcTemplate jdbcTemplate = getJdbcTemplate(dbKey);
        if (ArrayUtils.isEmpty(param)) {
            effectCount = jdbcTemplate.update(sql);
        } else {
            effectCount = jdbcTemplate.update(sql, param);
        }
        return effectCount;
    }

    /**
     * 执行增删改（支持 MiniDao 语法，Freemarker 模板 SQL）
     * 参数使用 :xxx 格式
     */
    public static int updateByHash(final String dbKey, String sql, HashMap<String, Object> data) {
        int effectCount;
        JdbcTemplate jdbcTemplate = getJdbcTemplate(dbKey);
        // 解析 MiniDao 语法
        sql = FreemarkerParseFactory.parseTemplateContent(sql, data);
        NamedParameterJdbcTemplate npJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate.getDataSource());
        effectCount = npJdbcTemplate.update(sql, data);
        return effectCount;
    }

    // ========================== 查询：单条 ==========================

    /**
     * 查询单条数据（返回 Map）
     */
    public static Object findOne(final String dbKey, String sql, Object... param) {
        List<Map<String, Object>> list = findList(dbKey, sql, param);
        if (oConvertUtils.listIsEmpty(list)) {
            log.error("Except one, but not find actually");
            return null;
        }
        if (list.size() > 1) {
            log.error("Except one, but more than one actually");
        }
        return list.get(0);
    }

    /**
     * 查询单条数据（MiniDao 语法，返回 Map）
     */
    public static Object findOneByHash(final String dbKey, String sql, HashMap<String, Object> data) {
        List<Map<String, Object>> list = findListByHash(dbKey, sql, data);
        if (oConvertUtils.listIsEmpty(list)) {
            log.error("Except one, but not find actually");
            return null;
        }
        if (list.size() > 1) {
            log.error("Except one, but more than one actually");
        }
        return list.get(0);
    }

    /**
     * 查询单条数据 → 自动转为实体类
     */
    public static <T> Object findOne(final String dbKey, String sql, Class<T> clazz, Object... param) {
        Map<String, Object> map = (Map<String, Object>) findOne(dbKey, sql, param);
        return ReflectHelper.setAll(clazz, map);
    }

    /**
     * 查询单条数据（MiniDao 语法）→ 自动转为实体类
     */
    public static <T> Object findOneByHash(final String dbKey, String sql, Class<T> clazz, HashMap<String, Object> data) {
        Map<String, Object> map = (Map<String, Object>) findOneByHash(dbKey, sql, data);
        return ReflectHelper.setAll(clazz, map);
    }

    // ========================== 查询：列表 ==========================

    /**
     * 查询列表（返回 List<Map<String, Object>>）
     */
    public static List<Map<String, Object>> findList(final String dbKey, String sql, Object... param) {
        List<Map<String, Object>> list;
        JdbcTemplate jdbcTemplate = getJdbcTemplate(dbKey);
        if (ArrayUtils.isEmpty(param)) {
            list = jdbcTemplate.queryForList(sql);
        } else {
            list = jdbcTemplate.queryForList(sql, param);
        }
        return list;
    }

    /**
     * 查询列表（MiniDao 语法）
     */
    public static List<Map<String, Object>> findListByHash(final String dbKey, String sql, HashMap<String, Object> data) {
        List<Map<String, Object>> list;
        JdbcTemplate jdbcTemplate = getJdbcTemplate(dbKey);
        // 解析 MiniDao
        sql = FreemarkerParseFactory.parseTemplateContent(sql, data);
        NamedParameterJdbcTemplate npJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate.getDataSource());
        list = npJdbcTemplate.queryForList(sql, data);
        return list;
    }

    /**
     * 查询单列数据列表（如 List<Long> / List<String>）
     */
    public static <T> List<T> findList(final String dbKey, String sql, Class<T> clazz, Object... param) {
        List<T> list;
        JdbcTemplate jdbcTemplate = getJdbcTemplate(dbKey);
        if (ArrayUtils.isEmpty(param)) {
            list = jdbcTemplate.queryForList(sql, clazz);
        } else {
            list = jdbcTemplate.queryForList(sql, clazz, param);
        }
        return list;
    }

    /**
     * 查询单列数据列表（MiniDao 语法）
     */
    public static <T> List<T> findListByHash(final String dbKey, String sql, Class<T> clazz, HashMap<String, Object> data) {
        List<T> list;
        JdbcTemplate jdbcTemplate = getJdbcTemplate(dbKey);
        sql = FreemarkerParseFactory.parseTemplateContent(sql, data);
        NamedParameterJdbcTemplate npJdbcTemplate = new NamedParameterJdbcTemplate(jdbcTemplate.getDataSource());
        list = npJdbcTemplate.queryForList(sql, data, clazz);
        return list;
    }

    // ========================== 查询：实体类列表 ==========================

    /**
     * 查询列表 → 自动转为 实体类列表
     */
    public static <T> List<T> findListEntities(final String dbKey, String sql, Class<T> clazz, Object... param) {
        List<Map<String, Object>> queryList = findList(dbKey, sql, param);
        return ReflectHelper.transList2Entrys(queryList, clazz);
    }

    /**
     * 查询列表（MiniDao 语法）→ 自动转为 实体类列表
     */
    public static <T> List<T> findListEntitiesByHash(final String dbKey, String sql, Class<T> clazz, HashMap<String, Object> data) {
        List<Map<String, Object>> queryList = findListByHash(dbKey, sql, data);
        return ReflectHelper.transList2Entrys(queryList, clazz);
    }
}