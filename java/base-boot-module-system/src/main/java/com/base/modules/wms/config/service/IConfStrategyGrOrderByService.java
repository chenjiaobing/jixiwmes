package com.base.modules.wms.config.service;

import com.base.modules.wms.config.entity.ConfStrategyGrOrderBy;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 配置表-策略-入库排序策略
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
public interface IConfStrategyGrOrderByService extends IService<ConfStrategyGrOrderBy> {

    ConfStrategyGrOrderBy getByWhNoStoreType(String warehouseCode, String storeType);
}
