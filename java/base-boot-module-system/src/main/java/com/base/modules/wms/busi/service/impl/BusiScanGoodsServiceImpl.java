package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.busi.entity.BusiScanGoods;
import com.base.modules.wms.busi.mapper.BusiScanGoodsMapper;
import com.base.modules.wms.busi.service.IBusiScanGoodsService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @Description: 物料扫描表
 * @Author: base-boot
 * @Date:   2022-11-30
 * @Version: V1.0
 */
@Service
public class BusiScanGoodsServiceImpl extends ServiceImpl<BusiScanGoodsMapper, BusiScanGoods> implements IBusiScanGoodsService {

    /**
     *
     * @param scanBatchNo
     * @param countStatus
     * @return
     */
    @Override
    public List<BusiScanGoods> getListByScanBatchNo(String scanBatchNo,String countStatus) {
        LambdaQueryWrapper<BusiScanGoods> qwScanGoods = new LambdaQueryWrapper<>();
        qwScanGoods.eq(BusiScanGoods::getScanBatchNo,scanBatchNo);
        if (StringUtils.isNotBlank(countStatus)){
            qwScanGoods.eq(BusiScanGoods::getCountStatus,countStatus);
        }
        return list(qwScanGoods);
    }

    @Override
    public int countByScanBatchNo(String scanBatchNo,String countStatus) {
        LambdaQueryWrapper<BusiScanGoods> qwScanGoods = new LambdaQueryWrapper<>();
        qwScanGoods.eq(BusiScanGoods::getScanBatchNo,scanBatchNo);
        if (StringUtils.isNotBlank(countStatus)){
            qwScanGoods.eq(BusiScanGoods::getCountStatus,countStatus);
        }
        return count(qwScanGoods);
    }

    @Override
    public BusiScanGoods getByMarkNo(String markNo) {
        Page<BusiScanGoods> page = new Page<>(1,1);
        LambdaQueryWrapper<BusiScanGoods> qwScanGoods = new LambdaQueryWrapper<>();
        qwScanGoods.eq(BusiScanGoods::getMarkNo,markNo);
        List<BusiScanGoods> records = page(page,qwScanGoods).getRecords();
        if (!CollectionUtils.isEmpty(records)){
            return records.get(0);
        }
        return null;
    }
}
