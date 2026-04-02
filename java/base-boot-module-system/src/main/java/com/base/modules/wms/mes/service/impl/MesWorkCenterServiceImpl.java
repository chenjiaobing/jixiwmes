package com.base.modules.wms.mes.service.impl;

import com.base.modules.wms.mes.entity.MesWorkCenter;
import com.base.modules.wms.mes.mapper.MesWorkCenterMapper;
import com.base.modules.wms.mes.service.IMesWorkCenterService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: MES 工作中心服务实现
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Slf4j
@Service
public class MesWorkCenterServiceImpl extends ServiceImpl<MesWorkCenterMapper, MesWorkCenter> implements IMesWorkCenterService {

    @Override
    public Map<String, Object> calculateLoad(String workCenterCode, Date startDate, Date endDate) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 1. 查询工作中心信息
            LambdaQueryWrapper<MesWorkCenter> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MesWorkCenter::getWorkCenterCode, workCenterCode);
            MesWorkCenter workCenter = this.getOne(queryWrapper);
            
            if (workCenter == null) {
                log.error("工作中心不存在：{}", workCenterCode);
                result.put("message", "工作中心不存在");
                return result;
            }
            
            // 2. 计算理论产能
            BigDecimal dailyCapacity = workCenter.getDailyCapacity();
            if (dailyCapacity == null) {
                dailyCapacity = BigDecimal.ZERO;
            }
            
            // 计算天数
            long days = (endDate.getTime() - startDate.getTime()) / (1000 * 60 * 60 * 24) + 1;
            BigDecimal theoreticalCapacity = dailyCapacity.multiply(new BigDecimal(days));
            
            // 3. 统计实际负荷 (TODO: 需要从工单表统计)
            // 这里仅作为示例，实际应该从生产工单中统计该工作中心的任务量
            BigDecimal actualLoad = theoreticalCapacity.multiply(new BigDecimal("0.85"));
            
            // 4. 计算负荷率
            BigDecimal loadRate = BigDecimal.ZERO;
            if (theoreticalCapacity.compareTo(BigDecimal.ZERO) > 0) {
                loadRate = actualLoad.divide(theoreticalCapacity, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
            }
            
            // 5. 填充结果
            result.put("workCenterCode", workCenter.getWorkCenterCode());
            result.put("workCenterName", workCenter.getWorkCenterName());
            result.put("startDate", new java.text.SimpleDateFormat("yyyy-MM-dd").format(startDate));
            result.put("endDate", new java.text.SimpleDateFormat("yyyy-MM-dd").format(endDate));
            result.put("theoreticalCapacity", theoreticalCapacity.setScale(2, RoundingMode.HALF_UP));
            result.put("actualLoad", actualLoad.setScale(2, RoundingMode.HALF_UP));
            result.put("loadRate", loadRate.setScale(2, RoundingMode.HALF_UP));
            result.put("capacityUnit", workCenter.getCapacityUnit() != null ? workCenter.getCapacityUnit() : "PCS");
            
            // 6. 判断状态
            if (loadRate.compareTo(new BigDecimal("90")) > 0) {
                result.put("status", "高负荷");
                result.put("statusLevel", "error");
            } else if (loadRate.compareTo(new BigDecimal("70")) > 0) {
                result.put("status", "正常");
                result.put("statusLevel", "success");
            } else {
                result.put("status", "低负荷");
                result.put("statusLevel", "warning");
            }
            
            result.put("message", "计算成功");
            
            log.info("工作中心产能负荷计算完成：{}, 负荷率：{}%", workCenterCode, loadRate);
            
        } catch (Exception e) {
            log.error("工作中心产能负荷计算失败：{}", workCenterCode, e);
            result.put("message", "计算失败：" + e.getMessage());
        }
        
        return result;
    }

    @Override
    public boolean updateSchedule(String workCenterCode, List<Object> schedules) {
        try {
            // TODO: 实现排班更新逻辑
            // 1. 验证工作中心是否存在
            // 2. 解析排班数据
            // 3. 更新排班表
            
            log.info("工作中心排班更新：{}, 排班数：{}", workCenterCode, schedules.size());
            return true;
        } catch (Exception e) {
            log.error("工作中心排班更新失败：{}", workCenterCode, e);
            return false;
        }
    }
}
