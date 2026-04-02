package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiStockSeq;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 库存排序表
 * @Author: base-boot
 * @Date:   2023-03-29
 * @Version: V1.0
 */
public interface IBusiStockSeqService extends IService<BusiStockSeq> {

    BusiStockSeq getByBinNoAndStackNo(String stackNo, String storageCode);
}
