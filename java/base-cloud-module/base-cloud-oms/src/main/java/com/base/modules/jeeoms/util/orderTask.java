package com.base.modules.jeeoms.util;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.modules.jeeoms.entity.OmsOrderdownloadLog;
import com.base.modules.jeeoms.service.IOmsOrderdownloadLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 定时任务
 */
@Service("orderTask")
@Slf4j
public class orderTask {

	ExecutorService executor = Executors.newFixedThreadPool(8);

	@Autowired
	private SmsSendImpl SmsSendImpl;

	@Autowired
	private IOmsOrderdownloadLogService loadLogService;


	//扫描下载记录表
//	@Scheduled(cron = "0 */1 * * * ?")
	public void rundowntasks() {
		try{
			executor.execute(new Runnable() {
				@Override
				public void run() {
					QueryWrapper<OmsOrderdownloadLog> queryWrapper8 = new QueryWrapper<>();
					queryWrapper8.eq("oms_covert_status", "NO");
					queryWrapper8.orderByDesc("create_time");
					List<OmsOrderdownloadLog> orderdownloadLogs = loadLogService.list(queryWrapper8);
					for (OmsOrderdownloadLog orderdownloadLog : orderdownloadLogs) {
						SmsSendImpl.rundowntask(orderdownloadLog.getId());
					}
				}
			});
		}catch (Exception e){
		}
	}


//	@Scheduled(cron = "0 */1 * * * ?")
	public void rundowntasks2() {
		try{
			executor.execute(new Runnable() {
				@Override
				public void run() {
					QueryWrapper<OmsOrderdownloadLog> queryWrapper8 = new QueryWrapper<>();
					queryWrapper8.eq("oms_covert_status", "NO");
					queryWrapper8.orderByDesc("create_time");
					List<OmsOrderdownloadLog> orderdownloadLogs = loadLogService.list(queryWrapper8);
					for (OmsOrderdownloadLog orderdownloadLog : orderdownloadLogs) {
						SmsSendImpl.rundowntask1(orderdownloadLog.getId());
					}
				}
			});
		}catch (Exception e){
		}
	}



	//自动拆单合单
//	@Scheduled(cron = "0 */1 * * * ?")
	public void autosplitOrders() {
		try{
			executor.execute(new Runnable() {
				@Override
				public void run() {
					SmsSendImpl.autosplitOrders();
				}
			});
		}catch (Exception e){
		}
	}


}
