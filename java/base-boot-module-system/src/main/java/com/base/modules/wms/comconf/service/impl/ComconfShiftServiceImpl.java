package com.base.modules.wms.comconf.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.comconf.entity.ComconfShift;
import com.base.modules.wms.comconf.mapper.ComconfShiftMapper;
import com.base.modules.wms.comconf.service.IComconfShiftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 班次
 * @Author: base-boot
 * @Date:   2022-04-09
 * @Version: V1.0
 */
@Service
public class ComconfShiftServiceImpl extends ServiceImpl<ComconfShiftMapper, ComconfShift> implements IComconfShiftService {

    @Autowired
    private ComconfShiftMapper comconfShiftMapper;

    @Override
    public ComconfShift getOneByTime(String expectTime) {
        return comconfShiftMapper.getOneByTime(expectTime);
    }

    @Override
    public ComconfShift getByShiftCode(String bc) {
        LambdaQueryWrapper<ComconfShift> qwShift = new LambdaQueryWrapper<>();
        qwShift.eq(ComconfShift::getShiftCode,bc);
        return getOne(qwShift);
    }
}
