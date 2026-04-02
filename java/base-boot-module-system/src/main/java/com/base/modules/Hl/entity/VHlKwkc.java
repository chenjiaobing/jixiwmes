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
 * @Description: 库位库存
 * @Author: base-boot
 * @Date:   2023-07-18
 * @Version: V1.0
 */
@Data
@TableName("v_hzcx")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="v_lw_hzcx对象", description="库位库存")
public class VHlKwkc implements Serializable {
    private static final long serialVersionUID = 1L;
	/**类型*/
	@Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private String storageType;
	/**储位*/
	@Excel(name = "储位", width = 15)
    @ApiModelProperty(value = "储位")
    private String storageCode;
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
    @Excel(name = "库存数量(件)", width = 15)
    @ApiModelProperty(value = "库存数量(件)")
    private BigDecimal jstocknum;
    /**库存数量(万支)*/
    @Excel(name = "库存数量(万支)", width = 15)
    @ApiModelProperty(value = "库存数量(万支)")
    private BigDecimal wstocknum;
	/**可用数量*/
    @ApiModelProperty(value = "可用数量")
    private BigDecimal useableNum;

    /**是否展示空托盘*/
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

    /**生产批次*/
    @Excel(name = "生产批次")
    @ApiModelProperty(value = "生产批次")
    private String produceBatchNo;

    /**生产日期*/
    @Excel(name = "生产日期")
    @ApiModelProperty(value = "生产日期")
    private String imBatchNo;
}
