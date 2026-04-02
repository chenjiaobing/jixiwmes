package com.base.modules.wms.comconf.service;

import com.base.modules.wms.comconf.entity.ComconfModfunAs;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @Description: 模块功能分配
 * @Author: base-boot
 * @Date:   2022-04-09
 * @Version: V1.0
 */
public interface IComconfModfunAsService extends IService<ComconfModfunAs> {
    List<Map<String, Object>> executeSelect(String sql);
}
