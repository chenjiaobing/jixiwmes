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
 * @Description: 成本分摊明细
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Data
@TableName("bms_allocation")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="bms_allocation 对象", description="成本分摊明细")
public class BmsAllocation implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.Long allocId;
    
	/**规则 ID*/
	@Excel(name = "规则 ID", width = 15)
    @ApiModelProperty(value = "规则 ID")
    private java.lang.Long ruleId;
    
	/**分摊日期*/
	@Excel(name = "分摊日期", width = 20, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "分摊日期")
    private java.util.Date allocDate;
    
	/**成本对象类型*/
	@Excel(name = "成本对象类型", width = 15)
    @ApiModelProperty(value = "成本对象类型")
    private java.lang.String costObjType;
    
	/**成本对象编号*/
	@Excel(name = "成本对象编号", width = 15)
    @ApiModelProperty(value = "成本对象编号")
    private java.lang.String costObjNo;
    
	/**成本对象名称*/
	@Excel(name = "成本对象名称", width = 15)
    @ApiModelProperty(value = "成本对象名称")
    private java.lang.String costObjName;
    
	/**分摊基数数量*/
	@Excel(name = "分摊基数数量", width = 15)
    @ApiModelProperty(value = "分摊基数数量")
    private java.math.BigDecimal allocBaseQty;
    
	/**分摊比例*/
	@Excel(name = "分摊比例", width = 15)
    @ApiModelProperty(value = "分摊比例")
    private java.math.BigDecimal allocRatio;
    
	/**待分摊总额*/
	@Excel(name = "待分摊总额", width = 15)
    @ApiModelProperty(value = "待分摊总额")
    private java.math.BigDecimal originalAmount;
    
	/**分摊金额*/
	@Excel(name = "分摊金额", width = 15)
    @ApiModelProperty(value = "分摊金额")
    private java.math.BigDecimal allocatedAmount;
    
	/**状态（PENDING/POSTED）*/
	@Excel(name = "状态", width = 15, dicCode = "allocation_status")
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
    
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;
    
	/**部门编码*/
	@Excel(name = "部门编码", width = 15)
    @ApiModelProperty(value = "部门编码")
    private java.lang.String deptCode;
    
	/**供应商代码*/
	@Excel(name = "供应商代码", width = 15)
    @ApiModelProperty(value = "供应商代码")
    private java.lang.String supplierCode;
    
	/**物料组*/
	@Excel(name = "物料组", width = 15)
    @ApiModelProperty(value = "物料组")
    private java.lang.String materialGroup;
    
	/**工单号*/
	@Excel(name = "工单号", width = 15)
    @ApiModelProperty(value = "工单号")
    private java.lang.String workOrderNo;
    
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
}
