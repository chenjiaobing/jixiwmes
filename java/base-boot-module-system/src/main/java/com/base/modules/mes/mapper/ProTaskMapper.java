package com.base.modules.mes.mapper;

import com.base.modules.mes.domain.ProTask;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 生产任务 Mapper 接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface ProTaskMapper {

    /**
     * 查询生产任务
     * @param taskId 任务 ID
     * @return 生产任务
     */
    ProTask selectProTaskById(Long taskId);

    /**
     * 查询生产任务列表
     * @param proTask 生产任务
     * @return 生产任务集合
     */
    List<ProTask> selectProTaskList(ProTask proTask);

    /**
     * 查询甘特图任务数据
     * @param proTask 生产任务查询条件
     * @return 甘特图任务数据
     */
    List<ProTask> selectGanttTaskList(ProTask proTask);

    /**
     * 新增生产任务
     * @param proTask 生产任务
     * @return 结果
     */
    int insertProTask(ProTask proTask);

    /**
     * 修改生产任务
     * @param proTask 生产任务
     * @return 结果
     */
    int updateProTask(ProTask proTask);

    /**
     * 删除生产任务
     * @param taskId 任务 ID
     * @return 结果
     */
    int deleteProTaskById(Long taskId);

    /**
     * 批量删除生产任务
     * @param taskIds 需要删除的任务 ID 数组
     * @return 结果
     */
    int deleteProTaskByIds(Long[] taskIds);

    /**
     * 根据工单 ID 查询任务列表
     * @param workorderId 工单 ID
     * @return 生产任务集合
     */
    List<ProTask> selectTasksByWorkorderId(@Param("workorderId") Long workorderId);

    /**
     * 更新任务进度
     * @param taskId 任务 ID
     * @param quantityProduced 已生产数量
     * @param quantityQuanlify 合格品数量
     * @param quantityUnquanlify 不良品数量
     * @return 结果
     */
    int updateTaskProgress(@Param("taskId") Long taskId,
                           @Param("quantityProduced") Object quantityProduced,
                           @Param("quantityQuanlify") Object quantityQuanlify,
                           @Param("quantityUnquanlify") Object quantityUnquanlify);

    /**
     * 开始任务
     * @param taskId 任务 ID
     * @return 结果
     */
    int startTask(@Param("taskId") Long taskId);

    /**
     * 完成任务
     * @param taskId 任务 ID
     * @return 结果
     */
    int finishTask(@Param("taskId") Long taskId);

    /**
     * 取消任务
     * @param taskId 任务 ID
     * @return 结果
     */
    int cancelTask(@Param("taskId") Long taskId);
}
