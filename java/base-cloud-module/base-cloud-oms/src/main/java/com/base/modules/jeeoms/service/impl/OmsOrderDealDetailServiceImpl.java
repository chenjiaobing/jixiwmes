package com.base.modules.jeeoms.service.impl;

import com.base.modules.jeeoms.entity.OmsOrderDealDetail;
import com.base.modules.jeeoms.mapper.OmsOrderDealDetailMapper;
import com.base.modules.jeeoms.service.IOmsOrderDealDetailService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 拆单合单主表
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
@Service
public class OmsOrderDealDetailServiceImpl extends ServiceImpl<OmsOrderDealDetailMapper, OmsOrderDealDetail> implements IOmsOrderDealDetailService {

	@Autowired
	private OmsOrderDealDetailMapper omsOrderDealDetailMapper;

	@Override
	public List<OmsOrderDealDetail> selectByMainId(String mainId) {
		return omsOrderDealDetailMapper.selectByMainId(mainId);
	}
}
