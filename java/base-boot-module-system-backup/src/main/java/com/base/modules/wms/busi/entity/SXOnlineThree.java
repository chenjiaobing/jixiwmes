package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: SXv_diff_stock_report
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("v_online_three")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_diff_stock_report对象", description="v_diff_stock_report库存表")
public class SXOnlineThree implements Serializable {

    /**柜号*/
    @Excel(name = "柜号", width = 15)
    @ApiModelProperty(value = "柜号")
    private String query01;

    /**交货单*/
    @Excel(name = "交货单", width = 15)
    @ApiModelProperty(value = "交货单")
    private String query02;

    /**机种*/
    @Excel(name = "机种", width = 15)
    @ApiModelProperty(value = "机种")
    private String query03;

    /**在库数量*/
    @Excel(name = "在库数量", width = 15)
    @ApiModelProperty(value = "在库数量")
    private String query04;

    /**在库库位*/
    @Excel(name = "在库库位", width = 15)
    @ApiModelProperty(value = "在库库位")
    private String query05;

    /**任务计划数量*/
    @Excel(name = "任务计划数量", width = 15)
    @ApiModelProperty(value = "任务计划数量")
    private String query06;

    /**下架数量*/
    @Excel(name = "下架数量", width = 15)
    @ApiModelProperty(value = "下架数量")
    private String query07;

    /**下架时间*/
    @Excel(name = "下架时间", width = 15)
    @ApiModelProperty(value = "下架时间")
    private String query08;

    /**交货时间*/
    @Excel(name = "交货时间", width = 15)
    @ApiModelProperty(value = "交货时间")
    private String query09;

    /**发货库位*/
    @Excel(name = "发货库位", width = 15)
    @ApiModelProperty(value = "发货库位")
    private String query10;

    /**差货数量*/
    @Excel(name = "差货数量", width = 15)
    @ApiModelProperty(value = "差货数量")
    private String query11;

    /**剩余库存数量*/
    @Excel(name = "剩余库存数量", width = 15)
    @ApiModelProperty(value = "剩余库存数量")
    private String query12;

    /**冻结数量*/
    @Excel(name = "冻结数量", width = 15)
    @ApiModelProperty(value = "冻结数量")
    private String query13;


}
