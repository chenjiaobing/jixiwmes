package com.base.modules.jeeoms.service.impl;

import com.base.modules.jeeoms.entity.OmsTransOrders;
import com.base.modules.jeeoms.entity.OmsTransOrdersDetail;
import com.base.modules.jeeoms.mapper.OmsTransOrdersDetailMapper;
import com.base.modules.jeeoms.mapper.OmsTransOrdersMapper;
import com.base.modules.jeeoms.service.IOmsTransOrdersService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: oms_trans_orders
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
@Service
public class OmsTransOrdersServiceImpl extends ServiceImpl<OmsTransOrdersMapper, OmsTransOrders> implements IOmsTransOrdersService {

	@Autowired
	private OmsTransOrdersMapper omsTransOrdersMapper;
	@Autowired
	private OmsTransOrdersDetailMapper omsTransOrdersDetailMapper;
	
	@Override
	@Transactional
	public void saveMain(OmsTransOrders omsTransOrders, List<OmsTransOrdersDetail> omsTransOrdersDetailList) {
		omsTransOrdersMapper.insert(omsTransOrders);
		if(omsTransOrdersDetailList!=null && omsTransOrdersDetailList.size()>0) {
			for(OmsTransOrdersDetail entity:omsTransOrdersDetailList) {
				//外键设置
				entity.setOmsOrderCode(omsTransOrders.getOmsOrderCode());
				omsTransOrdersDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(OmsTransOrders omsTransOrders,List<OmsTransOrdersDetail> omsTransOrdersDetailList) {
		omsTransOrdersMapper.updateById(omsTransOrders);
		
		//1.先删除子表数据
		omsTransOrdersDetailMapper.deleteByMainId(omsTransOrders.getOmsOrderCode());
		
		//2.子表数据重新插入
		if(omsTransOrdersDetailList!=null && omsTransOrdersDetailList.size()>0) {
			for(OmsTransOrdersDetail entity:omsTransOrdersDetailList) {
				//外键设置
				entity.setOmsOrderCode(omsTransOrders.getOmsOrderCode());
				omsTransOrdersDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		OmsTransOrders omsTransOrders = this.getById(id);
		omsTransOrdersDetailMapper.deleteByMainId(omsTransOrders.getOmsOrderCode());
		omsTransOrdersMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			OmsTransOrders omsTransOrders = this.getById(id);
			omsTransOrdersDetailMapper.deleteByMainId(omsTransOrders.getOmsOrderCode());
			omsTransOrdersMapper.deleteById(id);
		}
	}
	
}
