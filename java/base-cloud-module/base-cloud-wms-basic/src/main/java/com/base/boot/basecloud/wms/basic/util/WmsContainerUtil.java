package com.base.boot.basecloud.wms.basic.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.boot.basecloud.wms.basic.entity.BaseContainer;
import com.base.boot.basecloud.wms.basic.entity.BaseContainerType;
import org.springframework.stereotype.Component;

// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.entity.BaseContainer;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.entity.BaseContainerType;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.service.*;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
public class WmsContainerUtil {
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     @Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     private IBaseContainerService containerService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     @Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     private WmsRedisUtil wmsRedisUtil;
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     @Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     private IBaseContainerTypeService containerTypeService;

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
