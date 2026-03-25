package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.busi.entity.BusiWorkLogInfo;
import com.base.modules.wms.busi.mapper.BusiWorkLogInfoMapper;
import com.base.modules.wms.busi.service.IBusiWorkLogInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Description: 加工日志详细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiWorkLogInfoServiceImpl extends ServiceImpl<BusiWorkLogInfoMapper, BusiWorkLogInfo> implements IBusiWorkLogInfoService {

	@Autowired
	private BusiWorkLogInfoMapper busiWorkLogInfoMapper;

	@Override
	public List<BusiWorkLogInfo> selectByMainId(String mainId) {
		return busiWorkLogInfoMapper.selectByMainId(mainId);
	}
}
