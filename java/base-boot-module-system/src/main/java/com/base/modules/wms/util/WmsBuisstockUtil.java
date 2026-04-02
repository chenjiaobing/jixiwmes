package com.base.modules.wms.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.mapper.BaseGoodsMapper;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiStockTrimLog;
import com.base.modules.wms.busi.mapper.BusiStockMapper;
import com.base.modules.wms.busi.mapper.BusiStockTrimLogMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
public class WmsBuisstockUtil {

    @Resource
    private  BusiStockTrimLogMapper stockTrimLogMapper;
    @Resource
    private BusiStockMapper busiStockMapper;

    @Resource
    private BaseGoodsMapper baseGoodsMapper;
    public void updateStockNum(String tableId) {
        BusiStockTrimLog stockTrimLog = stockTrimLogMapper.selectById(tableId);
        BusiStock stock = new BusiStock();
        BeanUtils.copyProperties(stockTrimLog, stock);
        stock.setId("");
        stock.setCreateBy("");
        stock.setCreateTime(new Date());
        stock.setUpdateBy("");
        stock.setUpdateTime(new Date());
        BigDecimal trimStockNum = stockTrimLog.getTrimStockNum();
        stock.setStockNum(trimStockNum);
        if (CommonConstant.STOCK_STATUS_LP.equals(stock.getStorageType()) || CommonConstant.STOCK_STATUS_ZY.equals(stock.getStorageType())) {
            stock.setUseableNum(trimStockNum);
        }
//         stock.setUniqueNo(WmsStockUtil.getUniqueNo(stock));
        try {
            LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
            qw.eq(BaseGoods::getMaterialCode, stock.getMaterialCode());
            BaseGoods baseGoods = baseGoodsMapper.selectOne(qw);
            stock.setBarCode(baseGoods.getBarCode());
        } catch (Exception e) {

        }
        this.busiStockMapper.insert(stock);
    }


}
