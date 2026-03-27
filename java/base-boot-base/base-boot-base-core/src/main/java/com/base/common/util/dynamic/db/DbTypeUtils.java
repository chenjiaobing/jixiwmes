package com.base.common.util.dynamic.db;

import com.baomidou.mybatisplus.annotation.DbType;

/**
 * 数据库类型判断工具类
 * 功能：统一判断数据库类型，兼容同引擎数据库（如 MySQL / ClickHouse 共用一套语法）
 * 说明：有些数据库底层语法/引擎一致，可复用SQL，因此做分组判断
 *
 * @author base-boot
 */
public class DbTypeUtils {

    /**
     * 判断是否为 MySQL 兼容类型数据库
     * 包括：MySQL、MariaDB、ClickHouse、SQLite
     */
    public static boolean dbTypeIsMySQL(DbType dbType) {
        return dbTypeIf(dbType, DbType.MYSQL, DbType.MARIADB, DbType.CLICK_HOUSE, DbType.SQLITE);
    }

    /**
     * 判断是否为 Oracle 兼容类型数据库
     * 包括：Oracle、Oracle12c、达梦(DM)
     */
    public static boolean dbTypeIsOracle(DbType dbType) {
        return dbTypeIf(dbType, DbType.ORACLE, DbType.ORACLE_12C, DbType.DM);
    }

    /**
     * 判断是否为 SQLServer 兼容类型数据库
     * 包括：SQLServer、SQLServer2005
     */
    public static boolean dbTypeIsSQLServer(DbType dbType) {
        return dbTypeIf(dbType, DbType.SQL_SERVER, DbType.SQL_SERVER2005);
    }

    /**
     * 判断是否为 Postgre 兼容类型数据库
     * 包括：PostgreSQL、人大金仓(Kingbase)、高斯DB(Gauss)
     */
    public static boolean dbTypeIsPostgre(DbType dbType) {
        return dbTypeIf(dbType, DbType.POSTGRE_SQL, DbType.KINGBASE_ES, DbType.GAUSS);
    }

    /**
     * 通用数据库类型匹配方法
     *
     * @param dbType       当前数据库类型
     * @param correctTypes 需要匹配的目标类型（可传多个）
     * @return 匹配成功返回true，否则false
     */
    public static boolean dbTypeIf(DbType dbType, DbType... correctTypes) {
        for (DbType type : correctTypes) {
            if (type.equals(dbType)) {
                return true;
            }
        }
        return false;
    }

}