package com.base.modules.mes.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.base.common.core.domain.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 生产工单对象 pro_workorder
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pro_workorder")
public class ProWorkorder extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 工单 ID */
    @TableId(value = "workorder_id", type = IdType.AUTO)
    private Long workorderId;

    /** 工单编码 */
    private String workorderCode;

    /** 工单名称 */
    private String workorderName;

    /** 工单类型（SELF-自制，OUTSOURCE-委外） */
    private String workorderType;

    /** 来源类型（SALES_ORDER-销售订单，FORECAST-预测，PLAN-计划） */
    private String orderSource;

    /** 来源单据编号 */
    private String sourceCode;

    /** 产品 ID */
    private Long productId;

    /** 产品编码 */
    private String productCode;

    /** 产品名称 */
    private String productName;

    /** 产品规格型号 */
    private String productSpc;

    /** 单位 */
    private String unitOfMeasure;

    /** 生产数量 */
    private BigDecimal quantity;

    /** 已生产数量 */
    private BigDecimal quantityProduced;

    /** 已变更数量 */
    private BigDecimal quantityChanged;

    /** 已排产数量 */
    private BigDecimal quantityScheduled;

    /** 客户 ID */
    private Long clientId;

    /** 客户编码 */
    private String clientCode;

    /** 客户名称 */
    private String clientName;

    /** 供应商 ID */
    private Long vendorId;

    /** 供应商编码 */
    private String vendorCode;

    /** 供应商名称 */
    private String vendorName;

    /** 批次号 */
    private String batchCode;

    /** 需求日期 */
    private Date requestDate;

    /** 父工单 ID */
    private Long parentId;

    /** 祖级列表 */
    private String ancestors;

    /** 取消日期 */
    private Date cancelDate;

    /** 完工日期 */
    private Date finishDate;

    /** 单据状态（PREPARE-准备，CONFIRMED-已确认，RUNNING-生产中，FINISHED-已完成，CANCELLED-已取消） */
    private String status;

    /** 备注 */
    private String remark;

    /** 预留字段 1 */
    private String attr1;

    /** 预留字段 2 */
    private String attr2;

    /** 预留字段 3 */
    private Integer attr3;

    /** 预留字段 4 */
    private Integer attr4;
}
