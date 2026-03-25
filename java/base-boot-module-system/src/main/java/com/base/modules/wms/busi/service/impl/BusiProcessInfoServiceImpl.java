package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.busi.entity.BusiProcessInfo;
import com.base.modules.wms.busi.mapper.BusiProcessInfoMapper;
import com.base.modules.wms.busi.service.IBusiProcessInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 加工用料详细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiProcessInfoServiceImpl extends ServiceImpl<BusiProcessInfoMapper, BusiProcessInfo> implements IBusiProcessInfoService {

	@Autowired
	private BusiProcessInfoMapper busiProcessInfoMapper;

	@Override
	public List<BusiProcessInfo> selectByMainId(String mainId) {
		return busiProcessInfoMapper.selectByMainId(mainId);
	}
}
