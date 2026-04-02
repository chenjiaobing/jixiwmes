package com.base.modules.wms.busi.entity.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 库存物料
 */
@Data
public class BStockGoods {

    /**
     * 序号
     */
    private int serialNumber;

    /**
     * 物料件号
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 库存
     */
    private BigDecimal stockNum;

    /**
     * 货主
     */
    private String supplierName;

}
