package com.base.modules.mes.service;

import com.base.modules.mes.domain.EquipmentMaintenance;

import java.util.List;
import java.util.Map;

/**
 * 设备维护服务接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface IEquipmentMaintenanceService {
    
    /**
     * 创建维护工单
     */
    Map<String, Object> createMaintenanceWorkOrder(EquipmentMaintenance maintenance);
    
    /**
     * 执行维护作业
     */
    Map<String, Object> performMaintenance(Long maintenanceId, EquipmentMaintenance maintenanceData);
    
    /**
     * 完成维护并验收
     */
    Map<String, Object> completeAndApprove(Long maintenanceId, String result, String remark);
    
    /**
     * 获取维护记录详情
     */
    EquipmentMaintenance getMaintenanceDetail(Long maintenanceId);
    
    /**
     * 获取待执行维护列表
     */
    List<EquipmentMaintenance> getPendingMaintenance(Long equipmentId);
    
    /**
     * 维护成本统计
     */
    Map<String, Object> maintenanceCostAnalysis(String startDate, String endDate, Long equipmentId);
    
    /**
     * 设备停机分析
     */
    Map<String, Object> equipmentDowntimeAnalysis(String startDate, String endDate);
    
    /**
     * 预防性维护计划生成
     */
    Map<String, Object> generatePreventiveMaintenancePlan(Long equipmentId, Integer months);
}
