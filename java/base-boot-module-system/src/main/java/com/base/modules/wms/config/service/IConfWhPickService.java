package com.base.modules.wms.config.service;

import com.base.modules.wms.config.entity.ConfWhPick;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 配置表-组织定义-仓库分配
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
public interface IConfWhPickService extends IService<ConfWhPick> {

    ConfWhPick getByFactoryNoAndAddrNo(String factory, String lgort);
}
