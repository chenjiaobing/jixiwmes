package com.base.modules.wms.config.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.config.entity.ConfWh;
import com.base.modules.wms.config.mapper.ConfWhMapper;
import com.base.modules.wms.config.service.IConfWhService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 配置表-组织定义-仓库
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Service
public class ConfWhServiceImpl extends ServiceImpl<ConfWhMapper, ConfWh> implements IConfWhService {

    @Override
    public ConfWh getByWhNo(String warehouseCode) {
        LambdaQueryWrapper<ConfWh> qwWh = new LambdaQueryWrapper<>();
        qwWh.eq(ConfWh::getWarehouseCode,warehouseCode);

        return getOne(qwWh,false);
    }
}
