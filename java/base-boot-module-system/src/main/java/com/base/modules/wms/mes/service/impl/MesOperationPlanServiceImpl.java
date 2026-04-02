package com.base.modules.wms.mes.service.impl;

import com.base.modules.wms.mes.entity.MesOperationPlan;
import com.base.modules.wms.mes.mapper.MesOperationPlanMapper;
import com.base.modules.wms.mes.service.IMesOperationPlanService;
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
 * @Description: MES 工序计划服务实现
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Slf4j
@Service
public class MesOperationPlanServiceImpl extends ServiceImpl<MesOperationPlanMapper, MesOperationPlan> implements IMesOperationPlanService {

    @Override
    public List<MesOperationPlan> getOperationsByOrder(String orderNo) {
        LambdaQueryWrapper<MesOperationPlan> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MesOperationPlan::getOrderNo, orderNo)
                    .orderByAsc(MesOperationPlan::getOperationSeq);
        return this.list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startOperation(String id) {
        try {
            MesOperationPlan operation = this.getById(id);
            if (operation == null) {
                log.error("工序不存在：{}", id);
                return false;
            }
            
            if (!"0".equals(operation.getStatus())) {
                log.error("工序状态不允许开始：{}, 当前状态：{}", id, operation.getStatus());
                return false;
            }
            
            // 更新状态为生产中，记录实际开始时间
            operation.setStatus("1");
            operation.setActualStartTime(new Date());
            operation.setUpdateTime(new Date());
            
            this.updateById(operation);
            log.info("工序开始生产：{}, 工序：{}", operation.getOrderNo(), operation.getOperationName());
            return true;
        } catch (Exception e) {
            log.error("工序开始失败：{}", id, e);
            throw new RuntimeException("工序开始失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean pauseOperation(String id) {
        try {
            MesOperationPlan operation = this.getById(id);
            if (operation == null) {
                log.error("工序不存在：{}", id);
                return false;
            }
            
            if (!"1".equals(operation.getStatus())) {
                log.error("工序状态不允许暂停：{}, 当前状态：{}", id, operation.getStatus());
                return false;
            }
            
            // 更新状态为已暂停
            operation.setStatus("3");
            operation.setUpdateTime(new Date());
            
            this.updateById(operation);
            log.info("工序已暂停：{}, 工序：{}", operation.getOrderNo(), operation.getOperationName());
            return true;
        } catch (Exception e) {
            log.error("工序暂停失败：{}", id, e);
            throw new RuntimeException("工序暂停失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean resumeOperation(String id) {
        try {
            MesOperationPlan operation = this.getById(id);
            if (operation == null) {
                log.error("工序不存在：{}", id);
                return false;
            }
            
            if (!"3".equals(operation.getStatus())) {
                log.error("工序状态不允许恢复：{}, 当前状态：{}", id, operation.getStatus());
                return false;
            }
            
            // 更新状态为生产中
            operation.setStatus("1");
            operation.setUpdateTime(new Date());
            
            this.updateById(operation);
            log.info("工序恢复生产：{}, 工序：{}", operation.getOrderNo(), operation.getOperationName());
            return true;
        } catch (Exception e) {
            log.error("工序恢复失败：{}", id, e);
            throw new RuntimeException("工序恢复失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeOperation(String id, Integer passQty, Integer rejectQty, Integer scrapQty) {
        try {
            MesOperationPlan operation = this.getById(id);
            if (operation == null) {
                log.error("工序不存在：{}", id);
                return false;
            }
            
            if (!"1".equals(operation.getStatus())) {
                log.error("工序状态不允许完成：{}, 当前状态：{}", id, operation.getStatus());
                return false;
            }
            
            // 验证数量关系
            int totalQty = passQty + rejectQty + scrapQty;
            if (totalQty != operation.getPlanQty()) {
                String errorMsg = String.format("数量不匹配！计划:%d, 合格:%d, 不合格:%d, 报废:%d, 合计:%d", 
                    operation.getPlanQty(), passQty, rejectQty, scrapQty, totalQty);
                log.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }
            
            // 更新数量统计
            operation.setPassQty(passQty);
            operation.setRejectQty(rejectQty);
            operation.setScrapQty(scrapQty);
            operation.setStatus("2"); // 已完成
            operation.setActualEndTime(new Date());
            operation.setUpdateTime(new Date());
            
            this.updateById(operation);
            log.info("工序完成：{}, 合格:{}, 不合格:{}, 报废:{}", 
                operation.getOperationName(), passQty, rejectQty, scrapQty);
            return true;
        } catch (Exception e) {
            log.error("工序完成失败：{}", id, e);
            throw new RuntimeException("工序完成失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reportWork(String id, Double actualTime, String operatorCode) {
        try {
            MesOperationPlan operation = this.getById(id);
            if (operation == null) {
                log.error("工序不存在：{}", id);
                return false;
            }
            
            // 累加工时
            Double currentActualTime = operation.getActualTime();
            if (currentActualTime == null) {
                currentActualTime = 0.0;
            }
            operation.setActualTime(currentActualTime + actualTime);
            operation.setUpdateTime(new Date());
            
            // TODO: 记录操作工信息 (需要关联操作工表)
            log.info("工序报工：{}, 工时:{}分钟，操作工:{}", operation.getOperationName(), actualTime, operatorCode);
            
            this.updateById(operation);
            return true;
        } catch (Exception e) {
            log.error("工序报工失败：{}", id, e);
            throw new RuntimeException("工序报工失败", e);
        }
    }

    @Override
    public Map<String, Object> getOperationProgress(String id) {
        Map<String, Object> result = new HashMap<>();
        
        MesOperationPlan operation = this.getById(id);
        if (operation != null) {
            result.put("operation", operation);
            
            // 计算完成率
            double completionRate = 0;
            if (operation.getPlanQty() > 0) {
                int actualQty = operation.getPassQty() + operation.getRejectQty() + operation.getScrapQty();
                completionRate = (double) actualQty / operation.getPlanQty() * 100;
            }
            result.put("completionRate", String.format("%.2f", completionRate) + "%");
            
            // 计算合格率
            double passRate = 0;
            if (operation.getPassQty() + operation.getRejectQty() > 0) {
                passRate = (double) operation.getPassQty() / (operation.getPassQty() + operation.getRejectQty()) * 100;
            }
            result.put("passRate", String.format("%.2f", passRate) + "%");
            
            // 计算工时达成率
            double timeRate = 0;
            if (operation.getStandardTime() != null && operation.getStandardTime() > 0 && operation.getActualTime() != null) {
                timeRate = (double) operation.getActualTime() / operation.getStandardTime() * 100;
            }
            result.put("timeRate", String.format("%.2f", timeRate) + "%");
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchCreateOperations(List<MesOperationPlan> operationPlans) {
        try {
            for (MesOperationPlan operation : operationPlans) {
                // 设置默认值
                operation.setStatus("0"); // 待生产
                operation.setPassQty(0);
                operation.setRejectQty(0);
                operation.setScrapQty(0);
                operation.setActualTime(0.0);
                operation.setCreateTime(new Date());
                operation.setDelFlag(0);
                
                this.save(operation);
            }
            log.info("批量创建工序计划成功，数量：{}", operationPlans.size());
            return true;
        } catch (Exception e) {
            log.error("批量创建工序计划失败", e);
            throw new RuntimeException("批量创建工序计划失败", e);
        }
    }
}
