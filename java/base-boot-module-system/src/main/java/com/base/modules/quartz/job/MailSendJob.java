package com.base.modules.quartz.job;

import com.base.common.util.DateUtils;
import com.base.modules.sys.service.impl.MailTaskServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.SpringContextUtils;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * 示例不带参定时任务
 * 
 * @Author Scott
 */
@Slf4j
public class MailSendJob implements Job {

	private String parameter;
	public void setParameter(String parameter) {
		this.parameter = parameter;
	}
	@Override
	public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {

		log.info(" --- MailSendJob任务开始 --- "+parameter);
		try {
			MailTaskServiceImpl mailTaskService = SpringContextUtils.getApplicationContext().getBean(MailTaskServiceImpl.class);
			mailTaskService.sendmail(parameter);
		} catch (Exception e) {
			e.printStackTrace();
		}
		//测试发现 每5秒执行一次
		log.info(" --- MailSendJob执行完毕，时间："+ DateUtils.now()+"---");
	}
}
