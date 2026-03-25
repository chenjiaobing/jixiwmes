package com.base.modules.wms.di.service;

import com.base.common.util.lwutil.ReqParamsBO;
import com.base.common.util.lwutil.ReqSrmParamBO;
import com.base.modules.wms.di.entity.DiItDs;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 数据日志
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface IDiItDsService extends IService<DiItDs> {

    ReqParamsBO selectBydiDsType(String diDsType);

    ReqSrmParamBO selectSrmBydiDsType(String diDsType);

}
