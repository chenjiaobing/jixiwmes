package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.OmsFbaOrdersDetail;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: oms_fba_orders_detail
 * @Author: base-boot
 * @Date:   2022-06-29
 * @Version: V1.0
 */
public interface IOmsFbaOrdersDetailService extends IService<OmsFbaOrdersDetail> {

	public List<OmsFbaOrdersDetail> selectByMainId(String mainId);
}
