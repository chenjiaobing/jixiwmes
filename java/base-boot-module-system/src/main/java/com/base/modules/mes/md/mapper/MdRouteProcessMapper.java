package com.base.modules.mes.md.mapper;

import java.util.List;
import com.base.modules.mes.md.domain.MdRouteProcess;

/**
 * 工艺路线工序明细 Mapper 接口
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public interface MdRouteProcessMapper 
{
    MdRouteProcess selectMdRouteProcessByRouteProcessId(Long routeProcessId);
    List<MdRouteProcess> selectMdRouteProcessList(MdRouteProcess mdRouteProcess);
    int insertMdRouteProcess(MdRouteProcess mdRouteProcess);
    int updateMdRouteProcess(MdRouteProcess mdRouteProcess);
    int deleteMdRouteProcessByRouteProcessIds(Long[] routeProcessIds);
    int deleteMdRouteProcessByRouteProcessId(Long routeProcessId);
}
