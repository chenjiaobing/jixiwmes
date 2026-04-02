package com.base.boot.basecloud.wms.basic.service.impl;

import com.base.boot.basecloud.wms.basic.entity.BaseSupplyFile;
import com.base.boot.basecloud.wms.basic.mapper.BaseSupplyFileMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseSupplyFileService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 供应商附件
 * @Author: base-boot
 * @Date:   2022-05-14
 * @Version: V1.0
 */
@Service
public class BaseSupplyFileServiceImpl extends ServiceImpl<BaseSupplyFileMapper, BaseSupplyFile> implements IBaseSupplyFileService {
	
	@Autowired
	private BaseSupplyFileMapper baseSupplyFileMapper;
	
	@Override
	public List<BaseSupplyFile> selectByMainId(String mainId) {
		return baseSupplyFileMapper.selectByMainId(mainId);
	}
}
