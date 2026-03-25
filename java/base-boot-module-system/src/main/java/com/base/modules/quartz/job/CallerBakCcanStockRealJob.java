package com.base.modules.quartz.job;

import com.base.common.util.DateUtils;
import com.base.modules.wms.util.StoredProcedureCallerUtil;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 计划管理定时任务，查询所有未上线计划，根据生产时间提前时间确定上线任务触发时间
 */
@Slf4j
@Component
@DisallowConcurrentExecution
public class CallerBakCcanStockRealJob implements Job {

    @Autowired
    private StoredProcedureCallerUtil storedProcedureCallerUtil;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        String toDay = DateUtils.getDataString(DateUtils.date_sdf.get());
      try {
          storedProcedureCallerUtil.callerBakCcanStockReal(toDay);
          log.info(String.format(" Base-Boot 数据报表结转定时任务 成功 !  时间:" + DateUtils.getTimestamp()));
      }catch (Exception e){
          e.printStackTrace();
          log.info(String.format(" Base-Boot 数据报表结转定时任务 失败 !  时间:" + DateUtils.getTimestamp()));

      }


    }
}
