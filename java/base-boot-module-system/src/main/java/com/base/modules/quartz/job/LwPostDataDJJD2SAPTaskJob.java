package com.base.modules.quartz.job;

import com.base.common.util.DateUtils;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@DisallowConcurrentExecution
public class LwPostDataDJJD2SAPTaskJob implements Job {

    @Autowired
    private ILwPushItemService lwPushItemService;

    private String parameter;

    public void setParameter(String parameter) {
        this.parameter = parameter;
    }

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info(String.format(" djjdjob开始时间:" + DateUtils.getTimestamp()));
        try{
            lwPushItemService.postDataDJJDByAll("djjdjob");
            log.info(String.format(" djjdjob成功结束时间:" + DateUtils.getTimestamp()));

        }catch (Exception e){
            e.printStackTrace();
            log.info(String.format(" djjdjob失败结束时间:" + DateUtils.getTimestamp()));

        }

    }
}
