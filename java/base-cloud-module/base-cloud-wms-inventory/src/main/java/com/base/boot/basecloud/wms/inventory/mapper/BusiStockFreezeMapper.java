package com.base.boot.basecloud.wms.inventory.mapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.base.boot.basecloud.wms.inventory.entity.BusiStockFreeze;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.boot.basecloud.wms.inventory.entity.SXOnlineFive;
import com.base.boot.basecloud.wms.inventory.pdaapi.entity.ApiEntity;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 冻结库存
 * @Author: base-boot
 * @Date:   2022-04-06
 * @Version: V1.0
 */
public interface BusiStockFreezeMapper extends BaseMapper<BusiStockFreeze> {

    Map<String, String> getStatusTotal();

    BusiStockFreeze querySumNum(@Param("busiStock") ApiEntity busiStock);
}
