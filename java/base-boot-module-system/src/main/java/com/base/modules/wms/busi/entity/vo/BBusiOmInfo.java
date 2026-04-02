package com.base.modules.wms.busi.entity.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 发料
 */
@Data
public class BBusiOmInfo {

    /**
     * 序号
     */
    private int serialNumber;

    /**
     * 货主
     */
    private String supplierName;

    /**
     * 物料名称
     */
    private String materialName;

    /**
     * 发料数
     */
    private BigDecimal genNum;

    /**
     * 状态
     */
    private String status;


}
