package com.base.modules.lwwms.data.service;

import com.alibaba.fastjson.JSONArray;
import com.base.common.api.vo.Result;
import com.base.modules.lwwms.data.entity.LwCusWlData;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 客户物料数据
 * @Author: base-boot
 * @Date:   2023-05-29
 * @Version: V1.0
 */
public interface ILwCusWlDataService extends IService<LwCusWlData> {

    Result<?> saveOrUpdateList(JSONArray jsonArray);

}
