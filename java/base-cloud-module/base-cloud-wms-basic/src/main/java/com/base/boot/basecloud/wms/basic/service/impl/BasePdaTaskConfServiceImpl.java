package com.base.boot.basecloud.wms.basic.service.impl;

import com.base.boot.basecloud.wms.basic.entity.BasePdaTaskConf;
import com.base.boot.basecloud.wms.basic.entity.BasePdaTaskConfSon;
import com.base.boot.basecloud.wms.basic.mapper.BasePdaTaskConfSonMapper;
import com.base.boot.basecloud.wms.basic.mapper.BasePdaTaskConfMapper;
import com.base.boot.basecloud.wms.basic.service.IBasePdaTaskConfService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 任务配置表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Service
public class BasePdaTaskConfServiceImpl extends ServiceImpl<BasePdaTaskConfMapper, BasePdaTaskConf> implements IBasePdaTaskConfService {

	@Autowired
	private BasePdaTaskConfMapper basePdaTaskConfMapper;
	@Autowired
	private BasePdaTaskConfSonMapper basePdaTaskConfSonMapper;

	@Override
	@Transactional
	public void saveMain(BasePdaTaskConf basePdaTaskConf, List<BasePdaTaskConfSon> basePdaTaskConfSonList) {
		basePdaTaskConfMapper.insert(basePdaTaskConf);
		if(basePdaTaskConfSonList!=null && basePdaTaskConfSonList.size()>0) {
			for(BasePdaTaskConfSon entity:basePdaTaskConfSonList) {
				//外键设置
				entity.setPdataskconfid(basePdaTaskConf.getId());
				basePdaTaskConfSonMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(BasePdaTaskConf basePdaTaskConf,List<BasePdaTaskConfSon> basePdaTaskConfSonList) {
		basePdaTaskConfMapper.updateById(basePdaTaskConf);

		//1.先删除子表数据
		basePdaTaskConfSonMapper.deleteByMainId(basePdaTaskConf.getId());

		//2.子表数据重新插入
		if(basePdaTaskConfSonList!=null && basePdaTaskConfSonList.size()>0) {
			for(BasePdaTaskConfSon entity:basePdaTaskConfSonList) {
				//外键设置
				entity.setPdataskconfid(basePdaTaskConf.getId());
				basePdaTaskConfSonMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		basePdaTaskConfSonMapper.deleteByMainId(id);
		basePdaTaskConfMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			basePdaTaskConfSonMapper.deleteByMainId(id.toString());
			basePdaTaskConfMapper.deleteById(id);
		}
	}

}
