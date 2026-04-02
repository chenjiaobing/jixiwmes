package com.base.modules.mes.mapper;

import com.base.modules.mes.domain.ProFeedback;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 生产报工 Mapper 接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface ProFeedbackMapper {

    /**
     * 查询生产报工
     * @param feedbackId 报工 ID
     * @return 生产报工
     */
    ProFeedback selectProFeedbackById(Long feedbackId);

    /**
     * 查询生产报工列表
     * @param proFeedback 生产报工
     * @return 生产报工集合
     */
    List<ProFeedback> selectProFeedbackList(ProFeedback proFeedback);

    /**
     * 新增生产报工
     * @param proFeedback 生产报工
     * @return 结果
     */
    int insertProFeedback(ProFeedback proFeedback);

    /**
     * 修改生产报工
     * @param proFeedback 生产报工
     * @return 结果
     */
    int updateProFeedback(ProFeedback proFeedback);

    /**
     * 删除生产报工
     * @param feedbackId 报工 ID
     * @return 结果
     */
    int deleteProFeedbackById(Long feedbackId);

    /**
     * 批量删除生产报工
     * @param feedbackIds 需要删除的报工 ID 数组
     * @return 结果
     */
    int deleteProFeedbackByIds(Long[] feedbackIds);

    /**
     * 根据工单 ID 查询报工记录
     * @param workorderId 工单 ID
     * @return 生产报工集合
     */
    List<ProFeedback> selectFeedbacksByWorkorderId(@Param("workorderId") Long workorderId);

    /**
     * 根据任务 ID 查询报工记录
     * @param taskId 任务 ID
     * @return 生产报工集合
     */
    List<ProFeedback> selectFeedbacksByTaskId(@Param("taskId") Long taskId);

    /**
     * 审核报工记录
     * @param feedbackId 报工 ID
     * @param status 状态
     * @return 结果
     */
    int approveFeedback(@Param("feedbackId") Long feedbackId, @Param("status") String status);
}
