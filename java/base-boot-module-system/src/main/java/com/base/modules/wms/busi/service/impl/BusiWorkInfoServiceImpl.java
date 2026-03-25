package com.base.modules.wms.busi.service.impl;

import com.base.modules.wms.busi.entity.BusiWorkInfo;
import com.base.modules.wms.busi.mapper.BusiWorkInfoMapper;
import com.base.modules.wms.busi.service.IBusiWorkInfoService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 加工用料详细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiWorkInfoServiceImpl extends ServiceImpl<BusiWorkInfoMapper, BusiWorkInfo> implements IBusiWorkInfoService {
	
	@Autowired
	private BusiWorkInfoMapper busiWorkInfoMapper;
	
	@Override
	public List<BusiWorkInfo> selectByMainId(String mainId) {
		return busiWorkInfoMapper.selectByMainId(mainId);
	}
}
