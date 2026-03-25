package com.base.modules.wms.sps.service;

import com.base.modules.wms.sps.entity.SpsDevice;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @Description: sps设备管理表
 * @Author: base-boot
 * @Date:   2023-02-07
 * @Version: V1.0
 */
public interface ISpsDeviceService extends IService<SpsDevice> {

    SpsDevice getByAgvCode(String agvCode);

    SpsDevice getByBqid(String bqid);

    List<Map<String, String>> getCountByAgvCode(String agvCode,String beLine);

    Integer getCountByAgvCodeAndBinGroup(String agvCode, String binGroup);
}
