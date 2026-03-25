package com.base.modules.jeeoms.service.impl;

import com.base.modules.jeeoms.entity.OmsSaleOrdersDetail;
import com.base.modules.jeeoms.mapper.OmsSaleOrdersDetailMapper;
import com.base.modules.jeeoms.service.IOmsSaleOrdersDetailService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: oms_sale_orders_detail
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
@Service
public class OmsSaleOrdersDetailServiceImpl extends ServiceImpl<OmsSaleOrdersDetailMapper, OmsSaleOrdersDetail> implements IOmsSaleOrdersDetailService {

	@Autowired
	private OmsSaleOrdersDetailMapper omsSaleOrdersDetailMapper;

	@Override
	public List<OmsSaleOrdersDetail> selectByMainId(String mainId) {
		return omsSaleOrdersDetailMapper.selectByMainId(mainId);
	}
}
