package com.base.modules.mes.controller;

import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.modules.mes.domain.ProTask;
import com.base.modules.mes.service.IApsScheduleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * APS 高级排程 Controller
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Api(tags = "APS 高级排程")
@RestController
@RequestMapping("/mes/aps")
public class ApsScheduleController extends BaseController {

    @Autowired
    private IApsScheduleService apsScheduleService;

    /**
     * 基础排程
     */
    @ApiOperation("基础排程 - 按工艺路线顺序")
    @PostMapping("/schedule/basic/{workorderId}")
    public AjaxResult basicSchedule(@PathVariable("workorderId") Long workorderId) {
        try {
            Map<String, Object> result = apsScheduleService.basicSchedule(workorderId);
            if ((Boolean) result.get("success")) {
                return AjaxResult.success((String) result.get("message"), result.get("taskCount"));
            } else {
                return AjaxResult.error((String) result.get("message"));
            }
        } catch (Exception e) {
            log.error("基础排程失败", e);
            return AjaxResult.error("排程失败：" + e.getMessage());
        }
    }

    /**
     * 正向排程
     */
    @ApiOperation("正向排程 - 从最早可用时间开始")
    @PostMapping("/schedule/forward")
    public AjaxResult forwardSchedule(@RequestParam("workorderId") Long workorderId,
                                      @RequestParam("startTime") Long startTime) {
        try {
            Map<String, Object> result = apsScheduleService.forwardSchedule(workorderId, startTime);
            if ((Boolean) result.get("success")) {
                return AjaxResult.success((String) result.get("message"), result);
            } else {
                return AjaxResult.error((String) result.get("message"));
            }
        } catch (Exception e) {
            log.error("正向排程失败", e);
            return AjaxResult.error("正向排程失败：" + e.getMessage());
        }
    }

    /**
     * 逆向排程
     */
    @ApiOperation("逆向排程 - 从交货期倒推")
    @PostMapping("/schedule/backward")
    public AjaxResult backwardSchedule(@RequestParam("workorderId") Long workorderId,
                                       @RequestParam("dueDate") Long dueDate) {
        try {
            Map<String, Object> result = apsScheduleService.backwardSchedule(workorderId, dueDate);
            if ((Boolean) result.get("success")) {
                return AjaxResult.success((String) result.get("message"), result);
            } else {
                return AjaxResult.error((String) result.get("message"));
            }
        } catch (Exception e) {
            log.error("逆向排程失败", e);
            return AjaxResult.error("逆向排程失败：" + e.getMessage());
        }
    }

    /**
     * 有限产能排程
     */
    @ApiOperation("有限产能排程 - 考虑工作站产能约束")
    @PostMapping("/schedule/finite/{workorderId}")
    public AjaxResult finiteCapacitySchedule(@PathVariable("workorderId") Long workorderId) {
        try {
            Map<String, Object> result = apsScheduleService.finiteCapacitySchedule(workorderId);
            if ((Boolean) result.get("success")) {
                return AjaxResult.success((String) result.get("message"), result);
            } else {
                return AjaxResult.error((String) result.get("message"));
            }
        } catch (Exception e) {
            log.error("有限产能排程失败", e);
            return AjaxResult.error("有限产能排程失败：" + e.getMessage());
        }
    }

    /**
     * 多目标优化排程
     */
    @ApiOperation("多目标优化排程")
    @PostMapping("/schedule/optimize")
    public AjaxResult multiObjectiveSchedule(@RequestBody List<Long> workorderIds,
                                             @RequestParam("optimizeType") String optimizeType) {
        try {
            Map<String, Object> result = apsScheduleService.multiObjectiveSchedule(workorderIds, optimizeType);
            if ((Boolean) result.get("success")) {
                return AjaxResult.success((String) result.get("message"), result);
            } else {
                return AjaxResult.error((String) result.get("message"));
            }
        } catch (Exception e) {
            log.error("多目标优化排程失败", e);
            return AjaxResult.error("多目标优化排程失败：" + e.getMessage());
        }
    }

    /**
     * 紧急插单
     */
    @ApiOperation("紧急插单处理")
    @PostMapping("/schedule/urgent/{workorderId}")
    public AjaxResult urgentInsertSchedule(@PathVariable("workorderId") Long workorderId,
                                           @RequestParam("priority") Integer priority) {
        try {
            Map<String, Object> result = apsScheduleService.urgentInsertSchedule(workorderId, priority);
            if ((Boolean) result.get("success")) {
                return AjaxResult.success((String) result.get("message"), result);
            } else {
                return AjaxResult.error((String) result.get("message"));
            }
        } catch (Exception e) {
            log.error("紧急插单失败", e);
            return AjaxResult.error("紧急插单失败：" + e.getMessage());
        }
    }

    /**
     * 资源冲突检测
     */
    @ApiOperation("资源冲突检测")
    @GetMapping("/conflict/detect/{workorderId}")
    public AjaxResult detectResourceConflict(@PathVariable("workorderId") Long workorderId) {
        try {
            List<Map<String, Object>> conflicts = apsScheduleService.detectResourceConflict(workorderId);
            return AjaxResult.success("冲突检测完成", conflicts);
        } catch (Exception e) {
            log.error("资源冲突检测失败", e);
            return AjaxResult.error("冲突检测失败：" + e.getMessage());
        }
    }

    /**
     * 自动平衡资源负载
     */
    @ApiOperation("自动平衡资源负载")
    @PostMapping("/balance/load")
    public AjaxResult balanceResourceLoad(@RequestBody List<Long> workorderIds) {
        try {
            Map<String, Object> result = apsScheduleService.balanceResourceLoad(workorderIds);
            if ((Boolean) result.get("success")) {
                return AjaxResult.success((String) result.get("message"), result);
            } else {
                return AjaxResult.error((String) result.get("message"));
            }
        } catch (Exception e) {
            log.error("自动平衡资源负载失败", e);
            return AjaxResult.error("自动平衡资源负载失败：" + e.getMessage());
        }
    }

    /**
     * 获取甘特图数据
     */
    @ApiOperation("获取甘特图数据")
    @GetMapping("/gantt/{workorderId}")
    public AjaxResult getGanttData(@PathVariable("workorderId") Long workorderId) {
        try {
            List<ProTask> tasks = apsScheduleService.getGanttData(workorderId);
            return AjaxResult.success("甘特图数据获取成功", tasks);
        } catch (Exception e) {
            log.error("获取甘特图数据失败", e);
            return AjaxResult.error("获取甘特图数据失败：" + e.getMessage());
        }
    }

    /**
     * 重新排程
     */
    @ApiOperation("重新排程 - 当资源发生变化时")
    @PostMapping("/reschedule/workstation")
    public AjaxResult rescheduleByWorkstationChange(@RequestParam("workstationId") Long workstationId,
                                                     @RequestParam("startTime") Long startTime,
                                                     @RequestParam("endTime") Long endTime) {
        try {
            List<Long> affectedWorkorders = apsScheduleService.rescheduleByWorkstationChange(
                    workstationId, startTime, endTime);
            return AjaxResult.success("重新排程完成", affectedWorkorders);
        } catch (Exception e) {
            log.error("重新排程失败", e);
            return AjaxResult.error("重新排程失败：" + e.getMessage());
        }
    }
}
