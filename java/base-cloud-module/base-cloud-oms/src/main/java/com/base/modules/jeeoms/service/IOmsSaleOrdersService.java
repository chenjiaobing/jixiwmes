package com.base.modules.jeeoms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.jeeoms.entity.OmsSaleOrders;
import com.base.modules.jeeoms.entity.OmsSaleOrdersDetail;
import com.base.modules.jeeoms.upsEntity.vo.OmsOrderDealPage;
import com.base.modules.jeeoms.upsEntity.vo.OmsOrderDealPage2;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: oms_sale_orders
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
public interface IOmsSaleOrdersService extends IService<OmsSaleOrders> {

	/**
	 * 添加一对多
	 *
	 */
	public void saveMain(OmsSaleOrders omsSaleOrders,List<OmsSaleOrdersDetail> omsSaleOrdersDetailList) ;

	/**
	 * 修改一对多
	 *
	 */
	public void updateMain(OmsSaleOrders omsSaleOrders,List<OmsSaleOrdersDetail> omsSaleOrdersDetailList);

	/**
	 * 删除一对多
	 */
	public void delMain (String id);

	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);

	/**
	 * 判断对象里的属性是否有值 有值就放入一个新对象里
	 */
	public Map<String,OmsOrderDealPage> orderNotNull(OmsOrderDealPage2 omsOrderDealPage2);

	/**
	 * 生成出库预约
	 * @param omsSaleOrders
	 */
	void createOutReservation(OmsSaleOrders omsSaleOrders,List<OmsSaleOrdersDetail> omsSaleOrdersDetailList);

	/**
	 * 生成入库预约OMS_BUSI_IM
	 * @param omsSaleOrders
	 * @param omsSaleOrdersDetailList
	 */
	void createOmsBusiIm(OmsSaleOrders omsSaleOrders,List<OmsSaleOrdersDetail> omsSaleOrdersDetailList);

	List<String> checkObjFieldIsNull(Object obj, List<String> checkField);
}
