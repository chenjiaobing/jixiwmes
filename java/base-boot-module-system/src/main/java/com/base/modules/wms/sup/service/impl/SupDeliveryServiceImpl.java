package com.base.modules.wms.sup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.sup.entity.SupDeliverySchedule;
import com.base.modules.wms.sup.entity.SupDeliveryNotice;
import com.base.modules.wms.sup.mapper.SupDeliveryScheduleMapper;
import com.base.modules.wms.sup.mapper.SupDeliveryNoticeMapper;
import com.base.modules.wms.sup.service.ISupDeliveryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * <p>
 * 供应商交货管理服务实现类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-01
 */
@Slf4j
@Service
public class SupDeliveryServiceImpl implements ISupDeliveryService {

    @Autowired
    private SupDeliveryScheduleMapper deliveryScheduleMapper;

    @Autowired
    private SupDeliveryNoticeMapper deliveryNoticeMapper;

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createDeliverySchedule(String supplierCode, String deliveryNo, 
                                         String planDeliveryDate, String warehouseCode) {
        log.info("创建交货计划：供应商={}, 交货单号={}, 计划日期={}", supplierCode, deliveryNo, planDeliveryDate);
        
        try {
            // 检查是否已存在
            LambdaQueryWrapper<SupDeliverySchedule> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SupDeliverySchedule::getDeliveryNo, deliveryNo);
            
            List<SupDeliverySchedule> existing = deliveryScheduleMapper.selectList(queryWrapper);
            if (existing != null && !existing.isEmpty()) {
                throw new RuntimeException("交货单号已存在：" + deliveryNo);
            }
            
            // 创建交货计划
            SupDeliverySchedule schedule = new SupDeliverySchedule();
            schedule.setId(UUID.randomUUID().toString().replace("-", ""));
            schedule.setSupplierCode(supplierCode);
            schedule.setDeliveryNo(deliveryNo);
            schedule.setPlanDeliveryDate(DATE_FORMAT.parse(planDeliveryDate));
            schedule.setStatus("PLANNED");
            
            deliveryScheduleMapper.insert(schedule);
            
            log.info("交货计划创建成功：ID={}", schedule.getId());
            return schedule.getId();
            
        } catch (Exception e) {
            log.error("创建交货计划失败", e);
            throw new RuntimeException("创建交货计划失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateDeliveryStatus(String scheduleId, String status, String actualDeliveryDate) {
        log.info("更新交货状态：ID={}, 状态={}, 实际日期={}", scheduleId, status, actualDeliveryDate);
        
        try {
            SupDeliverySchedule schedule = deliveryScheduleMapper.selectById(scheduleId);
            if (schedule == null) {
                throw new RuntimeException("交货计划不存在：" + scheduleId);
            }
            
            schedule.setStatus(status);
            if (actualDeliveryDate != null && !actualDeliveryDate.isEmpty()) {
                schedule.setActualDeliveryDate(DATE_FORMAT.parse(actualDeliveryDate));
            }
            
            deliveryScheduleMapper.updateById(schedule);
            
            log.info("交货状态更新成功：ID={}", scheduleId);
            return true;
            
        } catch (Exception e) {
            log.error("更新交货状态失败：ID={}", scheduleId, e);
            throw new RuntimeException("更新交货状态失败：" + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> queryDeliveryNotices(String supplierCode, 
                                                           String startDate, String endDate) {
        log.info("查询交货通知：供应商={}, 开始日期={}, 结束日期={}", supplierCode, startDate, endDate);
        
        List<Map<String, Object>> result = new ArrayList<>();
        
        try {
            // TODO: 查询 SupDeliveryNotice 表
            // 这里返回模拟数据
            
            Map<String, Object> notice = new HashMap<>();
            notice.put("id", "NOTICE001");
            notice.put("supplierCode", supplierCode);
            notice.put("deliveryNo", "DN20260401001");
            notice.put("planDeliveryDate", startDate);
            notice.put("status", "PENDING");
            notice.put("warehouseCode", "WH001");
            
            result.add(notice);
            
            log.info("交货通知查询完成：数量={}", result.size());
            
        } catch (Exception e) {
            log.error("查询交货通知失败", e);
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmDelivery(String deliveryNo, Integer actualQty, 
                                   Integer passQty, Integer rejectQty) {
        log.info("确认交货：交货单号={}, 实收数量={}, 合格数量={}, 不合格数量={}", 
                 deliveryNo, actualQty, passQty, rejectQty);
        
        try {
            // 查找交货计划
            LambdaQueryWrapper<SupDeliverySchedule> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SupDeliverySchedule::getDeliveryNo, deliveryNo);
            
            List<SupDeliverySchedule> schedules = deliveryScheduleMapper.selectList(queryWrapper);
            if (schedules == null || schedules.isEmpty()) {
                throw new RuntimeException("交货单号不存在：" + deliveryNo);
            }
            
            SupDeliverySchedule schedule = schedules.get(0);
            schedule.setStatus("COMPLETED");
            schedule.setActualDeliveryDate(new Date());
            
            deliveryScheduleMapper.updateById(schedule);
            
            // TODO: 更新库存、生成收货记录等
            
            log.info("交货确认成功：交货单号={}", deliveryNo);
            return true;
            
        } catch (Exception e) {
            log.error("交货确认失败：交货单号={}", deliveryNo, e);
            throw new RuntimeException("交货确认失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelDeliverySchedule(String scheduleId, String cancelReason) {
        log.info("取消交货计划：ID={}, 原因={}", scheduleId, cancelReason);
        
        try {
            SupDeliverySchedule schedule = deliveryScheduleMapper.selectById(scheduleId);
            if (schedule == null) {
                throw new RuntimeException("交货计划不存在：" + scheduleId);
            }
            
            if ("COMPLETED".equals(schedule.getStatus())) {
                throw new RuntimeException("已完成的交货计划不能取消");
            }
            
            schedule.setStatus("CANCELLED");
            deliveryScheduleMapper.updateById(schedule);
            
            log.info("交货计划取消成功：ID={}", scheduleId);
            return true;
            
        } catch (Exception e) {
            log.error("取消交货计划失败：ID={}", scheduleId, e);
            throw new RuntimeException("取消交货计划失败：" + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getDeliveryScheduleDetail(String scheduleId) {
        log.info("查询交货计划详情：ID={}", scheduleId);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            SupDeliverySchedule schedule = deliveryScheduleMapper.selectById(scheduleId);
            if (schedule == null) {
                throw new RuntimeException("交货计划不存在：" + scheduleId);
            }
            
            result.put("id", schedule.getId());
            result.put("supplierCode", schedule.getSupplierCode());
            result.put("deliveryNo", schedule.getDeliveryNo());
            result.put("planDeliveryDate", DATE_FORMAT.format(schedule.getPlanDeliveryDate()));
            result.put("actualDeliveryDate", schedule.getActualDeliveryDate() != null ? 
                       DATE_FORMAT.format(schedule.getActualDeliveryDate()) : null);
            result.put("status", schedule.getStatus());
            
            log.info("交货计划详情查询完成：ID={}", scheduleId);
            
        } catch (Exception e) {
            log.error("查询交货计划详情失败：ID={}", scheduleId, e);
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<String> batchCreateDeliverySchedules(List<Map<String, Object>> schedules) {
        log.info("批量创建交货计划：数量={}", schedules != null ? schedules.size() : 0);
        
        List<String> createdIds = new ArrayList<>();
        
        try {
            for (Map<String, Object> scheduleData : schedules) {
                String id = createDeliverySchedule(
                    (String) scheduleData.get("supplierCode"),
                    (String) scheduleData.get("deliveryNo"),
                    (String) scheduleData.get("planDeliveryDate"),
                    (String) scheduleData.get("warehouseCode")
                );
                createdIds.add(id);
            }
            
            log.info("批量创建交货计划完成：成功{}条", createdIds.size());
            
        } catch (Exception e) {
            log.error("批量创建交货计划失败", e);
            throw new RuntimeException("批量创建交货计划失败：" + e.getMessage());
        }
        
        return createdIds;
    }
}
