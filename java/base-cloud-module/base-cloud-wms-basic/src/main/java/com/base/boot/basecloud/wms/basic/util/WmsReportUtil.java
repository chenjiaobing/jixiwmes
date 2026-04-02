package com.base.boot.basecloud.wms.basic.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.boot.basecloud.wms.busi.entity.BusiStockHis;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.wms.busi.vo.ShujuReportVo;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.List;

// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.busi.entity.BusiStockHis;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.busi.service.IBusiStockHisService;
// @Deprecated - 缺失的依赖，待实现 Feign Client
// import com.base.boot.basecloud.wms.basic.busi.vo.ShujuReportVo;

/**
 * @Package com.base.modules.basic.util
 * @date 2021/11/10 5:45 下午
 * @description
 */
@Component
public class WmsReportUtil {
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     @Autowired
// @Deprecated - 缺失的依赖，待实现 Feign Client
//     private IBusiStockHisService busiStockHisService;
    public ShujuReportVo getData(ShujuReportVo in) {
        // TODO: 2023/8/28 增加计算逻辑
        String warehouseCode = in.getQuery01();
        String materialCode = in.getQuery04();
        String suplyNo = in.getQuery03();
        String imBatchNo = in.getQuery20();
        String useType = in.getQuery07();
        String startTime = in.getStartTime();
        String endTime = in.getEndTime();
        Calendar calend = Calendar.getInstance();
        calend.setTime(DateUtils.str2Date(endTime,DateUtils.date_sdf.get()));
        LambdaQueryWrapper<BusiStockHis> qwStock = new LambdaQueryWrapper<>();
        qwStock.eq(BusiStockHis::getWarehouseCode, warehouseCode);
        qwStock.eq(BusiStockHis::getMaterialCode, materialCode);
        if(StringUtil.isEmpty(suplyNo)){
            qwStock.and(item -> {
                item.eq(BusiStockHis::getSupplierCode, "").or().isNull(BusiStockHis::getSupplierCode);
            });
         }else{
            qwStock.eq(BusiStockHis::getSupplierCode, suplyNo);
        }
        if(StringUtil.isEmpty(useType)){
            qwStock.and(item -> {
                item.eq(BusiStockHis::getUseType, "").or().isNull(BusiStockHis::getUseType);
            });
         }else{
            qwStock.eq(BusiStockHis::getUseType, useType);
        }
        qwStock.eq(BusiStockHis::getImBatchNo, imBatchNo);
        qwStock.ge(BusiStockHis::getCreateTime, startTime);
        qwStock.le(BusiStockHis::getCreateTime, endTime);
        qwStock.orderByDesc(BusiStockHis::getCreateTime);
        List<BusiStockHis> stocks = busiStockHisService.list(qwStock);
        BusiStockHis busiStockin = null;
        BusiStockHis busiStockout = null;
        if (!CollectionUtils.isEmpty(stocks)) {
            for (BusiStockHis stock : stocks) {
                if (stock.getStockNum().compareTo(BigDecimal.ZERO) > 0) {
                        busiStockin = stock;
                } else {
                    if (busiStockout == null) {
                        busiStockout = stock;
                    }
                }
            }
        }
        if (busiStockin != null) {
            in.setQuery21(DateUtils.date2Str(busiStockin.getCreateTime(), DateUtils.datetimeFormat.get()));
            Calendar cal = Calendar.getInstance();
            cal.setTime(busiStockin.getCreateTime());
            int d = DateUtils.dateDiff('d', calend,cal)+1;
            in.setQuery09(Integer.toString(d));
        }
        if (busiStockout != null) {
            in.setQuery22(DateUtils.date2Str(busiStockout.getCreateTime(), DateUtils.datetimeFormat.get()));
            Calendar cal = Calendar.getInstance();
            cal.setTime(busiStockout.getCreateTime());
            int d = DateUtils.dateDiff('d',  calend,cal)+1;
            in.setQuery10(Integer.toString(d));
        }else{
            in.setQuery10(in.getQuery09());
        }
        in.setStartTime(startTime);
        in.setEndTime(endTime);
        return in;
    }
}
