package com.base.modules.mes.md.mapper;

import java.util.List;
import com.base.modules.mes.md.domain.MdRoute;

/**
 * 工艺路线 Mapper 接口
 * 
 * @author yinjinlu
 * @date 2026-03-28
 */
public interface MdRouteMapper 
{
    MdRoute selectMdRouteByRouteId(Long routeId);
    List<MdRoute> selectMdRouteList(MdRoute mdRoute);
    int insertMdRoute(MdRoute mdRoute);
    int updateMdRoute(MdRoute mdRoute);
    int deleteMdRouteByRouteIds(Long[] routeIds);
    MdRoute checkRouteCodeUnique(MdRoute mdRoute);
}
