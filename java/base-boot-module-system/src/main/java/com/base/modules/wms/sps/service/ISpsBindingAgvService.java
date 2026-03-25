package com.base.modules.wms.sps.service;

import com.base.modules.wms.sps.entity.SpsBindingAgv;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: AGV小车绑定表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
public interface ISpsBindingAgvService extends IService<SpsBindingAgv> {

    List<SpsBindingAgv> getBindingByOmNo(String linkNo);

    List<SpsBindingAgv> getListByAgvCode(String agvCode);
}
