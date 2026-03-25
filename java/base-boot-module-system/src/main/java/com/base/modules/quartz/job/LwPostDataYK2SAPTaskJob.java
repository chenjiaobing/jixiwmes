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
public class LwPostDataYK2SAPTaskJob implements Job {

    @Autowired
    private ILwPushItemService lwPushItemService;

    private String parameter;

    public void setParameter(String parameter) {
        this.parameter = parameter;
    }

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info(String.format(" ykjob开始时间:" + DateUtils.getTimestamp()));
        try{
            lwPushItemService.postDataYKByAll("ykjob");
            log.info(String.format(" ykjob成功结束时间:" + DateUtils.getTimestamp()));

        }catch (Exception e){
            e.printStackTrace();
            log.info(String.format(" ykjob失败结束时间:" + DateUtils.getTimestamp()));

        }

    }
}
