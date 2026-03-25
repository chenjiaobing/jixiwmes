package com.base.modules.wms.aps.service.impl;

import com.base.modules.wms.aps.entity.BusiQitaoItem1;
import com.base.modules.wms.aps.mapper.BusiQitaoItem1Mapper;
import com.base.modules.wms.aps.service.IBusiQitaoItem1Service;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 需求详情
 * @Author: base-boot
 * @Date:   2022-10-12
 * @Version: V1.0
 */
@Service
public class BusiQitaoItem1ServiceImpl extends ServiceImpl<BusiQitaoItem1Mapper, BusiQitaoItem1> implements IBusiQitaoItem1Service {

	@Autowired
	private BusiQitaoItem1Mapper busiQitaoItem1Mapper;

	@Override
	public List<BusiQitaoItem1> selectByMainId(String mainId) {
		return busiQitaoItem1Mapper.selectByMainId(mainId);
	}
}
