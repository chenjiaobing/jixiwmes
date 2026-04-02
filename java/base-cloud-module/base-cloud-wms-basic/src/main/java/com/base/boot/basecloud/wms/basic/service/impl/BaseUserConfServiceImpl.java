package com.base.boot.basecloud.wms.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.CommonConstant;
import com.base.boot.basecloud.wms.basic.entity.BaseUserConf;
import com.base.boot.basecloud.wms.basic.mapper.BaseUserConfMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseUserConfService;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Description: 人员配置(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseUserConfServiceImpl extends ServiceImpl<BaseUserConfMapper, BaseUserConf> implements IBaseUserConfService {

	@Autowired
	private BaseUserConfMapper baseUserConfMapper;

	@Override
	public List<BaseUserConf> selectByMainId(String mainId) {
		return baseUserConfMapper.selectByMainId(mainId);
	}

	@Override
	public BaseUserConf dataisolation(String workNo,String confItemType) {
        /*LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String workNo = login.getWorkNo();*/
		LambdaQueryWrapper<BaseUserConf> qwUser = new LambdaQueryWrapper<>();
		qwUser.eq(BaseUserConf::getUserNo,workNo);
//        qwUser.eq(BaseUserConf::getConfItemType, CommonConstant.USER_CONF_TYPE_DATA_AUTH); // dataAuth
		qwUser.eq(BaseUserConf::getConfItemType, confItemType); // dataAuth
		BaseUserConf baseUserConf = this.getOne(qwUser);
		if (baseUserConf != null){
			String supplyNo = baseUserConf.getSupplyNo();
			if (!StringUtils.isBlank(supplyNo)) {
				List<String> supplyNos = Arrays.asList(supplyNo.split(","));
				if (!supplyNos.contains(CommonConstant.USER_DATA_AUTH_ADMIN)) {
					baseUserConf.setSupplyNos(supplyNos);
					return baseUserConf;
				}
			}
		}
		return baseUserConf;
	}

	@Override
	public void getSupplyAuth(QueryWrapper queryWrapper,String column) {

		List<String> supplyAuth = getSupplyAuth();
		if (!supplyAuth.contains(CommonConstant.USER_DATA_AUTH_ADMIN)){
				queryWrapper.in(column,supplyAuth);
		}
	}


	@Override
	public List<String> getSupplyAuth() {

		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
		List<String> supplyNos = new ArrayList<>();
		String supplyNo = login.getSupplierCodes();
		if (!StringUtils.isBlank(supplyNo)){
		supplyNos = Arrays.asList(supplyNo.split(","));
		}
		return supplyNos;
	}

	@Override
	public List<String> getWarehouseCodeAuth() {
		LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
 		List<String> warehouseCodeList = new ArrayList<>();
		String warehouseCodes = login.getWarehouseCodes();
		if (!StringUtils.isBlank(warehouseCodes)) {
			warehouseCodeList = Arrays.asList(warehouseCodes.split(","));
		}
		return warehouseCodeList;
	}
}
