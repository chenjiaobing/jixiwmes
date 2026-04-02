package com.base.modules.mes.pro.domain;

import java.math.BigDecimal;
import com.base.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 生产报工记录实体
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProReport extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 报工 ID */
    private Long reportId;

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

    /** 工作中心 ID */
    private Long workcenterId;

    /** 设备 ID */
    private Long machineId;

    /** 设备编码 */
    private String machineCode;

    /** 员工 ID */
    private Long employeeId;

    /** 员工姓名 */
    private String employeeName;

    /** 报工类型 */
    private String reportType;

    /** 合格数量 */
    private BigDecimal goodQty;

    /** 不合格数量 */
    private BigDecimal rejectQty;

    /** 报废数量 */
    private BigDecimal scrapQty;

    /** 实际工时 (分钟) */
    private BigDecimal actualTime;

    /** 报工日期 */
    private String reportDate;

    /** 备注 */
    private String remark;

    /** 启用状态 */
    private String enableFlag;
}
