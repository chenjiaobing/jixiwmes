package com.base.modules.quartz.job;

import com.base.common.util.DateUtils;
import com.base.modules.wms.util.DateUtil;
import com.base.modules.wms.util.StoredProcedureCallerUtil;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 *
 */
@DisallowConcurrentExecution
@Slf4j
@Component
public class BusiStockReportJob {

    @Autowired
    private StoredProcedureCallerUtil storedProcedureCallerUtil;

    /**
     * 每天凌晨1点执行
     * 统计昨天的库存
     */
    @Scheduled(cron = "0 1 1 * * ?")
    public void execute(){
        long millis = System.currentTimeMillis();
        log.info("库存报表定时器开始执行每天凌晨1点执行:"+millis);
        try {
            Date yesterday = DateUtil.addDays(new Date(), -1);
            String str = DateUtils.date2Str(yesterday, DateUtils.date_sdf.get());
            storedProcedureCallerUtil.genStockReport(str,str);
            log.info("库存报表定时器执行结束每天凌晨1点执行:"+millis);
        }catch (Exception e){
            log.error("库存报表定时器执行错误每天凌晨1点执行:"+millis,e);
        }
    }
    /**
     * 每天上午8点01分执行
     * 统计昨天8点到今天8点的库存  >= 8 and < 8
     */
    @Scheduled(cron = "0 1 8 * * ?")
    public void executeHour(){
        long millis = System.currentTimeMillis();
        log.info("库存报表定时器开始执行每天上午8点01分执行:"+millis);
        try {
            Date yesterday = DateUtil.addDays(new Date(), -1);
            String str = DateUtils.date2Str(yesterday, DateUtils.date_sdf.get());
            storedProcedureCallerUtil.genStockReportHour(str,str);
            log.info("库存报表定时器执行结束每天上午8点01分执行:"+millis);
        }catch (Exception e){
            log.error("库存报表定时器执行错误每天上午8点01分执行:"+millis,e);
        }
    }
}
