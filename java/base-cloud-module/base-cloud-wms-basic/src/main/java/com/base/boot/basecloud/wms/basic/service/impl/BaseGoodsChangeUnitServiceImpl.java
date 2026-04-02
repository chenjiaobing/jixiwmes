package com.base.boot.basecloud.wms.basic.service.impl;

import com.base.boot.basecloud.wms.basic.entity.BaseGoodsChangeUnit;
import com.base.boot.basecloud.wms.basic.mapper.BaseGoodsChangeUnitMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseGoodsChangeUnitService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 物料转换单位(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseGoodsChangeUnitServiceImpl extends ServiceImpl<BaseGoodsChangeUnitMapper, BaseGoodsChangeUnit> implements IBaseGoodsChangeUnitService {

	@Autowired
	private BaseGoodsChangeUnitMapper baseGoodsChangeUnitMapper;

	@Override
	public List<BaseGoodsChangeUnit> selectByMainId(String mainId) {
		return baseGoodsChangeUnitMapper.selectByMainId(mainId);
	}
}
