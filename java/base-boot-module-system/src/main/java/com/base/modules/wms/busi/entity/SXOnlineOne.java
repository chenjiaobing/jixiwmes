package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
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
 * @Description: SX库存表   序列号状态
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("v_online_one")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_online_one对象", description="库存表")
public class SXOnlineOne implements Serializable {

    /**操作人*/
    @Excel(name = "操作人", width = 15)
    @ApiModelProperty(value = "操作人")
    private String query01;

    /**操作时间*/
    @Excel(name = "操作时间", width = 15)
    @ApiModelProperty(value = "操作时间")
    private String query02;

    /**仓库*/
    @Excel(name = "仓库", width = 15)
    @ApiModelProperty(value = "仓库")
    private String query03;
    /**机种*/
    @Excel(name = "机种", width = 15)
    @ApiModelProperty(value = "机种")
    private String query04;

    /**区域*/
    @Excel(name = "区域", width = 15)
    @ApiModelProperty(value = "区域")
    private String query05;

    /**库位*/
    @Excel(name = "库位", width = 15)
    @ApiModelProperty(value = "库位")
    private String query06;

    /**序列号*/
    @Excel(name = "序列号", width = 15)
    @ApiModelProperty(value = "序列号")
    private String query07;

    /**板号*/
    @Excel(name = "板号", width = 15)
    @ApiModelProperty(value = "板号")
    private String query08;

    /**流水板号*/
    @Excel(name = "流水板号", width = 15)
    @ApiModelProperty(value = "流水板号")
    private String query09;

    /**柜号*/
    @Excel(name = "柜号", width = 15)
    @ApiModelProperty(value = "柜号")
    private String query10;

    /**交货单*/
    @Excel(name = "交货单", width = 15)
    @ApiModelProperty(value = "交货单")
    private String query11;

    /**交货日期*/
    @Excel(name = "交货日期", width = 15)
    @ApiModelProperty(value = "交货日期")
    private String query12;

    /**操作时间*/
    @ApiModelProperty(value = "操作时间")
    @TableField(exist = false)
    private String query02Begin;

    /**操作时间*/
    @ApiModelProperty(value = "操作时间")
    @TableField(exist = false)
    private String query02End;

}
