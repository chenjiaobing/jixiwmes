package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiResourseUse;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.BusiTaskIm;

/**
 * @Description: 资源使用表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiResourseUseService extends IService<BusiResourseUse> {
    void generateResource (BusiTaskIm onlineTask);
    void generateResourse(String warehouseCode, String taskNo, String resourseNo);

    void generateResourceBin(BusiTaskIm taskIm);

    /**
     * 释放仓位资源使用
     * @param taskIm
     */
    void releaseResourceBin(BusiTaskIm taskIm);
}
