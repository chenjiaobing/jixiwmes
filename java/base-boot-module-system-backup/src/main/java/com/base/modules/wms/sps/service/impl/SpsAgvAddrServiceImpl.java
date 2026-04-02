package com.base.modules.wms.sps.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.sps.entity.SpsAgvAddr;
import com.base.modules.wms.sps.mapper.SpsAgvAddrMapper;
import com.base.modules.wms.sps.service.ISpsAgvAddrService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: AGV小车位置站点路线表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
@Service
public class SpsAgvAddrServiceImpl extends ServiceImpl<SpsAgvAddrMapper, SpsAgvAddr> implements ISpsAgvAddrService {

    @Override
    public SpsAgvAddr getByStationName(String stationName) {
        LambdaQueryWrapper<SpsAgvAddr> qwSps = new LambdaQueryWrapper<>();
        qwSps.eq(SpsAgvAddr::getStationName,stationName);
        return getOne(qwSps,false);
    }

    @Override
    public SpsAgvAddr getBelongLineByStationArea(String binNo) {
        LambdaQueryWrapper<SpsAgvAddr> qwAddr = new LambdaQueryWrapper<>();
        qwAddr.like(SpsAgvAddr::getStationArea,binNo);
        return getOne(qwAddr,false);
    }

    @Override
    public SpsAgvAddr getByStationArea(String binNo) {
        LambdaQueryWrapper<SpsAgvAddr> qwSps = new LambdaQueryWrapper<>();
        qwSps.like(SpsAgvAddr::getStationArea,binNo);
        return getOne(qwSps,false);
    }
}
