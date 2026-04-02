package com.base.modules.wms.config.service;

import com.base.modules.wms.config.entity.ConfWh;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 配置表-组织定义-仓库
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
public interface IConfWhService extends IService<ConfWh> {

    ConfWh getByWhNo(String warehouseCode);
}
