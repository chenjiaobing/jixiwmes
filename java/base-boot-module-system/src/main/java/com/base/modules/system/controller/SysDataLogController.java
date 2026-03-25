package com.base.modules.system.controller;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.system.query.QueryGenerator;
import com.base.common.util.StringUtil;
import com.base.modules.system.entity.SysDataLog;
import com.base.modules.system.service.ISysDataLogService;
import com.base.modules.system.service.ISysDictService;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.jeecg.common.system.vo.DictModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/sys/dataLog")
@Slf4j
public class SysDataLogController {
	@Autowired
	private ISysDataLogService service;
	@Autowired
	private ISysDictService sysDictService;
	@RequestMapping(value = "/list", method = RequestMethod.GET)
	public Result<IPage<SysDataLog>> queryPageList(SysDataLog dataLog,@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
									  @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,HttpServletRequest req) {
		Result<IPage<SysDataLog>> result = new Result<IPage<SysDataLog>>();
		QueryWrapper<SysDataLog> queryWrapper = QueryGenerator.initQueryWrapper(dataLog, req.getParameterMap());
		Page<SysDataLog> page = new Page<SysDataLog>(pageNo, pageSize);
		IPage<SysDataLog> pageList = service.page(page, queryWrapper);
		log.info("查询当前页："+pageList.getCurrent());
		log.info("查询当前页数量："+pageList.getSize());
		log.info("查询结果数量："+pageList.getRecords().size());
		log.info("数据总数："+pageList.getTotal());
		result.setSuccess(true);
		result.setResult(pageList);
		return result;
	}
	@RequestMapping(value = "/listlogByid", method = RequestMethod.GET)
	public Result<?> listlogByid(@RequestParam(name="id") String id,
												 @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
												   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,HttpServletRequest req) {
		Result<Object> result = new Result<Object>();
		JSONObject object = new JSONObject();
		//根据数据字典获取类型
		LambdaQueryWrapper<SysDataLog> query = new LambdaQueryWrapper<>();
		// 构造查询条件
		query.eq(true, SysDataLog::getDataId, id);
		query.orderByAsc(SysDataLog::getDataVersion);
		List<SysDataLog> list = service.list(query);
		JSONObject objectmain = new JSONObject();
		HashMap<String,String> titleMap = new HashMap<>();
        String tablename = "";
        String mainid = "";
        if(!CollectionUtils.isEmpty(list)){
        	//主表
        	SysDataLog sysDataLog = list.get(0);
        	String className = sysDataLog.getDataTable();
			className = StringUtil.replace(className,"class ","");
			List<DictModel> ls = sysDictService.getDictItems("DL_KEY");
			for (DictModel l : ls) {
				if(l.getValue().equals(className)){
					JSONObject jsonObject = JSON.parseObject(sysDataLog.getDataContent());
					mainid = jsonObject.get(l.getText()).toString();
				}
			}

		   titleMap = getFileByClass(className);
			tablename = titleMap.get("entityname");
			titleMap.remove("entityname");
			titleMap.put("dataVersion","版本号");
			titleMap.put("operateType","操作类型");
			objectmain.put("tablename",tablename);
			objectmain.put("listtype","main");
			objectmain.put("titlemap",titleMap);
			objectmain.put("list",list);
			//主表
			if(StringUtil.isNotEmpty(mainid)){

				//循环取子表
				List<DictModel> lsitem = sysDictService.getDictItems("DL_ITEM");
				int i = 1;
				for (DictModel l : lsitem) {
					if(!l.getText().equals(className)){
						continue;
					}
					String tablenameitem = l.getValue();
					LambdaQueryWrapper<SysDataLog> querysyslogitem = new LambdaQueryWrapper<>();
					// 构造查询条件
					querysyslogitem.eq(true, SysDataLog::getDataTable, tablenameitem);
					query.orderByAsc(SysDataLog::getDataVersion);
					querysyslogitem.like(true, SysDataLog::getDataContent, mainid);
					List<SysDataLog> listsysolgitem = service.list(querysyslogitem);
					JSONObject objectsysolgitem = new JSONObject();
					HashMap<String,String> titleMapsysolgitem = new HashMap<>();
					tablenameitem = StringUtil.replace(tablenameitem,"class ","");
					titleMapsysolgitem = getFileByClass(tablenameitem);
					tablename = titleMapsysolgitem.get("entityname");
					titleMapsysolgitem.remove("entityname");
					titleMapsysolgitem.put("dataVersion","版本号");
					titleMapsysolgitem.put("operateType","操作类型");
					objectsysolgitem.put("tablename",tablename);
					objectsysolgitem.put("listtype","item");
					objectsysolgitem.put("titlemap",titleMapsysolgitem);
					objectsysolgitem.put("list",listsysolgitem);
					object.put("objectitem"+i,objectsysolgitem);
					i++;
				}
			}

		}
		object.put("objectmain",objectmain);
		result.setResult(object);
		return result;
	}


	public HashMap<String,String> getFileByClass(String className){
		HashMap<String,String> titleMap = new HashMap<>();
		String entityname = "";
		try {
			// 通过反射获取注解中的说明
			Class<?> aClass = Class.forName(className);
			ApiModel apiModel = aClass.getAnnotation(ApiModel.class);
			entityname = apiModel.description();
			Field[] fields = aClass.getDeclaredFields();
			for (Field field : fields) {
				boolean bool = field.isAnnotationPresent(ApiModelProperty.class);
				if(bool){
					ApiModelProperty apiModelProperty = field.getAnnotation(ApiModelProperty.class);
					String name = field.getName();
					String fieldName = apiModelProperty.value();
					titleMap.put(name,fieldName);
					System.out.println(name+fieldName);
				}

			}
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
		titleMap.put("entityname",entityname);
		return titleMap;

	}


	/**
	 * 查询对比数据
	 * @param req
	 * @return
	 */
	@RequestMapping(value = "/queryCompareList", method = RequestMethod.GET)
	public Result<List<SysDataLog>> queryCompareList(HttpServletRequest req) {
		Result<List<SysDataLog>> result = new Result<>();
		String dataId1 = req.getParameter("dataId1");
		String dataId2 = req.getParameter("dataId2");
		List<String> idList = new ArrayList<String>();
		idList.add(dataId1);
		idList.add(dataId2);
		try {
			List<SysDataLog> list = service.listByIds(idList);
			result.setResult(list);
			result.setSuccess(true);
		} catch (Exception e) {
			log.error(e.getMessage(),e);
		}
		return result;
	}

	/**
	 * 查询版本信息
	 * @param req
	 * @return
	 */
	@RequestMapping(value = "/queryDataVerList", method = RequestMethod.GET)
	public Result<List<SysDataLog>> queryDataVerList(HttpServletRequest req) {
		Result<List<SysDataLog>> result = new Result<>();
		String dataTable = req.getParameter("dataTable");
		String dataId = req.getParameter("dataId");
		QueryWrapper<SysDataLog> queryWrapper = new QueryWrapper<SysDataLog>();
		queryWrapper.eq("data_table", dataTable);
		queryWrapper.eq("data_id", dataId);
		List<SysDataLog> list = service.list(queryWrapper);
		if(list==null||list.size()<=0) {
			result.error500("C035(01):传入参数[dataTable,dataId]未找到版本信息:%s",dataTable+","+dataId);
		}else {
			result.setResult(list);
			result.setSuccess(true);
		}
		return result;
	}

}
