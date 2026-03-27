package com.base.common.util.dynamic.db;

import com.alibaba.druid.pool.DruidDataSource;
import com.base.common.api.CommonAPI;
import com.base.common.constant.CacheConstant;
import org.jeecg.common.system.vo.DynamicDataSourceModel;
import org.jeecg.common.util.SpringContextUtils;
import org.springframework.data.redis.core.RedisTemplate;
import java.util.HashMap;
import java.util.Map;

/**
 * 动态数据源缓存池工具类
 * 功能：
 * 1. 本地缓存 DruidDataSource 数据源连接池
 * 2. Redis 缓存动态数据源配置
 * 3. 提供数据源的获取、缓存、关闭、清除功能
 *
 * @author base-boot
 */
public class DataSourceCachePool {

    /**
     * 本地数据源连接池缓存（本地内存缓存，不支持分布式）
     * key：数据源dbKey
     * value：DruidDataSource连接池实例
     */
    private static final Map<String, DruidDataSource> dbSources = new HashMap<>();

    /**
     * Redis模板对象（延迟加载）
     */
    private static RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取RedisTemplate（延迟加载，双重校验保证单例）
     */
    private static RedisTemplate<String, Object> getRedisTemplate() {
        if (redisTemplate == null) {
            redisTemplate = (RedisTemplate<String, Object>) SpringContextUtils.getBean("redisTemplate");
        }
        return redisTemplate;
    }

    /**
     * 从缓存获取动态数据源配置（先查Redis，没有则查库并缓存）
     *
     * @param dbKey 数据源编码
     * @return DynamicDataSourceModel 数据源模型
     */
    public static DynamicDataSourceModel getCacheDynamicDataSourceModel(String dbKey) {
        String redisCacheKey = CacheConstant.SYS_DYNAMICDB_CACHE + dbKey;
        // 1. 先从Redis获取缓存
        if (getRedisTemplate().hasKey(redisCacheKey)) {
            return (DynamicDataSourceModel) getRedisTemplate().opsForValue().get(redisCacheKey);
        }
        // 2. Redis无缓存，调用接口查询数据库
        CommonAPI commonAPI = SpringContextUtils.getBean(CommonAPI.class);
        DynamicDataSourceModel dbSource = commonAPI.getDynamicDbSourceByCode(dbKey);
        // 3. 查询结果不为空，存入Redis缓存
        if (dbSource != null) {
            getRedisTemplate().opsForValue().set(redisCacheKey, dbSource);
        }
        return dbSource;
    }

    /**
     * 从本地内存获取Druid数据源连接池
     *
     * @param dbKey 数据源编码
     * @return DruidDataSource
     */
    public static DruidDataSource getCacheBasicDataSource(String dbKey) {
        return dbSources.get(dbKey);
    }

    /**
     * 将Druid数据源存入本地内存缓存
     *
     * @param dbKey 数据源编码
     * @param db    数据源连接池实例
     */
    public static void putCacheBasicDataSource(String dbKey, DruidDataSource db) {
        dbSources.put(dbKey, db);
    }

    /**
     * 清空所有数据源缓存（本地+Redis）并关闭所有连接池
     * 用于：数据源刷新、系统重启
     */
    public static void cleanAllCache() {
        // 遍历关闭所有数据源连接
        for (Map.Entry<String, DruidDataSource> entry : dbSources.entrySet()) {
            String dbkey = entry.getKey();
            DruidDataSource druidDataSource = entry.getValue();
            // 关闭可用的连接池
            if (druidDataSource != null && druidDataSource.isEnable()) {
                druidDataSource.close();
            }
            // 清空对应Redis缓存
            getRedisTemplate().delete(CacheConstant.SYS_DYNAMICDB_CACHE + dbkey);
        }
        // 清空本地内存缓存
        dbSources.clear();
    }

    /**
     * 删除指定数据源缓存（本地+Redis）并关闭连接池
     *
     * @param dbKey 数据源编码
     */
    public static void removeCache(String dbKey) {
        // 关闭对应数据源连接
        DruidDataSource druidDataSource = dbSources.get(dbKey);
        if (druidDataSource != null && druidDataSource.isEnable()) {
            druidDataSource.close();
        }
        // 清空Redis缓存
        getRedisTemplate().delete(CacheConstant.SYS_DYNAMICDB_CACHE + dbKey);
        // 移除本地缓存
        dbSources.remove(dbKey);
    }

}