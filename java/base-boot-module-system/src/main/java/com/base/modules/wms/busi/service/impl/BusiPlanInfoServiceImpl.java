package com.base.modules.wms.busi.service.impl;

import com.base.modules.wms.busi.entity.BusiPlanInfo;
import com.base.modules.wms.busi.mapper.BusiPlanInfoMapper;
import com.base.modules.wms.busi.service.IBusiPlanInfoService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 计划详细表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiPlanInfoServiceImpl extends ServiceImpl<BusiPlanInfoMapper, BusiPlanInfo> implements IBusiPlanInfoService {

	@Autowired
	private BusiPlanInfoMapper busiPlanInfoMapper;

	@Override
	public List<BusiPlanInfo> selectByMainId(String mainId) {
		return busiPlanInfoMapper.selectByMainId(mainId);
	}
}
