package com.base.modules.jeeoms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.common.api.vo.Result;
import com.base.modules.jeeoms.entity.OmsGoods;
import com.base.modules.jeeoms.entity.OmsGoodsConfig;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: oms_goods
 * @Author: base-boot
 * @Date:   2022-07-27
 * @Version: V1.0
 */
public interface IOmsGoodsService extends IService<OmsGoods> {

	/**
	 * 添加一对多
	 *
	 */
	public void saveMain(OmsGoods omsGoods,List<OmsGoodsConfig> omsGoodsConfigList) ;

	/**
	 * 修改一对多
	 *
	 */
	public void updateMain(OmsGoods omsGoods,List<OmsGoodsConfig> omsGoodsConfigList);

	/**
	 * 删除一对多
	 */
	public void delMain (String id);

	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);


	/**
	 * 同步物料
	 * @param omsGoods
	 * @return
	 */
	Result<?> SyncItems(OmsGoods omsGoods);


}
