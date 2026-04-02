package com.base.boot.basecloud.wms.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.util.StringUtil;
import com.base.boot.basecloud.wms.basic.entity.BaseGoodsSupply;
import com.base.boot.basecloud.wms.basic.mapper.BaseGoodsSupplyMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseGoodsSupplyService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 物料供应商信息(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseGoodsSupplyServiceImpl extends ServiceImpl<BaseGoodsSupplyMapper, BaseGoodsSupply> implements IBaseGoodsSupplyService {

	@Autowired
	private BaseGoodsSupplyMapper baseGoodsSupplyMapper;

	@Override
	public List<BaseGoodsSupply> selectByMainId(String mainId) {
		return baseGoodsSupplyMapper.selectByMainId(mainId);
	}

	@Override
	public BaseGoodsSupply getByWhNoGoods(String whNo, String goodsNo, String suplyCode) {
		LambdaQueryWrapper<BaseGoodsSupply> qwGoodsSup = new LambdaQueryWrapper<>();
		qwGoodsSup.eq(BaseGoodsSupply::getWarehouseCode,whNo);
		qwGoodsSup.eq(BaseGoodsSupply::getMaterialCode,goodsNo);
		if(StringUtil.isNotEmpty(suplyCode)){
			qwGoodsSup.eq(BaseGoodsSupply::getSupplyNo,suplyCode);
		}
		return getOne(qwGoodsSup,false);
	}

	@Override
	public BaseGoodsSupply getUniqueGoodsSupply(String whNo, String supplyNo, String goodsNo) {
		LambdaQueryWrapper<BaseGoodsSupply> qwGoodsSup = new LambdaQueryWrapper<>();
		qwGoodsSup.eq(BaseGoodsSupply::getWarehouseCode,whNo);
		if(StringUtil.isNotEmpty(supplyNo)){
			qwGoodsSup.eq(BaseGoodsSupply::getSupplyNo,supplyNo);
		}
		qwGoodsSup.eq(BaseGoodsSupply::getMaterialCode,goodsNo);
		return getOne(qwGoodsSup,false);
	}
}
