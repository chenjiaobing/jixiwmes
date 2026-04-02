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
import java.util.Date;

/**
 * @Description: 供应商信用记录
 * @Author: base-boot
 * @Date: 2026-04-01
 * @Version: V1.0
 */
@Data
@TableName("sup_credit_record")
@ApiModel(value="sup_credit_record 对象", description="供应商信用记录")
public class SupCreditRecord implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private java.lang.String id;
    
    /**供应商编码*/
	@Excel(name = "供应商编码", width = 15)
    @ApiModelProperty(value = "供应商编码")
    private java.lang.String supplierCode;
    
    /**记录类型*/
	@Excel(name = "记录类型", width = 15)
    @ApiModelProperty(value = "记录类型")
    private java.lang.String recordType;
    
    /**分数变化*/
	@Excel(name = "分数变化", width = 15)
    @ApiModelProperty(value = "分数变化")
    private java.math.BigDecimal scoreChange;
    
    /**变化原因*/
	@Excel(name = "变化原因", width = 15)
    @ApiModelProperty(value = "变化原因")
    private java.lang.String reason;
    
    /**关联单号*/
	@Excel(name = "关联单号", width = 15)
    @ApiModelProperty(value = "关联单号")
    private java.lang.String referenceNo;
    
    /**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private java.util.Date createTime;
}
