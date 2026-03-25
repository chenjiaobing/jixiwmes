package com.base.modules.wms.busi.service.impl;

import com.base.modules.wms.busi.entity.BusiCheckInfo;
import com.base.modules.wms.busi.mapper.BusiCheckInfoMapper;
import com.base.modules.wms.busi.service.IBusiCheckInfoService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 检验明细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiCheckInfoServiceImpl extends ServiceImpl<BusiCheckInfoMapper, BusiCheckInfo> implements IBusiCheckInfoService {

	@Autowired
	private BusiCheckInfoMapper busiCheckInfoMapper;

	@Override
	public List<BusiCheckInfo> selectByMainId(String mainId) {
		return busiCheckInfoMapper.selectByMainId(mainId);
	}

	@Override
	public BigDecimal getAllNgNumByCheckNo(String checkNo) {
		return busiCheckInfoMapper.getAllNgNumByCheckNo(checkNo);
	}
}
