package com.base.boot.basecloud.wms.basic.vo;

import java.util.List;

import com.base.boot.basecloud.wms.basic.entity.BaseContainerType;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 盛具主表
 * @Author: base-boot
 * @Date:   2022-04-01
 * @Version: V1.0
 */
@Data
@ApiModel(value="base_containerPage对象", description="盛具主表")
public class BaseContainerPage {

	/**主键*/
	@ApiModelProperty(value = "主键")
	private java.lang.String id;
	/**创建人*/
	@ApiModelProperty(value = "创建人")
	private java.lang.String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
	@DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "创建日期")
	private java.util.Date createTime;
	/**更新人*/
	@ApiModelProperty(value = "更新人")
	private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
	@DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "更新日期")
	private java.util.Date updateTime;
	/**所属部门*/
	//	@ApiModelProperty(value = "所属部门")
	private java.lang.String sysOrgCode;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
	@ApiModelProperty(value = "逻辑删除")
	private java.lang.Integer isDel;
	/**备用1*/
	//	@Excel(name = "备用1", width = 15)
	@ApiModelProperty(value = "备用1")
	private java.lang.String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
	@ApiModelProperty(value = "备用2")
	private java.lang.String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
	@ApiModelProperty(value = "备用3")
	private java.lang.String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
	@ApiModelProperty(value = "备用4")
	private java.lang.String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
	@ApiModelProperty(value = "备用5")
	private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
	//	 @ApiModelProperty(value = "租户字段")
	private java.lang.String tenantId;
	/**所有者代码*/
	@Excel(name = "所有者代码", width = 15, dictTable = "base_supply", dicText = "supply_no", dicCode = "supply_zh_name")
	@Dict(dictTable = "base_supply", dicText = "supply_no", dicCode = "supply_zh_name")
	@ApiModelProperty(value = "所有者代码")
	private java.lang.String ownerNo;
	/**所有者名称*/
	@Excel(name = "所有者名称", width = 15)
	@ApiModelProperty(value = "所有者名称")
	private java.lang.String ownerName;
	/**盛具类型*/
	@Excel(name = "盛具类型", width = 15)
	@ApiModelProperty(value = "盛具类型")
	private java.lang.String containerType;
	/**备注*/
	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
	private java.lang.String remark;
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
	/**生命周期(月)*/
	@Excel(name = "生命周期(月)", width = 15)
	@ApiModelProperty(value = "生命周期(月)")
	private java.math.BigDecimal useLimit;
	/**容积*/
	@Excel(name = "容积", width = 15)
	@ApiModelProperty(value = "容积")
	private java.lang.String volume;
	/**容量*/
	@Excel(name = "容量", width = 15)
	@ApiModelProperty(value = "容量")
	private java.lang.String capacity;
	/**自重*/
	@Excel(name = "自重", width = 15)
	@ApiModelProperty(value = "自重")
	private java.lang.String ownWeight;
	/**自身体积*/
	@Excel(name = "自身体积", width = 15)
	@ApiModelProperty(value = "自身体积")
	private java.lang.String ownVolume;
	/**存储类型*/
	@Excel(name = "存储类型", width = 15)
	@ApiModelProperty(value = "存储类型")
	@Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
	private java.lang.String storeType;
	/**存放区域*/
	@Excel(name = "存放区域", width = 15)
	@ApiModelProperty(value = "存放区域")
	private java.lang.String storageArea;
	/**盛具类别*/
	@Excel(name = "盛具类别", width = 15)
	@ApiModelProperty(value = "盛具类别")
	private java.lang.String containerLb;
	/**库存上限*/
	@Excel(name = "库存上限", width = 15)
	@ApiModelProperty(value = "库存上限")
	private java.lang.String maxStock;
	/**库存下限*/
	@Excel(name = "库存下限", width = 15)
	@ApiModelProperty(value = "库存下限")
	private java.lang.String minStock;
	@ExcelCollection(name="盛具子表")
	@ApiModelProperty(value = "盛具子表")
	private List<BaseContainerType> baseContainerTypeList;

}
