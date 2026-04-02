package com.base.boot.basecloud.wms.basic.entity;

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
 * @Description: 检验配置
 * @Author: base-boot
 * @Date:   2022-04-08
 * @Version: V1.0
 */
@ApiModel(value="base_checkitem对象", description="检验配置")
@Data
@TableName("base_checkitem")
public class BaseCheckitem implements Serializable {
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
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
    @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
	/**备用1*/
	//@Excel(name = "备用1", width = 15)
    @ApiModelProperty(value = "备用1")
    private java.lang.String attr1;
	/**备用2*/
	//@Excel(name = "备用2", width = 15)
    @ApiModelProperty(value = "备用2")
    private java.lang.String attr2;
	/**备用3*/
	//@Excel(name = "备用3", width = 15)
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
	//@Excel(name = "租户字段", width = 15))
    @ApiModelProperty(value = "租户字段")
    private java.lang.String tenantId;
	/**检验编码*/
	@Excel(name = "检验编码", width = 15)
    @ApiModelProperty(value = "检验编码")
    private java.lang.String checkCode;
	/**检验名称*/
	@Excel(name = "检验名称", width = 15)
    @ApiModelProperty(value = "检验名称")
    private java.lang.String checkName;
	/**检验类型*/
	@Excel(name = "检验类型", width = 15, dicCode = "check_type")
    @Dict(dicCode = "check_type")
    @ApiModelProperty(value = "检验类型")
    private java.lang.String checkType;
	/**物料分类*/
	@Excel(name = "物料分类", width = 15, dictTable = "conf_mat_stor_type_marked", dicText = "mat_stor_type_no", dicCode = "mat_stor_type_desc")
    @Dict(dictTable = "conf_mat_stor_type_marked", dicText = "mat_stor_type_no", dicCode = "mat_stor_type_desc")
    @ApiModelProperty(value = "物料分类")
    private java.lang.String gtypeName;
	/**物料件号*/
//	@Excel(name = "物料件号", width = 15)
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
	/**物料名称*/
//	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
	/**是否通用*/
	@Excel(name = "是否通用", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否通用")
    private java.lang.Integer isAll;
	/**检验时效(时)*/
	@Excel(name = "检验时效(时)", width = 15)
    @ApiModelProperty(value = "检验时效(时)")
    private java.math.BigDecimal checkHour;
	/**是否有效*/
	@Excel(name = "是否有效", width = 15, dicCode = "is_select")
    @Dict(dicCode = "is_select")
    @ApiModelProperty(value = "是否有效")
    private java.lang.Integer isActive;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**输入类型*/
	@Excel(name = "输入类型", width = 15)
    @ApiModelProperty(value = "输入类型")
    private java.lang.String inputType;
	/**输入选项*/
	@Excel(name = "输入选项", width = 15)
    @ApiModelProperty(value = "输入选项")
    private java.lang.String inputItem;
}
