package com.base.modules.wms.base.service;

import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 物料供应商信息(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseGoodsSupplyService extends IService<BaseGoodsSupply> {

	List<BaseGoodsSupply> selectByMainId(String mainId);

    BaseGoodsSupply getByWhNoGoods(String warehouseCode, String materialCode, String supplierCode);

    BaseGoodsSupply getUniqueGoodsSupply(String warehouseCode, String supplyNo, String materialCode);
}
