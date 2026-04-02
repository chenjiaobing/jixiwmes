package com.base.modules.mes.pm.domain;

import java.math.BigDecimal;
import com.base.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 员工绩效实体
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PmEmployee extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 员工 ID */
    private Long employeeId;

    /** 员工编号 */
    private String employeeCode;

    /** 员工姓名 */
    private String employeeName;

    /** 部门 ID */
    private Long deptId;

    /** 部门名称 */
    private String deptName;

    /** 岗位 */
    private String position;

    /** 工种 */
    private String jobType;

    /** 入职日期 */
    private String hireDate;

    /** 转正日期 */
    private String regularDate;

    /** 离职日期 */
    private String leaveDate;

    /** 在职状态 */
    private String status;

    /** 技能等级 */
    private String skillLevel;

    /** 联系电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 备注 */
    private String remark;

    /** 启用状态 */
    private String enableFlag;
}
