package com.base.modules.mes.service.impl;

import com.base.modules.mes.domain.ProFeedback;
import com.base.modules.mes.mapper.ProFeedbackMapper;
import com.base.modules.mes.service.IProFeedbackService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 生产报工 Service 业务层处理
 * 
 * @author MES
 * @date 2026-03-28
 */
@Slf4j
@Service
public class ProFeedbackServiceImpl implements IProFeedbackService {


    private ProFeedbackMapper proFeedbackMapper;

    /**
     * 查询生产报工
     * @param feedbackId 报工 ID
     * @return 生产报工
     */
    @Override
    public ProFeedback selectProFeedbackById(Long feedbackId) {
        return proFeedbackMapper.selectProFeedbackById(feedbackId);
    }

    /**
     * 根据工单 ID 查询报工记录
     * @param workorderId 工单 ID
     * @return 生产报工集合
     */
    @Override
    public List<ProFeedback> selectFeedbacksByWorkorderId(Long workorderId) {
        return proFeedbackMapper.selectFeedbacksByWorkorderId(workorderId);
    }

    /**
     * 根据任务 ID 查询报工记录
     * @param taskId 任务 ID
     * @return 生产报工集合
     */
    @Override
    public List<ProFeedback> selectFeedbacksByTaskId(Long taskId) {
        return proFeedbackMapper.selectFeedbacksByTaskId(taskId);
    }

    /**
     * 查询生产报工列表
     * @param proFeedback 生产报工
     * @return 生产报工集合
     */
    @Override
    public List<ProFeedback> selectProFeedbackList(ProFeedback proFeedback) {
        return proFeedbackMapper.selectProFeedbackList(proFeedback);
    }

    /**
     * 新增生产报工
     * @param proFeedback 生产报工
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertProFeedback(ProFeedback proFeedback) {
        proFeedback.setCreateTime(new Date());
        
        // 生成报工单编码
        if (proFeedback.getFeedbackCode() == null || proFeedback.getFeedbackCode().isEmpty()) {
            proFeedback.setFeedbackCode("FB" + System.currentTimeMillis());
        }
        
        // 默认状态：已提交
        if (proFeedback.getStatus() == null || proFeedback.getStatus().isEmpty()) {
            proFeedback.setStatus("SUBMITTED");
        }
        
        // 默认报工时间
        if (proFeedback.getFeedbackTime() == null) {
            proFeedback.setFeedbackTime(new Date());
        }
        
        int result = proFeedbackMapper.insertProFeedback(proFeedback);
        
        // TODO: 更新任务和工单进度
        // updateProTaskAndWorkorderByFeedback(proFeedback);
        
        log.info("新增报工记录，feedbackId: {}, feedbackCode: {}", 
                proFeedback.getFeedbackId(), proFeedback.getFeedbackCode());
        
        return result;
    }

    /**
     * 修改生产报工
     * @param proFeedback 生产报工
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateProFeedback(ProFeedback proFeedback) {
        proFeedback.setUpdateTime(new Date());
        return proFeedbackMapper.updateProFeedback(proFeedback);
    }

    /**
     * 删除生产报工信息
     * @param feedbackId 报工 ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteProFeedbackById(Long feedbackId) {
        return proFeedbackMapper.deleteProFeedbackById(feedbackId);
    }

    /**
     * 批量删除生产报工
     * @param feedbackIds 需要删除的报工 ID 数组
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteProFeedbackByIds(Long[] feedbackIds) {
        return proFeedbackMapper.deleteProFeedbackByIds(feedbackIds);
    }

    /**
     * 审核报工记录
     * @param feedbackId 报工 ID
     * @param status 状态
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int approveFeedback(Long feedbackId, String status) {
        log.info("审核报工记录，feedbackId: {}, status: {}", feedbackId, status);
        
        ProFeedback feedback = new ProFeedback();
        feedback.setFeedbackId(feedbackId);
        feedback.setStatus(status);
        feedback.setUpdateTime(new Date());
        
        return proFeedbackMapper.updateProFeedback(feedback);
    }

    /**
     * 提交报工
     * @param feedbackId 报工 ID
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submitFeedback(Long feedbackId) {
        log.info("提交报工记录，feedbackId: {}", feedbackId);
        
        ProFeedback feedback = new ProFeedback();
        feedback.setFeedbackId(feedbackId);
        feedback.setStatus("SUBMITTED");
        feedback.setUpdateTime(new Date());
        
        return proFeedbackMapper.updateProFeedback(feedback);
    }
}
