package com.base.modules.wms.pz.service.impl;

import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.modules.wms.pz.entity.PzFlow;
import com.base.modules.wms.pz.entity.PzFlowTask;
import com.base.modules.wms.pz.mapper.PzFlowTaskMapper;
import com.base.modules.wms.pz.mapper.PzFlowMapper;
import com.base.modules.wms.pz.service.IPzFlowService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 流程配置主
 * @Author: base-boot
 * @Date:   2022-03-30
 * @Version: V1.0
 */
@Service
public class PzFlowServiceImpl extends ServiceImpl<PzFlowMapper, PzFlow> implements IPzFlowService {

	@Autowired
	private PzFlowMapper pzFlowMapper;
	@Autowired
	private PzFlowTaskMapper pzFlowTaskMapper;

	@Override
	@Transactional
	public void saveMain(PzFlow pzFlow, List<PzFlowTask> pzFlowTaskList) {
		pzFlowMapper.insert(pzFlow);
		if(pzFlowTaskList!=null && pzFlowTaskList.size()>0) {
			for(PzFlowTask entity:pzFlowTaskList) {
				//外键设置
				entity.setFlowNo(pzFlow.getFlowNo());
				pzFlowTaskMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(PzFlow pzFlow,List<PzFlowTask> pzFlowTaskList) {
		pzFlowMapper.updateById(pzFlow);

		//1.先删除子表数据
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			pzFlowTaskMapper.deleteByMainIdOracle(pzFlow.getId());
		}else {
			pzFlowTaskMapper.deleteByMainId(pzFlow.getId());
		}

		//2.子表数据重新插入
		if(pzFlowTaskList!=null && pzFlowTaskList.size()>0) {
			for(PzFlowTask entity:pzFlowTaskList) {
				//外键设置
				entity.setFlowNo(pzFlow.getFlowNo());
				pzFlowTaskMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
			pzFlowTaskMapper.deleteByMainIdOracle(id);
		}else {
			pzFlowTaskMapper.deleteByMainId(id);
		}
		pzFlowMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
				pzFlowTaskMapper.deleteByMainIdOracle(id.toString());
			}else {
				pzFlowTaskMapper.deleteByMainId(id.toString());
			}
			pzFlowMapper.deleteById(id);
		}
	}

}
