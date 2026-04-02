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
import java.util.Date;

/**
 * @Description: 供应商交货计划
 * @Author: base-boot
 * @Date: 2026-04-01
 * @Version: V1.0
 */
@Data
@TableName("sup_delivery_schedule")
@ApiModel(value="sup_delivery_schedule 对象", description="供应商交货计划")
public class SupDeliverySchedule implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    
    /**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    
    /**交货单号*/
	@Excel(name = "交货单号", width = 15)
    @ApiModelProperty(value = "交货单号")
    private java.lang.String deliveryNo;
    
    /**计划交货日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Excel(name = "计划交货日期", width = 15, format = "yyyy-MM-dd")
    @ApiModelProperty(value = "计划交货日期")
    private java.util.Date planDeliveryDate;
    
    /**实际交货日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Excel(name = "实际交货日期", width = 15, format = "yyyy-MM-dd")
    @ApiModelProperty(value = "实际交货日期")
    private java.util.Date actualDeliveryDate;
    
    /**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private java.lang.String status;
}
