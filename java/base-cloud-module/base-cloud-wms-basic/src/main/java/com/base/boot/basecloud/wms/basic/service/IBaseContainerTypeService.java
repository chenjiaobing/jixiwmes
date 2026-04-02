package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseContainerType;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 盛具子类管理(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseContainerTypeService extends IService<BaseContainerType> {

	List<BaseContainerType> selectByMainId(String mainId);

    BaseContainerType getByStackNo(String stackNo);
}
