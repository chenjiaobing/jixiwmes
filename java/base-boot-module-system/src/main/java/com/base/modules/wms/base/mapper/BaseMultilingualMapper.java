package com.base.modules.wms.base.mapper;

import java.util.List;

import com.base.modules.wms.base.entity.BaseMultilingual;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: base_multilingual
 * @Author: base-boot
 * @Date:   2022-07-14
 * @Version: V1.0
 */
public interface BaseMultilingualMapper extends BaseMapper<BaseMultilingual> {
    List<BaseMultilingual> listType();
}
