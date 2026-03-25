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
 * @Description: 万州所有库区物料详细汇总
 * @Author: base-boot
 * @Date:   2023-07-18
 * @Version: V1.0
 */
@Data
@TableName("v_wzallkqkc")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_wzallkqkc对象", description="万州所有库区物料详细汇总")
public class VHlGoodsGroup implements Serializable {
    private static final long serialVersionUID = 1L;
	/**卷烟编码*/
	@Excel(name = "卷烟编码", width = 15)
    @ApiModelProperty(value = "卷烟编码")
    private String productcode;
	/**卷烟名称*/
	@Excel(name = "卷烟名称", width = 15)
    @ApiModelProperty(value = "卷烟名称")
    private String productname;

    /**库位编码*/
    @Excel(name = "库位编码", width = 15)
    @ApiModelProperty(value = "库位编码")
    private String storageCode;

    /**库区*/
    @Excel(name = "库区", width = 15)
    @ApiModelProperty(value = "库区")
    private String kuqu;

	/**库存数量(条)*/
	@Excel(name = "库存数量(条)", width = 15)
    @ApiModelProperty(value = "库存数量(条)")
    private BigDecimal qty;

    /**库存数量(件)*/
    @Excel(name = "库存数量(件)", width = 15)
    @ApiModelProperty(value = "库存数量(件)")
    private BigDecimal jstocknum;

    /**库存数量(万支)*/
    @Excel(name = "库存数量(万支)", width = 15)
    @ApiModelProperty(value = "库存数量(万支)")
    private BigDecimal wstocknum;

    /**条支比率*/
    @ApiModelProperty(value = "条支比率")
    private BigDecimal tSize;

    /**件支比率*/
    @ApiModelProperty(value = "件支比率")
    private BigDecimal jSize;

    /**万支比率*/
    @ApiModelProperty(value = "万支比率")
    private BigDecimal wSize;
}
