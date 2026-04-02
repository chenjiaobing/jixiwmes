package com.base.boot.basecloud.wms.inventory.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.boot.basecloud.wms.inventory.entity.BusiStockHis;
import com.base.boot.basecloud.wms.inventory.entity.BusiTaskImHis;
import com.base.boot.basecloud.wms.inventory.mapper.BusiStockHisMapper;
import com.base.boot.basecloud.wms.inventory.service.IBusiStockHisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 库存历史表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiStockHisServiceImpl extends ServiceImpl<BusiStockHisMapper, BusiStockHis> implements IBusiStockHisService {

    @Autowired
    private BusiStockHisMapper busiStockHisMapper;

    @Override
    public IPage<BusiTaskImHis> getStockHisNum(Page<BusiTaskImHis> page, String materialCode) {
        return busiStockHisMapper.getStockHisNum(page,materialCode);
    }
}
