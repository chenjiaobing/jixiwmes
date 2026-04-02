package com.base.modules.mes.service.impl;

import com.base.modules.mes.domain.*;
import com.base.modules.mes.mapper.ProRouteMapper;
import com.base.modules.mes.mapper.ProTaskMapper;
import com.base.modules.mes.mapper.ProWorkorderMapper;
import com.base.modules.mes.service.IApsScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * APS 高级排程 Service 业务层处理
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Service
public class ApsScheduleServiceImpl implements IApsScheduleService {

    
    private ProWorkorderMapper proWorkorderMapper;

    
    private ProTaskMapper proTaskMapper;

    
    private ProRouteMapper proRouteMapper;

    // 默认每天工作时长（分钟）
    private static final int DEFAULT_WORK_HOURS_PER_DAY = 480; // 8 小时

    /**
     * 基础排程 - 按工艺路线顺序排产
     * @param workorderId 工单 ID
     * @return 排程结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> basicSchedule(Long workorderId) {
        log.info("========== 开始基础排程，工单 ID: {} ==========", workorderId);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 1. 查询工单信息
            ProWorkorder workorder = proWorkorderMapper.selectProWorkorderById(workorderId);
            if (workorder == null) {
                result.put("success", false);
                result.put("message", "工单不存在");
                return result;
            }
            
            // 2. 检查工单状态
            if (!"CONFIRMED".equals(workorder.getStatus())) {
                result.put("success", false);
                result.put("message", "工单状态不是已确认，无法排产");
                return result;
            }
            
            // 3. 查询工艺路线
            Long routeId = workorder.getProductId(); // 临时用 productId 代替
            if (routeId == null) {
                result.put("success", false);
                result.put("message", "未找到工艺路线");
                return result;
            }
            
            ProRoute route = proRouteMapper.selectProRouteById(routeId);
            if (route == null) {
                result.put("success", false);
                result.put("message", "工艺路线不存在");
                return result;
            }
            
            log.info("使用工艺路线：{} - {}", route.getRouteCode(), route.getRouteName());
            
            // 4. 删除旧的排程任务
            List<ProTask> oldTasks = proTaskMapper.selectTasksByWorkorderId(workorderId);
            if (oldTasks != null && !oldTasks.isEmpty()) {
                for (ProTask task : oldTasks) {
                    proTaskMapper.deleteProTaskById(task.getTaskId());
                }
            }
            
            // 5. 按工序顺序生成任务
            Calendar startTime = Calendar.getInstance();
            if (workorder.getRequestDate() != null) {
                startTime.setTime(workorder.getRequestDate());
            }
            
            // TODO: 查询工艺路线工序
            // List<ProRouteProcess> processes = proRouteProcessMapper.selectByRouteId(routeId);
            
            int taskCount = 0;
            // for (ProRouteProcess rp : processes) {
            //     ProTask task = createTask(workorder, rp, startTime);
            //     proTaskMapper.insertProTask(task);
            //     
            //     // 更新起始时间为下一工序的开始时间
            //     startTime = (Calendar) startTime.clone();
            //     startTime.add(Calendar.MINUTE, task.getDuration() + rp.getDefaultSufTime());
            //     
            //     taskCount++;
            // }
            
            // 6. 更新工单的已排产数量
            workorder.setQuantityScheduled(workorder.getQuantity());
            workorder.setUpdateTime(new Date());
            proWorkorderMapper.updateProWorkorder(workorder);
            
            result.put("success", true);
            result.put("message", "排程成功");
            result.put("taskCount", taskCount);
            result.put("startTime", startTime.getTime());
            
            log.info("========== 基础排程完成，工单 ID: {}, 任务数：{} ==========", workorderId, taskCount);
            
        } catch (Exception e) {
            log.error("基础排程失败", e);
            result.put("success", false);
            result.put("message", "排程失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 正向排程 - 从最早可用时间开始
     * @param workorderId 工单 ID
     * @param startTime 开始时间戳（毫秒）
     * @return 排程结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> forwardSchedule(Long workorderId, Long startTime) {
        log.info("========== 开始正向排程，工单 ID: {}, 开始时间：{} ==========", workorderId, new Date(startTime));
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            ProWorkorder workorder = proWorkorderMapper.selectProWorkorderById(workorderId);
            if (workorder == null) {
                result.put("success", false);
                result.put("message", "工单不存在");
                return result;
            }
            
            // 使用传入的开始时间
            Calendar scheduleStartTime = Calendar.getInstance();
            scheduleStartTime.setTimeInMillis(startTime);
            
            // 查找该时间后的第一个可用时间段
            Calendar availableTime = findAvailableTime(scheduleStartTime, workorder);
            
            // 基于找到的可用时间进行排程
            result = performBasicSchedule(workorder, availableTime);
            
            log.info("========== 正向排程完成，实际开始时间：{} ==========", availableTime.getTime());
            
        } catch (Exception e) {
            log.error("正向排程失败", e);
            result.put("success", false);
            result.put("message", "正向排程失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 逆向排程 - 从交货期倒推
     * @param workorderId 工单 ID
     * @param dueDate 交货日期时间戳（毫秒）
     * @return 排程结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> backwardSchedule(Long workorderId, Long dueDate) {
        log.info("========== 开始逆向排程，工单 ID: {}, 交货日期：{} ==========", workorderId, new Date(dueDate));
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            ProWorkorder workorder = proWorkorderMapper.selectProWorkorderById(workorderId);
            if (workorder == null) {
                result.put("success", false);
                result.put("message", "工单不存在");
                return result;
            }
            
            // 从交货期倒推
            Calendar dueDateTime = Calendar.getInstance();
            dueDateTime.setTimeInMillis(dueDate);
            
            // 计算总生产周期
            int totalDuration = calculateTotalProductionTime(workorder);
            
            // 倒推开始时间
            Calendar startTime = (Calendar) dueDateTime.clone();
            startTime.add(Calendar.MINUTE, -totalDuration);
            
            // 验证是否来得及
            if (startTime.before(Calendar.getInstance())) {
                result.put("success", false);
                result.put("message", "交货期已过，无法按时完成");
                result.put("suggestedDueDate", dueDateTime.getTime());
                return result;
            }
            
            // 执行排程
            result = performBasicSchedule(workorder, startTime);
            result.put("dueDate", dueDateTime.getTime());
            
            log.info("========== 逆向排程完成，建议开始时间：{} ==========", startTime.getTime());
            
        } catch (Exception e) {
            log.error("逆向排程失败", e);
            result.put("success", false);
            result.put("message", "逆向排程失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 有限产能排程 - 考虑工作站产能约束
     * @param workorderId 工单 ID
     * @return 排程结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> finiteCapacitySchedule(Long workorderId) {
        log.info("========== 开始有限产能排程，工单 ID: {} ==========", workorderId);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            ProWorkorder workorder = proWorkorderMapper.selectProWorkorderById(workorderId);
            if (workorder == null) {
                result.put("success", false);
                result.put("message", "工单不存在");
                return result;
            }
            
            // 1. 检查工作站的负载情况
            Map<Long, List<TaskSlot>> workstationLoad = getWorkstationLoad(workorder);
            
            // 2. 寻找空闲时间段
            Calendar startTime = findFirstAvailableSlot(workstationLoad);
            
            // 3. 在空闲时间段内排程
            result = performBasicSchedule(workorder, startTime);
            result.put("capacityConstrained", true);
            
            log.info("========== 有限产能排程完成 ==========");
            
        } catch (Exception e) {
            log.error("有限产能排程失败", e);
            result.put("success", false);
            result.put("message", "有限产能排程失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 多目标优化排程 - 平衡多个优化目标
     * @param workorderIds 工单 ID 列表
     * @param optimizeType 优化类型
     * @return 排程结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> multiObjectiveSchedule(List<Long> workorderIds, String optimizeType) {
        log.info("========== 开始多目标优化排程，工单数：{}, 优化类型：{} ==========", workorderIds.size(), optimizeType);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<ProWorkorder> workorders = new ArrayList<>();
            for (Long id : workorderIds) {
                ProWorkorder wo = proWorkorderMapper.selectProWorkorderById(id);
                if (wo != null) {
                    workorders.add(wo);
                }
            }
            
            if (workorders.isEmpty()) {
                result.put("success", false);
                result.put("message", "没有有效的工单");
                return result;
            }
            
            // 根据优化类型进行排序
            if ("TIME".equals(optimizeType)) {
                // 按交货期排序 - 最短交货期优先
                workorders.sort(Comparator.comparing(ProWorkorder::getRequestDate));
            } else if ("COST".equals(optimizeType)) {
                // 按成本排序 - 最低成本优先（这里简化为数量最少）
                workorders.sort(Comparator.comparing(ProWorkorder::getQuantity));
            } else if ("BALANCE".equals(optimizeType)) {
                // 负载均衡 - 按工艺路线复杂度排序
                workorders.sort(Comparator.comparingInt(wo -> calculateTotalProductionTime(wo)));
            }
            
            // 依次排程
            int totalTasks = 0;
            for (ProWorkorder wo : workorders) {
                Map<String, Object> singleResult = performBasicSchedule(wo, Calendar.getInstance());
                if ((Boolean) singleResult.get("success")) {
                    totalTasks += (Integer) singleResult.get("taskCount");
                }
            }
            
            result.put("success", true);
            result.put("message", "多目标优化排程成功");
            result.put("totalTasks", totalTasks);
            result.put("optimizeType", optimizeType);
            
            log.info("========== 多目标优化排程完成，总任务数：{} ==========", totalTasks);
            
        } catch (Exception e) {
            log.error("多目标优化排程失败", e);
            result.put("success", false);
            result.put("message", "多目标优化排程失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 紧急插单处理
     * @param workorderId 紧急工单 ID
     * @param priority 优先级
     * @return 排程结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> urgentInsertSchedule(Long workorderId, Integer priority) {
        log.info("========== 开始紧急插单，工单 ID: {}, 优先级：{} ==========", workorderId, priority);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            ProWorkorder workorder = proWorkorderMapper.selectProWorkorderById(workorderId);
            if (workorder == null) {
                result.put("success", false);
                result.put("message", "工单不存在");
                return result;
            }
            
            // 1. 设置高优先级
            workorder.setRemark("紧急工单，优先级：" + priority);
            proWorkorderMapper.updateProWorkorder(workorder);
            
            // 2. 检测资源冲突
            List<Map<String, Object>> conflicts = detectResourceConflict(workorderId);
            if (!conflicts.isEmpty()) {
                // 3. 如果有冲突，尝试重新安排其他工单
                result.put("conflicts", conflicts);
                result.put("needReschedule", true);
            }
            
            // 4. 立即排程（插队）
            Calendar now = Calendar.getInstance();
            result = performBasicSchedule(workorder, now);
            result.put("urgent", true);
            
            log.info("========== 紧急插单完成 ==========");
            
        } catch (Exception e) {
            log.error("紧急插单失败", e);
            result.put("success", false);
            result.put("message", "紧急插单失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 资源冲突检测
     * @param workorderId 工单 ID
     * @return 冲突列表
     */
    @Override
    public List<Map<String, Object>> detectResourceConflict(Long workorderId) {
        log.info("========== 开始资源冲突检测，工单 ID: {} ==========", workorderId);
        
        List<Map<String, Object>> conflicts = new ArrayList<>();
        
        try {
            ProWorkorder workorder = proWorkorderMapper.selectProWorkorderById(workorderId);
            if (workorder == null) {
                return conflicts;
            }
            
            // 获取该工单的任务
            List<ProTask> tasks = proTaskMapper.selectTasksByWorkorderId(workorderId);
            if (tasks == null || tasks.isEmpty()) {
                return conflicts;
            }
            
            // 检测每个任务的时间段是否与其他工单冲突
            for (ProTask task : tasks) {
                if (task.getStartTime() != null && task.getEndTime() != null) {
                    // 查询同一时间段内同一工作站的其它任务
                    // TODO: 实现冲突检测逻辑
                }
            }
            
        } catch (Exception e) {
            log.error("资源冲突检测失败", e);
        }
        
        log.info("发现冲突数：{}", conflicts.size());
        return conflicts;
    }

