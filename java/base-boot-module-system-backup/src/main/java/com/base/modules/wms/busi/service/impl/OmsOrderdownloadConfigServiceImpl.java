package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.busi.entity.OmsOrderdownloadConfig;
import com.base.modules.wms.busi.entity.OmsOrderdownloadConfigDetail;
import com.base.modules.wms.busi.mapper.OmsOrderdownloadConfigDetailMapper;
import com.base.modules.wms.busi.mapper.OmsOrderdownloadConfigMapper;
import com.base.modules.wms.busi.service.IOmsOrderdownloadConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: oms_orderdownload_config
 * @Author: base-boot
 * @Date:   2022-06-30
 * @Version: V1.0
 */
@Service
public class OmsOrderdownloadConfigServiceImpl extends ServiceImpl<OmsOrderdownloadConfigMapper, OmsOrderdownloadConfig> implements IOmsOrderdownloadConfigService {

	@Autowired
	private OmsOrderdownloadConfigMapper omsOrderdownloadConfigMapper;
	@Autowired
	private OmsOrderdownloadConfigDetailMapper omsOrderdownloadConfigDetailMapper;

	@Override
	@Transactional
	public void saveMain(OmsOrderdownloadConfig omsOrderdownloadConfig, List<OmsOrderdownloadConfigDetail> omsOrderdownloadConfigDetailList) {
		omsOrderdownloadConfigMapper.insert(omsOrderdownloadConfig);
		if(omsOrderdownloadConfigDetailList!=null && omsOrderdownloadConfigDetailList.size()>0) {
			for(OmsOrderdownloadConfigDetail entity:omsOrderdownloadConfigDetailList) {
				//外键设置
				entity.setOmsConfigId(omsOrderdownloadConfig.getId());
				omsOrderdownloadConfigDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(OmsOrderdownloadConfig omsOrderdownloadConfig,List<OmsOrderdownloadConfigDetail> omsOrderdownloadConfigDetailList) {
		omsOrderdownloadConfigMapper.updateById(omsOrderdownloadConfig);

		//1.先删除子表数据
		omsOrderdownloadConfigDetailMapper.deleteByMainId(omsOrderdownloadConfig.getId());

		//2.子表数据重新插入
		if(omsOrderdownloadConfigDetailList!=null && omsOrderdownloadConfigDetailList.size()>0) {
			for(OmsOrderdownloadConfigDetail entity:omsOrderdownloadConfigDetailList) {
				//外键设置
				entity.setOmsConfigId(omsOrderdownloadConfig.getId());
				omsOrderdownloadConfigDetailMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		omsOrderdownloadConfigDetailMapper.deleteByMainId(id);
		omsOrderdownloadConfigMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			omsOrderdownloadConfigDetailMapper.deleteByMainId(id.toString());
			omsOrderdownloadConfigMapper.deleteById(id);
		}
	}

}
