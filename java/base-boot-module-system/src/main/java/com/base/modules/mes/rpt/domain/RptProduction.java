package com.base.modules.mes.rpt.domain;

import java.math.BigDecimal;
import com.base.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 生产统计报表实体
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RptProduction extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 统计 ID */
    private Long statId;

    /** 统计日期 */
    private String statDate;

    /** 统计周期 */
    private String period;

    /** 周期类型 */
    private String periodType;

    /** 部门 ID */
    private Long deptId;

    /** 部门名称 */
    private String deptName;

    /** 工作中心 ID */
    private Long workcenterId;

    /** 工作中心名称 */
    private String workcenterName;

    /** 工单数量 */
    private Integer workorderCount;

    /** 计划数量 */
    private BigDecimal planQty;

    /** 完成数量 */
    private BigDecimal completedQty;

    /** 不合格数量 */
    private BigDecimal rejectQty;

    /** 合格率 (%) */
    private BigDecimal passRate;

    /** 计划工时 (分钟) */
    private BigDecimal planTime;

    /** 实际工时 (分钟) */
    private BigDecimal actualTime;

    /** 工时效率 (%) */
    private BigDecimal efficiency;

    /** 设备台时 */
    private BigDecimal machineHours;

    /** 人工工时 */
    private BigDecimal laborHours;

    /** 完工率 (%) */
    private BigDecimal completionRate;

    /** 备注 */
    private String remark;

    /** 启用状态 */
    private String enableFlag;
}
