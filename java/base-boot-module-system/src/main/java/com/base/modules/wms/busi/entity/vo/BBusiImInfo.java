package com.base.modules.wms.busi.entity.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 入库top5
 */
@Data
public class BBusiImInfo {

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
     * 来料数
     */
    private BigDecimal countNumber;

    /**
     * 状态
     */
    private String status;

}
