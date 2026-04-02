package com.base.modules.lwwms.document.entity;

import lombok.Data;

@Data
public class GoodsStockList {

    private String materialName;
    private String batchNo;
    private String planNum;
    private String supplierCode;
    private String supplierName;
    private String unit;
    private String materialCode;
    private String remark;
    private String qrcode;

}
