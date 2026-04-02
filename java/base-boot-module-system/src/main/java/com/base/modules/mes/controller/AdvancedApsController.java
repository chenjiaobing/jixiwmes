package com.base.modules.mes.controller;

import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.modules.mes.domain.*;
import com.base.modules.mes.service.IAdvancedApsService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 高级 APS 排程 Controller
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Api(tags = "高级 APS 排程管理")
@RestController
@RequestMapping("/mes/aps/advanced")
public class AdvancedApsController extends BaseController {
    
    @Autowired
    private IAdvancedApsService advancedApsService;
    
    /**
     * 遗传算法排程
     */
    @ApiOperation("遗传算法排程")
    @PostMapping("/genetic")
    public AjaxResult geneticSchedule(@RequestBody List<Long> workorderIds,
                                      @RequestBody(required = false) GeneticConfig config) {
        try {
            // 加载工单
            List<ProWorkorder> workOrders = loadWorkorders(workorderIds);
            
            // 默认配置
            if (config == null) {
                config = new GeneticConfig();
            }
            
            // 执行遗传算法
            Map<String, Object> result = advancedApsService.geneticAlgorithmSchedule(workOrders, config);
            
            return AjaxResult.success((String) result.get("message"), result);
            
        } catch (Exception e) {
            log.error("遗传算法排程失败", e);
            return AjaxResult.error("遗传算法排程失败：" + e.getMessage());
        }
    }
    
    /**
     * 模拟退火算法排程
     */
    @ApiOperation("模拟退火算法排程")
    @PostMapping("/simulated-annealing")
    public AjaxResult simulatedAnnealingSchedule(@RequestBody List<Long> taskIds,
                                                  @RequestBody(required = false) SAConfig config) {
        try {
            // 加载任务
            List<ProTask> tasks = loadTasks(taskIds);
            
            // 默认配置
            if (config == null) {
                config = new SAConfig();
            }
            
            // 执行模拟退火
            Map<String, Object> result = advancedApsService.simulatedAnnealingSchedule(tasks, config);
            
            return AjaxResult.success((String) result.get("message"), result);
            
        } catch (Exception e) {
            log.error("模拟退火算法排程失败", e);
            return AjaxResult.error("模拟退火算法排程失败：" + e.getMessage());
        }
    }
    
    /**
     * 混合智能算法排程（GA + SA）
     */
    @ApiOperation("混合智能算法排程")
    @PostMapping("/hybrid")
    public AjaxResult hybridSchedule(@RequestBody List<Long> workorderIds,
                                      @RequestBody(required = false) HybridConfig config) {
        try {
            // 加载工单
            List<ProWorkorder> workOrders = loadWorkorders(workorderIds);
            
            // 默认配置
            if (config == null) {
                config = new HybridConfig();
            }
            
            // 执行混合算法
            Map<String, Object> result = advancedApsService.hybridSchedule(workOrders, config);
            
            return AjaxResult.success((String) result.get("message"), result);
            
        } catch (Exception e) {
            log.error("混合智能算法排程失败", e);
            return AjaxResult.error("混合智能算法排程失败：" + e.getMessage());
        }
    }
    
    /**
     * 多目标优化排程
     */
    @ApiOperation("多目标优化排程")
    @PostMapping("/multi-objective")
    public AjaxResult multiObjectiveSchedule(@RequestBody List<Long> workorderIds,
                                              @RequestParam String optimizeType,
                                              @RequestBody(required = false) Map<String, Double> weights) {
        try {
            // 加载工单
            List<ProWorkorder> workOrders = loadWorkorders(workorderIds);
            
            // 默认权重
            if (weights == null) {
                weights = new HashMap<>();
                weights.put("makespan", 0.5);
                weights.put("utilization", 0.3);
                weights.put("tardiness", 0.2);
            }
            
            // 执行多目标优化
            Map<String, Object> result = advancedApsService.multiObjectiveSchedule(workOrders, optimizeType, weights);
            
            return AjaxResult.success((String) result.get("message"), result);
            
        } catch (Exception e) {
            log.error("多目标优化排程失败", e);
            return AjaxResult.error("多目标优化排程失败：" + e.getMessage());
        }
    }
    
