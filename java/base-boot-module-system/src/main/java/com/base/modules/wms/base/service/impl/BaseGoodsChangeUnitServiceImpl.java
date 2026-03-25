package com.base.modules.wms.base.service.impl;

import com.base.modules.wms.base.entity.BaseGoodsChangeUnit;
import com.base.modules.wms.base.mapper.BaseGoodsChangeUnitMapper;
import com.base.modules.wms.base.service.IBaseGoodsChangeUnitService;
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
