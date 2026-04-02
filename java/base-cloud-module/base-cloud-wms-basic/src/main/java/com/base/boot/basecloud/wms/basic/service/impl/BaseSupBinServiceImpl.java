package com.base.boot.basecloud.wms.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.boot.basecloud.wms.basic.entity.BaseSupBin;
import com.base.boot.basecloud.wms.basic.entity.BaseSupBinItem;
import com.base.boot.basecloud.wms.basic.mapper.BaseSupBinItemMapper;
import com.base.boot.basecloud.wms.basic.mapper.BaseSupBinMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseSupBinService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 供应商签约仓位表
 * @Author: base-boot
 * @Date:   2022-04-21
 * @Version: V1.0
 */
@Service
public class BaseSupBinServiceImpl extends ServiceImpl<BaseSupBinMapper, BaseSupBin> implements IBaseSupBinService {

	@Autowired
	private BaseSupBinMapper baseSupBinMapper;
	@Autowired
	private BaseSupBinItemMapper baseSupBinItemMapper;

	@Override
	@Transactional
	public void saveMain(BaseSupBin baseSupBin, List<BaseSupBinItem> baseSupBinItemList) {
		baseSupBinMapper.insert(baseSupBin);
		if(baseSupBinItemList!=null && baseSupBinItemList.size()>0) {
			for(BaseSupBinItem entity:baseSupBinItemList) {
				//外键设置
				entity.setSupplyNo(baseSupBin.getSupplyNo());
				baseSupBinItemMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(BaseSupBin baseSupBin,List<BaseSupBinItem> baseSupBinItemList) {
		baseSupBinMapper.updateById(baseSupBin);

		//1.先删除子表数据
		baseSupBinItemMapper.deleteByMainId(baseSupBin.getSupplyNo());

		//2.子表数据重新插入
		if(baseSupBinItemList!=null && baseSupBinItemList.size()>0) {
			for(BaseSupBinItem entity:baseSupBinItemList) {
				//外键设置
				entity.setSupplyNo(baseSupBin.getSupplyNo());
				baseSupBinItemMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		BaseSupBin baseSupBin = baseSupBinMapper.selectById(id);
		baseSupBinMapper.deleteById(id);
		baseSupBinItemMapper.deleteByMainId(baseSupBin.getSupplyNo());

	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			BaseSupBin baseSupBin = baseSupBinMapper.selectById(id);

			baseSupBinMapper.deleteById(id);
			baseSupBinItemMapper.deleteByMainId(baseSupBin.getSupplyNo());

		}
	}

	@Override
	public BaseSupBin getBySupLyCode(String supplierCode) {
		LambdaQueryWrapper<BaseSupBin> qwBin = new LambdaQueryWrapper<>();
		qwBin.eq(BaseSupBin::getSupplyNo,supplierCode);
		return this.getOne(qwBin,false);
	}

}