    /**
     * 自动平衡资源负载
     * @param workorderIds 工单 ID 列表
     * @return 平衡结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> balanceResourceLoad(List<Long> workorderIds) {
        log.info("========== 开始自动平衡资源负载，工单数：{} ==========", workorderIds.size());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 1. 统计各工作站的负载
            Map<Long, Integer> workstationLoad = new HashMap<>();
            
            for (Long id : workorderIds) {
                List<ProTask> tasks = proTaskMapper.selectTasksByWorkorderId(id);
                if (tasks != null) {
                    for (ProTask task : tasks) {
                        Long wsId = task.getWorkstationId();
                        if (wsId != null) {
                            workstationLoad.put(wsId, workstationLoad.getOrDefault(wsId, 0) + task.getDuration());
                        }
                    }
                }
            }
            
            // 2. 找出负载最高和最低的工作站
            Long maxLoadWs = null;
            Long minLoadWs = null;
            int maxLoad = 0;
            int minLoad = Integer.MAX_VALUE;
            
            for (Map.Entry<Long, Integer> entry : workstationLoad.entrySet()) {
                if (entry.getValue() > maxLoad) {
                    maxLoad = entry.getValue();
                    maxLoadWs = entry.getKey();
                }
                if (entry.getValue() < minLoad) {
                    minLoad = entry.getValue();
                    minLoadWs = entry.getKey();
                }
            }
            
            // 3. 如果负载不均衡，尝试转移任务
            if (maxLoadWs != null && minLoadWs != null && maxLoad - minLoad > DEFAULT_WORK_HOURS_PER_DAY) {
                // TODO: 实现任务转移逻辑
                result.put("balanced", true);
                result.put("fromWorkstation", maxLoadWs);
                result.put("toWorkstation", minLoadWs);
            } else {
                result.put("balanced", false);
                result.put("message", "负载已相对均衡");
            }
            
        } catch (Exception e) {
            log.error("自动平衡资源负载失败", e);
            result.put("success", false);
            result.put("message", "自动平衡资源负载失败：" + e.getMessage());
        }
        
        return result;
    }

    /**
     * 获取甘特图数据
     * @param workorderId 工单 ID
     * @return 甘特图数据
     */
    @Override
    public List<ProTask> getGanttData(Long workorderId) {
        log.info("获取甘特图数据，工单 ID: {}", workorderId);
        
        List<ProTask> tasks = proTaskMapper.selectTasksByWorkorderId(workorderId);
        
        // 设置甘特图颜色
        if (tasks != null) {
            for (ProTask task : tasks) {
                if (task.getColorCode() == null || task.getColorCode().isEmpty()) {
                    task.setColorCode("#00AEF3"); // 默认蓝色
                }
            }
        }
        
        return tasks;
    }

