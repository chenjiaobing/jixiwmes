package com.base.modules.wms.ot.service.impl;

import com.base.modules.wms.ot.entity.OtMacTaskOper;
import com.base.modules.wms.ot.mapper.OtMacTaskOperMapper;
import com.base.modules.wms.ot.service.IOtMacTaskOperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 设备任务处理
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Service
public class OtMacTaskOperServiceImpl extends ServiceImpl<OtMacTaskOperMapper, OtMacTaskOper> implements IOtMacTaskOperService {

    @Autowired
    private OtMacTaskOperMapper otMacTaskOperMapper;


    @Override
    public List<OtMacTaskOper> selectByMainId(String id) {
        return otMacTaskOperMapper.selectByMainId(id);
    }
}
