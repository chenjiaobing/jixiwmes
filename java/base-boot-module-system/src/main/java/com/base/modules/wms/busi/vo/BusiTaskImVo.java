package com.base.modules.wms.busi.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.util.List;

@Data
public class BusiTaskImVo {

    /**父id*/
    @Excel(name = "父id", width = 15)
    @ApiModelProperty(value = "父id")
    private String parentId;
    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private String warehouseCode;
    /**仓库名称*/
    @Excel(name = "仓库名称", width = 15)
    @ApiModelProperty(value = "仓库名称")
    private java.lang.String whName;
    /**班次编码*/
    @Excel(name = "班次编码", width = 15)
    @ApiModelProperty(value = "班次编码")
    private java.lang.String workClass;
    /**班次名称*/
    @Excel(name = "班次名称", width = 15)
    @ApiModelProperty(value = "班次名称")
    private java.lang.String shiftName;
    /**班次时间*/
    @Excel(name = "班次时间", width = 15)
    @ApiModelProperty(value = "班次时间")
    private java.lang.String workClassDate;
    /**班次时间1*/
    @Excel(name = "班次时间1", width = 15)
    @ApiModelProperty(value = "班次时间1")
    private java.lang.String approTime;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    /**物料件号*/
    @Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
    /**托盘码*/
    @Excel(name = "托盘码", width = 15)
    @ApiModelProperty(value = "托盘码")
    private java.lang.String stackNo;
    /**员工编号*/
    @Excel(name = "员工编号", width = 15)
    @ApiModelProperty(value = "员工编号")
    private java.lang.String operUser;
    /**任务类型*/
    @Excel(name = "任务类型", width = 15)
    @ApiModelProperty(value = "任务类型")
    private java.lang.String taskType;
    /**任务类型*/
    @Excel(name = "源仓位", width = 15)
    @ApiModelProperty(value = "源仓位")
    private java.lang.String sourceStorage;
    /**任务类型*/
    @Excel(name = "目标仓位", width = 15)
    @ApiModelProperty(value = "目标仓位")
    private java.lang.String tarStorage;

    /**子树*/
    @Excel(name = "子树", width = 15)
    @ApiModelProperty(value = "子树")
    private List<BusiTaskImVo> sonTrees;
}
