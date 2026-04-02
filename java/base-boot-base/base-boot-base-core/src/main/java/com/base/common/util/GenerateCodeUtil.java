package com.base.common.util;

import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.CallableStatementCreator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 编码/序列生成工具类
 * 调用数据库存储过程 F_NEXTVAL_C 获取自增序列
 *
 * @author base-boot
 * @date 2021/11/10 5:45 下午
 */
@Component("baseCoreGenerateCodeUtil")
public class GenerateCodeUtil {

    private final JdbcTemplate jdbcTemplate;

    /**
     * 构造注入（Spring 推荐方式）
     */
    @Autowired
    public GenerateCodeUtil(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 获取表序列（调用存储过程）
     *
     * @param tableName 表名
     * @param key       序列键
     * @return 序列值
     */
    public int getTableSequence(String tableName, String key) {
        List<SqlParameter> parameters = Arrays.asList(
                new SqlParameter(Types.VARCHAR),
                new SqlParameter(Types.VARCHAR),
                new SqlOutParameter("f_sequence", Types.NUMERIC)
        );

        Map<String, Object> result = jdbcTemplate.call(new CallableStatementCreator() {
            @NotNull
            @Override
            public CallableStatement createCallableStatement(@NotNull Connection con) throws SQLException {
                CallableStatement callableStatement = con.prepareCall("{call F_NEXTVAL_C(?,?,?)}");
                callableStatement.setString(1, tableName);
                callableStatement.setString(2, key);
                callableStatement.registerOutParameter(3, Types.NUMERIC);
                return callableStatement;
            }
        }, parameters);

        BigDecimal sequence = (BigDecimal) result.get("f_sequence");
        return sequence.intValue();
    }
}