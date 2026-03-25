package com.base.modules.jeeoms.service.impl;

import com.base.modules.jeeoms.entity.OmsFbaOrdersDetail;
import com.base.modules.jeeoms.mapper.OmsFbaOrdersDetailMapper;
import com.base.modules.jeeoms.service.IOmsFbaOrdersDetailService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: oms_fba_orders_detail
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
@Service
public class OmsFbaOrdersDetailServiceImpl extends ServiceImpl<OmsFbaOrdersDetailMapper, OmsFbaOrdersDetail> implements IOmsFbaOrdersDetailService {

	@Autowired
	private OmsFbaOrdersDetailMapper omsFbaOrdersDetailMapper;

	@Override
	public List<OmsFbaOrdersDetail> selectByMainId(String mainId) {
		return omsFbaOrdersDetailMapper.selectByMainId(mainId);
	}
}
