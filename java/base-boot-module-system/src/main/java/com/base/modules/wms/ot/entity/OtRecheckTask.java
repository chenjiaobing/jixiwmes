package com.base.modules.wms.ot.entity;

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
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 稽核任务
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Data
@TableName("ot_recheck_task")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="ot_recheck_task对象", description="稽核任务")
public class OtRecheckTask implements Serializable {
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
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private java.util.Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private java.lang.String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
   //	 @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
	/**所属部门*/
    //	@ApiModelProperty(value = "所属部门")
    private java.lang.String sysOrgCode;
	/**逻辑删除*/
	//@Excel(name = "逻辑删除", width = 15)
   //	 @ApiModelProperty(value = "逻辑删除")
    private java.lang.Integer isDel;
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
	/**任务单号*/
	@Excel(name = "任务单号", width = 15)
    @ApiModelProperty(value = "任务单号")
    private java.lang.String taskNo;
	/**任务类型*/
	@Excel(name = "任务类型", width = 15)
    @ApiModelProperty(value = "任务类型")
    @Dict(dicCode = "operation")
    private java.lang.String taskType;
	/**子任务单号*/
	@Excel(name = "子任务单号", width = 15)
    @ApiModelProperty(value = "子任务单号")
    private java.lang.String itemTaskNo;
	/**子任务类型*/
	@Excel(name = "子任务类型", width = 15)
    @ApiModelProperty(value = "子任务类型")
    @Dict(dicCode = "operation")
    private java.lang.String itemTaskType;
	/**关联单号*/
	@Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private java.lang.String linkNo;
	/**关联类型*/
	@Excel(name = "关联类型", width = 15)
    @ApiModelProperty(value = "关联类型")
    @Dict(dicCode = "link_type")
    private java.lang.String linkType;
	/**关联行项目号*/
	@Excel(name = "关联行项目号", width = 15)
    @ApiModelProperty(value = "关联行项目号")
    private java.lang.String linkLineItemNo;
	/**请求人*/
	@Excel(name = "请求人", width = 15)
    @ApiModelProperty(value = "请求人")
    private java.lang.String reqUser;
	/**请求人名称*/
	@Excel(name = "请求人名称", width = 15)
    @ApiModelProperty(value = "请求人名称")
    private java.lang.String reqUserName;
	/**操作人*/
	@Excel(name = "操作人", width = 15)
    @ApiModelProperty(value = "操作人")
    private java.lang.String operUser;
	/**操作人名称*/
	@Excel(name = "操作人名称", width = 15)
    @ApiModelProperty(value = "操作人名称")
    private java.lang.String operUserName;
	/**计划开始时间*/
	@Excel(name = "计划开始时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "计划开始时间")
    private java.util.Date taskStartTime;
	/**计划结束时间*/
	@Excel(name = "计划结束时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "计划结束时间")
    private java.util.Date taskEndTime;
	/**源类型*/
	@Excel(name = "源类型", width = 15)
    @ApiModelProperty(value = "源类型")
    @Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
    private java.lang.String sourceType;
	/**源仓位*/
	@Excel(name = "源仓位", width = 15)
    @ApiModelProperty(value = "源仓位")
    private java.lang.String sourceStorage;
	/**盛具编码*/
	@Excel(name = "盛具编码", width = 15)
    @ApiModelProperty(value = "盛具编码")
    private java.lang.String containerCode;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15, dictTable = "base_supply", dicText = "supply_zh_name", dicCode = "supply_no")
	@Dict(dictTable = "base_supply", dicText = "supply_zh_name", dicCode = "supply_no")
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
    @ApiModelProperty(value = "供应商名称")
    private java.lang.String supplierName;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15, dictTable = "base_goods", dicText = "material_name", dicCode = "material_code")
	@Dict(dictTable = "base_goods", dicText = "material_name", dicCode = "material_code")
    @ApiModelProperty(value = "物料件号")
    private java.lang.String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
	/**单位*/
	@Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private java.lang.String unit;
	/**生产日期*/
	@Excel(name = "生产日期", width = 15)
    @ApiModelProperty(value = "生产日期")
    private java.lang.String imBatchNo;
	/**任务数量*/
	@Excel(name = "任务数量", width = 15)
    @ApiModelProperty(value = "任务数量")
    private java.math.BigDecimal taskNum;
	/**稽核人*/
	@Excel(name = "稽核人", width = 15)
    @ApiModelProperty(value = "稽核人")
    private java.lang.String recheckUser;
	/**稽核内容*/
	@Excel(name = "稽核内容", width = 15)
    @ApiModelProperty(value = "稽核内容")
    private java.lang.String recheckName;
	/**稽核数量*/
	@Excel(name = "稽核数量", width = 15)
    @ApiModelProperty(value = "稽核数量")
    private java.math.BigDecimal recheckSum;
	/**稽核编码*/
	@Excel(name = "稽核编码", width = 15)
    @ApiModelProperty(value = "稽核编码")
    private java.lang.String recheckNo;
	/**稽核描述*/
	@Excel(name = "稽核描述", width = 15)
    @ApiModelProperty(value = "稽核描述")
    private java.lang.String recheckDesc;
	/**稽核备注*/
	@Excel(name = "稽核备注", width = 15)
    @ApiModelProperty(value = "稽核备注")
    private java.lang.String recheckRemark;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
	/**仓库编码*/
	@Excel(name = "仓库编码", width = 15)
    @ApiModelProperty(value = "仓库编码")
    private java.lang.String warehouseCode;
}
