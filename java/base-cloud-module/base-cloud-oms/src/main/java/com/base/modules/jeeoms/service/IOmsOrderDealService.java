package com.base.modules.jeeoms.service;

import com.base.common.api.vo.Result;
import com.base.modules.jeeoms.entity.OmsExpressplatformAccount;
import com.base.modules.jeeoms.entity.OmsOrderDealDetail;
import com.base.modules.jeeoms.entity.OmsOrderDeal;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 拆单合单
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
public interface IOmsOrderDealService extends IService<OmsOrderDeal> {

	/**
	 * 添加一对多
	 *
	 */
	public void saveMain(OmsOrderDeal omsOrderDeal,List<OmsOrderDealDetail> omsOrderDealDetailList) ;

	/**
	 * 修改一对多
	 *
	 */
	public void updateMain(OmsOrderDeal omsOrderDeal,List<OmsOrderDealDetail> omsOrderDealDetailList);

	/**
	 * 删除一对多
	 */
	public void delMain (String id);

	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);



	/**
	 * 推送出库信息到WMS
	 */
	public Result<?> PushWMS (String id, OmsExpressplatformAccount one);

}
