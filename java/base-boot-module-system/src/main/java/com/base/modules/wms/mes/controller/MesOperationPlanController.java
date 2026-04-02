package com.base.modules.wms.mes.controller;

import com.base.common.api.vo.Result;
import com.base.modules.wms.mes.entity.MesOperationPlan;
import com.base.modules.wms.mes.service.IMesOperationPlanService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description: MES 工序计划控制器
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Slf4j
@RestController
@RequestMapping("/wms/mes/operationPlan")
public class MesOperationPlanController {

    @Autowired
    private IMesOperationPlanService mesOperationPlanService;

    /**
     * 分页列表查询
     */
    @GetMapping(value = "/list")
    public Result<?> queryPageList(
            MesOperationPlan mesOperationPlan,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        QueryWrapper<MesOperationPlan> queryWrapper = new QueryWrapper<>();
        if (mesOperationPlan.getOrderNo() != null && !mesOperationPlan.getOrderNo().isEmpty()) {
            queryWrapper.eq("order_no", mesOperationPlan.getOrderNo());
        }
        if (mesOperationPlan.getOperationCode() != null && !mesOperationPlan.getOperationCode().isEmpty()) {
            queryWrapper.eq("operation_code", mesOperationPlan.getOperationCode());
        }
        if (mesOperationPlan.getStatus() != null && !mesOperationPlan.getStatus().isEmpty()) {
            queryWrapper.eq("status", mesOperationPlan.getStatus());
        }
        Page<MesOperationPlan> page = new Page<>(pageNo, pageSize);
        IPage<MesOperationPlan> pageList = mesOperationPlanService.page(page, queryWrapper);
        return Result.ok();
    }

    /**
     * 根据工单号查询工序列表
     */
    @GetMapping(value = "/listByOrder")
    public Object listByOrder(@RequestParam(name = "orderNo") String orderNo) {
        List<MesOperationPlan> list = mesOperationPlanService.getOperationsByOrder(orderNo);
        return Result.ok(String.valueOf(list));
    }

    /**
     * 添加
     */
    @PostMapping(value = "/add")
    public Object add(@RequestBody MesOperationPlan mesOperationPlan) {
        mesOperationPlan.setStatus("0"); // 待生产
        mesOperationPlan.setPassQty(0);
        mesOperationPlan.setRejectQty(0);
        mesOperationPlan.setScrapQty(0);
        mesOperationPlanService.save(mesOperationPlan);
        return Result.ok("添加成功！");
    }

    /**
     * 编辑
     */
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Object edit(@RequestBody MesOperationPlan mesOperationPlan) {
        mesOperationPlanService.updateById(mesOperationPlan);
        return Result.ok("编辑成功!");
    }

    /**
     * 通过 id 删除
     */
    @DeleteMapping(value = "/delete")
    public Object delete(@RequestParam(name = "id") String id) {
        mesOperationPlanService.removeById(id);
        return Result.ok("删除成功!");
    }

    /**
     * 批量删除
     */
    @DeleteMapping(value = "/deleteBatch")
    public Object deleteBatch(@RequestParam(name = "ids") String ids) {
        List<String> asList = Arrays.asList(ids.split(","));
        mesOperationPlanService.removeByIds(asList);
        return Result.ok("批量删除成功!");
    }

    /**
     * 通过 id 查询
     */
    @GetMapping(value = "/queryById")
    public Object queryById(@RequestParam(name = "id") String id) {
        MesOperationPlan mesOperationPlan = mesOperationPlanService.getById(id);
        if (mesOperationPlan == null) {
            return Result.error("未找到对应数据");
        }
        return Result.ok(String.valueOf(mesOperationPlan));
    }

    /**
     * 开始工序
     */
    @PostMapping(value = "/start")
    public Object start(@RequestParam(name = "id") String id) {
        boolean success = mesOperationPlanService.startOperation(id);
        if (success) {
            return Result.ok("工序开始成功！");
        } else {
            return Result.error("工序开始失败！");
        }
    }

    /**
     * 暂停工序
     */
    @PostMapping(value = "/pause")
    public Object pause(@RequestParam(name = "id") String id) {
        boolean success = mesOperationPlanService.pauseOperation(id);
        if (success) {
            return Result.ok("工序暂停成功！");
        } else {
            return Result.error("工序暂停失败！");
        }
    }

    /**
     * 恢复工序
     */
    @PostMapping(value = "/resume")
    public Object resume(@RequestParam(name = "id") String id) {
        boolean success = mesOperationPlanService.resumeOperation(id);
        if (success) {
            return Result.ok("工序恢复成功！");
        } else {
            return Result.error("工序恢复失败！");
        }
    }

    /**
     * 完成工序
     */
    @PostMapping(value = "/complete")
    public Object complete(
            @RequestParam(name = "id") String id,
            @RequestParam(name = "passQty") Integer passQty,
            @RequestParam(name = "rejectQty") Integer rejectQty,
            @RequestParam(name = "scrapQty") Integer scrapQty) {
        boolean success = mesOperationPlanService.completeOperation(id, passQty, rejectQty, scrapQty);
        if (success) {
            return Result.ok("工序完成成功！");
        } else {
            return Result.error("工序完成失败！");
        }
    }

    /**
     * 报工
     */
    @PostMapping(value = "/reportWork")
    public Object reportWork(
            @RequestParam(name = "id") String id,
            @RequestParam(name = "actualTime") Double actualTime,
            @RequestParam(name = "operatorCode", required = false) String operatorCode) {
        boolean success = mesOperationPlanService.reportWork(id, actualTime, operatorCode);
        if (success) {
            return Result.ok("报工成功！");
        } else {
            return Result.error("报工失败！");
        }
    }

    /**
     * 获取工序进度
     */
    @GetMapping(value = "/progress")
    public Object getProgress(@RequestParam(name = "id") String id) {
        Map<String, Object> progress = mesOperationPlanService.getOperationProgress(id);
        if (progress != null && !progress.isEmpty()) {
            return Result.ok(String.valueOf(progress));
        } else {
            return Result.error("未找到工序信息");
        }
    }

    /**
     * 批量创建工序计划
     */
    @PostMapping(value = "/batchCreate")
    public Object batchCreate(@RequestBody List<MesOperationPlan> operationPlans) {
        boolean success = mesOperationPlanService.batchCreateOperations(operationPlans);
        if (success) {
            return Result.ok("批量创建成功！");
        } else {
            return Result.error("批量创建失败！");
        }
    }
}
