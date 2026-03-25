package com.base.modules.quartz.job;

import com.alibaba.fastjson.JSONObject;
import com.base.common.util.DateUtils;
import com.base.modules.wms.config.controller.api.ChkTaskApiController;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 定时根据盘点配置表生成盘点任务
 */
@Slf4j
@Component
public class ChkTaskJob implements Job {
    @Autowired
    private ChkTaskApiController chkTaskApiController;
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

        JSONObject jsonObject = new JSONObject();
         chkTaskApiController.doCreateChkTask(jsonObject);

        log.info(String.format(" Base-Boot 定时根据盘点配置表生成盘点任务 ChkTaskJob !  时间:" + DateUtils.getTimestamp()));
    }
}
