package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.OmsAfterSaleDetail;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 售后子表
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
public interface IOmsAfterSaleDetailService extends IService<OmsAfterSaleDetail> {

	public List<OmsAfterSaleDetail> selectByMainId(String mainId);
}
