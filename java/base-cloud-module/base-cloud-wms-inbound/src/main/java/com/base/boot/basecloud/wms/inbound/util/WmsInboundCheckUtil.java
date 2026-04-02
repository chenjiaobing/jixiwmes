package com.base.boot.basecloud.wms.inbound.util;

import com.base.boot.basecloud.wms.busi.entity.BusiIm;
import com.base.boot.basecloud.wms.busi.entity.BusiPoH;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * WMS 入库校验工具类
 * 负责入库单、采购订单的校验
 */
@Component
@Slf4j
public class WmsInboundCheckUtil {
    
    /**
     * 校验入库单数据
     */
    public void validateInbound(BusiIm busiIm) {
        if (busiIm == null) {
            throw new IllegalArgumentException("入库单不能为空");
        }
        
        // TODO: 添加入库单校验逻辑
        // 1. 校验仓库
        // 2. 校验物料
        // 3. 校验供应商
        // 4. 校验数量
        
        log.info("入库单校验完成");
    }
    
    /**
     * 校验采购订单
     */
    public void validatePurchaseOrder(BusiPoH poH) {
        if (poH == null) {
            throw new IllegalArgumentException("采购订单不能为空");
        }
        
        // TODO: 添加采购订单校验逻辑
        
        log.info("采购订单校验完成");
    }
}
