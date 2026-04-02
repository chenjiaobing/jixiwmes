package com.base.modules.wms.busi.mapper;

import java.util.Map;

import com.base.modules.wms.busi.entity.BusiWork;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 加工主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiWorkMapper extends BaseMapper<BusiWork> {

    Map<String, String> getStatusTotal(String auth);
}
