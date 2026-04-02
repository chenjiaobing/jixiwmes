package com.base.boot.basecloud.wms.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.boot.basecloud.wms.basic.entity.BaseContainer;
import com.base.boot.basecloud.wms.basic.entity.BaseContainerType;
import com.base.boot.basecloud.wms.basic.mapper.BaseContainerTypeMapper;
import com.base.boot.basecloud.wms.basic.mapper.BaseContainerMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseContainerService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 盛具管理(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseContainerServiceImpl extends ServiceImpl<BaseContainerMapper, BaseContainer> implements IBaseContainerService {

	@Autowired
	private BaseContainerMapper baseContainerMapper;
	@Autowired
	private BaseContainerTypeMapper baseContainerTypeMapper;

	@Override
	@Transactional
	public void saveMain(BaseContainer baseContainer, List<BaseContainerType> baseContainerTypeList) {
		baseContainerMapper.insert(baseContainer);
		if(baseContainerTypeList!=null && baseContainerTypeList.size()>0) {
			for(BaseContainerType entity:baseContainerTypeList) {
				//外键设置
				entity.setContainerType(baseContainer.getContainerType());
				baseContainerTypeMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(BaseContainer baseContainer,List<BaseContainerType> baseContainerTypeList) {
		baseContainerMapper.updateById(baseContainer);

		//1.先删除子表数据
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			baseContainerTypeMapper.deleteByMainIdOracle(baseContainer.getId());
		}else {
			baseContainerTypeMapper.deleteByMainId(baseContainer.getId());
		}

		//2.子表数据重新插入
		if(baseContainerTypeList!=null && baseContainerTypeList.size()>0) {
			for(BaseContainerType entity:baseContainerTypeList) {
				//外键设置
				entity.setContainerType(baseContainer.getContainerType());
				baseContainerTypeMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			baseContainerTypeMapper.deleteByMainIdOracle(id);
		}else {
			baseContainerTypeMapper.deleteByMainId(id);
		}
		baseContainerMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
				baseContainerTypeMapper.deleteByMainIdOracle(id.toString());
			}else {
				baseContainerTypeMapper.deleteByMainId(id.toString());
			}
			baseContainerMapper.deleteById(id);
		}
	}

	@Override
	public BaseContainer getByConType(String conType,String supply) {
		LambdaQueryWrapper<BaseContainer> qwCon = new LambdaQueryWrapper<>();
		qwCon.eq(BaseContainer::getContainerType,conType);
		if (StringUtils.isNotBlank(supply)) {
			qwCon.eq(BaseContainer::getOwnerNo,supply);
		}
		return this.getOne(qwCon,false);
	}

}
