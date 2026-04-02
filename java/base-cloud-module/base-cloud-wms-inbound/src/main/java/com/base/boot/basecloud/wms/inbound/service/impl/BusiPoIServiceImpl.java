package com.base.boot.basecloud.wms.inbound.service.impl;

import com.base.boot.basecloud.wms.inbound.entity.BusiPoI;
import com.base.boot.basecloud.wms.inbound.mapper.BusiPoIMapper;
import com.base.boot.basecloud.wms.inbound.service.IBusiPoIService;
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
