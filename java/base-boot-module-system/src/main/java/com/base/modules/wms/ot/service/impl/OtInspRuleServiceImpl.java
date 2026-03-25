package com.base.modules.wms.ot.service.impl;

import com.base.modules.wms.ot.entity.OtInspRule;
import com.base.modules.wms.ot.entity.OtInspRuleSon;
import com.base.modules.wms.ot.mapper.OtInspRuleSonMapper;
import com.base.modules.wms.ot.mapper.OtInspRuleMapper;
import com.base.modules.wms.ot.service.IOtInspRuleService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 设备点检规则
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
@Service
public class OtInspRuleServiceImpl extends ServiceImpl<OtInspRuleMapper, OtInspRule> implements IOtInspRuleService {

	@Autowired
	private OtInspRuleMapper otInspRuleMapper;
	@Autowired
	private OtInspRuleSonMapper otInspRuleSonMapper;

	@Override
	@Transactional
	public void saveMain(OtInspRule otInspRule, List<OtInspRuleSon> otInspRuleSonList) {
		otInspRuleMapper.insert(otInspRule);
		if(otInspRuleSonList!=null && otInspRuleSonList.size()>0) {
			for(OtInspRuleSon entity:otInspRuleSonList) {
				//外键设置
				entity.setMacNo(otInspRule.getId());
				otInspRuleSonMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(OtInspRule otInspRule,List<OtInspRuleSon> otInspRuleSonList) {
		otInspRuleMapper.updateById(otInspRule);

		//1.先删除子表数据
		otInspRuleSonMapper.deleteByMainId(otInspRule.getId());

		//2.子表数据重新插入
		if(otInspRuleSonList!=null && otInspRuleSonList.size()>0) {
			for(OtInspRuleSon entity:otInspRuleSonList) {
				//外键设置
				entity.setMacNo(otInspRule.getId());
				otInspRuleSonMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		otInspRuleSonMapper.deleteByMainId(id);
		otInspRuleMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			otInspRuleSonMapper.deleteByMainId(id.toString());
			otInspRuleMapper.deleteById(id);
		}
	}

}
