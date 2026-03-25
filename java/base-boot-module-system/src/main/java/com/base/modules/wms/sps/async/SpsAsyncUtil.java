package com.base.modules.wms.sps.async;

import com.base.common.util.RedisUtil;
import com.base.modules.wms.busi.entity.BusiScanLog;
import com.base.modules.wms.busi.service.IBusiScanLogService;
import com.base.modules.wms.sps.entity.SpsDevice;
import com.base.modules.wms.sps.service.ISpsDeviceService;
import com.base.modules.wms.sps.service.ISpsTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Async
@Slf4j
public class SpsAsyncUtil {
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ISpsTaskService spsTaskService;
    @Autowired
    private ISpsDeviceService spsDeviceService;
    @Autowired
    private IBusiScanLogService busiScanLogService;


    public void mspButtonOff(String bqid,String logId){
        SpsDevice device = spsDeviceService.getByBqid(bqid);
        BusiScanLog scanLog = busiScanLogService.getById(logId);
        String message = "";
        try {
            if (device != null){
                message = spsTaskService.mspSwitch(null, "", device.getDeviceNo(), null,null);
            }else{
                message = "墨水瓶不存在bqid"+bqid;
            }
        } catch (Exception e) {
            message = String.format("按键灭灯错误，%s",e.getMessage());
            log.info("SPS按键灭灯错误！",e);
        }
        if (scanLog != null){
            scanLog.setRemark(message);
            busiScanLogService.updateById(scanLog);
        }
    }

}
