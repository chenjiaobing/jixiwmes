package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.OmsTransOrdersDetail;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: oms_trans_orders_detail
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
public interface IOmsTransOrdersDetailService extends IService<OmsTransOrdersDetail> {

	public List<OmsTransOrdersDetail> selectByMainId(String mainId);
}
