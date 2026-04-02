package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiPandianCmpre;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskPandian;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 任务-盘点
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiTaskPandianService extends IService<BusiTaskPandian> {

    void generatePandian(BusiPandianCmpre pandian, String taskPdType,String taskNo);
    void generatePandian(List<BusiPandianCmpre> pandian, String taskPdType, String taskNo, List<BusiStock> stocks);
    void cancelPandian(String taskNo,String taskStatus);

    void fulfillTaskPd(String tableId,String act);
}
