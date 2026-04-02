package com.base.modules.lwwms.document.entity;

import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * @Description: 物料资料(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@ApiModel(value="base_goodsPage对象", description="物料资料(主)")
public class BaseGoodsPage {

	/**主键*/
	@ApiModelProperty(value = "主键")
    private String id;
	/**创建人*/
	@ApiModelProperty(value = "创建人")
    private String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
	@ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
	//	@ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
	@ApiModelProperty(value = "逻辑删除")
    private Integer isDel;
	/**备用1*/
	//	@Excel(name = "备用1", width = 15)
	@ApiModelProperty(value = "备用1")
    private String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
	@ApiModelProperty(value = "备用2")
    private String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
	@ApiModelProperty(value = "备用3")
    private String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
	@ApiModelProperty(value = "备用4")
    private String attr4;
	/**所属线路*/
	@Excel(name = "所属线路", width = 15)
	@ApiModelProperty(value = "所属线路")
	private String attr5;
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
	/**物料件号外部*/
	@Excel(name = "物料件号外部", width = 15)
	@ApiModelProperty(value = "物料件号外部")
    private String materialCodeOut;
	/**物料层级*/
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
	/**物料分类*/
	@Excel(name = "物料分类", width = 15)
	@ApiModelProperty(value = "物料分类")
    private String goodsType;
	/**物料组*/
	@Excel(name = "物料组", width = 15,dicCode = "goods_group")
	@ApiModelProperty(value = "物料组")
	@Dict(dicCode = "goods_group")
    private String goodsGroup;
	/**适用车型*/
	@Excel(name = "适用车型", width = 15, dicCode = "car_type")
	@Dict(dicCode = "car_type")
	@ApiModelProperty(value = "适用车型")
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
//	@Excel(name = "条码", width = 15)
	@ApiModelProperty(value = "条码")
	private String barCode;
	/**是否启用序列号管理*/
	@Excel(name = "是否启用序列号管理", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
	@ApiModelProperty(value = "是否启用序列号管理")
	private String isActSeq;
	/**物料分类描述*/
	@Excel(name = "物料分类描述", width = 15)
	@ApiModelProperty(value = "物料分类描述")
	private String goodsTypeDesc;
	/**是否需要复核数量*/
	@Excel(name = "是否需要复核数量", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
	@ApiModelProperty(value = "是否需要复核数量")
	private Integer isConfirm;
	/**是否需要稽核*/
	@Excel(name = "近效期（天）", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
	@ApiModelProperty(value = "近效期（天）")
	private Integer nearDay;
	/**是否需要稽核*/
	@Excel(name = "是否需要稽核", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
	@ApiModelProperty(value = "是否需要稽核")
	private Integer isRecheck;
	/**是否动碰盘*/
	@Excel(name = "是否动碰盘", width = 15, dicCode = "is_select")
	@Dict(dicCode = "is_select")
	@ApiModelProperty(value = "是否动碰盘")
	private Integer isDpp;
	/**物料属性*/
	@Excel(name = "物料属性", width = 15)
	@ApiModelProperty(value = "物料属性")
	private String goodsProperty;
	/**互斥关系*/
	@Excel(name = "互斥关系", width = 15)
	@ApiModelProperty(value = "互斥关系")
	private String hcType;
	/**呆滞期（天）*/
	@Excel(name = "呆滞期（天）", width = 15)
	@ApiModelProperty(value = "呆滞期（天）")
	private Integer retenDay;
//	@ExcelCollection(name="物料仓储数据(子)")
//	@ApiModelProperty(value = "物料仓储数据(子)")
//	private List<BaseGoodsStor> baseGoodsStorList;
//	@ExcelCollection(name="物料供应商信息(子)")
//	@ApiModelProperty(value = "物料供应商信息(子)")
//	private List<BaseGoodsSupply> baseGoodsSupplyList;
//	@ExcelCollection(name="物料转换单位(子)")
//	@ApiModelProperty(value = "物料转换单位(子)")
//	private List<BaseGoodsChangeUnit> baseGoodsChangeUnitList;
//	@ExcelCollection(name="物料运输仓位信息(子)")
//	@ApiModelProperty(value = "物料运输仓位信息(子)")
//	private List<BaseGoodsTransportStor> baseGoodsTransportStorList;

	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
	@ApiModelProperty(value = "供应商编码")
	private String supplyNo;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
	@ApiModelProperty(value = "供应商名称")
	private String supplierName;

	/**物料英文名*/
	@Excel(name = "英文货品名称", width = 15)
	@ApiModelProperty(value = "英文货品名称")
	private String materialNameEn;

	/**客户长*/
	@Excel(name = "客户长", width = 15)
	@ApiModelProperty(value = "客户长")
	private String khlongs;

	/**长*/
	@Excel(name = "客户高", width = 15)
	@ApiModelProperty(value = "客户高")
	private String khheighs;

	/**长*/
	@Excel(name = "客户宽", width = 15)
	@ApiModelProperty(value = "客户宽")
	private String khwidths;


	/**净重*/
	@Excel(name = "客户净重", width = 15)
	@ApiModelProperty(value = "客户净重")
	private String khnw ;

	/**毛重*/
	@Excel(name = "客户毛重", width = 15)
	@ApiModelProperty(value = "客户毛重")
	private String khgw;
	/**附件*/
	@Excel(name = "附件", width = 15)
	@ApiModelProperty(value = "附件")
	private String goodsSupplyFileId;


	/**体积*/
	@Excel(name = "体积", width = 15)
	@ApiModelProperty(value = "体积")
	private String volume;


	// TODO CQWZ字段
	/**件码*/
	@Excel(name = "件码", width = 15)
	@ApiModelProperty(value = "件码")
	private String jBar;

	/**盒支比率*/
	@Excel(name = "盒支比率", width = 15)
	@ApiModelProperty(value = "盒支比率")
	private String hSize;

	/**条支比率*/
	@Excel(name = "条支比率", width = 15)
	@ApiModelProperty(value = "条支比率")
	private String tSize;

	/**件支比率*/
	@Excel(name = "件支比率", width = 15)
	@ApiModelProperty(value = "件支比率")
	private String jSize;

	/**万支支比率*/
	@Excel(name = "万支支比率", width = 15)
	@ApiModelProperty(value = "万支支比率")
	private String wSize;

	/**箱支比率*/
	@Excel(name = "箱支比率", width = 15)
	@ApiModelProperty(value = "箱支比率")
	private String xSize;

	/**ABC分类 A:A类,B:B类,C:C类*/
	@Excel(name = "ABC分类", width = 15)
	@ApiModelProperty(value = "ABC分类")
	private String abc;

	/**是否异型分拣 1:是,0:否*/
	@Excel(name = "是否异型分拣", width = 15)
	@ApiModelProperty(value = "是否异型分拣")
	private String isAbnormal;

	/**批发价格*/
	@Excel(name = "批发价格", width = 15)
	@ApiModelProperty(value = "批发价格")
	private String priceTrade;

	/**建议零售价*/
	@Excel(name = "建议零售价", width = 15)
	@ApiModelProperty(value = "建议零售价")
	private String priceRetail;

	/**物料简称*/
	@Excel(name = "物料简称", width = 15)
	@ApiModelProperty(value = "物料简称")
	private String shortName;

	/**品牌系列编码*/
	@Excel(name = "品牌系列编码", width = 15)
	@ApiModelProperty(value = "品牌系列编码")
	private String brandId;

	/**品牌系列名称*/
	@Excel(name = "品牌系列名称", width = 15)
	@ApiModelProperty(value = "品牌系列名称")
	private String brandName;

	/**是否短支 1:是,0:否*/
	@Excel(name = "是否短支", width = 15)
	@ApiModelProperty(value = "是否短支")
	private String isShort;

	/**是否中支 1:是,0:否*/
	@Excel(name = "是否中支", width = 15)
	@ApiModelProperty(value = "是否中支")
	private String isMiddle;

	/**卷烟组盘属性（每托存放件烟数)*/
	@Excel(name = "卷烟组盘属性", width = 15)
	@ApiModelProperty(value = "卷烟组盘属性")
	private String trayProp;

	/**件烟列数*/
	@Excel(name = "件烟列数", width = 15)
	@ApiModelProperty(value = "件烟列数")
	private String columns;

	/**列条数*/
	@Excel(name = "列条数", width = 15)
	@ApiModelProperty(value = "列条数")
	private String numofcolumns;

	/**自然件条数*/
	@Excel(name = "自然件条数", width = 15)
	@ApiModelProperty(value = "自然件条数")
	private String mtrrateqty;

	/**小车压烟速度*/
	@Excel(name = "小车压烟速度", width = 15)
	@ApiModelProperty(value = "小车压烟速度")
	private String pressspeed;

	/**小车行走速度*/
	@Excel(name = "小车行走速度", width = 15)
	@ApiModelProperty(value = "小车行走速度")
	private String runspeed;

	/**小车推烟速度*/
	@Excel(name = "小车推烟速度", width = 15)
	@ApiModelProperty(value = "小车推烟速度")
	private String pushspeed;

	/**体积*/
	@Excel(name = "体积", width = 15)
	@ApiModelProperty(value = "体积")
	private  String  Volume;

	/**物料规格 10:标准,20:标细,30:特殊异型*/
	@Excel(name = "物料规格 10:标准,20:标细,30:特殊异型", width = 15)
	@ApiModelProperty(value = "物料规格 10:标准,20:标细,30:特殊异型")
	private String itemType;
	// TODO CQWZ字段-end
}
