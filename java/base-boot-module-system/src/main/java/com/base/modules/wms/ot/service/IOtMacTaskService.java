package com.base.modules.wms.ot.service;

import com.base.modules.wms.busi.entity.BusiUnnormal;
import com.base.modules.wms.ot.entity.OtMacTask;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 设备任务
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface IOtMacTaskService extends IService<OtMacTask> {

    void generateMacTask(BusiUnnormal busiUnnormal);

    void fulfillOtMacTask(String tableId);
}
