package com.base.modules.Hl.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;

import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 * 倍速链通道表
 * @TableName BSLCHANNEL
 */
@Data
@TableName("bslchannel")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="bslchannel对象", description="倍速链通道表")
public class Bslchannel implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 
     */
    @TableId
    @Excel(name = "货位编码", width = 15)
    private Long bslid;

    /**
     * 
     */
    @Excel(name = "卷烟编码", width = 15)
    private String productcode;

    /**
     * 
     */
    @Excel(name = "卷烟名称", width = 15)
    private String productname;

    /**
     * 
     */
    @Excel(name = "库存数量（件）", width = 15)
    private Long quantity;

    /**
     * 
     */
    @Dict(dicCode = "is_select")
    private String enable;

    /**库存数量(条)*/
    @Excel(name = "库存数量(条)", width = 15)
    @ApiModelProperty(value = "库存数量(条)")
    @TableField(exist = false)
    private BigDecimal stockNum;
    /**库存数量(万支)*/
    @TableField(exist = false)
    @Excel(name = "库存数量(万支)", width = 15)
    @ApiModelProperty(value = "库存数量(万支)")
    private BigDecimal wStockNum;

    /**条支比率*/
    @ApiModelProperty(value = "条支比率")
    @Excel(name = "条支比率", width = 15)
    @TableField(exist = false)
    private BigDecimal tSize;

    /**件支比率*/
    @ApiModelProperty(value = "件支比率")
    @Excel(name = "件支比率", width = 15)
    @TableField(exist = false)
    private BigDecimal jSize;

    /**万支比率*/
    @ApiModelProperty(value = "万支比率")
    @Excel(name = "万支比率", width = 15)
    @TableField(exist = false)
    private BigDecimal wSize;
}