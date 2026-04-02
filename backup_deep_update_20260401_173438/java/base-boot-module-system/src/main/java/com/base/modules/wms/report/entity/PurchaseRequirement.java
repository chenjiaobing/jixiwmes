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
 * 采购需求预测实体类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("pred_purchase_requirement")
public class PurchaseRequirement implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.ASSIGN_UUID)
    private String id;

    /** 预测编号 (PRED-YYYYMMDD-XXX) */
    private String predictionNo;

    /** 预测日期 */
    private Date predictionDate;

    /** 物料编码 */
    private String materialCode;

    /** 物料名称 */
    private String materialName;

    /** 规格型号 */
    private String specification;

    /** 仓库编码 */
    private String warehouseCode;

    /** 预测需求量 */
    private BigDecimal forecastDemand;

    /** 当前库存 */
    private BigDecimal currentStock;

    /** 安全库存 */
    private BigDecimal safetyStock;

    /** 在途数量 */
    private BigDecimal inTransitQty;

    /** 已分配数量 */
    private BigDecimal allocatedQty;

    /** 净需求 */
    private BigDecimal netRequirement;

    /** 建议订购量 */
    private BigDecimal suggestedOrderQty;

    /** 需求开始日期 */
    private Date demandStartDate;

    /** 需求结束日期 */
    private Date demandEndDate;

    /** 期望到货日期 */
    private Date expectedArrivalDate;

    /** 算法类型 (ARIMA/Prophet/LSTM/Combined) */
    private String algorithmType;

    /** 置信度 (%) */
    private BigDecimal confidenceLevel;

    /** 准确率 (%) */
    private BigDecimal accuracyRate;

    /** 状态 (DRAFT/PENDING/APPROVED/REJECTED/CANCELLED) */
    private String status;

    /** 创建人 */
    private String createdBy;

    /** 审批人 */
    private String approvedBy;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}
