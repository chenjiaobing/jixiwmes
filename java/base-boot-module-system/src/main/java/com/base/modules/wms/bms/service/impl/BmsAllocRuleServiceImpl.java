package com.base.modules.wms.bms.service.impl;

import com.base.modules.wms.bms.entity.BmsAllocRule;
import com.base.modules.wms.bms.mapper.BmsAllocRuleMapper;
import com.base.modules.wms.bms.service.IBmsAllocRuleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 成本分摊规则 Service 实现
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Service
public class BmsAllocRuleServiceImpl extends ServiceImpl<BmsAllocRuleMapper, BmsAllocRule> implements IBmsAllocRuleService {

    @Override
    public List<BmsAllocRule> listEnabledRules() {
        LambdaQueryWrapper<BmsAllocRule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsAllocRule::getEnableFlag, "Y");
        return this.list(queryWrapper);
    }

    @Override
    public List<BmsAllocRule> listByDimension(String dimension) {
        LambdaQueryWrapper<BmsAllocRule> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsAllocRule::getAllocDimension, dimension)
                    .eq(BmsAllocRule::getEnableFlag, "Y");
        return this.list(queryWrapper);
    }
}
