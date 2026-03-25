package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.OmsAfterSaleDetail;
import com.base.modules.jeeoms.entity.OmsAfterSale;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 售后
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
public interface IOmsAfterSaleService extends IService<OmsAfterSale> {

	/**
	 * 添加一对多
	 * 
	 */
	public void saveMain(OmsAfterSale omsAfterSale,List<OmsAfterSaleDetail> omsAfterSaleDetailList) ;
	
	/**
	 * 修改一对多
	 * 
	 */
	public void updateMain(OmsAfterSale omsAfterSale,List<OmsAfterSaleDetail> omsAfterSaleDetailList);
	
	/**
	 * 删除一对多
	 */
	public void delMain (String id);
	
	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);
	
}
