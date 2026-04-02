package com.base.modules.wms.busi.entity.vo;

import lombok.Data;

/**
 * 物料
 */

@Data
public class BBaseGoods {

    /**
     * 序号
     */
    private int serialNumber;

    /**
     * 物料编码
     */
    private String materialCode;

    /**
     * 物料名称
     */
    private String materialName;

}
