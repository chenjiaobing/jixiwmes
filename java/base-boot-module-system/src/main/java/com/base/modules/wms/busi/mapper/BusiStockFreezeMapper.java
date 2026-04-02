package com.base.modules.wms.busi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.busi.entity.BusiStockFreeze;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * @Description: 冻结库存
 * @Author: base-boot
 * @Date:   2022-04-06
 * @Version: V1.0
 */
public interface BusiStockFreezeMapper extends BaseMapper<BusiStockFreeze> {

    Map<String, String> getStatusTotal();

    BusiStockFreeze querySumNum(@Param("busiStock") ApiEntity busiStock);

    boolean checkStockFreeze(String stackNo);
}
