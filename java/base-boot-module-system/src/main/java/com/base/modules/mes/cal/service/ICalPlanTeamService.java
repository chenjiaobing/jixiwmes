package com.base.modules.mes.cal.service;

import com.base.modules.mes.cal.domain.CalPlanTeam;
import java.util.List;

/**
 * 计划班组 Service 接口
 * 
 * @author yinjinlu
 * @date 2022-06-07
 */
public interface ICalPlanTeamService 
{
    /**
     * 查询计划班组
     * 
     * @param recordId 流水号
     * @return 计划班组
     */
    CalPlanTeam selectCalPlanTeamByRecordId(Long recordId);

    /**
     * 查询计划班组列表
     * 
     * @param calPlanTeam 计划班组
     * @return 计划班组集合
     */
    List<CalPlanTeam> selectCalPlanTeamList(CalPlanTeam calPlanTeam);

    /**
     * 根据计划 ID 查询计划班组列表
     * @param planId 计划 ID
     * @return 计划班组集合
     */
    List<CalPlanTeam> selectCalPlanTeamListByPlanId(Long planId);

    /**
     * 新增计划班组
     * 
     * @param calPlanTeam 计划班组
     * @return 结果
     */
    int insertCalPlanTeam(CalPlanTeam calPlanTeam);

    /**
     * 修改计划班组
     * 
     * @param calPlanTeam 计划班组
     * @return 结果
     */
    int updateCalPlanTeam(CalPlanTeam calPlanTeam);

    /**
     * 批量删除计划班组
     * 
     * @param recordIds 需要删除的计划班组主键
     * @return 结果
     */
    int deleteCalPlanTeamByRecordIds(Long[] recordIds);

    /**
     * 删除计划班组信息
     * 
     * @param recordId 计划班组主键
     * @return 结果
     */
    int deleteCalPlanTeamByRecordId(Long recordId);

    /**
     * 根据计划 ID 删除计划班组
     * @param planId 计划 ID
     * @return 结果
     */
    int deleteCalPlanTeamByPlanId(Long planId);
}
