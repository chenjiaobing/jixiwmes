package com.base.modules.wms.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.base.entity.BaseContainer;
import com.base.modules.wms.base.entity.BaseContainerType;
import com.base.modules.wms.base.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
public class WmsContainerUtil {
    @Autowired
    private IBaseContainerService containerService;
    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBaseContainerTypeService containerTypeService;

    public int getCountUse(String tarStorage, String GoodsNo, String warehouseCode) {
        LambdaQueryWrapper<BaseContainerType> qwCon = new LambdaQueryWrapper<>();
        qwCon.likeRight(BaseContainerType::getNowAddr, tarStorage);
        qwCon.exists("SELECT 1 FROM v_busi_stock bu WHERE " +
                "base_container_type.CONTAINER_NO = bu.STACK_NO and bu.STOCK_NUM > 0 and" +
                " bu.material_code = '" + GoodsNo + "' and " +
                " bu.STORAGE_TYPE = 'temp' and " +
                "bu.STORAGE_CODE like '" + tarStorage + "%' and " +
                "bu.warehouse_code = '" + warehouseCode + "'");
        int count = containerTypeService.count(qwCon);
        return count;
    }
    public BaseContainerType getByStackNo(String stackNo ) {
        return containerTypeService.getByStackNo(stackNo);
    }
    public BaseContainer getBaseContainerByStackNo(String stackNo ) {
        BaseContainerType byStackNo = containerTypeService.getByStackNo(stackNo);
        if(byStackNo==null){
            return null;
        }
        LambdaQueryWrapper<BaseContainer> qwCon = new LambdaQueryWrapper<>();
        qwCon.eq(BaseContainer::getContainerType,byStackNo.getContainerType());
        BaseContainer con = containerService.getOne(qwCon, false);
        return con;
    }


}
