package com.base.modules.wms.busi.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: v_online_four             盘点报表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@TableName("v_online_four")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_online_four对象", description="v_online_four库存表")
public class SXOnlineFour implements Serializable {

    /**仓库*/
    @Excel(name = "仓库", width = 15)
    @ApiModelProperty(value = "仓库")
    private String query01;

    /**唯一叉板*/
    @ApiModelProperty(value = "唯一叉板")
    private String query02;

    /**叉板*/
    @Excel(name = "叉板", width = 15)
    @ApiModelProperty(value = "叉板")
    private String query03;

    /**仓位*/
    @Excel(name = "仓位", width = 15)
    @ApiModelProperty(value = "仓位")
    private String query04;

    /**库存编码*/
    @ApiModelProperty(value = "库存编码")
    private String query05;

    /**库存名称*/
    @ApiModelProperty(value = "库存名称")
    private String query06;

    /**库位类型*/
    @ApiModelProperty(value = "库位类型")
    private String query07;

    /**存储编码*/
    @ApiModelProperty(value = "存储编码")
    private String query08;

    /**存储名称*/
    @ApiModelProperty(value = "存储名称")
    private String query09;

    /**机种*/
    @Excel(name = "机种", width = 15)
    @ApiModelProperty(value = "机种")
    private String query10;

    /**库存*/
    @Excel(name = "库存", width = 15)
    @ApiModelProperty(value = "库存")
    private String query11;

    /**盘点数量*/
    @Excel(name = "盘点数量", width = 15)
    @ApiModelProperty(value = "盘点数量")
    private String query12;

    /**是否已盘*/
    @Excel(name = "是否已盘", width = 15)
    @ApiModelProperty(value = "是否已盘")
    private String query13;


}
