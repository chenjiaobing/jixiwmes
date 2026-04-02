package com.base.modules.wms.config.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.config.entity.ConfWhPick;
import com.base.modules.wms.config.mapper.ConfWhPickMapper;
import com.base.modules.wms.config.service.IConfWhPickService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 配置表-组织定义-仓库分配
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Service
public class ConfWhPickServiceImpl extends ServiceImpl<ConfWhPickMapper, ConfWhPick> implements IConfWhPickService {

    @Override
    public ConfWhPick getByFactoryNoAndAddrNo(String factory, String lgort) {
        LambdaQueryWrapper<ConfWhPick> qwPick = new LambdaQueryWrapper<>();
        qwPick.eq(ConfWhPick::getFactory,factory);
        qwPick.eq(ConfWhPick::getAddrNo,lgort);
        return getOne(qwPick,false);
    }
}