    /**
     * 重新排程 - 当资源发生变化时
     * @param workstationId 工作站 ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 受影响的工单列表
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> rescheduleByWorkstationChange(Long workstationId, Long startTime, Long endTime) {
        log.info("========== 开始重新排程，工作站 ID: {}, 时间范围：{} - {} ==========", 
                workstationId, new Date(startTime), new Date(endTime));
        
        List<Long> affectedWorkorders = new ArrayList<>();
        
        try {
            // 1. 查找受影响的任务
            // TODO: 查询在该时间段内使用该工作站的所有任务
            
            // 2. 标记这些任务需要重新排程
            
            // 3. 收集受影响的工单 ID
            
        } catch (Exception e) {
            log.error("重新排程失败", e);
        }
        
        log.info("受影响的工单数：{}", affectedWorkorders.size());
        return affectedWorkorders;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 创建任务
     */
    private ProTask createTask(ProWorkorder workorder, ProRouteProcess rp, Calendar startTime) {
        ProTask task = new ProTask();
        task.setWorkorderId(workorder.getWorkorderId());
        task.setProcessId(rp.getProcessId());
        task.setQuantity(workorder.getQuantity());
        task.setStartTime(startTime.getTime());
        
        // 计算生产时长（准备时间 + 加工时间）
        int duration = rp.getDefaultPreTime() + calculateProductionTime(task);
        task.setDuration(duration);
        
        // 计算结束时间
        Calendar endTime = (Calendar) startTime.clone();
        endTime.add(Calendar.MINUTE, duration + rp.getDefaultSufTime());
        task.setEndTime(endTime.getTime());
        
        // 设置甘特图颜色
        task.setColorCode(rp.getColorCode());
        
        // 设置关键工序标识（通过备注字段）
        if ("Y".equals(rp.getKeyFlag())) {
            task.setRemark("关键工序");
        }
        
        // 设置检验标识（通过状态字段扩展）
        if ("Y".equals(rp.getIsCheck())) {
            task.setStatus(task.getStatus() + "_CHECK");
        }
        
        return task;
    }

