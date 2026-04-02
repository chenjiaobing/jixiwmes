package com.base.modules.wms.aps.service;

import com.base.modules.wms.aps.entity.BusiQtResourcePlan;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 齐套资源计划表
 * @Author: base-boot
 * @Date:   2022-10-25
 * @Version: V1.0
 */
public interface IBusiQtResourcePlanService extends IService<BusiQtResourcePlan> {

    List<BusiQtResourcePlan> selectByMainId(String id);
}
