package com.base.modules.wms.pz.service.impl;

import com.base.modules.wms.pz.entity.PzFlowTask;
import com.base.modules.wms.pz.mapper.PzFlowTaskMapper;
import com.base.modules.wms.pz.service.IPzFlowTaskService;
import org.springframework.stereotype.Service;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 流程配置子
 * @Author: base-boot
 * @Date:   2022-03-30
 * @Version: V1.0
 */
@Service
public class PzFlowTaskServiceImpl extends ServiceImpl<PzFlowTaskMapper, PzFlowTask> implements IPzFlowTaskService {

	@Autowired
	private PzFlowTaskMapper pzFlowTaskMapper;

	@Override
	public List<PzFlowTask> selectByMainId(String mainId) {
		return pzFlowTaskMapper.selectByMainId(mainId);
	}
}
