package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiScanGoods;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 物料扫描表
 * @Author: base-boot
 * @Date:   2022-11-30
 * @Version: V1.0
 */
public interface IBusiScanGoodsService extends IService<BusiScanGoods> {

    List<BusiScanGoods> getListByScanBatchNo(String scanBatchNo,String countStatus);

    int countByScanBatchNo(String scanBatchNo,String countStatus);

    BusiScanGoods getByMarkNo(String markNo);
}
