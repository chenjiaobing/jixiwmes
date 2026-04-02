package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiTaskShengju;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 任务-盛具回空
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiTaskShengjuService extends IService<BusiTaskShengju> {

    void generateShangjuhuikong(BusiTaskIm taskIm);
    void generateShangjuhuikong(BusiStock stock);
}
