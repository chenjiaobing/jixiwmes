package com.base.modules.mes.cal.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.base.modules.mes.cal.domain.CalShift;
import com.base.modules.mes.cal.mapper.CalShiftMapper;
import com.base.modules.mes.cal.service.ICalShiftService;
import com.base.common.constant.UserConstants;

/**
 * 计划班次 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2022-06-06
 */
@Service
public class CalShiftServiceImpl implements ICalShiftService 
{
    @Autowired
    private CalShiftMapper calShiftMapper;

    /**
     * 查询计划班次
     * 
     * @param shiftId 班次 ID
     * @return 计划班次
     */
    @Override
    public CalShift selectCalShiftByShiftId(Long shiftId)
    {
        return calShiftMapper.selectCalShiftByShiftId(shiftId);
    }

    /**
     * 查询计划班次列表
     * 
     * @param calShift 计划班次
     * @return 计划班次
     */
    @Override
    public List<CalShift> selectCalShiftList(CalShift calShift)
    {
        return calShiftMapper.selectCalShiftList(calShift);
    }

    /**
     * 根据计划 ID 查询计划班次列表
     * 
     * @param planId 计划 ID
     * @return 计划班次
     */
    @Override
    public List<CalShift> selectCalShiftListByPlanId(Long planId)
    {
        return calShiftMapper.selectCalShiftListByPlanId(planId);
    }

    /**
     * 新增计划班次
     * 
     * @param calShift 计划班次
     * @return 结果
     */
    @Override
    @Transactional
    public int insertCalShift(CalShift calShift)
    {
        return calShiftMapper.insertCalShift(calShift);
    }

    /**
     * 修改计划班次
     * 
     * @param calShift 计划班次
     * @return 结果
     */
    @Override
    @Transactional
    public int updateCalShift(CalShift calShift)
    {
        return calShiftMapper.updateCalShift(calShift);
    }

    /**
     * 批量删除计划班次
     * 
     * @param shiftIds 需要删除的计划班次
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteCalShiftByShiftIds(Long[] shiftIds)
    {
        for (Long shiftId : shiftIds)
        {
            calShiftMapper.deleteCalShiftByShiftId(shiftId);
        }
        return 0;
    }

    /**
     * 删除计划班次信息
     * 
     * @param shiftId 计划班次主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteCalShiftByShiftId(Long shiftId)
    {
        return calShiftMapper.deleteCalShiftByShiftId(shiftId);
    }

    /**
     * 根据计划 ID 删除计划班次
     * 
     * @param planId 计划 ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteCalShiftByPlanId(Long planId)
    {
        return calShiftMapper.deleteCalShiftByPlanId(planId);
    }

    /**
     * 添加默认班次
     * 
     * @param planId 计划 ID
     * @param shiftType 轮班方式
     * @return 结果
     */
    @Override
    @Transactional
    public int addDefaultShift(Long planId, String shiftType)
    {
        if (UserConstants.CAL_SHIFT_TYPE_TWO.equals(shiftType))
        {
            // 两班倒：白班和夜班
            CalShift dayShift = new CalShift();
            dayShift.setPlanId(planId);
            dayShift.setOrderNum(1);
            dayShift.setShiftName("白班");
            dayShift.setStartTime("08:00:00");
            dayShift.setEndTime("20:00:00");
            calShiftMapper.insertCalShift(dayShift);
            
            CalShift nightShift = new CalShift();
            nightShift.setPlanId(planId);
            nightShift.setOrderNum(2);
            nightShift.setShiftName("夜班");
            nightShift.setStartTime("20:00:00");
            nightShift.setEndTime("08:00:00");
            calShiftMapper.insertCalShift(nightShift);
        }
        else if (UserConstants.CAL_SHIFT_TYPE_THREE.equals(shiftType))
        {
            // 三班倒：早班、中班、晚班
            CalShift morningShift = new CalShift();
            morningShift.setPlanId(planId);
            morningShift.setOrderNum(1);
            morningShift.setShiftName("早班");
            morningShift.setStartTime("08:00:00");
            morningShift.setEndTime("16:00:00");
            calShiftMapper.insertCalShift(morningShift);
            
            CalShift middleShift = new CalShift();
            middleShift.setPlanId(planId);
            middleShift.setOrderNum(2);
            middleShift.setShiftName("中班");
            middleShift.setStartTime("16:00:00");
            middleShift.setEndTime("24:00:00");
            calShiftMapper.insertCalShift(middleShift);
            
            CalShift nightShift = new CalShift();
            nightShift.setPlanId(planId);
            nightShift.setOrderNum(3);
            nightShift.setShiftName("晚班");
            nightShift.setStartTime("00:00:00");
            nightShift.setEndTime("08:00:00");
            calShiftMapper.insertCalShift(nightShift);
        }
        
        return 0;
    }
}
