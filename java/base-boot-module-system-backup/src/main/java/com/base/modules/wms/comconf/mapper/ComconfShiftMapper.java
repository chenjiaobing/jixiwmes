package com.base.modules.wms.comconf.mapper;

import org.apache.ibatis.annotations.Param;
import com.base.modules.wms.comconf.entity.ComconfShift;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 班次
 * @Author: base-boot
 * @Date:   2022-04-09
 * @Version: V1.0
 */
public interface ComconfShiftMapper extends BaseMapper<ComconfShift> {

    ComconfShift getOneByTime(@Param("expectTime") String expectTime);
}
