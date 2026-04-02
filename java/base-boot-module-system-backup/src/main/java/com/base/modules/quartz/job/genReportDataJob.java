package com.base.modules.quartz.job;

import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.wms.util.StoredProcedureCallerUtil;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 生成报表数据
 */
@Slf4j
@Component
public class genReportDataJob implements Job {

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
            storedProcedureCallerUtil.genreportData(parameter);
        }catch (Exception e){
            e.printStackTrace();
        }

        log.info(String.format(" 生成报表数据:" + DateUtils.getTimestamp()));
    }
}
