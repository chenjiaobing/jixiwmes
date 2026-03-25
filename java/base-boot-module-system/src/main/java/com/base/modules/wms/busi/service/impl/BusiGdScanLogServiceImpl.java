package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.busi.entity.BusiGdScanLog;
import com.base.modules.wms.busi.mapper.BusiGdScanLogMapper;
import com.base.modules.wms.busi.service.IBusiGdScanLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Map;

/**
 * @Description: mes过点信息扫描表
 * @Author: base-boot
 * @Date:   2022-08-16
 * @Version: V1.0
 */
@Service
public class BusiGdScanLogServiceImpl extends ServiceImpl<BusiGdScanLogMapper, BusiGdScanLog> implements IBusiGdScanLogService {

    @Autowired
    private BusiGdScanLogMapper gdScanLogMapper;

    @Override
    public Map<String,String> getSxcl(String dtype,String type) {
        Map<String, String> sxcl = gdScanLogMapper.getSxcl(dtype, type);
        return gdScanLogMapper.getSxcl(dtype,type);
    }

    @Override
    public Map<String, String> getWxxcl(String type) {
        return gdScanLogMapper.getWxxcl(type);
    }

    @Override
    public BusiGdScanLog getByRfid(String rfid) {
        LambdaQueryWrapper<BusiGdScanLog> qwGd1 = new LambdaQueryWrapper<>();
        qwGd1.eq(BusiGdScanLog::getAttr1,rfid);
        return this.getOne(qwGd1);
    }
}
