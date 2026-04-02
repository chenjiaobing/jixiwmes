package com.base.boot.basecloud.wms.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.boot.basecloud.wms.basic.entity.BaseContainerType;
import com.base.boot.basecloud.wms.basic.mapper.BaseContainerTypeMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseContainerTypeService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 盛具子类管理(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseContainerTypeServiceImpl extends ServiceImpl<BaseContainerTypeMapper, BaseContainerType> implements IBaseContainerTypeService {

	@Autowired
	private BaseContainerTypeMapper baseContainerTypeMapper;

	@Override
	public List<BaseContainerType> selectByMainId(String mainId) {
		return baseContainerTypeMapper.selectByMainId(mainId);
	}

	@Override
	public BaseContainerType getByStackNo(String stackNo) {
		if (StringUtils.isBlank(stackNo)){
			return null;
		}
		LambdaQueryWrapper<BaseContainerType> qwConType = new LambdaQueryWrapper<>();
		qwConType.eq(BaseContainerType::getContainerNo,stackNo)
				.or()
				.eq(BaseContainerType::getRfid,stackNo);
		return this.getOne(qwConType,false);
	}
}
