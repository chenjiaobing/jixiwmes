package com.base.modules.wms.bms.service.impl;

import com.base.modules.wms.bms.entity.BmsCostRuleI;
import com.base.modules.wms.bms.mapper.BmsCostRuleIMapper;
import com.base.modules.wms.bms.service.IBmsCostRuleIService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 计费规则子
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Service
public class BmsCostRuleIServiceImpl extends ServiceImpl<BmsCostRuleIMapper, BmsCostRuleI> implements IBmsCostRuleIService {

	@Autowired
	private BmsCostRuleIMapper bmsCostRuleIMapper;

	@Override
	public List<BmsCostRuleI> selectByMainId(String mainId) {
		return bmsCostRuleIMapper.selectByMainId(mainId);
	}
}
