package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseSupBinItem;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: 供应商固定仓位
 * @Author: base-boot
 * @Date:   2022-04-21
 * @Version: V1.0
 */
public interface IBaseSupBinItemService extends IService<BaseSupBinItem> {

	List<BaseSupBinItem> selectByMainId(String mainId);

    List<BaseSupBinItem> selectBinBySuplyCode(String warehouseCode,String supplierCode,String storeType);

    List<BaseSupBinItem> selectBinBySuplyCode2(String warehouseCode,String supplierCode,String storeType);
}
