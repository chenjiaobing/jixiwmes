package com.base.modules.mes.domain;

import com.base.common.core.domain.BaseEntity;
import lombok.Data;

import java.util.Date;

/**
 * 设备维护记录
 * 
 * @author MES
 * @date 2026-03-28
 */
@Data
public class EquipmentMaintenance extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 维护记录 ID
     */
    private Long maintenanceId;
    
    /**
     * 维护单号
     */
    private String maintenanceCode;
    
    /**
     * 设备 ID
     */
    private Long equipmentId;
    
    /**
     * 设备编码
     */
    private String equipmentCode;
    
    /**
     * 设备名称
     */
    private String equipmentName;
    
    /**
     * 维护类型（日常保养/定期保养/故障维修/预防性维护）
     */
    private String maintenanceType;
    
    /**
     * 维护级别（小修/中修/大修）
     */
    private String maintenanceLevel;
    
    /**
     * 计划开始时间
     */
    private Date planStartTime;
    
    /**
     * 计划结束时间
     */
    private Date planEndTime;
    
    /**
     * 实际开始时间
     */
    private Date actualStartTime;
    
    /**
     * 实际结束时间
     */
    private Date actualEndTime;
    
    /**
     * 维护人员 ID
     */
    private Long maintainerId;
    
    /**
     * 维护人员姓名
     */
    private String maintainerName;
    
    /**
     * 维护内容描述
     */
    private String maintenanceContent;
    
    /**
     * 故障现象描述
     */
    private String faultDescription;
    
    /**
     * 故障原因分析
     */
    private String faultReason;
    
    /**
     * 更换配件清单
     */
    private String partsReplaced;
    
    /**
     * 维护结果（成功/失败/部分完成）
     */
    private String maintenanceResult;
    
    /**
     * 停机时长（小时）
     */
    private Double downtimeHours;
    
    /**
     * 维护成本
     */
    private Double maintenanceCost;
    
    /**
     * 状态（0 待执行 1 进行中 2 已完成 3 已验收）
     */
    private Integer status;
    
    /**
     * 验收人 ID
     */
    private Long approverId;
    
    /**
     * 验收人姓名
     */
    private String approverName;
    
    /**
     * 验收日期
     */
    private Date approvalDate;
    
    /**
     * 验收意见
     */
    private String approvalRemark;
}
