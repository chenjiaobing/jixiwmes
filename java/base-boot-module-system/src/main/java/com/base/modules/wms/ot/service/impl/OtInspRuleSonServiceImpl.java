package com.base.modules.wms.ot.service.impl;

import com.base.modules.wms.ot.entity.OtInspRuleSon;
import com.base.modules.wms.ot.mapper.OtInspRuleSonMapper;
import com.base.modules.wms.ot.service.IOtInspRuleSonService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 点检项目
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
@Service
public class OtInspRuleSonServiceImpl extends ServiceImpl<OtInspRuleSonMapper, OtInspRuleSon> implements IOtInspRuleSonService {

	@Autowired
	private OtInspRuleSonMapper otInspRuleSonMapper;

	@Override
	public List<OtInspRuleSon> selectByMainId(String mainId) {
		return otInspRuleSonMapper.selectByMainId(mainId);
	}
}