    /**
     * 紧急插单
     */
    @ApiOperation("紧急插单（最小影响）")
    @PostMapping("/urgent-insert")
    public AjaxResult urgentInsert(@RequestBody Long urgentWorkorderId,
                                    @RequestBody(required = false) List<Long> currentTaskIds) {
        try {
            // 加载紧急工单
            ProWorkorder urgentOrder = new ProWorkorder();
            urgentOrder.setWorkorderId(urgentWorkorderId);
            
            // 加载当前任务
            List<ProTask> currentSchedule = new ArrayList<>();
            if (currentTaskIds != null && !currentTaskIds.isEmpty()) {
                currentSchedule = loadTasks(currentTaskIds);
            }
            
            // 执行紧急插单
            Map<String, Object> result = advancedApsService.urgentInsertWithMinImpact(urgentOrder, currentSchedule);
            
            return AjaxResult.success((String) result.get("message"), result);
            
        } catch (Exception e) {
            log.error("紧急插单失败", e);
            return AjaxResult.error("紧急插单失败：" + e.getMessage());
        }
    }
    
    /**
     * 产能预排
     */
    @ApiOperation("产能预排")
    @PostMapping("/capacity-pre-schedule")
    public AjaxResult capacityPreSchedule(@RequestBody List<Long> workorderIds,
                                           @RequestParam(defaultValue = "7") int days) {
        try {
            // 加载工单
            List<ProWorkorder> workOrders = loadWorkorders(workorderIds);
            
            // 执行产能预排
            Map<String, Object> result = advancedApsService.capacityPreSchedule(workOrders, days);
            
            return AjaxResult.success((String) result.get("message"), result);
            
        } catch (Exception e) {
            log.error("产能预排失败", e);
            return AjaxResult.error("产能预排失败：" + e.getMessage());
        }
    }
    
    /**
     * 识别瓶颈工序
     */
    @ApiOperation("识别瓶颈工序")
    @GetMapping("/bottlenecks")
    public AjaxResult identifyBottlenecks(@RequestBody List<Long> taskIds) {
        try {
            // 加载任务
            List<ProTask> schedule = loadTasks(taskIds);
            
            // 识别瓶颈
            List<Map<String, Object>> bottlenecks = advancedApsService.identifyBottlenecks(schedule);
            
            return AjaxResult.success(bottlenecks);
            
        } catch (Exception e) {
            log.error("识别瓶颈工序失败", e);
            return AjaxResult.error("识别瓶颈工序失败：" + e.getMessage());
        }
    }
    
    /**
     * 计算设备负载率
     */
    @ApiOperation("计算设备负载率")
    @GetMapping("/resource-load")
    public AjaxResult calculateResourceLoad(@RequestBody List<Long> taskIds,
                                             @RequestParam(defaultValue = "7") int days) {
        try {
            // 加载任务
            List<ProTask> tasks = loadTasks(taskIds);
            
            // 计算负载
            Map<Long, Double> loadMap = advancedApsService.calculateResourceLoad(tasks, days);
            
            return AjaxResult.success(loadMap);
            
        } catch (Exception e) {
            log.error("计算设备负载率失败", e);
            return AjaxResult.error("计算设备负载率失败：" + e.getMessage());
        }
    }
    
    /**
     * 加载工单列表
     */
    private List<ProWorkorder> loadWorkorders(List<Long> workorderIds) {
        // TODO: 从数据库加载工单
        List<ProWorkorder> workOrders = new ArrayList<>();
        for (Long id : workorderIds) {
            ProWorkorder wo = new ProWorkorder();
            wo.setWorkorderId(id);
            workOrders.add(wo);
        }
        return workOrders;
    }
    
    /**
     * 加载任务列表
     */
    private List<ProTask> loadTasks(List<Long> taskIds) {
        // TODO: 从数据库加载任务
        List<ProTask> tasks = new ArrayList<>();
        for (Long id : taskIds) {
            ProTask task = new ProTask();
            task.setTaskId(id);
            tasks.add(task);
        }
        return tasks;
    }
}
