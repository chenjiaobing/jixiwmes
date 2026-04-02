package com.base.modules.mes.pro.domain;

import java.math.BigDecimal;
import com.base.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 生产工单工序任务实体
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProTask extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 任务 ID */
    private Long taskId;

    /** 工单 ID */
    private Long workorderId;

    /** 工单编码 */
    private String workorderCode;

    /** 工序 ID */
    private Long routeProcessId;

    /** 工序号 */
    private Integer processSeq;

    /** 工序名称 */
    private String processName;

    /** 工作中心 ID */
    private Long workcenterId;

    /** 工作中心名称 */
    private String workcenterName;

    /** 计划数量 */
    private BigDecimal planQty;

    /** 完成数量 */
    private BigDecimal completedQty;

    /** 不合格数量 */
    private BigDecimal rejectQty;

    /** 标准工时 (分钟) */
    private BigDecimal stdTime;

    /** 实际工时 */
    private BigDecimal actualTime;

    /** 开始日期 */
    private String startDate;

    /** 结束日期 */
    private String endDate;

    /** 任务状态 */
    private String status;

    /** 备注 */
    private String remark;

    /** 启用状态 */
    private String enableFlag;
}
