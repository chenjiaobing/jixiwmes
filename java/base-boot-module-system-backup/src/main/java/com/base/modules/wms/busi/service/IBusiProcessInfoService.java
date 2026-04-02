package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.BusiProcessInfo;

import java.util.List;

/**
 * @Description: 加工用料详细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiProcessInfoService extends IService<BusiProcessInfo> {

	List<BusiProcessInfo> selectByMainId(String mainId);
}
