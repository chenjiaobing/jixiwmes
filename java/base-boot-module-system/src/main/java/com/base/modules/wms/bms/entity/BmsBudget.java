package com.base.modules.wms.bms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.aspect.annotation.Dict;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 预算管理
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Data
@TableName("bms_budget")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="bms_budget 对象", description="预算管理")
public class BmsBudget implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.Long budgetId;
    
	/**预算编号*/
	@Excel(name = "预算编号", width = 15)
    @ApiModelProperty(value = "预算编号")
    private java.lang.String budgetNo;
    
	/**预算类型（DEPT/WH/PROJECT）*/
	@Excel(name = "预算类型", width = 15, dicCode = "budget_type")
    @ApiModelProperty(value = "预算类型")
    private java.lang.String budgetType;
    
	/**预算年份*/
	@Excel(name = "预算年份", width = 15)
    @ApiModelProperty(value = "预算年份")
    private java.lang.Integer budgetYear;
    
	/**预算月份*/
	@Excel(name = "预算月份", width = 15)
    @ApiModelProperty(value = "预算月份")
    private java.lang.Integer budgetMonth;
    
	/**部门编码*/
	@Excel(name = "部门编码", width = 15)
    @ApiModelProperty(value = "部门编码")
    private java.lang.String deptCode;
    
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;
    
	/**项目编号*/
	@Excel(name = "项目编号", width = 15)
    @ApiModelProperty(value = "项目编号")
    private java.lang.String projectNo;
    
	/**费用类型编号*/
	@Excel(name = "费用类型编号", width = 15)
    @ApiModelProperty(value = "费用类型编号")
    private java.lang.String costTypeNo;
    
	/**预算金额*/
	@Excel(name = "预算金额", width = 15)
    @ApiModelProperty(value = "预算金额")
    private java.math.BigDecimal budgetAmount;
    
	/**实际金额*/
	@Excel(name = "实际金额", width = 15)
    @ApiModelProperty(value = "实际金额")
    private java.math.BigDecimal actualAmount;
    
	/**差异金额*/
	@Excel(name = "差异金额", width = 15)
    @ApiModelProperty(value = "差异金额")
    private java.math.BigDecimal varianceAmount;
    
	/**差异率*/
	@Excel(name = "差异率", width = 15)
    @ApiModelProperty(value = "差异率")
    private java.math.BigDecimal varianceRate;
    
	/**预警阈值*/
	@Excel(name = "预警阈值", width = 15)
    @ApiModelProperty(value = "预警阈值")
    private java.math.BigDecimal warningThreshold;
    
	/**是否控制超支*/
	@Excel(name = "是否控制超支", width = 15, dicCode = "control_flag")
    @ApiModelProperty(value = "是否控制超支")
    private java.lang.String controlFlag;
    
	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "budget_status")
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
    
	/**备注*/
	@Excel(name = "备注", width = 30)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
    
	/**创建人*/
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
    @ApiModelProperty(value = "更新日期")
    private java.util.Date updateTime;
}
