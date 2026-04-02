package com.base.modules.mes.md.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.base.modules.mes.md.domain.MdRoute;
import com.base.modules.mes.md.mapper.MdRouteMapper;
import com.base.modules.mes.md.service.IMdRouteService;

/**
 * 工艺路线 Service 业务层处理
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
@Service
public class MdRouteServiceImpl implements IMdRouteService 
{
    @Autowired
    private MdRouteMapper mdRouteMapper;

    @Override
    public MdRoute selectMdRouteByRouteId(Long routeId)
    {
        return mdRouteMapper.selectMdRouteByRouteId(routeId);
    }

    @Override
    public List<MdRoute> selectMdRouteList(MdRoute mdRoute)
    {
        return mdRouteMapper.selectMdRouteList(mdRoute);
    }

    @Override
    @Transactional
    public int insertMdRoute(MdRoute mdRoute)
    {
        return mdRouteMapper.insertMdRoute(mdRoute);
    }

    @Override
    @Transactional
    public int updateMdRoute(MdRoute mdRoute)
    {
        return mdRouteMapper.updateMdRoute(mdRoute);
    }

    @Override
    @Transactional
    public int deleteMdRouteByRouteIds(Long[] routeIds)
    {
        return mdRouteMapper.deleteMdRouteByRouteIds(routeIds);
    }

    @Override
    public String checkRouteCodeUnique(MdRoute mdRoute)
    {
        Long routeId = mdRoute.getRouteId() == null ? -1L : mdRoute.getRouteId();
        MdRoute info = mdRouteMapper.checkRouteCodeUnique(mdRoute);
        if (info != null && info.getRouteId().longValue() != routeId.longValue())
        {
            return "NOT_UNIQUE";
        }
        return "UNIQUE";
    }
}
