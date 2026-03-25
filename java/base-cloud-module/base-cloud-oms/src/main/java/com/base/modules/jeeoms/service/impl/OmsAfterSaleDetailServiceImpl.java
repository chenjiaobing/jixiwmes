package com.base.modules.jeeoms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.jeeoms.entity.OmsAfterSaleDetail;
import com.base.modules.jeeoms.mapper.OmsAfterSaleDetailMapper;
import com.base.modules.jeeoms.service.IOmsAfterSaleDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 售后子表
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
@Service
public class OmsAfterSaleDetailServiceImpl extends ServiceImpl<OmsAfterSaleDetailMapper, OmsAfterSaleDetail> implements IOmsAfterSaleDetailService {

	@Autowired
	private OmsAfterSaleDetailMapper omsAfterSaleDetailMapper;

	@Override
	public List<OmsAfterSaleDetail> selectByMainId(String mainId) {
		return omsAfterSaleDetailMapper.selectByMainId(mainId);
	}
}
