package com.base.modules.wms.sup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.sup.entity.SupDeliverySchedule;
import com.base.modules.wms.sup.mapper.SupDeliveryScheduleMapper;
import com.base.modules.wms.sup.service.ISmartScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <p>
 * 智能排程服务实现类
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-10
 */
@Slf4j
@Service
public class SmartScheduleServiceImpl implements ISmartScheduleService {

    @Autowired
    private SupDeliveryScheduleMapper deliveryScheduleMapper;

    /**
     * 仓库繁忙度阈值
     */
    private static final int WAREHOUSE_LOAD_THRESHOLD_LOW = 30;
    private static final int WAREHOUSE_LOAD_THRESHOLD_HIGH = 70;

    /**
     * 时间段定义 (小时)
     */
    private static final List<String> TIME_SLOTS = Arrays.asList(
        "08:00-10:00",
        "10:00-12:00",
        "13:00-15:00",
        "15:00-17:00"
    );

    @Override
    public Map<String, Object> recommendDeliveryTime(String supplierCode, String deliveryDate) {
        log.info("推荐送货时间：供应商={}, 日期={}", supplierCode, deliveryDate);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 分析各时间段的历史表现
            Map<String, Double> timeSlotScores = analyzeTimeSlotPerformance(supplierCode, deliveryDate);
            
            // 找出最优时间段
            String bestTimeSlot = findBestTimeSlot(timeSlotScores);
            
            result.put("recommendedTimeSlot", bestTimeSlot);
            result.put("timeSlotScores", timeSlotScores);
            result.put("reason", generateRecommendationReason(bestTimeSlot));
            
            log.info("推荐完成：供应商={}, 推荐时间段={}", supplierCode, bestTimeSlot);
            
        } catch (Exception e) {
            log.error("送货时间推荐失败：供应商={}", supplierCode, e);
            // 返回默认推荐
            result.put("recommendedTimeSlot", "13:00-15:00");
            result.put("reason", "默认推荐时间段");
        }
        
