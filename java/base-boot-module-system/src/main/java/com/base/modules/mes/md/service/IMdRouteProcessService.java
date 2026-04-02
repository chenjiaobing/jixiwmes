package com.base.modules.mes.md.service;

import java.util.List;
import com.base.modules.mes.md.domain.MdRouteProcess;

/**
 * 工艺路线工序明细 Service 接口
 * 
 * @author yinjinlu
 * @date 2026-03-29
 */
public interface IMdRouteProcessService 
{
    /**
     * 查询工艺路线工序明细
     * 
     * @param routeProcessId 工艺路线工序明细主键
     * @return 工艺路线工序明细
     */
    MdRouteProcess selectMdRouteProcessByRouteProcessId(Long routeProcessId);

    /**
     * 查询工艺路线工序明细列表
     * 
     * @param mdRouteProcess 工艺路线工序明细
     * @return 工艺路线工序明细集合
     */
    List<MdRouteProcess> selectMdRouteProcessList(MdRouteProcess mdRouteProcess);

    /**
     * 新增工艺路线工序明细
     * 
     * @param mdRouteProcess 工艺路线工序明细
     * @return 结果
     */
    int insertMdRouteProcess(MdRouteProcess mdRouteProcess);

    /**
     * 修改工艺路线工序明细
     * 
     * @param mdRouteProcess 工艺路线工序明细
     * @return 结果
     */
    int updateMdRouteProcess(MdRouteProcess mdRouteProcess);

    /**
     * 批量删除工艺路线工序明细
     * 
     * @param routeProcessIds 需要删除的工艺路线工序明细主键集合
     * @return 结果
     */
    int deleteMdRouteProcessByRouteProcessIds(Long[] routeProcessIds);

    /**
     * 删除工艺路线工序明细信息
     * 
     * @param routeProcessId 工艺路线工序明细主键
     * @return 结果
     */
    int deleteMdRouteProcessByRouteProcessId(Long routeProcessId);
}
