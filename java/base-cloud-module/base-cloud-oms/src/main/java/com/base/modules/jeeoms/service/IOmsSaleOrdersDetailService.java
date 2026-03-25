package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.OmsSaleOrdersDetail;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: oms_sale_orders_detail
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
public interface IOmsSaleOrdersDetailService extends IService<OmsSaleOrdersDetail> {

	public List<OmsSaleOrdersDetail> selectByMainId(String mainId);
}
