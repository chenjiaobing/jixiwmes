package com.base.modules.wms.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.config.service.IConfCodeService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
public class WmsDeviceUtil {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private IConfCodeService codeService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBaseBinService baseBinService;
    public BaseBin getBaseBinByDevice(String DeviceType,
                                      String DeviceId,
                                      String axisx,
                                      String axisy,
                                      String axisz) {
       BaseBin baseBin = null;
       QueryWrapper<BaseBin> queryWrapper = new QueryWrapper<>();
        if(StringUtils.isEmpty(DeviceType)){
           DeviceType = WmsConstant.DEVICE_TYPE_RFID;
       }
       if(WmsConstant.DEVICE_TYPE_RFID.equals(DeviceType)){
           queryWrapper.eq("rfid",DeviceId);
       }
        if(WmsConstant.DEVICE_TYPE_UWB.equals(DeviceType)){
            queryWrapper.eq("gps_Id",DeviceId);
            if(StringUtils.isEmpty(axisx)){
                queryWrapper.ge("axis_X0",axisx);
                queryWrapper.le("axis_X1",axisx);
            }
            if(StringUtils.isEmpty(axisy)){
                queryWrapper.ge("axis_y0",axisy);
                queryWrapper.le("axis_y1",axisy);
            }
            if(StringUtils.isEmpty(axisz)){
                queryWrapper.ge("axis_z0",axisz);
                queryWrapper.le("axis_z1",axisz);
            }
        }
        if(WmsConstant.DEVICE_TYPE_QRCODE.equals(DeviceType)){
            queryWrapper.eq("bin_Bar_Code",DeviceId);
        }
        List<BaseBin> list = baseBinService.list(queryWrapper);
        if(list!=null&&list.size()>0){
            baseBin = list.get(0);
        }
        return baseBin;
    }
}
