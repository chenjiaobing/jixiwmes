package com.base.modules.wms.base.service.impl;

import com.base.modules.wms.base.entity.BaseGoodsStor;
import com.base.modules.wms.base.mapper.BaseGoodsStorMapper;
import com.base.modules.wms.base.service.IBaseGoodsStorService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 物料仓储数据(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseGoodsStorServiceImpl extends ServiceImpl<BaseGoodsStorMapper, BaseGoodsStor> implements IBaseGoodsStorService {
	
	@Autowired
	private BaseGoodsStorMapper baseGoodsStorMapper;
	
	@Override
	public List<BaseGoodsStor> selectByMainId(String mainId) {
		return baseGoodsStorMapper.selectByMainId(mainId);
	}
}
