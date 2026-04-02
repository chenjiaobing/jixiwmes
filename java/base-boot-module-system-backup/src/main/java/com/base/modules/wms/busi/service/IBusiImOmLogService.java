package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiImOmLog;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: busi_im_om_log
 * @Author: base-boot
 * @Date:   2022-12-20
 * @Version: V1.0
 */
public interface IBusiImOmLogService extends IService<BusiImOmLog> {

    void updateStock(BusiImOmLog busiImOmLog);

    void jpck(String isFz,String storTypeNo);
}
