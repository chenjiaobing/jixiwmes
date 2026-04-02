package com.base.modules.mes.controller;

import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.common.core.page.TableDataInfo;
import com.base.modules.mes.domain.ProFeedback;
import com.base.modules.mes.service.IProFeedbackService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 生产报工 Controller
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Api(tags = "生产报工管理")
@RestController
@RequestMapping("/mes/feedback")
public class ProFeedbackController extends BaseController {

    @Autowired
    private IProFeedbackService proFeedbackService;

    /**
     * 查询生产报工列表
     */
    @ApiOperation("查询生产报工列表")
    @GetMapping("/list")
    public TableDataInfo list(ProFeedback proFeedback) {
        startPage();
        List<ProFeedback> list = proFeedbackService.selectProFeedbackList(proFeedback);
        return getDataTable(list);
    }

    /**
     * 根据 ID 查询生产报工详情
     */
    @ApiOperation("根据 ID 查询生产报工详情")
    @GetMapping("/{feedbackId}")
    public AjaxResult getInfo(@PathVariable("feedbackId") Long feedbackId) {
        return AjaxResult.success(proFeedbackService.selectProFeedbackById(feedbackId));
    }

    /**
     * 根据工单 ID 查询报工记录
     */
    @ApiOperation("根据工单 ID 查询报工记录")
    @GetMapping("/workorder/{workorderId}")
    public TableDataInfo getByWorkorderId(@PathVariable("workorderId") Long workorderId) {
        List<ProFeedback> list = proFeedbackService.selectFeedbacksByWorkorderId(workorderId);
        return getDataTable(list);
    }

    /**
     * 根据任务 ID 查询报工记录
     */
    @ApiOperation("根据任务 ID 查询报工记录")
    @GetMapping("/task/{taskId}")
    public TableDataInfo getByTaskId(@PathVariable("taskId") Long taskId) {
        List<ProFeedback> list = proFeedbackService.selectFeedbacksByTaskId(taskId);
        return getDataTable(list);
    }

    /**
     * 新增生产报工
     */
    @ApiOperation("新增生产报工")
    @PostMapping
    public AjaxResult add(@RequestBody ProFeedback proFeedback) {
        // 默认报工类型：手动
        if (proFeedback.getFeedbackType() == null || proFeedback.getFeedbackType().isEmpty()) {
            proFeedback.setFeedbackType("MANUAL");
        }
        
        return toAjax(proFeedbackService.insertProFeedback(proFeedback));
    }

    /**
     * 修改生产报工
     */
    @ApiOperation("修改生产报工")
    @PutMapping
    public AjaxResult edit(@RequestBody ProFeedback proFeedback) {
        return toAjax(proFeedbackService.updateProFeedback(proFeedback));
    }

    /**
     * 删除生产报工
     */
    @ApiOperation("删除生产报工")
    @DeleteMapping("/{feedbackIds}")
    public AjaxResult remove(@PathVariable("feedbackIds") Long[] feedbackIds) {
        return toAjax(proFeedbackService.deleteProFeedbackByIds(feedbackIds));
    }

    /**
     * 审核报工
     */
    @ApiOperation("审核报工")
    @PutMapping("/approve/{feedbackId}")
    public AjaxResult approve(@PathVariable("feedbackId") Long feedbackId,
                              @RequestParam("status") String status) {
        try {
            int result = proFeedbackService.approveFeedback(feedbackId, status);
            if (result > 0) {
                return AjaxResult.success("审核成功");
            } else {
                return AjaxResult.error("审核失败");
            }
        } catch (Exception e) {
            log.error("审核报工失败", e);
            return AjaxResult.error("审核失败：" + e.getMessage());
        }
    }

    /**
     * 提交报工
     */
    @ApiOperation("提交报工")
    @PutMapping("/submit/{feedbackId}")
    public AjaxResult submit(@PathVariable("feedbackId") Long feedbackId) {
        try {
            int result = proFeedbackService.submitFeedback(feedbackId);
            if (result > 0) {
                return AjaxResult.success("提交成功");
            } else {
                return AjaxResult.error("提交失败");
            }
        } catch (Exception e) {
            log.error("提交报工失败", e);
            return AjaxResult.error("提交失败：" + e.getMessage());
        }
    }

    /**
     * 扫码报工
     */
    @ApiOperation("扫码报工")
    @PostMapping("/scan")
    public AjaxResult scanFeedback(@RequestBody ProFeedback proFeedback) {
        try {
            // 设置报工类型为扫码
            proFeedback.setFeedbackType("SCAN");
            
            // 生成报工单编码
            if (proFeedback.getFeedbackCode() == null || proFeedback.getFeedbackCode().isEmpty()) {
                proFeedback.setFeedbackCode("SCAN" + System.currentTimeMillis());
            }
            
            int result = proFeedbackService.insertProFeedback(proFeedback);
            if (result > 0) {
                return AjaxResult.success("扫码报工成功");
            } else {
                return AjaxResult.error("扫码报工失败");
            }
        } catch (Exception e) {
            log.error("扫码报工失败", e);
            return AjaxResult.error("扫码报工失败：" + e.getMessage());
        }
    }
}
