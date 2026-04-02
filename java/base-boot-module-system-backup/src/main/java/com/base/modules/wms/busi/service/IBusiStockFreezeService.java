package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiStockFreeze;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @Description: 冻结库存
 * @Author: base-boot
 * @Date:   2022-04-06
 * @Version: V1.0
 */
public interface IBusiStockFreezeService extends IService<BusiStockFreeze> {

    void addStockFreeze(BusiStockFreeze busiStockFreeze);
    void addStockFreezelw(BusiStockFreeze busiStockFreeze);
    boolean checkStockFreeze(BusiTaskIm taskIm);
    boolean checkStockFreeze(String stackNo);

    void stockThaw(BusiStockFreeze busiStockFreeze);

    Map<String, String> getStatusTotal();

    BusiStockFreeze querySumNum(ApiEntity busiStock);
}
