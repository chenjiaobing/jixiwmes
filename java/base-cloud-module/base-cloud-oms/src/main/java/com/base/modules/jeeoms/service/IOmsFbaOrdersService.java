package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.OmsFbaOrdersDetail;
import com.base.modules.jeeoms.entity.OmsFbaOrders;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: oms_fba_orders
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
public interface IOmsFbaOrdersService extends IService<OmsFbaOrders> {

	/**
	 * 添加一对多
	 *
	 */
	public void saveMain(OmsFbaOrders omsFbaOrders,List<OmsFbaOrdersDetail> omsFbaOrdersDetailList) ;

	/**
	 * 修改一对多
	 *
	 */
	public void updateMain(OmsFbaOrders omsFbaOrders,List<OmsFbaOrdersDetail> omsFbaOrdersDetailList);

	/**
	 * 删除一对多
	 */
	public void delMain (String id);

	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);

}
