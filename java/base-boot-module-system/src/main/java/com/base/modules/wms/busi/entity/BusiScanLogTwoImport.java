package com.base.modules.wms.busi.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

@Data
public class BusiScanLogTwoImport implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 仓库
     */
    @Excel(name = "仓库", width = 15)
    @ApiModelProperty(value = "仓库")
    private String warehouseCode;
    /**
     * 机种/叉板
     */
    @Excel(name = "机种/叉板", width = 15)
    @ApiModelProperty(value = "机种/叉板")
    private String materialCodeStackNo;
//    /**
//     * 叉板
//     */
//    @Excel(name = "叉板", width = 15)
//    @ApiModelProperty(value = "叉板")
//    private String stackNo;
    /**
     * 冻结原因
     */
    @Excel(name = "冻结原因", width = 15)
    @ApiModelProperty(value = "冻结原因")
    private String freezeType;
}
