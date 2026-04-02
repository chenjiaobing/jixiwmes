package com.base.modules.mes.cal.mapper;

import com.base.modules.mes.cal.domain.CalTeamshift;
import java.util.List;

/**
 * 班组排班 Mapper 接口
 * 
 * @author yinjinlu
 * @date 2022-06-11
 */
public interface CalTeamshiftMapper 
{
    /**
     * 查询班组排班
     * 
     * @param recordId 流水号
     * @return 班组排班
     */
    CalTeamshift selectCalTeamshiftByRecordId(Long recordId);

    /**
     * 查询班组排班列表
     * 
     * @param calTeamshift 班组排班
     * @return 班组排班集合
     */
    List<CalTeamshift> selectCalTeamshiftList(CalTeamshift calTeamshift);

    /**
     * 新增班组排班
     * 
     * @param calTeamshift 班组排班
     * @return 结果
     */
    int insertCalTeamshift(CalTeamshift calTeamshift);

    /**
     * 修改班组排班
     * 
     * @param calTeamshift 班组排班
     * @return 结果
     */
    int updateCalTeamshift(CalTeamshift calTeamshift);

    /**
     * 删除班组排班
     * 
     * @param recordId 流水号
     * @return 结果
     */
    int deleteCalTeamshiftByRecordId(Long recordId);

    /**
     * 批量删除班组排班
     * 
     * @param recordIds 需要删除的班组排班主键集合
     * @return 结果
     */
    int deleteCalTeamshiftByRecordIds(Long[] recordIds);

    /**
     * 根据计划 ID 查询班组排班列表
     * @param planId 计划 ID
     * @return 班组排班集合
     */
    List<CalTeamshift> selectCalTeamshiftListByPlanId(Long planId);

    /**
     * 根据日期和班组 ID 查询排班
     * @param theDay 日期
     * @param teamId 班组 ID
     * @return 班组排班
     */
    CalTeamshift selectCalTeamshiftByDayAndTeam(String theDay, Long teamId);
}
