package com.base.modules.mes.service;

import com.base.modules.mes.domain.ProTask;
import com.base.modules.mes.domain.ProWorkorder;

import java.util.List;
import java.util.Map;

/**
 * APS 高级排程 Service 接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface IApsScheduleService {

    /**
     * 基础排程 - 按工艺路线顺序排产
     * @param workorderId 工单 ID
     * @return 排程结果
     */
    Map<String, Object> basicSchedule(Long workorderId);

    /**
     * 正向排程 - 从最早可用时间开始
     * @param workorderId 工单 ID
     * @param startTime 开始时间
     * @return 排程结果
     */
    Map<String, Object> forwardSchedule(Long workorderId, Long startTime);

    /**
     * 逆向排程 - 从交货期倒推
     * @param workorderId 工单 ID
     * @param dueDate 交货日期
     * @return 排程结果
     */
    Map<String, Object> backwardSchedule(Long workorderId, Long dueDate);

    /**
     * 有限产能排程 - 考虑工作站产能约束
     * @param workorderId 工单 ID
     * @return 排程结果
     */
    Map<String, Object> finiteCapacitySchedule(Long workorderId);

    /**
     * 多目标优化排程 - 平衡多个优化目标
     * @param workorderIds 工单 ID 列表
     * @param optimizeType 优化类型：TIME-时间最短，COST-成本最低，BALANCE-负载均衡
     * @return 排程结果
     */
    Map<String, Object> multiObjectiveSchedule(List<Long> workorderIds, String optimizeType);

    /**
     * 紧急插单处理
     * @param workorderId 紧急工单 ID
     * @param priority 优先级：1-普通，2-加急，3-特急
     * @return 排程结果
     */
    Map<String, Object> urgentInsertSchedule(Long workorderId, Integer priority);

    /**
     * 资源冲突检测
     * @param workorderId 工单 ID
     * @return 冲突列表
     */
    List<Map<String, Object>> detectResourceConflict(Long workorderId);

    /**
     * 自动平衡资源负载
     * @param workorderIds 工单 ID 列表
     * @return 平衡结果
     */
    Map<String, Object> balanceResourceLoad(List<Long> workorderIds);

    /**
     * 获取甘特图数据
     * @param workorderId 工单 ID
     * @return 甘特图数据
     */
    List<ProTask> getGanttData(Long workorderId);

    /**
     * 重新排程 - 当资源发生变化时
     * @param workstationId 工作站 ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 受影响的工单列表
     */
    List<Long> rescheduleByWorkstationChange(Long workstationId, Long startTime, Long endTime);
}
