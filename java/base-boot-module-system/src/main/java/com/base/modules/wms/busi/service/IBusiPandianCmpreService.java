package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiPandianCmpre;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

/**
 * @Description: 综合盘点
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
public interface IBusiPandianCmpreService extends IService<BusiPandianCmpre> {

    Map<String, String> getStatusTotal();

    void changeStatus(String id,String status);

}
