package com.base.boot.basecloud.wms.basic.util;

import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.CallableStatementCreator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.stereotype.Component;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.util.*;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
@Slf4j
public class StoredProcedureCallerUtil {


    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private RedisUtil redisUtil;

    /**
     * 库存结转20小时执行间隔
     * @param toDay
     * @return
     */
    public Boolean callerBakStockReal (String toDay) {
        synchronized (StoredProcedureCallerUtil.class) {
//            if (redisUtil.hasKey(toDay)){
//                return false;
//            }else{
//                redisUtil.set(toDay,CommonConstant.BUSI_DEFAULT_STATUS_1,CommonConstant.REDIS_TIME_SECONDS_20);
//            }
            List<SqlParameter> parameters = Arrays.asList(
                    new SqlParameter(Types.VARCHAR), new SqlParameter(Types.VARCHAR));
            Map<String, Object> t = jdbcTemplate.call(new CallableStatementCreator() {
                @NotNull
                @Override
                public CallableStatement createCallableStatement(@NotNull Connection con) throws SQLException {

                    CallableStatement callableStatement = con.prepareCall("{call BAK_STOCK_REAL(?)}");
                    callableStatement.setString(1, toDay);
                    return callableStatement;
                }
            }, parameters);
        }
        return true;
    }


    public boolean callerBakStock (String toDay) {
        List<SqlParameter> parameters = Arrays.asList(
                new SqlParameter(Types.VARCHAR), new SqlParameter(Types.VARCHAR));
        Map<String, Object> t = jdbcTemplate.call(new CallableStatementCreator() {
            @NotNull
            @Override
            public CallableStatement createCallableStatement(@NotNull Connection con) throws SQLException {

                CallableStatement callableStatement = con.prepareCall("{call BAK_STOCK(?)}");
                callableStatement.setString(1, toDay);
                return callableStatement;
            }
        }, parameters);

        return true;

    }

    public boolean callerBakDayRepor (String toDay) {
        List<SqlParameter> parameters = Arrays.asList(
                new SqlParameter(Types.VARCHAR), new SqlParameter(Types.VARCHAR));
        Map<String, Object> t = jdbcTemplate.call(new CallableStatementCreator() {
            @NotNull
            @Override
            public CallableStatement createCallableStatement(@NotNull Connection con) throws SQLException {

                CallableStatement callableStatement = con.prepareCall("{call BAK_DAY_REPORT(?)}");
                callableStatement.setString(1, toDay);
                return callableStatement;
            }
        }, parameters);

        return true;

    }
    public boolean updateData (String para) {
        List<SqlParameter> parameters = Arrays.asList(
                new SqlParameter(Types.VARCHAR), new SqlParameter(Types.VARCHAR));
        Map<String, Object> t = jdbcTemplate.call(new CallableStatementCreator() {
            @NotNull
            @Override
            public CallableStatement createCallableStatement(@NotNull Connection con) throws SQLException {
                CallableStatement callableStatement = con.prepareCall("{call update_pz_status(?)}");
                callableStatement.setString(1, para);
                return callableStatement;
            }
        }, parameters);

        return true;

    }
    public boolean genreportData (String para) {
        List<SqlParameter> parameters = Arrays.asList(
                new SqlParameter(Types.VARCHAR), new SqlParameter(Types.VARCHAR));
        Map<String, Object> t = jdbcTemplate.call(new CallableStatementCreator() {
            @NotNull
            @Override
            public CallableStatement createCallableStatement(@NotNull Connection con) throws SQLException {
                CallableStatement callableStatement = con.prepareCall("{call gen_report(?)}");
                callableStatement.setString(1, para);
                return callableStatement;
            }
        }, parameters);

        return true;

    }

    public void genStockReport (String startDate,String endDate) {
        List<SqlParameter> parameters = Arrays.asList(
                new SqlParameter(Types.DATE),
                new SqlParameter(Types.DATE));
        jdbcTemplate.call(new CallableStatementCreator() {
            @javax.validation.constraints.NotNull
            @Override
            public CallableStatement createCallableStatement(@javax.validation.constraints.NotNull Connection con) throws SQLException {
                CallableStatement callableStatement = null;
                if(CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER)||
                        CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
                ){
                    callableStatement = con.prepareCall("{call P_STOCK_DAY_TOTAL(?,?)}");
                }
                callableStatement.setString(1, startDate);
                callableStatement.setString(2, endDate);
                return callableStatement;
            }
        }, parameters);
    }

    public void genStockReportHour (String startDate,String endDate) {
        List<SqlParameter> parameters = Arrays.asList(
                new SqlParameter(Types.DATE),
                new SqlParameter(Types.DATE));
        jdbcTemplate.call(new CallableStatementCreator() {
            @javax.validation.constraints.NotNull
            @Override
            public CallableStatement createCallableStatement(@javax.validation.constraints.NotNull Connection con) throws SQLException {
                CallableStatement callableStatement = null;
                if(CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER)||
                        CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
                ){
                    callableStatement = con.prepareCall("{call P_STOCK_DAY_TOTAL_HOUR(?,?)}");
                }
                callableStatement.setString(1, startDate);
                callableStatement.setString(2, endDate);
                return callableStatement;
            }
        }, parameters);
    }

    public boolean callerBakCcanStockReal (String toDay) {
        List<SqlParameter> parameters = Arrays.asList(
                new SqlParameter(Types.VARCHAR), new SqlParameter(Types.VARCHAR));
        Map<String, Object> t = jdbcTemplate.call(new CallableStatementCreator() {
            @NotNull
            @Override
            public CallableStatement createCallableStatement(@NotNull Connection con) throws SQLException {

                CallableStatement callableStatement = con.prepareCall("{call BAK_SCAN_STOCK_REAL(?)}");
                callableStatement.setString(1, toDay);
                return callableStatement;
            }
        }, parameters);

        return true;

    }


    public boolean SxStockJob (String toDay) {
        List<SqlParameter> parameters = Arrays.asList(
                new SqlParameter(Types.VARCHAR), new SqlParameter(Types.VARCHAR));
        Map<String, Object> t = jdbcTemplate.call(new CallableStatementCreator() {
            @NotNull
            @Override
            public CallableStatement createCallableStatement(@NotNull Connection con) throws SQLException {

                CallableStatement callableStatement = con.prepareCall("{call gen_report(?)}");
                callableStatement.setString(1, toDay);
                return callableStatement;
            }
        }, parameters);

        return true;

    }

}
