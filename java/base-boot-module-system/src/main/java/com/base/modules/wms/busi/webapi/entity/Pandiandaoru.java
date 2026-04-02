package com.base.modules.wms.busi.webapi.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

@Data
public class Pandiandaoru {
        @Excel(name = "盘点类型", width = 15)
        @ApiModelProperty(value = "盘点类型")
        private   String  pdType;
        @Excel(name = "仓库", width = 15)
        @ApiModelProperty(value = "仓库")
        private   String  warehouseCode;
        @Excel(name = "物料编码", width = 15)
        @ApiModelProperty(value = "物料编码")
        private   String  materialCode;
        @Excel(name = "储位", width = 15)
        @ApiModelProperty(value = "储位")
        private   String  storageCode;
        @Excel(name = "批次", width = 15)
        @ApiModelProperty(value = "批次")
        private   String  imBatchNo;
}
