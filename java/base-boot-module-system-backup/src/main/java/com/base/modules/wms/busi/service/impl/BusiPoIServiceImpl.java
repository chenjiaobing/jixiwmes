package com.base.modules.wms.busi.service.impl;

import com.base.modules.wms.busi.entity.BusiPoI;
import com.base.modules.wms.busi.mapper.BusiPoIMapper;
import com.base.modules.wms.busi.service.IBusiPoIService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 采购订单详情
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
@Service
public class BusiPoIServiceImpl extends ServiceImpl<BusiPoIMapper, BusiPoI> implements IBusiPoIService {

	@Autowired
	private BusiPoIMapper busiPoIMapper;

	@Override
	public List<BusiPoI> selectByMainId(String mainId) {
		return busiPoIMapper.selectByMainId(mainId);
	}
}
