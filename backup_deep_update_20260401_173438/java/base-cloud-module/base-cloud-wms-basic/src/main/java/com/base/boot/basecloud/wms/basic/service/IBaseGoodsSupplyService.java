package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseGoodsSupply;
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

    BaseGoodsSupply getByWhNoGoods(String whNo, String goodsNo, String suplyCode);

    BaseGoodsSupply getUniqueGoodsSupply(String whNo, String supplyNo, String goodsNo);
}
