package com.base.boot.basecloud.wms.outbound.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 出库详细表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@ApiModel(value="busi_om_info对象", description="出库详细表")
@Data
//@TableName("busi_om_info")
public class BusiOmImportInfoRb implements Serializable {
    private static final long serialVersionUID = 1L;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String materialCode;
    /**物料名称*/
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;
	/**计划数量*/
	@Excel(name = "计划数量", width = 15)
    @ApiModelProperty(value = "计划数量")
    private BigDecimal planNum;
    /**完成数量*/
    @Excel(name = "已生成数量", width = 15)
    @ApiModelProperty(value = "已生成数量")
    private BigDecimal genNum;
    @Excel(name = "已下架数量", width = 15)
    @ApiModelProperty(value = "已下架数量")
    private BigDecimal completeNum;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;
    /**物料类型*/
    @Excel(name = "物料类型", width = 15)
    @ApiModelProperty(value = "物料类型")
    private String imMaterialType;
    /**单位*/
//    @Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private java.lang.String unit;
}
