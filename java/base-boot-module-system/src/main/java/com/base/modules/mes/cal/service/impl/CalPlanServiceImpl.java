package com.base.modules.mes.cal.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.base.modules.mes.cal.domain.CalPlan;
import com.base.modules.mes.cal.mapper.CalPlanMapper;
import com.base.modules.mes.cal.service.ICalPlanService;
import com.base.common.core.domain.AjaxResult;
import com.base.common.utils.StringUtils;

/**
 * 排班计划 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2022-06-06
 */
@Service
public class CalPlanServiceImpl implements ICalPlanService 
{
    @Autowired
    private CalPlanMapper calPlanMapper;

    /**
     * 查询排班计划
     * 
     * @param planId 排班计划主键
     * @return 排班计划
     */
    @Override
    public CalPlan selectCalPlanByPlanId(Long planId)
    {
        return calPlanMapper.selectCalPlanByPlanId(planId);
    }

    /**
     * 查询排班计划列表
     * 
     * @param calPlan 排班计划
     * @return 排班计划
     */
    @Override
    public List<CalPlan> selectCalPlanList(CalPlan calPlan)
    {
        return calPlanMapper.selectCalPlanList(calPlan);
    }

    /**
     * 新增排班计划
     * 
     * @param calPlan 排班计划
     * @return 结果
     */
    @Override
    @Transactional
    public int insertCalPlan(CalPlan calPlan)
    {
        return calPlanMapper.insertCalPlan(calPlan);
    }

    /**
     * 修改排班计划
     * 
     * @param calPlan 排班计划
     * @return 结果
     */
    @Override
    @Transactional
    public int updateCalPlan(CalPlan calPlan)
    {
        return calPlanMapper.updateCalPlan(calPlan);
    }

    /**
     * 批量删除排班计划
     * 
     * @param planIds 需要删除的排班计划主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteCalPlanByPlanIds(Long[] planIds)
    {
        for (Long planId : planIds)
        {
            calPlanMapper.deleteCalPlanByPlanId(planId);
        }
        return 0;
    }

    /**
     * 删除排班计划信息
     * 
     * @param planId 排班计划主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteCalPlanByPlanId(Long planId)
    {
        return calPlanMapper.deleteCalPlanByPlanId(planId);
    }

    /**
     * 校验编码是否唯一
     * @param calPlan
     * @return
     */
    @Override
    public String checkPlanCodeUnique(CalPlan calPlan)
    {
        Long planId = StringUtils.isNull(calPlan.getPlanId()) ? -1L : calPlan.getPlanId();
        CalPlan info = calPlanMapper.checkPlanCodeUnique(calPlan);
        if (StringUtils.isNotNull(info) && info.getPlanId().longValue() != planId.longValue())
        {
            return "NOT_UNIQUE";
        }
        return "UNIQUE";
    }
}
