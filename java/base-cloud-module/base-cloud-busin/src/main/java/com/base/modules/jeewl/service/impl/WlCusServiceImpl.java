package com.base.modules.jeewl.service.impl;

import cn.hutool.core.convert.Convert;
import com.base.modules.jeewl.entity.WlCus;
import com.base.modules.jeewl.mapper.WlCusMapper;
import com.base.modules.jeewl.service.IWlCusService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 客户表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Service
public class WlCusServiceImpl extends ServiceImpl<WlCusMapper, WlCus> implements IWlCusService {

    @Autowired
    private  WlCusMapper cusMapper;

    @Override
    public void saveWlCus(WlCus wlCus) {
        String nOCount = cusMapper.queryMaxNo();
        if (StringUtils.isEmpty(nOCount)) {
            nOCount = "00001";
        }
        Integer nos = Convert.toInt(nOCount);
        String controlNo = "KH" + String.format("%05d", nos);
        wlCus.setCusCode(controlNo);
        this.save(wlCus);
    }
}
