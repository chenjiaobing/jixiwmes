package com.base.modules.wms.comconf.service;

import com.base.modules.wms.comconf.entity.ComconfShift;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 班次
 * @Author: base-boot
 * @Date:   2022-04-09
 * @Version: V1.0
 */
public interface IComconfShiftService extends IService<ComconfShift> {

    ComconfShift getOneByTime(String expectTime);

    ComconfShift getByShiftCode(String bc);
}
