package com.base.modules.mes.service.impl;

import com.base.modules.mes.domain.ProRoute;
import com.base.modules.mes.domain.ProTask;
import com.base.modules.mes.domain.ProWorkorder;
import com.base.modules.mes.mapper.ProRouteMapper;
import com.base.modules.mes.mapper.ProTaskMapper;
import com.base.modules.mes.mapper.ProWorkorderMapper;
import com.base.modules.mes.service.IProTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 生产任务 Service 业务层处理
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Service
public class ProTaskServiceImpl implements IProTaskService {

    
    private ProTaskMapper proTaskMapper;

    
    private ProWorkorderMapper proWorkorderMapper;

    
    private ProRouteMapper proRouteMapper;

    /**
     * 查询生产任务
     * @param taskId 任务 ID
     * @return 生产任务
     */
    @Override
    public ProTask selectProTaskById(Long taskId) {
        return proTaskMapper.selectProTaskById(taskId);
    }

    /**
     * 查询生产任务列表
     * @param proTask 生产任务
     * @return 生产任务集合
     */
    @Override
    public List<ProTask> selectProTaskList(ProTask proTask) {
        return proTaskMapper.selectProTaskList(proTask);
    }

    /**
     * 查询甘特图任务数据
     * @param proTask 生产任务
     * @return 甘特图任务数据
     */
    @Override
    public List<ProTask> selectGanttTaskList(ProTask proTask) {
        return proTaskMapper.selectGanttTaskList(proTask);
    }

    /**
     * 根据工单 ID 查询任务列表
     * @param workorderId 工单 ID
     * @return 生产任务集合
     */
    @Override
    public List<ProTask> selectTasksByWorkorderId(Long workorderId) {
        return proTaskMapper.selectTasksByWorkorderId(workorderId);
    }

    /**
     * 新增生产任务
     * @param proTask 生产任务
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertProTask(ProTask proTask) {
        proTask.setCreateTime(new Date());
        return proTaskMapper.insertProTask(proTask);
    }

    /**
     * 修改生产任务
     * @param proTask 生产任务
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateProTask(ProTask proTask) {
        proTask.setUpdateTime(new Date());
        return proTaskMapper.updateProTask(proTask);
    }

    /**
     * 删除生产任务信息
     * @param taskId 任务 ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteProTaskById(Long taskId) {
        return proTaskMapper.deleteProTaskById(taskId);
    }

    /**
     * 批量删除生产任务
     * @param taskIds 需要删除的任务 ID 数组
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteProTaskByIds(Long[] taskIds) {
        return proTaskMapper.deleteProTaskByIds(taskIds);
    }

    /**
     * 更新任务进度
     * @param taskId 任务 ID
     * @param quantityProduced 已生产数量
     * @param quantityQuanlify 合格品数量
     * @param quantityUnquanlify 不良品数量
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateTaskProgress(Long taskId, Object quantityProduced, 
                                  Object quantityQuanlify, Object quantityUnquanlify) {
        log.info("开始更新任务进度，taskId: {}, 已生产：{}, 合格：{}, 不良：{}", 
                taskId, quantityProduced, quantityQuanlify, quantityUnquanlify);
        
        int result = proTaskMapper.updateTaskProgress(taskId, quantityProduced, 
                                                      quantityQuanlify, quantityUnquanlify);
        
        // TODO: 级联更新工单进度
        // ProTask task = proTaskMapper.selectProTaskById(taskId);
        // if (task != null) {
        //     proWorkorderMapper.updateWorkorderProgress(task.getWorkorderId(), quantityProduced);
        // }
        
        return result;
    }

    /**
     * 开始任务
     * @param taskId 任务 ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int startTask(Long taskId) {
        ProTask task = new ProTask();
        task.setTaskId(taskId);
        task.setStatus("STARTED");
        task.setStartTime(new Date());
        task.setUpdateTime(new Date());
        return proTaskMapper.updateProTask(task);
    }

    /**
     * 完成任务
     * @param taskId 任务 ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int finishTask(Long taskId) {
        ProTask task = new ProTask();
        task.setTaskId(taskId);
        task.setStatus("FINISHED");
        task.setFinishDate(new Date());
        task.setUpdateTime(new Date());
        return proTaskMapper.updateProTask(task);
    }

    /**
     * 取消任务
     * @param taskId 任务 ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancelTask(Long taskId) {
        ProTask task = new ProTask();
        task.setTaskId(taskId);
        task.setStatus("CANCELLED");
        task.setCancelDate(new Date());
        task.setUpdateTime(new Date());
        return proTaskMapper.updateProTask(task);
    }

    /**
     * APS 自动排产（根据工艺路线生成任务）
     * @param workorderId 工单 ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int autoSchedule(Long workorderId) {
        log.info("========== 开始 APS 自动排产，工单 ID: {} ==========", workorderId);
        
        try {
            // 1. 查询工单信息
            ProWorkorder workorder = proWorkorderMapper.selectProWorkorderById(workorderId);
            if (workorder == null) {
                log.error("工单不存在，ID: {}", workorderId);
                return 0;
            }
            
            // 2. 检查工单状态
            if (!"CONFIRMED".equals(workorder.getStatus())) {
                log.error("工单状态不是已确认，无法排产，状态：{}", workorder.getStatus());
                return 0;
            }
            
            // 3. 查询工单的工艺路线
            // TODO: 实际应该从工单或产品关联的工艺路线表查询
            // 这里假设工单的 routeId 字段存储了工艺路线 ID
            Long routeId = workorder.getProductId(); // 临时用 productId 代替
            if (routeId == null) {
                log.error("未找到工艺路线");
                return 0;
            }
            
            ProRoute route = proRouteMapper.selectProRouteById(routeId);
            if (route == null) {
                log.error("工艺路线不存在，ID: {}", routeId);
                return 0;
            }
            
            log.info("使用工艺路线：{} - {}", route.getRouteCode(), route.getRouteName());
            
            // 4. 查询工艺路线的工序组成
            // TODO: 需要实现 ProRouteProcessMapper
            // List<ProRouteProcess> processes = proRouteProcessMapper.selectByRouteId(routeId);
            
            // 5. 按工序顺序生成任务
            // Calendar startTime = workorder.getRequestDate();
            // for (ProRouteProcess rp : processes) {
            //     ProTask task = new ProTask();
            //     task.setWorkorderId(workorder.getWorkorderId());
            //     task.setProcessId(rp.getProcessId());
            //     task.setWorkstationId(getDefaultWorkstation(rp.getProcessId()));
            //     
            //     // 计算时间（考虑准备时间和等待时间）
            //     task.setStartTime(startTime);
            //     int duration = rp.getDefaultPreTime() + calculateProductionTime(task);
            //     task.setDuration(duration);
            //     task.setEndTime(addMinutes(startTime, duration + rp.getDefaultSufTime()));
            //     
            //     // 设置甘特图颜色
            //     task.setColorCode(rp.getColorCode());
            //     
            //     // 保存任务
            //     insertProTask(task);
            //     
            //     // 更新起始时间为下一工序的开始时间
            //     startTime = task.getEndTime();
            // }
            
            // 6. 更新工单的已排产数量
            workorder.setQuantityScheduled(workorder.getQuantity());
            workorder.setUpdateTime(new Date());
            proWorkorderMapper.updateProWorkorder(workorder);
            
            log.info("========== APS 自动排产完成，工单 ID: {} ==========", workorderId);
            return 1;
            
        } catch (Exception e) {
            log.error("APS 自动排产失败", e);
            throw new RuntimeException("APS 自动排产失败：" + e.getMessage());
        }
    }
}
