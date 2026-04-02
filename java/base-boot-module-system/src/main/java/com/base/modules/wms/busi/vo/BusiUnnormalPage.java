package com.base.modules.wms.busi.vo;

import java.util.List;

import com.base.modules.wms.busi.entity.BusiUnnaomalDeal;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import com.base.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Description: 异常登记表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@ApiModel(value="busi_unnormalPage对象", description="异常登记表")
public class BusiUnnormalPage {

	/**主键*/
	@ApiModelProperty(value = "主键")
    private java.lang.String id;
	/**创建人*/
	@ApiModelProperty(value = "创建人")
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
	/**异常编号*/
	@Excel(name = "异常编号", width = 15)
	@ApiModelProperty(value = "异常编号")
    private java.lang.String unnarmalNo;
	/**异常类型*/
	@Excel(name = "异常类型", width = 15)
	@ApiModelProperty(value = "异常类型")
    private java.lang.String unnarmalType;
	/**异常描述*/
	@Excel(name = "异常描述", width = 15)
	@ApiModelProperty(value = "异常描述")
    private java.lang.String unnarmalDesc;
	/**上报人*/
	@Excel(name = "上报人", width = 15)
	@ApiModelProperty(value = "上报人")
    private java.lang.String reportUser;
	/**上报时间*/
	@Excel(name = "上报时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "上报时间")
    private java.util.Date reprtTime;
	/**审核人*/
	@Excel(name = "审核人", width = 15)
	@ApiModelProperty(value = "审核人")
    private java.lang.String approUser;
	/**最后审核时间*/
	@Excel(name = "最后审核时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "最后审核时间")
    private java.util.Date approTime;
	/**状态*/
	@Excel(name = "状态", width = 15)
	@ApiModelProperty(value = "状态")
    private java.lang.String status;
	/**处理结果*/
	@Excel(name = "处理结果", width = 15)
	@ApiModelProperty(value = "处理结果")
    private java.lang.String dealResult;
	/**预计处理时长(分)*/
	@Excel(name = "预计处理时长(分)", width = 15)
	@ApiModelProperty(value = "预计处理时长(分)")
    private java.math.BigDecimal planHour;
	/**实际处理时长(分）*/
	@Excel(name = "实际处理时长(分）", width = 15)
	@ApiModelProperty(value = "实际处理时长(分）")
    private java.math.BigDecimal sctHour;
	/**备注*/
	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
    private java.lang.String remark;
	/**优先级*/
	@Excel(name = "优先级", width = 15)
	@ApiModelProperty(value = "优先级")
    private java.lang.String priority;
	/**附件ID*/
	@Excel(name = "附件ID", width = 15)
	@ApiModelProperty(value = "附件ID")
    private java.lang.String fileId;
	/**关联单号*/
	@Excel(name = "关联单号", width = 15)
	@ApiModelProperty(value = "关联单号")
    private java.lang.String linkNo;
	/**关联类型*/
	@Excel(name = "关联类型", width = 15)
	@ApiModelProperty(value = "关联类型")
    private java.lang.String linkType;
	/**关联行项目号*/
	@Excel(name = "关联行项目号", width = 15)
	@ApiModelProperty(value = "关联行项目号")
    private java.lang.String linkLineItemNo;

	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
	@ApiModelProperty(value = "物料件号")
	private java.lang.String materialCode;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
	@ApiModelProperty(value = "物料名称")
	private java.lang.String materialName;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
	@ApiModelProperty(value = "供应商编码")
	private java.lang.String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
	@ApiModelProperty(value = "供应商名称")
	private java.lang.String supplierName;
	/**存储类型编号*/
	@Excel(name = "存储类型编号", width = 15)
	@ApiModelProperty(value = "存储类型编号")
	@Dict(dictTable = "conf_stor_type", dicText = "stor_type_name", dicCode = "stor_type_no")
	private java.lang.String storTypeNo;
	/**存储类型名称*/
	@Excel(name = "存储类型名称", width = 15)
	@ApiModelProperty(value = "存储类型名称")
	private java.lang.String storTypeName;

	@ExcelCollection(name="异常处理表")
	@ApiModelProperty(value = "异常处理表")
	private List<BusiUnnaomalDeal> busiUnnaomalDealList;

}
