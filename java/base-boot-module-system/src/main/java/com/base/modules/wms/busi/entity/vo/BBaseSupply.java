package com.base.modules.wms.busi.entity.vo;

import lombok.Data;

/**
 * 货主
 */
@Data
public class BBaseSupply {

    /**
     * 序号
     */
    private int serialNumber;

    /**
     * 货主编码
     */
    private String supplyNo;

    /**
     * 货主名称
     */
    private String supplierName;

}
