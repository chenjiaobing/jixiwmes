package com.base.modules.wms.busi.service.impl;

import com.base.modules.wms.busi.entity.BusiUnnaomalDeal;
import com.base.modules.wms.busi.mapper.BusiUnnaomalDealMapper;
import com.base.modules.wms.busi.service.IBusiUnnaomalDealService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 异常处理表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiUnnaomalDealServiceImpl extends ServiceImpl<BusiUnnaomalDealMapper, BusiUnnaomalDeal> implements IBusiUnnaomalDealService {

	@Autowired
	private BusiUnnaomalDealMapper busiUnnaomalDealMapper;

	@Override
	public List<BusiUnnaomalDeal> selectByMainId(String mainId) {
		return busiUnnaomalDealMapper.selectByMainId(mainId);
	}

	@Override
	public BusiUnnaomalDeal getDescCreateTimeOne(String unnarmalNo) {
		List<BusiUnnaomalDeal> list = this.lambdaQuery().eq(BusiUnnaomalDeal::getUnnarmalNo, unnarmalNo).orderByDesc(BusiUnnaomalDeal::getCreateTime).list();
		if (list != null && !list.isEmpty()) {
			return list.get(0);
		}
		return null;
	}
}
