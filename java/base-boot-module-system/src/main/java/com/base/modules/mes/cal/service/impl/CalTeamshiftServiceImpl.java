package com.base.modules.mes.cal.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.base.modules.mes.cal.domain.CalPlan;
import com.base.modules.mes.cal.domain.CalPlanTeam;
import com.base.modules.mes.cal.domain.CalShift;
import com.base.modules.mes.cal.domain.CalTeamshift;
import com.base.modules.mes.cal.mapper.CalPlanMapper;
import com.base.modules.mes.cal.mapper.CalPlanTeamMapper;
import com.base.modules.mes.cal.mapper.CalShiftMapper;
import com.base.modules.mes.cal.mapper.CalTeamshiftMapper;
import com.base.modules.mes.cal.service.ICalTeamshiftService;
import com.base.common.utils.DateUtils;
import java.text.SimpleDateFormat;

/**
 * 班组排班 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2022-06-11
 */
@Service
public class CalTeamshiftServiceImpl implements ICalTeamshiftService 
{
    @Autowired
    private CalTeamshiftMapper calTeamshiftMapper;
    
    @Autowired
    private CalPlanMapper calPlanMapper;
    
    @Autowired
    private CalPlanTeamMapper calPlanTeamMapper;
    
    @Autowired
    private CalShiftMapper calShiftMapper;
    
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    /**
     * 查询班组排班
     * 
     * @param recordId 流水号
     * @return 班组排班
     */
    @Override
    public CalTeamshift selectCalTeamshiftByRecordId(Long recordId)
    {
        return calTeamshiftMapper.selectCalTeamshiftByRecordId(recordId);
    }

    /**
     * 查询班组排班列表
     * 
     * @param calTeamshift 班组排班
     * @return 班组排班
     */
    @Override
    public List<CalTeamshift> selectCalTeamshiftList(CalTeamshift calTeamshift)
    {
        return calTeamshiftMapper.selectCalTeamshiftList(calTeamshift);
    }

    /**
     * 根据计划 ID 查询班组排班列表
     * 
     * @param planId 计划 ID
     * @return 班组排班
     */
    @Override
    public List<CalTeamshift> selectCalTeamshiftListByPlanId(Long planId)
    {
        return calTeamshiftMapper.selectCalTeamshiftListByPlanId(planId);
    }

    /**
     * 新增班组排班
     * 
     * @param calTeamshift 班组排班
     * @return 结果
     */
    @Override
    @Transactional
    public int insertCalTeamshift(CalTeamshift calTeamshift)
    {
        return calTeamshiftMapper.insertCalTeamshift(calTeamshift);
    }

    /**
     * 修改班组排班
     * 
     * @param calTeamshift 班组排班
     * @return 结果
     */
    @Override
    @Transactional
    public int updateCalTeamshift(CalTeamshift calTeamshift)
    {
        return calTeamshiftMapper.updateCalTeamshift(calTeamshift);
    }

    /**
     * 批量删除班组排班
     * 
     * @param recordIds 需要删除的班组排班
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteCalTeamshiftByRecordIds(Long[] recordIds)
    {
        for (Long recordId : recordIds)
        {
            calTeamshiftMapper.deleteCalTeamshiftByRecordId(recordId);
        }
        return 0;
    }

    /**
     * 删除班组排班信息
     * 
     * @param recordId 班组排班主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteCalTeamshiftByRecordId(Long recordId)
    {
        return calTeamshiftMapper.deleteCalTeamshiftByRecordId(recordId);
    }

    /**
     * 生成排班记录
     * 
     * @param planId 计划 ID
     * @return 结果
     */
    @Override
    @Transactional
    public int genRecords(Long planId)
    {
        // 1. 查询排班计划
        CalPlan plan = calPlanMapper.selectCalPlanByPlanId(planId);
        if (plan == null)
        {
            throw new RuntimeException("排班计划不存在");
        }
        
        // 2. 查询配置的班组
        List<CalPlanTeam> teams = calPlanTeamMapper.selectCalPlanTeamListByPlanId(planId);
        if (teams == null || teams.isEmpty())
        {
            throw new RuntimeException("请配置班组");
        }
        
        // 3. 查询配置的班次
        List<CalShift> shifts = calShiftMapper.selectCalShiftListByPlanId(planId);
        if (shifts == null || shifts.isEmpty())
        {
            throw new RuntimeException("请配置班次");
        }
        
        // 4. 根据轮班方式生成每天的排班记录
        Date currentDate = plan.getStartDate();
        int teamIndex = 0;
        int shiftIndex = 0;
        
        while (!currentDate.after(plan.getEndDate()))
        {
            CalTeamshift teamshift = new CalTeamshift();
            teamshift.setTheDay(sdf.format(currentDate));
            
            // 循环分配班组和班次
            CalPlanTeam team = teams.get(teamIndex % teams.size());
            CalShift shift = shifts.get(shiftIndex % shifts.size());
            
            teamshift.setTeamId(team.getTeamId());
            teamshift.setTeamName(team.getTeamName());
            teamshift.setShiftId(shift.getShiftId());
            teamshift.setShiftName(shift.getShiftName());
            teamshift.setOrderNum(Long.valueOf(shift.getOrderNum()));
            teamshift.setPlanId(planId);
            teamshift.setCalendarType(plan.getCalendarType());
            teamshift.setShiftType(plan.getShiftType());
            
            calTeamshiftMapper.insertCalTeamshift(teamshift);
            
            // 日期递增
            currentDate = DateUtils.addDays(currentDate, 1);
            teamIndex++;
            shiftIndex++;
        }
        
        return 0;
    }
}
