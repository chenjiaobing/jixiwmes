package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.OmsOrderdownloadConfigDetail;


import java.util.List;

/**
 * @Description: oms_orderdownload_config_detail
 * @Author: base-boot
 * @Date:   2022-06-30
 * @Version: V1.0
 */
public interface IOmsOrderdownloadConfigDetailService extends IService<OmsOrderdownloadConfigDetail> {

	List<OmsOrderdownloadConfigDetail> selectByMainId(String mainId);
}
