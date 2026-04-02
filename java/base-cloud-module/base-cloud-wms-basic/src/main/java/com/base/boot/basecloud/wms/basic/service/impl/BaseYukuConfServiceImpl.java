package com.base.boot.basecloud.wms.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.boot.basecloud.wms.basic.entity.BaseYukuConf;
import com.base.boot.basecloud.wms.basic.mapper.BaseYukuConfMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseYukuConfService;
import com.base.boot.basecloud.wms.busi.entity.BusiOm;
// @Deprecated - 缺失的依赖，待修复
// import com.base.boot.basecloud.wms.busi.service.IBusiOmService;
import com.base.modules.wms.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Date;

import static cn.hutool.core.date.DateTime.now;

/**
 * @Description: 越库配置表
 * @Author: base-boot
 * @Date:   2022-04-24
 * @Version: V1.0
 */
@Service
public class BaseYukuConfServiceImpl extends ServiceImpl<BaseYukuConfMapper, BaseYukuConf> implements IBaseYukuConfService {

    @Autowired
// @Deprecated - 缺失的依赖，待修复
//     private IBusiOmService omService;

    @Override
    public BaseYukuConf getYukuConf(String omNo){
        BusiOm om = omService.getByOmNo(omNo);
        Date planTime = new Date();
        if (om != null) {
            planTime = om.getEndTime();
        }
        int diffHour = DateUtil.diffHour(now(), planTime);
        QueryWrapper<BaseYukuConf> qwYueku = new QueryWrapper<>();
        qwYueku.ge("Max_Time", diffHour);
        qwYueku.le("Min_Time", diffHour);

        BaseYukuConf yukuConf = null;
        Page<BaseYukuConf> page1 = new Page<BaseYukuConf>(1, 1);
        yukuConf =  page(page1,qwYueku).getRecords().get(0);
        return yukuConf;
    }
}

