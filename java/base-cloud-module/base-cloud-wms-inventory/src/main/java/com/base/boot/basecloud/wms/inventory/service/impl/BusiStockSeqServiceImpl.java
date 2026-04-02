package com.base.boot.basecloud.wms.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.boot.basecloud.wms.inventory.entity.BusiStockSeq;
import com.base.boot.basecloud.wms.inventory.mapper.BusiStockSeqMapper;
import com.base.boot.basecloud.wms.inventory.service.IBusiStockSeqService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 库存排序表
 * @Author: base-boot
 * @Date:   2023-03-29
 * @Version: V1.0
 */
@Service
public class BusiStockSeqServiceImpl extends ServiceImpl<BusiStockSeqMapper, BusiStockSeq> implements IBusiStockSeqService {

    @Override
    public BusiStockSeq getByBinNoAndStackNo(String stackNo, String storageCode) {
        LambdaQueryWrapper<BusiStockSeq> qwStock = new LambdaQueryWrapper<>();
        qwStock.eq(BusiStockSeq::getStackNo,stackNo);
        qwStock.eq(BusiStockSeq::getBinNo,storageCode);
        return getOne(qwStock,false);
    }
}
