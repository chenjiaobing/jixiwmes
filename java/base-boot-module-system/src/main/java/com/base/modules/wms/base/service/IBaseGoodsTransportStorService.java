package com.base.modules.wms.base.service;

import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 物料运输仓位信息(子)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseGoodsTransportStorService extends IService<BaseGoodsTransportStor> {

	List<BaseGoodsTransportStor> selectByMainId(String mainId);
}
