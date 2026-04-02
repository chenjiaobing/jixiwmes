package com.base.modules.mes.controller;

import com.base.modules.mes.domain.ProWorkorder;
import com.base.modules.mes.service.IProWorkorderService;
import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.common.core.page.TableDataInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 生产工单 Controller
 * 
 * @author jixiwmes
 * @date 2026-03-28
 */
@Api(tags = "生产工单管理")
@RestController
@RequestMapping("/mes/workorder")
public class ProWorkorderController extends BaseController {

    @Autowired
    private IProWorkorderService proWorkorderService;

    /**
     * 查询生产工单列表
     */
    @ApiOperation("查询生产工单列表")
    @GetMapping("/list")
    public TableDataInfo list(ProWorkorder proWorkorder) {
        startPage();
        List<ProWorkorder> list = proWorkorderService.selectProWorkorderList(proWorkorder);
        return getDataTable(list);
    }

    /**
     * 根据 ID 查询生产工单详情
     */
    @ApiOperation("根据 ID 查询生产工单详情")
    @GetMapping("/{workorderId}")
    public AjaxResult getInfo(@PathVariable("workorderId") Long workorderId) {
        return AjaxResult.success(proWorkorderService.getById(workorderId));
    }

    /**
     * 根据工单编码查询
     */
    @ApiOperation("根据工单编码查询")
    @GetMapping("/code/{workorderCode}")
    public AjaxResult getByCode(@PathVariable("workorderCode") String workorderCode) {
        ProWorkorder workorder = proWorkorderService.selectByWorkorderCode(workorderCode);
        if (workorder == null) {
            return AjaxResult.error("工单不存在");
        }
        return AjaxResult.success(workorder);
    }

    /**
     * 新增生产工单
     */
    @ApiOperation("新增生产工单")
    @PostMapping
    public AjaxResult add(@RequestBody ProWorkorder proWorkorder) {
        // 生成工单编码（这里简单实现，实际应该用编码规则）
        if (proWorkorder.getWorkorderCode() == null || proWorkorder.getWorkorderCode().isEmpty()) {
            proWorkorder.setWorkorderCode("WO" + System.currentTimeMillis());
        }
        
        proWorkorder.setStatus("PREPARE");
        return toAjax(proWorkorderService.insertProWorkorder(proWorkorder));
    }

    /**
     * 修改生产工单
     */
    @ApiOperation("修改生产工单")
    @PutMapping
    public AjaxResult edit(@RequestBody ProWorkorder proWorkorder) {
        return toAjax(proWorkorderService.updateProWorkorder(proWorkorder));
    }

    /**
     * 删除生产工单
     */
    @ApiOperation("删除生产工单")
    @DeleteMapping("/{workorderIds}")
    public AjaxResult remove(@PathVariable("workorderIds") Long[] workorderIds) {
        return toAjax(proWorkorderService.deleteProWorkorderByIds(workorderIds));
    }

    /**
     * 确认工单（状态变更为已确认）
     */
    @ApiOperation("确认工单")
    @PutMapping("/confirm/{workorderId}")
    public AjaxResult confirm(@PathVariable("workorderId") Long workorderId) {
        ProWorkorder workorder = proWorkorderService.getById(workorderId);
        if (workorder == null) {
            return AjaxResult.error("工单不存在");
        }
        
        if (!"PREPARE".equals(workorder.getStatus())) {
            return AjaxResult.error("只有准备状态的工单才能确认");
        }
        
        workorder.setStatus("CONFIRMED");
        proWorkorderService.updateProWorkorder(workorder);
        
        return AjaxResult.success("工单已确认");
    }

    /**
     * 更新工单进度
     */
    @ApiOperation("更新工单进度")
    @PutMapping("/progress/{workorderId}")
    public AjaxResult updateProgress(@PathVariable("workorderId") Long workorderId,
                                     @RequestParam("quantityProduced") Object quantityProduced) {
        return toAjax(proWorkorderService.updateWorkorderProgress(workorderId, quantityProduced));
    }
}
