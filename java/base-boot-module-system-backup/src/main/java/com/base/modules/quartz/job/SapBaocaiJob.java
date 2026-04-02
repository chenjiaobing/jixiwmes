package com.base.modules.quartz.job;

import com.base.common.api.vo.Result;
import com.base.common.util.DateUtils;
import com.base.modules.lwwms.push.service.ILwPushItemService;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;

@Slf4j
public class SapBaocaiJob extends QuartzJobBean {

    @Autowired
    private ILwPushItemService lwPushItemService;

    private String parameter;

    public void setParameter(String parameter) {
        this.parameter = parameter;
    }

    @Override
    protected void executeInternal(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info(String.format(" baocaijob开始时间:" + DateUtils.getTimestamp()));
        try{
            try{
                Result<?> result = lwPushItemService.postDataTosxSap(null,"baocai",null,null,null);
            }catch (Exception e){
                System.out.println(e);
            }
            log.info(String.format(" baocai成功结束时间:" + DateUtils.getTimestamp()));

        }catch (Exception e){
            e.printStackTrace();
            log.info(String.format("baocaijob失败结束时间:" + DateUtils.getTimestamp()));

        }

    }
}
