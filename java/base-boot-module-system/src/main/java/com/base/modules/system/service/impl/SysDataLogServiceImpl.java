package com.base.modules.system.service.impl;

import com.base.modules.system.service.ISysDataLogService;
import com.base.modules.system.entity.SysDataLog;
import com.base.modules.system.mapper.SysDataLogMapper;
import net.sf.json.JSONObject;
import org.jeewx.api.core.common.JSONHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

@Service
public class SysDataLogServiceImpl extends ServiceImpl<SysDataLogMapper,SysDataLog> implements ISysDataLogService {
	@Autowired
	private SysDataLogMapper logMapper;

	/**
	 * 添加数据日志
	 */
	@Override
	public void addDataLog(String tableName, String dataId, String dataContent) {
		String versionNumber = "0";
		String dataVersion = logMapper.queryMaxDataVer(tableName, dataId);
		if(dataVersion != null ) {
			versionNumber = String.valueOf(Integer.parseInt(dataVersion)+1);
		}
		SysDataLog log = new SysDataLog();
		log.setDataTable(tableName);
		log.setDataId(dataId);
		log.setDataContent(dataContent);
		log.setDataVersion(versionNumber);
		this.save(log);
	}


	@Override
	@Async
	public  void addDataLog(Object T) {
		try{
			String versionNumber = "0";
			String jsonString = JSONHelper.bean2json(T);
			String tableName = T.getClass().toString();
			JSONObject jsonObject = JSONHelper.toJSONObject(jsonString);
			String dataId = jsonObject.get("id").toString();
			String dataContent = jsonString;
			String dataVersion = logMapper.queryMaxDataVer(tableName, dataId);
			if(dataVersion != null ) {
				versionNumber = String.valueOf(Integer.parseInt(dataVersion)+1);
			}
			SysDataLog log = new SysDataLog();
			log.setDataTable(tableName);
			log.setDataId(dataId);
			log.setDataContent(dataContent);
			log.setDataVersion(versionNumber);
			this.save(log);
		}catch (Exception e){
			e.printStackTrace();
		}

	}

}
