package com.base.modules.mes.service;

import com.base.modules.mes.domain.GeneticConfig;
import com.base.modules.mes.domain.HybridConfig;
import com.base.modules.mes.domain.ProTask;
import com.base.modules.mes.domain.ProWorkorder;
import com.base.modules.mes.domain.SAConfig;

import java.util.List;
import java.util.Map;

/**
 * 高级 APS 排程服务接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface IAdvancedApsService {

    /**
     * 遗传算法排程
     * @param workOrders 工单列表
     * @param config 配置参数
     * @return 排程结果
     */
    Map<String, Object> geneticAlgorithmSchedule(List<ProWorkorder> workOrders, GeneticConfig config);

    /**
     * 模拟退火算法排程
     * @param initialTasks 初始任务列表
     * @param config 配置参数
     * @return 优化后的任务列表
     */
    Map<String, Object> simulatedAnnealingSchedule(List<ProTask> initialTasks, SAConfig config);

    /**
     * 混合智能算法排程（GA + SA）
     * @param workOrders 工单列表
     * @param config 配置参数
     * @return 排程结果
     */
    Map<String, Object> hybridSchedule(List<ProWorkorder> workOrders, HybridConfig config);

    /**
     * 多目标优化排程
     * @param workOrders 工单列表
     * @param optimizeType 优化类型（TIME/COST/LOAD/SETUP）
     * @param weights 权重配置
     * @return 排程结果
     */
    Map<String, Object> multiObjectiveSchedule(List<ProWorkorder> workOrders, 
                                               String optimizeType, 
                                               Map<String, Double> weights);

    /**
     * 紧急插单（最小影响算法）
     * @param urgentOrder 紧急工单
     * @param currentSchedule 当前排程
     * @return 插入结果
     */
    Map<String, Object> urgentInsertWithMinImpact(ProWorkorder urgentOrder, 
                                                   List<ProTask> currentSchedule);

    /**
     * 产能预排（不考虑物料约束）
     * @param workOrders 工单列表
     * @param days 排程天数
     * @return 预排结果
     */
    Map<String, Object> capacityPreSchedule(List<ProWorkorder> workOrders, int days);

    /**
     * 识别瓶颈工序
     * @param schedule 排程结果
     * @return 瓶颈列表
     */
    List<Map<String, Object>> identifyBottlenecks(List<ProTask> schedule);

    /**
     * 计算设备负载率
     * @param tasks 任务列表
     * @param days 天数
     * @return 负载率 Map
     */
    Map<Long, Double> calculateResourceLoad(List<ProTask> tasks, int days);
}
