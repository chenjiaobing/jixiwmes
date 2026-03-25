package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.OmsOrderdownloadConfigDetail;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: oms_orderdownload_config_detail
 * @Author: base-boot
 * @Date:   2022-06-30
 * @Version: V1.0
 */
public interface IOmsOrderdownloadConfigDetailService extends IService<OmsOrderdownloadConfigDetail> {

	public List<OmsOrderdownloadConfigDetail> selectByMainId(String mainId);
}
