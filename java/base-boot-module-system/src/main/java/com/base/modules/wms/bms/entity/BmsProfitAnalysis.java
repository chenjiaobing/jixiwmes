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
 * @Description: 毛利分析
 * @Author: base-boot
 * @Date: 2026-03-29
 * @Version: V1.0
 */
@Data
@TableName("bms_profit_analysis")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="bms_profit_analysis 对象", description="毛利分析")
public class BmsProfitAnalysis implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.Long profitId;
    
	/**销售订单号*/
	@Excel(name = "销售订单号", width = 15)
    @ApiModelProperty(value = "销售订单号")
    private java.lang.String saleNo;
    
	/**销售日期*/
	@Excel(name = "销售日期", width = 20, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "销售日期")
    private java.util.Date saleDate;
    
	/**客户代码*/
	@Excel(name = "客户代码", width = 15)
    @ApiModelProperty(value = "客户代码")
    private java.lang.String customerCode;
    
	/**客户名称*/
	@Excel(name = "客户名称", width = 15)
    @ApiModelProperty(value = "客户名称")
    private java.lang.String customerName;
    
	/**物料编号*/
	@Excel(name = "物料编号", width = 15)
    @ApiModelProperty(value = "物料编号")
    private java.lang.String materialCode;
    
	/**物料名称*/
	@Excel(name = "物料名称", width = 15)
    @ApiModelProperty(value = "物料名称")
    private java.lang.String materialName;
    
	/**销售数量*/
	@Excel(name = "销售数量", width = 15)
    @ApiModelProperty(value = "销售数量")
    private java.math.BigDecimal salesQty;
    
	/**销售单价*/
	@Excel(name = "销售单价", width = 15)
    @ApiModelProperty(value = "销售单价")
    private java.math.BigDecimal salesPrice;
    
	/**销售收入*/
	@Excel(name = "销售收入", width = 15)
    @ApiModelProperty(value = "销售收入")
    private java.math.BigDecimal salesRevenue;
    
	/**成本数量*/
	@Excel(name = "成本数量", width = 15)
    @ApiModelProperty(value = "成本数量")
    private java.math.BigDecimal cogsQty;
    
	/**成本单价*/
	@Excel(name = "成本单价", width = 15)
    @ApiModelProperty(value = "成本单价")
    private java.math.BigDecimal cogsPrice;
    
	/**成本金额*/
	@Excel(name = "成本金额", width = 15)
    @ApiModelProperty(value = "成本金额")
    private java.math.BigDecimal cogsAmount;
    
	/**毛利*/
	@Excel(name = "毛利", width = 15)
    @ApiModelProperty(value = "毛利")
    private java.math.BigDecimal grossProfit;
    
	/**毛利率*/
	@Excel(name = "毛利率", width = 15)
    @ApiModelProperty(value = "毛利率")
    private java.math.BigDecimal grossProfitRate;
    
	/**仓库编号*/
	@Excel(name = "仓库编号", width = 15)
    @ApiModelProperty(value = "仓库编号")
    private java.lang.String warehouseCode;
    
	/**销售部门*/
	@Excel(name = "销售部门", width = 15)
    @ApiModelProperty(value = "销售部门")
    private java.lang.String salesDept;
    
	/**利润月份*/
	@Excel(name = "利润月份", width = 15)
    @ApiModelProperty(value = "利润月份")
    private java.lang.String profitMonth;
    
	/**备注*/
	@Excel(name = "备注", width = 30)
    @ApiModelProperty(value = "备注")
    private java.lang.String remark;
    
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private java.util.Date createTime;
}
