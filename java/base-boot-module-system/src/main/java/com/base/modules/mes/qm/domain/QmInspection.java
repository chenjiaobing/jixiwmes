package com.base.modules.mes.qm.domain;

import java.math.BigDecimal;
import com.base.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 质量检验记录实体
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class QmInspection extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 检验 ID */
    private Long inspectionId;

    /** 工单 ID */
    private Long workorderId;

    /** 工单编码 */
    private String workorderCode;

    /** 任务 ID */
    private Long taskId;

    /** 工序 ID */
    private Long routeProcessId;

    /** 工序号 */
    private Integer processSeq;

    /** 工序名称 */
    private String processName;

    /** 报工 ID */
    private Long reportId;

    /** 检验类型 */
    private String inspectionType;

    /** 检验项目 */
    private String inspectionItem;

    /** 检验标准 */
    private String inspectionStandard;

    /** 检验数量 */
    private BigDecimal inspectionQty;

    /** 合格数量 */
    private BigDecimal qualifiedQty;

    /** 不合格数量 */
    private BigDecimal unqualifiedQty;

    /** 检验结果 */
    private String inspectionResult;

    /** 缺陷代码 */
    private String defectCode;

    /** 缺陷描述 */
    private String defectDesc;

    /** 检验员 ID */
    private Long inspectorId;

    /** 检验员姓名 */
    private String inspectorName;

    /** 检验日期 */
    private String inspectionDate;

    /** 备注 */
    private String remark;

    /** 启用状态 */
    private String enableFlag;
}
