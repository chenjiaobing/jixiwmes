package com.base.modules.mes.cal.service;

import com.base.modules.mes.cal.domain.CalShift;
import java.util.List;

/**
 * 计划班次 Service 接口
 * 
 * @author yinjinlu
 * @date 2022-06-06
 */
public interface ICalShiftService 
{
    /**
     * 查询计划班次
     * 
     * @param shiftId 班次 ID
     * @return 计划班次
     */
    CalShift selectCalShiftByShiftId(Long shiftId);

    /**
     * 查询计划班次列表
     * 
     * @param calShift 计划班次
     * @return 计划班次集合
     */
    List<CalShift> selectCalShiftList(CalShift calShift);

    /**
     * 根据计划 ID 查询计划班次列表
     * @param planId 计划 ID
     * @return 计划班次集合
     */
    List<CalShift> selectCalShiftListByPlanId(Long planId);

    /**
     * 新增计划班次
     * 
     * @param calShift 计划班次
     * @return 结果
     */
    int insertCalShift(CalShift calShift);

    /**
     * 修改计划班次
     * 
     * @param calShift 计划班次
     * @return 结果
     */
    int updateCalShift(CalShift calShift);

    /**
     * 批量删除计划班次
     * 
     * @param shiftIds 需要删除的计划班次主键
     * @return 结果
     */
    int deleteCalShiftByShiftIds(Long[] shiftIds);

    /**
     * 删除计划班次信息
     * 
     * @param shiftId 计划班次主键
     * @return 结果
     */
    int deleteCalShiftByShiftId(Long shiftId);

    /**
     * 根据计划 ID 删除计划班次
     * @param planId 计划 ID
     * @return 结果
     */
    int deleteCalShiftByPlanId(Long planId);

    /**
     * 添加默认班次
     * @param planId 计划 ID
     * @param shiftType 轮班方式
     * @return 结果
     */
    int addDefaultShift(Long planId, String shiftType);
}
