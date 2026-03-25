package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.base.modules.wms.busi.entity.BusiScanLog;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 硬件扫描记录表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiScanLogService extends IService<BusiScanLog> {
    List<BusiScanLog> selectList(Wrapper queryWrapper);
}
