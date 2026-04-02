package com.base.modules.wms.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.common.util.UUIDGenerator;
import com.base.modules.wms.busi.entity.BillSeq;
import com.base.modules.wms.busi.mapper.BillSeqMapper;
import com.base.modules.wms.config.entity.ConfCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.CallableStatementCreator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @Package com.base.modules.wms.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Slf4j
@Component
public class WmsGenerateCodeUtil {

    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Resource
    private BillSeqMapper billSeqMapper;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private RedissonClient redissonClient;
    /**
     *
     * @param codeType 编码类型 例如：naru
     * @return 序号
     */
    public  String generateCode(String tableName,String codeType) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            if (Objects.isNull(login)){
                login.setUsername(CommonConstant.USER_DATA_AUTH_ADMIN);
            }
        } catch (Exception e) {
            login = new LoginUser();
            login.setUsername(CommonConstant.USER_DATA_AUTH_ADMIN);
        }
        //查询编码配置项
        ConfCode code = (ConfCode) wmsRedisUtil.queryConfTableType(CommonConstant.GET_CONF_CODE,tableName,codeType,null,null,null,null,null,null,null,null);
        if (code == null){
            code = (ConfCode) wmsRedisUtil.queryConfTableType(CommonConstant.GET_CONF_CODE,tableName,null,null,null,null,null,null,null,null,null);
        }
        if (code == null) {
            code = (ConfCode) wmsRedisUtil.queryConfTableType(CommonConstant.GET_CONF_CODE, CommonConstant.TABLE_NAME_TONGYONG, "10", null, null, null, null, null, null, null, null);
        }
        String codePer = null;
        String timeForm = null;
        String codeLast = null;
        if (code != null) {
            codePer = code.getCodePer();
            tableName = code.getTableName();
            timeForm = code.getTimeForm();
            codeLast = code.getCodeLast();
            if (StringUtils.isBlank(timeForm)){
                timeForm = "yyyyMMdd";
            }
        }else{
            codePer = "TY-";
            timeForm = "yyyyMMdd";
        }
        if (StringUtils.isBlank(codePer)) {
            codePer = "";
        }else{
            codePer = codePer+login.getUsername()+"-";
        }
        String codeKey = new SimpleDateFormat(timeForm).format(Calendar.getInstance().getTime());
        int maxlen = 6;
        try {
            maxlen = Integer.parseInt(StringUtils.isNotBlank(codeLast) ? codeLast : "6");
        }catch (Exception E){
            E.printStackTrace();
        }

        String seq = null;

        String key = "wms:seqcode:"+tableName+":"+codeKey;
        RLock lock = redissonClient.getLock(key);
        try {
            boolean b = lock.tryLock(60, 60, TimeUnit.SECONDS);
            if (b) {
                seq = getTableSequenceSqlServe(tableName,codeKey,maxlen);
            }
        } catch (Exception e) {
            log.info("错误堆栈信息",e);
        }finally {
            if (lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }
        if (StringUtils.isBlank(seq)){
            seq = getTableSequencenew(tableName,codeKey,maxlen);
        }
        return codePer + seq;
    }


    /**
     *
     * @return 序号
     */
    public  String generateSeq(String tableName) {
        String timeForm = "yyyyMMdd";
        String codeKey = new SimpleDateFormat(timeForm).format(Calendar.getInstance().getTime());
        int maxlen = 8;
        String seq = null;
        String key = "wms:seqcode:"+tableName+":"+codeKey;
        int count = 1;
        while (count<100){
            if (redisUtil.hasKey(key)) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                }
                count++;
                continue;
            }else{
                //设置redis过期时长10s
                redisUtil.set(key,"1",10);
            }
            try {
                seq = getTableSequenceSqlServe(tableName,codeKey,maxlen);
            } catch (Exception e) {
                log.info("错误堆栈信息",e);
            }finally {
                redisUtil.del(key);
            }
            break;
        }
        if (StringUtils.isBlank(seq)){
            seq = getTableSequencenew(tableName,codeKey,maxlen);
        }
        return seq;
    }

    /**
     *
     * @param materialCode 物料号
     * @param pre 拼接前缀
     * @param maxlen 补零长度
     * @return 202404080001
     */
    public  String generateGoodsNoSeq(String materialCode,String pre,int maxlen) {
        String timeForm = "yyyyMMdd";
        if (StringUtils.isBlank(pre)) {
            pre = new SimpleDateFormat(timeForm).format(Calendar.getInstance().getTime());
        }
        if (maxlen < 2){
            maxlen = 2;
        }
        String seq = null;
        String key = "wms:seqcode:"+materialCode+":"+pre;
        RLock lock = redissonClient.getLock(key);
        try {
            boolean b = lock.tryLock(60, 60, TimeUnit.SECONDS);
            if (b){
                seq = getTableSequenceSqlServe(materialCode,pre,maxlen);
            }
        } catch (Exception e) {
            log.info("错误堆栈信息",e);
        }finally {
            if (lock.isHeldByCurrentThread()){
                lock.unlock();
            }
        }
        return seq;
    }

    public String getTableSequencenew (String per,String time,int maxlen) {
        String code = "";
        QueryWrapper<BillSeq> billSeqQueryWrapper = new QueryWrapper<>();
        billSeqQueryWrapper.eq("ID1",per);
        billSeqQueryWrapper.eq("ID2",time);
        try{
            BillSeq billSeq = billSeqMapper.selectOne(billSeqQueryWrapper);
            if(billSeq==null){
                code = time + StringUtil.leftPad(1,maxlen,'0') ;
                billSeq = new BillSeq();
                billSeq.setId1(per);
                billSeq.setId2(time);
                billSeq.setSeq(new BigDecimal("2"));
                billSeqMapper.insert(billSeq);
            }else{
                code =time+ StringUtil.leftPad(billSeq.getSeq().intValue(),maxlen,'0') ;
                BigDecimal  big = billSeq.getSeq();
                big = big.add(new BigDecimal("1"));
                billSeq.setSeq(big);
                billSeqMapper.updateById(billSeq);
            }
        }catch (Exception e){
            e.printStackTrace();
            code = UUIDGenerator.generate();
        }
        return  code;
    }

    public String getTableSequenceSqlServe (String ID1,String ID2,int maxlen) {
        String code = "";
        List<SqlParameter> parameters = Arrays.asList(
                new SqlParameter(Types.VARCHAR),
                new SqlParameter(Types.VARCHAR),
                new SqlOutParameter("SEQ", Types.INTEGER));
        Map<String, Object> t = jdbcTemplate.call(new CallableStatementCreator() {
            @NotNull
            @Override
            public CallableStatement createCallableStatement(@NotNull Connection con) throws SQLException {
                CallableStatement callableStatement = null;
                if(CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVER)||
                        CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)
                ){
                    callableStatement = con.prepareCall("{call P_BILL_ID_SQLSERVE(?,?,?)}");
                }else if(CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_MYSQL)) {
                    callableStatement = con.prepareCall("{call P_BILL_ID_MYSQL(?,?,?)}");
                }else{
                    callableStatement = con.prepareCall("{call P_BILL_ID_ORACLE(?,?,?)}");
                }
                callableStatement.setString(1, ID1);
                callableStatement.setString(2, ID2);
                callableStatement.registerOutParameter(3, Types.INTEGER);
                return callableStatement;
            }
        }, parameters);
        int seq = Integer.parseInt(t.get("SEQ").toString());
        code = ID2 + StringUtil.leftPad(seq,maxlen,'0') ;
        return  code;
    }

}