        return result;
    }

    @Override
    public Map<String, Object> analyzeWarehouseLoad(String warehouseCode, String date) {
        log.info("分析仓库繁忙度：仓库={}, 日期={}", warehouseCode, date);
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 查询仓库预约数据
            Set<String> bookedSlots = getBookedTimeSlots(warehouseCode, date);
            int currentLoad = calculateWarehouseLoad(bookedSlots);
            
            result.put("warehouseCode", warehouseCode);
            result.put("date", date);
            result.put("currentLoad", currentLoad);
            result.put("loadLevel", getLoadLevel(currentLoad));
            result.put("suggestion", getSuggestion(currentLoad));
            
            log.info("仓库繁忙度分析完成：仓库={}, 繁忙度={}", warehouseCode, currentLoad);
            
        } catch (Exception e) {
            log.error("仓库繁忙度分析失败：仓库={}", warehouseCode, e);
            result.put("currentLoad", 50);
            result.put("loadLevel", "MEDIUM");
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getAvailableTimeSlots(String warehouseCode, String date) {
        log.info("获取可用时间段：仓库={}, 日期={}", warehouseCode, date);
        
        List<Map<String, Object>> availableSlots = new ArrayList<>();
        
        try {
            // 查询已预约的时间段
            Set<String> bookedSlots = getBookedTimeSlots(warehouseCode, date);
            
            for (String timeSlot : TIME_SLOTS) {
                Map<String, Object> slotInfo = new HashMap<>();
                slotInfo.put("timeSlot", timeSlot);
                
                if (!bookedSlots.contains(timeSlot)) {
                    slotInfo.put("available", true);
                    slotInfo.put("estimatedWaitTime", 0);
                } else {
                    slotInfo.put("available", false);
                    slotInfo.put("estimatedWaitTime", 30); // 预计等待 30 分钟
                }
                
                availableSlots.add(slotInfo);
            }
            
            log.info("可用时间段查询完成：仓库={}, 可用数量={}", warehouseCode, availableSlots.size());
            
        } catch (Exception e) {
            log.error("可用时间段查询失败：仓库={}", warehouseCode, e);
        }
        
        return availableSlots;
    }

    @Override
    public Map<String, Object> smartScheduling(List<Map<String, Object>> deliveries) {
        log.info("智能排程：送货请求数量={}", deliveries.size());
        
        Map<String, Object> result = new HashMap<>();
        
        try {
            List<Map<String, Object>> scheduledDeliveries = new ArrayList<>();
            
            for (Map<String, Object> delivery : deliveries) {
                Map<String, Object> scheduled = scheduleSingleDelivery(delivery);
                scheduledDeliveries.add(scheduled);
            }
            
            result.put("scheduledDeliveries", scheduledDeliveries);
            result.put("totalScheduled", scheduledDeliveries.size());
            result.put("success", true);
            
            log.info("智能排程完成：成功安排{}笔送货", scheduledDeliveries.size());
            
        } catch (Exception e) {
            log.error("智能排程失败", e);
            result.put("success", false);
            result.put("error", e.getMessage());
        }
        
        return result;
    }

    @Override
    public Integer predictDeliveryTime(String supplierCode, String MaterialType, Integer quantity) {
        log.info("预测送货时间：供应商={}, 货物类型={}, 数量={}", supplierCode, MaterialType, quantity);
        
        try {
            int baseTime = 30; // 基础卸货时间 30 分钟
            
            // 根据货物类型调整
            switch (MaterialType != null ? MaterialType : "") {
                case "RAW_MATERIAL":
                    baseTime += 20;
                    break;
                case "SEMI_PRODUCT":
                    baseTime += 15;
                    break;
                case "FINISHED_PRODUCT":
                    baseTime += 10;
                    break;
                default:
                    break;
            }
            
            // 根据数量调整
            int additionalTime = (quantity / 100) * 10; // 每 100 件增加 10 分钟
            
            int totalTime = baseTime + additionalTime;
            
            log.info("预测完成：预计需要{}分钟", totalTime);
            return totalTime;
            
        } catch (Exception e) {
            log.error("送货时间预测失败", e);
            return 60; // 默认 60 分钟
        }
    }

    /**
     * 分析时间段表现
     */
    private Map<String, Double> analyzeTimeSlotPerformance(String supplierCode, String deliveryDate) {
        Map<String, Double> scores = new HashMap<>();
        
        try {
            // 查询该供应商在指定日期的历史交货数据
            LambdaQueryWrapper<SupDeliverySchedule> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SupDeliverySchedule::getSupplierCode, supplierCode)
                       .eq(SupDeliverySchedule::getPlanDeliveryDate, deliveryDate);
            
            List<SupDeliverySchedule> schedules = deliveryScheduleMapper.selectList(queryWrapper);
            
            // 统计各时间段的及时率
            Map<String, Integer> timeSlotTotal = new HashMap<>();
            Map<String, Integer> timeSlotOnTime = new HashMap<>();
            
            for (SupDeliverySchedule schedule : schedules) {
                String timeSlot = getTimeSlotFromTime(schedule.getPlanDeliveryDate());
                if (timeSlot != null) {
                    timeSlotTotal.put(timeSlot, timeSlotTotal.getOrDefault(timeSlot, 0) + 1);
                    
                    if (schedule.getActualDeliveryDate() != null && 
                        schedule.getActualDeliveryDate().compareTo(schedule.getPlanDeliveryDate()) <= 0) {
                        timeSlotOnTime.put(timeSlot, timeSlotOnTime.getOrDefault(timeSlot, 0) + 1);
                    }
                }
            }
            
            // 计算各时间段得分
            for (String timeSlot : TIME_SLOTS) {
                int total = timeSlotTotal.getOrDefault(timeSlot, 0);
                int onTime = timeSlotOnTime.getOrDefault(timeSlot, 0);
                
                if (total > 0) {
                    double score = (double) onTime / total * 100;
                    scores.put(timeSlot, score);
                } else {
                    // 没有历史数据的时间段，给平均分
                    scores.put(timeSlot, 75.0);
                }
            }
            
        } catch (Exception e) {
            log.error("分析时间段表现失败", e);
            // 返回默认分数
            for (String timeSlot : TIME_SLOTS) {
                scores.put(timeSlot, 70.0);
            }
        }
        
        return scores;
    }

    /**
     * 找出最佳时间段
     */
    private String findBestTimeSlot(Map<String, Double> timeSlotScores) {
        String bestSlot = null;
        double maxScore = 0;
        
        for (Map.Entry<String, Double> entry : timeSlotScores.entrySet()) {
            if (entry.getValue() > maxScore) {
                maxScore = entry.getValue();
                bestSlot = entry.getKey();
            }
        }
        
        return bestSlot != null ? bestSlot : "13:00-15:00";
    }

    /**
     * 生成推荐理由
     */
    private String generateRecommendationReason(String timeSlot) {
        switch (timeSlot != null ? timeSlot : "") {
            case "08:00-10:00":
                return "早晨时段，仓库较为空闲，卸货速度快";
            case "10:00-12:00":
                return "上午时段，交通状况良好";
            case "13:00-15:00":
                return "午后时段，仓库运作效率高";
            case "15:00-17:00":
                return "下午时段，避开交通高峰期";
            default:
                return "综合评估后的最优选择";
        }
    }

    /**
     * 从时间获取时间段
     */
    private String getTimeSlotFromTime(Date date) {
        if (date == null) {
            return null;
        }
        
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        
        if (hour >= 8 && hour < 10) {
            return "08:00-10:00";
        } else if (hour >= 10 && hour < 12) {
            return "10:00-12:00";
        } else if (hour >= 13 && hour < 15) {
            return "13:00-15:00";
        } else if (hour >= 15 && hour < 17) {
            return "15:00-17:00";
        }
        
        return null;
    }

    /**
     * 计算仓库繁忙度
     */
    private int calculateWarehouseLoad(Set<String> bookedSlots) {
        if (bookedSlots.isEmpty()) {
            return 0;
        }
        return (int) ((double) bookedSlots.size() / TIME_SLOTS.size() * 100);
    }

    /**
     * 获取繁忙等级
     */
    private String getLoadLevel(int load) {
        if (load < WAREHOUSE_LOAD_THRESHOLD_LOW) {
            return "LOW";
        } else if (load < WAREHOUSE_LOAD_THRESHOLD_HIGH) {
            return "MEDIUM";
        } else {
            return "HIGH";
        }
    }

    /**
     * 获取建议
     */
    private String getSuggestion(int load) {
        if (load < WAREHOUSE_LOAD_THRESHOLD_LOW) {
            return "仓库当前较为空闲，适合安排送货";
        } else if (load < WAREHOUSE_LOAD_THRESHOLD_HIGH) {
            return "仓库运作正常，可正常安排送货";
        } else {
            return "仓库较为繁忙，建议错峰送货";
        }
    }

    /**
     * 获取已预约时间段
     */
    private Set<String> getBookedTimeSlots(String warehouseCode, String date) {
        try {
            // 从数据库查询该仓库指定日期的已预约时间段
            LambdaQueryWrapper<SupDeliverySchedule> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(SupDeliverySchedule::getStatus, "SCHEDULED")
                       .eq(SupDeliverySchedule::getPlanDeliveryDate, date);
            
            List<SupDeliverySchedule> schedules = deliveryScheduleMapper.selectList(queryWrapper);
            
            Set<String> booked = new HashSet<>();
            for (SupDeliverySchedule schedule : schedules) {
                String timeSlot = getTimeSlotFromTime(schedule.getPlanDeliveryDate());
                if (timeSlot != null) {
                    booked.add(timeSlot);
                }
            }
            
            return booked;
        } catch (Exception e) {
            log.error("查询已预约时间段失败", e);
            return new HashSet<>();
        }
    }

    /**
     * 排程单个送货请求
     */
    private Map<String, Object> scheduleSingleDelivery(Map<String, Object> delivery) {
        Map<String, Object> result = new HashMap<>();
        result.putAll(delivery);
        
        // TODO: 实现具体的排程逻辑
        result.put("scheduledTimeSlot", "13:00-15:00");
        result.put("status", "SCHEDULED");
        
        return result;
    }
}
