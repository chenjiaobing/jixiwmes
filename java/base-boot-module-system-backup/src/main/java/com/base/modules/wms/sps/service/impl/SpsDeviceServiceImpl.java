package com.base.modules.wms.sps.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.sps.entity.SpsDevice;
import com.base.modules.wms.sps.mapper.SpsDeviceMapper;
import com.base.modules.wms.sps.service.ISpsDeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;
import java.util.Map;

/**
 * @Description: sps设备管理表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
@Service
public class SpsDeviceServiceImpl extends ServiceImpl<SpsDeviceMapper, SpsDevice> implements ISpsDeviceService {
    @Autowired
    private SpsDeviceMapper spsDeviceMapper;

    @Override
    public SpsDevice getByAgvCode(String agvCode) {
        LambdaQueryWrapper<SpsDevice> qwDevice = new LambdaQueryWrapper<>();
        qwDevice.eq(SpsDevice::getDeviceNo,agvCode);
        return getOne(qwDevice,false);
    }

    @Override
    public SpsDevice getByBqid(String bqid) {
        LambdaQueryWrapper<SpsDevice> qwSpsDev = new LambdaQueryWrapper<>();
        qwSpsDev.eq(SpsDevice::getBqId,bqid);
        qwSpsDev.eq(SpsDevice::getDeviceType, CommonConstant.SPS_DEVICE_TYPE_MSP);
        List<SpsDevice> list = list(qwSpsDev);
        SpsDevice spsDevice = null;
        if (list != null && list.size() > 0){
            spsDevice = list.get(0);
        }
        return spsDevice;
    }

    @Override
    public List<Map<String, String>> getCountByAgvCode(String agvCode,String beLine) {
        return spsDeviceMapper.getCountByAgvCode(agvCode,beLine);
    }

    @Override
    public Integer getCountByAgvCodeAndBinGroup(String agvCode, String binGroup) {
        return spsDeviceMapper.getCountByAgvCodeAndBinGroup(agvCode,binGroup);
    }
}
