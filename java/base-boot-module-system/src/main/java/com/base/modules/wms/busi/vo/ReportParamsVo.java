package com.base.modules.wms.busi.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value="数据报表前端入参对象", description="数据报表前端入参对象")
public class ReportParamsVo {

    @ApiModelProperty(value = "报表名称")
    private java.lang.String reportName;
    @ApiModelProperty(value = "报表类型")
    private java.lang.String type;
    @ApiModelProperty(value = "时间类型")
    private java.lang.String timeType;
    @ApiModelProperty(value = "开始时间")
    private java.lang.String startTime;
    @ApiModelProperty(value = "结束时间")
    private java.lang.String endTime;
    @ApiModelProperty(value = "任务类型")
    private java.lang.String taskType;
    @ApiModelProperty(value = "存储类型")
    private java.lang.String stoType;
    @ApiModelProperty(value = "供应商")
    private java.lang.String suply;
    @ApiModelProperty(value = "物料")
    private java.lang.String goods;
    @ApiModelProperty(value = "员工姓名")
    private java.lang.String userName;
    @ApiModelProperty(value = "仓库编码")
    private java.lang.String warehouseCode;
    @ApiModelProperty(value = "仓库名称")
    private java.lang.String whName;
    @ApiModelProperty(value = "订单类型")
    private java.lang.String orderType;
    @ApiModelProperty(value = "页数")
    private java.lang.Integer pageNo;
    @ApiModelProperty(value = "每页数量")
    private java.lang.Integer pageSize ;
    @ApiModelProperty(value = "每页数量")
    private java.lang.Integer workClass ;
    @ApiModelProperty(value = "是否导出")
    private java.lang.String isExportXls ;
}
