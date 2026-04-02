package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiOm;
import com.base.modules.wms.busi.entity.BusiOmInfo;
import com.base.modules.wms.busi.entity.BusiTaskFanbao;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: SPS任务-分拣
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiTaskFanbaoService extends IService<BusiTaskFanbao> {

    void generateSpsFJTask(String omNo);
    BusiTaskFanbao generateSpsFJTask(BusiOmInfo omInfo, BusiOm om);
    List<BusiTaskFanbao> generateSpsFJTask(List<BusiOmInfo> omInfos, BusiOm om);
}
