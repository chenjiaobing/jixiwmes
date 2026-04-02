package com.base.modules.wms.config.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.config.mapper.ConfStorTypeMapper;
import com.base.modules.wms.config.service.IConfStorTypeService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 配置表-组织定义-存储类型
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Service
public class ConfStorTypeServiceImpl extends ServiceImpl<ConfStorTypeMapper, ConfStorType> implements IConfStorTypeService {

    @Override
    public ConfStorType getBySortTypeNo(String sortTypeNo) {
        LambdaQueryWrapper<ConfStorType> qwSort = new LambdaQueryWrapper<>();
        qwSort.eq(ConfStorType::getStorTypeNo,sortTypeNo);

        return this.getOne(qwSort,false);
    }
}
