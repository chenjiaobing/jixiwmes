package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.OmsOrderdownloadConfig;
import com.base.modules.wms.busi.entity.OmsOrderdownloadConfigDetail;


import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: oms_orderdownload_config
 * @Author: base-boot
 * @Date:   2022-06-30
 * @Version: V1.0
 */
public interface IOmsOrderdownloadConfigService extends IService<OmsOrderdownloadConfig> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(OmsOrderdownloadConfig omsOrderdownloadConfig, List<OmsOrderdownloadConfigDetail> omsOrderdownloadConfigDetailList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(OmsOrderdownloadConfig omsOrderdownloadConfig, List<OmsOrderdownloadConfigDetail> omsOrderdownloadConfigDetailList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

}
