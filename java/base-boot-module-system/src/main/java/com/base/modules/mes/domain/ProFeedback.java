package com.base.modules.mes.domain;

import lombok.Data;
import lombok.EqualsAndHashCode;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.base.common.core.domain.BaseEntity;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 生产报工 Entity
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pro_feedback")
public class ProFeedback extends BaseEntity {

    /**
     * 报工 ID（主键）
     */
    @TableId(value = "feedback_id", type = IdType.AUTO)
    private Long feedbackId;

    /**
     * 报工单编码
     */
    private String feedbackCode;

    /**
     * 报工类型：MANUAL-手动，AUTO-自动，SCAN-扫码
     */
    private String feedbackType;

    /**
     * 工单 ID
     */
    private Long workorderId;

    /**
     * 任务 ID
     */
    private Long taskId;

    /**
     * 工序 ID
     */
    private Long processId;

    /**
     * 工作站 ID
     */
    private Long workstationId;

    /**
     * 员工 ID
     */
    private Long employeeId;

    /**
     * 员工编码
     */
    private String employeeCode;

    /**
     * 员工姓名
     */
    private String employeeName;

    /**
     * 报工数量
     */
    private BigDecimal quantity;

    /**
     * 合格品数量
     */
    private BigDecimal quantityQualified;

    /**
     * 不良品数量
     */
    private BigDecimal quantityUnqualified;

    /**
     * 待检品数量
     */
    private BigDecimal quantityPending;

    /**
     * 报废数量
     */
    private BigDecimal quantityScrap;

    /**
     * 报工时间
     */
    private Date feedbackTime;

    /**
     * 状态：SUBMITTED-已提交，APPROVED-已审核，REJECTED-已驳回
     */
    private String status;

    /**
     * 备注
     */
    private String remark;
}
