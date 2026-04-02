package com.base.modules.wms.mes.controller;


import com.base.common.api.vo.Result;
import com.base.modules.wms.mes.entity.MesWorkCenter;
import com.base.modules.wms.mes.service.IMesWorkCenterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Description: MES 工作中心控制器
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Slf4j
@Api(tags = "MES 工作中心管理")
@RestController
@RequestMapping("/wms/mes/workCenter")
public class MesWorkCenterController {

    @Autowired
    private IMesWorkCenterService workCenterService;

    /**
     * 分页列表查询
     */
    @ApiOperation(value = "工作中心分页列表", notes = "工作中心分页列表")
    @GetMapping(value = "/list")
    public Result<?> list(MesWorkCenter workCenter,
                          @RequestParam(defaultValue = "1") Integer pageNo,
                          @RequestParam(defaultValue = "10") Integer pageSize) {
        // TODO: 实现分页查询逻辑
        return Result.ok(null);
    }

    /**
     * 根据 ID 查询
     */
    @ApiOperation(value = "根据 ID 查询", notes = "根据 ID 查询")
    @GetMapping(value = "/queryById")
    public Result<?> queryById(@RequestParam(name = "id") String id) {
        MesWorkCenter workCenter = workCenterService.getById(id);
        if (workCenter == null) {
            return Result.error("未找到对应数据");
        }
        return Result.ok(String.valueOf(workCenter));
    }

    /**
     * 添加
     */
    @ApiOperation(value = "添加工作中心", notes = "添加工作中心")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody MesWorkCenter workCenter) {
        workCenterService.save(workCenter);
        return Result.ok("添加成功！");
    }

    /**
     * 编辑
     */
    @ApiOperation(value = "编辑工作中心", notes = "编辑工作中心")
    @PutMapping(value = "/edit")
    public Result<?> edit(@RequestBody MesWorkCenter workCenter) {
        workCenterService.updateById(workCenter);
        return Result.ok("编辑成功！");
    }

    /**
     * 删除
     */
    @ApiOperation(value = "删除工作中心", notes = "删除工作中心")
    @DeleteMapping(value = "/delete")
    public Result<?> delete(@RequestParam(name = "id") String id) {
        workCenterService.removeById(id);
        return Result.ok("删除成功!");
    }

    /**
     * 批量删除
     */
    @ApiOperation(value = "批量删除工作中心", notes = "批量删除工作中心")
    @DeleteMapping(value = "/deleteBatch")
    public Result<?> deleteBatch(@RequestParam(name = "ids") String ids) {
        List<String> idList = java.util.Arrays.asList(ids.split(","));
        workCenterService.removeByIds(idList);
        return Result.ok("批量删除成功!");
    }

    /**
     * 查询产能负荷
     */
    @ApiOperation(value = "查询产能负荷", notes = "查询产能负荷")
    @GetMapping(value = "/load/{workCenterCode}")
    public Object getLoad(
            @PathVariable String workCenterCode,
            @RequestParam(name = "startDate") String startDate,
            @RequestParam(name = "endDate") String endDate) {
        
        try {
            java.util.Date start = new java.text.SimpleDateFormat("yyyy-MM-dd").parse(startDate);
            java.util.Date end = new java.text.SimpleDateFormat("yyyy-MM-dd").parse(endDate);
            
            java.util.Map<String, Object> load = workCenterService.calculateLoad(workCenterCode, start, end);
            return Result.ok(load.toString());
        } catch (Exception e) {
            log.error("查询产能负荷失败：{}", workCenterCode, e);
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 更新排班计划
     */
    @ApiOperation(value = "更新排班计划", notes = "更新排班计划")
    @PostMapping(value = "/schedule")
    public Result<Object> updateSchedule(
            @RequestParam(name = "workCenterCode") String workCenterCode,
            @RequestBody List<Object> schedules) {
        
        boolean success = workCenterService.updateSchedule(workCenterCode, schedules);
        if (success) {
            return (Result<Object>) Result.ok("排班更新成功！");
        } else {
            return Result.error("排班更新失败！");
        }
    }
}
