package com.base.modules.mes.service.impl;

import com.base.modules.mes.algorithm.GeneticAlgorithm;
import com.base.modules.mes.algorithm.SimulatedAnnealing;
import com.base.modules.mes.domain.*;
import com.base.modules.mes.mapper.ProTaskMapper;
import com.base.modules.mes.mapper.ProWorkorderMapper;
import com.base.modules.mes.service.IAdvancedApsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * 高级 APS 排程服务实现
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Service
public class AdvancedApsServiceImpl implements IAdvancedApsService {
    
    @Autowired
    private GeneticAlgorithm geneticAlgorithm;
    
    @Autowired
    private SimulatedAnnealing simulatedAnnealing;
    
    @Autowired
    private ProWorkorderMapper proWorkorderMapper;
    
    @Autowired
    private ProTaskMapper proTaskMapper;
    
    /**
     * 遗传算法排程
     */
    @Override
    public Map<String, Object> geneticAlgorithmSchedule(List<ProWorkorder> workOrders, GeneticConfig config) {
        log.info("========== 开始遗传算法排程，工单数：{} ==========", workOrders.size());
        
        try {
            // 1. 执行遗传算法优化
            List<ProTask> optimizedTasks = geneticAlgorithm.optimize(workOrders, config);
            
            // 2. 计算性能指标
            Map<String, Object> metrics = calculateMetrics(optimizedTasks);
            
            // 3. 返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "遗传算法排程成功");
            result.put("tasks", optimizedTasks);
            result.put("metrics", metrics);
            result.put("algorithm", "Genetic Algorithm");
            
            return result;
            
        } catch (Exception e) {
            log.error("遗传算法排程失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "遗传算法排程失败：" + e.getMessage());
            return result;
        }
    }
    
    /**
     * 模拟退火算法排程
     */
    @Override
    public Map<String, Object> simulatedAnnealingSchedule(List<ProTask> initialTasks, SAConfig config) {
        log.info("========== 开始模拟退火算法排程，任务数：{} ==========", initialTasks.size());
        
        try {
            // 1. 执行模拟退火优化
            List<ProTask> optimizedTasks = simulatedAnnealing.optimize(initialTasks, config);
            
            // 2. 计算性能指标
            Map<String, Object> metrics = calculateMetrics(optimizedTasks);
            
            // 3. 返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "模拟退火算法排程成功");
            result.put("tasks", optimizedTasks);
            result.put("metrics", metrics);
            result.put("algorithm", "Simulated Annealing");
            
            return result;
            
        } catch (Exception e) {
            log.error("模拟退火算法排程失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "模拟退火算法排程失败：" + e.getMessage());
            return result;
        }
    }
    
    /**
     * 混合智能算法排程（GA + SA）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> hybridSchedule(List<ProWorkorder> workOrders, HybridConfig config) {
        log.info("========== 开始混合智能算法排程（GA+SA），工单数：{} ==========", workOrders.size());
        
        try {
            List<ProTask> finalTasks;
            
            if (config.isEnableTwoPhase()) {
                // 两阶段优化
                
                // 阶段 1: 遗传算法全局搜索
                log.info("阶段 1: 遗传算法全局搜索...");
                GeneticConfig gaConfig = config.getGeneticConfig();
                gaConfig.setMaxGenerations(config.getGaGenerations());
                List<ProTask> gaResult = geneticAlgorithm.optimize(workOrders, gaConfig);
                
                // 阶段 2: 模拟退火局部优化
                log.info("阶段 2: 模拟退火局部优化...");
                SAConfig saConfig = config.getSaConfig();
                saConfig.setInitialTemperature(config.getSaInitialTemp());
                finalTasks = simulatedAnnealing.optimize(gaResult, saConfig);
                
            } else {
                // 仅使用遗传算法
                log.info("使用纯遗传算法...");
                finalTasks = geneticAlgorithm.optimize(workOrders, config.getGeneticConfig());
            }
            
            // 保存优化后的任务到数据库
            saveOptimizedTasks(finalTasks);
            
            // 计算性能指标
            Map<String, Object> metrics = calculateMetrics(finalTasks);
            metrics.put("twoPhaseEnabled", config.isEnableTwoPhase());
            
            // 返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "混合智能算法排程成功");
            result.put("tasks", finalTasks);
            result.put("metrics", metrics);
            result.put("algorithm", "Hybrid (GA + SA)");
            
            log.info("========== 混合智能算法排程完成，最优 Makespan: {} ==========", 
                    metrics.get("makespan"));
            
            return result;
            
        } catch (Exception e) {
            log.error("混合智能算法排程失败", e);
            throw new RuntimeException("混合智能算法排程失败：" + e.getMessage());
        }
    }
    
    /**
     * 多目标优化排程
     */
    @Override
    public Map<String, Object> multiObjectiveSchedule(List<ProWorkorder> workOrders, 
                                                       String optimizeType,
                                                       Map<String, Double> weights) {
        log.info("========== 开始多目标优化排程，优化类型：{} ==========", optimizeType);
        
        try {
            // 根据优化类型设置权重
            GeneticConfig config = new GeneticConfig();
            config.setFitnessType(optimizeType);
            
            // 执行遗传算法
            List<ProTask> optimizedTasks = geneticAlgorithm.optimize(workOrders, config);
            
            // 计算各项指标
            Map<String, Object> metrics = calculateAllMetrics(optimizedTasks);
            
            // 计算综合得分
            double comprehensiveScore = calculateComprehensiveScore(metrics, weights);
            metrics.put("comprehensiveScore", comprehensiveScore);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "多目标优化排程成功");
            result.put("tasks", optimizedTasks);
            result.put("metrics", metrics);
            result.put("optimizeType", optimizeType);
            
            return result;
            
        } catch (Exception e) {
            log.error("多目标优化排程失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "多目标优化排程失败：" + e.getMessage());
            return result;
        }
    }
    
    /**
     * 紧急插单（最小影响算法）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> urgentInsertWithMinImpact(ProWorkorder urgentOrder, 
                                                          List<ProTask> currentSchedule) {
        log.info("========== 开始紧急插单，工单：{} ==========", urgentOrder.getWorkorderCode());
        
        try {
            // 1. 识别当前调度中的可调整任务
            List<ProTask> adjustableTasks = identifyAdjustableTasks(currentSchedule, urgentOrder);
            
            // 2. 计算紧急订单的工序和时间需求
            List<ProTask> urgentTasks = createUrgentTasks(urgentOrder);
            
            // 3. 寻找最佳插入位置（最小影响原则）
            InsertionPoint bestInsertion = findBestInsertionPoint(
                currentSchedule, urgentTasks, adjustableTasks);
            
            // 4. 执行插入并调整受影响的任务
            List<ProTask> newSchedule = executeInsertion(
                currentSchedule, urgentTasks, bestInsertion);
            
            // 5. 保存新调度到数据库
            saveOptimizedTasks(newSchedule);
            
            // 6. 计算影响评估
            Map<String, Object> impactAnalysis = analyzeImpact(
                currentSchedule, newSchedule, urgentOrder);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "紧急插单成功");
            result.put("schedule", newSchedule);
            result.put("impactAnalysis", impactAnalysis);
            result.put("insertedTasks", urgentTasks);
            
            log.info("紧急插单完成，影响工单数：{}", impactAnalysis.get("affectedOrders"));
            
            return result;
            
        } catch (Exception e) {
            log.error("紧急插单失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "紧急插单失败：" + e.getMessage());
            return result;
        }
    }
    
    /**
     * 识别可调整的任务
     */
    private List<ProTask> identifyAdjustableTasks(List<ProTask> schedule, ProWorkorder urgentOrder) {
        List<ProTask> adjustable = new ArrayList<>();
        
        // 优先级低于紧急订单的任务可调整
        // TODO: 从工单获取实际优先级
        int urgentPriority = 1; // 默认紧急订单为最高优先级
        
        for (ProTask task : schedule) {
            // TODO: 从工单获取优先级
            int taskPriority = 2; // 默认普通优先级
            
            if (taskPriority >= urgentPriority) {
                adjustable.add(task);
            }
        }
        
        return adjustable;
    }
    
    /**
     * 创建紧急订单的任务列表
     */
    private List<ProTask> createUrgentTasks(ProWorkorder order) {
        List<ProTask> tasks = new ArrayList<>();
        
        // TODO: 根据工艺路线生成详细工序
        // 这里简化为单个任务
        ProTask task = new ProTask();
        task.setWorkorderId(order.getWorkorderId());
        task.setQuantity(order.getQuantity());
        task.setDuration(60); // 默认 60 分钟
        task.setStatus("URGENT");
        
        tasks.add(task);
        return tasks;
    }
    
    /**
     * 寻找最佳插入位置
     */
    private InsertionPoint findBestInsertionPoint(List<ProTask> schedule,
                                                   List<ProTask> urgentTasks,
                                                   List<ProTask> adjustable) {
        InsertionPoint bestPoint = null;
        double minImpact = Double.MAX_VALUE;
        
        // 尝试所有可能的插入位置
        for (int i = 0; i <= schedule.size(); i++) {
            // 计算该位置的总体影响
            double impact = calculateInsertionImpact(schedule, urgentTasks, i, adjustable);
            
            if (impact < minImpact) {
                minImpact = impact;
                bestPoint = new InsertionPoint(i, impact);
            }
        }
        
        return bestPoint;
    }
    
    /**
     * 计算插入影响
     */
    private double calculateInsertionImpact(List<ProTask> schedule,
                                            List<ProTask> urgentTasks,
                                            int insertPosition,
                                            List<ProTask> adjustable) {
        double totalImpact = 0;
        
        // 1. 计算延期成本
        long delayTime = urgentTasks.stream()
            .mapToLong(t -> t.getDuration() != null ? t.getDuration() : 0)
            .sum();
        
        // 2. 计算受影响任务的调整成本
        int affectedCount = 0;
        for (int i = insertPosition; i < schedule.size(); i++) {
            if (adjustable.contains(schedule.get(i))) {
                affectedCount++;
            }
        }
        
        // 3. 加权计算总影响
        totalImpact = delayTime * 1.0 + affectedCount * 10.0;
        
        return totalImpact;
    }
    
    /**
     * 执行插入操作
     */
    private List<ProTask> executeInsertion(List<ProTask> originalSchedule,
                                           List<ProTask> urgentTasks,
                                           InsertionPoint insertion) {
        List<ProTask> newSchedule = new ArrayList<>(originalSchedule);
        
        // 在指定位置插入紧急任务
        for (int i = 0; i < urgentTasks.size(); i++) {
            newSchedule.add(insertion.getPosition() + i, urgentTasks.get(i));
        }
        
        // 重新计算后续任务的时间
        rescheduleTasks(newSchedule, insertion.getPosition());
        
        return newSchedule;
    }
    
    /**
     * 重新调度任务时间
     */
    private void rescheduleTasks(List<ProTask> tasks, int startPos) {
        Calendar currentTime = Calendar.getInstance();
        
        // 从插入位置开始重新排程
        for (int i = startPos; i < tasks.size(); i++) {
            ProTask task = tasks.get(i);
            
            // 设置开始时间
            task.setStartTime((Date) currentTime.getTime().clone());
            
            // 计算结束时间
            int duration = task.getDuration() != null ? task.getDuration() : 0;
            currentTime.add(Calendar.MINUTE, duration);
            task.setEndTime((Date) currentTime.getTime().clone());
        }
    }
    
    /**
     * 分析插单影响
     */
    private Map<String, Object> analyzeImpact(List<ProTask> oldSchedule,
                                              List<ProTask> newSchedule,
                                              ProWorkorder urgentOrder) {
        Map<String, Object> impact = new HashMap<>();
        
        // 1. 受影响的工单数量
        Set<Long> affectedOrderIds = new HashSet<>();
        for (ProTask task : newSchedule) {
            if (task.getStatus() != null && "MOVED".equals(task.getStatus())) {
                affectedOrderIds.add(task.getWorkorderId());
            }
        }
        impact.put("affectedOrders", affectedOrderIds.size());
        
        // 2. 总体延误时间
        long totalDelay = calculateTotalDelay(oldSchedule, newSchedule);
        impact.put("totalDelayMinutes", totalDelay);
        
        // 3. 紧急订单完成时间
        Date urgentCompleteTime = findUrgentOrderCompletion(newSchedule, urgentOrder.getWorkorderId());
        impact.put("urgentOrderCompleteTime", urgentCompleteTime);
        
        // 4. 影响程度评估
        String impactLevel = totalDelay > 120 ? "HIGH" : (totalDelay > 60 ? "MEDIUM" : "LOW");
        impact.put("impactLevel", impactLevel);
        
        return impact;
    }
    
    /**
     * 计算总体延误
     */
    private long calculateTotalDelay(List<ProTask> oldSchedule, List<ProTask> newSchedule) {
        long oldMakespan = oldSchedule.stream()
            .mapToLong(t -> t.getDuration() != null ? t.getDuration() : 0)
            .sum();
        
        long newMakespan = newSchedule.stream()
            .mapToLong(t -> t.getDuration() != null ? t.getDuration() : 0)
            .sum();
        
        return newMakespan - oldMakespan;
    }
    
    /**
     * 查找紧急订单完成时间
     */
    private Date findUrgentOrderCompletion(List<ProTask> schedule, Long workorderId) {
        for (ProTask task : schedule) {
            if (workorderId.equals(task.getWorkorderId()) && task.getEndTime() != null) {
                return task.getEndTime();
            }
        }
        return null;
    }
    
    /**
     * 插入点内部类
     */
    private static class InsertionPoint {
        private final int position;
        private final double impact;
        
        public InsertionPoint(int position, double impact) {
            this.position = position;
            this.impact = impact;
        }
        
        public int getPosition() {
            return position;
        }
        
        public double getImpact() {
            return impact;
        }
    }
    
    /**
     * 产能预排（不考虑物料约束）
     */
    @Override
    public Map<String, Object> capacityPreSchedule(List<ProWorkorder> workOrders, int days) {
        log.info("========== 开始产能预排，工单数：{}, 天数：{} ==========", workOrders.size(), days);
        
        try {
            // 1. 粗能力计算（按工单汇总）
            Map<String, Object> roughCutCapacity = calculateRoughCutCapacity(workOrders, days);
            
            // 2. 按工作中心分解
            Map<String, Object> wcBreakdown = breakdownByWorkCenter(workOrders, days);
            
            // 3. 识别产能瓶颈
            List<Map<String, Object>> capacityBottlenecks = identifyCapacityBottlenecks(
                roughCutCapacity, wcBreakdown, days);
            
            // 4. 生成预排建议
            List<Map<String, Object>> recommendations = generatePreScheduleRecommendations(
                workOrders, roughCutCapacity, capacityBottlenecks, days);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "产能预排成功");
            result.put("roughCutCapacity", roughCutCapacity);
            result.put("workCenterBreakdown", wcBreakdown);
            result.put("capacityBottlenecks", capacityBottlenecks);
            result.put("recommendations", recommendations);
            result.put("planningDays", days);
            
            log.info("产能预排完成，识别到 {} 个瓶颈工作中心", capacityBottlenecks.size());
            
            return result;
            
        } catch (Exception e) {
            log.error("产能预排失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "产能预排失败：" + e.getMessage());
            return result;
        }
    }
    
    /**
     * 粗能力需求计算
     */
    private Map<String, Object> calculateRoughCutCapacity(List<ProWorkorder> orders, int days) {
        Map<String, Object> rccp = new HashMap<>();
        
        // 总工时需求
        long totalHours = orders.stream()
            .mapToLong(o -> {
                BigDecimal qty = o.getQuantity() != null ? o.getQuantity() : BigDecimal.ZERO;
                // TODO: 从工艺路线获取标准工时
                return qty.longValue() * 60; // 假设每个产品 60 分钟
            })
            .sum();
        
        // 可用工时
        long availableHours = (long) days * 24;
        
        // 负荷率
        double loadRate = (double) totalHours / availableHours;
        
        rccp.put("totalHoursRequired", totalHours);
        rccp.put("totalHoursAvailable", availableHours);
        rccp.put("loadRate", loadRate);
        rccp.put("isFeasible", loadRate <= 1.0);
        
        return rccp;
    }
    
    /**
     * 按工作中心分解
     */
    private Map<String, Object> breakdownByWorkCenter(List<ProWorkorder> orders, int days) {
        Map<String, Object> breakdown = new HashMap<>();
        Map<String, Long> wcLoadMap = new HashMap<>();
        
        // 按工作中心分解负荷
        for (ProWorkorder order : orders) {
            // TODO: 根据工艺路线分解到各工作中心
            String wc = "WC_001"; // 简化为单个工作中心
            BigDecimal qty = order.getQuantity() != null ? order.getQuantity() : BigDecimal.ZERO;
            long load = qty.longValue() * 60;
            
            wcLoadMap.put(wc, wcLoadMap.getOrDefault(wc, 0L) + load);
        }
        
        breakdown.put("workCenterLoads", wcLoadMap);
        breakdown.put("workCenterCount", wcLoadMap.size());
        
        return breakdown;
    }
    
    /**
     * 识别产能瓶颈
     */
    private List<Map<String, Object>> identifyCapacityBottlenecks(Map<String, Object> rccp,
                                                                   Map<String, Object> wcBreakdown,
                                                                   int days) {
        List<Map<String, Object>> bottlenecks = new ArrayList<>();
        
        @SuppressWarnings("unchecked")
        Map<String, Long> wcLoads = (Map<String, Long>) wcBreakdown.get("workCenterLoads");
        
        long availableHoursPerWC = (long) days * 24;
        
        for (Map.Entry<String, Long> entry : wcLoads.entrySet()) {
            String wc = entry.getKey();
            long load = entry.getValue();
            double loadRate = (double) load / availableHoursPerWC;
            
            if (loadRate > 0.85) { // 负荷率超过 85% 视为瓶颈
                Map<String, Object> bottleneck = new HashMap<>();
                bottleneck.put("workCenter", wc);
                bottleneck.put("loadHours", load);
                bottleneck.put("availableHours", availableHoursPerWC);
                bottleneck.put("loadRate", loadRate);
                bottleneck.put("severity", loadRate > 1.0 ? "OVERLOAD" : "HIGH_LOAD");
                
                bottlenecks.add(bottleneck);
            }
        }
        
        return bottlenecks;
    }
    
    /**
     * 生成预排建议
     */
    private List<Map<String, Object>> generatePreScheduleRecommendations(
            List<ProWorkorder> orders,
            Map<String, Object> rccp,
            List<Map<String, Object>> bottlenecks,
            int days) {
        
        List<Map<String, Object>> recommendations = new ArrayList<>();
        
        // 建议 1: 总体负荷评估
        Map<String, Object> overallRec = new HashMap<>();
        overallRec.put("type", "OVERALL_ASSESSMENT");
        overallRec.put("feasible", rccp.get("isFeasible"));
        overallRec.put("loadRate", rccp.get("loadRate"));
        overallRec.put("suggestion", (Boolean) rccp.get("isFeasible") ? 
            "产能充足，可按计划执行" : "产能不足，需要调整计划或增加资源");
        recommendations.add(overallRec);
        
        // 建议 2: 瓶颈工作中心处理
        for (Map<String, Object> bn : bottlenecks) {
            Map<String, Object> bnRec = new HashMap<>();
            bnRec.put("type", "BOTTLENECK_RESOLUTION");
            bnRec.put("workCenter", bn.get("workCenter"));
            bnRec.put("loadRate", bn.get("loadRate"));
            
            if ("OVERLOAD".equals(bn.get("severity"))) {
                bnRec.put("suggestion", "建议：1) 安排加班 2) 外协加工 3) 调整订单优先级");
            } else {
                bnRec.put("suggestion", "建议：监控负荷变化，准备应急预案");
            }
            
            recommendations.add(bnRec);
        }
        
        // 建议 3: 订单优先级调整
        if (!(Boolean) rccp.get("isFeasible")) {
            Map<String, Object> priorityRec = new HashMap<>();
            priorityRec.put("type", "PRIORITY_ADJUSTMENT");
            priorityRec.put("suggestion", "建议优先生产高优先级、高价值订单");
            priorityRec.put("criticalOrders", identifyCriticalOrders(orders));
            recommendations.add(priorityRec);
        }
        
        return recommendations;
    }
    
    /**
     * 识别关键订单
     */
    private List<Map<String, Object>> identifyCriticalOrders(List<ProWorkorder> orders) {
        List<Map<String, Object>> critical = new ArrayList<>();
        
        for (ProWorkorder order : orders) {
            // TODO: 根据优先级和交期判断是否关键
            Map<String, Object> info = new HashMap<>();
            info.put("workorderId", order.getWorkorderId());
            info.put("workorderCode", order.getWorkorderCode());
            info.put("priority", "HIGH");
            critical.add(info);
        }
        
        return critical;
    }
    
    /**
     * 识别瓶颈工序
     */
    @Override
    public List<Map<String, Object>> identifyBottlenecks(List<ProTask> schedule) {
        log.info("========== 开始识别瓶颈工序 ==========");
        
        List<Map<String, Object>> bottlenecks = new ArrayList<>();
        
        if (schedule.isEmpty()) {
            return bottlenecks;
        }
        
        // 1. 按设备/工位分组统计
        Map<String, List<ProTask>> groupedByResource = groupTasksByResource(schedule);
        
        // 2. 计算每个资源的负载率和排队情况
        for (Map.Entry<String, List<ProTask>> entry : groupedByResource.entrySet()) {
            String resource = entry.getKey();
            List<ProTask> tasks = entry.getValue();
            
            // 计算负载率
            double loadRate = calculateResourceLoadRate(tasks);
            
            // 计算平均等待时间
            double avgWaitTime = calculateAverageWaitTime(tasks);
            
            // 计算任务队列长度
            int queueLength = tasks.size();
            
            // 判断是否为瓶颈
            if (isBottleneck(loadRate, avgWaitTime, queueLength)) {
                Map<String, Object> bottleneck = new HashMap<>();
                bottleneck.put("resource", resource);
                bottleneck.put("loadRate", loadRate);
                bottleneck.put("avgWaitTime", avgWaitTime);
                bottleneck.put("queueLength", queueLength);
                bottleneck.put("bottleneckLevel", calculateBottleneckLevel(loadRate));
                bottleneck.put("tasks", tasks);
                
                bottlenecks.add(bottleneck);
            }
        }
        
        // 3. 按瓶颈程度排序
        bottlenecks.sort((a, b) -> {
            Double levelA = (Double) a.get("loadRate");
            Double levelB = (Double) b.get("loadRate");
            return levelB.compareTo(levelA); // 降序
        });
        
        log.info("识别到瓶颈工序数：{}", bottlenecks.size());
        
        return bottlenecks;
    }
    
    /**
     * 按资源分组任务
     */
    private Map<String, List<ProTask>> groupTasksByResource(List<ProTask> tasks) {
        Map<String, List<ProTask>> grouped = new HashMap<>();
        
        for (ProTask task : tasks) {
            // TODO: 从任务获取实际资源信息
            String resource = "WORKSTATION_" + (task.getProcessId() != null ? task.getProcessId() : 1);
            
            grouped.computeIfAbsent(resource, k -> new ArrayList<>()).add(task);
        }
        
        return grouped;
    }
    
    /**
     * 计算资源负载率
     */
    private double calculateResourceLoadRate(List<ProTask> tasks) {
        if (tasks.isEmpty()) return 0;
        
        // 总加工时间
        long totalProcessingTime = tasks.stream()
            .mapToLong(t -> t.getDuration() != null ? t.getDuration() : 0)
            .sum();
        
        // 假设计划周期为 7 天（分钟）
        long availableTime = 7L * 24 * 60;
        
        return (double) totalProcessingTime / availableTime;
    }
    
    /**
     * 计算平均等待时间
     */
    private double calculateAverageWaitTime(List<ProTask> tasks) {
        if (tasks.isEmpty()) return 0;
        
        double totalWaitTime = 0;
        
        for (int i = 1; i < tasks.size(); i++) {
            ProTask prevTask = tasks.get(i - 1);
            ProTask currTask = tasks.get(i);
            
            if (prevTask.getEndTime() != null && currTask.getStartTime() != null) {
                long waitTime = currTask.getStartTime().getTime() - prevTask.getEndTime().getTime();
                totalWaitTime += Math.max(0, waitTime);
            }
        }
        
        return totalWaitTime / tasks.size();
    }
    
    /**
     * 判断是否为瓶颈
     */
    private boolean isBottleneck(double loadRate, double avgWaitTime, int queueLength) {
        // 负载率超过 80% 或平均等待时间超过 30 分钟或队列长度超过 5
        return loadRate > 0.8 || avgWaitTime > 30 || queueLength > 5;
    }
    
    /**
     * 计算瓶颈等级
     */
    private String calculateBottleneckLevel(double loadRate) {
        if (loadRate > 0.95) return "CRITICAL";      // 严重瓶颈
        else if (loadRate > 0.85) return "HIGH";     // 高瓶颈
        else if (loadRate > 0.75) return "MEDIUM";   // 中等瓶颈
        else return "LOW";                           // 低瓶颈
    }
    
    /**
     * 计算设备负载率
     */
    @Override
    public Map<Long, Double> calculateResourceLoad(List<ProTask> tasks, int days) {
        log.info("========== 开始计算设备负载率 ==========");
        
        Map<Long, Double> loadMap = new HashMap<>();
        
        if (tasks.isEmpty()) {
            return loadMap;
        }
        
        // 1. 按设备分组统计加工时间
        Map<Long, List<ProTask>> groupedByDevice = groupTasksByDevice(tasks);
        
        // 2. 计算每个设备的负载率
        long availableTime = (long) days * 24 * 60; // 可用时间（分钟）
        
        for (Map.Entry<Long, List<ProTask>> entry : groupedByDevice.entrySet()) {
            Long deviceId = entry.getKey();
            List<ProTask> deviceTasks = entry.getValue();
            
            // 总加工时间
            long totalProcessingTime = deviceTasks.stream()
                .mapToLong(t -> t.getDuration() != null ? t.getDuration() : 0)
                .sum();
            
            // 负载率
            double loadRate = (double) totalProcessingTime / availableTime;
            
            loadMap.put(deviceId, loadRate);
        }
        
        log.info("计算完成 {} 个设备的负载率", loadMap.size());
        
        return loadMap;
    }
    
    /**
     * 按设备分组任务
     */
    private Map<Long, List<ProTask>> groupTasksByDevice(List<ProTask> tasks) {
        Map<Long, List<ProTask>> grouped = new HashMap<>();
        
        for (ProTask task : tasks) {
            // TODO: 从任务获取实际设备 ID
            Long deviceId = task.getProcessId() != null ? task.getProcessId() : 1L;
            
            grouped.computeIfAbsent(deviceId, k -> new ArrayList<>()).add(task);
        }
        
        return grouped;
    }
    
    /**
     * 计算性能指标
     */
    private Map<String, Object> calculateMetrics(List<ProTask> tasks) {
        Map<String, Object> metrics = new HashMap<>();
        
        if (tasks.isEmpty()) {
            return metrics;
        }
        
        // Makespan
        long makespan = tasks.stream()
            .mapToLong(task -> task.getDuration() != null ? task.getDuration() : 0)
            .sum();
        metrics.put("makespan", makespan);
        
        // 任务数量
        metrics.put("taskCount", tasks.size());
        
        // 平均等待时间（简化计算）
        metrics.put("avgWaitTime", makespan / tasks.size());
        
        return metrics;
    }
    
    /**
     * 计算所有指标
     */
    private Map<String, Object> calculateAllMetrics(List<ProTask> tasks) {
        Map<String, Object> allMetrics = new HashMap<>();
        int days = 7; // 默认 7 天
        
        // Makespan
        long makespan = tasks.stream()
            .mapToLong(task -> task.getDuration() != null ? task.getDuration() : 0)
            .sum();
        allMetrics.put("makespan", makespan);
        
        // 设备利用率（简化）
        long totalBusyTime = makespan;
        long totalAvailableTime = (long) days * 24 * 60;
        double utilization = (double) totalBusyTime / totalAvailableTime;
        allMetrics.put("utilization", utilization);
        
        // 任务数量
        allMetrics.put("taskCount", tasks.size());
        
        return allMetrics;
    }
    
    /**
     * 计算综合得分
     */
    private double calculateComprehensiveScore(Map<String, Object> metrics, 
                                                Map<String, Double> weights) {
        double score = 0;
        
        // Makespan 得分（越小越好）
        Long makespan = (Long) metrics.get("makespan");
        if (makespan != null && weights.containsKey("makespan")) {
            score += weights.get("makespan") * (1.0 / makespan);
        }
        
        // 利用率得分（越大越好）
        Double utilization = (Double) metrics.get("utilization");
        if (utilization != null && weights.containsKey("utilization")) {
            score += weights.get("utilization") * utilization;
        }
        
        return score;
    }
    
    /**
     * 保存优化后的任务
     */
    private void saveOptimizedTasks(List<ProTask> tasks) {
        for (ProTask task : tasks) {
            if (task.getTaskId() == null || task.getTaskId() == 0) {
                // 新增任务
                proTaskMapper.insertProTask(task);
            } else {
                // 更新任务
                proTaskMapper.updateProTask(task);
            }
        }
    }
}
