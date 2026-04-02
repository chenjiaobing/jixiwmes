package com.base.modules.mes.eam.domain;

import java.math.BigDecimal;
import com.base.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 设备档案实体
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EamMachine extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 设备 ID */
    private Long machineId;

    /** 设备编码 */
    private String machineCode;

    /** 设备名称 */
    private String machineName;

    /** 设备型号 */
    private String machineModel;

    /** 设备类型 */
    private String machineType;

    /** 工作中心 ID */
    private Long workcenterId;

    /** 工作中心名称 */
    private String workcenterName;

    /** 设备状态 */
    private String status;

    /** 供应商 */
    private String supplier;

    /** 购买日期 */
    private String purchaseDate;

    /** 启用日期 */
    private String installDate;

    /** 原值 (元) */
    private BigDecimal originalValue;

    /** 折旧年限 */
    private Integer depreciationYears;

    /** 位置 */
    private String location;

    /** 负责人 ID */
    private Long ownerId;

    /** 负责人姓名 */
    private String ownerName;

    /** 联系电话 */
    private String contactPhone;

    /** 备注 */
    private String remark;

    /** 启用状态 */
    private String enableFlag;
}
