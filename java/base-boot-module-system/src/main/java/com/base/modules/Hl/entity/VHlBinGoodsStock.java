package com.base.modules.Hl.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 立库库存
 * @Author: base-boot
 * @Date:   2023-07-18
 * @Version: V1.0
 */
@Data
@TableName("v_bin_goods_stock")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_bin_goods_stock对象", description="立库库存")
public class VHlBinGoodsStock implements Serializable {
    private static final long serialVersionUID = 1L;
    /**库位编码*/
    @Excel(name = "库位编码", width = 15)
    @ApiModelProperty(value = "库位编码")
    private String binNo;
	/**卷烟编码*/
	@Excel(name = "卷烟编码", width = 15)
    @ApiModelProperty(value = "卷烟编码")
    private String materialCode;
	/**卷烟名称*/
	@Excel(name = "卷烟名称", width = 15)
    @ApiModelProperty(value = "卷烟名称")
    private String materialName;
	/**库存数量(条)*/
	@Excel(name = "库存数量(条)", width = 15)
    @ApiModelProperty(value = "库存数量(条)")
    private BigDecimal stockNum;
    /**库存数量(件)*/
    @Excel(name = "库存数量(件)", width = 15)
    @ApiModelProperty(value = "库存数量(件)")
    private BigDecimal jstocknum;
    /**库存数量(万支)*/
    @Excel(name = "库存数量(万支)", width = 15)
    @ApiModelProperty(value = "库存数量(万支)")
    private BigDecimal wstocknum;

    /**库位行*/
    @Excel(name = "库位行")
    @ApiModelProperty(value = "库位行")
    private String axisX;

    /**库位列*/
    @Excel(name = "库位列")
    @ApiModelProperty(value = "库位列")
    private String axisY;

    /**库位层*/
    @Excel(name = "库位层")
    @ApiModelProperty(value = "库位层")
    private String axisZ;

    /**库位深*/
    @Excel(name = "库位深")
    @ApiModelProperty(value = "库位深")
    private String axisZ0;

    /**库位是否可用*/
    @Excel(name = "库位是否可用")
    @ApiModelProperty(value = "库位是否可用")
    private String stopUsing;

    /**是否显示空储位*/
    @ApiModelProperty(value = "是否显示空储位")
    @TableField(exist = false)
    private String isNullBin;

    /**是否显示空储位*/
    @ApiModelProperty(value = "是否显示空托盘")
    @TableField(exist = false)
    private String isNotKtp;
}
