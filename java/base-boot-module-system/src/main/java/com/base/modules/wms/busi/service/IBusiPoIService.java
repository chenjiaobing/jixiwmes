package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiPoI;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 采购订单详情
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
public interface IBusiPoIService extends IService<BusiPoI> {

	List<BusiPoI> selectByMainId(String mainId);
}
