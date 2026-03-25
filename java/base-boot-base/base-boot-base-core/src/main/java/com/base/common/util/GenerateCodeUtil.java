package com.base.common.util;


import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.CallableStatementCreator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
public class GenerateCodeUtil {


    @Autowired
    private JdbcTemplate jdbcTemplate;




    public int getTableSequence (String tableName,String key) {
        List<SqlParameter> parameters = Arrays.asList(
                new SqlParameter(Types.VARCHAR), new SqlParameter(Types.VARCHAR), new SqlOutParameter("f_sequence", Types.NUMERIC));
        Map<String, Object> t = jdbcTemplate.call(new CallableStatementCreator() {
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

        return ((BigDecimal)t.get("f_sequence")).intValue();

    }
}
