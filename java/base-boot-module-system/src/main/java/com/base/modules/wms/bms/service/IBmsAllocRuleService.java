package com.base.modules.wms.bms.service;

import com.base.modules.wms.bms.entity.BmsAllocRule;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 成本分摊规则 Service 接口
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
public interface IBmsAllocRuleService extends IService<BmsAllocRule> {

    /**
     * 查询所有启用的分摊规则
     * @return 启用的规则列表
     */
    List<BmsAllocRule> listEnabledRules();

    /**
     * 根据维度查询规则
     * @param dimension 分摊维度
     * @return 规则列表
     */
    List<BmsAllocRule> listByDimension(String dimension);
}
