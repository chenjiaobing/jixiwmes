package com.base.boot.basecloud.wms.basic.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.boot.basecloud.wms.basic.entity.BaseGoods;
import com.base.boot.basecloud.wms.basic.entity.BaseSupply;
import com.base.modules.system.entity.SysDictItem;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Component;

// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.system.entity.SysDict;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.system.entity.SysDictItem;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.system.service.ISysDictService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.modules.system.service.ISysDictItemService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.entity.BaseGoods;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.entity.BaseSupply;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.service.IBaseGoodsService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.base.service.IBaseSupplyService;

/**
 * WMS 物料工具类
 * 负责物料基础信息查询、供应商管理、BOM 基础操作
 */
@Component
@Slf4j
public class WmsMaterialUtil {
    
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
    
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     @Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     private ISysDictItemService sysDictItemService;
    
    /**
     * 根据物料编号查询物料信息
     */
    public BaseGoods getGoodsByNo(String materialCode) {
        if (StringUtils.isBlank(materialCode)) {
            return null;
        }
        
        LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
        qw.eq(BaseGoods::getMaterialCode, materialCode);
        return baseGoodsService.getOne(qw);
    }
    
    /**
     * 根据供应商编号查询供应商信息
     */
    public BaseSupply getSupplyByNo(String supplyNo) {
        if (StringUtils.isBlank(supplyNo)) {
            return null;
        }
        
        LambdaQueryWrapper<BaseSupply> qw = new LambdaQueryWrapper<>();
        qw.eq(BaseSupply::getSupplyNo, supplyNo);
        return baseSupplyService.getOne(qw);
    }
    
    /**
     * 字典翻译
     */
    public String translateDict(String dictCode, String dictItemCode) {
        if (StringUtils.isBlank(dictCode) || StringUtils.isBlank(dictItemCode)) {
            return "";
        }
        
        try {
            SysDictItem dictItem = sysDictItemService.getOne(
                new LambdaQueryWrapper<SysDictItem>()
                    .eq(SysDictItem::getDictCode, dictCode)
                    .eq(SysDictItem::getItemValue, dictItemCode)
            );
            return dictItem != null ? dictItem.getItemText() : "";
        } catch (Exception e) {
            log.error("字典翻译失败", e);
            return "";
        }
    }
}
