package com.base.modules.wms.base.service;

import com.base.modules.wms.base.entity.BaseGoodsStor;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 物料仓储数据(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseGoodsStorService extends IService<BaseGoodsStor> {

	List<BaseGoodsStor> selectByMainId(String mainId);
}
