package com.base.modules.wms.report.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * <p>
 * 供应商风险评估结果实体类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("rpt_supplier_risk_assessment")
public class SupplierRiskAssessment implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /** 评估编号 (RISK-YYYYMMDD-XXX) */
    private String assessmentNo;

    /** 供应商编码 */
    private String supplierCode;

    /** 供应商名称 */
    private String supplierName;

    /** 评估日期 */
    private LocalDate assessmentDate;

    /** 评估周期 (月度/季度/年度) */
    private String assessmentPeriod;

    /** 综合得分 (0-100) */
    private BigDecimal totalScore;

    /** 风险等级 (LOW/MEDIUM/HIGH/CRITICAL) */
    private String riskLevel;

    /** 风险分值 (0-100，越高风险越高) */
    private BigDecimal riskScore;

    /** 质量维度得分 */
    private BigDecimal qualityScore;

    /** 交付维度得分 */
    private BigDecimal deliveryScore;

    /** 成本维度得分 */
    private BigDecimal costScore;

    /** 服务维度得分 */
    private BigDecimal serviceScore;

    /** 来料不良率 (%) */
    private BigDecimal defectRate;

    /** 交货及时率 (%) */
    private BigDecimal onTimeDeliveryRate;

    /** 价格波动率 (%) */
    private BigDecimal priceVarianceRate;

    /** 平均响应时间 (小时) */
    private BigDecimal responseTimeHours;

    /** 评估结论 */
    private String conclusion;

    /** 改进建议 */
    private String improvementSuggestion;

    /** 下次评估日期 */
    private Date nextAssessmentDate;

    /** 状态 (PENDING/COMPLETED/APPROVED/REJECTED) */
    private String status;

    /** 评估人 */
    private String assessedBy;

    /** 审批人 */
    private String approvedBy;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

}
