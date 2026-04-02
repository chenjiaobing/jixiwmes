package com.base.modules.wms.sps.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.sps.entity.SpsBindingAgv;
import com.base.modules.wms.sps.mapper.SpsBindingAgvMapper;
import com.base.modules.wms.sps.service.ISpsBindingAgvService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: AGV小车绑定表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
@Service
public class SpsBindingAgvServiceImpl extends ServiceImpl<SpsBindingAgvMapper, SpsBindingAgv> implements ISpsBindingAgvService {

    @Override
    public List<SpsBindingAgv> getBindingByOmNo(String linkNo) {
        LambdaQueryWrapper<SpsBindingAgv> qwBinding = new LambdaQueryWrapper<>();
        qwBinding.eq(SpsBindingAgv::getOmNo,linkNo);
        return list(qwBinding);
    }

    @Override
    public List<SpsBindingAgv> getListByAgvCode(String agvCode) {
        LambdaQueryWrapper<SpsBindingAgv> qwSps = new LambdaQueryWrapper<>();
        qwSps.eq(SpsBindingAgv::getStatus, CommonConstant.TASK_STATUS_WWC);
        qwSps.eq(SpsBindingAgv::getAgvCode, agvCode);
        return this.list(qwSps);
    }
}
