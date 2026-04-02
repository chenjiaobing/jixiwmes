package com.base.modules.wms.mes.controller;

import com.base.common.api.vo.Result;
import com.base.modules.wms.mes.entity.MesProductionOrder;
import com.base.modules.wms.mes.service.IMesProductionOrderService;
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
 * @Description: MES 生产工单控制器
 * @Author: jeecg-boot
 * @Date: 2026-04-01
 * @Version: V1.0
 */
@Slf4j
@RestController
@RequestMapping("/wms/mes/productionOrder")
public class MesProductionOrderController {

    @Autowired
    private IMesProductionOrderService mesProductionOrderService;

    /**
     * 分页列表查询
     *
     * @param mesProductionOrder
     * @param pageNo
     * @param pageSize
     * @return
     */
    @GetMapping(value = "/list")
    public Object queryPageList(
            MesProductionOrder mesProductionOrder,
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        QueryWrapper<MesProductionOrder> queryWrapper = new QueryWrapper<>();
        if (mesProductionOrder.getOrderNo() != null && !mesProductionOrder.getOrderNo().isEmpty()) {
            queryWrapper.like("order_no", mesProductionOrder.getOrderNo());
        }
        if (mesProductionOrder.getProductCode() != null && !mesProductionOrder.getProductCode().isEmpty()) {
            queryWrapper.eq("product_code", mesProductionOrder.getProductCode());
        }
        if (mesProductionOrder.getStatus() != null && !mesProductionOrder.getStatus().isEmpty()) {
            queryWrapper.eq("status", mesProductionOrder.getStatus());
        }
        Page<MesProductionOrder> page = new Page<>(pageNo, pageSize);
        IPage<MesProductionOrder> pageList = mesProductionOrderService.page(page, queryWrapper);
        return Result.<IPage<MesProductionOrder>>ok(String.valueOf(pageList));
    }

    /**
     * 添加
     *
     * @param mesProductionOrder
     * @return
     */
    @PostMapping(value = "/add")
    public Object add(@RequestBody MesProductionOrder mesProductionOrder) {
        mesProductionOrder.setStatus("0"); // 待下达
        mesProductionOrder.setCompletedQty(0);
        mesProductionOrder.setRejectQty(0);
        mesProductionOrderService.save(mesProductionOrder);
        return Result.ok("添加成功！");
    }

    /**
     * 编辑
     *
     * @param mesProductionOrder
     * @return
     */
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Object edit(@RequestBody MesProductionOrder mesProductionOrder) {
        mesProductionOrderService.updateById(mesProductionOrder);
        return Result.ok("编辑成功!");
    }

    /**
     * 通过 id 删除
     *
     * @param id
     * @return
     */
    @DeleteMapping(value = "/delete")
    public Object delete(@RequestParam(name = "id") String id) {
        mesProductionOrderService.removeById(id);
        return Result.ok("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @DeleteMapping(value = "/deleteBatch")
    public Object deleteBatch(@RequestParam(name = "ids") String ids) {
        List<String> asList = Arrays.asList(ids.split(","));
        mesProductionOrderService.removeByIds(asList);
        return Result.ok("批量删除成功!");
    }

    /**
     * 通过 id 查询
     *
     * @param id
     * @return
     */
    @GetMapping(value = "/queryById")
    public Object queryById(@RequestParam(name = "id") String id) {
        MesProductionOrder mesProductionOrder = mesProductionOrderService.getById(id);
        if (mesProductionOrder == null) {
            return Result.error("未找到对应数据");
        }
        return Result.ok(String.valueOf(mesProductionOrder));
    }

    /**
     * 下达工单
     *
     * @param orderNo 工单编号
     * @return
     */
    @PostMapping(value = "/release")
    public Object release(@RequestParam(name = "orderNo") String orderNo) {
        boolean success = mesProductionOrderService.releaseOrder(orderNo);
        if (success) {
            return Result.ok("工单下达成功！");
        } else {
            return Result.error("工单下达失败！");
        }
    }

    /**
     * 开始生产
     *
     * @param orderNo 工单编号
     * @return
     */
    @PostMapping(value = "/start")
    public Object start(@RequestParam(name = "orderNo") String orderNo) {
        boolean success = mesProductionOrderService.startProduction(orderNo);
        if (success) {
            return Result.ok("开始生产成功！");
        } else {
            return Result.error("开始生产失败！");
        }
    }

    /**
     * 完工汇报
     *
     * @param orderNo      工单编号
     * @param completedQty 完成数量
     * @param rejectQty    不合格数量
     * @return
     */
    @PostMapping(value = "/finishReport")
    public Object finishReport(
            @RequestParam(name = "orderNo") String orderNo,
            @RequestParam(name = "completedQty") Integer completedQty,
            @RequestParam(name = "rejectQty") Integer rejectQty) {
        boolean success = mesProductionOrderService.finishReport(orderNo, completedQty, rejectQty);
        if (success) {
            return Result.ok("完工汇报成功！");
        } else {
            return Result.error("完工汇报失败！");
        }
    }

    /**
     * 关闭工单
     *
     * @param orderNo 工单编号
     * @return
     */
    @PostMapping(value = "/close")
    public Object close(@RequestParam(name = "orderNo") String orderNo) {
        boolean success = mesProductionOrderService.closeOrder(orderNo);
        if (success) {
            return Result.ok("工单关闭成功！");
        } else {
            return Result.error("工单关闭失败！");
        }
    }

    /**
     * 获取工单进度
     *
     * @param orderNo 工单编号
     * @return
     */
    @GetMapping(value = "/progress")
    public Object getProgress(@RequestParam(name = "orderNo") String orderNo) {
        Map<String, Object> progress = mesProductionOrderService.getOrderProgress(orderNo);
        if (progress != null && !progress.isEmpty()) {
            return Result.<Map<String, Object>>ok(String.valueOf(progress));
        } else {
            return Result.error("未找到工单信息");
        }
    }

    /**
     * 批量创建工单
     *
     * @param orders 工单列表
     * @return
     */
    @PostMapping(value = "/batchCreate")
    public Object batchCreate(@RequestBody List<MesProductionOrder> orders) {
        boolean success = mesProductionOrderService.batchCreateOrders(orders);
        if (success) {
            return Result.ok("批量创建成功！");
        } else {
            return Result.error("批量创建失败！");
        }
    }
}
