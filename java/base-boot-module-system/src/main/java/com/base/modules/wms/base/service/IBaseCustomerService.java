package com.base.modules.wms.base.service;

import com.alibaba.fastjson.JSONArray;
import com.base.common.api.vo.Result;
import com.base.modules.wms.base.entity.BaseCustomer;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 客户信息
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseCustomerService extends IService<BaseCustomer> {

    Result<?> saveOrUpdateList(JSONArray jsonArray);

}
