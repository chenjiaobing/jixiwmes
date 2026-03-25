package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.OmsOrderDealDetail;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 拆单合单主表
 * @Author: base-boot
 * @Date:   2022-07-11
 * @Version: V1.0
 */
public interface IOmsOrderDealDetailService extends IService<OmsOrderDealDetail> {

	public List<OmsOrderDealDetail> selectByMainId(String mainId);
}
