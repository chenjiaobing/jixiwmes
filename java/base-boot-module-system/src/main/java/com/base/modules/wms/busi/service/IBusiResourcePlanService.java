package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiResourcePlan;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.BusiTaskIm;

import java.util.List;

/**
 * @Description: 资源计划表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiResourcePlanService extends IService<BusiResourcePlan> {

    void generateWorkPlan(BusiTaskIm taskIm);

    void generateStackPlan(BusiTaskIm taskIm);

    void generateBinPlan(BusiTaskIm taskIm);
    void changeResourcePalnStatus(BusiTaskIm taskIm);

    void deleteByImNo(String imNo);
    void deleteByImNo(String imNo,String lineItemNo);

    List<BusiResourcePlan> getFanbaoResPlan(String linkNo, String linkType,String resourceType,String storageArea);
    List<BusiResourcePlan> getFanbaoResPlan1(String linkNo, String linkType,String resourceType,String storageArea);
    List<BusiResourcePlan> getFanbaoResPlan2(String linkNo, String linkType);

    List<BusiResourcePlan> getPlanByLinkNo(String linkNo, String userNO, String resType,String materialCode);
}
