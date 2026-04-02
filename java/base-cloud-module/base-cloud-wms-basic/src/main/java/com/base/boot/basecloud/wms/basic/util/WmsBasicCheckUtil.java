package com.base.boot.basecloud.wms.basic.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.util.StringUtil;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.system.entity.SysDict;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.system.entity.SysDictItem;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.system.service.ISysDictService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.entity.BaseGoods;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.entity.BaseSupply;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.service.IBaseGoodsService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.service.IBaseSupplyService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.config.entity.ConfWh;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.config.service.IConfWhService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * WMS 基础数据校验工具类
 * 负责仓库、物料、供应商等基础数据的校验
 */
@Component
@Slf4j
public class WmsBasicCheckUtil {
    
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     @Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     private IConfWhService confWhService;
    
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     @Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     private IBaseGoodsService baseGoodsService;
    
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     @Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     private IBaseSupplyService baseSupplyService;
    
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     @Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     private ISysDictService sysDictService;
    
    /**
     * 校验仓库是否存在
     */
    public boolean validateWarehouse(String warehouseCode) {
        if (StringUtils.isBlank(warehouseCode)) {
            return false;
        }
        
        LambdaQueryWrapper<ConfWh> qw = new LambdaQueryWrapper<>();
        qw.eq(ConfWh::getWarehouseCode, warehouseCode);
        ConfWh confWh = confWhService.getOne(qw);
        
        if (confWh == null) {
            log.warn("仓库不存在：{}", warehouseCode);
            return false;
        }
        
        return true;
    }
    
    /**
     * 校验物料是否存在
     */
    public boolean validateGoods(String materialCode) {
        if (StringUtils.isBlank(materialCode)) {
            return false;
        }
        
        LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
        qw.eq(BaseGoods::getMaterialCode, materialCode);
        BaseGoods goods = baseGoodsService.getOne(qw);
        
        if (goods == null) {
            log.warn("物料不存在：{}", materialCode);
            return false;
        }
        
        return true;
    }
    
    /**
     * 校验供应商是否存在
     */
    public boolean validateSupplier(String supplyNo) {
        if (StringUtils.isBlank(supplyNo)) {
            return false;
        }
        
        LambdaQueryWrapper<BaseSupply> qw = new LambdaQueryWrapper<>();
        qw.eq(BaseSupply::getSupplyNo, supplyNo);
        BaseSupply supply = baseSupplyService.getOne(qw);
        
        if (supply == null) {
            log.warn("供应商不存在：{}", supplyNo);
            return false;
        }
        
        return true;
    }
}
