package com.base.modules.wms.base.service.impl;

import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.modules.wms.base.mapper.BaseGoodsTransportStorMapper;
import com.base.modules.wms.base.service.IBaseGoodsTransportStorService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 物料运输仓位信息(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseGoodsTransportStorServiceImpl extends ServiceImpl<BaseGoodsTransportStorMapper, BaseGoodsTransportStor> implements IBaseGoodsTransportStorService {

	@Autowired
	private BaseGoodsTransportStorMapper baseGoodsTransportStorMapper;

	@Override
	public List<BaseGoodsTransportStor> selectByMainId(String mainId) {
		return baseGoodsTransportStorMapper.selectByMainId(mainId);
	}
}
