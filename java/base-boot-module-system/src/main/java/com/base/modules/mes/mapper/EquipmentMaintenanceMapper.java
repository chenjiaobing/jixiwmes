package com.base.modules.mes.mapper;

import com.base.modules.mes.domain.EquipmentMaintenance;

import java.util.List;
import java.util.Map;

/**
 * 设备维护 Mapper 接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface EquipmentMaintenanceMapper {
    
    /**
     * 查询维护记录
     */
    EquipmentMaintenance selectEquipmentMaintenanceById(Long maintenanceId);
    
    /**
     * 查询维护记录列表
     */
    List<EquipmentMaintenance> selectEquipmentMaintenanceList(Map<String, Object> params);
    
    /**
     * 插入维护记录
     */
    int insertEquipmentMaintenance(EquipmentMaintenance equipmentMaintenance);
    
    /**
     * 更新维护记录
     */
    int updateEquipmentMaintenance(EquipmentMaintenance equipmentMaintenance);
    
    /**
     * 删除维护记录
     */
    int deleteEquipmentMaintenanceById(Long maintenanceId);
    
    /**
     * 统计维护成本
     */
    Map<String, Object> calculateMaintenanceCostStats(Map<String, Object> params);
}
