package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.OmsTransOrdersDetail;
import com.base.modules.jeeoms.entity.OmsTransOrders;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: oms_trans_orders
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
public interface IOmsTransOrdersService extends IService<OmsTransOrders> {

	/**
	 * 添加一对多
	 *
	 */
	public void saveMain(OmsTransOrders omsTransOrders,List<OmsTransOrdersDetail> omsTransOrdersDetailList) ;

	/**
	 * 修改一对多
	 *
	 */
	public void updateMain(OmsTransOrders omsTransOrders,List<OmsTransOrdersDetail> omsTransOrdersDetailList);

	/**
	 * 删除一对多
	 */
	public void delMain (String id);

	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);

}
