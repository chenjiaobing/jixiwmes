package com.base.modules.mes.controller;


import com.base.common.core.controller.BaseController;
import com.base.common.core.domain.AjaxResult;
import com.base.modules.mes.domain.EquipmentMaintenance;
import com.base.modules.mes.service.IEquipmentMaintenanceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 设备维护管理 Controller
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Api(tags = "设备维护管理")
@RestController
@RequestMapping("/mes/equipment/maintenance")
public class EquipmentMaintenanceController extends BaseController {
    
    @Autowired
    private IEquipmentMaintenanceService equipmentMaintenanceService;
    
    /**
     * 创建维护工单
     */
    @ApiOperation("创建维护工单")
    @PostMapping("/workorder/create")
    public AjaxResult createMaintenanceWorkOrder(@RequestBody EquipmentMaintenance maintenance) {
        try {
            Map<String, Object> result = equipmentMaintenanceService.createMaintenanceWorkOrder(maintenance);
            return AjaxResult.success((String) result.get("message"), result);
        } catch (Exception e) {
            log.error("创建维护工单失败", e);
            return AjaxResult.error("创建维护工单失败：" + e.getMessage());
        }
    }
    
    /**
     * 执行维护作业
     */
    @ApiOperation("执行维护作业")
    @PostMapping("/workorder/perform")
    public AjaxResult performMaintenance(@RequestParam Long maintenanceId, 
                                          @RequestBody EquipmentMaintenance maintenanceData) {
        try {
            Map<String, Object> result = equipmentMaintenanceService.performMaintenance(maintenanceId, maintenanceData);
            return AjaxResult.success((String) result.get("message"), result);
        } catch (Exception e) {
            log.error("执行维护作业失败", e);
            return AjaxResult.error("执行维护作业失败：" + e.getMessage());
        }
    }
    
    /**
     * 完成维护并验收
     */
    @ApiOperation("完成维护并验收")
    @PostMapping("/workorder/complete")
    public AjaxResult completeAndApprove(@RequestParam Long maintenanceId,
                                          @RequestParam String result,
                                          @RequestParam(required = false) String remark) {
        try {
            Map<String, Object> res = equipmentMaintenanceService.completeAndApprove(maintenanceId, result, remark);
            return AjaxResult.success((String) res.get("message"), res);
        } catch (Exception e) {
            log.error("维护验收失败", e);
            return AjaxResult.error("维护验收失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取维护记录详情
     */
    @ApiOperation("获取维护记录详情")
    @GetMapping("/{maintenanceId}")
    public AjaxResult getMaintenanceDetail(@PathVariable Long maintenanceId) {
        try {
            EquipmentMaintenance maintenance = equipmentMaintenanceService.getMaintenanceDetail(maintenanceId);
            return AjaxResult.success(maintenance);
        } catch (Exception e) {
            log.error("获取维护记录详情失败", e);
            return AjaxResult.error("获取维护记录详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取待执行维护列表
     */
    @ApiOperation("获取待执行维护列表")
    @GetMapping("/pending/{equipmentId}")
    public AjaxResult getPendingMaintenance(@PathVariable Long equipmentId) {
        try {
            List<EquipmentMaintenance> maintenances = equipmentMaintenanceService.getPendingMaintenance(equipmentId);
            return AjaxResult.success(maintenances);
        } catch (Exception e) {
            log.error("获取待执行维护列表失败", e);
            return AjaxResult.error("获取待执行维护列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 维护成本统计
     */
    @ApiOperation("维护成本统计")
    @GetMapping("/analysis/cost")
    public AjaxResult maintenanceCostAnalysis(@RequestParam String startDate,
                                               @RequestParam String endDate,
                                               @RequestParam(required = false) Long equipmentId) {
        try {
            Map<String, Object> result = equipmentMaintenanceService.maintenanceCostAnalysis(
                startDate, endDate, equipmentId);
            return AjaxResult.success(result);
        } catch (Exception e) {
            log.error("维护成本统计失败", e);
            return AjaxResult.error("维护成本统计失败：" + e.getMessage());
        }
    }
    
    /**
     * 设备停机分析
     */
    @ApiOperation("设备停机分析")
    @GetMapping("/analysis/downtime")
    public AjaxResult equipmentDowntimeAnalysis(@RequestParam String startDate,
                                                 @RequestParam String endDate) {
        try {
            Map<String, Object> result = equipmentMaintenanceService.equipmentDowntimeAnalysis(startDate, endDate);
            return AjaxResult.success(result);
        } catch (Exception e) {
            log.error("设备停机分析失败", e);
            return AjaxResult.error("设备停机分析失败：" + e.getMessage());
        }
    }
    
    /**
     * 预防性维护计划生成
     */
    @ApiOperation("预防性维护计划生成")
    @PostMapping("/plan/generate")
    public AjaxResult generatePreventiveMaintenancePlan(@RequestParam Long equipmentId,
                                                         @RequestParam(defaultValue = "12") Integer months) {
        try {
            Map<String, Object> result = equipmentMaintenanceService.generatePreventiveMaintenancePlan(
                equipmentId, months);
            return AjaxResult.success((String) result.get("message"), result);
        } catch (Exception e) {
            log.error("预防性维护计划生成失败", e);
            return AjaxResult.error("预防性维护计划生成失败：" + e.getMessage());
        }
    }
}
