package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseBin;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 仓位定义
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseBinService extends IService<BaseBin> {

    BaseBin getByBinNoOrRfid(String binNo);
    BaseBin getByBinNoOrRfid(String binNo,String WhNo);

    String getOverflowBinNumBySupplyNo(String supplierCode);

    BaseBin getByMacNo(String macNo);

    List<BaseBin> getBinsByStorTypeNo(String storTypeNo,String warehouseCode);

    List<BaseBin> getBlankBinListXYZOrderBy(String warehouseCode, String storeType, List<String> excBinNos, String roadWay, List<String> binArea, String materialCode, String row);

    void updateAttr2ByBinNo(String binNo, String status);
}
