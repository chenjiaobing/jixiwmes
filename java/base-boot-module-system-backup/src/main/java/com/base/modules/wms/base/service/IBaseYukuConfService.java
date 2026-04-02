package com.base.modules.wms.base.service;

import com.base.modules.wms.base.entity.BaseYukuConf;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 越库配置表
 * @Author: base-boot
 * @Date:   2022-04-24
 * @Version: V1.0
 */
public interface IBaseYukuConfService extends IService<BaseYukuConf> {

    BaseYukuConf getYukuConf(String omNo);
}
