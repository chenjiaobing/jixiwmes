package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.base.modules.wms.busi.entity.BusiScanLog;
import com.base.modules.wms.busi.mapper.BusiScanLogMapper;
import com.base.modules.wms.busi.service.IBusiScanLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 硬件扫描记录表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiScanLogServiceImpl extends ServiceImpl<BusiScanLogMapper, BusiScanLog> implements IBusiScanLogService {

    @Autowired
    private BusiScanLogMapper busiScanLogMapper;
    @Override
    public List<BusiScanLog> selectList(Wrapper queryWrapper) {
        return busiScanLogMapper.selectList(queryWrapper);
    }
}
