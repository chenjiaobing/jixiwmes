package com.base.modules.wms.aps.service.impl;

import com.base.modules.wms.aps.entity.BusiQitaoItem2;
import com.base.modules.wms.aps.mapper.BusiQitaoItem2Mapper;
import com.base.modules.wms.aps.service.IBusiQitaoItem2Service;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 齐套详情
 * @Author: base-boot
 * @Date:   2022-10-12
 * @Version: V1.0
 */
@Service
public class BusiQitaoItem2ServiceImpl extends ServiceImpl<BusiQitaoItem2Mapper, BusiQitaoItem2> implements IBusiQitaoItem2Service {

	@Autowired
	private BusiQitaoItem2Mapper busiQitaoItem2Mapper;

	@Override
	public List<BusiQitaoItem2> selectByMainId(String mainId) {
		return busiQitaoItem2Mapper.selectByMainId(mainId);
	}
}
