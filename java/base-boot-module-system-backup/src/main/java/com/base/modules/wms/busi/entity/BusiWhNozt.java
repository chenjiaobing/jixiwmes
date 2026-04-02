package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

@Data
@TableName("v_CHZT")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_CHZT对象", description="制品仓库出荷状态信息表")
public class BusiWhNozt {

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
    private String query04;

    /**已装车数量*/
    @Excel(name = "已装车数量", width = 15)
    @ApiModelProperty(value = "已装车数量")
    private String query05;

    /**未装车数量*/
    @Excel(name = "未装车数量", width = 15)
    @ApiModelProperty(value = "未装车数量")
    @Dict(dicCode = "未装车数量")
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

}
