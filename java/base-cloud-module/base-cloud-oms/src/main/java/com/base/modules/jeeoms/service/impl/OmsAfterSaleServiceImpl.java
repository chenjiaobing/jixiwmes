package com.base.modules.jeeoms.service.impl;

import com.base.modules.jeeoms.entity.OmsAfterSale;
import com.base.modules.jeeoms.entity.OmsAfterSaleDetail;
import com.base.modules.jeeoms.mapper.OmsAfterSaleDetailMapper;
import com.base.modules.jeeoms.mapper.OmsAfterSaleMapper;
import com.base.modules.jeeoms.service.IOmsAfterSaleService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 售后
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
@Service
public class OmsAfterSaleServiceImpl extends ServiceImpl<OmsAfterSaleMapper, OmsAfterSale> implements IOmsAfterSaleService {

	@Autowired
	private OmsAfterSaleMapper omsAfterSaleMapper;
	@Autowired
	private OmsAfterSaleDetailMapper omsAfterSaleDetailMapper;

	@Override
	@Transactional
	public void saveMain(OmsAfterSale omsAfterSale, List<OmsAfterSaleDetail> omsAfterSaleDetailList) {
		omsAfterSaleMapper.insert(omsAfterSale);
		if(omsAfterSaleDetailList!=null && omsAfterSaleDetailList.size()>0) {
			for(OmsAfterSaleDetail entity:omsAfterSaleDetailList) {
				//外键设置
				entity.setOmsOrderCode(omsAfterSale.getOmsOrderCode());
				omsAfterSaleDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(OmsAfterSale omsAfterSale,List<OmsAfterSaleDetail> omsAfterSaleDetailList) {
		omsAfterSaleMapper.updateById(omsAfterSale);

		//1.先删除子表数据
		omsAfterSaleDetailMapper.deleteByMainId(omsAfterSale.getId());

		//2.子表数据重新插入
		if(omsAfterSaleDetailList!=null && omsAfterSaleDetailList.size()>0) {
			for(OmsAfterSaleDetail entity:omsAfterSaleDetailList) {
				//外键设置
				entity.setOmsOrderCode(omsAfterSale.getOmsOrderCode());
				omsAfterSaleDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		omsAfterSaleDetailMapper.deleteByMainId(id);
		omsAfterSaleMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			omsAfterSaleDetailMapper.deleteByMainId(id.toString());
			omsAfterSaleMapper.deleteById(id);
		}
	}

}
