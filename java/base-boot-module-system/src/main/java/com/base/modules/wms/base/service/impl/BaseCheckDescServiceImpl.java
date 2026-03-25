package com.base.modules.wms.base.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.base.entity.BaseCheckDesc;
import com.base.modules.wms.base.mapper.BaseCheckDescMapper;
import com.base.modules.wms.base.service.IBaseCheckDescService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 不良说明
 * @Author: base-boot
 * @Date:   2022-04-08
 * @Version: V1.0
 */
@Service
public class BaseCheckDescServiceImpl extends ServiceImpl<BaseCheckDescMapper, BaseCheckDesc> implements IBaseCheckDescService {

	@Autowired
	private BaseCheckDescMapper baseCheckDescMapper;

	@Override
	public List<BaseCheckDesc> selectByMainId(String mainId) {
		return baseCheckDescMapper.selectByMainId(mainId);
	}

	@Override
	public List<BaseCheckDesc> getByCheckCode(String checkCode) {
		LambdaQueryWrapper<BaseCheckDesc> qwDesc = new LambdaQueryWrapper<>();
		qwDesc.eq(BaseCheckDesc::getCheckCode,checkCode);
		return list(qwDesc);
	}
}
