package com.base.boot.basecloud.wms.basic.service;

import com.alibaba.fastjson.JSONArray;
import com.base.common.api.vo.Result;
import com.base.boot.basecloud.wms.basic.entity.BaseSupply;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.Serializable;
import java.util.Collection;

/**
 * @Description: 供应商主表
 * @Author: base-boot
 * @Date:   2022-05-14
 * @Version: V1.0
 */
public interface IBaseSupplyService extends IService<BaseSupply> {

	/**
	 * 删除一对多
	 */
    void delMain(String id);
	void saveSupandCreateUser(BaseSupply baseSupply);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);


	BaseSupply getBySuplyCode(String supplierCode);

	Result<?> saveOrUpdateList(JSONArray jsonArray);
}
