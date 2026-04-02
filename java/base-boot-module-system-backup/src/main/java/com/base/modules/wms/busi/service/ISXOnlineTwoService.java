package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.SXOnlineOne;
import com.base.modules.wms.busi.entity.SXOnlineTwo;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

/**
 * @Description: 库存表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface ISXOnlineTwoService extends IService<SXOnlineTwo> {

    List<SXOnlineTwo> selectListAll(SXOnlineTwo sxOnlineTwo);

}
