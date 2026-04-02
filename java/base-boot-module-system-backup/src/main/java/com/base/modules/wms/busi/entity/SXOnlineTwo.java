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
 * @Description: SX库存表                     沉重报表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("v_online_two")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_online_one对象", description="库存表")
public class SXOnlineTwo implements Serializable {

    /**单号*/
    @Excel(name = "单号", width = 15)
    @ApiModelProperty(value = "单号")
    private String query01;

    /**机种*/
    @Excel(name = "机种", width = 15)
    @ApiModelProperty(value = "机种")
    private String query02;

    /**柜号*/
    @Excel(name = "柜号", width = 15)
    @ApiModelProperty(value = "柜号")
    private String query03;

    /**柜号*/
    @ApiModelProperty(value = "单机种重量")
    private String query12;

    /**柜号*/
    private String query13;

    /**箱号*/
    private String query14;
    private String query15;

    /**车牌号*/
    @Excel(name = "车牌号", width = 15)
    @ApiModelProperty(value = "车牌号")
    private String query04;

    /**CaseNo*/
    @Excel(name = "CaseNo", width = 15)
        @ApiModelProperty(value = "CaseNo")
    private String query05;

    /**数量*/
    @Excel(name = "数量", width = 15)
    @ApiModelProperty(value = "数量")
    private String query06;

    /**系统重量*/
    @Excel(name = "系统重量", width = 15)
    @ApiModelProperty(value = "系统重量")
    private String query07;

    /**系统重量2*/
    @ApiModelProperty(value = "系统重量2")
    @TableField(exist = false)
    private String query072;

    /**实际重量*/
    @Excel(name = "实际重量", width = 15)
    @ApiModelProperty(value = "实际重量")
    private String query08;

    /**差异百分比*/
    @Excel(name = "差异百分比", width = 15)
    @ApiModelProperty(value = "差异百分比")
    private String query09;

    /**颜色*/
    @Excel(name = "颜色", width = 15)
    @ApiModelProperty(value = "颜色")
    private String query10;

    /**箱码*/
    @Excel(name = "箱码", width = 15)
    @ApiModelProperty(value = "箱码")
    private String query11;


}
