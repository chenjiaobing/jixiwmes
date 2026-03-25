package com.base.modules.wms.busi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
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
public interface SXOnlineTwoMapper extends BaseMapper<SXOnlineTwo> {

    List<SXOnlineTwo> selectListAll(@Param("onlineTwo")SXOnlineTwo sxOnlineTwo);

}
