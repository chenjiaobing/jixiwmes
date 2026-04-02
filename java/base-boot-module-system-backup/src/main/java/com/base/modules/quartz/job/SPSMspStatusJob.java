package com.base.modules.quartz.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.util.DateUtils;
import com.base.modules.wms.sps.entity.SpsDevice;
import com.base.modules.wms.sps.service.ISpsDeviceService;
import com.base.modules.wms.sps.util.SpsToAgvUtil;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

import static com.base.common.constant.CommonConstant.*;

/**
 * 查询墨水屏和网关状态定时器
 */
@Slf4j
@Component
public class SPSMspStatusJob implements Job {
    @Autowired
    private SpsToAgvUtil spsToAgvUtil;
    @Autowired
    private ISpsDeviceService spsDeviceService;
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
//        LambdaQueryWrapper<SpsDevice> qwD = new LambdaQueryWrapper<>();
//        qwD.in(SpsDevice::getDeviceType, SPS_DEVICE_TYPE_MSP,SPS_DEVICE_TYPE_GATEWAY);
//        List<SpsDevice> list = spsDeviceService.list(qwD);
//        for (SpsDevice device : list) {
//            spsToAgvUtil.getDevicMspStatus(device);
//        }
        log.info(String.format(" Base-Boot 查询墨水屏和网关状态定时器  !  时间:" + DateUtils.getTimestamp()));
    }
}
