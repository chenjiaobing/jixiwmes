package com.base.boot.basecloud.wms.basic.service.impl;

import com.base.boot.basecloud.wms.basic.entity.BaseMultilingual;
import com.base.boot.basecloud.wms.basic.mapper.BaseMultilingualMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseMultilingualService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: base_multilingual
 * @Author: base-boot
 * @Date:   2022-07-14
 * @Version: V1.0
 */
@Service
public class BaseMultilingualServiceImpl extends ServiceImpl<BaseMultilingualMapper, BaseMultilingual> implements IBaseMultilingualService {

    @Autowired
    private  BaseMultilingualMapper baseMultilingualMapper;

    @Override
    public List<BaseMultilingual> listType() {
        return baseMultilingualMapper.listType();
    }
}
