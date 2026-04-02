package com.base.modules.wms.sup.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 供应商绩效统计
 * @Author: base-boot
 * @Date: 2026-04-01
 * @Version: V1.0
 */
@Data
@TableName("sup_performance_stats")
@ApiModel(value="sup_performance_stats 对象", description="供应商绩效统计")
public class SupPerformanceStats implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    
    /**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    
    /**统计月份*/
	@Excel(name = "统计月份", width = 15)
    @ApiModelProperty(value = "统计月份")
    private java.lang.String statsMonth;
    
    /**总订单数*/
	@Excel(name = "总订单数", width = 15)
    @ApiModelProperty(value = "总订单数")
    private java.lang.Integer totalOrders;
    
    /**及时交货数*/
	@Excel(name = "及时交货数", width = 15)
    @ApiModelProperty(value = "及时交货数")
    private java.lang.Integer onTimeDeliveries;
    
    /**延迟交货数*/
	@Excel(name = "延迟交货数", width = 15)
    @ApiModelProperty(value = "延迟交货数")
    private java.lang.Integer lateDeliveries;
    
    /**总金额*/
	@Excel(name = "总金额", width = 15)
    @ApiModelProperty(value = "总金额")
    private java.math.BigDecimal totalAmount;
    
    /**总数量*/
	@Excel(name = "总数量", width = 15)
    @ApiModelProperty(value = "总数量")
    private java.math.BigDecimal totalQty;
    
    /**合格数量*/
	@Excel(name = "合格数量", width = 15)
    @ApiModelProperty(value = "合格数量")
    private java.math.BigDecimal passQty;
    
    /**对账次数*/
	@Excel(name = "对账次数", width = 15)
    @ApiModelProperty(value = "对账次数")
    private java.lang.Integer reconciliationCount;
    
    /**准确对账次数*/
	@Excel(name = "准确对账次数", width = 15)
    @ApiModelProperty(value = "准确对账次数")
    private java.lang.Integer accurateReconciliations;
    
    /**期初信用分数*/
	@Excel(name = "期初信用分数", width = 15)
    @ApiModelProperty(value = "期初信用分数")
    private java.math.BigDecimal creditScoreStart;
    
    /**期末信用分数*/
	@Excel(name = "期末信用分数", width = 15)
    @ApiModelProperty(value = "期末信用分数")
    private java.math.BigDecimal creditScoreEnd;
}
