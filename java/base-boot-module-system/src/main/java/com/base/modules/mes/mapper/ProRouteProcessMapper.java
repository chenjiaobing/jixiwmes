package com.base.modules.mes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.mes.domain.ProRouteProcess;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工艺路线工序组成 Mapper 接口
 * 
 * @author jixiwmes
 * @date 2026-03-28
 */
@Mapper
public interface ProRouteProcessMapper extends BaseMapper<ProRouteProcess> {

    /**
     * 查询工艺路线工序列表
     * 
     * @param proRouteProcess 工艺路线工序组成
     * @return 工艺路线工序组成集合
     */
    List<ProRouteProcess> selectProRouteProcessList(ProRouteProcess proRouteProcess);

    /**
     * 根据工艺路线 ID 查询工序列表
     * 
     * @param routeId 工艺路线 ID
     * @return 工艺路线工序组成集合
     */
    List<ProRouteProcess> selectByRouteId(@Param("routeId") Long routeId);
}
