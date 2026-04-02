package com.base.modules.wms.config.service;

import com.base.modules.wms.config.entity.ConfStorType;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 配置表-组织定义-存储类型
 * @Author: base-boot
 * @Date:   2022-03-09
 * @Version: V1.0
 */
public interface IConfStorTypeService extends IService<ConfStorType> {

    ConfStorType getBySortTypeNo(String sortTypeNo);
}
