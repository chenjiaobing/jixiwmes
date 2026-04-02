package com.base.modules.mes.service.impl;

import com.base.modules.mes.domain.EquipmentMaintenance;
import com.base.modules.mes.mapper.EquipmentMaintenanceMapper;
import com.base.modules.mes.service.IEquipmentMaintenanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 设备维护服务实现
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Service
public class EquipmentMaintenanceServiceImpl implements IEquipmentMaintenanceService {
    
    
    private EquipmentMaintenanceMapper equipmentMaintenanceMapper;
    
    /**
     * 创建维护工单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createMaintenanceWorkOrder(EquipmentMaintenance maintenance) {
        log.info("开始创建维护工单，设备：{}", maintenance.getEquipmentCode());
        
        try {
            // 1. 生成维护单号
            String maintenanceCode = generateMaintenanceCode();
            maintenance.setMaintenanceCode(maintenanceCode);
            
            // 2. 设置默认状态
            maintenance.setStatus(0); // 待执行
            
            // 3. 保存到数据库
            equipmentMaintenanceMapper.insertEquipmentMaintenance(maintenance);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "维护工单创建成功");
            result.put("maintenanceId", maintenance.getMaintenanceId());
            result.put("maintenanceCode", maintenanceCode);
            
            return result;
            
        } catch (Exception e) {
            log.error("创建维护工单失败", e);
            throw new RuntimeException("创建维护工单失败：" + e.getMessage());
        }
    }
    
    /**
     * 执行维护作业
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> performMaintenance(Long maintenanceId, EquipmentMaintenance maintenanceData) {
        log.info("开始执行维护作业，维护 ID: {}", maintenanceId);
        
        try {
            // 1. 查询原维护记录
            EquipmentMaintenance original = equipmentMaintenanceMapper.selectEquipmentMaintenanceById(maintenanceId);
            if (original == null) {
                throw new RuntimeException("维护记录不存在");
            }
            
            // 2. 更新维护数据
            original.setMaintenanceContent(maintenanceData.getMaintenanceContent());
            original.setFaultDescription(maintenanceData.getFaultDescription());
            original.setFaultReason(maintenanceData.getFaultReason());
            original.setPartsReplaced(maintenanceData.getPartsReplaced());
            original.setMaintainerId(maintenanceData.getMaintainerId());
            original.setMaintainerName(maintenanceData.getMaintainerName());
            original.setActualStartTime(new Date());
            
            // 3. 更新状态
            original.setStatus(1); // 进行中
            
            // 4. 保存更新
            equipmentMaintenanceMapper.updateEquipmentMaintenance(original);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "维护作业已开始");
            result.put("maintenanceId", maintenanceId);
            
            return result;
            
        } catch (Exception e) {
            log.error("执行维护作业失败", e);
            throw new RuntimeException("执行维护作业失败：" + e.getMessage());
        }
    }
    
    /**
     * 完成维护并验收
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> completeAndApprove(Long maintenanceId, String result, String remark) {
        log.info("完成维护并验收，维护 ID: {}", maintenanceId);
        
        try {
            EquipmentMaintenance maintenance = equipmentMaintenanceMapper.selectEquipmentMaintenanceById(maintenanceId);
            if (maintenance == null) {
                throw new RuntimeException("维护记录不存在");
            }
            
            if (maintenance.getStatus() != 1) {
                throw new RuntimeException("维护作业未执行，不能验收");
            }
            
            // 计算停机时长
            if (maintenance.getActualStartTime() != null) {
                Date actualEndTime = new Date();
                long downtimeMillis = actualEndTime.getTime() - maintenance.getActualStartTime().getTime();
                double downtimeHours = downtimeMillis / (1000.0 * 60 * 60); // 转换为小时
                maintenance.setDowntimeHours(downtimeHours);
                maintenance.setActualEndTime(actualEndTime);
            }
            
            // 更新验收信息
            maintenance.setMaintenanceResult(result);
            maintenance.setApprovalRemark(remark);
            maintenance.setStatus(2); // 已完成
            
            equipmentMaintenanceMapper.updateEquipmentMaintenance(maintenance);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "维护完成并验收通过");
            response.put("downtimeHours", maintenance.getDowntimeHours());
            
            return response;
            
        } catch (Exception e) {
            log.error("维护验收失败", e);
            throw new RuntimeException("维护验收失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取维护记录详情
     */
    @Override
    public EquipmentMaintenance getMaintenanceDetail(Long maintenanceId) {
        return equipmentMaintenanceMapper.selectEquipmentMaintenanceById(maintenanceId);
    }
    
    /**
     * 获取待执行维护列表
     */
    @Override
    public List<EquipmentMaintenance> getPendingMaintenance(Long equipmentId) {
        Map<String, Object> params = new HashMap<>();
        params.put("equipmentId", equipmentId);
        params.put("status", 0); // 待执行
        
        return equipmentMaintenanceMapper.selectEquipmentMaintenanceList(params);
    }
    
