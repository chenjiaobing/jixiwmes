package com.base.modules.wms.config.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.config.entity.ConfWave;
import com.base.modules.wms.config.mapper.ConfWaveMapper;
import com.base.modules.wms.config.service.IConfWaveService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 波次配置
 * @Author: base-boot
 * @Date:   2022-04-20
 * @Version: V1.0
 */
@Service
public class ConfWaveServiceImpl extends ServiceImpl<ConfWaveMapper, ConfWave> implements IConfWaveService {


    @Override
    public ConfWave getByBcNo(String bcNo) {
        LambdaQueryWrapper<ConfWave> qwWave = new LambdaQueryWrapper<>();
        qwWave.eq(ConfWave::getBcNo,bcNo);
        return getOne(qwWave,false);
    }
}
