package com.base.modules.mes.eam.domain;

import java.math.BigDecimal;
import com.base.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备运行记录实体
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EamMachineRun extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 运行 ID */
    private Long runId;

    /** 设备 ID */
    private Long machineId;

    /** 设备编码 */
    private String machineCode;

    /** 设备名称 */
    private String machineName;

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

    /** 开始时间 */
    private String startTime;

    /** 结束时间 */
    private String endTime;

    /** 运行时长 (分钟) */
    private BigDecimal runTime;

    /** 停机时长 (分钟) */
    private BigDecimal downTime;

    /** 停机原因 */
    private String downReason;

    /** 运行状态 */
    private String runStatus;

    /** 操作员 ID */
    private Long operatorId;

    /** 操作员姓名 */
    private String operatorName;

    /** 备注 */
    private String remark;

    /** 启用状态 */
    private String enableFlag;
}
