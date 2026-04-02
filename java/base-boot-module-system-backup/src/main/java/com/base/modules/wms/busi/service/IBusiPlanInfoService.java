package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiPlanInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 计划详细表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiPlanInfoService extends IService<BusiPlanInfo> {

	List<BusiPlanInfo> selectByMainId(String mainId);
}
