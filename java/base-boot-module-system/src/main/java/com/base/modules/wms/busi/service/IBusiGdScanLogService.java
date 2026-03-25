package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiGdScanLog;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

/**
 * @Description: mes过点信息扫描表
 * @Author: base-boot
 * @Date:   2022-08-16
 * @Version: V1.0
 */
public interface IBusiGdScanLogService extends IService<BusiGdScanLog> {

    Map<String,String> getSxcl(String dtype,String type);

    Map<String,String> getWxxcl(String type);

    BusiGdScanLog getByRfid(String rfid);
}
