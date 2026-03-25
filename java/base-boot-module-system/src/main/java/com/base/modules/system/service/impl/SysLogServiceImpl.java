package com.base.modules.system.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.annotation.DbType;
import com.base.common.util.CommonUtils;
import com.base.modules.system.entity.SysLog;
import com.base.modules.system.mapper.SysLogMapper;
import com.base.modules.system.service.ISysLogService;
import com.base.modules.wms.util.PushSapRestUtil;
import com.base.modules.wms.util.WmsCheckUtil;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * <p>
 * 系统日志表 服务实现类
 * </p>
 *
 * @Author zhangweijian
 * @since 2018-12-26
 */
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements ISysLogService {

	@Resource
	private SysLogMapper sysLogMapper;
	@Autowired
	private ISysBaseAPI sysBaseAPI;
	@Autowired
	private WmsCheckUtil wmsCheckUtil;
	
	/**
	 * @功能：清空所有日志记录
	 */
	@Override
	public void removeAll() {
		sysLogMapper.removeAll();
	}

	@Override
	public Long findTotalVisitCount() {
		return sysLogMapper.findTotalVisitCount();
	}

	//update-begin--Author:zhangweijian  Date:20190428 for：传入开始时间，结束时间参数
	@Override
	public Long findTodayVisitCount(Date dayStart, Date dayEnd) {
		return sysLogMapper.findTodayVisitCount(dayStart,dayEnd);
	}

	@Override
	public Long findTodayIp(Date dayStart, Date dayEnd) {
		return sysLogMapper.findTodayIp(dayStart,dayEnd);
	}
	//update-end--Author:zhangweijian  Date:20190428 for：传入开始时间，结束时间参数

	@Override
	public List<Map<String,Object>> findVisitCount(Date dayStart, Date dayEnd) {
		DbType dbType = CommonUtils.getDatabaseTypeEnum();
		return sysLogMapper.findVisitCount(dayStart, dayEnd,dbType.getDb());
	}

	@Override
	public void saveSFZData(JSONArray jsonArray,String type,String status,int size) {
		try {
			SysLog sysLog = new SysLog();
			sysLog.setCostTime(0L);
			sysLog.setIp("");
			sysLog.setRequestParam(jsonArray.toJSONString());
			sysLog.setRequestType(type);
			sysLog.setRequestUrl(PushSapRestUtil.url);
			sysLog.setMethod("post");
			sysLog.setUsername("");
			sysLog.setUserid("admin");
			if (!wmsCheckUtil.getProdLw()) {
				sysLog.setLogContent(String.format("%s同步数据%s,同步数量:%s",type,status,size));
			}else{
				sysLog.setLogContent("错误信息："+status);
			}
			sysLog.setLogType(2);
			sysLog.setOperateType(6);
			sysLogMapper.insert(sysLog);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
