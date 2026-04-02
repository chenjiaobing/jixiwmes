package com.base.modules.wms.mes.service.impl;

import com.base.modules.wms.mes.entity.MesProductionOrder;
import com.base.modules.wms.mes.mapper.MesProductionOrderMapper;
import com.base.modules.wms.mes.service.IMesProductionOrderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: MES 生产工单服务实现
 * @Author: jeecg-boot
 * @Date: 2026-04-01
 * @Version: V1.0
 */
@Slf4j
@Service
public class MesProductionOrderServiceImpl extends ServiceImpl<MesProductionOrderMapper, MesProductionOrder> implements IMesProductionOrderService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean releaseOrder(String orderNo) {
        try {
            MesProductionOrder order = this.getOne(
                new LambdaQueryWrapper<MesProductionOrder>()
                    .eq(MesProductionOrder::getOrderNo, orderNo)
            );
            
            if (order == null) {
                log.error("工单不存在：{}", orderNo);
                return false;
            }
            
            if (!"0".equals(order.getStatus())) {
                log.error("工单状态不允许下达：{}, 当前状态：{}", orderNo, order.getStatus());
                return false;
            }
            
            // 更新状态为已下达
            order.setStatus("1");
            order.setUpdateTime(new Date());
            
            this.updateById(order);
            log.info("工单下达成功：{}", orderNo);
            return true;
        } catch (Exception e) {
            log.error("工单下达失败：{}", orderNo, e);
            throw new RuntimeException("工单下达失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startProduction(String orderNo) {
        try {
            MesProductionOrder order = this.getOne(
                new LambdaQueryWrapper<MesProductionOrder>()
                    .eq(MesProductionOrder::getOrderNo, orderNo)
            );
            
            if (order == null) {
                log.error("工单不存在：{}", orderNo);
                return false;
            }
            
            if (!"1".equals(order.getStatus())) {
                log.error("工单状态不允许开始生产：{}, 当前状态：{}", orderNo, order.getStatus());
                return false;
            }
            
            // 更新状态为生产中，记录实际开始时间
            order.setStatus("2");
            order.setActualStartDate(new Date());
            order.setUpdateTime(new Date());
            
            this.updateById(order);
            log.info("工单开始生产：{}", orderNo);
            return true;
        } catch (Exception e) {
            log.error("工单开始生产失败：{}", orderNo, e);
            throw new RuntimeException("工单开始生产失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean finishReport(String orderNo, Integer completedQty, Integer rejectQty) {
        try {
            MesProductionOrder order = this.getOne(
                new LambdaQueryWrapper<MesProductionOrder>()
                    .eq(MesProductionOrder::getOrderNo, orderNo)
            );
            
            if (order == null) {
                log.error("工单不存在：{}", orderNo);
                return false;
            }
            
            // 更新完成数量和不合格数量
            order.setCompletedQty(order.getCompletedQty() + completedQty);
            order.setRejectQty(order.getRejectQty() + rejectQty);
            order.setUpdateTime(new Date());
            
            // 如果完成数量达到计划数量，标记为已完工
            if (order.getCompletedQty() >= order.getPlanQty()) {
                order.setStatus("3");
                order.setActualEndDate(new Date());
            }
            
            this.updateById(order);
            log.info("工单完工汇报：{}, 完成:{}, 不合格:{}", orderNo, completedQty, rejectQty);
            return true;
        } catch (Exception e) {
            log.error("工单完工汇报失败：{}", orderNo, e);
            throw new RuntimeException("工单完工汇报失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean closeOrder(String orderNo) {
        try {
            MesProductionOrder order = this.getOne(
                new LambdaQueryWrapper<MesProductionOrder>()
                    .eq(MesProductionOrder::getOrderNo, orderNo)
            );
            
            if (order == null) {
                log.error("工单不存在：{}", orderNo);
                return false;
            }
            
            // 关闭工单
            order.setStatus("4");
            order.setUpdateTime(new Date());
            
            this.updateById(order);
            log.info("工单已关闭：{}", orderNo);
            return true;
        } catch (Exception e) {
            log.error("工单关闭失败：{}", orderNo, e);
            throw new RuntimeException("工单关闭失败", e);
        }
    }

    @Override
    public Map<String, Object> getOrderProgress(String orderNo) {
        Map<String, Object> result = new HashMap<>();
        
        MesProductionOrder order = this.getOne(
            new LambdaQueryWrapper<MesProductionOrder>()
                .eq(MesProductionOrder::getOrderNo, orderNo)
        );
        
        if (order != null) {
            result.put("order", order);
            
            // 计算完成率
            double completionRate = 0;
            if (order.getPlanQty() > 0) {
                completionRate = (double) order.getCompletedQty() / order.getPlanQty() * 100;
            }
            result.put("completionRate", String.format("%.2f", completionRate) + "%");
            
            // 计算合格率
            double passRate = 0;
            if (order.getCompletedQty() > 0) {
                passRate = (double) (order.getCompletedQty() - order.getRejectQty()) / order.getCompletedQty() * 100;
            }
            result.put("passRate", String.format("%.2f", passRate) + "%");
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchCreateOrders(List<MesProductionOrder> orders) {
        try {
            for (MesProductionOrder order : orders) {
                // 设置默认值
                order.setStatus("0"); // 待下达
                order.setCompletedQty(0);
                order.setRejectQty(0);
                order.setCreateTime(new Date());
                order.setDelFlag(0);
                
                this.save(order);
            }
            log.info("批量创建工单成功，数量：{}", orders.size());
            return true;
        } catch (Exception e) {
            log.error("批量创建工单失败", e);
            throw new RuntimeException("批量创建工单失败", e);
        }
    }
}
