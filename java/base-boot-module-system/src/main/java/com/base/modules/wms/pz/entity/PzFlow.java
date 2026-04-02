package com.base.modules.wms.pz.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 流程配置主
 * @Author: base-boot
 * @Date:   2022-03-30
 * @Version: V1.0
 */
@ApiModel(value="pz_flow对象", description="流程配置主")
@Data
@TableName("pz_flow")
public class PzFlow implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    @Excel(name = "创建人", width = 15,dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
    @ApiModelProperty(value = "创建人")
    @Dict(dictTable = "sys_user", dicText = "realname", dicCode = "work_no")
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
   //	 @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**备用1*/
//	//	@Excel(name = "备用1", width = 15)
//   //	@ApiModelProperty(value = "备用1")
    private java.lang.String attr1;
	/**备用2*/
	//	@Excel(name = "备用2", width = 15)
   //	@ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	//	@Excel(name = "备用3", width = 15)
   //	@ApiModelProperty(value = "备用3")
    private java.lang.String attr3;
	/**备用4*/
	//	@Excel(name = "备用4", width = 15)
   //	@ApiModelProperty(value = "备用4")
    private java.lang.String attr4;
	/**备用5*/
	//	@Excel(name = "备用5", width = 15)
   //	@ApiModelProperty(value = "备用5")
    private java.lang.String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
    //	 @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**流程编号*/
	@Excel(name = "流程编号", width = 15)
    @ApiModelProperty(value = "流程编号")
    private java.lang.String flowNo;
	/**流程名称*/
	@Excel(name = "流程名称", width = 15)
    @ApiModelProperty(value = "流程名称")
    private java.lang.String flowName;
	/**流程描述*/
	@Excel(name = "流程描述", width = 15)
    @ApiModelProperty(value = "流程描述")
    private java.lang.String flowDesc;
	/**物料分类编码*/
	@Excel(name = "物料分类编码", width = 15, dictTable = "conf_mat_stor_type_marked", dicText = "mat_stor_type_desc", dicCode = "mat_stor_type_no")
    @Dict(dictTable = "conf_mat_stor_type_marked", dicText = "mat_stor_type_desc", dicCode = "mat_stor_type_no")
    @ApiModelProperty(value = "物料分类编码")
    private java.lang.String gtypeCode;
	/**物料分类*/
	@Excel(name = "物料分类", width = 15)
    @ApiModelProperty(value = "物料分类")
    private java.lang.String gtypeName;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15, dictTable = "base_goods", dicText = "material_name", dicCode = "material_code")
    @Dict(dictTable = "base_goods", dicText = "material_name", dicCode = "material_code")
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
	/**仓库编码*/
	@Excel(name = "仓库编码", width = 15, dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
    @Dict(dictTable = "conf_wh", dicText = "wh_name", dicCode = "warehouse_code")
    @ApiModelProperty(value = "仓库编码")
    private java.lang.String wareCode;
	/**仓库名称*/
	@Excel(name = "仓库名称", width = 15)
    @ApiModelProperty(value = "仓库名称")
    private java.lang.String wareName;
	/**库区编码*/
	@Excel(name = "库区编码", width = 15)
    @ApiModelProperty(value = "库区编码")
    private java.lang.String areaCode;
	/**库区名称*/
	@Excel(name = "库区名称", width = 15)
    @ApiModelProperty(value = "库区名称")
    private java.lang.String areaName;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15, dictTable = "base_supply", dicText = "supply_zh_name", dicCode = "supply_no")
    @Dict(dictTable = "base_supply", dicText = "supply_zh_name", dicCode = "supply_no")
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
	/**流程类型*/
	@Excel(name = "流程类型", width = 15)
    @ApiModelProperty(value = "流程类型")
    private java.lang.String flowType;
}
