package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.BusiWorkLogInfo;

import java.util.List;

/**
 * @Description: 加工日志详细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiWorkLogInfoService extends IService<BusiWorkLogInfo> {

	List<BusiWorkLogInfo> selectByMainId(String mainId);
}
