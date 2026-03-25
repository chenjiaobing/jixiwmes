package com.base.modules.quartz.job;

import com.base.common.util.DateUtils;
import com.base.modules.wms.ot.controller.OtInspRuleController;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 点检任务
 *
 * @Author base-boot
 */
@Slf4j
@Component
public class otherTaskJob implements Job {
	/**
	 * 若参数变量名修改 QuartzJobController中也需对应修改
	 */
	private String parameter;

	@Autowired
	private OtInspRuleController otInspRuleController;
	public void setParameter(String parameter) {
		this.parameter = parameter;
	}

	@Override
	public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
		String taskType = this.parameter;//任务类型：点检
		otInspRuleController.geninsprecord(taskType,"");
		log.info(" Job Execution key："+jobExecutionContext.getJobDetail().getKey());
		log.info( String.format("welcome %s! Base-Boot 带参数定时任务 SampleParamJob !   时间:" + DateUtils.now(), this.parameter));
	}



}
