package com.base.modules.quartz.job;

import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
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
public class updateDataJob implements Job {

    @Autowired
    private StoredProcedureCallerUtil storedProcedureCallerUtil;
    private String parameter;

    public void setParameter(String parameter) {
        this.parameter = parameter;
    }
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        if(StringUtil.isEmpty(parameter)){
            parameter = "1";
        }
        try{
            storedProcedureCallerUtil.updateData(parameter);
        }catch (Exception e){
            e.printStackTrace();
        }

        log.info(String.format(" 更新数据时间:" + DateUtils.getTimestamp()));
    }
}
