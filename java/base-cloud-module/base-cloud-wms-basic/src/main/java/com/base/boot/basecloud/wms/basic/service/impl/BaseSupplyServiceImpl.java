package com.base.boot.basecloud.wms.basic.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.util.lwutil.ResMI004;
import com.base.boot.basecloud.wms.basic.entity.*;
import com.base.boot.basecloud.wms.basic.mapper.BaseSupplyFileMapper;
import com.base.boot.basecloud.wms.basic.mapper.BaseSupplyMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseSupplyService;
import com.base.boot.basecloud.wms.basic.service.IBaseUserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Collection;

import static com.base.common.constant.CommonConstant.USER_CONF_TYPE_DATA_AUTH;

/**
 * @Description: 供应商主表
 * @Author: base-boot
 * @Date:   2022-05-14
 * @Version: V1.0
 */
@Service
public class BaseSupplyServiceImpl extends ServiceImpl<BaseSupplyMapper, BaseSupply> implements IBaseSupplyService {

	@Autowired
	private BaseSupplyMapper baseSupplyMapper;
	@Autowired
	private BaseSupplyFileMapper baseSupplyFileMapper;
	@Autowired
	private IBaseUserService baseUserService;
	@Override
	@Transactional
	public void saveSupandCreateUser (BaseSupply baseSupply){
       this.save(baseSupply);
		BaseUser baseUser = new BaseUser();
		baseUser.setUserNo(baseSupply.getSupplyNo());
		baseUser.setUserName(baseSupply.getSupplyZhName());
		baseUser.setPhoneNum(baseSupply.getPhoneNum1());
		baseUser.setPassword(baseSupply.getAttr1());
		List<BaseUserConf> baseUserConfList = new ArrayList<>();
		BaseUserConf baseUserConf = new BaseUserConf();
		baseUserConf.setConfItemType(USER_CONF_TYPE_DATA_AUTH);
		baseUserConf.setConfItem("10");
		baseUserConf.setSupplyNo(baseSupply.getSupplyNo());
		baseUserConfList.add(baseUserConf);
		baseUserService.saveMain(baseUser, baseUserConfList);

	}


	@Override
	@Transactional
	public void delMain(String id) {
		baseSupplyFileMapper.deleteByMainId(id);
		baseSupplyMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			baseSupplyFileMapper.deleteByMainId(id.toString());
			baseSupplyMapper.deleteById(id);
		}
	}

	@Override
	public BaseSupply getBySuplyCode(String supplierCode) {
		LambdaQueryWrapper<BaseSupply> qwSup = new LambdaQueryWrapper<>();
		qwSup.eq(BaseSupply::getSupplyNo,supplierCode);

		return this.getOne(qwSup,false);
	}

	@Override
	public Result<?> saveOrUpdateList(JSONArray resp) {
		List<BaseSupply> saveList = new ArrayList<>();
		for (Object o : resp ) {
			JSONObject res = (JSONObject) o;
			ResMI004 resMI004 = res.toJavaObject(ResMI004.class);
			String partner = resMI004.getPartner();
			String nameOrg1 = resMI004.getNameOrg1();
			String region = resMI004.getRegion();
			String telNumber = resMI004.getTelNumber();
			BaseSupply baseSupply = new BaseSupply();
			BeanUtils.copyProperties(resMI004,baseSupply);
			baseSupply.setSupplyNo(partner);
			baseSupply.setSupplyZhName(nameOrg1);
			baseSupply.setAddr(region);
			baseSupply.setPhoneNum1(telNumber);
			QueryWrapper<BaseSupply> queryWrapper= new QueryWrapper<>();
			queryWrapper.eq("supply_no",partner);
			List<BaseSupply> list = this.list(queryWrapper);
			if (!CollectionUtils.isEmpty(list)){
				String id= list.get(0).getId();
				baseSupply.setId(id);
			}
			saveList.add(baseSupply);
		}
		this.saveOrUpdateBatch(saveList);
		return Result.OK("添加成功！");
	}

}
