package com.base.boot.basecloud.wms.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.boot.basecloud.wms.basic.entity.BaseData;
import com.base.boot.basecloud.wms.basic.mapper.BaseDataMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseDataService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 采集数据中间表
 * @Author: base-boot
 * @Date:   2022-08-04
 * @Version: V1.0
 */
@Service
public class BaseDataServiceImpl extends ServiceImpl<BaseDataMapper, BaseData> implements IBaseDataService {

    @Override
    public void deleteByType(String type) {
        QueryWrapper<BaseData> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type",type);
        this.remove(queryWrapper);
    }
}
