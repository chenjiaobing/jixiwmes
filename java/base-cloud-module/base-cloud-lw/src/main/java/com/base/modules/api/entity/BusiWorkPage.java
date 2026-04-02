package com.base.modules.api.entity;

import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Description: 加工主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@ApiModel(value="busi_workPage对象", description="加工主表")
public class BusiWorkPage {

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
    private Date createTime;
	/**更新人*/
	@ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "更新日期")
    private Date updateTime;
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
		@Excel(name = "预留号", width = 15)
	@ApiModelProperty(value = "预留号")
    private String attr4;
	/**盛具可装数量*/
	//	@Excel(name = "盛具可装数量", width = 15)
	@ApiModelProperty(value = "盛具可装数量")
    private String attr5;
	/**租户字段*/
	//	 //@Excel(name = "租户字段", width = 15))
	//	 @ApiModelProperty(value = "租户字段")
    private String tenantId;
	/**加工编号*/
	@Excel(name = "加工编号", width = 15)
	@ApiModelProperty(value = "加工编号")
    private String workNo;
	/**计划编号*/
	@Excel(name = "计划编号", width = 15)
	@ApiModelProperty(value = "计划编号")
    private String planNo;
	/**计划行项目*/
	@Excel(name = "计划行项目", width = 15)
	@ApiModelProperty(value = "计划行项目")
    private String planId;
	/**计划生产时间*/
	@Excel(name = "上线时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "上线时间")
    private Date planTime;
	/**发料时间*/
	@Excel(name = "发料时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "发料时间")
    private Date faliaoDate;
	/**生产线*/
	@Excel(name = "生产线", width = 15)
	@ApiModelProperty(value = "生产线")
    private String workLine;
	/**班次*/
	@Excel(name = "班次", width = 15)
	@ApiModelProperty(value = "班次")
    private String workClass;
	/**加工车间*/
	@Excel(name = "加工车间", width = 15)
	@ApiModelProperty(value = "加工车间")
    private String workFarm;
	/**物料件号*/
	@Excel(name = "物料件号", width = 15)
	@ApiModelProperty(value = "物料件号")
    private String workGoodsNo;
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
	@ApiModelProperty(value = "物料名称")
    private String materialName;
	/**加工数量*/
	@Excel(name = "加工数量", width = 15)
	@ApiModelProperty(value = "加工数量")
    private BigDecimal planNum;
	/**完成数量*/
	@Excel(name = "完成数量", width = 15)
	@ApiModelProperty(value = "完成数量")
    private BigDecimal conpleteNum;
	/**单位*/
	@Excel(name = "单位", width = 15)
	@ApiModelProperty(value = "单位")
    private String unit;
	/**加工完成时间*/
	@Excel(name = "加工完成时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "加工完成时间")
    private Date endTime;
	/**状态*/
	@Excel(name = "状态", width = 15)
	@ApiModelProperty(value = "状态")
    private String status;
	/**备注*/
	@Excel(name = "备注", width = 15)
	@ApiModelProperty(value = "备注")
    private String remark;
	/**加工类型*/
	@Excel(name = "加工类型", width = 15)
	@ApiModelProperty(value = "加工类型")
	@Dict(dicCode = "process_type")
    private String workType;
	/**优先级*/
	@Excel(name = "优先级", width = 15)
	@ApiModelProperty(value = "优先级")
    private String priority;
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
	@ApiModelProperty(value = "仓库编号")
	private String warehouseCode;
	/**关联单号*/
	@Excel(name = "关联单号", width = 15)
	@ApiModelProperty(value = "关联单号")
	private String linkNo;
	/**关联类型*/
	@Excel(name = "关联类型", width = 15)
	@ApiModelProperty(value = "关联类型")
	private String linkType;
	/**是否逆向*/
	@Excel(name = "是否逆向", width = 15)
	@ApiModelProperty(value = "是否逆向")
	private Integer isReverse;
	/**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
	@ApiModelProperty(value = "供应商编码")
	private String supplierCode;
	/**供应商名称*/
	@Excel(name = "供应商名称", width = 15)
	@ApiModelProperty(value = "供应商名称")
	private String supplierName;
	/**取消数量*/
	// @Excel(name = "取消数量", width = 15)
	@ApiModelProperty(value = "取消数量")
	private BigDecimal clearNum;
	/**波次*/
	// @Excel(name = "波次", width = 15)
	@ApiModelProperty(value = "波次")
	private String bcNo;

	@ExcelCollection(name="加工用料详细")
	@ApiModelProperty(value = "加工用料详细")
	private List<BusiWorkInfo> busiWorkInfoList;
	@ExcelCollection(name="工艺详细")
	@ApiModelProperty(value = "工艺详细")
	private List<BusiProcessInfo> busiProcessInfosList;
}
