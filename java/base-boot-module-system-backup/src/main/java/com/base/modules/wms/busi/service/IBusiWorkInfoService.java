package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiWorkInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 加工用料详细
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiWorkInfoService extends IService<BusiWorkInfo> {

	List<BusiWorkInfo> selectByMainId(String mainId);
}
