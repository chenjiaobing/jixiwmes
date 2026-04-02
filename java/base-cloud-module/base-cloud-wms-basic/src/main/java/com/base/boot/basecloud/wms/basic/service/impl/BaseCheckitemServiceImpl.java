package com.base.boot.basecloud.wms.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.boot.basecloud.wms.basic.entity.BaseCheckitem;
import com.base.boot.basecloud.wms.basic.entity.BaseCheckDesc;
import com.base.boot.basecloud.wms.basic.mapper.BaseCheckDescMapper;
import com.base.boot.basecloud.wms.basic.mapper.BaseCheckitemMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseCheckitemService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 检验配置
 * @Author: base-boot
 * @Date:   2022-04-08
 * @Version: V1.0
 */
@Service
public class BaseCheckitemServiceImpl extends ServiceImpl<BaseCheckitemMapper, BaseCheckitem> implements IBaseCheckitemService {

	@Autowired
	private BaseCheckitemMapper baseCheckitemMapper;
	@Autowired
	private BaseCheckDescMapper baseCheckDescMapper;
	
	@Override
	@Transactional
	public void saveMain(BaseCheckitem baseCheckitem, List<BaseCheckDesc> baseCheckDescList) {
		baseCheckitemMapper.insert(baseCheckitem);
		if(baseCheckDescList!=null && baseCheckDescList.size()>0) {
			for(BaseCheckDesc entity:baseCheckDescList) {
				//外键设置
				entity.setCheckCode(baseCheckitem.getCheckCode());
				baseCheckDescMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(BaseCheckitem baseCheckitem,List<BaseCheckDesc> baseCheckDescList) {
		baseCheckitemMapper.updateById(baseCheckitem);
		
		//1.先删除子表数据
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			baseCheckDescMapper.deleteByMainIdOracle(baseCheckitem.getId());
		}else {
			baseCheckDescMapper.deleteByMainId(baseCheckitem.getId());
		}

		//2.子表数据重新插入
		if(baseCheckDescList!=null && baseCheckDescList.size()>0) {
			for(BaseCheckDesc entity:baseCheckDescList) {
				//外键设置
				entity.setCheckCode(baseCheckitem.getCheckCode());
				baseCheckDescMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			baseCheckDescMapper.deleteByMainIdOracle(id);
		}else {
			baseCheckDescMapper.deleteByMainId(id);
		}
		baseCheckitemMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
				baseCheckDescMapper.deleteByMainIdOracle(id.toString());
			}else {
				baseCheckDescMapper.deleteByMainId(id.toString());
			}
			baseCheckDescMapper.deleteByMainId(id.toString());
			baseCheckitemMapper.deleteById(id);
		}
	}

	@Override
	public BaseCheckitem getByTaskType(String MaterialType, String taskType) {
		LambdaQueryWrapper<BaseCheckitem> qwCheck = new LambdaQueryWrapper<>();
		qwCheck.eq(BaseCheckitem::getGtypeName,MaterialType);
		qwCheck.eq(BaseCheckitem::getCheckType,taskType);
		return getOne(qwCheck, false);
	}

}
