package com.base.modules.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BusiStockWv {

    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;

    @ApiModelProperty(value = "库位编码")
    private String storageCode;

    @ApiModelProperty(value = "物料件号")
    private String materialCode;

    @ApiModelProperty(value = "库区编码")
    private String areaId;

}
