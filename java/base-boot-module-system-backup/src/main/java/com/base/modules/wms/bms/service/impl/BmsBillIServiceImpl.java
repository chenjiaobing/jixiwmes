package com.base.modules.wms.bms.service.impl;

import com.base.modules.wms.bms.entity.BmsBillI;
import com.base.modules.wms.bms.mapper.BmsBillIMapper;
import com.base.modules.wms.bms.service.IBmsBillIService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 账单详情子
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Service
public class BmsBillIServiceImpl extends ServiceImpl<BmsBillIMapper, BmsBillI> implements IBmsBillIService {

	@Autowired
	private BmsBillIMapper bmsBillIMapper;

	@Override
	public List<BmsBillI> selectByMainId(String mainId) {
		return bmsBillIMapper.selectByMainId(mainId);
	}
}
