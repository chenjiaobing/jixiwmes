package com.base.modules.mes.md.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.base.modules.mes.md.domain.MdRouteProcess;
import com.base.modules.mes.md.mapper.MdRouteProcessMapper;
import com.base.modules.mes.md.service.IMdRouteProcessService;

/**
 * 工艺路线工序明细 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
@Service
public class MdRouteProcessServiceImpl implements IMdRouteProcessService 
{
    @Autowired
    private MdRouteProcessMapper mdRouteProcessMapper;

    /**
     * 查询工艺路线工序明细
     * 
     * @param routeProcessId 工艺路线工序明细主键
     * @return 工艺路线工序明细
     */
    @Override
    public MdRouteProcess selectMdRouteProcessByRouteProcessId(Long routeProcessId)
    {
        return mdRouteProcessMapper.selectMdRouteProcessByRouteProcessId(routeProcessId);
    }

    /**
     * 查询工艺路线工序明细列表
     * 
     * @param mdRouteProcess 工艺路线工序明细
     * @return 工艺路线工序明细
     */
    @Override
    public List<MdRouteProcess> selectMdRouteProcessList(MdRouteProcess mdRouteProcess)
    {
        return mdRouteProcessMapper.selectMdRouteProcessList(mdRouteProcess);
    }

    /**
     * 新增工艺路线工序明细
     * 
     * @param mdRouteProcess 工艺路线工序明细
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertMdRouteProcess(MdRouteProcess mdRouteProcess)
    {
        return mdRouteProcessMapper.insertMdRouteProcess(mdRouteProcess);
    }

    /**
     * 修改工艺路线工序明细
     * 
     * @param mdRouteProcess 工艺路线工序明细
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateMdRouteProcess(MdRouteProcess mdRouteProcess)
    {
        return mdRouteProcessMapper.updateMdRouteProcess(mdRouteProcess);
    }

    /**
     * 批量删除工艺路线工序明细
     * 
     * @param routeProcessIds 需要删除的工艺路线工序明细主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMdRouteProcessByRouteProcessIds(Long[] routeProcessIds)
    {
        return mdRouteProcessMapper.deleteMdRouteProcessByRouteProcessIds(routeProcessIds);
    }

    /**
     * 删除工艺路线工序明细信息
     * 
     * @param routeProcessId 工艺路线工序明细主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteMdRouteProcessByRouteProcessId(Long routeProcessId)
    {
        return mdRouteProcessMapper.deleteMdRouteProcessByRouteProcessId(routeProcessId);
    }
}
