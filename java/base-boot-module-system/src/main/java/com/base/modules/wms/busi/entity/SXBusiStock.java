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

/**
 * @Description: SX库存表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("v_sxcb_stock")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_sxcb_stock对象", description="库存表")
public class SXBusiStock implements Serializable {

    /**传票号*/
    @Excel(name = "传票号", width = 15)
    @ApiModelProperty(value = "传票号")
    private String query01;

    /**叉板*/
    @Excel(name = "叉板", width = 15)
    @ApiModelProperty(value = "叉板")
    private String query02;

    /**数量*/
    @Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
    private String query03;
    /**当前位置*/
    @Excel(name = "当前位置", width = 15)
    @ApiModelProperty(value = "当前位置")
    @Dict(dicCode = "sxweizhi")
    private String query04;

    /**入库日期*/
    @Excel(name = "入库日期", width = 15)
    @ApiModelProperty(value = "入库日期")
    private String query05;

    /**物料名称*/
    @Excel(name = "物料编码", width = 15)
    @ApiModelProperty(value = "物料编码")
    private String query06;

    /**物料名称*/
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String query07;

    /**单位*/
    @Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private String query08;

    /**仓库*/
    @Excel(name = "仓库", width = 15)
    @ApiModelProperty(value = "仓库")
    private String query09;

    /**在库唯一叉板*/
    @Excel(name = "在库唯一叉板", width = 15)
    @ApiModelProperty(value = "在库唯一叉板")
    private String query10;

    /**库位属性*/
    @Excel(name = "库位属性", width = 15)
    @ApiModelProperty(value = "库位属性")
    private String query11;

    /**仓位编码*/
    @Excel(name = "仓位编码", width = 15)
    @ApiModelProperty(value = "仓位编码")
    private String query12;

    /**重量*/
    @Excel(name = "重量", width = 15)
    @ApiModelProperty(value = "重量")
    private String query13;

    /**叉板流水*/
    @Excel(name = "叉板流水", width = 15)
    @ApiModelProperty(value = "叉板流水")
    private String query14;

}
