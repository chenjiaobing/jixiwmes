package com.base.modules.mes.cal.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.base.modules.mes.cal.domain.CalPlanTeam;
import com.base.modules.mes.cal.mapper.CalPlanTeamMapper;
import com.base.modules.mes.cal.service.ICalPlanTeamService;

/**
 * 计划班组 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2022-06-07
 */
@Service
public class CalPlanTeamServiceImpl implements ICalPlanTeamService 
{
    @Autowired
    private CalPlanTeamMapper calPlanTeamMapper;

    /**
     * 查询计划班组
     * 
     * @param recordId 流水号
     * @return 计划班组
     */
    @Override
    public CalPlanTeam selectCalPlanTeamByRecordId(Long recordId)
    {
        return calPlanTeamMapper.selectCalPlanTeamByRecordId(recordId);
    }

    /**
     * 查询计划班组列表
     * 
     * @param calPlanTeam 计划班组
     * @return 计划班组
     */
    @Override
    public List<CalPlanTeam> selectCalPlanTeamList(CalPlanTeam calPlanTeam)
    {
        return calPlanTeamMapper.selectCalPlanTeamList(calPlanTeam);
    }

    /**
     * 根据计划 ID 查询计划班组列表
     * 
     * @param planId 计划 ID
     * @return 计划班组
     */
    @Override
    public List<CalPlanTeam> selectCalPlanTeamListByPlanId(Long planId)
    {
        return calPlanTeamMapper.selectCalPlanTeamListByPlanId(planId);
    }

    /**
     * 新增计划班组
     * 
     * @param calPlanTeam 计划班组
     * @return 结果
     */
    @Override
    @Transactional
    public int insertCalPlanTeam(CalPlanTeam calPlanTeam)
    {
        return calPlanTeamMapper.insertCalPlanTeam(calPlanTeam);
    }

    /**
     * 修改计划班组
     * 
     * @param calPlanTeam 计划班组
     * @return 结果
     */
    @Override
    @Transactional
    public int updateCalPlanTeam(CalPlanTeam calPlanTeam)
    {
        return calPlanTeamMapper.updateCalPlanTeam(calPlanTeam);
    }

    /**
     * 批量删除计划班组
     * 
     * @param recordIds 需要删除的计划班组
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteCalPlanTeamByRecordIds(Long[] recordIds)
    {
        for (Long recordId : recordIds)
        {
            calPlanTeamMapper.deleteCalPlanTeamByRecordId(recordId);
        }
        return 0;
    }

    /**
     * 删除计划班组信息
     * 
     * @param recordId 计划班组主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteCalPlanTeamByRecordId(Long recordId)
    {
        return calPlanTeamMapper.deleteCalPlanTeamByRecordId(recordId);
    }

    /**
     * 根据计划 ID 删除计划班组
     * 
     * @param planId 计划 ID
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteCalPlanTeamByPlanId(Long planId)
    {
        return calPlanTeamMapper.deleteCalPlanTeamByPlanId(planId);
    }
}
