package com.base.modules.wms.sup.entity;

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
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 对账单表
 * @Author: AI Assistant
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Data
@TableName("sup_reconciliation")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="sup_reconciliation对象", description="对账单表")
public class SupReconciliation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**主键*/
    @TableId(type = IdType.ASSIGN_UUID)
    @ApiModelProperty(value = "主键")
    private String id;

    /**对账单号*/
    @ApiModelProperty(value = "对账单号")
    private String reconciliationNo;

    /**供应商编码*/
    @ApiModelProperty(value = "供应商编码")
    private String supplierCode;

    /**对账月份*/
    @ApiModelProperty(value = "对账月份")
    private String reconcileMonth;

    /**对账金额*/
    @ApiModelProperty(value = "对账金额")
    private BigDecimal totalAmount;

    /**对账状态*/
    @Dict(dicCode = "reconcile_status")
    @ApiModelProperty(value = "对账状态 0-待确认，1-已确认，2-有差异，3-已完成")
    private String reconcileStatus;

    /**备注*/
    @ApiModelProperty(value = "备注")
    private String remark;

    /**创建人*/
    @ApiModelProperty(value = "创建人")
    private String createBy;

    /**创建时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;

    /**更新时间*/
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    /**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;

    /**租户ID*/
    @ApiModelProperty(value = "租户ID")
    private String tenantId;
}