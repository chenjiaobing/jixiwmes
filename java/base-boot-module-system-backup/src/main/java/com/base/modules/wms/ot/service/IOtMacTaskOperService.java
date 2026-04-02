package com.base.modules.wms.ot.service;

import com.base.modules.wms.ot.entity.OtMacTaskOper;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 设备任务处理
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
public interface IOtMacTaskOperService extends IService<OtMacTaskOper> {

    List<OtMacTaskOper> selectByMainId(String id);
}
