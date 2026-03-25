package com.base.modules.jeeoms.service.impl;

import com.base.modules.jeeoms.entity.OmsFbaOrders;
import com.base.modules.jeeoms.entity.OmsFbaOrdersDetail;
import com.base.modules.jeeoms.mapper.OmsFbaOrdersDetailMapper;
import com.base.modules.jeeoms.mapper.OmsFbaOrdersMapper;
import com.base.modules.jeeoms.service.IOmsFbaOrdersService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: oms_fba_orders
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
@Service
public class OmsFbaOrdersServiceImpl extends ServiceImpl<OmsFbaOrdersMapper, OmsFbaOrders> implements IOmsFbaOrdersService {

	@Autowired
	private OmsFbaOrdersMapper omsFbaOrdersMapper;
	@Autowired
	private OmsFbaOrdersDetailMapper omsFbaOrdersDetailMapper;

	@Override
	@Transactional
	public void saveMain(OmsFbaOrders omsFbaOrders, List<OmsFbaOrdersDetail> omsFbaOrdersDetailList) {
		omsFbaOrdersMapper.insert(omsFbaOrders);
		if(omsFbaOrdersDetailList!=null && omsFbaOrdersDetailList.size()>0) {
			for(OmsFbaOrdersDetail entity:omsFbaOrdersDetailList) {
				//外键设置
				entity.setOmsOrderCode(omsFbaOrders.getOmsOrderCode());
				omsFbaOrdersDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(OmsFbaOrders omsFbaOrders,List<OmsFbaOrdersDetail> omsFbaOrdersDetailList) {
		omsFbaOrdersMapper.updateById(omsFbaOrders);

		//1.先删除子表数据
		omsFbaOrdersDetailMapper.deleteByMainId(omsFbaOrders.getOmsOrderCode());

		//2.子表数据重新插入
		if(omsFbaOrdersDetailList!=null && omsFbaOrdersDetailList.size()>0) {
			for(OmsFbaOrdersDetail entity:omsFbaOrdersDetailList) {
				//外键设置
				entity.setOmsOrderCode(omsFbaOrders.getOmsOrderCode());
				omsFbaOrdersDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		OmsFbaOrders omsFbaOrders = this.getById(id);
		omsFbaOrdersDetailMapper.deleteByMainId(omsFbaOrders.getOmsOrderCode());
		omsFbaOrdersMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			OmsFbaOrders omsFbaOrders = this.getById(id);
			omsFbaOrdersDetailMapper.deleteByMainId(omsFbaOrders.getOmsOrderCode());
			omsFbaOrdersMapper.deleteById(id);
		}
	}

}
