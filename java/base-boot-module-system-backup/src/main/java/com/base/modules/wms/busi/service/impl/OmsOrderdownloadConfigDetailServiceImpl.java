package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.busi.entity.OmsOrderdownloadConfigDetail;
import com.base.modules.wms.busi.mapper.OmsOrderdownloadConfigDetailMapper;
import com.base.modules.wms.busi.service.IOmsOrderdownloadConfigDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: oms_orderdownload_config_detail
 * @Author: base-boot
 * @Date:   2022-06-30
 * @Version: V1.0
 */
@Service
public class OmsOrderdownloadConfigDetailServiceImpl extends ServiceImpl<OmsOrderdownloadConfigDetailMapper, OmsOrderdownloadConfigDetail> implements IOmsOrderdownloadConfigDetailService {

	@Autowired
	private OmsOrderdownloadConfigDetailMapper omsOrderdownloadConfigDetailMapper;

	@Override
	public List<OmsOrderdownloadConfigDetail> selectByMainId(String mainId) {
		return omsOrderdownloadConfigDetailMapper.selectByMainId(mainId);
	}
}
