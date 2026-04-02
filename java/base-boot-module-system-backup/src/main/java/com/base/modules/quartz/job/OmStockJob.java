package com.base.modules.quartz.job;

import com.base.common.util.DateUtils;
import com.base.modules.wms.busi.service.IBusiImOmLogService;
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
public class OmStockJob implements Job {

    @Autowired
    private IBusiImOmLogService busiImOmLogService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        busiImOmLogService.jpck("0","700");
        log.info(String.format(" Base-Boot 集配区库存扣除定时器 SampleJob !  时间:" + DateUtils.getTimestamp()));
    }
}
