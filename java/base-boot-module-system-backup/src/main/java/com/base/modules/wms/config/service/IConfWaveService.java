package com.base.modules.wms.config.service;

import com.base.modules.wms.config.entity.ConfWave;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 波次配置
 * @Author: base-boot
 * @Date:   2022-04-20
 * @Version: V1.0
 */
public interface IConfWaveService extends IService<ConfWave> {

    ConfWave getByBcNo(String bcNo);
}
