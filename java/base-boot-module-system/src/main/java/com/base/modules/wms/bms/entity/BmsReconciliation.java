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
 * @Description: 对账管理
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Data
@TableName("bms_reconciliation")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="bms_reconciliation 对象", description="对账管理")
public class BmsReconciliation implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.Long reconId;
    
	/**对账编号*/
	@Excel(name = "对账编号", width = 15)
    @ApiModelProperty(value = "对账编号")
    private java.lang.String reconNo;
    
	/**对账日期*/
	@Excel(name = "对账日期", width = 20, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "对账日期")
    private java.util.Date reconDate;
    
	/**对账类型（INBOUND/OUTBOUND/COST）*/
	@Excel(name = "对账类型", width = 15, dicCode = "recon_type")
    @ApiModelProperty(value = "对账类型")
    private java.lang.String reconType;
    
	/**源系统（WMS/BMS）*/
	@Excel(name = "源系统", width = 15)
    @ApiModelProperty(value = "源系统")
    private java.lang.String sourceSystem;
    
	/**目标系统*/
	@Excel(name = "目标系统", width = 15)
    @ApiModelProperty(value = "目标系统")
    private java.lang.String targetSystem;
    
	/**单据编号*/
	@Excel(name = "单据编号", width = 15)
    @ApiModelProperty(value = "单据编号")
    private java.lang.String documentNo;
    
	/**WMS 数量*/
	@Excel(name = "WMS 数量", width = 15)
    @ApiModelProperty(value = "WMS 数量")
    private java.math.BigDecimal wmsQty;
    
	/**WMS 金额*/
	@Excel(name = "WMS 金额", width = 15)
    @ApiModelProperty(value = "WMS 金额")
    private java.math.BigDecimal wmsAmount;
    
	/**BMS 数量*/
	@Excel(name = "BMS 数量", width = 15)
    @ApiModelProperty(value = "BMS 数量")
    private java.math.BigDecimal bmsQty;
    
	/**BMS 金额*/
	@Excel(name = "BMS 金额", width = 15)
    @ApiModelProperty(value = "BMS 金额")
    private java.math.BigDecimal bmsAmount;
    
	/**数量差异*/
	@Excel(name = "数量差异", width = 15)
    @ApiModelProperty(value = "数量差异")
    private java.math.BigDecimal qtyVariance;
    
	/**金额差异*/
	@Excel(name = "金额差异", width = 15)
    @ApiModelProperty(value = "金额差异")
    private java.math.BigDecimal amountVariance;
    
	/**对账状态（MATCHED/DIFFERENCE/HANDLED）*/
	@Excel(name = "对账状态", width = 15, dicCode = "recon_status")
    @ApiModelProperty(value = "对账状态")
    private java.lang.String reconStatus;
    
	/**处理结果*/
	@Excel(name = "处理结果", width = 30)
    @ApiModelProperty(value = "处理结果")
    private java.lang.String handleResult;
    
	/**处理人*/
	@Excel(name = "处理人", width = 15)
    @ApiModelProperty(value = "处理人")
    private java.lang.String handler;
    
	/**处理时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "处理时间")
    private java.util.Date handleTime;
    
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private java.util.Date createTime;
}