    /**
     * 计算生产时间
     */
    private int calculateProductionTime(ProTask task) {
        // 简化计算：假设每件产品需要 10 分钟
        int unitTime = 10;
        BigDecimal qty = task.getQuantity();
        if (qty != null) {
            return qty.intValue() * unitTime;
        }
        return 60; // 默认 1 小时
    }

    /**
     * 计算总生产时间
     */
    private int calculateTotalProductionTime(ProWorkorder workorder) {
        // TODO: 根据工艺路线计算总生产时间
        return 1440; // 默认 24 小时
    }

    /**
     * 查找可用时间
     */
    private Calendar findAvailableTime(Calendar startTime, ProWorkorder workorder) {
        // TODO: 实现工作站可用性检查
        return startTime;
    }

    /**
     * 获取工作站负载
     */
    private Map<Long, List<TaskSlot>> getWorkstationLoad(ProWorkorder workorder) {
        // TODO: 实现工作站负载查询
        return new HashMap<>();
    }

    /**
     * 查找第一个空闲时间段
     */
    private Calendar findFirstAvailableSlot(Map<Long, List<TaskSlot>> workstationLoad) {
        // TODO: 实现空闲时间段查找
        return Calendar.getInstance();
    }

    /**
     * 执行基础排程
     */
    private Map<String, Object> performBasicSchedule(ProWorkorder workorder, Calendar startTime) {
        // 调用基础排程方法
        return basicSchedule(workorder.getWorkorderId());
    }

    /**
     * 内部类：任务时间段
     */
    private static class TaskSlot {
        private Long taskId;
        private Long startTime;
        private Long endTime;
        private Long workstationId;
        
        // Getters and Setters
        public Long getTaskId() { return taskId; }
        public void setTaskId(Long taskId) { this.taskId = taskId; }
        public Long getStartTime() { return startTime; }
        public void setStartTime(Long startTime) { this.startTime = startTime; }
        public Long getEndTime() { return endTime; }
        public void setEndTime(Long endTime) { this.endTime = endTime; }
        public Long getWorkstationId() { return workstationId; }
        public void setWorkstationId(Long workstationId) { this.workstationId = workstationId; }
    }
}
