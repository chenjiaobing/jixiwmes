package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: SX库存表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("V_PMZ_CHZTS")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="V_PMZ_CHZTS对象", description="产业出荷状态报表")
public class SXPMZCHZTS implements Serializable {

    /**柜号*/
    @Excel(name = "柜号", width = 15)
    @ApiModelProperty(value = "柜号")
    private String query01;

    /**库位属性*/
    @Excel(name = "库位属性", width = 15)
    @ApiModelProperty(value = "库位属性")
    private String query02;

    /**已下架数量*/
    @Excel(name = "已下架数量", width = 15)
    @ApiModelProperty(value = "已下架数量")
    private String query03;
    /**未下架数量*/
    @Excel(name = "未下架数量", width = 15)
    @ApiModelProperty(value = "未下架数量")
    @Dict(dicCode = "sxweizhi")
    private String query04;

    /**已装车数量*/
    @Excel(name = "已装车数量", width = 15)
    @ApiModelProperty(value = "已装车数量")
    private String query05;

    /**未装车数量*/
    @Excel(name = "未装车数量", width = 15)
    @ApiModelProperty(value = "未装车数量")
    private String query06;

    /**车牌号*/
    @Excel(name = "车牌号", width = 15)
    @ApiModelProperty(value = "车牌号")
    private String query07;

    /**装车日期*/
    @Excel(name = "装车日期", width = 15)
    @ApiModelProperty(value = "装车日期")
    private String query08;

    /**装车时间*/
    @Excel(name = "装车时间", width = 15)
    @ApiModelProperty(value = "装车时间")
    private String query09;

    /**已装板*/
    @Excel(name = "已装板", width = 15)
    @ApiModelProperty(value = "已装板")
    private String query10;

    /**未装板*/
    @Excel(name = "未装板", width = 15)
    @ApiModelProperty(value = "未装板")
    private String query11;

    /**已装箱*/
    @Excel(name = "已装箱", width = 15)
    @ApiModelProperty(value = "已装箱")
    private String query12;

    /**未装箱*/
    @Excel(name = "未装箱", width = 15)
    @ApiModelProperty(value = "未装箱")
    private String query13;

    /**仓库*/
    @Excel(name = "仓库", width = 15)
    @ApiModelProperty(value = "仓库")
    private String query18;

    /**总台数*/
    @Excel(name = "总台数", width = 15)
    @ApiModelProperty(value = "总台数")
    private String query14;

    /**已捆包*/
    @Excel(name = "已捆包", width = 15)
    @ApiModelProperty(value = "已捆包")
    private String query15;

    /**未捆包*/
    @Excel(name = "未捆包", width = 15)
    @ApiModelProperty(value = "未捆包")
    private String query16;
}
