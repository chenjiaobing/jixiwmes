package com.base.modules.wms.busi.mapper;

import java.util.List;
import java.util.Map;

import com.base.modules.wms.busi.entity.BusiUnnormal;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 异常登记表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BusiUnnormalMapper extends BaseMapper<BusiUnnormal> {

    List<Map<String, String>> getByyc();

    Map<String, String> getStatusTotal();
}
