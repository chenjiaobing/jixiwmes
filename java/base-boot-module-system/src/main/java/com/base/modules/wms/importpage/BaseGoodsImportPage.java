package com.base.modules.wms.importpage;

import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

@Data
public class BaseGoodsImportPage implements Serializable {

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
    /**所属线路*/
    @Excel(name = "所属线路", width = 15)
    @ApiModelProperty(value = "所属线路")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private String tenantId;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private String materialName;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private String materialCode;
    /**物料属性*/
    @Excel(name = "物料属性", width = 15)
    @ApiModelProperty(value = "物料属性")
    private java.lang.String goodsProperty;
	/**物料件号外部*/
	@Excel(name = "物料自编号", width = 15)
    @ApiModelProperty(value = "物料自编号")
    private String materialCodeOut;
	/**物料层次*/
	@Excel(name = "物料层级", width = 15)
    @ApiModelProperty(value = "物料层级")
    private String goodsFold;
	/**基本单位*/
	@Excel(name = "基本单位", width = 15)
    @ApiModelProperty(value = "基本单位")
    private String basicUnit;
	/**有效期（天）*/
	@Excel(name = "有效期（天）", width = 15)
    @ApiModelProperty(value = "有效期（天）")
    private String actDay;
    @Excel(name = "近效期（天）", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "近效期（天）")
    private Integer nearDay;
    /**呆滞期（天）*/
    @Excel(name = "呆滞期（天）", width = 15)
    @ApiModelProperty(value = "呆滞期（天）")
    private Integer retenDay;
	/**物料分类*/
	@Excel(name = "物料分类", width = 15)
    @ApiModelProperty(value = "物料分类")
    private String goodsType;
	/**物料组*/
	@Excel(name = "物料组", width = 15)
    @ApiModelProperty(value = "物料组")
    private String goodsGroup;
	/**适用车型*/
	@Excel(name = "适用车型", width = 15, dicCode = "car_type")
    @ApiModelProperty(value = "适用车型")
    @Dict(dicCode = "car_type")
    private String goodsGroupOut;
	/**是否启用效期管理*/
	@Excel(name = "是否启用效期管理", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否启用效期管理")
    private Integer isActDay;
	/**是否启用批次*/
	@Excel(name = "是否启用批次", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否启用批次")
    private Integer isBatch;
	/**是否启用原厂批次*/
	@Excel(name = "是否启用原厂批次", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否启用原厂批次")
    private Integer isSourceBatch;
    /**是否启用序列号管理*/
    @Excel(name = "是否启用序列号管理", width = 15, dicCode = "is_select")
    @ApiModelProperty(value = "是否启用序列号管理")
    @Dict(dicCode = "is_select")
    private String isActSeq;
	/**库存上限*/
	@Excel(name = "库存上限", width = 15)
    @ApiModelProperty(value = "库存上限")
    private String maxStock;
	/**库存下限*/
	@Excel(name = "库存下限", width = 15)
    @ApiModelProperty(value = "库存下限")
    private String minStock;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
    /**仓库编号*/
    @Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private String warehouseCode;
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
    private String nw;
    /**毛重*/
    @Excel(name = "毛重", width = 15)
    @ApiModelProperty(value = "毛重")
    private String gw;
    /**最大顶部负荷*/
    @Excel(name = "最大顶部负荷", width = 15)
    @ApiModelProperty(value = "最大顶部负荷")
    private String maxLoad;
    /**条码*/
    @Excel(name = "条码", width = 15)
    @ApiModelProperty(value = "条码")
    private String barCode;
    /**是否需要复核数量*/
    @Excel(name = "是否需要复核数量", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否需要复核数量")
    private Integer isConfirm;
    /**物料分类描述*/
    @Excel(name = "物料分类描述", width = 15)
    @ApiModelProperty(value = "物料分类描述")
    private String goodsTypeDesc;
    /**是否需要稽核*/
    @Excel(name = "是否需要稽核", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否需要稽核")
    private Integer isRecheck;
    //大小/量纲
    @Excel(name = "规格", width = 15)
    private String groes;
}
