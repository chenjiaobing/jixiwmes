package com.base.boot.basecloud.wms.inventory.mapper;

import java.util.Map;

import com.base.boot.basecloud.wms.inventory.entity.BusiPandianCmpre;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 综合盘点
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
public interface BusiPandianCmpreMapper extends BaseMapper<BusiPandianCmpre> {

    Map<String, String> getStatusTotal();
}
