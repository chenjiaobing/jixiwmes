package com.base.modules.wms.aps.service.impl;

import com.base.modules.wms.aps.entity.BusiQtResourcePlan;
import com.base.modules.wms.aps.mapper.BusiQtResourcePlanMapper;
import com.base.modules.wms.aps.service.IBusiQtResourcePlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: 齐套资源计划表
 * @Author: base-boot
 * @Date:   2022-10-25
 * @Version: V1.0
 */
@Service
public class BusiQtResourcePlanServiceImpl extends ServiceImpl<BusiQtResourcePlanMapper, BusiQtResourcePlan> implements IBusiQtResourcePlanService {

    @Autowired
    private BusiQtResourcePlanMapper busiQtResourcePlanMapper;

    @Override
    public List<BusiQtResourcePlan> selectByMainId(String mainId) {
        return busiQtResourcePlanMapper.selectByMainId(mainId);
    }
}
