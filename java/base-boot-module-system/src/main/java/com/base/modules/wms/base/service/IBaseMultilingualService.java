package com.base.modules.wms.base.service;

import com.base.modules.wms.base.entity.BaseMultilingual;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: base_multilingual
 * @Author: base-boot
 * @Date:   2022-07-14
 * @Version: V1.0
 */
public interface IBaseMultilingualService extends IService<BaseMultilingual> {
    List<BaseMultilingual> listType();
}
