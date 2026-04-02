package com.base.modules.mes.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.common.core.page.TableDataInfo;
import com.base.modules.mes.domain.ProTask;
import com.base.modules.mes.service.IProTaskService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 生产任务 Controller
 * 
 * @author jixiwmes
 * @date 2026-03-28
 */
@Api(tags = "生产排产管理")
@RestController
@RequestMapping("/mes/pro/protask")
public class ProTaskController extends BaseController {

    @Autowired
    private IProTaskService proTaskService;

    /**
     * 查询生产任务列表
     */
    @ApiOperation("查询生产任务列表")
    @GetMapping("/list")
    public TableDataInfo list(ProTask proTask) {
        startPage();
        List<ProTask> list = proTaskService.selectProTaskList(proTask);
        return getDataTable(list);
    }

    /**
     * 查询甘特图任务数据
     */
    @ApiOperation("查询甘特图任务数据")
    @GetMapping("/listGanttTaskList")
    public TableDataInfo listGanttTaskList(ProTask proTask) {
        List<ProTask> list = proTaskService.selectGanttTaskList(proTask);
        return getDataTable(list);
    }

    /**
     * 根据 ID 查询生产任务详情
     */
    @ApiOperation("根据 ID 查询生产任务详情")
    @GetMapping("/{taskId}")
    public AjaxResult getInfo(@PathVariable("taskId") Long taskId) {
        return AjaxResult.success(proTaskService.selectProTaskById(taskId));
    }

    /**
     * 根据工单 ID 查询任务列表
     */
    @ApiOperation("根据工单 ID 查询任务列表")
    @GetMapping("/workorder/{workorderId}")
    public TableDataInfo getByWorkorderId(@PathVariable("workorderId") Long workorderId) {
        List<ProTask> list = proTaskService.selectTasksByWorkorderId(workorderId);
        return getDataTable(list);
    }

    /**
     * 新增生产任务
     */
    @ApiOperation("新增生产任务")
    @PostMapping
    public AjaxResult add(@RequestBody ProTask proTask) {
        // 生成任务编码（这里简单实现，实际应该用编码规则）
        if (proTask.getTaskCode() == null || proTask.getTaskCode().isEmpty()) {
            proTask.setTaskCode("TASK" + System.currentTimeMillis());
        }
        
        if (proTask.getStatus() == null || proTask.getStatus().isEmpty()) {
            proTask.setStatus("NORMAL");
        }
        
        return toAjax(proTaskService.insertProTask(proTask));
    }

    /**
     * 修改生产任务
     */
    @ApiOperation("修改生产任务")
    @PutMapping
    public AjaxResult edit(@RequestBody ProTask proTask) {
        return toAjax(proTaskService.updateProTask(proTask));
    }

    /**
     * 删除生产任务
     */
    @ApiOperation("删除生产任务")
    @DeleteMapping("/{taskIds}")
    public AjaxResult remove(@PathVariable("taskIds") Long[] taskIds) {
        return toAjax(proTaskService.deleteProTaskByIds(taskIds));
    }

    /**
     * 更新任务进度
     */
    @ApiOperation("更新任务进度")
    @PutMapping("/progress/{taskId}")
    public AjaxResult updateProgress(@PathVariable("taskId") Long taskId,
                                     @RequestParam("quantityProduced") Object quantityProduced) {
        // 转换为正确的参数类型
        java.math.BigDecimal qty = null;
        if (quantityProduced instanceof java.math.BigDecimal) {
            qty = (java.math.BigDecimal) quantityProduced;
        } else if (quantityProduced instanceof Number) {
            qty = new java.math.BigDecimal(quantityProduced.toString());
        }
        
        if (qty == null) {
            return AjaxResult.error("无效的数量参数");
        }
        
        return toAjax(proTaskService.updateTaskProgress(taskId, qty, qty, new java.math.BigDecimal("0")));
    }

    /**
     * APS 自动排程
     */
    @ApiOperation("APS 自动排程")
    @PostMapping("/schedule/{workorderId}")
    public AjaxResult autoSchedule(@PathVariable("workorderId") Long workorderId) {
        try {
            int result = proTaskService.autoSchedule(workorderId);
            if (result > 0) {
                return AjaxResult.success("排程成功");
            } else {
                return AjaxResult.error("排程失败");
            }
        } catch (Exception e) {
            return AjaxResult.error("排程异常：" + e.getMessage());
        }
    }
}
