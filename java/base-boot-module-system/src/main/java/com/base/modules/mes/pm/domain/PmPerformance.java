package com.base.modules.mes.pm.domain;

import java.math.BigDecimal;
import com.base.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 员工绩效统计实体
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PmPerformance extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 绩效 ID */
    private Long performanceId;

    /** 员工 ID */
    private Long employeeId;

    /** 员工姓名 */
    private String employeeName;

    /** 部门 ID */
    private Long deptId;

    /** 部门名称 */
    private String deptName;

    /** 统计周期 */
    private String period;

    /** 周期类型 */
    private String periodType;

    /** 工单数量 */
    private Integer workorderCount;

    /** 任务数量 */
    private Integer taskCount;

    /** 报工次数 */
    private Integer reportCount;

    /** 合格数量 */
    private BigDecimal goodQty;

    /** 不合格数量 */
    private BigDecimal rejectQty;

    /** 合格率 (%) */
    private BigDecimal passRate;

    /** 实际工时 (分钟) */
    private BigDecimal actualTime;

    /** 标准工时 (分钟) */
    private BigDecimal stdTime;

    /** 工时效率 (%) */
    private BigDecimal efficiency;

    /** 绩效得分 */
    private BigDecimal score;

    /** 绩效等级 */
    private String grade;

    /** 绩效奖金 */
    private BigDecimal bonus;

    /** 备注 */
    private String remark;

    /** 启用状态 */
    private String enableFlag;
}
