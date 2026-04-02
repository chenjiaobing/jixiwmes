package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.busi.entity.BusiStockHis;
import com.base.modules.wms.busi.entity.BusiTaskImHis;
import com.base.modules.wms.busi.mapper.BusiStockHisMapper;
import com.base.modules.wms.busi.service.IBusiStockHisService;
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
