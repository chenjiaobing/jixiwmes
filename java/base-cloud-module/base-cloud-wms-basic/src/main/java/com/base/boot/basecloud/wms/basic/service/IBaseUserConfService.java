package com.base.boot.basecloud.wms.basic.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.boot.basecloud.wms.basic.entity.BaseUserConf;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 人员配置(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseUserConfService extends IService<BaseUserConf> {

	List<BaseUserConf> selectByMainId(String mainId);

	BaseUserConf dataisolation(String workNo,String confItemType);

    void getSupplyAuth(QueryWrapper queryWrapper,String column);
    List<String> getSupplyAuth();
    List<String> getWarehouseCodeAuth();
}
