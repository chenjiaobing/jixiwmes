package com.base.modules.wms.report.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 供应商风险预警实体类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("alert_supplier_risk_warning")
public class SupplierRiskWarning implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /** 预警编号 (WARN-YYYYMMDD-XXX) */
    private String warningNo;

    /** 供应商编码 */
    private String supplierCode;

    /** 供应商名称 */
    private String supplierName;

    /** 预警类型 (QUALITY/DELIVERY/COST/SERVICE/COMPREHENSIVE) */
    private String warningType;

    /** 预警级别 (LOW/MEDIUM/HIGH/CRITICAL) */
    private String warningLevel;

    /** 预警标题 */
    private String warningTitle;

    /** 预警内容 */
    private String warningContent;

    /** 触发原因 */
    private String triggerReason;

    /** 影响订单数 */
    private Integer affectedOrders;

    /** 预计损失金额 */
    private BigDecimal estimatedLoss;

    /** 状态 (UNHANDLED/PROCESSING/RESOLVED/IGNORED) */
    private String status;

    /** 处理人 */
    private String handler;

    /** 处理方案 */
    private String handlePlan;

    /** 处理结果 */
    private String handleResult;

    /** 处理时间 */
    private Date handleTime;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}
