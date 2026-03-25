package com.base.modules.jeeoms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.jeeoms.entity.OmsGoodsConfig;
import com.base.modules.jeeoms.mapper.OmsGoodsConfigMapper;
import com.base.modules.jeeoms.service.IOmsGoodsConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: oms_goods_config
 * @Author: base-boot
 * @Date:   2022-07-27
 * @Version: V1.0
 */
@Service
public class OmsGoodsConfigServiceImpl extends ServiceImpl<OmsGoodsConfigMapper, OmsGoodsConfig> implements IOmsGoodsConfigService {

	@Autowired
	private OmsGoodsConfigMapper omsGoodsConfigMapper;

	@Override
	public List<OmsGoodsConfig> selectByMainId(String mainId) {
		return omsGoodsConfigMapper.selectByMainId(mainId);
	}
}