    /**
     * 维护成本统计
     */
    @Override
    public Map<String, Object> maintenanceCostAnalysis(String startDate, String endDate, Long equipmentId) {
        log.info("开始维护成本统计，时间范围：{} - {}", startDate, endDate);
        
        Map<String, Object> params = new HashMap<>();
        params.put("startDate", startDate);
        params.put("endDate", endDate);
        params.put("equipmentId", equipmentId);
        
        // 查询统计数据
        Map<String, Object> costStats = equipmentMaintenanceMapper.calculateMaintenanceCostStats(params);
        
        // 补充分析指标
        List<EquipmentMaintenance> maintenances = equipmentMaintenanceMapper.selectEquipmentMaintenanceList(params);
        
        int totalMaintenanceCount = maintenances.size();
        int preventiveCount = 0;
        int correctiveCount = 0;
        double totalCost = 0;
        double totalDowntime = 0;
        
        for (EquipmentMaintenance m : maintenances) {
            if (m.getMaintenanceCost() != null) {
                totalCost += m.getMaintenanceCost();
            }
            if (m.getDowntimeHours() != null) {
                totalDowntime += m.getDowntimeHours();
            }
            if ("预防性维护".equals(m.getMaintenanceType())) {
                preventiveCount++;
            } else if ("故障维修".equals(m.getMaintenanceType())) {
                correctiveCount++;
            }
        }
        
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("totalMaintenanceCount", totalMaintenanceCount);
        analysis.put("preventiveCount", preventiveCount);
        analysis.put("correctiveCount", correctiveCount);
        analysis.put("totalCost", totalCost);
        analysis.put("totalDowntime", totalDowntime);
        analysis.put("avgCostPerMaintenance", totalMaintenanceCount > 0 ? totalCost / totalMaintenanceCount : 0);
        analysis.put("avgDowntimePerMaintenance", totalMaintenanceCount > 0 ? totalDowntime / totalMaintenanceCount : 0);
        
        return analysis;
    }
    
    /**
     * 设备停机分析
     */
    @Override
    public Map<String, Object> equipmentDowntimeAnalysis(String startDate, String endDate) {
        log.info("开始设备停机分析，时间范围：{} - {}", startDate, endDate);
        
        Map<String, Object> params = new HashMap<>();
        params.put("startDate", startDate);
        params.put("endDate", endDate);
        
        List<EquipmentMaintenance> maintenances = equipmentMaintenanceMapper.selectEquipmentMaintenanceList(params);
        
        // 按设备分组统计
        Map<Long, Double> downtimeByEquipment = new HashMap<>();
        Map<Long, Integer> countByEquipment = new HashMap<>();
        
        for (EquipmentMaintenance m : maintenances) {
            if (m.getEquipmentId() != null && m.getDowntimeHours() != null) {
                downtimeByEquipment.merge(m.getEquipmentId(), m.getDowntimeHours(), Double::sum);
                countByEquipment.merge(m.getEquipmentId(), 1, Integer::sum);
            }
        }
        
        // 找出停机时间最长的设备 TOP 5
        List<Map.Entry<Long, Double>> topDowntimeEquipments = new ArrayList<>(downtimeByEquipment.entrySet());
        topDowntimeEquipments.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("totalDowntime", downtimeByEquipment.values().stream().mapToDouble(Double::doubleValue).sum());
        analysis.put("totalMaintenanceCount", maintenances.size());
        analysis.put("topDowntimeEquipments", topDowntimeEquipments.subList(0, Math.min(5, topDowntimeEquipments.size())));
        analysis.put("avgDowntimePerEvent", downtimeByEquipment.isEmpty() ? 0 : 
            downtimeByEquipment.values().stream().mapToDouble(Double::doubleValue).average().orElse(0));
        
        return analysis;
    }
    
    /**
     * 预防性维护计划生成
     */
    @Override
    public Map<String, Object> generatePreventiveMaintenancePlan(Long equipmentId, Integer months) {
        log.info("生成预防性维护计划，设备 ID: {}, 月数：{}", equipmentId, months);
        
        // TODO: 基于设备历史维护记录和制造商建议生成计划
        // 这里提供框架实现
        
        List<Map<String, Object>> planItems = new ArrayList<>();
        
        Calendar calendar = Calendar.getInstance();
        for (int i = 0; i < months; i++) {
            calendar.add(Calendar.MONTH, 1);
            
            Map<String, Object> planItem = new HashMap<>();
            planItem.put("planMonth", calendar.get(Calendar.YEAR) + "-" + (calendar.get(Calendar.MONTH) + 1));
            planItem.put("equipmentId", equipmentId);
            planItem.put("maintenanceType", "定期保养");
            planItem.put("priority", "MEDIUM");
            planItem.put("estimatedCost", 1000.0);
            planItem.put("estimatedDowntime", 4.0); // 小时
            
            planItems.add(planItem);
        }
        
        Map<String, Object> plan = new HashMap<>();
        plan.put("success", true);
        plan.put("message", "预防性维护计划生成成功");
        plan.put("planItems", planItems);
        plan.put("totalEstimatedCost", planItems.stream().mapToDouble(p -> (Double)p.get("estimatedCost")).sum());
        plan.put("totalEstimatedDowntime", planItems.stream().mapToDouble(p -> (Double)p.get("estimatedDowntime")).sum());
        
        return plan;
    }
    
    /**
     * 生成维护单号
     */
    private String generateMaintenanceCode() {
        String prefix = "EM";
        String dateStr = new java.text.SimpleDateFormat("yyyyMMdd").format(new Date());
        String randomStr = String.format("%04d", new Random().nextInt(10000));
        return prefix + dateStr + randomStr;
    }
}
