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
 * @Description: 库区库存
 * @Author: base-boot
 * @Date:   2023-07-18
 * @Version: V1.0
 */
@Data
@TableName("v_kqkc")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_lw_hzcx对象", description="库区库存")
public class VHlKqkc implements Serializable {
    private static final long serialVersionUID = 1L;
	/**类型*/
	@Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private String storageType;
	/**库区类型*/
	@Excel(name = "库区类型", width = 15)
    @ApiModelProperty(value = "库区类型")
    private String binType;
	/**物料编码*/
	@Excel(name = "物料编码", width = 15)
    @ApiModelProperty(value = "物料编码")
    private String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;
	/**存储类型编号*/
	@Excel(name = "存储类型编号", width = 15)
    @ApiModelProperty(value = "存储类型编号")
    private String storTypeNo;
    /**存储类型名称*/
    @Excel(name = "存储类型名称", width = 15)
    @ApiModelProperty(value = "存储类型名称")
    private String storTypeName;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private String supplierName;
	/**仓库*/
	@Excel(name = "仓库", width = 15)
    @ApiModelProperty(value = "仓库")
    private String warehouseCode;
    /**库存数量(条)*/
    @Excel(name = "库存数量(条)", width = 15)
    @ApiModelProperty(value = "库存数量(条)")
    private BigDecimal stockNum;
    /**库存数量(件)*/
    @TableField(exist = false)
    @Excel(name = "库存数量(件)", width = 15)
    @ApiModelProperty(value = "库存数量(件)")
    private BigDecimal jStockNum;
    /**库存数量(万支)*/
    @TableField(exist = false)
    @Excel(name = "库存数量(万支)", width = 15)
    @ApiModelProperty(value = "库存数量(万支)")
    private BigDecimal wStockNum;
	/**可用数量*/
    @ApiModelProperty(value = "可用数量")
    private BigDecimal useableNum;

    @TableField(exist = false)
    @ApiModelProperty(value = "是否展示空托盘")
    private Integer isNotGoodsKtp;

    /**条支比率*/
    @ApiModelProperty(value = "条支比率")
    @Excel(name = "条支比率", width = 15)
    private BigDecimal tSize;

    /**件支比率*/
    @ApiModelProperty(value = "件支比率")
    @Excel(name = "件支比率", width = 15)
    private BigDecimal jSize;

    /**万支比率*/
    @ApiModelProperty(value = "万支比率")
    @Excel(name = "万支比率", width = 15)
    private BigDecimal wSize;


}
