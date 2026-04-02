package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseGoodsChangeUnit;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 物料转换单位(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseGoodsChangeUnitService extends IService<BaseGoodsChangeUnit> {

	List<BaseGoodsChangeUnit> selectByMainId(String mainId);
}
