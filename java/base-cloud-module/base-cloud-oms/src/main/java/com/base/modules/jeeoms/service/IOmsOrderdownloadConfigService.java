package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.OmsOrderdownloadConfigDetail;
import com.base.modules.jeeoms.entity.OmsOrderdownloadConfig;
import com.baomidou.mybatisplus.extension.service.IService;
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
	public void saveMain(OmsOrderdownloadConfig omsOrderdownloadConfig,List<OmsOrderdownloadConfigDetail> omsOrderdownloadConfigDetailList) ;

	/**
	 * 修改一对多
	 *
	 */
	public void updateMain(OmsOrderdownloadConfig omsOrderdownloadConfig,List<OmsOrderdownloadConfigDetail> omsOrderdownloadConfigDetailList);

	/**
	 * 删除一对多
	 */
	public void delMain (String id);

	/**
	 * 批量删除一对多
	 */
	public void delBatchMain (Collection<? extends Serializable> idList);

}
