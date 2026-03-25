package com.base.modules.Hl.entity;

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
 * @Description: v_xpgkqkc
 * @Author: base-boot
 * @Date:   2023-07-18
 * @Version: V1.0
 */
@Data
@TableName("v_xpgkqkc")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_xpgkqkc对象", description="v_xpgkqkc")
public class VXpgkqkc implements Serializable {
    private static final long serialVersionUID = 1L;
	/**卷烟编码*/
	@Excel(name = "卷烟编码", width = 15)
    @ApiModelProperty(value = "卷烟编码")
    private String productcode;
	/**卷烟名称*/
	@Excel(name = "卷烟名称", width = 15)
    @ApiModelProperty(value = "卷烟名称")
    private String productname;

    /**库区*/
    @Excel(name = "库区", width = 15)
    @ApiModelProperty(value = "库区")
    private String kuqu;

	/**烟仓库存(条)*/
	@Excel(name = "烟仓库存(条)", width = 15)
    @ApiModelProperty(value = "烟仓库存(条)")
    private BigDecimal ycqty;

    /**小品规库存(条)*/
    @Excel(name = "小品规库存(条)", width = 15)
    @ApiModelProperty(value = "小品规库存(条)")
    private BigDecimal xpgtqty;

    /**小品规库存(件)*/
    @Excel(name = "小品规库存(件)", width = 15)
    @ApiModelProperty(value = "小品规库存(件)")
    private BigDecimal xpgjqty;

    /**小品规库存(万支)*/
    @Excel(name = "小品规库存(万支)", width = 15)
    @ApiModelProperty(value = "小品规库存(万支)")
    private BigDecimal xpgwzqty;

    /**烟仓库存(万支)*/
    @Excel(name = "烟仓库存(万支)", width = 15)
    @ApiModelProperty(value = "烟仓库存(万支)")
    private BigDecimal ycwzqty;

}
