package com.base.modules.wms.importpage;

import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

@Data
public class BaseGoodsTransportStorImportPage implements Serializable {


	/**备用1*/
//	//	@Excel(name = "备用1", width = 15)
//   //	@ApiModelProperty(value = "备用1")
    private String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
   //	@ApiModelProperty(value = "备用2")
    private String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
   //	@ApiModelProperty(value = "备用3")
    private String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
   //	@ApiModelProperty(value = "备用4")
    private String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private String tenantId;
    /**物料名称*/
    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;
    @Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
    /**物料件号*/
    @ApiModelProperty(value = "物料件号")
    @Excel(name = "物料件号", width = 15)
    private java.lang.String materialCode;
    /**存储类型*/
    @Excel(name = "存储类型", width = 15)
    @ApiModelProperty(value = "存储类型")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private java.lang.String storTypeNo;
    /**盛具标准数量*/
    @Excel(name = "盛具标准数量", width = 15)
    @ApiModelProperty(value = "盛具标准数量")
    private java.lang.String transportNum1;
    /**单位1*/
    @Excel(name = "单位1", width = 15, dictTable = "base_unit", dicText = "UNIT", dicCode = "OUT_NAME")
    @Dict(dictTable = "base_unit", dicText = "unit", dicCode = "OUT_NAME")
    @ApiModelProperty(value = "单位1")
    private java.lang.String transportUnit1;
    /**盛具名称*/
    @Excel(name = "盛具名称", width = 15)
    @ApiModelProperty(value = "盛具名称")
    private java.lang.String transportName1;
    /**装运设备数量2*/
//	@Excel(name = "装运设备数量2", width = 15)
    @ApiModelProperty(value = "装运设备数量2")
    private java.lang.String transportNum2;
    /**单位2*/
//	@Excel(name = "单位2", width = 15, dictTable = "base_unit", dicText = "unit", dicCode = "unit")
    @Dict(dictTable = "base_unit", dicText = "unit", dicCode = "unit")
    @ApiModelProperty(value = "单位2")
    private java.lang.String transportUnit2;
    /**设备名称2*/
//	@Excel(name = "设备名称2", width = 15)
    @ApiModelProperty(value = "设备名称2")
    private java.lang.String transportName2;
    /**装运设备数量3*/
//	@Excel(name = "装运设备数量3", width = 15)
    @ApiModelProperty(value = "装运设备数量3")
    private java.lang.String transportNum3;
    /**单位3*/
//	@Excel(name = "单位3", width = 15, dictTable = "base_unit", dicText = "unit", dicCode = "unit")
    @Dict(dictTable = "base_unit", dicText = "unit", dicCode = "unit")
    @ApiModelProperty(value = "单位3")
    private java.lang.String transportUnit3;
    /**设备名称3*/
//	@Excel(name = "设备名称3", width = 15)
    @ApiModelProperty(value = "设备名称3")
    private java.lang.String transportName3;
    /**固定仓位*/
    @Excel(name = "固定仓位", width = 15)
    @ApiModelProperty(value = "固定仓位")
    private java.lang.String fixedBin;
    /**仓位上限*/
    @Excel(name = "仓位上限", width = 15)
    @ApiModelProperty(value = "仓位上限")
    private java.lang.String maxBin;
    /**仓位下限*/
    @Excel(name = "仓位下限", width = 15)
    @ApiModelProperty(value = "仓位下限")
    private java.lang.String minBin;
    /**控制数量*/
    @Excel(name = "控制数量", width = 15)
    @ApiModelProperty(value = "控制数量")
    private java.lang.String controlNum;
    /**补充数量*/
    @Excel(name = "补充数量", width = 15)
    @ApiModelProperty(value = "补充数量")
    private java.lang.String repNum;
    /**取整数量*/
    @Excel(name = "取整数量", width = 15)
    @ApiModelProperty(value = "取整数量")
    private java.lang.String intNum;
    /**长*/
    @Excel(name = "长", width = 15)
    @ApiModelProperty(value = "长")
    private java.math.BigDecimal longs;
    /**宽*/
    @Excel(name = "宽", width = 15)
    @ApiModelProperty(value = "宽")
    private java.math.BigDecimal widths;
    /**高*/
    @Excel(name = "高", width = 15)
    @ApiModelProperty(value = "高")
    private java.math.BigDecimal heighs;
    /**净重*/
    @Excel(name = "净重", width = 15)
    @ApiModelProperty(value = "净重")
    private java.lang.String nw;
    /**毛重*/
    @Excel(name = "毛重", width = 15)
    @ApiModelProperty(value = "毛重")
    private java.lang.String gw;
    /**最大顶部负荷*/
    @Excel(name = "最大顶部负荷", width = 15)
    @ApiModelProperty(value = "最大顶部负荷")
    private java.lang.String maxLoad;
    /**条码*/
    @Excel(name = "条码", width = 15)
    @ApiModelProperty(value = "条码")
    private java.lang.String barCode;
    /**存储类型*/
    @Excel(name = "存储类型名称", width = 15)
    @ApiModelProperty(value = "存储类型名称")
    private java.lang.String storTypeName;
    /**仓储附件*/
    @Excel(name = "仓储附件", width = 15)
    @ApiModelProperty(value = "仓储附件")
    private java.lang.String goodsFileId;
    /**供应商编码*/
    @Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplyNo;
    /**供应商名称*/
    @Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
    /**供应商物料编码*/
    @Excel(name = "供应商物料编码", width = 15)
    @ApiModelProperty(value = "供应商物料编码")
    private java.lang.String supplyGoodsNo;
}
