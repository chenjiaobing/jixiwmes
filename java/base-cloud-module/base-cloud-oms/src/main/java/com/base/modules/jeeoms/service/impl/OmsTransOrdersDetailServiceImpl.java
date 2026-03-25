package com.base.modules.jeeoms.service.impl;

import com.base.modules.jeeoms.entity.OmsTransOrdersDetail;
import com.base.modules.jeeoms.mapper.OmsTransOrdersDetailMapper;
import com.base.modules.jeeoms.service.IOmsTransOrdersDetailService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: oms_trans_orders_detail
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
@Service
public class OmsTransOrdersDetailServiceImpl extends ServiceImpl<OmsTransOrdersDetailMapper, OmsTransOrdersDetail> implements IOmsTransOrdersDetailService {
	
	@Autowired
	private OmsTransOrdersDetailMapper omsTransOrdersDetailMapper;
	
	@Override
	public List<OmsTransOrdersDetail> selectByMainId(String mainId) {
		return omsTransOrdersDetailMapper.selectByMainId(mainId);
	}
}
