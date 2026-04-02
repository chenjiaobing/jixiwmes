package com.base.boot.basecloud.wms.inbound.mapper;

import java.util.Map;

import com.base.boot.basecloud.wms.inbound.entity.BusiPoH;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 采购订单
 * @Author: base-boot
 * @Date:   2022-04-22
 * @Version: V1.0
 */
public interface BusiPoHMapper extends BaseMapper<BusiPoH> {

    Map<String, String> getStatusTotal();
}
