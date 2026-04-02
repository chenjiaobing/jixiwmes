package com.base.modules.wms.config.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.config.entity.ConfStrategyGrOrderBy;
import com.base.modules.wms.config.mapper.ConfStrategyGrOrderByMapper;
import com.base.modules.wms.config.service.IConfStrategyGrOrderByService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 配置表-策略-入库排序策略
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
@Service
public class ConfStrategyGrOrderByServiceImpl extends ServiceImpl<ConfStrategyGrOrderByMapper, ConfStrategyGrOrderBy> implements IConfStrategyGrOrderByService {

    @Override
    public ConfStrategyGrOrderBy getByWhNoStoreType(String warehouseCode, String storeType) {
        LambdaQueryWrapper<ConfStrategyGrOrderBy> qwConf = new LambdaQueryWrapper<>();
        qwConf.eq(ConfStrategyGrOrderBy::getWarehouseCode,warehouseCode);
        qwConf.eq(ConfStrategyGrOrderBy::getStorTypeNo,storeType);
        return getOne(qwConf);
    }
}
