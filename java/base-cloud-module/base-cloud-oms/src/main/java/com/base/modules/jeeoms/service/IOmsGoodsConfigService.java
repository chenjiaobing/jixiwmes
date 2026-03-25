package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.OmsGoodsConfig;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: oms_goods_config
 * @Author: base-boot
 * @Date:   2022-07-27
 * @Version: V1.0
 */
public interface IOmsGoodsConfigService extends IService<OmsGoodsConfig> {

	public List<OmsGoodsConfig> selectByMainId(String mainId);
}
