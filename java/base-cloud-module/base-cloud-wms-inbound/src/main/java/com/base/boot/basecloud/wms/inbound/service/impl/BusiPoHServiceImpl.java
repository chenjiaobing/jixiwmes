package com.base.boot.basecloud.wms.inbound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.boot.basecloud.wms.inbound.entity.BusiPoH;
import com.base.boot.basecloud.wms.inbound.entity.BusiPoI;
import com.base.boot.basecloud.wms.inbound.mapper.BusiPoIMapper;
import com.base.boot.basecloud.wms.inbound.mapper.BusiPoHMapper;
import com.base.boot.basecloud.wms.inbound.service.IBusiPoHService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;
import java.util.Map;

/**
 * @Description: 采购订单
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
@Service
public class BusiPoHServiceImpl extends ServiceImpl<BusiPoHMapper, BusiPoH> implements IBusiPoHService {

	@Autowired
	private BusiPoHMapper busiPoHMapper;
	@Autowired
	private BusiPoIMapper busiPoIMapper;

	@Override
	@Transactional
	public void saveMain(BusiPoH busiPoH, List<BusiPoI> busiPoIList) {
		busiPoHMapper.insert(busiPoH);
		if(busiPoIList!=null && busiPoIList.size()>0) {
			int i= 10;
			for(BusiPoI entity:busiPoIList) {
				//外键设置
				i= i+10;
				entity.setPoItem(Integer.toString(i));
				entity.setPoNo(busiPoH.getPoNo());
				busiPoIMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(BusiPoH busiPoH,List<BusiPoI> busiPoIList) {
		busiPoHMapper.updateById(busiPoH);

		//1.先删除子表数据
		busiPoIMapper.deleteByMainId(busiPoH.getPoNo());

		//2.子表数据重新插入
		if(busiPoIList!=null && busiPoIList.size()>0) {
			int i= 10;
			for(BusiPoI entity:busiPoIList) {
				//外键设置
				entity.setPoNo(busiPoH.getPoNo());
				entity.setPoItem(Integer.toString(i));
				i= i+10;
				busiPoIMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		BusiPoH busiPoH = busiPoHMapper.selectById(id);
		busiPoIMapper.deleteByMainId(busiPoH.getPoNo());
		busiPoHMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			BusiPoH busiPoH = busiPoHMapper.selectById(id);
			busiPoIMapper.deleteByMainId(busiPoH.getPoNo());
			busiPoHMapper.deleteById(id);
		}
	}

	@Override
	public BusiPoH getByPoNo(String poNo) {
		LambdaQueryWrapper<BusiPoH> qwPoH = new LambdaQueryWrapper<>();
		qwPoH.eq(BusiPoH::getPoNo,poNo);
		return this.getOne(qwPoH,false);
	}

	@Override
	public Map<String, String> getStatusTotal() {
		return busiPoHMapper.getStatusTotal();
	}

}
