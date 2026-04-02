package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


@Data
@TableName("v_xlh_stock")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_xlh_stock", description="库存表")
public class SxBusistockxlh implements Serializable {

    /**仓库*/
    @Excel(name = "仓库", width = 15)
    @ApiModelProperty(value = "仓库")
    private java.lang.String query01;

    /**叉板*/
    @Excel(name = "机种", width = 15)
    @ApiModelProperty(value = "机种")
    private java.lang.String query02;

    /**数量*/
    @Excel(name = "序列号", width = 15)
    @ApiModelProperty(value = "序列号")
    private java.lang.String query03;
    /**数量*/
    @Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
    private java.lang.String query04;

    /**当前位置*/
    @Excel(name = "当前位置", width = 15)
    @ApiModelProperty(value = "当前位置")
    @Dict(dicCode = "sxweizhi")
    private java.lang.String query05;

    /**托盘码*/
    @Excel(name = "托盘码", width = 15)
    @ApiModelProperty(value = "托盘码")
    private java.lang.String query06;

    /**重量*/
    @Excel(name = "重量", width = 15)
    @ApiModelProperty(value = "重量")
    private java.lang.String query07;
    /**重量*/
    @Excel(name = "柜号", width = 15)
    @ApiModelProperty(value = "柜号")
    private java.lang.String query09;

    @Excel(name = "叉板流水", width = 15)
    @ApiModelProperty(value = "叉板流水")
    private java.lang.String query10;
}
