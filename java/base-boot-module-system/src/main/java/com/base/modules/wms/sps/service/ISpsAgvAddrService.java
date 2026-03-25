package com.base.modules.wms.sps.service;

import com.base.modules.wms.sps.entity.SpsAgvAddr;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: AGV小车位置站点路线表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
public interface ISpsAgvAddrService extends IService<SpsAgvAddr> {

    SpsAgvAddr getByStationName(String devicePosition);

    SpsAgvAddr getBelongLineByStationArea(String binNo);

    SpsAgvAddr getByStationArea(String binNo);
}
