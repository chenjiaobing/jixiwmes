package com.base.modules.wms.ot.service.impl;

import com.base.modules.wms.ot.entity.OtInspRecord;
import com.base.modules.wms.ot.entity.OtInspRecordSon;
import com.base.modules.wms.ot.mapper.OtInspRecordSonMapper;
import com.base.modules.wms.ot.mapper.OtInspRecordMapper;
import com.base.modules.wms.ot.service.IOtInspRecordService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import java.io.Serializable;
import java.util.List;
import java.util.Collection;

/**
 * @Description: 设备点检记录
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
@Service
public class OtInspRecordServiceImpl extends ServiceImpl<OtInspRecordMapper, OtInspRecord> implements IOtInspRecordService {

	@Autowired
	private OtInspRecordMapper otInspRecordMapper;
	@Autowired
	private OtInspRecordSonMapper otInspRecordSonMapper;

	@Override
	@Transactional
	public void saveMain(OtInspRecord otInspRecord, List<OtInspRecordSon> otInspRecordSonList) {
		otInspRecordMapper.insert(otInspRecord);
		if(otInspRecordSonList!=null && otInspRecordSonList.size()>0) {
			for(OtInspRecordSon entity:otInspRecordSonList) {
				//外键设置
				entity.setMacNo(otInspRecord.getId());
				otInspRecordSonMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void updateMain(OtInspRecord otInspRecord,List<OtInspRecordSon> otInspRecordSonList) {
		otInspRecordMapper.updateById(otInspRecord);

		//1.先删除子表数据
		otInspRecordSonMapper.deleteByMainId(otInspRecord.getId());

		//2.子表数据重新插入
		if(otInspRecordSonList!=null && otInspRecordSonList.size()>0) {
			for(OtInspRecordSon entity:otInspRecordSonList) {
				//外键设置
				entity.setMacNo(otInspRecord.getId());
				otInspRecordSonMapper.insert(entity);
			}
		}
	}

	@Override
	@Transactional
	public void delMain(String id) {
		otInspRecordSonMapper.deleteByMainId(id);
		otInspRecordMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			otInspRecordSonMapper.deleteByMainId(id.toString());
			otInspRecordMapper.deleteById(id);
		}
	}

}
