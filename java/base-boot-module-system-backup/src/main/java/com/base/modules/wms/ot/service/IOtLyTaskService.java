package com.base.modules.wms.ot.service;

import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiUnnormal;
import com.base.modules.wms.ot.entity.OtLyTask;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 领用任务表
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface IOtLyTaskService extends IService<OtLyTask> {

    OtLyTask getByTaskNo(String omNo);

    void generateLlByUnn(BusiUnnormal busiUnnormal, BusiTaskIm taskIm);
}
