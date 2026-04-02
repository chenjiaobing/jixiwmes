package com.base.modules.mes.service;

import com.base.modules.mes.domain.ProRoute;

import java.util.List;

/**
 * 工艺路线 Service 接口
 * 
 * @author MES
 * @date 2026-03-28
 */
public interface IProRouteService {

    /**
     * 查询工艺路线
     * @param routeId 工艺路线 ID
     * @return 工艺路线
     */
    ProRoute selectProRouteById(Long routeId);

    /**
     * 查询工艺路线列表
     * @param proRoute 工艺路线
     * @return 工艺路线集合
     */
    List<ProRoute> selectProRouteList(ProRoute proRoute);

    /**
     * 新增工艺路线
     * @param proRoute 工艺路线
     * @return 结果
     */
    int insertProRoute(ProRoute proRoute);

    /**
     * 修改工艺路线
     * @param proRoute 工艺路线
     * @return 结果
     */
    int updateProRoute(ProRoute proRoute);

    /**
     * 批量删除工艺路线
     * @param routeIds 需要删除的工艺路线 ID 数组
     * @return 结果
     */
    int deleteProRouteByIds(Long[] routeIds);

    /**
     * 删除工艺路线信息
     * @param routeId 工艺路线 ID
     * @return 结果
     */
    int deleteProRouteById(Long routeId);

    /**
     * 根据编码查询工艺路线
     * @param routeCode 工艺路线编码
     * @return 工艺路线
     */
    ProRoute selectProRouteByCode(String routeCode);
}
